package app.gamenative.service.steamguard

import org.junit.Assert.assertEquals
import org.junit.Test

class SteamPasswordCandidatesTest {
    @Test
    fun shortPasswordUnchanged() {
        assertEquals(listOf("Secret1!"), SteamPasswordCandidates.candidates("Secret1!"))
    }

    @Test
    fun pastedWhitespaceTrimmed() {
        assertEquals(listOf("Secret1!"), SteamPasswordCandidates.candidates("  Secret1!\n"))
    }

    @Test
    fun exactlyAtLimitUnchanged() {
        val password = "A".repeat(64)
        assertEquals(listOf(password), SteamPasswordCandidates.candidates(password))
    }

    @Test
    fun overLimitTriesSteamTruncationLengths() {
        val password = "A".repeat(64) + "B".repeat(64)
        assertEquals(
            listOf("A".repeat(64), "A".repeat(63)),
            SteamPasswordCandidates.candidates(password),
        )
    }

    @Test
    fun justOverLimit() {
        val password = "A".repeat(65)
        assertEquals(
            listOf("A".repeat(64), "A".repeat(63)),
            SteamPasswordCandidates.candidates(password),
        )
    }

    @Test
    fun unicodeTruncatesByCharacter() {
        val password = "ä".repeat(128)
        val candidates = SteamPasswordCandidates.candidates(password)
        assertEquals(listOf(64, 63), candidates.map { it.length })
    }
}
