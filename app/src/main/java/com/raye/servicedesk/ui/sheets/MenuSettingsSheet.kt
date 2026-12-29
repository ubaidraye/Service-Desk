package com.raye.servicedesk.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.raye.servicedesk.domain.model.AppPreferences
import com.raye.servicedesk.domain.model.CardDensity
import com.raye.servicedesk.domain.model.ServiceCar
import com.raye.servicedesk.domain.model.ThemeMode
import com.raye.servicedesk.domain.model.ThemePreset
import com.raye.servicedesk.domain.usecase.WorkflowEngine
import com.raye.servicedesk.domain.util.TimeFormatter
import com.raye.servicedesk.ui.components.ExpressivePill
import com.raye.servicedesk.ui.components.SectionLabel
import com.raye.servicedesk.ui.components.rememberExpandedSheetState
import com.raye.servicedesk.ui.theme.presetPreviewSecondary
import com.raye.servicedesk.ui.theme.presetPreviewSwatch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuSettingsSheet(
    cars: List<ServiceCar>,
    selectedDates: Set<String>,
    preferences: AppPreferences,
    hasSamples: Boolean,
    onToggleDate: (String) -> Unit,
    onClearDates: () -> Unit,
    onSetThemePreset: (ThemePreset) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetCardDensity: (CardDensity) -> Unit,
    onSetExpressiveMotion: (Boolean) -> Unit,
    onSetShowQuickActions: (Boolean) -> Unit,
    onOpenShiftSummary: () -> Unit,
    onOpenCsvImport: () -> Unit,
    onExportCsvText: ((String) -> Unit) -> Unit,
    onBuildBackupJson: ((String) -> Unit) -> Unit,
    onRestoreBackupJson: (String) -> Unit,
    onClearSamples: () -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenDriverManager: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = remember(context) {
        context.getSystemService(ClipboardManager::class.java)
    }
    val sheetState = rememberExpandedSheetState()

    var backupText by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateCounts = remember(cars) {
        cars.groupingBy { WorkflowEngine.dayOf(it) }.eachCount()
    }
    val allDates = remember(dateCounts, selectedDates) {
        (dateCounts.keys + selectedDates).sortedDescending()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            Text("Menu & Appearance", style = MaterialTheme.typography.headlineSmall)

            // Quick shortcut to shift summary
            Spacer(Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onOpenShiftSummary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Rounded.Insights, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open Shift Summary & Bay Board")
            }

            // Theme Presets (M3 Expressive!)
            SectionLabel("Theme preset")
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 2
            ) {
                ThemePreset.entries.forEach { preset ->
                    val selected = preferences.themePreset == preset
                    Surface(
                        onClick = { onSetThemePreset(preset) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(presetPreviewSecondary(preset)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(presetPreviewSwatch(preset)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = androidx.compose.ui.graphics.Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            SectionLabel("Theme mode")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    ExpressivePill(
                        mode.displayName,
                        preferences.themeMode == mode,
                        { onSetThemeMode(mode) })
                }
            }

            SectionLabel("Board layout & motion")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardDensity.entries.forEach { density ->
                    ExpressivePill(
                        density.displayName,
                        preferences.cardDensity == density,
                        { onSetCardDensity(density) })
                }
            }
            Spacer(Modifier.height(6.dp))
            SettingsToggleRow(
                title = "Expressive motion",
                subtitle = "Springy M3 Expressive transitions",
                checked = preferences.useExpressiveMotion,
                onCheckedChange = onSetExpressiveMotion
            )
            SettingsToggleRow(
                title = "Quick actions on cards",
                subtitle = "Show buttons alongside swipe gestures",
                checked = preferences.showQuickActionsOnCard,
                onCheckedChange = onSetShowQuickActions
            )

            // Date Filter (from HTML Menu)
            SectionLabel("Show cars from these dates")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                allDates.forEach { dateKey ->
                    val count = dateCounts[dateKey] ?: 0
                    ExpressivePill(
                        label = "${TimeFormatter.shortDateFromKey(dateKey)} ($count)",
                        selected = dateKey in selectedDates,
                        onClick = { onToggleDate(dateKey) }
                    )
                }
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Pick date")
                }
            }
            if (selectedDates.isNotEmpty()) {
                TextButton(onClick = onClearDates) {
                    Text("All dates")
                }
            }

            // CSV Import / Export
            SectionLabel("CSV Import & Export")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenCsvImport,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.FileUpload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Import CSV")
                }
                OutlinedButton(
                    onClick = {
                        onExportCsvText { csv ->
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "Service Desk Export")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export CSV"))
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.FileDownload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Export CSV")
                }
            }

            // JSON Backup & Restore
            SectionLabel("Backup & restore (JSON)")
            OutlinedTextField(
                value = backupText,
                onValueChange = { backupText = it },
                placeholder = { Text("Tap Copy backup or paste JSON to restore") },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onBuildBackupJson { json ->
                            backupText = json
                            clipboard?.setPrimaryClip(
                                ClipData.newPlainText(
                                    "Service Desk Backup",
                                    json
                                )
                            )
                            onShowMessage("Backup copied to clipboard")
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Copy")
                }
                OutlinedButton(
                    onClick = {
                        onBuildBackupJson { json ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "Service Desk Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Backup"))
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Rounded.Share,
                        contentDescription = "Share backup",
                        modifier = Modifier.size(16.dp)
                    )
                }
                Button(
                    onClick = { onRestoreBackupJson(backupText) },
                    enabled = backupText.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.Restore,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Restore")
                }
            }

            if (hasSamples) {
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onClearSamples,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Rounded.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Clear sample cars")
                }
            }

            // Driver Manager
            Spacer(Modifier.height(14.dp))
            SectionLabel("Driver directory")
            Text(
                text = "Manage PnD drivers for quick car intake",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FilledTonalButton(
                onClick = { onOpenDriverManager() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Manage saved drivers")
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onToggleDate(TimeFormatter.dateKey(it)) }
                        showDatePicker = false
                    }
                ) { Text("Add date") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
