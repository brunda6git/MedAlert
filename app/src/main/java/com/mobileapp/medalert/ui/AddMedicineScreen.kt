package com.mobileapp.medalert.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.Medicine
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddMedicineScreen(
    onSave: (Medicine) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    existing: Medicine? = null
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var dosage by remember { mutableStateOf(existing?.dosage ?: "") }
    var startDate by remember { mutableStateOf(existing?.startDate ?: LocalDate.now()) }
    var endDate by remember { mutableStateOf<LocalDate?>(existing?.endDate) }
    var expiryDate by remember { mutableStateOf<LocalDate?>(existing?.expiryDate) }
    val times = remember {
        mutableStateListOf<LocalTime>().apply { existing?.reminderTimes?.let { addAll(it) } }
    }
    var showTimeDialog by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (existing == null) "Add medicine" else "Edit medicine",
            style = MaterialTheme.typography.headlineSmall
        )

        FormSection(icon = Icons.Default.Medication, title = "Basic information") {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Medicine name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosage instructions") },
                placeholder = { Text("e.g. 1 tablet after food") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )
        }

        FormSection(icon = Icons.Default.DateRange, title = "Schedule") {
            DatePickerField(
                label = "Start date",
                date = startDate,
                onDateSelected = { startDate = it },
                modifier = Modifier.fillMaxWidth()
            )
            DatePickerField(
                label = "End date (optional)",
                date = endDate,
                onDateSelected = { endDate = it },
                onClear = { endDate = null },
                modifier = Modifier.fillMaxWidth()
            )
        }

        FormSection(icon = Icons.Default.Event, title = "Expiry") {
            DatePickerField(
                label = "Expiry date",
                date = expiryDate,
                onDateSelected = { expiryDate = it },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "You'll get alerts 30 days before, 7 days before and on the expiry day.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FormSection(icon = Icons.Default.Schedule, title = "Reminder times") {
            if (times.isEmpty()) {
                Text(
                    text = "No times added yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    times.sorted().forEach { time ->
                        InputChip(
                            selected = false,
                            onClick = {},
                            label = { Text(time.display()) },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove ${time.display()}",
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { times.remove(time) }
                                )
                            }
                        )
                    }
                }
            }
            OutlinedButton(onClick = { showTimeDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Add reminder time")
            }
        }

        error?.let { message ->
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(message, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text("Cancel")
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val start = startDate
                    val end = endDate
                    val expiry = expiryDate
                    when {
                        name.isBlank() || dosage.isBlank() ->
                            error = "Please enter the medicine name and dosage instructions."
                        expiry == null ->
                            error = "Please choose an expiry date."
                        times.isEmpty() ->
                            error = "Add at least one reminder time."
                        end != null && end.isBefore(start) ->
                            error = "The end date cannot be before the start date."
                        else -> onSave(
                            Medicine(
                                id = existing?.id ?: 0,
                                name = name.trim(),
                                dosage = dosage.trim(),
                                startDate = start,
                                endDate = end,
                                expiryDate = expiry,
                                reminderTimes = times.sorted(),
                                createdDate = existing?.createdDate ?: LocalDate.now()
                            )
                        )
                    }
                }
            ) {
                Text("Save")
            }
        }
    }

    if (showTimeDialog) {
        ReminderTimeDialog(
            initial = LocalTime.of(8, 0),
            onConfirm = { time ->
                if (time !in times) times.add(time)
                showTimeDialog = false
            },
            onDismiss = { showTimeDialog = false }
        )
    }
}

@Composable
private fun FormSection(
    icon: ImageVector,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth(), colors = appCardColors()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.titleSmall)
            }
            content()
        }
    }
}