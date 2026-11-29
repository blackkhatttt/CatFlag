package com.catflag.shared.fflags

import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FFlagsManagerTest {
    @Test
    fun upsertAddsAndUpdatesFlagsWithoutCaseSensitiveDuplicates() {
        val manager = FFlagsManager()

        assertTrue(manager.upsert(FlagEntry("TestFlag", "true", FlagType.BOOLEAN)).isEmpty())
        assertTrue(manager.upsert(FlagEntry("testflag", "false", FlagType.BOOLEAN)).isEmpty())

        assertEquals(1, manager.all().size)
        assertEquals("false", manager.all().single().value)
        assertEquals("testflag", manager.all().single().name)
    }

    @Test
    fun invalidFlagsAreNotAdded() {
        val manager = FFlagsManager()

        val errors = manager.upsert(FlagEntry("BadFlag", "not-a-number", FlagType.INTEGER))

        assertTrue(errors.isNotEmpty())
        assertTrue(manager.all().isEmpty())
    }

    @Test
    fun searchMatchesNamesAndCategoriesIgnoringCase() {
        val manager = FFlagsManager(
            listOf(
                FlagEntry("RenderFlag", "true", FlagType.BOOLEAN, "Graphics"),
                FlagEntry("AudioFlag", "false", FlagType.BOOLEAN, "Sound")
            )
        )

        assertEquals("RenderFlag", manager.search("render").single().name)
        assertEquals("AudioFlag", manager.search("SOUND").single().name)
    }

    @Test
    fun removeMatchesNamesIgnoringCase() {
        val manager = FFlagsManager(
            listOf(FlagEntry("RenderFlag", "true", FlagType.BOOLEAN))
        )

        manager.remove("renderflag")

        assertTrue(manager.all().isEmpty())
    }
}
