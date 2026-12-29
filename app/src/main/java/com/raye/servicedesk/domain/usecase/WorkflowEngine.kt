package com.raye.servicedesk.domain.usecase

import com.raye.servicedesk.domain.model.AdditionalWorkStatus
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CarAction
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.NextActionInfo
import com.raye.servicedesk.domain.model.PlaceMove
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkflowStep
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.util.TimeFormatter

object WorkflowEngine {
    private val STD_PLATE_REGEX = Regex("^([A-Z]{2})(\\d{1,2})([A-Z]{0,3})(\\d{1,4})$")
    private val BH_PLATE_REGEX = Regex("^(\\d{2})(BH)(\\d{4})([A-Z]{1,2})$")
    private val NON_ALNUM_REGEX = Regex("[^A-Z0-9]")
    private val NUM_KB_STAGE_1 = Regex("^[A-Z]{2}\\d?$")
    private val NUM_KB_STAGE_2 = Regex("^[A-Z]{2}\\d{2}[A-Z]{2}\\d{0,3}$")

    fun normalizePlate(raw: String): String =
        raw.uppercase().replace(NON_ALNUM_REGEX, "")

    fun isValidPlate(raw: String): Boolean {
        val p = normalizePlate(raw)
        return STD_PLATE_REGEX.matches(p) || BH_PLATE_REGEX.matches(p)
    }

    fun formatPlate(raw: String): String {
        val p = normalizePlate(raw)
        val match = BH_PLATE_REGEX.matchEntire(p) ?: STD_PLATE_REGEX.matchEntire(p)
        return match?.groupValues?.drop(1)?.filter { it.isNotEmpty() }?.joinToString(" ") ?: p
    }

    /**
     * Suggests numeric vs text keyboard following the Indian license plate pattern:
     * MH (text) -> 12 (numeric) -> AB (text) -> 1234 (numeric), or 22 BH 4521 AA.
     */
    fun shouldUseNumericKeyboard(raw: String): Boolean {
        val p = normalizePlate(raw)
        if (p.isEmpty()) return false
        return NUM_KB_STAGE_1.matches(p) ||
            NUM_KB_STAGE_2.matches(p) ||
            p.first().isDigit()
    }

    fun stepLabel(car: ServiceCar, step: WorkflowStep): String = when (step) {
        WorkflowStep.INV -> "Inventory — car received"
        WorkflowStep.JC -> "Job card — estimate signed"
        WorkflowStep.FI -> if (car.type == JobType.THREE_M) "3M work done" else "FI done (workshop)"
        WorkflowStep.CLOSE -> "Job card closed — invoice attached"
        WorkflowStep.HAND -> "Handed over — paid + signed"
        WorkflowStep.ACC -> "Copy given to accounts"
    }

