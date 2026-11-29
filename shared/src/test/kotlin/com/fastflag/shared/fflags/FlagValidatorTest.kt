package com.fastflag.shared.fflags

import com.fastflag.shared.models.FlagEntry
import com.fastflag.shared.models.FlagType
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
