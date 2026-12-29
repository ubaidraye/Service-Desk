package com.raye.servicedesk.domain.model

data class PlaceOccupancy(
    val place: WorkshopPlace,
    val count: Int
)

data class TypeBreakdown(
    val type: JobType,
    val count: Int
)

data class WorkshopStats(
    val totalCars: Int,
    val openCount: Int,
    val deliveredTodayCount: Int,
    val needsMeCount: Int,
    val waitingCount: Int,
    val workshopCount: Int,
    val lateCount: Int,
    val onTimeOpenCount: Int,
    val customerWaitingCount: Int = 0,
    val pendingAccountsCopies: Int,
    val pendingApprovals: Int,
    val pendingPartsToBook: Int,
    val awaitingPartsCount: Int,
    val avgTurnaroundMinutes: Long?,
    val totalBilledToday: Double,
    val totalEstimatedOpen: Double,
    val placeOccupancy: List<PlaceOccupancy>,
    val typeBreakdown: List<TypeBreakdown>
)
