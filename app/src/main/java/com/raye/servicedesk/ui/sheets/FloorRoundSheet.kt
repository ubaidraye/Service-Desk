package com.raye.servicedesk.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.domain.util.TimeFormatter
import com.raye.servicedesk.ui.components.NumberPlateBadge
import com.raye.servicedesk.ui.components.PlateSize
import com.raye.servicedesk.ui.components.rememberExpandedSheetState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FloorRoundSheet(
    openCars: List<ServiceCar>,
    nowMillis: Long,
    onMovePlace: (String, WorkshopPlace) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberExpandedSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp)
        ) {
            Text("Floor round", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Walk the floor and update each car’s place. Moving a car past FI ticks FI done.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(12.dp))

            if (openCars.isEmpty()) {
                Text(
                    text = "No open cars on the floor.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(
                        items = openCars,
                        key = { it.id },
                        contentType = { "floor_row" }
                    ) { car ->
                        var expanded by remember(car.id) { mutableStateOf(false) }
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    NumberPlateBadge(plate = car.plate, size = PlateSize.COMPACT)
                                    val sub = remember(car.model, car.timeIn, nowMillis) {
                                        buildList {
                                            if (car.model.isNotBlank()) add(car.model)
                                            add("In ${TimeFormatter.ago(car.timeIn, nowMillis)} ago")
                                        }.joinToString(" · ")
                                    }
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                                Box {
                                    OutlinedButton(
                                        onClick = { expanded = true },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = car.place?.label ?: "Set place",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false }
                                    ) {
                                        WorkshopPlace.entries.forEach { place ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = place.label,
                                                        fontWeight = if (car.place == place) FontWeight.ExtraBold else FontWeight.Normal
                                                    )
                                                },
                                                onClick = {
                                                    expanded = false
                                                    onMovePlace(car.id, place)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }
    }
}
