package com.raye.servicedesk.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import com.raye.servicedesk.domain.util.TimeFormatter
import com.raye.servicedesk.ui.components.ExpressiveTopBar
import com.raye.servicedesk.ui.components.SwipeableCarCard
import com.raye.servicedesk.ui.sheets.AddCarIslandDialog
import com.raye.servicedesk.ui.sheets.CarDetailSheet
import com.raye.servicedesk.ui.sheets.CsvImportSheet
import com.raye.servicedesk.ui.sheets.DriverManagerSheet
import com.raye.servicedesk.ui.sheets.FilterSortSheet
import com.raye.servicedesk.ui.sheets.FloorRoundSheet
import com.raye.servicedesk.ui.sheets.MenuSettingsSheet
import com.raye.servicedesk.ui.sheets.QuickPlaceSheet
import com.raye.servicedesk.ui.sheets.ShiftSummarySheet
import com.raye.servicedesk.ui.state.ActiveSheet
import com.raye.servicedesk.ui.state.ServiceDeskUiState
import com.raye.servicedesk.ui.theme.ServiceDeskThemeTokens
import com.raye.servicedesk.ui.viewmodel.ServiceDeskViewModel
import kotlinx.coroutines.launch

@Composable
fun ServiceDeskScreen(
    state: ServiceDeskUiState,
    viewModel: ServiceDeskViewModel
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val motion = MaterialTheme.motionScheme
    val semantic = ServiceDeskThemeTokens.semantic

    val sections = BoardSection.entries
    val pagerState = rememberPagerState(
        initialPage = sections.indexOf(state.preferences.activeTab).coerceAtLeast(0),
        pageCount = { sections.size }
    )

    // Keep pager and preference tab in sync
    LaunchedEffect(state.preferences.activeTab) {
        val target = sections.indexOf(state.preferences.activeTab)
        if (target >= 0 && pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target, animationSpec = motion.defaultSpatialSpec())
        }
    }
    LaunchedEffect(pagerState.settledPage) {
        val settled = sections.getOrNull(pagerState.settledPage) ?: return@LaunchedEffect
        if (settled != state.preferences.activeTab) {
            viewModel.selectTab(settled)
        }
    }

    // Undo Snackbar
    LaunchedEffect(state.toast?.id) {
        val t = state.toast ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = t.text,
            actionLabel = if (t.canUndo) "Undo" else null,
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoLastChange()
        } else {
            viewModel.dismissToast()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ExpressiveTopBar(
                nowMillis = state.nowMillis,
                openCount = state.stats.openCount,
                lateCount = state.stats.lateCount,
                searchQuery = state.searchQuery,
                searchNumericKeyboard = state.searchNumericKeyboard,
                activeTab = sections[pagerState.currentPage],
                sectionCounts = state.sectionCounts,
                filterChips = state.activeFilterChips,
                onSearchQueryChange = viewModel::onSearchQueryChange,
                onSearchSubmit = {
                    val q = WorkflowEngine.normalizePlate(state.searchQuery)
                    if (q.isNotEmpty()) {
                        val matches = state.filteredCars
                        if (matches.size == 1) {
                            viewModel.openCarDetail(matches.first().id)
                        } else if (matches.isEmpty()) {
                            viewModel.openAddCar(q)
                        }
                    }
                },
                onToggleKeyboardMode = viewModel::toggleSearchKeyboardMode,
                onSelectTab = { section ->
                    scope.launch {
                        pagerState.animateScrollToPage(
                            sections.indexOf(section),
                            animationSpec = motion.defaultSpatialSpec()
                        )
                    }
                    viewModel.selectTab(section)
                },
                onOpenMenu = viewModel::openMenuSettings,
                onOpenSummary = viewModel::openShiftSummary,
                onOpenRound = viewModel::openFloorRound,
                onOpenFilter = viewModel::openFilterSort,
                onRemoveFilterChip = viewModel::removeFilterChip,
                onClearAllFilters = viewModel::resetFilters
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = state.activeSheet is ActiveSheet.None,
                enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                FloatingActionButton(
                    onClick = { viewModel.openAddCar(WorkflowEngine.normalizePlate(state.searchQuery)) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add car")
                }
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding),
                beyondViewportPageCount = 1
            ) { pageIndex ->
                val section = sections[pageIndex]
                val carsInTab = state.groupedCars[section].orEmpty()
                val queryPlate = WorkflowEngine.normalizePlate(state.searchQuery)
                val showNoMatchAdd = queryPlate.isNotEmpty() && state.filteredCars.isEmpty()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = innerPadding.calculateTopPadding() + 8.dp,
                        bottom = innerPadding.calculateBottomPadding() + 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (state.hasSamples && section == BoardSection.NEEDS_ME) {
                        item(key = "sample-banner", contentType = "banner") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Preview with sample cars",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = viewModel::clearSamples) {
                                        Text("Clear samples", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    // Bulk accounts banner on Done tab
                    if (section == BoardSection.DONE) {
                        val pendingAccCount = carsInTab.count { it.steps.acc == null }
                        if (pendingAccCount > 0) {
                            item(key = "acc-bulk-banner", contentType = "banner") {
                                Surface(
                                    onClick = viewModel::markAllAccountsGiven,
                                    shape = RoundedCornerShape(16.dp),
                                    color = semantic.doneContainer.copy(alpha = 0.55f),
                                    border = BorderStroke(1.5.dp, semantic.done),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.DoneAll,
                                            contentDescription = null,
                                            tint = semantic.onDoneContainer
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        val word = if (pendingAccCount == 1) "copy" else "copies"
                                        Text(
                                            text = "$pendingAccCount job card $word to accounts — mark all given",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = semantic.onDoneContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showNoMatchAdd) {
                        item(key = "add-query-cta", contentType = "cta") {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "No open car matches “${WorkflowEngine.formatPlate(queryPlate)}”",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Button(
                                        onClick = { viewModel.openAddCar(queryPlate) },
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Add ${WorkflowEngine.formatPlate(queryPlate)}")
                                    }
                                }
                            }
                        }
                    }

                    if (carsInTab.isEmpty()) {
                        if (!showNoMatchAdd) {
                            item(key = "empty-$section", contentType = "empty") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.DirectionsCar,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier.height(40.dp)
                                    )
                                    Text(
                                        text = "No cars in ${section.label}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Swipe right on a card to move it forward, or left to edit.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    } else if (section == BoardSection.DONE) {
                        var lastDay = ""
                        carsInTab.forEach { car ->
                            val dayKey = WorkflowEngine.dayOf(car)
                            if (dayKey != lastDay) {
                                lastDay = dayKey
                                item(key = "day-$dayKey", contentType = "day_header") {
                                    Text(
                                        text = TimeFormatter.dayHeader(dayKey),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                                    )
                                }
                            }
                            item(key = car.id, contentType = state.preferences.cardDensity.name) {
                                SwipeableCarCard(
                                    car = car,
                                    density = state.preferences.cardDensity,
                                    showQuickActions = state.preferences.showQuickActionsOnCard,
                                    nowMillis = state.nowMillis,
                                    onOpenDetail = { viewModel.openCarDetail(car.id) },
                                    onOpenPlace = { viewModel.openQuickPlace(car.id) },
                                    onPerformAction = { action -> viewModel.performAction(car.id, action) },
                                    onSwipeAdvance = { viewModel.swipeAdvanceCar(car.id) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = motion.fastEffectsSpec(),
                                        placementSpec = motion.defaultSpatialSpec(),
                                        fadeOutSpec = motion.fastEffectsSpec()
                                    )
                                )
                            }
                        }
                    } else {
                        items(
                            items = carsInTab,
                            key = { it.id },
                            contentType = { state.preferences.cardDensity.name }
                        ) { car ->
                            SwipeableCarCard(
                                car = car,
                                density = state.preferences.cardDensity,
                                showQuickActions = state.preferences.showQuickActionsOnCard,
                                nowMillis = state.nowMillis,
                                onOpenDetail = { viewModel.openCarDetail(car.id) },
                                onOpenPlace = { viewModel.openQuickPlace(car.id) },
                                onPerformAction = { action -> viewModel.performAction(car.id, action) },
                                onSwipeAdvance = { viewModel.swipeAdvanceCar(car.id) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = motion.fastEffectsSpec(),
                                    placementSpec = motion.defaultSpatialSpec(),
                                    fadeOutSpec = motion.fastEffectsSpec()
                                )
                            )
                        }
                    }

                    // Footer CSV Import button (from HTML)
                    item(key = "import-footer-$section", contentType = "footer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(
                                onClick = viewModel::openCsvImport,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Import cars from CSV")
                            }
                        }
                    }
                }
            }
        }
    }

    // Active Sheets & Dialogs
    when (val sheet = state.activeSheet) {
        ActiveSheet.None -> Unit
        is ActiveSheet.AddCar -> AddCarIslandDialog(
            wizard = sheet.wizard,
            existingCars = state.allCars,
            savedDrivers = state.allDrivers,
            onUpdateWizard = viewModel::updateAddWizard,
            onNext = viewModel::submitAddWizardStep,
            onBack = viewModel::previousAddWizardStep,
            onDismiss = viewModel::dismissSheet
        )
        is ActiveSheet.CarDetail -> state.detailCar?.let { car ->
            CarDetailSheet(
                car = car,
                nowMillis = state.nowMillis,
                savedDrivers = state.allDrivers,
                onSetJobType = { viewModel.setJobType(car.id, it) },
                onSetCustomerType = { viewModel.setCustomerType(car.id, it) },
                onSetCustomerWaiting = { viewModel.setCustomerWaiting(car.id, it) },
                onSetFuelLevel = { viewModel.setFuelLevel(car.id, it) },
                onSetPaymentMode = { viewModel.setPaymentMode(car.id, it) },
                onSetPromisedAt = { viewModel.setPromisedAt(car.id, it) },
                onUpdateCar = { transform -> viewModel.updateCar(car.id, transform = transform) },
                onMovePlace = { viewModel.moveCarPlace(car.id, it) },
                onToggleStep = { viewModel.toggleStep(car.id, it) },
                onAddAdditionalWork = { what, cost -> viewModel.addAdditionalWork(car.id, what, cost) },
                onSetAdditionalStatus = { id, st -> viewModel.setAdditionalStatus(car.id, id, st) },
                onRemoveAdditionalWork = { id -> viewModel.removeAdditionalWork(car.id, id) },
                onFormatCustomerUpdate = { updatedCar -> viewModel.formatCustomerUpdate(updatedCar) },
                onDeleteCar = { viewModel.deleteCar(car.id) },
                onDismiss = viewModel::dismissSheet
            )
        }
        is ActiveSheet.QuickPlace -> state.quickPlaceCar?.let { car ->
            QuickPlaceSheet(
                car = car,
                onSelectPlace = { viewModel.moveCarPlace(car.id, it, closeQuickPlace = true) },
                onDismiss = viewModel::dismissSheet
            )
        }
        ActiveSheet.FloorRound -> FloorRoundSheet(
            openCars = state.openCarsSorted,
            nowMillis = state.nowMillis,
            onMovePlace = { id, place -> viewModel.moveCarPlace(id, place) },
            onDismiss = viewModel::dismissSheet
        )
        ActiveSheet.FilterSort -> FilterSortSheet(
            filter = state.filter,
            matchingCount = state.filteredCars.size,
            onSetSort = viewModel::setSort,
            onToggleSection = viewModel::toggleSectionFilter,
            onToggleJobType = viewModel::toggleJobTypeFilter,
            onToggleCustomerType = viewModel::toggleCustomerTypeFilter,
            onTogglePlace = viewModel::togglePlaceFilter,
            onToggleNoPlace = viewModel::toggleNoPlaceFilter,
            onSetDays = viewModel::setDaysFilter,
            onSetTimeBucket = viewModel::setTimeBucketFilter,
            onSetWait = viewModel::setWaitFilter,
            onToggleLateOnly = viewModel::toggleLateOnly,
            onToggleCustomerWaitingOnly = viewModel::toggleCustomerWaitingOnly,
            onReset = viewModel::resetFilters,
            onDismiss = viewModel::dismissSheet
        )
        ActiveSheet.MenuSettings -> MenuSettingsSheet(
            cars = state.allCars,
            selectedDates = state.filter.selectedDates,
            preferences = state.preferences,
            hasSamples = state.hasSamples,
            onToggleDate = viewModel::toggleDateFilter,
            onClearDates = viewModel::clearDateFilters,
            onSetThemePreset = viewModel::setThemePreset,
            onSetThemeMode = viewModel::setThemeMode,
            onSetCardDensity = viewModel::setCardDensity,
            onSetExpressiveMotion = viewModel::setUseExpressiveMotion,
            onSetShowQuickActions = viewModel::setShowQuickActions,
            onOpenShiftSummary = viewModel::openShiftSummary,
            onOpenCsvImport = viewModel::openCsvImport,
            onExportCsvText = viewModel::exportCsvText,
            onBuildBackupJson = viewModel::buildBackupJson,
            onRestoreBackupJson = viewModel::restoreFromBackupJson,
            onClearSamples = viewModel::clearSamples,
            onShowMessage = viewModel::showTransientMessage,
            onOpenDriverManager = viewModel::openDriverManager,
            onDismiss = viewModel::dismissSheet
        )
        ActiveSheet.ShiftSummary -> ShiftSummarySheet(
            stats = state.stats,
            onFilterLateOnly = {
                viewModel.resetFilters()
                viewModel.toggleLateOnly()
                viewModel.dismissSheet()
            },
            onDismiss = viewModel::dismissSheet
        )
        is ActiveSheet.CsvImport -> CsvImportSheet(
            statusMessage = sheet.message,
            onImport = viewModel::importCsv,
            onDismiss = viewModel::dismissSheet
        )
        ActiveSheet.DriverManager -> DriverManagerSheet(
            drivers = state.allDrivers,
            onSaveDriver = viewModel::saveDriver,
            onRemoveDriver = viewModel::removeDriver,
            onDismiss = viewModel::dismissSheet
        )
    }
}
