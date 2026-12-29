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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.raye.servicedesk.domain.model.BoardSection
import com.raye.servicedesk.domain.model.CustomerType
import com.raye.servicedesk.domain.model.DaysFilter
import com.raye.servicedesk.domain.model.FilterState
import com.raye.servicedesk.domain.model.JobType
import com.raye.servicedesk.domain.model.SortOption
import com.raye.servicedesk.domain.model.TimeBucketFilter
import com.raye.servicedesk.domain.model.WaitFilter
import com.raye.servicedesk.domain.model.WorkshopPlace
import com.raye.servicedesk.ui.components.ExpressivePill
import com.raye.servicedesk.ui.components.SectionLabel
import com.raye.servicedesk.ui.components.rememberExpandedSheetState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSortSheet(
    filter: FilterState,
    matchingCount: Int,
    onSetSort: (SortOption) -> Unit,
    onToggleSection: (BoardSection) -> Unit,
    onToggleJobType: (JobType) -> Unit,
    onToggleCustomerType: (CustomerType) -> Unit,
    onTogglePlace: (WorkshopPlace) -> Unit,
    onToggleNoPlace: () -> Unit,
    onSetDays: (DaysFilter) -> Unit,
    onSetTimeBucket: (TimeBucketFilter) -> Unit,
    onSetWait: (WaitFilter) -> Unit,
    onToggleLateOnly: () -> Unit,
    onToggleCustomerWaitingOnly: () -> Unit,
    onReset: () -> Unit,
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
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            ) {
                Text("Filter & sort", style = MaterialTheme.typography.headlineSmall)

                SectionLabel("Sort cards by")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SortOption.entries.forEach { option ->
                        ExpressivePill(option.label, filter.sort == option, { onSetSort(option) })
                    }
                }

                SectionLabel("Section")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BoardSection.entries.forEach { sec ->
                        ExpressivePill(sec.label, sec in filter.sections, { onToggleSection(sec) })
                    }
                }

                SectionLabel("Job type")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    JobType.entries.forEach { type ->
                        ExpressivePill(
                            type.label,
                            type in filter.jobTypes,
                            { onToggleJobType(type) })
                    }
                }

                SectionLabel("Customer")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CustomerType.entries.forEach { cust ->
                        ExpressivePill(
                            cust.label,
                            cust in filter.customerTypes,
                            { onToggleCustomerType(cust) })
                    }
                }

                SectionLabel("Place")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkshopPlace.entries.forEach { place ->
                        ExpressivePill(
                            place.label,
                            place in filter.places,
                            { onTogglePlace(place) })
                    }
                    ExpressivePill("No place", filter.includeNoPlace, onToggleNoPlace)
                }

                SectionLabel("Entered")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DaysFilter.entries.forEach { days ->
                        ExpressivePill(days.label, filter.days == days, { onSetDays(days) })
                    }
                }

                SectionLabel("Entry time")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TimeBucketFilter.entries.forEach { bucket ->
                        ExpressivePill(
                            bucket.label,
                            filter.timeBucket == bucket,
                            { onSetTimeBucket(bucket) })
                    }
                }

                SectionLabel("Waiting since entry")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WaitFilter.entries.forEach { wait ->
                        ExpressivePill(wait.label, filter.wait == wait, { onSetWait(wait) })
                    }
                }

                SectionLabel("Other")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExpressivePill("Late only", filter.lateOnly, onToggleLateOnly)
                    ExpressivePill(
                        "Customer waiting",
                        filter.customerWaitingOnly,
                        onToggleCustomerWaitingOnly
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(50.dp)
                ) {
                    Text("Reset")
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    val word = if (matchingCount == 1) "car" else "cars"
                    Text("Show $matchingCount $word", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
