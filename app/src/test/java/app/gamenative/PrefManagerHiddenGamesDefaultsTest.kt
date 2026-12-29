package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertFalse
import org.junit.Test

class PrefManagerHiddenGamesDefaultsTest {

    @Test
    fun showHiddenGamesByDefaultDefaultsToFalse() {
        installFakePrefManager(FakeDataStore()).use {
            assertFalse(PrefManager.showHiddenGamesByDefault)
        }
    }

    @Test
    fun explicitlyEnabledShowHiddenGamesByDefaultIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.showHiddenGamesByDefault = true
            awaitUntil { PrefManager.showHiddenGamesByDefault }
        }
    }
}