    fun nextAction(car: ServiceCar): NextActionInfo {
        val s = car.steps
        if (s.inv == null) {
            return NextActionInfo(
                section = BoardSection.NEEDS_ME,
                label = "Inventory — car received",
                actions = listOf(CarAction.ToggleStep(WorkflowStep.INV, "Done", isPrimary = true)),
                sinceTimestamp = car.updatedAt,
                nextStepKey = WorkflowStep.INV
            )
        }
        if (s.jc == null) {
            return NextActionInfo(
                section = BoardSection.NEEDS_ME,
                label = "Job card — estimate signed",
                actions = listOf(CarAction.ToggleStep(WorkflowStep.JC, "Done", isPrimary = true)),
                sinceTimestamp = s.inv,
                nextStepKey = WorkflowStep.JC
            )
        }

        for (item in car.additionalWork) {
            if (item.status == AdditionalWorkStatus.FOUND) {
                val prompt = if (isCustomerWaitingActive(car)) "Speak to customer" else "Call customer"
                return NextActionInfo(
                    section = BoardSection.NEEDS_ME,
                    label = "$prompt: ${item.what}",
                    actions = listOf(
                        CarAction.SetAdditionalStatus(item.id, AdditionalWorkStatus.APPROVED, "Approved", isPrimary = true),
                        CarAction.SetAdditionalStatus(item.id, AdditionalWorkStatus.DECLINED, "Declined"),
                        CarAction.SetAdditionalStatus(item.id, AdditionalWorkStatus.ASKED, "No reply")
                    ),
                    sinceTimestamp = item.updatedAt
                )
            }
            if (item.status == AdditionalWorkStatus.APPROVED) {
                return NextActionInfo(
                    section = BoardSection.NEEDS_ME,
                    label = "Book part: ${item.what}",
                    actions = listOf(
                        CarAction.SetAdditionalStatus(item.id, AdditionalWorkStatus.BOOKED, "Part booked", isPrimary = true)
                    ),
                    sinceTimestamp = item.updatedAt
                )
            }
        }

        val asked = car.additionalWork.firstOrNull { it.status == AdditionalWorkStatus.ASKED }
        if (asked != null) {
            return NextActionInfo(
                section = BoardSection.WAITING,
                label = "Customer approval: ${asked.what}",
                actions = listOf(
                    CarAction.SetAdditionalStatus(asked.id, AdditionalWorkStatus.APPROVED, "Approved", isPrimary = true),
                    CarAction.SetAdditionalStatus(asked.id, AdditionalWorkStatus.DECLINED, "Declined")
                ),
                sinceTimestamp = asked.updatedAt
            )
        }

        val fiLabel = if (car.type == JobType.THREE_M) "3M work done" else "FI done"
        if (s.fi == null) {
            val booked = car.additionalWork.firstOrNull { it.status == AdditionalWorkStatus.BOOKED }
            if (booked != null) {
                return NextActionInfo(
                    section = BoardSection.WAITING,
                    label = "Parts manager: ${booked.what}",
                    actions = listOf(
                        CarAction.SetAdditionalStatus(booked.id, AdditionalWorkStatus.AVAIL, "Parts arrived", isPrimary = true),
                        CarAction.ToggleStep(WorkflowStep.FI, fiLabel)
                    ),
                    sinceTimestamp = booked.updatedAt,
                    nextStepKey = WorkflowStep.FI
                )
            }
            return NextActionInfo(
                section = BoardSection.WORKSHOP,
                label = if (car.type == JobType.THREE_M) "3M work in progress" else "Work in progress",
                actions = listOf(CarAction.ToggleStep(WorkflowStep.FI, fiLabel, isPrimary = true)),
                sinceTimestamp = car.placeChangedAt,
                nextStepKey = WorkflowStep.FI
            )
        }

        if (s.close == null) {
            return NextActionInfo(
                section = BoardSection.NEEDS_ME,
                label = "Close job card — attach invoice",
                actions = listOf(CarAction.ToggleStep(WorkflowStep.CLOSE, "Closed", isPrimary = true)),
                sinceTimestamp = s.fi,
                nextStepKey = WorkflowStep.CLOSE
            )
        }

        if (s.hand == null) {
            val label = when {
                isCustomerWaitingActive(car) -> "Waiting customer pickup"
                car.customerType == CustomerType.PND -> "Driver pickup"
                else -> "Customer pickup"
            }
            return NextActionInfo(
                section = BoardSection.WAITING,
                label = label,
                actions = listOf(
                    CarAction.ToggleStep(WorkflowStep.HAND, "Handed over", isPrimary = true)
                ),
                sinceTimestamp = s.close,
                nextStepKey = WorkflowStep.HAND
            )
        }

        return NextActionInfo(
            section = BoardSection.DONE,
            label = if (s.acc != null) "Closed · copy with accounts" else "Handed over · copy to accounts",
            actions = if (s.acc == null) {
                listOf(CarAction.ToggleStep(WorkflowStep.ACC, "Give to accounts", isPrimary = true))
            } else {
                emptyList()
            },
            sinceTimestamp = s.hand,
            nextStepKey = if (s.acc == null) WorkflowStep.ACC else null
        )
    }

    fun rank(car: ServiceCar): Int {
        val s = car.steps
        if (s.inv == null) return 0
        if (s.jc == null) return 1
        if (car.additionalWork.any { it.status == AdditionalWorkStatus.FOUND }) return 5
        if (car.additionalWork.any { it.status == AdditionalWorkStatus.APPROVED }) return 6
        if (car.additionalWork.any { it.status == AdditionalWorkStatus.ASKED }) return 7
        if (s.fi == null) {
            return if (car.additionalWork.any { it.status == AdditionalWorkStatus.BOOKED }) 8 else 9
        }
        return when {
            s.close == null -> 10
            s.hand == null -> 11
            s.acc == null -> 12
            else -> 15
        }
    }

