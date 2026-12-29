package app.gamenative.service.steamguard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SteamLoginDiagnosticsTest {
    @Test
    fun describesShapeWithoutValues() {
        val description = SteamLoginDiagnostics.describeAttempt(
            username = "someuser",
            password = "Secret1!",
            guardDataPresent = false,
        )
        assertTrue(description.contains("usernameLength=8"))
        assertTrue(description.contains("passwordLength=8"))
        assertTrue(description.contains("passwordHasSymbol=true"))
        assertTrue(description.contains("passwordHasNonAscii=false"))
        assertTrue(description.contains("guardDataPresent=false"))
        assertFalse(description.contains("someuser"))
        assertFalse(description.contains("Secret1!"))
    }

    @Test
    fun flagsWhitespaceAndNonAscii() {
        val description = SteamLoginDiagnostics.describeAttempt(
            username = "user@example.com",
            password = "päss word ",
            guardDataPresent = true,
        )
        assertTrue(description.contains("usernameLooksLikeEmail=true"))
        assertTrue(description.contains("passwordHasSpace=true"))
        assertTrue(description.contains("passwordHasNonAscii=true"))
        assertTrue(description.contains("passwordTrailingWhitespace=true"))
        assertTrue(description.contains("passwordLength=10"))
        assertTrue(description.contains("passwordUtf8Bytes=11"))
    }

    @Test
    fun describesFailure() {
        val description = SteamLoginDiagnostics.describeFailure(
            stage = "credentials-auth",
            resultName = "InvalidPassword",
            errorClass = "AuthenticationException",
        )
        assertTrue(description.contains("stage=credentials-auth"))
        assertTrue(description.contains("result=InvalidPassword"))
    }
}
