package com.raye.servicedesk.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class JobType(val code: String, val label: String, val colorHex: Long) {
    PAID("paid", "Paid service", 0xFF2563EB),
    COUPON("coupon", "Free coupon", 0xFF16A34A),
    THREE_M("3m", "3M only", 0xFFA16207),
    BODY("body", "Body shop", 0xFF7C3AED);

    companion object {
        fun fromCode(code: String?): JobType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PAID
    }
}

@Serializable
enum class CustomerType(val code: String, val label: String, val shortLabel: String) {
    WALK_IN("walkin", "Walk-in", "Customer"),
    PND("pnd", "PnD driver", "Driver");

    companion object {
        fun fromCode(code: String?): CustomerType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: WALK_IN
    }
}

@Serializable
enum class WorkshopPlace(val code: String, val label: String, val isAfterFi: Boolean = false) {
    G("g", "G"),
    UG("ug", "UG"),
    UP("up", "UP"),
    FI("fi", "FI"),
    TRIAL("trial", "Trial", isAfterFi = true),
    FENDER("fender", "Fender wash", isAfterFi = true),
    AUTO("auto", "Auto wash", isAfterFi = true),
    DRY("dry", "Drying + polish", isAfterFi = true),
    THREE_M("3m", "3M", isAfterFi = true),
    BODYSHOP("bodyshop", "Body shop"),
    READY("ready", "Ready", isAfterFi = true);

    companion object {
        fun fromCode(code: String?): WorkshopPlace? {
            if (code.isNullOrBlank()) return null
            val normalized = when (code.lowercase()) {
                "ground", "bay" -> "g"
                "down" -> "ug"
                "washing", "auto wash" -> "auto"
                "inventory" -> "g"
                else -> code.lowercase()
            }
            return entries.firstOrNull { it.code == normalized }
        }
    }
}

@Serializable
enum class AdditionalWorkStatus(val code: String, val label: String) {
    FOUND("found", "Found"),
    ASKED("asked", "Asked, no reply"),
    APPROVED("approved", "Approved"),
    DECLINED("declined", "Declined"),
    BOOKED("booked", "Part booked"),
    AVAIL("avail", "Parts arrived");

    companion object {
        val selectableInDetail = listOf(ASKED, APPROVED, DECLINED, BOOKED, AVAIL)
        fun fromCode(code: String?): AdditionalWorkStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FOUND
    }
}

@Serializable
enum class WorkflowStep(val code: String, val chipLabel: String) {
    INV("inv", "Inventory"),
    JC("jc", "Job card"),
    FI("fi", "Work done"),
    CLOSE("close", "Invoice"),
    HAND("hand", "Handover"),
    ACC("acc", "Accounts")
}

@Serializable
enum class BoardSection(val code: String, val label: String, val tabLabel: String) {
    NEEDS_ME("me", "Needs me", "Needs me"),
    WAITING("wait", "Waiting on", "Waiting"),
    WORKSHOP("ws", "In workshop", "Workshop"),
    DONE("done", "Done today", "Done")
}

@Serializable
enum class PaymentMode(val code: String, val label: String) {
    NONE("none", "Not set"),
    UPI("upi", "UPI"),
    CASH("cash", "Cash"),
    CARD("card", "Card"),
    INSURANCE("insurance", "Insurance");

    companion object {
        fun fromCode(code: String?): PaymentMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NONE
    }
}

@Serializable
enum class FuelLevel(val code: String, val label: String) {
    NONE("none", "—"),
    EMPTY("empty", "E"),
    QUARTER("quarter", "1/4"),
    HALF("half", "1/2"),
    THREE_QUARTER("three_quarter", "3/4"),
    FULL("full", "F");

    companion object {
        fun fromCode(code: String?): FuelLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NONE
    }
}

@Serializable
data class AdditionalWork(
    val id: String,
    val what: String,
    val status: AdditionalWorkStatus = AdditionalWorkStatus.FOUND,
    val updatedAt: Long,
    val estimatedCost: Double? = null
)

@Serializable
data class PlaceMove(
    val place: WorkshopPlace,
    val timestamp: Long
)

