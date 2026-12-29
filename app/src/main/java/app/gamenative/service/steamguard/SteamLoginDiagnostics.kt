package app.gamenative.service.steamguard

object SteamLoginDiagnostics {
    fun describeAttempt(username: String, password: String, guardDataPresent: Boolean): String {
        val fields = listOf(
            "usernameLength=${username.length}",
            "usernameLooksLikeEmail=${username.contains('@')}",
            "usernameHasWhitespace=${username.any { it.isWhitespace() }}",
            "usernameHasNonAscii=${username.any { it.code > 127 }}",
            "passwordLength=${password.length}",
            "passwordTrimmedLength=${password.trim().length}",
            "passwordUtf8Bytes=${password.toByteArray(Charsets.UTF_8).size}",
            "passwordHasLower=${password.any { it.isLowerCase() }}",
            "passwordHasUpper=${password.any { it.isUpperCase() }}",
            "passwordHasDigit=${password.any { it.isDigit() }}",
            "passwordHasSymbol=${password.any { !it.isLetterOrDigit() && !it.isWhitespace() && it.code <= 127 }}",
            "passwordHasSpace=${password.any { it == ' ' }}",
            "passwordHasNonAscii=${password.any { it.code > 127 }}",
            "passwordLeadingWhitespace=${password.firstOrNull()?.isWhitespace() == true}",
            "passwordTrailingWhitespace=${password.lastOrNull()?.isWhitespace() == true}",
            "guardDataPresent=$guardDataPresent",
        )
        return "Steam credential login attempt: ${fields.joinToString(" ")}"
    }

    fun describeFailure(stage: String, resultName: String?, errorClass: String): String =
        "Steam credential login failed: stage=$stage result=${resultName ?: "none"} error=$errorClass"
}
