package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mobileapp.medalert.model.ExpiryStatus
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.model.expiryStatus
import java.time.LocalDate

@Composable
fun ExpiryBanner(
    medicines: List<Medicine>,
    today: LocalDate,
    modifier: Modifier = Modifier
) {
    val expired = medicines.filter { it.expiryStatus(today) == ExpiryStatus.EXPIRED }
    val soon = medicines.filter { it.expiryStatus(today) == ExpiryStatus.EXPIRING_SOON }
    if (expired.isEmpty() && soon.isEmpty()) return

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Check your medicines",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            if (expired.isNotEmpty()) {
                Text(
                    text = "Expired: " + expired.joinToString { it.name },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            if (soon.isNotEmpty()) {
                Text(
                    text = "Expiring within 30 days: " + soon.joinToString { it.name },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}