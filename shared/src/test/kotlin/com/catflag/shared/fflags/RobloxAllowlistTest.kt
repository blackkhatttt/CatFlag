package com.catflag.shared.fflags

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RobloxAllowlistTest {
    @Test
    fun catalogContainsOnlyUniqueNamedEntries() {
        val names = RobloxAllowlist.entries.map { it.name }

        assertEquals(18, names.size)
        assertEquals(names.size, names.distinct().size)
        assertTrue(names.all { it.isNotBlank() })
    }

    @Test
    fun catalogUsesOnlyPublishedCategories() {
        val categories = RobloxAllowlist.entries.map { it.category }.toSet()

        assertEquals(setOf("Geometry", "Rendering", "User Interface"), categories)
        assertFalse(RobloxAllowlist.entries.any { it.name.isBlank() })
    }

    @Test
    fun catalogDoesNotInventRecommendedValues() {
        assertTrue(RobloxAllowlist.entries.all { it.description.isNotBlank() })
        assertTrue(RobloxAllowlist.SOURCE_URL.startsWith("https://devforum.roblox.com/"))
        assertEquals("2026-11-29", RobloxAllowlist.REVIEWED_ON)
    }
}
