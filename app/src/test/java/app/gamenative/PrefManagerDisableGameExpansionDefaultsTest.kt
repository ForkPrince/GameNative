package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefManagerDisableGameExpansionDefaultsTest {

    @Test
    fun disableGameExpansionDefaultsToFalse() {
        installFakePrefManager(FakeDataStore()).use {
            assertFalse(PrefManager.disableGameExpansion)
        }
    }

    @Test
    fun explicitlyEnabledDisableGameExpansionIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.disableGameExpansion = true
            awaitUntil { PrefManager.disableGameExpansion }
            assertTrue(PrefManager.disableGameExpansion)
        }
    }
}
