package com.fastflag.shared.models

import kotlinx.serialization.Serializable

@Serializable
data class FlagEntry(
    val name: String,
    val value: String,
    val type: FlagType = FlagType.STRING,
    val category: String = "General"
)

@Serializable
enum class FlagType { STRING, BOOLEAN, INTEGER, DECIMAL }
