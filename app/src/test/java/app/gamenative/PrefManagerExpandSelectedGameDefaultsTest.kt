package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefManagerExpandSelectedGameDefaultsTest {

    @Test
    fun expandSelectedGameDefaultsToFalse() {
        installFakePrefManager(FakeDataStore()).use {
            assertFalse(PrefManager.expandSelectedGame)
        }
    }

    @Test
    fun explicitlyEnabledExpandSelectedGameIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.expandSelectedGame = true
            awaitUntil { PrefManager.expandSelectedGame }
            assertTrue(PrefManager.expandSelectedGame)
        }
    }
}
