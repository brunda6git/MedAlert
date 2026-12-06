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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.DoseLog
import com.mobileapp.medalert.model.DoseStatus
import com.mobileapp.medalert.model.Medicine
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class DailyDose(
    val medicine: Medicine,
    val time: LocalTime,
    val status: String?
)

@Composable
fun TodayScreen(
    medicines: List<Medicine>,
    logs: List<DoseLog>,
    today: LocalDate,
    onSetStatus: (Medicine, LocalTime, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val doses = remember(medicines, logs, today) {
        medicines
            .filter { medicine ->
                val end = medicine.endDate
                !medicine.startDate.isAfter(today) && (end == null || !end.isBefore(today))
            }
            .flatMap { medicine ->
                medicine.reminderTimes.map { time ->
                    val log = logs.firstOrNull { it.medicineId == medicine.id && it.doseTime == time }
                    DailyDose(medicine, time, log?.status)
                }
            }
            .sortedBy { it.time }
    }
    val handled = doses.count { it.status != null }

    Column(modifier = modifier.padding(16.dp)) {
        Text("Today", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),
            style = MaterialTheme.typography.bodyMedium
        )
        ExpiryBanner(medicines = medicines, today = today)

        if (doses.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No doses scheduled for today.")
            }
        } else {
            Text(
                text = "$handled of ${doses.size} doses logged",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(doses, key = { "${it.medicine.id}-${it.time}" }) { dose ->
                    DoseCard(
                        dose = dose,
                        onSetStatus = { status -> onSetStatus(dose.medicine, dose.time, status) }
                    )
                }
            }
        }
    }
}

@Composable
fun DoseCard(
    dose: DailyDose,
    onSetStatus: (String?) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(dose.time.toString(), style = MaterialTheme.typography.titleLarge)
            Text(dose.medicine.name, style = MaterialTheme.typography.titleMedium)
            Text(dose.medicine.dosage, style = MaterialTheme.typography.bodyMedium)

            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (dose.status == null) {
                    Button(onClick = { onSetStatus(DoseStatus.TAKEN) }) {
                        Text("Taken")
                    }
                    OutlinedButton(onClick = { onSetStatus(DoseStatus.SKIPPED) }) {
                        Text("Skipped")
                    }
                } else {
                    val taken = dose.status == DoseStatus.TAKEN
                    Text(
                        text = if (taken) "Taken" else "Skipped",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (taken) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { onSetStatus(null) }) {
                        Text("Undo")
                    }
                }
            }
        }
    }
}