@Serializable
data class WorkflowSteps(
    val inv: Long? = null,
    val jc: Long? = null,
    val fi: Long? = null,
    val close: Long? = null,
    val hand: Long? = null,
    val acc: Long? = null
) {
    fun timestampFor(step: WorkflowStep): Long? = when (step) {
        WorkflowStep.INV -> inv
        WorkflowStep.JC -> jc
        WorkflowStep.FI -> fi
        WorkflowStep.CLOSE -> close
        WorkflowStep.HAND -> hand
        WorkflowStep.ACC -> acc
    }

    fun withStep(step: WorkflowStep, value: Long?): WorkflowSteps = when (step) {
        WorkflowStep.INV -> copy(inv = value)
        WorkflowStep.JC -> copy(jc = value)
        WorkflowStep.FI -> copy(fi = value)
        WorkflowStep.CLOSE -> copy(close = value)
        WorkflowStep.HAND -> copy(hand = value)
        WorkflowStep.ACC -> copy(acc = value)
    }

    val completedCount: Int
        get() = listOfNotNull(inv, jc, fi, close, hand, acc).size
}

@Serializable
data class ServiceCar(
    val id: String,
    val visitId: String,
    val plate: String,
    val entryDate: String, // YYYY-MM-DD
    val timeIn: Long,
    val type: JobType = JobType.PAID,
    val customerType: CustomerType = CustomerType.WALK_IN,
    val customerName: String = "",
    val phone: String = "",
    val driverName: String = "",
    val driverPhone: String = "",
    val isCustomerWaiting: Boolean = false,
    val jobCardNo: String = "",
    val promisedAt: Long? = null,
    val brand: String = "Honda",
    val model: String = "",
    val colour: String = "",
    val odometerKm: Int? = null,
    val fuelLevel: FuelLevel = FuelLevel.NONE,
    val estimatedAmount: Double? = null,
    val finalAmount: Double? = null,
    val paymentMode: PaymentMode = PaymentMode.NONE,
    val place: WorkshopPlace? = WorkshopPlace.G,
    val additionalWork: List<AdditionalWork> = emptyList(),
    val note: String = "",
    val steps: WorkflowSteps = WorkflowSteps(),
    val updatedAt: Long,
    val placeChangedAt: Long,
    val locationHistory: List<PlaceMove> = emptyList(),
    val isSample: Boolean = false,
    val isImported: Boolean = false
) {
    val isDelivered: Boolean get() = steps.hand != null

    val fullModelName: String
        get() = when {
            model.isBlank() -> brand
            brand.isBlank() || brand.equals("Honda", ignoreCase = true) -> model
            model.startsWith(brand, ignoreCase = true) -> model
            else -> "$brand $model"
        }
}

object CarCatalog {
    val defaultBrand = "Honda"

    val brands = listOf("Honda", "Honda EV", "Honda 2W", "Other Brand")

    val hondaModels = listOf(
        "City", "City e:HEV", "Elevate", "Amaze",
        "Civic", "Jazz", "WR-V", "CR-V",
        "Accord", "BR-V", "Brio", "Mobilio"
    )

    val hondaEvModels = listOf(
        "City e:HEV", "e:NP1", "e:NY1", "Prologue"
    )

    val honda2wModels = listOf(
        "Activa", "Shine", "Unicorn", "CB350", "Dio", "SP125"
    )

    val otherModels = listOf(
        "Swift", "Creta", "Nexon", "Baleno", "Thar", "Harrier", "Fortuner"
    )

    fun modelsForBrand(brand: String): List<String> = when (brand) {
        "Honda EV" -> hondaEvModels
        "Honda 2W" -> honda2wModels
        "Other Brand" -> otherModels
        else -> hondaModels
    }

    val models: List<String> get() = hondaModels

    data class CarColour(val name: String, val shortName: String, val hex: Long)

    val colours = listOf(
        CarColour("Platinum White Pearl", "Platinum White", 0xFFF2F1EC),
        CarColour("Lunar Silver Metallic", "Lunar Silver", 0xFFB9BCBF),
        CarColour("Meteoroid Gray Metallic", "Meteoroid Gray", 0xFF5B5F63),
        CarColour("Crystal Black Pearl", "Crystal Black", 0xFF111214),
        CarColour("Golden Brown Metallic", "Golden Brown", 0xFF7A5A3A),
        CarColour("Obsidian Blue Pearl", "Obsidian Blue", 0xFF1F2C4A),
        CarColour("Radiant Red Metallic", "Radiant Red", 0xFF9E1B23),
        CarColour("Modern Steel Metallic", "Modern Steel", 0xFF4A5058),
        CarColour("Phoenix Orange Pearl", "Phoenix Orange", 0xFFC8561B)
    )

    fun colourHexFor(name: String): Long? =
        colours.firstOrNull { it.name.equals(name, ignoreCase = true) }?.hex
}
