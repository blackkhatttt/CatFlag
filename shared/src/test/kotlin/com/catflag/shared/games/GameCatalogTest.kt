package com.catflag.shared.games

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameCatalogTest {
    @Test
    fun catalogIdsAreUnique() {
        val ids = GameCatalog.modules.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun robloxIsTheOnlyInitiallyActiveGameModule() {
        assertEquals(
            listOf("roblox"),
            GameCatalog.modules.filter { it.status == GameModuleStatus.ACTIVE }.map { it.id }
        )
    }

    @Test
    fun escapeTheBackroomsIsDiscoverableButNotClaimedAsImplemented() {
        val game = GameCatalog.findById("escape-the-backrooms")
        assertNotNull(game)
        assertEquals(GameModuleStatus.PLANNED, game?.status)
        assertTrue(game?.availableCapabilities.isNullOrEmpty())
        assertFalse(game?.plannedCapabilities.isNullOrEmpty())
    }

    @Test
    fun searchFindsGamesByNameAndCategory() {
        assertEquals("Escape the Backrooms", GameCatalog.search("backrooms").single().name)
        assertTrue(GameCatalog.search("Horror").size >= 3)
    }

    @Test
    fun unknownGameReturnsNull() {
        assertNull(GameCatalog.findById("not-a-real-game"))
    }
}
