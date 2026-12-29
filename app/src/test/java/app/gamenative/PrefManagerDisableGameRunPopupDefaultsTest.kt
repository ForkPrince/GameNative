package app.gamenative

import app.gamenative.utils.FakeDataStore
import app.gamenative.utils.awaitUntil
import app.gamenative.utils.installFakePrefManager
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefManagerDisableGameRunPopupDefaultsTest {

    @Test
    fun disableGameRunPopupDefaultsToTrue() {
        installFakePrefManager(FakeDataStore()).use {
            assertTrue(PrefManager.disableGameRunPopup)
        }
    }

    @Test
    fun explicitlyDisabledDisableGameRunPopupIsKept() {
        installFakePrefManager(FakeDataStore()).use {
            PrefManager.disableGameRunPopup = false
            awaitUntil { !PrefManager.disableGameRunPopup }
        }
    }
}
