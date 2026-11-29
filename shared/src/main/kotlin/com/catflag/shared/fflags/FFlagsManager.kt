package com.catflag.shared.fflags

import com.catflag.shared.models.FlagEntry

class FFlagsManager(initialFlags: List<FlagEntry> = emptyList()) {
    private val entries = initialFlags.toMutableList()

    fun all(): List<FlagEntry> = entries.toList()

    fun search(query: String): List<FlagEntry> {
        if (query.isBlank()) return all()
        return entries.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }

    fun upsert(flag: FlagEntry): List<String> {
        val errors = FlagValidator.validate(flag)
        if (errors.isNotEmpty()) return errors

        val index = entries.indexOfFirst { it.name.equals(flag.name, ignoreCase = true) }
        if (index >= 0) {
            entries[index] = flag
        } else {
            entries += flag
        }
        return emptyList()
    }

    fun remove(name: String) {
        entries.removeAll { it.name.equals(name, ignoreCase = true) }
    }
}
