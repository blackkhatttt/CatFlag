package com.fastflag.shared.fflags

import com.fastflag.shared.models.FlagEntry
import com.fastflag.shared.models.FlagType

object FlagValidator {
    fun validate(flag: FlagEntry): List<String> {
        val errors = mutableListOf<String>()
        if (flag.name.isBlank()) errors += "El nombre de la flag no puede estar vacío."
        when (flag.type) {
            FlagType.BOOLEAN -> if (flag.value.lowercase() !in setOf("true", "false")) errors += "Se esperaba true o false."
            FlagType.INTEGER -> if (flag.value.toLongOrNull() == null) errors += "Se esperaba un entero."
            FlagType.DECIMAL -> if (flag.value.toDoubleOrNull() == null) errors += "Se esperaba un número decimal."
            FlagType.STRING -> Unit
        }
        return errors
    }
}
