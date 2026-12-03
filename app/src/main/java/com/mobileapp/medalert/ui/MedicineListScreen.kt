package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.Medicine

@Composable
fun MedicineListScreen(
    medicines: List<Medicine>,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(medicines) { medicine ->
            MedicineCard(medicine)
        }
    }
}

@Composable
fun MedicineCard(medicine: Medicine) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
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
            Text(
                text = "Expires: ${medicine.expiryDate}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}