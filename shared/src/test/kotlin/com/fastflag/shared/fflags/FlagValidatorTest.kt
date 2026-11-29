package com.catflag.shared.fflags

import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType
import org.junit.Assert.assertTrue
import org.junit.Test

class FlagValidatorTest {
    @Test fun acceptsBooleanValues() {
        assertTrue(FlagValidator.validate(FlagEntry("TestFlag", "true", FlagType.BOOLEAN)).isEmpty())
    }
    @Test fun rejectsInvalidBooleanValues() {
        assertTrue(FlagValidator.validate(FlagEntry("TestFlag", "yes", FlagType.BOOLEAN)).isNotEmpty())
    }
}
