package app.gamenative.service.steamguard

import android.content.Context
import app.gamenative.R
import `in`.dragonbra.javasteam.steam.authentication.AuthenticationException
import java.io.IOException

enum class SteamLoginError {
    InvalidCredentials,
    IncorrectCode,
    GuardRequired,
    RateLimited,
    Expired,
    AccountRestricted,
    Network,
    Unknown,
}

object SteamLoginErrors {
    fun kindFor(resultName: String?): SteamLoginError = when (resultName) {
        "InvalidPassword", "IllegalPassword", "PasswordUnset", "RequirePasswordReEntry" ->
            SteamLoginError.InvalidCredentials

        "TwoFactorCodeMismatch", "InvalidLoginAuthCode", "ExpiredLoginAuthCode" ->
            SteamLoginError.IncorrectCode

        "AccountLoginDeniedNeedTwoFactor", "AccountLogonDenied", "AccountLogonDeniedNoMail",
        "AccountLogonDeniedVerifiedEmailRequired" ->
            SteamLoginError.GuardRequired

        "RateLimitExceeded", "TooManyFailedLogins", "AccountLoginDeniedThrottle" ->
            SteamLoginError.RateLimited

        "Expired", "FileNotFound" -> SteamLoginError.Expired

        "AccessDenied", "ParentalControlRestricted", "Revoked", "CachedCredentialInvalid" ->
            SteamLoginError.AccountRestricted

        "NoConnection", "Timeout", "ConnectFailed", "ServiceUnavailable", "TryAnotherCM" ->
            SteamLoginError.Network

        else -> SteamLoginError.Unknown
    }

    fun isIncorrectCode(resultName: String?): Boolean =
        kindFor(resultName) == SteamLoginError.IncorrectCode

    fun message(context: Context, error: Throwable): String {
        val kind = when (error) {
            is AuthenticationException -> kindFor(error.result?.name)
            is IOException -> SteamLoginError.Network
            else -> SteamLoginError.Unknown
        }
        val resource = when (kind) {
            SteamLoginError.InvalidCredentials -> R.string.steam_login_invalid_credentials
            SteamLoginError.IncorrectCode -> R.string.steam_login_incorrect_code
            SteamLoginError.GuardRequired -> R.string.steam_login_guard_required
            SteamLoginError.RateLimited -> R.string.steam_login_rate_limited
            SteamLoginError.Expired -> R.string.steam_login_expired
            SteamLoginError.AccountRestricted -> R.string.steam_login_account_restricted
            SteamLoginError.Network -> R.string.steam_login_network_error
            SteamLoginError.Unknown -> R.string.steam_login_unknown_error
        }
        val detail = (error as? AuthenticationException)?.result?.name
        return if (kind == SteamLoginError.Unknown && detail != null) {
            "${context.getString(resource)} ($detail)"
        } else {
            context.getString(resource)
        }
    }
}
