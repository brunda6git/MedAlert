package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.Medicine
import java.time.LocalDate
import java.time.LocalTime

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
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (existing == null) "Add medicine" else "Edit medicine",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Medicine name") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = dosage,
            onValueChange = { dosage = it },
            label = { Text("Dosage instructions") },
            modifier = Modifier.fillMaxWidth()
        )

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
        DatePickerField(
            label = "Expiry date",
            date = expiryDate,
            onDateSelected = { expiryDate = it },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Reminder times", style = MaterialTheme.typography.titleSmall)
        if (times.isEmpty()) {
            Text("No times added yet.", style = MaterialTheme.typography.bodySmall)
        }
        times.sorted().forEach { time ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                time.toString() to time.display()
                TextButton(onClick = { times.remove(time) }) { Text("Remove") }
            }
        }
        OutlinedButton(onClick = { showTimeDialog = true }) {
            Text("Add reminder time")
        }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancel) {
                Text("Cancel")
            }
            Button(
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