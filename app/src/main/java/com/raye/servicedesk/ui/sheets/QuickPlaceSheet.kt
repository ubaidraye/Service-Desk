package com.raye.servicedesk.ui.sheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.ui.components.ExpressivePill
import com.raye.servicedesk.ui.components.NumberPlateBadge
import com.raye.servicedesk.ui.components.PlateSize

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickPlaceSheet(
    car: ServiceCar,
    onSelectPlace: (WorkshopPlace) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(bottom = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Move", style = MaterialTheme.typography.headlineSmall)
                NumberPlateBadge(plate = car.plate, size = PlateSize.MEDIUM)
            }
            val fiHint = if (car.type == JobType.THREE_M) {
                "Moving to Ready automatically ticks 3M work done."
            } else {
                "Moving past FI automatically ticks FI done."
            }
            Text(
                text = fiHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
            Spacer(Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkshopPlace.entries.forEach { place ->
                    ExpressivePill(
                        label = place.label,
                        selected = car.place == place,
                        onClick = { onSelectPlace(place) }
                    )
                }
            }
        }
    }
}
