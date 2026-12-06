package com.mobileapp.medalert.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.DoseLog
import com.mobileapp.medalert.model.DoseStatus
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.ui.theme.AppColors
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/** A dose still unlogged this many minutes after its time counts as missed. */
const val MISSED_GRACE_MINUTES = 60L

data class DailyDose(
    val medicine: Medicine,
    val time: LocalTime,
    val status: String?
)

fun DailyDose.isMissed(today: LocalDate, now: LocalDateTime): Boolean =
    status == null && today.atTime(time).plusMinutes(MISSED_GRACE_MINUTES).isBefore(now)

@Composable
fun TodayScreen(
    medicines: List<Medicine>,
    logs: List<DoseLog>,
    today: LocalDate,
    onSetStatus: (Medicine, LocalTime, String?) -> Unit,
    onAddMedicine: () -> Unit,
    modifier: Modifier = Modifier
) {
    // The clock is re-read every 30 seconds so "Missed" appears without reopening the app.
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = LocalDateTime.now()
        }
    }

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
    val logged = doses.count { it.status != null }
    val missedCount = doses.count { it.isMissed(today, now) }
    val progress by animateFloatAsState(
        targetValue = if (doses.isEmpty()) 0f else logged.toFloat() / doses.size,
        label = "dailyProgress"
    )

    Column(modifier = modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)) {
        Text("Today", style = MaterialTheme.typography.headlineMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        ExpiryBanner(
            medicines = medicines,
            today = today,
            modifier = Modifier.padding(top = 4.dp)
        )

        if (doses.isEmpty()) {
            val noMedicines = medicines.isEmpty()
            EmptyState(
                icon = Icons.Default.EventAvailable,
                title = if (noMedicines) "Nothing scheduled yet" else "No doses today",
                message = if (noMedicines) {
                    "Add a medicine and its reminders will show up here."
                } else {
                    "Doses appear here on the days a medicine is scheduled."
                },
                actionLabel = if (noMedicines) "Add a medicine" else null,
                onAction = if (noMedicines) onAddMedicine else null,
                modifier = Modifier.weight(1f)
            )
        } else {
            ProgressCard(
                logged = logged,
                total = doses.size,
                missed = missedCount,
                progress = progress,
                modifier = Modifier.padding(top = 4.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(doses, key = { "${it.medicine.id}-${it.time}" }) { dose ->
                    DoseCard(
                        dose = dose,
                        missed = dose.isMissed(today, now),
                        onSetStatus = { status -> onSetStatus(dose.medicine, dose.time, status) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgressCard(
    logged: Int,
    total: Int,
    missed: Int,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val allLogged = logged == total
    Card(modifier = modifier.fillMaxWidth(), colors = appCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (allLogged) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AppColors.status.success,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = if (allLogged) "All doses logged for today" else "$logged of $total doses logged",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                if (missed > 0) MissedChip("$missed missed")
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (allLogged) AppColors.status.success else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }
    }
}

@Composable
private fun MissedChip(label: String) {
    Surface(
        color = AppColors.status.warningContainer,
        contentColor = AppColors.status.onWarningContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DoseCard(
    dose: DailyDose,
    missed: Boolean,
    onSetStatus: (String?) -> Unit
) {
    val taken = dose.status == DoseStatus.TAKEN
    val skipped = dose.status == DoseStatus.SKIPPED

    val colors = when {
        taken -> CardDefaults.cardColors(
            containerColor = AppColors.status.successContainer,
            contentColor = AppColors.status.onSuccessContainer
        )
        skipped -> CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        else -> appCardColors()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        colors = colors
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                when {
                    taken -> IconBadge(
                        icon = Icons.Default.CheckCircle,
                        containerColor = AppColors.status.success.copy(alpha = 0.25f),
                        iconColor = AppColors.status.onSuccessContainer
                    )
                    skipped -> IconBadge(
                        icon = Icons.Default.Medication,
                        containerColor = MaterialTheme.colorScheme.outlineVariant,
                        iconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> IconBadge(icon = Icons.Default.Medication)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dose.time.display(),
                        style = MaterialTheme.typography.titleLarge,
                        color = when {
                            taken -> AppColors.status.onSuccessContainer
                            skipped -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                    Text(dose.medicine.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = dose.medicine.dosage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalContentColor.current.copy(alpha = 0.75f)
                    )
                }
                if (missed) MissedChip("Missed")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dose.status == null) {
                    Button(onClick = { onSetStatus(DoseStatus.TAKEN) }) {
                        Text("Taken")
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = { onSetStatus(DoseStatus.SKIPPED) }) {
                        Text("Skipped")
                    }
                } else {
                    Text(
                        text = if (taken) "Taken" else "Skipped",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { onSetStatus(null) }) {
                        Text(
                            text = "Undo",
                            style = MaterialTheme.typography.labelMedium,
                            color = LocalContentColor.current.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}