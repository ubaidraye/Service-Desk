package com.raye.servicedesk.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.Animatable
import com.raye.servicedesk.data.seed.SampleCarsProvider
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CarAction
import com.raye.servicedesk.domain.model.CarCatalog
import com.raye.servicedesk.domain.model.CardDensity
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.NextActionInfo
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import com.raye.servicedesk.domain.util.TimeFormatter
import com.raye.servicedesk.ui.theme.ServiceDeskTheme
import com.raye.servicedesk.ui.theme.ServiceDeskThemeTokens
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SwipeableCarCard(
    car: ServiceCar,
    density: CardDensity,
    showQuickActions: Boolean,
    nowMillis: Long,
    onOpenDetail: () -> Unit,
    onOpenPlace: () -> Unit,
    onPerformAction: (CarAction) -> Unit,
    onSwipeAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme
    val thresholdPx = with(LocalDensity.current) { 78.dp.toPx() }
    val maxDragPx = with(LocalDensity.current) { 118.dp.toPx() }

    val offsetX = remember(car.id) { Animatable(0f) }
    var armedDirection by remember { mutableIntStateOf(0) } // -1 left (edit), +1 right (advance)
    var dragZone by remember { mutableIntStateOf(0) } // -1, 0, +1 (avoids recomposing on every drag pixel)

    val semantic = ServiceDeskThemeTokens.semantic
    val next = remember(car) { WorkflowEngine.nextAction(car) }
    val canAdvance = next.actions.isNotEmpty() || car.steps.acc == null

    val revealBg by animateColorAsState(
        targetValue = when {
            dragZone > 0 && canAdvance -> semantic.done
            dragZone < 0 -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = motion.fastEffectsSpec(),
        label = "swipeBg"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(if (density == CardDensity.HERO) 22.dp else 16.dp))
    ) {
        if (dragZone != 0) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(revealBg)
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (dragZone > 0 && canAdvance) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = next.actions.firstOrNull()?.label ?: "Accounts",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (dragZone < 0) {
                        Text(
                            text = "Edit car",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(car.id, canAdvance) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val finalDrag = offsetX.value
                            if (finalDrag >= thresholdPx && canAdvance) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwipeAdvance()
                            } else if (finalDrag <= -thresholdPx) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenDetail()
                            }
                            armedDirection = 0
                            dragZone = 0
                            scope.launch {
                                offsetX.animateTo(0f, animationSpec = motion.defaultSpatialSpec())
                            }
                        },
                        onDragCancel = {
                            armedDirection = 0
                            dragZone = 0
                            scope.launch {
                                offsetX.animateTo(0f, animationSpec = motion.defaultSpatialSpec())
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            val nextVal = (offsetX.value + dragAmount).coerceIn(-maxDragPx, maxDragPx)
                            if (abs(dragAmount) > 2f) {
                                change.consume()
                            }
                            val newArmed = when {
                                nextVal >= thresholdPx && canAdvance -> 1
                                nextVal <= -thresholdPx -> -1
                                else -> 0
                            }
                            if (newArmed != 0 && newArmed != armedDirection) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            armedDirection = newArmed
                            val newZone = when {
                                nextVal > 16f -> 1
                                nextVal < -16f -> -1
                                else -> 0
                            }
                            if (newZone != dragZone) {
                                dragZone = newZone
                            }
                            scope.launch { offsetX.snapTo(nextVal) }
                        }
                    )
                }
        ) {
            if (density == CardDensity.HERO) {
                HeroCarCard(
                    car = car,
                    next = next,
                    nowMillis = nowMillis,
                    showQuickActions = showQuickActions,
                    onOpenDetail = onOpenDetail,
                    onOpenPlace = onOpenPlace,
                    onPerformAction = onPerformAction
                )
            } else {
                CompactCarCard(
                    car = car,
                    next = next,
                    nowMillis = nowMillis,
                    showQuickActions = showQuickActions,
                    onOpenDetail = onOpenDetail,
                    onOpenPlace = onOpenPlace,
                    onPerformAction = onPerformAction
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroCarCard(
    car: ServiceCar,
    next: NextActionInfo,
    nowMillis: Long,
    showQuickActions: Boolean,
    onOpenDetail: () -> Unit,
    onOpenPlace: () -> Unit,
    onPerformAction: (CarAction) -> Unit
) {
    val accent = sectionAccentColor(next.section)
    val semantic = ServiceDeskThemeTokens.semantic
    val isLate = WorkflowEngine.isLate(car, nowMillis)
    val isCustomerWaiting = WorkflowEngine.isCustomerWaitingActive(car)
    val swatchHex = CarCatalog.colourHexFor(car.colour)
    val heroBaseColor = swatchHex?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceContainerHighest
    val onHeroMuted = if (heroBaseColor.luminance() > 0.45f) {
        Color.Black.copy(alpha = 0.65f)
    } else {
        Color.White.copy(alpha = 0.78f)
    }

    val metadata = remember(car, nowMillis, isCustomerWaiting) {
        buildList {
            if (car.model.isNotBlank()) add("Model" to car.model)
            if (car.colour.isNotBlank()) add("Colour" to car.colour)
            if (isCustomerWaiting) add("Priority" to "Customer waiting")
            if (car.customerName.isNotBlank() || car.customerType != CustomerType.PND) {
                add("Customer" to car.customerName.ifBlank { car.customerType.label })
            }
            if (car.customerType == CustomerType.PND) {
                val driverInfo = WorkflowEngine.driverSummary(car)
                add("Driver" to driverInfo.ifBlank { "Not added" })
            }
            if (car.jobCardNo.isNotBlank()) add("Job card" to "#${car.jobCardNo}")
            val inLabel = "${TimeFormatter.dateTimeShort(car.timeIn)}${
                if (car.isDelivered) "" else " (${TimeFormatter.ago(car.timeIn, nowMillis)} ago)"
            }"
            add("Came in" to inLabel)
            car.promisedAt?.let { add("Promised" to TimeFormatter.dateTimeShort(it)) }
            if (car.odometerKm != null) add("Odometer" to "${car.odometerKm} km")
            (car.finalAmount ?: car.estimatedAmount)?.let {
                val prefix = if (car.finalAmount != null) "Bill" else "Estimate"
                add(prefix to TimeFormatter.formatInr(it))
            }
            if (car.additionalWork.isNotEmpty()) {
                add("Extra work" to car.additionalWork.joinToString(", ") { "${it.what}: ${it.status.label}" })
            }
            if (car.note.isNotBlank()) add("Note" to car.note)
            if (car.locationHistory.isNotEmpty()) {
                add("Moves" to car.locationHistory.joinToString(" → ") {
                    "${it.place.label} ${TimeFormatter.timeHm(it.timestamp)}"
                })
            }
            add("Visit ID" to car.visitId)
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
    ) {
        Column {
            // Section status accent bar at the top (true to HTML design)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(accent)
            )

            // Colour-coded hero header with authentic IND plate
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                heroBaseColor,
                                heroBaseColor.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NumberPlateBadge(plate = car.plate, size = PlateSize.HERO)
                    val subtitle = buildList {
                        if (car.model.isNotBlank()) add(car.model)
                        if (car.colour.isNotBlank()) add(car.colour.substringBefore(" Metallic").substringBefore(" Pearl"))
                    }.joinToString(" · ")
                    if (subtitle.isNotEmpty()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = onHeroMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (car.isSample) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd),
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.78f)
                    ) {
                        Text(
                            text = "Sample",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Badges row
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    JobTypeBadge(type = car.type)
                    if (isCustomerWaiting) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = semantic.waitingContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HourglassTop,
                                    contentDescription = null,
                                    tint = semantic.waiting,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Customer waiting",
                                    color = semantic.onWaitingContainer,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    if (next.section != BoardSection.DONE) {
                        PlaceChip(
                            label = car.place?.label ?: "Set place",
                            onClick = onOpenPlace
                        )
                    }
                    if (isLate && car.promisedAt != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = semantic.lateAlert.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = semantic.lateAlert,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Late ${TimeFormatter.ago(car.promisedAt, nowMillis)}",
                                    color = semantic.lateAlert,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Next step headline
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = next.label,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${TimeFormatter.ago(next.sinceTimestamp, nowMillis)} at this step",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                StepProgressStrip(
                    steps = car.steps,
                    nextStepKey = next.nextStepKey
                )

                // Quick action buttons
                if (showQuickActions && next.actions.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        next.actions.forEach { action ->
                            if (action.isPrimary) {
                                Button(
                                    onClick = { onPerformAction(action) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onPerformAction(action) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                // Clean metadata table
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        metadata.forEach { (label, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(72.dp)
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactCarCard(
    car: ServiceCar,
    next: NextActionInfo,
    nowMillis: Long,
    showQuickActions: Boolean,
    onOpenDetail: () -> Unit,
    onOpenPlace: () -> Unit,
    onPerformAction: (CarAction) -> Unit
) {
    val accent = sectionAccentColor(next.section)
    val semantic = ServiceDeskThemeTokens.semantic
    val isLate = WorkflowEngine.isLate(car, nowMillis)
    val isCustomerWaiting = WorkflowEngine.isCustomerWaitingActive(car)
    val swatchHex = CarCatalog.colourHexFor(car.colour)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(104.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NumberPlateBadge(plate = car.plate, size = PlateSize.COMPACT)
                    swatchHex?.let {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(it))
                                .padding(1.dp)
                        )
                    }
                    JobTypeBadge(type = car.type)
                    Spacer(Modifier.weight(1f))
                    if (car.jobCardNo.isNotBlank()) {
                        Text(
                            text = "#${car.jobCardNo}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = next.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val infoLine = buildList {
                            if (car.model.isNotBlank()) add(car.model)
                            if (car.customerName.isNotBlank()) {
                                add(car.customerName)
                            } else if (car.customerType == CustomerType.PND && car.driverName.isNotBlank()) {
                                add("Driver: ${car.driverName}")
                            }
                            add(TimeFormatter.ago(next.sinceTimestamp, nowMillis))
                        }.joinToString(" · ")
                        Text(
                            text = infoLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (showQuickActions) {
                        next.actions.firstOrNull()?.let { primary ->
                            FilledTonalButton(
                                onClick = { onPerformAction(primary) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = primary.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    if (next.section != BoardSection.DONE) {
                        PlaceChip(label = car.place?.label ?: "Set place", onClick = onOpenPlace)
                    }
                    if (isCustomerWaiting) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = semantic.waitingContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HourglassTop,
                                    contentDescription = null,
                                    tint = semantic.waiting,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "Waiting",
                                    color = semantic.onWaitingContainer,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                    if (isLate && car.promisedAt != null) {
                        Text(
                            text = "Late ${TimeFormatter.ago(car.promisedAt, nowMillis)}",
                            color = semantic.lateAlert,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(
                        text = "${car.steps.completedCount}/6 steps",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaceChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(name = "Hero Car Card")
@Composable
private fun HeroCarCardPreview() {
    val sample = SampleCarsProvider.buildSamples().first()
    val next = WorkflowEngine.nextAction(sample)
    ServiceDeskTheme {
        HeroCarCard(
            car = sample,
            next = next,
            nowMillis = System.currentTimeMillis(),
            showQuickActions = true,
            onOpenDetail = {},
            onOpenPlace = {},
            onPerformAction = {}
        )
    }
}
