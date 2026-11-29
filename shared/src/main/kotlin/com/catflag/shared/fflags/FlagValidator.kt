package com.catflag.shared.fflags

import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType

object FlagValidator {
    fun validate(flag: FlagEntry): List<String> {
        val errors = mutableListOf<String>()

        if (flag.name.isBlank()) {
            errors += "El nombre de la flag no puede estar vacío."
        }

        when (flag.type) {
            FlagType.BOOLEAN -> {
                if (flag.value.lowercase() !in setOf("true", "false")) {
                    errors += "Se esperaba true o false."
                }
            }
            FlagType.INTEGER -> {
                if (flag.value.toLongOrNull() == null) {
                    errors += "Se esperaba un entero válido."
                }
            }
            FlagType.DECIMAL -> {
                val number = flag.value.toDoubleOrNull()
                if (number == null || !number.isFinite()) {
                    errors += "Se esperaba un número decimal finito."
                }
            }
            FlagType.STRING -> Unit
        }

        return errors
    }
}
