package com.catflag.shared.fflags

import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/**
 * Builds and validates Roblox ClientAppSettings.json data.
 *
 * This class deliberately only accepts names in the bundled Roblox allowlist.
 * It does not write to Roblox folders; platform modules must handle user-approved
 * file access and backups.
 */
object FastFlagConfiguration {
    private val json = Json {
        prettyPrint = true
        prettyPrintIndent = "    "
    }

    fun validate(flags: List<FlagEntry>): List<String> {
        val errors = mutableListOf<String>()
        if (flags.isEmpty()) errors += "Selecciona al menos una FastFlag."

        val allowed = RobloxAllowlist.entries.associateBy { it.name }
        val seen = mutableSetOf<String>()

        flags.forEachIndexed { index, flag ->
            val label = "Flag #${index + 1} (${flag.name.ifBlank { "sin nombre" }})"
            val entry = allowed[flag.name]
            if (entry == null) {
                errors += "$label no está en la allowlist oficial incluida."
                return@forEachIndexed
            }
            if (!seen.add(flag.name)) {
                errors += "$label está duplicada."
            }
            if (entry.type != flag.type) {
                errors += "$label tiene tipo ${flag.type}; la allowlist espera ${entry.type}."
            }
            if (flag.name.isBlank()) errors += "$label tiene un nombre vacío."

            when (entry.type) {
                FlagType.BOOLEAN -> if (flag.value.lowercase() !in setOf("true", "false")) {
                    errors += "$label debe tener valor true o false."
                }
                FlagType.INTEGER -> if (flag.value.toLongOrNull() == null) {
                    errors += "$label debe tener un número entero."
                }
                FlagType.DECIMAL -> {
                    val value = flag.value.toDoubleOrNull()
                    if (value == null || !value.isFinite()) errors += "$label debe tener un decimal finito."
                }
                FlagType.STRING -> Unit
            }
        }
        return errors
    }

    fun exportJson(flags: List<FlagEntry>): String {
        val errors = validate(flags)
        require(errors.isEmpty()) { errors.joinToString("\n") }

        val values = linkedMapOf<String, JsonPrimitive>()
        flags.forEach { flag ->
            values[flag.name] = when (flag.type) {
                FlagType.BOOLEAN -> JsonPrimitive(flag.value.toBoolean())
                FlagType.INTEGER -> JsonPrimitive(flag.value.toLong())
                FlagType.DECIMAL -> JsonPrimitive(flag.value.toDouble())
                FlagType.STRING -> JsonPrimitive(flag.value)
            }
        }
        return json.encodeToString(JsonObject.serializer(), JsonObject(values))
    }

    /**
     * Imports only known allowlisted names. Unknown keys and wrong JSON value
     * types are reported rather than silently accepted.
     */
    fun importJson(content: String): List<FlagEntry> {
        val root = json.parseToJsonElement(content) as? JsonObject
            ?: throw IllegalArgumentException("El archivo debe contener un objeto JSON.")

        val allowed = RobloxAllowlist.entries.associateBy { it.name }
        val result = mutableListOf<FlagEntry>()
        val errors = mutableListOf<String>()

        root.forEach { (name, value) ->
            val definition = allowed[name]
            if (definition == null) {
                errors += "La flag '$name' no está en la allowlist."
                return@forEach
            }
            val primitive = runCatching { value.jsonPrimitive }.getOrNull()
            if (primitive == null) {
                errors += "La flag '$name' debe tener un valor simple."
                return@forEach
            }

            val parsed = when (definition.type) {
                FlagType.BOOLEAN -> primitive.booleanOrNull?.toString()
                FlagType.INTEGER -> primitive.longOrNull?.toString()
                FlagType.DECIMAL -> primitive.doubleOrNull?.takeIf { it.isFinite() }?.toString()
                FlagType.STRING -> if (primitive.isString) primitive.content else null
            }

            if (parsed == null) {
                errors += "La flag '$name' tiene un valor incompatible con ${definition.type}."
            } else {
                result += FlagEntry(name, parsed, definition.type, "Roblox / ${definition.category}")
            }
        }

        if (errors.isNotEmpty()) throw IllegalArgumentException(errors.joinToString("\n"))
        return result
    }
}
