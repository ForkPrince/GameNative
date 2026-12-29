package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertFalse
import org.junit.Test

class PrefManagerHideFullscreenDownloadProgressDefaultsTest {

    @Test
    fun hideFullscreenDownloadProgressDefaultsToFalse() {
        installFakePrefManager(FakeDataStore()).use {
            assertFalse(PrefManager.hideFullscreenDownloadProgress)
        }
    }

    @Test
    fun explicitlyEnabledHideFullscreenDownloadProgressIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.hideFullscreenDownloadProgress = true
            awaitUntil { PrefManager.hideFullscreenDownloadProgress }
        }
    }
}
