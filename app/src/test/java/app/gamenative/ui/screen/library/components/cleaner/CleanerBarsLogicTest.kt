package app.gamenative.ui.screen.library.components.cleaner

import app.gamenative.ui.enums.LibraryTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CleanerBarsLogicTest {

    @Test
    fun faceButtonsSwapInPairs() {
        assertEquals(CleanerFaceButton.Y, cleanerSwappedFaceButton(CleanerFaceButton.Y, false))
        assertEquals(CleanerFaceButton.X, cleanerSwappedFaceButton(CleanerFaceButton.Y, true))
        assertEquals(CleanerFaceButton.A, cleanerSwappedFaceButton(CleanerFaceButton.B, true))
        assertEquals(CleanerFaceButton.B, cleanerSwappedFaceButton(CleanerFaceButton.A, true))
        assertEquals(CleanerFaceButton.Y, cleanerSwappedFaceButton(CleanerFaceButton.X, true))
    }

    @Test
    fun countsShowOnlyWhenPositiveAndNeverForRecommended() {
        val counts = mapOf(
            LibraryTab.ALL to 442,
            LibraryTab.STEAM to 442,
            LibraryTab.GOG to 0,
            LibraryTab.RECOMMENDED to 12,
        )
        assertEquals(442, cleanerSourceCount(LibraryTab.ALL, counts))
        assertNull(cleanerSourceCount(LibraryTab.GOG, counts))
        assertNull(cleanerSourceCount(LibraryTab.EPIC, counts))
        assertNull(cleanerSourceCount(LibraryTab.RECOMMENDED, counts))
    }

    @Test
    fun dropdownRowsFollowVisibleTabsWithDividersAndFiltersLast() {
        val tabs = listOf(
            LibraryTab.RECOMMENDED,
            LibraryTab.ALL,
            LibraryTab.FAVORITES,
            LibraryTab.STEAM,
            LibraryTab.LOCAL,
        )
        val entries = cleanerDropdownEntries(tabs, mapOf(LibraryTab.ALL to 3))
        assertEquals(
            listOf(
                CleanerDropdownEntry.Source(LibraryTab.RECOMMENDED, null),
                CleanerDropdownEntry.Source(LibraryTab.ALL, 3),
                CleanerDropdownEntry.Source(LibraryTab.FAVORITES, null),
                CleanerDropdownEntry.Divider,
                CleanerDropdownEntry.Source(LibraryTab.STEAM, null),
                CleanerDropdownEntry.Source(LibraryTab.LOCAL, null),
                CleanerDropdownEntry.Divider,
                CleanerDropdownEntry.Filters,
            ),
            entries,
        )
    }

    @Test
    fun dropdownWithoutStoresAfterFavoritesHasSingleDivider() {
        val entries = cleanerDropdownEntries(
            listOf(LibraryTab.ALL, LibraryTab.FAVORITES),
            emptyMap(),
        )
        assertEquals(
            listOf(
                CleanerDropdownEntry.Source(LibraryTab.ALL, null),
                CleanerDropdownEntry.Source(LibraryTab.FAVORITES, null),
                CleanerDropdownEntry.Divider,
                CleanerDropdownEntry.Filters,
            ),
            entries,
        )
    }

    @Test
    fun framePaddingSubtractsInsetWithFloor() {
        assertEquals(66, cleanerFramePadding(66, 0, 12))
        assertEquals(12, cleanerFramePadding(66, 63, 12))
        assertEquals(28, cleanerFramePadding(28, 0, 12))
        assertEquals(12, cleanerFramePadding(28, 63, 12))
        assertEquals(20, cleanerFramePadding(20, 0, 8))
        assertEquals(8, cleanerFramePadding(20, 24, 8))
    }
}
