package com.catflag.shared.fflags

import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class FlagValidatorTest {
    @Test
    fun acceptsBooleanValuesIgnoringCase() {
        assertTrue(FlagValidator.validate(FlagEntry("TestFlag", "true", FlagType.BOOLEAN)).isEmpty())
        assertTrue(FlagValidator.validate(FlagEntry("TestFlag", "FALSE", FlagType.BOOLEAN)).isEmpty())
    }

    @Test
    fun rejectsInvalidBooleanValues() {
        assertFalse(FlagValidator.validate(FlagEntry("TestFlag", "yes", FlagType.BOOLEAN)).isEmpty())
    }

    @Test
    fun rejectsBlankNames() {
        assertFalse(FlagValidator.validate(FlagEntry("  ", "value", FlagType.STRING)).isEmpty())
    }

    @Test
    fun acceptsValidIntegers() {
        assertTrue(FlagValidator.validate(FlagEntry("TestFlag", "-42", FlagType.INTEGER)).isEmpty())
    }

    @Test
    fun rejectsInvalidAndOverflowingIntegers() {
        assertFalse(FlagValidator.validate(FlagEntry("TestFlag", "4.2", FlagType.INTEGER)).isEmpty())
        assertFalse(FlagValidator.validate(FlagEntry("TestFlag", "999999999999999999999999", FlagType.INTEGER)).isEmpty())
    }

    @Test
    fun acceptsFiniteDecimals() {
        assertTrue(FlagValidator.validate(FlagEntry("TestFlag", "3.14159", FlagType.DECIMAL)).isEmpty())
    }

    @Test
    fun rejectsNonFiniteDecimals() {
        assertFalse(FlagValidator.validate(FlagEntry("TestFlag", "NaN", FlagType.DECIMAL)).isEmpty())
        assertFalse(FlagValidator.validate(FlagEntry("TestFlag", "Infinity", FlagType.DECIMAL)).isEmpty())
    }
}
