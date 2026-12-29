package com.raye.servicedesk.ui.sheets

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.net.toUri
import com.raye.servicedesk.domain.model.AdditionalWorkStatus
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.DriverRecord
import com.raye.servicedesk.domain.model.FuelLevel
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.PaymentMode
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkflowStep
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import com.raye.servicedesk.domain.util.TimeFormatter
import com.raye.servicedesk.ui.components.ExpressivePill
import com.raye.servicedesk.ui.components.NumberPlateBadge
import com.raye.servicedesk.ui.components.PlateSize
import com.raye.servicedesk.ui.components.SectionLabel
import com.raye.servicedesk.ui.components.rememberExpandedSheetState
import com.raye.servicedesk.ui.theme.ServiceDeskThemeTokens
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarDetailSheet(
    car: ServiceCar,
    nowMillis: Long,
    savedDrivers: List<DriverRecord> = emptyList(),
    onSetJobType: (JobType) -> Unit,
    onSetCustomerType: (CustomerType) -> Unit,
    onSetCustomerWaiting: (Boolean) -> Unit,
    onSetFuelLevel: (FuelLevel) -> Unit,
    onSetPaymentMode: (PaymentMode) -> Unit,
    onSetPromisedAt: (Long?) -> Unit,
    onUpdateCar: ((ServiceCar) -> ServiceCar) -> Unit,
    onMovePlace: (WorkshopPlace) -> Unit,
    onToggleStep: (WorkflowStep) -> Unit,
    onAddAdditionalWork: (String, Double?) -> Unit,
    onSetAdditionalStatus: (String, AdditionalWorkStatus) -> Unit,
    onRemoveAdditionalWork: (String) -> Unit,
    onFormatCustomerUpdate: (ServiceCar) -> String,
    onDeleteCar: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberExpandedSheetState()
    val semantic = ServiceDeskThemeTokens.semantic
    val motion = MaterialTheme.motionScheme
    val next = WorkflowEngine.nextAction(car)

    // Local synchronous text buffers prevent async Room emissions from resetting cursor position or dropping characters.
    var customerNameText by remember(car.id) { mutableStateOf(car.customerName) }
    var phoneText by remember(car.id) { mutableStateOf(car.phone) }
    var driverNameText by remember(car.id) { mutableStateOf(car.driverName) }
    var driverPhoneText by remember(car.id) { mutableStateOf(car.driverPhone) }
    var jobCardNoText by remember(car.id) { mutableStateOf(car.jobCardNo) }
    var odometerText by remember(car.id) { mutableStateOf(car.odometerKm?.toString() ?: "") }
    var modelText by remember(car.id) { mutableStateOf(car.model) }
    var colourText by remember(car.id) { mutableStateOf(car.colour) }
    var estimatedText by remember(car.id) {
        mutableStateOf(
            car.estimatedAmount?.toInt()?.toString() ?: ""
        )
    }
    var finalText by remember(car.id) { mutableStateOf(car.finalAmount?.toInt()?.toString() ?: "") }
    var noteText by remember(car.id) { mutableStateOf(car.note) }
    var hasPendingTextEdits by remember(car.id) { mutableStateOf(false) }

    val latestOnUpdateCar by rememberUpdatedState(onUpdateCar)
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    fun getUpdatedCarSnapshot(): ServiceCar {
        val odoSnap = odometerText.filter { it.isDigit() }.toIntOrNull()
        val estSnap = estimatedText.filter { it.isDigit() }.toDoubleOrNull()
        val finalSnap = finalText.filter { it.isDigit() }.toDoubleOrNull()
        return car.copy(
            customerName = customerNameText,
            phone = phoneText,
            driverName = driverNameText,
            driverPhone = driverPhoneText,
            jobCardNo = jobCardNoText.trim(),
            odometerKm = odoSnap,
            model = modelText,
            colour = colourText,
            estimatedAmount = estSnap,
            finalAmount = finalSnap,
            note = noteText
        )
    }

    fun flushTextEdits() {
        if (!hasPendingTextEdits) return
        val snap = getUpdatedCarSnapshot()
        hasPendingTextEdits = false
        latestOnUpdateCar { current ->
            current.copy(
                customerName = snap.customerName,
                phone = snap.phone,
                driverName = snap.driverName,
                driverPhone = snap.driverPhone,
                jobCardNo = snap.jobCardNo,
                odometerKm = snap.odometerKm,
                model = snap.model,
                colour = snap.colour,
                estimatedAmount = snap.estimatedAmount,
                finalAmount = snap.finalAmount,
                note = snap.note
            )
        }
    }

    LaunchedEffect(
        customerNameText,
        phoneText,
        driverNameText,
        driverPhoneText,
        jobCardNoText,
        odometerText,
        modelText,
        colourText,
        estimatedText,
        finalText,
        noteText,
        hasPendingTextEdits
    ) {
        if (!hasPendingTextEdits) return@LaunchedEffect
        delay(200L.milliseconds)
        flushTextEdits()
    }

    var isDeleting by remember(car.id) { mutableStateOf(false) }

    DisposableEffect(car.id) {
        onDispose {
            if (!isDeleting) flushTextEdits()
        }
    }

    val handleDismiss: () -> Unit = {
        if (!isDeleting) flushTextEdits()
        latestOnDismiss()
    }

    var newWorkText by remember(car.id) { mutableStateOf("") }
    var newWorkCost by remember(car.id) { mutableStateOf("") }
    var deleteArmed by remember(car.id) { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pendingDateMillis by remember { mutableStateOf<Long?>(null) }

    ModalBottomSheet(
        onDismissRequest = handleDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NumberPlateBadge(plate = car.plate, size = PlateSize.DETAIL)
                    Text(
                        text = "${car.visitId} · In ${TimeFormatter.dateTimeShort(car.timeIn)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Next: ${next.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (WorkflowEngine.isCustomerWaitingActive(car)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = semantic.waitingContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.HourglassTop,
                                    contentDescription = null,
                                    tint = semantic.waiting,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Customer waiting",
                                    color = semantic.onWaitingContainer,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                IconButton(onClick = handleDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Customer quick contact actions (Helpful missing feature!)
            if (phoneText.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            flushTextEdits()
                            val intent = Intent(Intent.ACTION_DIAL, "tel:$phoneText".toUri())
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.Call,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Call")
                    }
                    FilledTonalButton(
                        onClick = {
                            flushTextEdits()
                            val msg = onFormatCustomerUpdate(getUpdatedCarSnapshot())
                            val cleanPhone = phoneText.filter { it.isDigit() }.let {
                                if (it.length == 10) "91$it" else it
                            }
                            val url = "https://wa.me/$cleanPhone?text=${Uri.encode(msg)}"
                            val waIntent = Intent(Intent.ACTION_VIEW, url.toUri())
                            context.startActivity(waIntent)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("WhatsApp")
                    }
                    OutlinedButton(
                        onClick = {
                            flushTextEdits()
                            val msg = onFormatCustomerUpdate(getUpdatedCarSnapshot())
                            val smsIntent =
                                Intent(Intent.ACTION_SENDTO, "smsto:$phoneText".toUri()).apply {
                                    putExtra("sms_body", msg)
                                }
                            context.startActivity(smsIntent)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Sms,
                            contentDescription = "Send SMS",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (car.customerType == CustomerType.PND && driverPhoneText.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            flushTextEdits()
                            val intent = Intent(Intent.ACTION_DIAL, "tel:$driverPhoneText".toUri())
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (driverNameText.isNotBlank()) "Call ${driverNameText.trim()}" else "Call driver")
                    }
                    OutlinedButton(
                        onClick = {
                            flushTextEdits()
                            val cleanPhone = driverPhoneText.filter { it.isDigit() }.let {
                                if (it.length == 10) "91$it" else it
                            }
                            val url = "https://wa.me/$cleanPhone"
                            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = "WhatsApp driver",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Job type & Customer type
            SectionLabel("Job")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                JobType.entries.forEach { type ->
                    ExpressivePill(type.label, car.type == type, { onSetJobType(type) })
                }
            }
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CustomerType.entries.forEach { cust ->
                    ExpressivePill(
                        cust.label,
                        car.customerType == cust,
                        { onSetCustomerType(cust) })
                }
                if (car.customerType == CustomerType.WALK_IN) {
                    ExpressivePill(
                        label = "Customer waiting",
                        selected = car.isCustomerWaiting,
                        onClick = { onSetCustomerWaiting(!car.isCustomerWaiting) }
                    )
                }
            }

            AnimatedVisibility(
                visible = car.customerType == CustomerType.PND,
                enter = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                exit = shrinkVertically(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    if (savedDrivers.isNotEmpty()) {
                        Text(
                            text = "Quick select saved driver",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            savedDrivers.take(6).forEach { driver ->
                                val isSelected =
                                    driverNameText.trim().equals(driver.name, ignoreCase = true) &&
                                            driverPhoneText.trim() == driver.phone
                                Surface(
                                    onClick = {
                                        driverNameText = driver.name
                                        driverPhoneText = driver.phone
                                        hasPendingTextEdits = true
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            horizontal = 8.dp,
                                            vertical = 5.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.LocalShipping,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = driver.displayName,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = driverNameText,
                            onValueChange = { v ->
                                driverNameText = v
                                hasPendingTextEdits = true
                            },
                            label = { Text("Driver name") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = driverPhoneText,
                            onValueChange = { v ->
                                driverPhoneText = v
                                hasPendingTextEdits = true
                            },
                            label = { Text("Driver phone") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customerNameText,
                    onValueChange = { v ->
                        customerNameText = v
                        hasPendingTextEdits = true
                    },
                    label = { Text("Customer name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = phoneText,
                    onValueChange = { v ->
                        phoneText = v
                        hasPendingTextEdits = true
                    },
                    label = { Text("Customer phone") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = jobCardNoText,
                    onValueChange = { v ->
                        jobCardNoText = v
                        hasPendingTextEdits = true
                    },
                    label = { Text("Job card no.") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { v ->
                        odometerText = v.filter { it.isDigit() }
                        hasPendingTextEdits = true
                    },
                    label = { Text("Odometer (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = modelText,
                    onValueChange = { v ->
                        modelText = v
                        hasPendingTextEdits = true
                    },
                    label = { Text("Model") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = colourText,
                    onValueChange = { v ->
                        colourText = v
                        hasPendingTextEdits = true
                    },
                    label = { Text("Colour") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Fuel level
            SectionLabel("Fuel level at intake")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FuelLevel.entries.filter { it != FuelLevel.NONE }.forEach { level ->
                    ExpressivePill(level.label, car.fuelLevel == level, { onSetFuelLevel(level) })
                }
            }

            // Promised time with smart presets & M3 Date/Time Picker
            SectionLabel("Promised delivery")
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (WorkflowEngine.isLate(car, nowMillis)) semantic.lateAlert
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = car.promisedAt?.let { TimeFormatter.dateTimeShort(it) }
                                ?: "Not set",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (WorkflowEngine.isLate(car, nowMillis)) semantic.lateAlert
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row {
                        if (car.promisedAt != null) {
                            TextButton(onClick = { onSetPromisedAt(null) }) { Text("Clear") }
                        }
                        TextButton(onClick = { showDatePicker = true }) { Text("Pick") }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExpressivePill("+2h", false, { onSetPromisedAt(nowMillis + 2 * 3_600_000L) })
                ExpressivePill("+4h", false, { onSetPromisedAt(nowMillis + 4 * 3_600_000L) })
                ExpressivePill("Today 5 PM", false, { onSetPromisedAt(todayAtHour(17, 0)) })
                ExpressivePill("Today 6 PM", false, { onSetPromisedAt(todayAtHour(18, 0)) })
                ExpressivePill("Tomorrow 11 AM", false, { onSetPromisedAt(tomorrowAtHour(11, 0)) })
            }

            // Billing & Payment (Helpful missing feature!)
            SectionLabel("Estimate & billing (₹)")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = estimatedText,
                    onValueChange = { v ->
                        estimatedText = v.filter { it.isDigit() }
                        hasPendingTextEdits = true
                    },
                    label = { Text("Estimate (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = finalText,
                    onValueChange = { v ->
                        finalText = v.filter { it.isDigit() }
                        hasPendingTextEdits = true
                    },
                    label = { Text("Final bill (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PaymentMode.entries.filter { it != PaymentMode.NONE }.forEach { mode ->
                    ExpressivePill(mode.label, car.paymentMode == mode, { onSetPaymentMode(mode) })
                }
            }

            // Place selector
            SectionLabel("Place now")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WorkshopPlace.entries.forEach { place ->
                    ExpressivePill(place.label, car.place == place, { onMovePlace(place) })
                }
            }

            // 6-step Checklist
            SectionLabel("My checklist")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                WorkflowStep.entries.forEach { step ->
                    val ts = car.steps.timestampFor(step)
                    val done = ts != null
                    val isNext =
                        !done && step == next.nextStepKey && next.section == com.raye.servicedesk.domain.model.BoardSection.NEEDS_ME

                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isNext -> MaterialTheme.colorScheme.primary
                            done -> semantic.done.copy(alpha = 0.6f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        animationSpec = motion.fastEffectsSpec(),
                        label = "chkBorder"
                    )

                    Surface(
                        onClick = { onToggleStep(step) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (done) semantic.doneContainer.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(if (isNext) 2.dp else 1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (done) semantic.done else Color.Transparent)
                                    .border(
                                        2.dp,
                                        if (done) semantic.done else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = semantic.onDone,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = WorkflowEngine.stepLabel(car, step),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (done || isNext) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            ts?.let {
                                Text(
                                    text = TimeFormatter.timeHm(it),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Additional work
            SectionLabel("Additional work")
            if (car.additionalWork.isEmpty()) {
                Text(
                    text = "None yet. Add it when a technician spots extra work.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    car.additionalWork.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.what,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        item.estimatedCost?.let {
                                            Text(
                                                text = "Est. ${TimeFormatter.formatInr(it)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${item.status.label} · ${
                                            TimeFormatter.ago(
                                                item.updatedAt,
                                                nowMillis
                                            )
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AdditionalWorkStatus.selectableInDetail.forEach { status ->
                                        ExpressivePill(
                                            label = status.label,
                                            selected = item.status == status,
                                            onClick = { onSetAdditionalStatus(item.id, status) }
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { onRemoveAdditionalWork(item.id) },
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("Remove", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newWorkText,
                    onValueChange = { newWorkText = it },
                    placeholder = { Text("Tech found… e.g. Brake pads") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = newWorkCost,
                    onValueChange = { newWorkCost = it.filter { ch -> ch.isDigit() } },
                    placeholder = { Text("₹") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.width(82.dp)
                )
                Button(
                    onClick = {
                        onAddAdditionalWork(newWorkText, newWorkCost.toDoubleOrNull())
                        newWorkText = ""
                        newWorkCost = ""
                    },
                    enabled = newWorkText.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add work")
                }
            }

            // Note
            SectionLabel("Note")
            OutlinedTextField(
                value = noteText,
                onValueChange = { v ->
                    noteText = v
                    hasPendingTextEdits = true
                },
                placeholder = { Text("Anything to remember") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Move history
            if (car.locationHistory.isNotEmpty()) {
                SectionLabel("Location trail")
                Text(
                    text = car.locationHistory.joinToString(" → ") {
                        "${it.place.label} ${TimeFormatter.timeHm(it.timestamp)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(18.dp))

            // Two-tap armed delete
            if (deleteArmed) {
                Button(
                    onClick = {
                        isDeleting = true
                        hasPendingTextEdits = false
                        onDeleteCar()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.lateAlert,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Tap again to remove ${WorkflowEngine.formatPlate(car.plate)}")
                }
            } else {
                OutlinedButton(
                    onClick = { deleteArmed = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.lateAlert),
                    border = BorderStroke(1.dp, semantic.lateAlert.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Remove car")
                }
            }
        }
    }

    if (showDatePicker) {
        val dpState =
            rememberDatePickerState(initialSelectedDateMillis = car.promisedAt ?: nowMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDateMillis = dpState.selectedDateMillis ?: nowMillis
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) { Text("Next") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showTimePicker) {
        val baseCal = Calendar.getInstance()
            .apply { timeInMillis = car.promisedAt ?: (nowMillis + 3_600_000L) }
        val tpState = rememberTimePickerState(
            initialHour = baseCal.get(Calendar.HOUR_OF_DAY),
            initialMinute = baseCal.get(Calendar.MINUTE),
            is24Hour = false
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Promised time", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(14.dp))
                    TimePicker(state = tpState)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                val dCal = Calendar.getInstance().apply {
                                    timeInMillis = pendingDateMillis ?: nowMillis
                                }
                                val finalCal = Calendar.getInstance().apply {
                                    set(
                                        dCal.get(Calendar.YEAR),
                                        dCal.get(Calendar.MONTH),
                                        dCal.get(Calendar.DAY_OF_MONTH),
                                        tpState.hour,
                                        tpState.minute,
                                        0
                                    )
                                    set(Calendar.MILLISECOND, 0)
                                }
                                onSetPromisedAt(finalCal.timeInMillis)
                                showTimePicker = false
                            }
                        ) { Text("Set time") }
                    }
                }
            }
        }
    }
}

private fun todayAtHour(hour: Int, minute: Int): Long = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, hour)
    set(Calendar.MINUTE, minute)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis

private fun tomorrowAtHour(hour: Int, minute: Int): Long = Calendar.getInstance().apply {
    add(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, hour)
    set(Calendar.MINUTE, minute)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
