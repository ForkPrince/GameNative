package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefManagerExpandSelectedGameDefaultsTest {

    @Test
    fun expandSelectedGameDefaultsToTrue() {
        installFakePrefManager(FakeDataStore()).use {
            assertTrue(PrefManager.expandSelectedGame)
        }
    }

    @Test
    fun explicitlyDisabledExpandSelectedGameIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.expandSelectedGame = false
            awaitUntil { !PrefManager.expandSelectedGame }
            assertFalse(PrefManager.expandSelectedGame)
        }
    }
}
