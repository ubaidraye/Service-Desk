package com.raye.servicedesk.ui.sheets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CarCatalog
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.DriverRecord
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import com.raye.servicedesk.ui.components.NumberPlateBadge
import com.raye.servicedesk.ui.components.PlateSize
import com.raye.servicedesk.ui.state.AddCarWizardState
import com.raye.servicedesk.ui.theme.ServiceDeskThemeTokens

@Composable
fun AddCarIslandDialog(
    wizard: AddCarWizardState,
    existingCars: List<ServiceCar>,
    savedDrivers: List<DriverRecord> = emptyList(),
    onUpdateWizard: ((AddCarWizardState) -> AddCarWizardState) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onDismiss: () -> Unit
) {
    val motion = MaterialTheme.motionScheme
    val semantic = ServiceDeskThemeTokens.semantic
    val normalizedPlate = WorkflowEngine.normalizePlate(wizard.plateInput)
    val existingOpen = remember(normalizedPlate, existingCars) {
        if (normalizedPlate.isEmpty()) null else existingCars.firstOrNull {
            it.plate == normalizedPlate && WorkflowEngine.nextAction(it).section != BoardSection.DONE
        }
    }
    val invalidPlate = normalizedPlate.isNotEmpty() && !WorkflowEngine.isValidPlate(normalizedPlate)
    var forceTextKeyboard by remember { mutableStateOf(false) }

    val numericKeyboard = remember(wizard.plateInput, forceTextKeyboard) {
        if (forceTextKeyboard) false else WorkflowEngine.shouldUseNumericKeyboard(wizard.plateInput)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 6.dp,
                shadowElevation = 14.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    // Header with expressive morphing step dots
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(4) { idx ->
                                val active = idx == wizard.step
                                val width by animateDpAsState(
                                    targetValue = if (active) 22.dp else 8.dp,
                                    animationSpec = motion.fastSpatialSpec(),
                                    label = "dotWidth"
                                )
                                Box(
                                    modifier = Modifier
                                        .height(8.dp)
                                        .width(width)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            when {
                                                active -> MaterialTheme.colorScheme.primary
                                                idx < wizard.step -> semantic.done
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            }
                                        )
                                )
                            }
                        }
                        Text(
                            text = when (wizard.step) {
                                0 -> "Car number"
                                1 -> "Who brought it?"
                                2 -> "Model"
                                else -> "Colour"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = wizard.step,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(motion.defaultSpatialSpec()) { dir * it / 3 } +
                                fadeIn(motion.fastEffectsSpec())) togetherWith
                                (slideOutHorizontally(motion.defaultSpatialSpec()) { -dir * it / 3 } +
                                    fadeOut(motion.fastEffectsSpec()))
                        },
                        label = "wizardPage"
                    ) { step ->
                        when (step) {
                            0 -> {
                                val focusRequester = remember { FocusRequester() }
                                LaunchedEffect(Unit) {
                                    runCatching { focusRequester.requestFocus() }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = wizard.plateInput,
                                        onValueChange = { raw ->
                                            onUpdateWizard { it.copy(plateInput = raw.uppercase()) }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(focusRequester),
                                        singleLine = true,
                                        placeholder = { Text("e.g. MH12AB1234") },
                                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                                            letterSpacing = 1.6.sp,
                                            fontWeight = FontWeight.Black
                                        ),
                                        leadingIcon = {
                                            Icon(Icons.Rounded.DirectionsCar, contentDescription = null)
                                        },
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Characters,
                                            keyboardType = if (numericKeyboard) KeyboardType.Number else KeyboardType.Text,
                                            imeAction = ImeAction.Next
                                        ),
                                        keyboardActions = KeyboardActions(onNext = { onNext() }),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        TextButton(onClick = { forceTextKeyboard = !forceTextKeyboard }) {
                                            Icon(
                                                Icons.Rounded.Keyboard,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (numericKeyboard) "Switch to letters" else "Switch to numbers")
                                        }
                                        if (normalizedPlate.isNotEmpty()) {
                                            NumberPlateBadge(plate = normalizedPlate, size = PlateSize.COMPACT)
                                        }
                                    }
                                    Text(
                                        text = when {
                                            existingOpen != null -> "Already open — tap Open car to view it."
                                            invalidPlate -> "Doesn’t look like a standard plate. Next adds it anyway."
                                            else -> "Inventory, entry time, visit ID and place (G) are set automatically."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (existingOpen != null || invalidPlate) {
                                            semantic.lateAlert
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        fontWeight = if (existingOpen != null || invalidPlate) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            }

                            1 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CustomerChoiceCard(
                                            title = "Customer",
                                            subtitle = "Walk-in",
                                            icon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                            selected = wizard.customerType == CustomerType.WALK_IN,
                                            onClick = {
                                                onUpdateWizard {
                                                    val keepHere = it.customerName.isNotBlank() ||
                                                        it.phone.isNotBlank() ||
                                                        it.isCustomerWaiting
                                                    it.copy(
                                                        customerType = CustomerType.WALK_IN,
                                                        step = if (keepHere) 1 else 2
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        CustomerChoiceCard(
                                            title = "Pickup & drop",
                                            subtitle = "Driver",
                                            icon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null) },
                                            selected = wizard.customerType == CustomerType.PND,
                                            onClick = {
                                                onUpdateWizard {
                                                    it.copy(
                                                        customerType = CustomerType.PND,
                                                        isCustomerWaiting = false
                                                    )
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    AnimatedVisibility(
                                        visible = wizard.customerType == CustomerType.PND,
                                        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                                        exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            if (savedDrivers.isNotEmpty()) {
                                                Text(
                                                    text = "Quick select saved driver",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                FlowRow(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    val filteredDrivers = remember(savedDrivers, wizard.driverName, wizard.driverPhone) {
                                                        val qName = wizard.driverName.trim().lowercase()
                                                        val qPhone = wizard.driverPhone.trim()
                                                        if (qName.isEmpty() && qPhone.isEmpty()) savedDrivers
                                                        else savedDrivers.filter {
                                                            (qName.isNotEmpty() && it.name.lowercase().contains(qName)) ||
                                                            (qPhone.isNotEmpty() && it.phone.contains(qPhone))
                                                        }
                                                    }
                                                    filteredDrivers.take(6).forEach { driver ->
                                                        val isSelected = wizard.driverName.trim().equals(driver.name, ignoreCase = true) &&
                                                            wizard.driverPhone.trim() == driver.phone
                                                        Surface(
                                                            onClick = {
                                                                onUpdateWizard {
                                                                    it.copy(
                                                                        driverName = driver.name,
                                                                        driverPhone = driver.phone
                                                                    )
                                                                }
                                                            },
                                                            shape = RoundedCornerShape(20.dp),
                                                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                            ) {
                                                                Icon(
                                                                    Icons.Rounded.LocalShipping,
                                                                    contentDescription = null,
                                                                    modifier = Modifier.size(14.dp),
                                                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                                Text(
                                                                    text = driver.displayName,
                                                                    fontSize = 12.sp,
                                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            OutlinedTextField(
                                                value = wizard.driverName,
                                                onValueChange = { v -> onUpdateWizard { it.copy(driverName = v) } },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                label = { Text("Driver name") },
                                                leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null) },
                                                keyboardOptions = KeyboardOptions(
                                                    capitalization = KeyboardCapitalization.Words,
                                                    imeAction = ImeAction.Next
                                                ),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            OutlinedTextField(
                                                value = wizard.driverPhone,
                                                onValueChange = { v -> onUpdateWizard { it.copy(driverPhone = v) } },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                label = { Text("Driver phone number") },
                                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                                keyboardOptions = KeyboardOptions(
                                                    keyboardType = KeyboardType.Phone,
                                                    imeAction = ImeAction.Next
                                                ),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                        }
                                    }
                                    AnimatedVisibility(
                                        visible = wizard.customerType != CustomerType.PND,
                                        enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                                        exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
                                    ) {
                                        val isWaiting = wizard.isCustomerWaiting
                                        Surface(
                                            onClick = {
                                                onUpdateWizard {
                                                    it.copy(
                                                        customerType = CustomerType.WALK_IN,
                                                        isCustomerWaiting = !it.isCustomerWaiting
                                                    )
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isWaiting) semantic.waitingContainer
                                            else MaterialTheme.colorScheme.surfaceContainerLow,
                                            contentColor = if (isWaiting) semantic.onWaitingContainer
                                            else MaterialTheme.colorScheme.onSurface,
                                            border = BorderStroke(
                                                width = if (isWaiting) 1.5.dp else 1.dp,
                                                color = if (isWaiting) semantic.waiting
                                                else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    Icons.Rounded.HourglassTop,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                    tint = if (isWaiting) semantic.waiting
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = if (isWaiting) "Customer waiting (priority)" else "Customer waiting at desk?",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isWaiting) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = wizard.customerName,
                                        onValueChange = { v -> onUpdateWizard { it.copy(customerName = v) } },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        label = { Text("Customer name (optional)") },
                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = wizard.phone,
                                        onValueChange = { v -> onUpdateWizard { it.copy(phone = v) } },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        label = { Text("Customer phone (optional, for calls / WhatsApp)") },
                                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }
                            }

                            2 -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // Brand category quick selector
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CarCatalog.brands.forEach { brandName ->
                                            val selected = wizard.brand == brandName
                                            Surface(
                                                onClick = { onUpdateWizard { it.copy(brand = brandName) } },
                                                shape = RoundedCornerShape(20.dp),
                                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Text(
                                                    text = brandName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    val currentBrandModels = remember(wizard.brand) { CarCatalog.modelsForBrand(wizard.brand) }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        maxItemsInEachRow = 3
                                    ) {
                                        currentBrandModels.forEach { model ->
                                            val selected = wizard.model == model
                                            Surface(
                                                onClick = {
                                                    onUpdateWizard { it.copy(model = model, step = 3) }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerLow
                                                },
                                                contentColor = if (selected) {
                                                    MaterialTheme.colorScheme.surface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                                    Text(
                                                        text = model,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = if (wizard.model in currentBrandModels) "" else wizard.model,
                                        onValueChange = { v -> onUpdateWizard { it.copy(model = v) } },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        placeholder = { Text("Other ${wizard.brand} model") },
                                        shape = RoundedCornerShape(14.dp),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Next
                                        ),
                                        keyboardActions = KeyboardActions(onNext = { onNext() })
                                    )
                                }
                            }

                            else -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        maxItemsInEachRow = 3
                                    ) {
                                        CarCatalog.colours.forEach { swatch ->
                                            val selected = wizard.colour == swatch.name
                                            Surface(
                                                onClick = {
                                                    onUpdateWizard { it.copy(colour = swatch.name) }
                                                    onNext()
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(50.dp),
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceContainerLow
                                                },
                                                contentColor = if (selected) {
                                                    MaterialTheme.colorScheme.surface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(swatch.hex))
                                                            .border(1.dp, Color.Black.copy(alpha = 0.25f), CircleShape)
                                                    )
                                                    Text(
                                                        text = swatch.shortName,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        lineHeight = 13.sp,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = if (CarCatalog.colours.any { it.name == wizard.colour }) "" else wizard.colour,
                                        onValueChange = { v -> onUpdateWizard { it.copy(colour = v) } },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        placeholder = { Text("Other colour") },
                                        shape = RoundedCornerShape(14.dp),
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(onDone = { onNext() })
                                    )
                                    // Summary strip
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        NumberPlateBadge(plate = normalizedPlate, size = PlateSize.COMPACT)
                                        Text(
                                            text = buildList {
                                                when {
                                                    wizard.customerType == CustomerType.PND -> {
                                                        add(
                                                            if (wizard.driverName.isNotBlank()) {
                                                                "PnD driver (${wizard.driverName.trim()})"
                                                            } else "PnD driver"
                                                        )
                                                    }
                                                    wizard.isCustomerWaiting -> add("Walk-in · Waiting")
                                                    else -> add("Walk-in")
                                                }
                                                if (wizard.model.isNotBlank()) add(wizard.model)
                                            }.joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Footer buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (wizard.step > 0) {
                            OutlinedButton(
                                onClick = onBack,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Text("Back")
                            }
                        }
                        Button(
                            onClick = onNext,
                            enabled = wizard.step != 0 || normalizedPlate.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text(
                                text = when (wizard.step) {
                                    0 -> if (existingOpen != null) "Open car" else "Next"
                                    1 -> if (wizard.customerType != null) "Next" else "Skip — walk-in"
                                    2 -> if (wizard.model.isNotBlank()) "Next" else "Skip"
                                    else -> "Add car"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerChoiceCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(94.dp),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(10.dp)
        ) {
            icon()
            Spacer(Modifier.height(6.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
