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
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var times by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Add medicine", style = MaterialTheme.typography.headlineSmall)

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
                            val medicine = Medicine(
                                name = name.trim(),
                                dosage = dosage.trim(),
                                startDate = LocalDate.parse(startDate.trim()),
                                endDate = if (endDate.isBlank()) null else LocalDate.parse(endDate.trim()),
                                expiryDate = LocalDate.parse(expiryDate.trim()),
                                reminderTimes = times.split(",").map { LocalTime.parse(it.trim()) }
                            )
                            onSave(medicine)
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