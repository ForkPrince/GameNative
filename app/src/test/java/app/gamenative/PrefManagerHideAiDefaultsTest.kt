package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefManagerHideAiDefaultsTest {

    @Test
    fun hideAiFeaturesDefaultsToTrue() {
        installFakePrefManager(FakeDataStore()).use {
            assertTrue(PrefManager.hideAiFeatures)
        }
    }

    @Test
    fun explicitlyDisabledHideAiFeaturesIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.hideAiFeatures = false
            awaitUntil { !PrefManager.hideAiFeatures }
        }
    }
}
