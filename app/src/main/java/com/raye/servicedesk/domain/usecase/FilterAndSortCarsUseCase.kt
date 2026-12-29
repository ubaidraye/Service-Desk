package com.raye.servicedesk.domain.usecase

import com.raye.servicedesk.domain.model.DaysFilter
import com.raye.servicedesk.domain.model.FilterState
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.SortOption
import com.raye.servicedesk.domain.model.TimeBucketFilter
import com.raye.servicedesk.domain.model.WaitFilter
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.util.TimeFormatter

class FilterAndSortCarsUseCase {
    operator fun invoke(
        cars: List<ServiceCar>,
        filter: FilterState,
        query: String,
        nowMillis: Long = System.currentTimeMillis()
    ): List<ServiceCar> {
        val normQuery = WorkflowEngine.normalizePlate(query)
        val lowerQuery = query.trim().lowercase()
        val today = TimeFormatter.todayKey(nowMillis)

        return cars.filter { car ->
            if (filter.jobTypes.isNotEmpty() && car.type !in filter.jobTypes) return@filter false
            if (filter.customerTypes.isNotEmpty() && car.customerType !in filter.customerTypes) return@filter false

            if (filter.places.isNotEmpty() || filter.includeNoPlace) {
                val placeMatch = (car.place != null && car.place in filter.places) ||
                    (car.place == null && filter.includeNoPlace)
                if (!placeMatch) return@filter false
            }

            if (filter.selectedDates.isNotEmpty() && WorkflowEngine.dayOf(car) !in filter.selectedDates) {
                return@filter false
            }
            if (filter.lateOnly && !WorkflowEngine.isLate(car, nowMillis)) return@filter false
            if (filter.customerWaitingOnly && !WorkflowEngine.isCustomerWaitingActive(car)) return@filter false
            if (filter.sections.isNotEmpty() && WorkflowEngine.nextAction(car).section !in filter.sections) {
                return@filter false
            }

            if (filter.days != DaysFilter.ANY) {
                val (lo, hi) = when (filter.days) {
                    DaysFilter.TODAY -> today to today
                    DaysFilter.YESTERDAY -> TimeFormatter.addDays(today, -1).let { it to it }
                    DaysFilter.LAST_7 -> TimeFormatter.addDays(today, -6) to today
                    DaysFilter.LAST_30 -> TimeFormatter.addDays(today, -29) to today
                    DaysFilter.ANY -> "" to ""
                }
                if (car.entryDate < lo || car.entryDate > hi) return@filter false
            }

            if (filter.timeBucket != TimeBucketFilter.ANY) {
                val mins = TimeFormatter.minutesOfDay(car.timeIn)
                val matches = when (filter.timeBucket) {
                    TimeBucketFilter.AM -> mins < 720
                    TimeBucketFilter.MID -> mins in 720 until 960
                    TimeBucketFilter.PM -> mins >= 960
                    TimeBucketFilter.ANY -> true
                }
                if (!matches) return@filter false
            }

            if (filter.wait != WaitFilter.ANY) {
                if (car.isDelivered || nowMillis - car.timeIn < filter.wait.thresholdMs) {
                    return@filter false
                }
            }

            if (lowerQuery.isNotEmpty()) {
                val hit = (normQuery.isNotEmpty() && car.plate.contains(normQuery)) ||
                    car.customerName.lowercase().contains(lowerQuery) ||
                    car.driverName.lowercase().contains(lowerQuery) ||
                    car.jobCardNo.lowercase().contains(lowerQuery) ||
                    car.model.lowercase().contains(lowerQuery) ||
                    car.phone.contains(lowerQuery) ||
                    car.driverPhone.contains(lowerQuery) ||
                    car.visitId.lowercase().contains(lowerQuery)
                if (!hit) return@filter false
            }

            true
        }.sortedWith(comparatorFor(filter.sort))
    }

    private fun placeIndex(car: ServiceCar): Int {
        val p = car.place ?: return 99
        return WorkshopPlace.entries.indexOf(p).takeIf { it >= 0 } ?: 99
    }

    private fun comparatorFor(sort: SortOption): Comparator<ServiceCar> = when (sort) {
        SortOption.ENTRY_OLDEST -> compareByDescending<ServiceCar> {
            WorkflowEngine.isCustomerWaitingActive(it)
        }.thenBy { it.timeIn }
        SortOption.ENTRY_NEWEST -> compareByDescending { it.timeIn }
        SortOption.IDLE -> compareBy { WorkflowEngine.nextAction(it).sinceTimestamp }
        SortOption.RANK -> compareByDescending<ServiceCar> {
            WorkflowEngine.isCustomerWaitingActive(it)
        }.thenBy { WorkflowEngine.rank(it) }.thenBy { it.timeIn }
        SortOption.PROMISED -> compareBy({ it.promisedAt ?: Long.MAX_VALUE }, { it.timeIn })
        SortOption.PLACE -> compareBy({ placeIndex(it) }, { it.timeIn })
        SortOption.PLATE -> compareBy { it.plate }
    }
}