    fun isCustomerWaitingActive(car: ServiceCar): Boolean =
        car.isCustomerWaiting && car.customerType == CustomerType.WALK_IN && !car.isDelivered

    fun driverSummary(car: ServiceCar): String = buildList {
        if (car.driverName.isNotBlank()) add(car.driverName.trim())
        if (car.driverPhone.isNotBlank()) add(car.driverPhone.trim())
    }.joinToString(" · ")

    fun isLate(car: ServiceCar, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val prom = car.promisedAt ?: return false
        return !car.isDelivered && nowMillis > prom
    }

    fun dayOf(car: ServiceCar): String {
        val hand = car.steps.hand
        return if (hand != null) TimeFormatter.dateKey(hand) else car.entryDate
    }

    fun applyAction(car: ServiceCar, action: CarAction, nowMillis: Long = System.currentTimeMillis()): Pair<ServiceCar, String> {
        return when (action) {
            is CarAction.ToggleStep -> toggleStep(car, action.step, nowMillis)
            is CarAction.SetAdditionalStatus -> setAdditionalStatus(car, action.additionalId, action.status, nowMillis)
        }
    }

    fun toggleStep(car: ServiceCar, step: WorkflowStep, nowMillis: Long = System.currentTimeMillis()): Pair<ServiceCar, String> {
        val currentlySet = car.steps.timestampFor(step) != null
        val newValue = if (currentlySet) null else nowMillis
        var updatedSteps = car.steps.withStep(step, newValue)
        var newPlace = car.place

        if (step == WorkflowStep.HAND) {
            if (newValue != null) {
                newPlace = null
            } else {
                updatedSteps = updatedSteps.copy(acc = null)
            }
        }

        val updatedCar = car.copy(
            steps = updatedSteps,
            place = newPlace,
            updatedAt = nowMillis
        )
        val suffix = if (newValue != null) " ✓" else " unticked"
        return updatedCar to "${formatPlate(car.plate)} · ${stepLabel(car, step)}$suffix"
    }

    fun setAdditionalStatus(
        car: ServiceCar,
        additionalId: String,
        status: AdditionalWorkStatus,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<ServiceCar, String> {
        var itemLabel = ""
        val updatedList = car.additionalWork.map { item ->
            if (item.id == additionalId) {
                itemLabel = item.what
                item.copy(status = status, updatedAt = nowMillis)
            } else item
        }
        val updatedCar = car.copy(
            additionalWork = updatedList,
            updatedAt = nowMillis
        )
        return updatedCar to "${formatPlate(car.plate)} · $itemLabel: ${status.label}"
    }

    fun movePlace(
        car: ServiceCar,
        place: WorkshopPlace,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<ServiceCar, String> {
        val pastWork = if (car.type == JobType.THREE_M) {
            place == WorkshopPlace.READY
        } else {
            place.isAfterFi
        }
        val autoTickFi = pastWork && car.steps.fi == null
        val updatedSteps = if (autoTickFi) car.steps.copy(fi = nowMillis) else car.steps
        val updatedCar = car.copy(
            place = place,
            placeChangedAt = nowMillis,
            locationHistory = car.locationHistory + PlaceMove(place, nowMillis),
            steps = updatedSteps,
            updatedAt = if (autoTickFi) nowMillis else car.updatedAt
        )
        val extra = if (autoTickFi) {
            " · ${if (car.type == JobType.THREE_M) "3M work" else "FI"} done ✓"
        } else ""
        return updatedCar to "${formatPlate(car.plate)} → ${place.label}$extra"
    }

    fun nextVisitId(existingCars: List<ServiceCar>, entryDate: String): String {
        val maxSeq = existingCars
            .filter { it.entryDate == entryDate }
            .maxOfOrNull { it.visitId.substringAfter('-', "").toIntOrNull() ?: 0 } ?: 0
        return "${TimeFormatter.visitIdDatePrefix(entryDate)}-${TimeFormatter.pad2(maxSeq + 1)}"
    }
}
