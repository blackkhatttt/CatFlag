package com.catflag.shared.fflags

import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

class FastFlagConfigurationTest {
    @Test
    fun exportsOnlyAllowlistedFlagsAsTypedJson() {
        val json = FastFlagConfiguration.exportJson(
            listOf(
                FlagEntry("DFFlagTextureQualityOverrideEnabled", "true", FlagType.BOOLEAN),
                FlagEntry("DFIntTextureQualityOverride", "2", FlagType.INTEGER)
            )
        )
        assertEquals(true, kotlinx.serialization.json.Json.parseToJsonElement(json)
            .jsonObject["DFFlagTextureQualityOverrideEnabled"]?.jsonPrimitive?.booleanOrNull)
        assertEquals(2L, kotlinx.serialization.json.Json.parseToJsonElement(json)
            .jsonObject["DFIntTextureQualityOverride"]?.jsonPrimitive?.longOrNull)
    }

    @Test
    fun rejectsFlagsOutsideAllowlist() {
        assertThrows(IllegalArgumentException::class.java) {
            FastFlagConfiguration.exportJson(
                listOf(FlagEntry("MadeUpFlag", "true", FlagType.BOOLEAN))
            )
        }
    }

    @Test
    fun rejectsWrongTypeValues() {
        assertThrows(IllegalArgumentException::class.java) {
            FastFlagConfiguration.exportJson(
                listOf(FlagEntry("DFIntTextureQualityOverride", "high", FlagType.INTEGER))
            )
        }
    }

    @Test
    fun importsAllowlistedJson() {
        val imported = FastFlagConfiguration.importJson(
            """{"DFFlagTextureQualityOverrideEnabled":true,"DFIntTextureQualityOverride":2}"""
        )
        assertEquals(2, imported.size)
        assertEquals("true", imported.first { it.type == FlagType.BOOLEAN }.value)
    }

    @Test
    fun rejectsUnknownNamesOnImport() {
        assertThrows(IllegalArgumentException::class.java) {
            FastFlagConfiguration.importJson("""{"UnknownFlag":true}""")
        }
    }
}
