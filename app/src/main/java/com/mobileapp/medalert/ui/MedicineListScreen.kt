package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.model.ExpiryStatus
import com.mobileapp.medalert.model.daysUntilExpiry
import com.mobileapp.medalert.model.expiryStatus

@Composable
fun MedicineListScreen(
    medicines: List<Medicine>,
    onEdit: (Medicine) -> Unit,
    onDelete: (Medicine) -> Unit,
    modifier: Modifier = Modifier
) {
    var medicineToDelete by remember { mutableStateOf<Medicine?>(null) }

    if (medicines.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No medicines yet. Tap + to add one.")
        }
    } else {
        LazyColumn(
            modifier = modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(medicines, key = { it.id }) { medicine ->
                MedicineCard(
                    medicine = medicine,
                    onEdit = { onEdit(medicine) },
                    onDelete = { medicineToDelete = medicine }
                )
            }
        }
    }

    medicineToDelete?.let { medicine ->
        AlertDialog(
            onDismissRequest = { medicineToDelete = null },
            title = { Text("Delete medicine?") },
            text = { Text("${medicine.name} will be removed from your list.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(medicine)
                    medicineToDelete = null
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { medicineToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun MedicineCard(
    medicine: Medicine,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.name,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = medicine.dosage,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Reminders: " + medicine.reminderTimes.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium
                )
                val status = medicine.expiryStatus()
                val days = medicine.daysUntilExpiry()
                val (label, color) = when (status) {
                    ExpiryStatus.EXPIRED ->
                        "Expired on ${medicine.expiryDate}" to MaterialTheme.colorScheme.error
                    ExpiryStatus.EXPIRING_SOON ->
                        (if (days == 0L) "Expires today" else "Expires in $days days (${medicine.expiryDate})") to
                                MaterialTheme.colorScheme.tertiary
                    ExpiryStatus.OK ->
                        "Expires: ${medicine.expiryDate}" to MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = color
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit ${medicine.name}")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete ${medicine.name}")
            }
        }
    }
}