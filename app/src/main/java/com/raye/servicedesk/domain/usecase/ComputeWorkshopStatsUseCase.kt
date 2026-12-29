package com.raye.servicedesk.domain.usecase

import com.raye.servicedesk.domain.model.AdditionalWorkStatus
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.PlaceOccupancy
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.TypeBreakdown
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.model.WorkshopStats
import com.raye.servicedesk.domain.util.TimeFormatter

class ComputeWorkshopStatsUseCase {
    operator fun invoke(
        cars: List<ServiceCar>,
        nowMillis: Long = System.currentTimeMillis()
    ): WorkshopStats {
        val today = TimeFormatter.todayKey(nowMillis)
        val openCars = cars.filter { !it.isDelivered }
        val deliveredToday = cars.filter { it.steps.hand != null && TimeFormatter.dateKey(it.steps.hand) == today }

        var needsMe = 0
        var waiting = 0
        var workshop = 0
        openCars.forEach { car ->
            when (WorkflowEngine.nextAction(car).section) {
                BoardSection.NEEDS_ME -> needsMe++
                BoardSection.WAITING -> waiting++
                BoardSection.WORKSHOP -> workshop++
                BoardSection.DONE -> Unit
            }
        }

        val lateCount = openCars.count { WorkflowEngine.isLate(it, nowMillis) }
        val onTimeOpen = openCars.count { it.promisedAt != null && !WorkflowEngine.isLate(it, nowMillis) }
        val customerWaitingCount = openCars.count { WorkflowEngine.isCustomerWaitingActive(it) }
        val pendingAccounts = cars.count { it.isDelivered && it.steps.acc == null }

        val pendingApprovals = openCars.sumOf { car ->
            car.additionalWork.count {
                it.status == AdditionalWorkStatus.FOUND || it.status == AdditionalWorkStatus.ASKED
            }
        }
        val pendingPartsToBook = openCars.sumOf { car ->
            car.additionalWork.count { it.status == AdditionalWorkStatus.APPROVED }
        }
        val awaitingParts = openCars.sumOf { car ->
            car.additionalWork.count { it.status == AdditionalWorkStatus.BOOKED }
        }

        val turnaroundSamples = deliveredToday.mapNotNull { car ->
            val hand = car.steps.hand ?: return@mapNotNull null
            ((hand - car.timeIn) / 60_000L).takeIf { it > 0L }
        }
        val avgTurnaround = if (turnaroundSamples.isNotEmpty()) {
            turnaroundSamples.average().toLong()
        } else null

        val totalBilledToday = deliveredToday.sumOf { it.finalAmount ?: it.estimatedAmount ?: 0.0 }
        val totalEstimatedOpen = openCars.sumOf { it.estimatedAmount ?: 0.0 }

        val placeCounts = openCars
            .mapNotNull { it.place }
            .groupingBy { it }
            .eachCount()
        val placeOccupancy = WorkshopPlace.entries
            .map { PlaceOccupancy(it, placeCounts[it] ?: 0) }
            .filter { it.count > 0 }

        val typeCounts = openCars.groupingBy { it.type }.eachCount()
        val typeBreakdown = JobType.entries.map { TypeBreakdown(it, typeCounts[it] ?: 0) }

        return WorkshopStats(
            totalCars = cars.size,
            openCount = openCars.size,
            deliveredTodayCount = deliveredToday.size,
            needsMeCount = needsMe,
            waitingCount = waiting,
            workshopCount = workshop,
            lateCount = lateCount,
            onTimeOpenCount = onTimeOpen,
            customerWaitingCount = customerWaitingCount,
            pendingAccountsCopies = pendingAccounts,
            pendingApprovals = pendingApprovals,
            pendingPartsToBook = pendingPartsToBook,
            awaitingPartsCount = awaitingParts,
            avgTurnaroundMinutes = avgTurnaround,
            totalBilledToday = totalBilledToday,
            totalEstimatedOpen = totalEstimatedOpen,
            placeOccupancy = placeOccupancy,
            typeBreakdown = typeBreakdown
        )
    }
}
