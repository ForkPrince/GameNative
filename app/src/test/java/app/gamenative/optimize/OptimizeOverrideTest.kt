package app.gamenative.optimize

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OptimizeOverrideTest {

    @Test
    fun optimizeButtonIsRemoved() {
        assertTrue(OptimizeOverride.BUTTON_REMOVED)
    }

    @Test
    fun optimizeButtonIsNeverShown() {
        assertFalse(OptimizeOverride.showOptimizeButton())
    }
}
