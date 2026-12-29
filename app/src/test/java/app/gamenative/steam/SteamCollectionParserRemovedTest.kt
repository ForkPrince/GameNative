package app.gamenative.steam

import app.gamenative.steam.SteamCollectionParser.RawEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class SteamCollectionParserRemovedTest {
    private fun entry(id: String, json: String) =
        RawEntry(key = "user-collections.$id", value = json, isDeleted = false)

    @Test
    fun removedAppsAreSubtractedFromAdded() {
        val result = SteamCollectionParser.parse(
            listOf(entry("hidden", """{"id":"hidden","name":"Hidden","added":[440,570,730],"removed":[570]}""")),
        )
        assertEquals(1, result.collections.size)
        assertEquals(setOf(440, 730), result.collections.first().appIds)
    }

    @Test
    fun unhiddenGameLeavesTheHiddenCollection() {
        val result = SteamCollectionParser.parse(
            listOf(entry("hidden", """{"id":"hidden","name":"Hidden","added":[440],"removed":[440]}""")),
        )
        assertEquals(emptySet<Int>(), result.collections.first().appIds)
    }

    @Test
    fun missingRemovedKeepsAllAdded() {
        val result = SteamCollectionParser.parse(
            listOf(entry("abc", """{"id":"abc","name":"Favorites","added":[440,570]}""")),
        )
        assertEquals(setOf(440, 570), result.collections.first().appIds)
    }

    @Test
    fun emptyRemovedKeepsAllAdded() {
        val result = SteamCollectionParser.parse(
            listOf(entry("abc", """{"id":"abc","name":"Favorites","added":[440],"removed":[]}""")),
        )
        assertEquals(setOf(440), result.collections.first().appIds)
    }

    @Test
    fun removedAppsNotInAddedAreIgnored() {
        val result = SteamCollectionParser.parse(
            listOf(entry("abc", """{"id":"abc","name":"Favorites","added":[440],"removed":[570]}""")),
        )
        assertEquals(setOf(440), result.collections.first().appIds)
    }

    @Test
    fun nonArrayRemovedIsIgnored() {
        val result = SteamCollectionParser.parse(
            listOf(entry("abc", """{"id":"abc","name":"Favorites","added":[440],"removed":"440"}""")),
        )
        assertEquals(setOf(440), result.collections.first().appIds)
    }
}
