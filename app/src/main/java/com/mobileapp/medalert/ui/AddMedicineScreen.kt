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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.Medicine
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException

@Composable
fun AddMedicineScreen(
    onSave: (Medicine) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    existing: Medicine? = null
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var dosage by remember { mutableStateOf(existing?.dosage ?: "") }
    var startDate by remember { mutableStateOf(existing?.startDate?.toString() ?: "") }
    var endDate by remember { mutableStateOf(existing?.endDate?.toString() ?: "") }
    var expiryDate by remember { mutableStateOf(existing?.expiryDate?.toString() ?: "") }
    var times by remember {
        mutableStateOf(existing?.reminderTimes?.joinToString(", ") ?: "")
    }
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
        OutlinedTextField(
            value = startDate,
            onValueChange = { startDate = it },
            label = { Text("Start date") },
            placeholder = { Text("2026-12-01") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = endDate,
            onValueChange = { endDate = it },
            label = { Text("End date (optional)") },
            placeholder = { Text("2026-12-07") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = expiryDate,
            onValueChange = { expiryDate = it },
            label = { Text("Expiry date") },
            placeholder = { Text("2027-06-30") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = times,
            onValueChange = { times = it },
            label = { Text("Reminder times") },
            placeholder = { Text("08:00, 20:00") },
            modifier = Modifier.fillMaxWidth()
        )

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onCancel) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    try {
                        if (name.isBlank() || dosage.isBlank() ||
                            startDate.isBlank() || expiryDate.isBlank() || times.isBlank()
                        ) {
                            error = "Please fill in all fields except the end date."
                        } else {
                            val start = LocalDate.parse(startDate.trim())
                            val end = if (endDate.isBlank()) null else LocalDate.parse(endDate.trim())
                            if (end != null && end.isBefore(start)) {
                                error = "The end date cannot be before the start date."
                            } else {
                                val medicine = Medicine(
                                    id = existing?.id ?: 0,
                                    name = name.trim(),
                                    dosage = dosage.trim(),
                                    startDate = start,
                                    endDate = end,
                                    expiryDate = LocalDate.parse(expiryDate.trim()),
                                    reminderTimes = times.split(",").map { LocalTime.parse(it.trim()) }
                                )
                                onSave(medicine)
                            }
                        }
                    } catch (e: DateTimeParseException) {
                        error = "Use YYYY-MM-DD for dates and HH:mm for times (like 08:00)."
                    }
                }
            ) {
                Text("Save")
            }
        }
    }
}