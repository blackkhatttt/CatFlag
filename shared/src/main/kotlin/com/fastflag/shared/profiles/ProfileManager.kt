package com.catflag.shared.profiles

import com.catflag.shared.models.FlagProfile
import com.catflag.shared.storage.JsonManager

class ProfileManager {
    private val profiles = linkedMapOf<String, FlagProfile>()

    fun all(): List<FlagProfile> = profiles.values.toList()
    fun save(profile: FlagProfile) { profiles[profile.name] = profile }
    fun get(name: String): FlagProfile? = profiles[name]
    fun export(name: String): String? = profiles[name]?.let(JsonManager::encode)
    fun import(content: String): FlagProfile = JsonManager.decode(content).also(::save)
    fun delete(name: String) { profiles.remove(name) }
}
