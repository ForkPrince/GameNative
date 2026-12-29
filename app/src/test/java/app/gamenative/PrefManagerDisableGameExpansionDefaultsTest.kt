package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefManagerDisableGameExpansionDefaultsTest {

    @Test
    fun disableGameExpansionDefaultsToTrue() {
        installFakePrefManager(FakeDataStore()).use {
            assertTrue(PrefManager.disableGameExpansion)
        }
    }

    @Test
    fun explicitlyDisabledDisableGameExpansionIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.disableGameExpansion = false
            awaitUntil { !PrefManager.disableGameExpansion }
            assertFalse(PrefManager.disableGameExpansion)
        }
    }
}
