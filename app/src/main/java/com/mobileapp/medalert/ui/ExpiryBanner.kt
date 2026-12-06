package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.ExpiryStatus
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.model.daysUntilExpiry
import com.mobileapp.medalert.model.expiryStatus
import com.mobileapp.medalert.ui.theme.AppColors
import java.time.LocalDate

@Composable
fun ExpiryBanner(
    medicines: List<Medicine>,
    today: LocalDate,
    modifier: Modifier = Modifier
) {
    val expired = medicines
        .filter { it.expiryStatus(today) == ExpiryStatus.EXPIRED }
        .sortedBy { it.expiryDate }
    val soon = medicines
        .filter { it.expiryStatus(today) == ExpiryStatus.EXPIRING_SOON }
        .sortedBy { it.expiryDate }
    if (expired.isEmpty() && soon.isEmpty()) return

    val hasExpired = expired.isNotEmpty()
    val containerColor =
        if (hasExpired) MaterialTheme.colorScheme.errorContainer
        else AppColors.status.warningContainer
    val contentColor =
        if (hasExpired) MaterialTheme.colorScheme.onErrorContainer
        else AppColors.status.onWarningContainer

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier
                    .padding(top = 2.dp, end = 12.dp)
                    .size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (hasExpired) "Check your medicines" else "Expiring soon",
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor
                )
                expired.forEach { medicine ->
                    val daysAgo = -medicine.daysUntilExpiry(today)
                    val whenText = if (daysAgo == 1L) "yesterday" else "$daysAgo days ago"
                    Text(
                        text = "${medicine.name} · expired $whenText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor
                    )
                }
                soon.forEach { medicine ->
                    val days = medicine.daysUntilExpiry(today)
                    val whenText = when (days) {
                        0L -> "today"
                        1L -> "tomorrow"
                        else -> "in $days days"
                    }
                    Text(
                        text = "${medicine.name} · expires $whenText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor
                    )
                }
            }
        }
    }
}