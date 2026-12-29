package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefManagerHideFullscreenDownloadProgressDefaultsTest {

    @Test
    fun hideFullscreenDownloadProgressDefaultsToTrue() {
        installFakePrefManager(FakeDataStore()).use {
            assertTrue(PrefManager.hideFullscreenDownloadProgress)
        }
    }

    @Test
    fun explicitlyDisabledHideFullscreenDownloadProgressIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.hideFullscreenDownloadProgress = false
            awaitUntil { !PrefManager.hideFullscreenDownloadProgress }
            assertFalse(PrefManager.hideFullscreenDownloadProgress)
        }
    }
}
