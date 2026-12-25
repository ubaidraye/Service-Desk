package com.raye.servicedesk.domain.model

import kotlinx.serialization.Serializable

data class CsvImportResult(
    val cars: List<ServiceCar>,
    val added: Int,
    val updated: Int,
    val removedDelivered: Int,
    val duplicatesSkipped: Int,
    val skipped: Int,
    val error: String? = null
) {
    val summaryMessage: String
        get() {
            error?.let { return it }
            val parts = buildList {
                add("Imported $added new")
                if (updated > 0) add("updated $updated")
                if (removedDelivered > 0) add("removed $removedDelivered delivered")
                if (duplicatesSkipped > 0) add("$duplicatesSkipped already here")
                if (skipped > 0) add("$skipped skipped")
            }
            return parts.joinToString(", ") + ". Check job type and Walk-in/PnD on each."
        }
}

@Serializable
data class BackupPayload(
    val version: Int = 2,
    val exportedAt: Long = System.currentTimeMillis(),
    val cars: List<ServiceCar>
)
