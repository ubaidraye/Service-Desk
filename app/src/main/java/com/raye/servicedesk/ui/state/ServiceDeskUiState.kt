package com.raye.servicedesk.ui.state

import com.raye.servicedesk.domain.model.AppPreferences
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.DriverRecord
import com.raye.servicedesk.domain.model.FilterState
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkshopStats

data class AddCarWizardState(
    val step: Int = 0, // 0=plate, 1=who, 2=model, 3=colour
    val plateInput: String = "",
    val customerType: CustomerType? = null,
    val brand: String = "Honda",
    val model: String = "",
    val colour: String = "",
    val phone: String = "",
    val customerName: String = "",
    val driverName: String = "",
    val driverPhone: String = "",
    val isCustomerWaiting: Boolean = false
)

sealed interface ActiveSheet {
    data object None : ActiveSheet
    data class AddCar(val wizard: AddCarWizardState = AddCarWizardState()) : ActiveSheet
    data class CarDetail(val carId: String) : ActiveSheet
    data class QuickPlace(val carId: String) : ActiveSheet
    data object FloorRound : ActiveSheet
    data object FilterSort : ActiveSheet
    data object MenuSettings : ActiveSheet
    data object ShiftSummary : ActiveSheet
    data class CsvImport(val message: String? = null) : ActiveSheet
    data object DriverManager : ActiveSheet
}

data class ActiveFilterChip(
    val id: String,
    val label: String,
    val kind: FilterChipKind,
    val payload: String = ""
)

enum class FilterChipKind {
    SORT, SECTION, JOB_TYPE, CUSTOMER_TYPE, PLACE, NO_PLACE, DAYS, TIME, WAIT, DATES, LATE, CUSTOMER_WAITING
}

data class ToastMessage(
    val id: Long,
    val text: String,
    val canUndo: Boolean = true
)

data class ServiceDeskUiState(
    val allCars: List<ServiceCar> = emptyList(),
    val filteredCars: List<ServiceCar> = emptyList(),
    val groupedCars: Map<BoardSection, List<ServiceCar>> = BoardSection.entries.associateWith { emptyList() },
    val sectionCounts: Map<BoardSection, Int> = BoardSection.entries.associateWith { 0 },
    val openCarsSorted: List<ServiceCar> = emptyList(),
    val searchQuery: String = "",
    val searchNumericKeyboard: Boolean = true,
    val filter: FilterState = FilterState(),
    val activeFilterChips: List<ActiveFilterChip> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val stats: WorkshopStats = WorkshopStats(
        totalCars = 0,
        openCount = 0,
        deliveredTodayCount = 0,
        needsMeCount = 0,
        waitingCount = 0,
        workshopCount = 0,
        lateCount = 0,
        onTimeOpenCount = 0,
        customerWaitingCount = 0,
        pendingAccountsCopies = 0,
        pendingApprovals = 0,
        pendingPartsToBook = 0,
        awaitingPartsCount = 0,
        avgTurnaroundMinutes = null,
        totalBilledToday = 0.0,
        totalEstimatedOpen = 0.0,
        placeOccupancy = emptyList(),
        typeBreakdown = emptyList()
    ),
    val activeSheet: ActiveSheet = ActiveSheet.None,
    val toast: ToastMessage? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val hasSamples: Boolean = false,
    val isLoading: Boolean = true,
    val allDrivers: List<DriverRecord> = emptyList()
) {
    val detailCar: ServiceCar?
        get() = (activeSheet as? ActiveSheet.CarDetail)?.let { sheet ->
            allCars.firstOrNull { it.id == sheet.carId }
        }

    val quickPlaceCar: ServiceCar?
        get() = (activeSheet as? ActiveSheet.QuickPlace)?.let { sheet ->
            allCars.firstOrNull { it.id == sheet.carId }
        }
}
