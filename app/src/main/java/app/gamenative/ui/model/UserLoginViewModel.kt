package app.gamenative.ui.model

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.gamenative.PluviaApp
import app.gamenative.enums.LoginResult
import app.gamenative.enums.LoginScreen
import app.gamenative.events.AndroidEvent
import app.gamenative.events.SteamEvent
import app.gamenative.service.SteamService
import app.gamenative.service.steamguard.SteamGuardHandler
import app.gamenative.service.steamguard.SteamGuardKind
import app.gamenative.service.steamguard.SteamGuardPrompt
import app.gamenative.ui.data.UserLoginState
import app.gamenative.PrefManager
import com.posthog.PostHog
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class UserLoginViewModel : ViewModel() {
    private val _loginState = MutableStateFlow(UserLoginState())
    val loginState: StateFlow<UserLoginState> = _loginState.asStateFlow()

    private val _snackEvents = Channel<String>()
    val snackEvents = _snackEvents.receiveAsFlow()

    private val submitChannel = Channel<String>()

    private val guardHandler = object : SteamGuardHandler {
        override fun onGuardRequired(prompt: SteamGuardPrompt) {
            Timber.tag("UserLoginViewModel").i("Steam Guard required: ${prompt.kind}")
            _loginState.update { currentState ->
                currentState.copy(
                    loginResult = when (prompt.kind) {
                        SteamGuardKind.DeviceCode -> LoginResult.DeviceAuth
                        SteamGuardKind.EmailCode -> LoginResult.EmailAuth
                        SteamGuardKind.DeviceConfirmation,
                        SteamGuardKind.EmailConfirmation -> LoginResult.DeviceConfirm
                    },
                    loginScreen = LoginScreen.TWO_FACTOR,
                    isLoggingIn = false,
                    email = prompt.email,
                    previousCodeIncorrect = prompt.previousCodeIncorrect,
                    deviceConfirmationAvailable = prompt.deviceConfirmationAvailable,
                    emailConfirmation = prompt.kind == SteamGuardKind.EmailConfirmation,
                    twoFactorCode = if (prompt.previousCodeIncorrect) "" else currentState.twoFactorCode,
                    lastTwoFactorMethod = when (prompt.kind) {
                        SteamGuardKind.DeviceCode -> "authenticator_code"
                        SteamGuardKind.EmailCode -> "email_code"
                        SteamGuardKind.DeviceConfirmation -> "steam_guard"
                        SteamGuardKind.EmailConfirmation -> "email_confirmation"
                    },
                )
            }
        }

        override suspend fun awaitCode(): String = submitChannel.receive()
    }

    private val onSteamConnected: (SteamEvent.Connected) -> Unit = {
        Timber.i("Received is connected")
        // Only handle auto-login state, connection state is managed by MainViewModel
        if (it.isAutoLoggingIn) {
            _loginState.update { currentState ->
                currentState.copy(isLoggingIn = true, isSteamConnected = true,)
            }
        }
    }

    private val onSteamDisconnected: (SteamEvent.Disconnected) -> Unit = {
        Timber.tag("UserLoginViewModel").i("Received disconnected from Steam")
        _loginState.update { currentState ->
            currentState.copy(isSteamConnected = false)
        }
    }

    private val onRemoteDisconnected: (SteamEvent.RemotelyDisconnected) -> Unit = {
        Timber.tag("UserLoginViewModel").i("Disconnected from steam remotely")
        _loginState.update { it.copy(isSteamConnected = false) }
    }

    private val onLogonStarted: (SteamEvent.LogonStarted) -> Unit = {
        _loginState.update { currentState ->
            currentState.copy(isLoggingIn = true)
        }
    }

    private val onLogonEnded: (SteamEvent.LogonEnded) -> Unit = {
        Timber.tag("UserLoginViewModel").i("Received login result: ${it.loginResult}")
        val prevState = _loginState.value
        _loginState.update { currentState ->
            currentState.copy(
                isLoggingIn = false,
                loginResult = it.loginResult,
                loginScreen = if (
                    it.loginResult == LoginResult.Failed &&
                    currentState.loginScreen == LoginScreen.TWO_FACTOR
                ) {
                    LoginScreen.QR
                } else {
                    currentState.loginScreen
                },
                previousCodeIncorrect = false,
                twoFactorCode = "",
            )
        }

        // PostHog logging
        val method = when (prevState.loginScreen) {
            LoginScreen.QR -> "qr"
            LoginScreen.TWO_FACTOR -> prevState.lastTwoFactorMethod ?: "unknown_2fa"
            LoginScreen.CREDENTIAL -> "password"
        }

        if (it.loginResult == LoginResult.Success) {
            if (PrefManager.usageAnalyticsEnabled) {
                PostHog.capture(
                    event = "login_success",
                    properties = mapOf("method" to method),
                )
            }
        } else if (it.loginResult == LoginResult.Failed) {
            if (PrefManager.usageAnalyticsEnabled) {
                PostHog.capture(
                    event = "login_failed",
                    properties = mapOf(
                        "method" to method,
                        "reason" to (it.message ?: "unknown"),
                    ),
                )
            }
            it.message?.let(::showSnack)
        }
    }

    private val onBackPressed: (AndroidEvent.BackPressed) -> Unit = {
        val currentLoginScreen = _loginState.value.loginScreen
        if (currentLoginScreen == LoginScreen.TWO_FACTOR) {
            SteamService.cancelCredentialLogin()
            _loginState.update { currentState ->
                currentState.copy(loginScreen = LoginScreen.CREDENTIAL, isLoggingIn = false)
            }
        } else if (currentLoginScreen == LoginScreen.QR) {
            _loginState.update { currentState ->
                currentState.copy(loginScreen = LoginScreen.CREDENTIAL)
            }
        }
        // From credential screen, back press is handled by the system (exits app)
    }

    private val onQrChallengeReceived: (SteamEvent.QrChallengeReceived) -> Unit = { event ->
        _loginState.update { currentState ->
            currentState.copy(qrCode = event.challengeUrl, isQrFailed = false)
        }
    }

    private val onQrAuthEnded: (SteamEvent.QrAuthEnded) -> Unit = {
        _loginState.update { currentState ->
            currentState.copy(isQrFailed = !it.success, qrCode = null)
        }
    }

    private val onLoggedOut: (SteamEvent.LoggedOut) -> Unit = {
        Timber.tag("UserLoginViewModel").i("Received logged out")
        _loginState.update {
            it.copy(
                isSteamConnected = false,
                isLoggingIn = false,
                isQrFailed = false,
                loginResult = LoginResult.Failed,
                loginScreen = LoginScreen.CREDENTIAL,
            )
        }
    }

    init {
        Timber.tag("UserLoginViewModel").d("init")

        PluviaApp.events.on<SteamEvent.Connected, Unit>(onSteamConnected)
        PluviaApp.events.on<SteamEvent.LogonStarted, Unit>(onLogonStarted)
        PluviaApp.events.on<SteamEvent.LogonEnded, Unit>(onLogonEnded)
        PluviaApp.events.on<AndroidEvent.BackPressed, Unit>(onBackPressed)
        PluviaApp.events.on<SteamEvent.QrChallengeReceived, Unit>(onQrChallengeReceived)
        PluviaApp.events.on<SteamEvent.QrAuthEnded, Unit>(onQrAuthEnded)
        PluviaApp.events.on<SteamEvent.LoggedOut, Unit>(onLoggedOut)

        val isLoggedIn = SteamService.isLoggedIn
        Timber.d("Logged in? $isLoggedIn")

        val isSteamConnected = SteamService.isConnected
        Timber.tag("UserLoginViewModel").d("Logged in? $isLoggedIn")
        if (isLoggedIn) {
            _loginState.update {
                it.copy(isLoggingIn = true, isQrFailed = false, loginResult = LoginResult.Success)
            }
        }
    }

    override fun onCleared() {
        Timber.tag("UserLoginViewModel").d("onCleared")

        PluviaApp.events.off<SteamEvent.Connected, Unit>(onSteamConnected)
        PluviaApp.events.off<SteamEvent.LogonStarted, Unit>(onLogonStarted)
        PluviaApp.events.off<SteamEvent.LogonEnded, Unit>(onLogonEnded)
        PluviaApp.events.off<AndroidEvent.BackPressed, Unit>(onBackPressed)
        PluviaApp.events.off<SteamEvent.QrChallengeReceived, Unit>(onQrChallengeReceived)
        PluviaApp.events.off<SteamEvent.QrAuthEnded, Unit>(onQrAuthEnded)
        PluviaApp.events.off<SteamEvent.LoggedOut, Unit>(onLoggedOut)

        SteamService.stopLoginWithQr()
        SteamService.cancelCredentialLogin()
    }

    private fun showSnack(message: String) {
        viewModelScope.launch {
            _snackEvents.send(message)
        }
    }

    fun onCredentialLogin() {
        with(_loginState.value) {
            if (username.isBlank() || password.isEmpty() || isLoggingIn) {
                return@with
            }
            SteamService.stopLoginWithQr()
            _loginState.update { currentState ->
                currentState.copy(
                    isLoggingIn = true,
                    previousCodeIncorrect = false,
                    twoFactorCode = "",
                )
            }

            viewModelScope.launch {
                SteamService.startLoginWithCredentials(
                    username = username,
                    password = password,
                    rememberSession = rememberSession,
                    guardHandler = guardHandler,
                )
            }
        }
    }

    fun submit() {
        if (_loginState.value.twoFactorCode.length != 5) {
            return
        }
        viewModelScope.launch {
            submitChannel.send(_loginState.value.twoFactorCode)

            _loginState.update { currentState ->
                currentState.copy(isLoggingIn = true)
            }
        }
    }

    fun onShowLoginScreen(loginScreen: LoginScreen) {
        _loginState.update { currentState ->
            currentState.copy(
                loginScreen = loginScreen,
                isQrFailed = false,
                qrCode = null,
            )
        }

        if (loginScreen == LoginScreen.QR) {
            viewModelScope.launch {
                SteamService.startLoginWithQr()
            }
        } else {
            SteamService.stopLoginWithQr()
        }
    }

    fun onQrRetry() {
        _loginState.update { currentState ->
            currentState.copy(isQrFailed = false, qrCode = null)
        }
        viewModelScope.launch {
            SteamService.startLoginWithQr()
        }
    }

    fun setUsername(username: String) {
        _loginState.update { currentState ->
            currentState.copy(username = username)
        }
    }

    fun setPassword(password: String) {
        _loginState.update { currentState ->
            currentState.copy(password = password)
        }
    }

    fun setRememberSession(rememberPass: Boolean) {
        _loginState.update { currentState ->
            currentState.copy(rememberSession = rememberPass)
        }
    }

    fun setTwoFactorCode(twoFactorCode: String) {
        _loginState.update { currentState ->
            currentState.copy(twoFactorCode = twoFactorCode)
        }
    }

    fun retryConnection(context: Context) {
        // Reset error/login state if needed
        _loginState.update { currentState ->
            currentState.copy(
                isLoggingIn = false,
                loginResult = LoginResult.Failed,
                isSteamConnected = false,
                isQrFailed = false,
                qrCode = null
            )
        }
        // Restart the SteamService
        viewModelScope.launch {
            try {
                val intent = android.content.Intent(context, app.gamenative.service.SteamService::class.java)
                context.startForegroundService(intent)
            } catch (e: Exception) {
                Timber.tag("UserLoginViewModel").e(e, "Failed to restart SteamService in retryConnection")
                showSnack("Failed to restart Steam connection: ${e.localizedMessage}")
            }
        }
    }
}
