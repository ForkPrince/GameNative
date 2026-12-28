package app.gamenative.service.steamguard

import `in`.dragonbra.javasteam.enums.EResult
import `in`.dragonbra.javasteam.protobufs.steamclient.SteammessagesAuthSteamclient.CAuthentication_AllowedConfirmation
import `in`.dragonbra.javasteam.protobufs.steamclient.SteammessagesAuthSteamclient.EAuthSessionGuardType
import `in`.dragonbra.javasteam.steam.authentication.AuthPollResult
import `in`.dragonbra.javasteam.steam.authentication.AuthSessionDetails
import `in`.dragonbra.javasteam.steam.authentication.AuthenticationException
import `in`.dragonbra.javasteam.steam.authentication.CredentialsAuthSession
import `in`.dragonbra.javasteam.steam.authentication.SteamAuthentication
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.future.await
import timber.log.Timber

enum class SteamGuardKind {
    DeviceCode,
    EmailCode,
    DeviceConfirmation,
    EmailConfirmation,
}

data class SteamGuardPrompt(
    val kind: SteamGuardKind,
    val email: String? = null,
    val deviceConfirmationAvailable: Boolean = false,
    val previousCodeIncorrect: Boolean = false,
) {
    val acceptsCode: Boolean
        get() = kind == SteamGuardKind.DeviceCode || kind == SteamGuardKind.EmailCode
}

data class SteamGuardConfirmation(
    val typeName: String,
    val associatedMessage: String? = null,
)

object SteamGuardPrompts {
    fun from(confirmations: List<SteamGuardConfirmation>): SteamGuardPrompt? {
        val deviceConfirmation = confirmations.any { it.typeName.endsWith("DeviceConfirmation") }
        val deviceCode = confirmations.firstOrNull { it.typeName.endsWith("DeviceCode") }
        if (deviceCode != null) {
            return SteamGuardPrompt(
                kind = SteamGuardKind.DeviceCode,
                deviceConfirmationAvailable = deviceConfirmation,
            )
        }
        val emailCode = confirmations.firstOrNull { it.typeName.endsWith("EmailCode") }
        if (emailCode != null) {
            return SteamGuardPrompt(
                kind = SteamGuardKind.EmailCode,
                email = emailCode.associatedMessage,
                deviceConfirmationAvailable = deviceConfirmation,
            )
        }
        if (deviceConfirmation) {
            return SteamGuardPrompt(kind = SteamGuardKind.DeviceConfirmation)
        }
        if (confirmations.any { it.typeName.endsWith("EmailConfirmation") }) {
            return SteamGuardPrompt(kind = SteamGuardKind.EmailConfirmation)
        }
        return null
    }

    fun requiresGuard(confirmations: List<SteamGuardConfirmation>): Boolean =
        confirmations.none { it.typeName.endsWith("None") } &&
            confirmations.none { it.typeName.endsWith("MachineToken") }
}

interface SteamGuardHandler {
    fun onGuardRequired(prompt: SteamGuardPrompt)

    suspend fun awaitCode(): String
}

data class SteamGuardLoginResult(
    val clientId: Long,
    val pollResult: AuthPollResult,
)

class SteamGuardLogin(
    private val authentication: SteamAuthentication,
    private val handler: SteamGuardHandler,
) {
    suspend fun login(details: AuthSessionDetails): SteamGuardLoginResult {
        val session = authentication.beginAuthSessionViaCredentials(details).await()
        val confirmations = session.allowedConfirmations.map { it.toSteamGuardConfirmation() }
        Timber.tag(TAG).i(
            "Steam auth session started, confirmations: %s",
            confirmations.joinToString { it.typeName },
        )
        val prompt = SteamGuardPrompts.from(confirmations)
        if (prompt == null && SteamGuardPrompts.requiresGuard(confirmations)) {
            throw AuthenticationException(
                "Unsupported Steam Guard confirmation: ${confirmations.joinToString { it.typeName }}",
            )
        }
        val pollResult = awaitResult(session, prompt)
        return SteamGuardLoginResult(session.clientID, pollResult)
    }

    private suspend fun awaitResult(
        session: CredentialsAuthSession,
        prompt: SteamGuardPrompt?,
    ): AuthPollResult = coroutineScope {
        var codeJob = if (prompt?.acceptsCode == true) {
            handler.onGuardRequired(prompt)
            async { submitCodes(session, prompt) }
        } else {
            prompt?.let(handler::onGuardRequired)
            null
        }
        val intervalMs = (session.pollingInterval * 1000).toLong().coerceIn(1000L, 10000L)
        val deadline = System.currentTimeMillis() + SESSION_TIMEOUT_MS
        while (true) {
            if (codeJob?.isCompleted == true) {
                codeJob.await()
                codeJob = null
            }
            session.pollAuthSessionStatus().await()?.let { return@coroutineScope it }
            if (System.currentTimeMillis() >= deadline) {
                throw AuthenticationException("Steam sign-in timed out", EResult.Expired)
            }
            delay(intervalMs)
        }
        @Suppress("UNREACHABLE_CODE")
        throw AuthenticationException("Steam sign-in timed out", EResult.Expired)
    }

    private suspend fun submitCodes(
        session: CredentialsAuthSession,
        prompt: SteamGuardPrompt,
    ) {
        val codeType = when (prompt.kind) {
            SteamGuardKind.DeviceCode -> EAuthSessionGuardType.k_EAuthSessionGuardType_DeviceCode
            SteamGuardKind.EmailCode -> EAuthSessionGuardType.k_EAuthSessionGuardType_EmailCode
            else -> return
        }
        var currentPrompt = prompt
        while (true) {
            val code = handler.awaitCode().trim().uppercase()
            if (code.isEmpty()) {
                continue
            }
            try {
                session.sendSteamGuardCode(code, codeType).await()
                return
            } catch (e: AuthenticationException) {
                if (!SteamLoginErrors.isIncorrectCode(e.result?.name)) {
                    throw e
                }
                currentPrompt = currentPrompt.copy(previousCodeIncorrect = true)
                handler.onGuardRequired(currentPrompt)
            }
        }
    }

    private companion object {
        const val TAG = "SteamGuardLogin"
        const val SESSION_TIMEOUT_MS = 10 * 60 * 1000L
    }
}

fun CAuthentication_AllowedConfirmation.toSteamGuardConfirmation(): SteamGuardConfirmation =
    SteamGuardConfirmation(confirmationType.name, associatedMessage)
