package com.fastflag.shared.storage

import com.fastflag.shared.models.FlagProfile
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object JsonManager {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = false }

    fun encode(profile: FlagProfile): String = json.encodeToString(profile)
    fun decode(content: String): FlagProfile = json.decodeFromString(content)
}
