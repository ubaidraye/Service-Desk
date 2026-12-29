package com.raye.servicedesk.ui.sheets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.raye.servicedesk.domain.model.DriverRecord
import com.raye.servicedesk.ui.components.SectionLabel
import com.raye.servicedesk.ui.components.rememberExpandedSheetState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverManagerSheet(
    drivers: List<DriverRecord>,
    onSaveDriver: (name: String, phone: String) -> Unit,
    onRemoveDriver: (name: String, phone: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberExpandedSheetState()

    var newDriverName by remember { mutableStateOf("") }
    var newDriverPhone by remember { mutableStateOf("") }
    val nameFocusRequester = remember { FocusRequester() }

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
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp)
        ) {
            Text(
                text = "Driver Directory",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Save PnD drivers for quick selection when adding cars",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            // Add new driver section
            SectionLabel("Add driver")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newDriverName,
                    onValueChange = { newDriverName = it },
                    label = { Text("Name") },
                    placeholder = { Text("e.g. Ramesh") },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(nameFocusRequester),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    singleLine = true
                )
                OutlinedTextField(
                    value = newDriverPhone,
                    onValueChange = { newDriverPhone = it },
                    label = { Text("Phone") },
                    placeholder = { Text("e.g. 9876543210") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                Button(
                    onClick = {
                        val name = newDriverName.trim()
                        val phone = newDriverPhone.trim()
                        if (name.isNotBlank() || phone.isNotBlank()) {
                            onSaveDriver(name, phone)
                            newDriverName = ""
                            newDriverPhone = ""
                        }
                    },
                    enabled = newDriverName.isNotBlank() || newDriverPhone.isNotBlank(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Driver list
            if (drivers.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "No saved drivers yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                SectionLabel("Saved drivers (${drivers.size})")
                drivers.forEach { driver ->
                    DriverRow(
                        driver = driver,
                        onRemove = { onRemoveDriver(driver.name, driver.phone) }
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            TextButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Done")
            }
        }
    }
}

@Composable
private fun DriverRow(
    driver: DriverRecord,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* row is informational; delete handled by button */ },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = driver.name.ifBlank { "(No name)" },
                style = MaterialTheme.typography.titleMedium
            )
            if (driver.phone.isNotBlank()) {
                Text(
                    text = driver.phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(
            onClick = onRemove,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                Icons.Rounded.DeleteSweep,
                contentDescription = "Remove driver",
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
