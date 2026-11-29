package com.fastflag.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class FlagProfile(
    val name: String,
    val description: String = "",
    val flags: List<FlagEntry> = emptyList()
)
