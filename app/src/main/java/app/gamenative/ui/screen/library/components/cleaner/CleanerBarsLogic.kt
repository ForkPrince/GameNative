package app.gamenative.ui.screen.library.components.cleaner

import app.gamenative.ui.enums.LibraryTab

enum class CleanerFaceButton {
    A,
    B,
    X,
    Y,
}

sealed interface CleanerDropdownEntry {
    data class Source(val tab: LibraryTab, val count: Int?) : CleanerDropdownEntry

    data object Divider : CleanerDropdownEntry

    data object Filters : CleanerDropdownEntry
}

fun cleanerSwappedFaceButton(button: CleanerFaceButton, swapFaceButtons: Boolean): CleanerFaceButton =
    if (!swapFaceButtons) {
        button
    } else {
        when (button) {
            CleanerFaceButton.A -> CleanerFaceButton.B
            CleanerFaceButton.B -> CleanerFaceButton.A
            CleanerFaceButton.X -> CleanerFaceButton.Y
            CleanerFaceButton.Y -> CleanerFaceButton.X
        }
    }

fun cleanerSourceCount(tab: LibraryTab, tabCounts: Map<LibraryTab, Int>): Int? =
    if (tab == LibraryTab.RECOMMENDED) {
        null
    } else {
        tabCounts[tab]?.takeIf { it > 0 }
    }

fun cleanerDropdownEntries(
    tabs: List<LibraryTab>,
    tabCounts: Map<LibraryTab, Int>,
): List<CleanerDropdownEntry> {
    val entries = mutableListOf<CleanerDropdownEntry>()
    tabs.forEachIndexed { index, tab ->
        entries += CleanerDropdownEntry.Source(tab, cleanerSourceCount(tab, tabCounts))
        if (tab == LibraryTab.FAVORITES && index < tabs.lastIndex) {
            entries += CleanerDropdownEntry.Divider
        }
    }
    if (entries.isNotEmpty() && entries.last() != CleanerDropdownEntry.Divider) {
        entries += CleanerDropdownEntry.Divider
    }
    entries += CleanerDropdownEntry.Filters
    return entries
}

fun cleanerFramePadding(frameEdgeDp: Int, insetDp: Int, minimumDp: Int): Int =
    maxOf(minimumDp, frameEdgeDp - insetDp)
