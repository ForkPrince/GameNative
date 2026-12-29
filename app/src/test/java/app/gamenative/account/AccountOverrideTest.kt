package app.gamenative.account

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountOverrideTest {

    @Test
    fun accountIsRemoved() {
        assertTrue(AccountOverride.REMOVED)
    }

    @Test
    fun nobodyCountsAsSignedIn() {
        assertFalse(AccountOverride.signedIn(actual = false))
        assertFalse(AccountOverride.signedIn(actual = true))
    }

    @Test
    fun accountUiIsNeverShown() {
        assertFalse(AccountOverride.showAccountUi())
    }
}
