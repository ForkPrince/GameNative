package app.gamenative.billing

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PremiumOverrideTest {

    @Test
    fun premiumIsRemoved() {
        assertTrue(PremiumOverride.REMOVED)
    }

    @Test
    fun everyUserCountsAsMember() {
        assertTrue(PremiumOverride.member(actual = false))
        assertTrue(PremiumOverride.member(actual = true))
    }

    @Test
    fun premiumUiIsNeverShown() {
        assertFalse(PremiumOverride.showPremiumUi())
    }
}
