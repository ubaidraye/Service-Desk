package com.raye.servicedesk.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DriverRecord(
    val name: String = "",
    val phone: String = ""
) {
    val displayName: String
        get() = when {
            name.isNotBlank() && phone.isNotBlank() -> "$name ($phone)"
            name.isNotBlank() -> name
            else -> phone
        }

    val isValid: Boolean get() = name.isNotBlank() || phone.isNotBlank()
}
