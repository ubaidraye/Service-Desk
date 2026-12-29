package com.raye.servicedesk.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raye.servicedesk.domain.model.AdditionalWork
import com.raye.servicedesk.domain.model.AdditionalWorkStatus
import com.raye.servicedesk.domain.model.BackupPayload
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CarAction
import com.raye.servicedesk.domain.model.CardDensity
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.DaysFilter
import com.raye.servicedesk.domain.model.DriverRecord
import com.raye.servicedesk.domain.model.FilterState
import com.raye.servicedesk.domain.model.FuelLevel
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.PaymentMode
import com.raye.servicedesk.domain.model.PlaceMove
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.SortOption
import com.raye.servicedesk.domain.model.ThemeMode
import com.raye.servicedesk.domain.model.ThemePreset
import com.raye.servicedesk.domain.model.TimeBucketFilter
import com.raye.servicedesk.domain.model.WaitFilter
import com.raye.servicedesk.domain.model.WorkflowStep
import com.raye.servicedesk.domain.model.WorkflowSteps
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.model.WorkshopStats
import com.raye.servicedesk.domain.repository.CarRepository
import com.raye.servicedesk.domain.repository.PreferencesRepository
import com.raye.servicedesk.domain.usecase.ComputeWorkshopStatsUseCase
import com.raye.servicedesk.domain.usecase.CsvImportExportUseCase
import com.raye.servicedesk.domain.usecase.FilterAndSortCarsUseCase
import com.raye.servicedesk.domain.usecase.FormatCustomerMessageUseCase
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import com.raye.servicedesk.domain.util.TimeFormatter
import com.raye.servicedesk.ui.state.ActiveFilterChip
import com.raye.servicedesk.ui.state.ActiveSheet
import com.raye.servicedesk.ui.state.AddCarWizardState
import com.raye.servicedesk.ui.state.FilterChipKind
import com.raye.servicedesk.ui.state.ServiceDeskUiState
import com.raye.servicedesk.ui.state.ToastMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class ServiceDeskViewModel @Inject constructor(
    private val carRepository: CarRepository,
    private val prefsRepository: PreferencesRepository,
    private val filterAndSortUseCase: FilterAndSortCarsUseCase,
    private val statsUseCase: ComputeWorkshopStatsUseCase,
    private val csvUseCase: CsvImportExportUseCase,
    private val messageUseCase: FormatCustomerMessageUseCase
) : ViewModel() {

    private val backupJson = kotlinx.serialization.json.Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val searchQuery = MutableStateFlow("")
    private val searchNumericKeyboard = MutableStateFlow(true)
    private val filterState = MutableStateFlow(FilterState())
    private val activeSheet = MutableStateFlow<ActiveSheet>(ActiveSheet.None)
    private val toast = MutableStateFlow<ToastMessage?>(null)

    // nowMillis only updates on user actions, not on a background ticker.
    // This prevents continuous recomputation when the app is idle.
    private val nowMillis = MutableStateFlow(System.currentTimeMillis())

    private var undoSnapshot: List<ServiceCar>? = null
    private var toastCounter = 0L
    private val carMutationMutex = Mutex()

    // Immediate query clearing, lightly debounced typing to avoid thrashing filtering on every keystroke.
    private val effectiveSearchQuery: Flow<String> = searchQuery
        .debounce { q -> if (q.isEmpty()) 0L else 100L }
        .distinctUntilChanged()

    // Heavy filtering, grouping, sorting, and stats run off the main thread on Dispatchers.Default.
    // Removed nowTicker dependency — nowMillis updates only on user actions.
    private val derivedBoard: Flow<DerivedBoardData> = combine(
        carRepository.cars,
        filterState,
        effectiveSearchQuery,
        nowMillis
    ) { cars, filter, query, now ->
        val filtered = filterAndSortUseCase(cars, filter, query, now)
        val buckets = BoardSection.entries.associateWith { mutableListOf<ServiceCar>() }
        filtered.forEach { car ->
            val sec = WorkflowEngine.nextAction(car).section
            buckets.getValue(sec).add(car)
        }
        val grouped = buildMap {
            buckets.forEach { (sec, list) ->
                put(
                    sec,
                    if (sec == BoardSection.DONE) {
                        list.sortedByDescending { it.steps.hand ?: 0L }
                    } else {
                        list
                    }
                )
            }
        }
        val sectionCounts = grouped.mapValues { it.value.size }
        val openCarsSorted = cars.filter { !it.isDelivered }.sortedBy { it.timeIn }
        val stats = statsUseCase(cars, now)

        DerivedBoardData(
            allCars = cars,
            filteredCars = filtered,
            groupedCars = grouped,
            sectionCounts = sectionCounts,
            openCarsSorted = openCarsSorted,
            filter = filter,
            activeFilterChips = buildFilterChips(filter),
            stats = stats,
            nowMillis = now,
            hasSamples = cars.any { it.isSample }
        )
    }.flowOn(Dispatchers.Default)

    private val uiControls = combine(
        searchQuery,
        searchNumericKeyboard,
        activeSheet,
        toast
    ) { q, numKb, sheet, toastMsg ->
        UiControls(q, numKb, sheet, toastMsg)
    }

    val uiState: StateFlow<ServiceDeskUiState> = combine(
        derivedBoard,
        prefsRepository.preferences,
        uiControls
    ) { board, prefs, controls ->
        val carDrivers = board.allCars
            .filter { it.customerType == CustomerType.PND && (it.driverName.isNotBlank() || it.driverPhone.isNotBlank()) }
            .map { DriverRecord(it.driverName.trim(), it.driverPhone.trim()) }
        val combinedDrivers = (carDrivers + prefs.savedDrivers)
            .filter { it.isValid }
            .distinctBy { "${it.name.lowercase()}_${it.phone}" }

        ServiceDeskUiState(
            allCars = board.allCars,
            filteredCars = board.filteredCars,
            groupedCars = board.groupedCars,
            sectionCounts = board.sectionCounts,
            openCarsSorted = board.openCarsSorted,
            searchQuery = controls.query,
            searchNumericKeyboard = controls.searchNumericKb,
            filter = board.filter,
            activeFilterChips = board.activeFilterChips,
            preferences = prefs,
            stats = board.stats,
            activeSheet = controls.sheet,
            toast = controls.toast,
            nowMillis = board.nowMillis,
            hasSamples = board.hasSamples,
            isLoading = false,
            allDrivers = combinedDrivers
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ServiceDeskUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            carRepository.seedIfEmpty()
        }
        // Refresh nowMillis when UI becomes active so isLate() calculations stay current.
        viewModelScope.launch {
            uiState.collect { state ->
                if (!state.isLoading) {
                    nowMillis.value = System.currentTimeMillis()
                }
            }
        }
    }

    // ---------- Search & Tabs ----------

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
        nowMillis.value = System.currentTimeMillis()
    }

    fun toggleSearchKeyboardMode() {
        searchNumericKeyboard.update { !it }
        nowMillis.value = System.currentTimeMillis()
    }

    fun selectTab(section: BoardSection) {
        viewModelScope.launch {
            prefsRepository.setActiveTab(section)
        }
        nowMillis.value = System.currentTimeMillis()
    }

    // ---------- Sheet navigation ----------

    fun openAddCar(prefillPlate: String = "") {
        activeSheet.value = ActiveSheet.AddCar(
            AddCarWizardState(plateInput = prefillPlate)
        )
        nowMillis.value = System.currentTimeMillis()
    }

    fun openCarDetail(carId: String) {
        activeSheet.value = ActiveSheet.CarDetail(carId)
        nowMillis.value = System.currentTimeMillis()
    }

    fun openQuickPlace(carId: String) {
        activeSheet.value = ActiveSheet.QuickPlace(carId)
        nowMillis.value = System.currentTimeMillis()
    }

    fun openFloorRound() {
        activeSheet.value = ActiveSheet.FloorRound
        nowMillis.value = System.currentTimeMillis()
    }

    fun openFilterSort() {
        activeSheet.value = ActiveSheet.FilterSort
        nowMillis.value = System.currentTimeMillis()
    }

    fun openMenuSettings() {
        activeSheet.value = ActiveSheet.MenuSettings
        nowMillis.value = System.currentTimeMillis()
    }

    fun openDriverManager() {
        activeSheet.value = ActiveSheet.DriverManager
        nowMillis.value = System.currentTimeMillis()
    }

    fun openShiftSummary() {
        activeSheet.value = ActiveSheet.ShiftSummary
        nowMillis.value = System.currentTimeMillis()
    }

    fun openCsvImport() {
        activeSheet.value = ActiveSheet.CsvImport(message = null)
        nowMillis.value = System.currentTimeMillis()
    }

    fun dismissSheet() {
        activeSheet.value = ActiveSheet.None
    }

    // ---------- Add Car Wizard ----------

    fun updateAddWizard(transform: (AddCarWizardState) -> AddCarWizardState) {
        activeSheet.update { current ->
            if (current is ActiveSheet.AddCar) {
                ActiveSheet.AddCar(transform(current.wizard))
            } else current
        }
    }

    fun submitAddWizardStep() {
        val current = activeSheet.value as? ActiveSheet.AddCar ?: return
        val w = current.wizard
        when (w.step) {
            0 -> {
                val plate = WorkflowEngine.normalizePlate(w.plateInput)
                if (plate.isEmpty()) return
                val existingOpen = uiState.value.allCars.firstOrNull {
                    it.plate == plate && WorkflowEngine.nextAction(it).section != BoardSection.DONE
                }
                if (existingOpen != null) {
                    activeSheet.value = ActiveSheet.CarDetail(existingOpen.id)
                    return
                }
                activeSheet.value = ActiveSheet.AddCar(w.copy(plateInput = plate, step = 1))
            }

            1 -> activeSheet.value = ActiveSheet.AddCar(
                w.copy(customerType = w.customerType ?: CustomerType.WALK_IN, step = 2)
            )

            2 -> activeSheet.value = ActiveSheet.AddCar(w.copy(step = 3))
            else -> commitAddCar(w)
        }
    }

    fun previousAddWizardStep() {
        updateAddWizard { it.copy(step = (it.step - 1).coerceAtLeast(0)) }
    }

    private fun commitAddCar(w: AddCarWizardState) {
        val plate = WorkflowEngine.normalizePlate(w.plateInput)
        if (plate.isEmpty()) return
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = snapshotAndGet()
                val now = System.currentTimeMillis()
                val today = TimeFormatter.todayKey(now)
                val vid = WorkflowEngine.nextVisitId(all, today)
                val resolvedCustomerType = w.customerType ?: CustomerType.WALK_IN
                val car = ServiceCar(
                    id = UUID.randomUUID().toString(),
                    visitId = vid,
                    plate = plate,
                    entryDate = today,
                    timeIn = now,
                    type = JobType.PAID,
                    customerType = resolvedCustomerType,
                    customerName = w.customerName.trim(),
                    phone = w.phone.trim(),
                    driverName = if (resolvedCustomerType == CustomerType.PND) w.driverName.trim() else "",
                    driverPhone = if (resolvedCustomerType == CustomerType.PND) w.driverPhone.trim() else "",
                    isCustomerWaiting = resolvedCustomerType == CustomerType.WALK_IN && w.isCustomerWaiting,
                    brand = w.brand.ifBlank { "Honda" },
                    model = w.model.trim(),
                    colour = w.colour.trim(),
                    place = WorkshopPlace.G,
                    steps = WorkflowSteps(inv = now),
                    updatedAt = now,
                    placeChangedAt = now,
                    locationHistory = listOf(PlaceMove(WorkshopPlace.G, now))
                )
                carRepository.upsert(car)
                if (resolvedCustomerType == CustomerType.PND && (car.driverName.isNotBlank() || car.driverPhone.isNotBlank())) {
                    prefsRepository.saveDriver(car.driverName, car.driverPhone)
                }
                searchQuery.value = ""
                activeSheet.value = ActiveSheet.None
                prefsRepository.setActiveTab(BoardSection.NEEDS_ME)
                nowMillis.value = now
                showToast("${WorkflowEngine.formatPlate(plate)} added · $vid")
            }
        }
    }

    // ---------- Driver Directory Management ----------

    fun saveDriver(name: String, phone: String) {
        viewModelScope.launch {
            prefsRepository.saveDriver(name, phone)
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun removeDriver(name: String, phone: String) {
        viewModelScope.launch {
            prefsRepository.removeDriver(name, phone)
        }
        nowMillis.value = System.currentTimeMillis()
    }

    // ---------- Car Actions & Workflow ----------

    fun performAction(carId: String, action: CarAction) {
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = carRepository.getAllCars()
                val target = all.firstOrNull { it.id == carId } ?: return@withLock
                val (updated, msg) = WorkflowEngine.applyAction(target, action)
                carRepository.upsert(updated)
                showToast(msg)
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun swipeAdvanceCar(carId: String) {
        val car = uiState.value.allCars.firstOrNull { it.id == carId } ?: return
        val next = WorkflowEngine.nextAction(car)
        val primary = next.actions.firstOrNull()
        if (primary != null) {
            performAction(carId, primary)
        } else if (car.steps.acc == null) {
            performAction(carId, CarAction.ToggleStep(WorkflowStep.ACC, "Give to accounts", true))
        }
    }

    fun toggleStep(carId: String, step: WorkflowStep) {
        performAction(carId, CarAction.ToggleStep(step, step.chipLabel))
    }

    fun moveCarPlace(carId: String, place: WorkshopPlace, closeQuickPlace: Boolean = false) {
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = carRepository.getAllCars()
                val target = all.firstOrNull { it.id == carId } ?: return@withLock
                val (updated, msg) = WorkflowEngine.movePlace(target, place)
                carRepository.upsert(updated)
                if (closeQuickPlace) activeSheet.value = ActiveSheet.None
                showToast(msg)
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun updateCar(
        carId: String,
        recordUndo: Boolean = false,
        transform: (ServiceCar) -> ServiceCar
    ) {
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = if (recordUndo) snapshotAndGet() else carRepository.getAllCars()
                val target = all.firstOrNull { it.id == carId } ?: return@withLock
                val updated = transform(target)
                if (updated.customerType == CustomerType.PND && (updated.driverName.isNotBlank() || updated.driverPhone.isNotBlank())) {
                    prefsRepository.saveDriver(updated.driverName, updated.driverPhone)
                }
                carRepository.upsert(updated)
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun setJobType(carId: String, type: JobType) =
        updateCar(carId, recordUndo = true) {
            it.copy(
                type = type,
                updatedAt = System.currentTimeMillis()
            )
        }

    fun setCustomerType(carId: String, type: CustomerType) =
        updateCar(carId, recordUndo = true) {
            it.copy(
                customerType = type,
                isCustomerWaiting = type != CustomerType.PND && it.isCustomerWaiting,
                updatedAt = System.currentTimeMillis()
            )
        }

    fun setCustomerWaiting(carId: String, waiting: Boolean) =
        updateCar(carId, recordUndo = true) {
            it.copy(
                isCustomerWaiting = waiting && it.customerType == CustomerType.WALK_IN,
                updatedAt = System.currentTimeMillis()
            )
        }

    fun setFuelLevel(carId: String, level: FuelLevel) =
        updateCar(carId) { it.copy(fuelLevel = level, updatedAt = System.currentTimeMillis()) }

    fun setPaymentMode(carId: String, mode: PaymentMode) =
        updateCar(carId) { it.copy(paymentMode = mode, updatedAt = System.currentTimeMillis()) }

    fun setPromisedAt(carId: String, promisedMillis: Long?) =
        updateCar(carId, recordUndo = true) {
            it.copy(
                promisedAt = promisedMillis,
                updatedAt = System.currentTimeMillis()
            )
        }

    fun addAdditionalWork(carId: String, what: String, estimatedCost: Double? = null) {
        val trimmed = what.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = snapshotAndGet()
                val target = all.firstOrNull { it.id == carId } ?: return@withLock
                val now = System.currentTimeMillis()
                val item = AdditionalWork(
                    id = UUID.randomUUID().toString(),
                    what = trimmed,
                    status = AdditionalWorkStatus.FOUND,
                    updatedAt = now,
                    estimatedCost = estimatedCost
                )
                carRepository.upsert(
                    target.copy(
                        additionalWork = target.additionalWork + item,
                        updatedAt = now
                    )
                )
                showToast("${WorkflowEngine.formatPlate(target.plate)} · $trimmed added — call customer")
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun setAdditionalStatus(carId: String, itemId: String, status: AdditionalWorkStatus) {
        performAction(carId, CarAction.SetAdditionalStatus(itemId, status, status.label))
    }

    fun removeAdditionalWork(carId: String, itemId: String) {
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = snapshotAndGet()
                val target = all.firstOrNull { it.id == carId } ?: return@withLock
                carRepository.upsert(
                    target.copy(
                        additionalWork = target.additionalWork.filterNot { it.id == itemId },
                        updatedAt = System.currentTimeMillis()
                    )
                )
                showToast("Additional work removed")
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun deleteCar(carId: String) {
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = snapshotAndGet()
                val target = all.firstOrNull { it.id == carId } ?: return@withLock
                carRepository.deleteById(carId)
                activeSheet.value = ActiveSheet.None
                showToast("${WorkflowEngine.formatPlate(target.plate)} removed")
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun markAllAccountsGiven() {
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = carRepository.getAllCars()
                val pending = all.filter { it.isDelivered && it.steps.acc == null }
                if (pending.isEmpty()) return@withLock
                val now = System.currentTimeMillis()
                val updated =
                    pending.map { it.copy(steps = it.steps.copy(acc = now), updatedAt = now) }
                carRepository.upsertAll(updated)
                val word = if (updated.size == 1) "copy" else "copies"
                showToast("${updated.size} $word marked given to accounts")
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun clearSamples() {
        viewModelScope.launch {
            carMutationMutex.withLock {
                carRepository.clearSamples()
                showToast("Sample cars cleared")
            }
        }
        nowMillis.value = System.currentTimeMillis()
    }

    fun undoLastChange() {
        val snap = undoSnapshot ?: return
        undoSnapshot = null
        toast.value = null
        viewModelScope.launch {
            carMutationMutex.withLock {
                carRepository.replaceAll(snap)
            }
        }
    }

    fun dismissToast() {
        toast.value = null
    }

    // ---------- Filters ----------

    fun setSort(sort: SortOption) = filterState.update { it.copy(sort = sort) }

    fun toggleSectionFilter(section: BoardSection) = filterState.update {
        it.copy(sections = if (section in it.sections) it.sections - section else it.sections + section)
    }

    fun toggleJobTypeFilter(type: JobType) = filterState.update {
        it.copy(jobTypes = if (type in it.jobTypes) it.jobTypes - type else it.jobTypes + type)
    }

    fun toggleCustomerTypeFilter(type: CustomerType) = filterState.update {
        it.copy(customerTypes = if (type in it.customerTypes) it.customerTypes - type else it.customerTypes + type)
    }

    fun togglePlaceFilter(place: WorkshopPlace) = filterState.update {
        it.copy(places = if (place in it.places) it.places - place else it.places + place)
    }

    fun toggleNoPlaceFilter() = filterState.update { it.copy(includeNoPlace = !it.includeNoPlace) }

    fun setDaysFilter(days: DaysFilter) = filterState.update { it.copy(days = days) }

    fun setTimeBucketFilter(bucket: TimeBucketFilter) =
        filterState.update { it.copy(timeBucket = bucket) }

    fun setWaitFilter(wait: WaitFilter) = filterState.update { it.copy(wait = wait) }

    fun toggleLateOnly() = filterState.update { it.copy(lateOnly = !it.lateOnly) }

    fun toggleCustomerWaitingOnly() = filterState.update {
        it.copy(customerWaitingOnly = !it.customerWaitingOnly)
    }

    fun toggleDateFilter(dateKey: String) = filterState.update {
        it.copy(
            selectedDates = if (dateKey in it.selectedDates) {
                it.selectedDates - dateKey
            } else {
                it.selectedDates + dateKey
            }
        )
    }

    fun clearDateFilters() = filterState.update { it.copy(selectedDates = emptySet()) }

    fun resetFilters() {
        filterState.value = FilterState()
    }

    fun removeFilterChip(chip: ActiveFilterChip) {
        filterState.update { f ->
            when (chip.kind) {
                FilterChipKind.SORT -> f.copy(sort = SortOption.ENTRY_OLDEST)
                FilterChipKind.SECTION -> f.copy(sections = f.sections.filterNot { it.code == chip.payload }
                    .toSet())

                FilterChipKind.JOB_TYPE -> f.copy(jobTypes = f.jobTypes.filterNot { it.code == chip.payload }
                    .toSet())

                FilterChipKind.CUSTOMER_TYPE -> f.copy(customerTypes = f.customerTypes.filterNot { it.code == chip.payload }
                    .toSet())

                FilterChipKind.PLACE -> f.copy(places = f.places.filterNot { it.code == chip.payload }
                    .toSet())

                FilterChipKind.NO_PLACE -> f.copy(includeNoPlace = false)
                FilterChipKind.DAYS -> f.copy(days = DaysFilter.ANY)
                FilterChipKind.TIME -> f.copy(timeBucket = TimeBucketFilter.ANY)
                FilterChipKind.WAIT -> f.copy(wait = WaitFilter.ANY)
                FilterChipKind.DATES -> f.copy(selectedDates = emptySet())
                FilterChipKind.LATE -> f.copy(lateOnly = false)
                FilterChipKind.CUSTOMER_WAITING -> f.copy(customerWaitingOnly = false)
            }
        }
    }

    // ---------- Preferences ----------

    fun setThemePreset(preset: ThemePreset) {
        viewModelScope.launch { prefsRepository.setThemePreset(preset) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun setCardDensity(density: CardDensity) {
        viewModelScope.launch { prefsRepository.setCardDensity(density) }
    }

    fun setUseExpressiveMotion(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setUseExpressiveMotion(enabled) }
    }

    fun setShowQuickActions(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowQuickActions(show) }
    }

    // ---------- Backup / Restore / CSV / Customer Messaging ----------

    fun buildBackupJson(onReady: (String) -> Unit) {
        val carsSnapshot = uiState.value.allCars
        viewModelScope.launch {
            val encoded = withContext(Dispatchers.Default) {
                backupJson.encodeToString(BackupPayload(cars = carsSnapshot))
            }
            onReady(encoded)
        }
    }

    fun restoreFromBackupJson(rawJson: String) {
        viewModelScope.launch {
            carMutationMutex.withLock {
                val parsed = withContext(Dispatchers.Default) {
                    runCatching { backupJson.decodeFromString<BackupPayload>(rawJson.trim()) }
                }
                parsed.onSuccess { payload ->
                    snapshotAndGet()
                    carRepository.replaceAll(payload.cars)
                    showToast("Restored ${payload.cars.size} cars")
                }.onFailure {
                    showToast("Paste a valid Service Desk backup JSON first", canUndo = false)
                }
            }
        }
    }

    fun exportCsvText(onReady: (String) -> Unit) {
        val carsSnapshot = uiState.value.allCars
        viewModelScope.launch {
            val csv = withContext(Dispatchers.Default) {
                csvUseCase.exportToCsv(carsSnapshot)
            }
            onReady(csv)
        }
    }

    fun importCsv(rawCsv: String, onlyOpen: Boolean) {
        if (rawCsv.isBlank()) {
            activeSheet.value = ActiveSheet.CsvImport("Paste CSV text or pick a .csv file first.")
            return
        }
        viewModelScope.launch {
            carMutationMutex.withLock {
                val all = snapshotAndGet()
                val result = withContext(Dispatchers.Default) {
                    csvUseCase.importFromCsv(rawCsv, all, onlyOpen)
                }
                if (result.error == null) {
                    carRepository.replaceAll(result.cars)
                    activeSheet.value = ActiveSheet.CsvImport(result.summaryMessage)
                    showToast(result.summaryMessage.substringBefore('.'))
                } else {
                    activeSheet.value = ActiveSheet.CsvImport(result.error)
                }
            }
        }
    }

    fun formatCustomerUpdate(car: ServiceCar): String = messageUseCase(car)

    fun showTransientMessage(message: String) {
        showToast(message, canUndo = false)
    }

    // ---------- Helpers ----------

    private suspend fun snapshotAndGet(): List<ServiceCar> {
        val current = carRepository.getAllCars()
        undoSnapshot = current
        return current
    }

    private fun showToast(text: String, canUndo: Boolean = true) {
        toastCounter++
        toast.value = ToastMessage(id = toastCounter, text = text, canUndo = canUndo)
    }

    private fun buildFilterChips(f: FilterState): List<ActiveFilterChip> = buildList {
        if (f.sort != SortOption.ENTRY_OLDEST) {
            add(ActiveFilterChip("sort", "Sort: ${f.sort.label}", FilterChipKind.SORT))
        }
        f.sections.forEach {
            add(ActiveFilterChip("sec-${it.code}", it.label, FilterChipKind.SECTION, it.code))
        }
        f.jobTypes.forEach {
            add(ActiveFilterChip("type-${it.code}", it.label, FilterChipKind.JOB_TYPE, it.code))
        }
        f.customerTypes.forEach {
            add(
                ActiveFilterChip(
                    "cust-${it.code}",
                    it.label,
                    FilterChipKind.CUSTOMER_TYPE,
                    it.code
                )
            )
        }
        f.places.forEach {
            add(
                ActiveFilterChip(
                    "place-${it.code}",
                    "At ${it.label}",
                    FilterChipKind.PLACE,
                    it.code
                )
            )
        }
        if (f.includeNoPlace) {
            add(ActiveFilterChip("no-place", "No place", FilterChipKind.NO_PLACE))
        }
        if (f.days != DaysFilter.ANY) {
            add(ActiveFilterChip("days", "Entered: ${f.days.label}", FilterChipKind.DAYS))
        }
        if (f.timeBucket != TimeBucketFilter.ANY) {
            add(
                ActiveFilterChip(
                    "time",
                    "In ${f.timeBucket.label.lowercase()}",
                    FilterChipKind.TIME
                )
            )
        }
        if (f.wait != WaitFilter.ANY) {
            add(
                ActiveFilterChip(
                    "wait",
                    "Waiting ${f.wait.label.lowercase()}",
                    FilterChipKind.WAIT
                )
            )
        }
        if (f.selectedDates.isNotEmpty()) {
            val label = if (f.selectedDates.size == 1) {
                TimeFormatter.shortDateFromKey(f.selectedDates.first())
            } else {
                "${f.selectedDates.size} dates"
            }
            add(ActiveFilterChip("dates", label, FilterChipKind.DATES))
        }
        if (f.lateOnly) {
            add(ActiveFilterChip("late", "Late only", FilterChipKind.LATE))
        }
        if (f.customerWaitingOnly) {
            add(
                ActiveFilterChip(
                    "cust-waiting",
                    "Customer waiting",
                    FilterChipKind.CUSTOMER_WAITING
                )
            )
        }
    }

    private data class DerivedBoardData(
        val allCars: List<ServiceCar>,
        val filteredCars: List<ServiceCar>,
        val groupedCars: Map<BoardSection, List<ServiceCar>>,
        val sectionCounts: Map<BoardSection, Int>,
        val openCarsSorted: List<ServiceCar>,
        val filter: FilterState,
        val activeFilterChips: List<ActiveFilterChip>,
        val stats: WorkshopStats,
        val nowMillis: Long,
        val hasSamples: Boolean
    )

    private data class UiControls(
        val query: String,
        val searchNumericKb: Boolean,
        val sheet: ActiveSheet,
        val toast: ToastMessage?
    )
}
