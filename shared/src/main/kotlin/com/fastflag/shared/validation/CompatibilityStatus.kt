package com.fastflag.shared.validation

import kotlinx.serialization.Serializable

@Serializable
data class CompatibilityStatus(
    val status: Status = Status.UNKNOWN,
    val source: String? = null,
    val lastChecked: String? = null
) {
    @Serializable
    enum class Status { UNKNOWN, VERIFIED, UNSUPPORTED, OUTDATED }
}
