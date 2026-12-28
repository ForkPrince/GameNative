package app.gamenative.service.steamguard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SteamGuardLoginTest {
    private fun confirmation(name: String, message: String? = null) =
        SteamGuardConfirmation("k_EAuthSessionGuardType_$name", message)

    @Test
    fun deviceCodePreferredOverDeviceConfirmation() {
        val prompt = SteamGuardPrompts.from(
            listOf(confirmation("DeviceConfirmation"), confirmation("DeviceCode")),
        )
        assertEquals(SteamGuardKind.DeviceCode, prompt?.kind)
        assertTrue(prompt?.deviceConfirmationAvailable == true)
        assertTrue(prompt?.acceptsCode == true)
    }

    @Test
    fun emailCodeCarriesAssociatedMessage() {
        val prompt = SteamGuardPrompts.from(
            listOf(confirmation("EmailCode", "user@example.com")),
        )
        assertEquals(SteamGuardKind.EmailCode, prompt?.kind)
        assertEquals("user@example.com", prompt?.email)
        assertFalse(prompt?.deviceConfirmationAvailable == true)
    }

    @Test
    fun deviceConfirmationOnly() {
        val prompt = SteamGuardPrompts.from(listOf(confirmation("DeviceConfirmation")))
        assertEquals(SteamGuardKind.DeviceConfirmation, prompt?.kind)
        assertFalse(prompt?.acceptsCode == true)
    }

    @Test
    fun emailConfirmationOnly() {
        val prompt = SteamGuardPrompts.from(listOf(confirmation("EmailConfirmation")))
        assertEquals(SteamGuardKind.EmailConfirmation, prompt?.kind)
    }

    @Test
    fun noGuardNeeded() {
        assertNull(SteamGuardPrompts.from(listOf(confirmation("None"))))
        assertFalse(SteamGuardPrompts.requiresGuard(listOf(confirmation("None"))))
        assertFalse(SteamGuardPrompts.requiresGuard(listOf(confirmation("MachineToken"))))
        assertTrue(SteamGuardPrompts.requiresGuard(listOf(confirmation("Unknown"))))
    }

    @Test
    fun errorMappingKeepsGuardSeparateFromPassword() {
        assertEquals(
            SteamLoginError.InvalidCredentials,
            SteamLoginErrors.kindFor("InvalidPassword"),
        )
        assertEquals(
            SteamLoginError.GuardRequired,
            SteamLoginErrors.kindFor("AccountLoginDeniedNeedTwoFactor"),
        )
        assertEquals(
            SteamLoginError.IncorrectCode,
            SteamLoginErrors.kindFor("TwoFactorCodeMismatch"),
        )
        assertEquals(
            SteamLoginError.IncorrectCode,
            SteamLoginErrors.kindFor("InvalidLoginAuthCode"),
        )
        assertEquals(
            SteamLoginError.RateLimited,
            SteamLoginErrors.kindFor("RateLimitExceeded"),
        )
        assertEquals(SteamLoginError.Expired, SteamLoginErrors.kindFor("Expired"))
        assertEquals(SteamLoginError.Unknown, SteamLoginErrors.kindFor("SomethingElse"))
        assertEquals(SteamLoginError.Unknown, SteamLoginErrors.kindFor(null))
    }

    @Test
    fun incorrectCodeDetection() {
        assertTrue(SteamLoginErrors.isIncorrectCode("TwoFactorCodeMismatch"))
        assertTrue(SteamLoginErrors.isIncorrectCode("ExpiredLoginAuthCode"))
        assertFalse(SteamLoginErrors.isIncorrectCode("InvalidPassword"))
        assertFalse(SteamLoginErrors.isIncorrectCode("Expired"))
    }
}
