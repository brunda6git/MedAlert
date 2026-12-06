package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.AdherenceSummary
import com.mobileapp.medalert.model.DoseRecord
import com.mobileapp.medalert.model.HistoryStatus
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.model.buildHistory
import com.mobileapp.medalert.model.summarize
import com.mobileapp.medalert.ui.theme.AppColors
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: MedicineViewModel,
    medicines: List<Medicine>,
    modifier: Modifier = Modifier
) {
    val today = LocalDate.now()
    var rangeDays by remember { mutableStateOf(7) }
    val from = today.minusDays((rangeDays - 1).toLong())
    val logs by remember(from, today) { viewModel.logsBetween(from, today) }
        .collectAsState(initial = emptyList())

    val records = remember(medicines, logs, from, today) {
        buildHistory(medicines, logs, from, today, LocalDateTime.now())
    }
    val summary = remember(records) { records.summarize() }
    val dayGroups = remember(records) {
        records.groupBy { it.date }.toList().sortedByDescending { it.first }
    }

    Column(modifier = modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)) {
        Text("History", style = MaterialTheme.typography.headlineMedium)
        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = rangeDays == 7,
                onClick = { rangeDays = 7 },
                label = { Text("Last 7 days") }
            )
            FilterChip(
                selected = rangeDays == 30,
                onClick = { rangeDays = 30 },
                label = { Text("Last 30 days") }
            )
        }

        if (records.isEmpty()) {
            EmptyState(
                icon = Icons.Default.History,
                title = "No history yet",
                message = "Taken, skipped and missed doses will appear here, along with your adherence.",
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { SummaryCard(summary, rangeDays) }
                items(dayGroups, key = { it.first.toString() }) { (day, dayRecords) ->
                    DayCard(day, today, dayRecords.sortedBy { it.time })
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(summary: AdherenceSummary, rangeDays: Int) {
    val percent = summary.percent
    val color = when {
        percent == null -> MaterialTheme.colorScheme.onSurfaceVariant
        percent >= 80 -> AppColors.status.success
        percent >= 50 -> AppColors.status.warning
        else -> MaterialTheme.colorScheme.error
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = appCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Adherence · last $rangeDays days",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (percent == null) "–" else "$percent%",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
                color = color
            )
            LinearProgressIndicator(
                progress = { (percent ?: 0) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                StatBlock("Taken", summary.taken, AppColors.status.success, Modifier.weight(1f))
                StatBlock(
                    "Skipped",
                    summary.skipped,
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    Modifier.weight(1f)
                )
                StatBlock("Missed", summary.missed, AppColors.status.warning, Modifier.weight(1f))
            }
            Text(
                text = "Adherence = taken ÷ (taken + skipped + missed). " +
                        "Doses that are not due yet are not counted.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun StatBlock(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DayCard(day: LocalDate, today: LocalDate, records: List<DoseRecord>) {
    val title = when (day) {
        today -> "Today"
        today.minusDays(1) -> "Yesterday"
        else -> day.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = appCardColors()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            records.forEach { record ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = record.time.display(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(76.dp)
                    )
                    Text(
                        text = record.medicine.name,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    HistoryPill(record.status)
                }
            }
        }
    }
}

@Composable
private fun HistoryPill(status: HistoryStatus) {
    val label: String
    val container: Color
    val content: Color
    when (status) {
        HistoryStatus.TAKEN -> {
            label = "Taken"
            container = AppColors.status.successContainer
            content = AppColors.status.onSuccessContainer
        }
        HistoryStatus.SKIPPED -> {
            label = "Skipped"
            container = MaterialTheme.colorScheme.surfaceContainerHighest
            content = MaterialTheme.colorScheme.onSurfaceVariant
        }
        HistoryStatus.MISSED -> {
            label = "Missed"
            container = AppColors.status.warningContainer
            content = AppColors.status.onWarningContainer
        }
    }
    Surface(color = container, contentColor = content, shape = MaterialTheme.shapes.small) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}