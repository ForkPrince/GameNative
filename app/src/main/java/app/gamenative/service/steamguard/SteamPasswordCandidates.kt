package app.gamenative.service.steamguard

object SteamPasswordCandidates {
    const val STEAM_PASSWORD_MAX_LENGTH = 64

    fun candidates(password: String): List<String> {
        val trimmed = password.trim()
        if (trimmed.length <= STEAM_PASSWORD_MAX_LENGTH) {
            return listOf(trimmed)
        }
        return listOf(
            trimmed.take(STEAM_PASSWORD_MAX_LENGTH),
            trimmed.take(STEAM_PASSWORD_MAX_LENGTH - 1),
        ).distinct()
    }
}
