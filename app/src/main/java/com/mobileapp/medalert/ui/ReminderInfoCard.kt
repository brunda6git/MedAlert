package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ReminderInfoCard(
    notificationsEnabled: Boolean,
    exactAlarmsAllowed: Boolean,
    onEnableNotifications: () -> Unit,
    onEnableExactAlarms: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("About reminders", style = MaterialTheme.typography.titleSmall)
            Text(
                "Reminders depend on your phone's settings. Notification permission, " +
                        "battery saver, Do Not Disturb and alarm permissions can delay or " +
                        "block them. MedAlert is a reminder tool, not medical advice.",
                style = MaterialTheme.typography.bodySmall
            )
            if (!notificationsEnabled) {
                Text(
                    "Notifications are off, so you will not receive reminders.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = onEnableNotifications) {
                    Text("Turn on notifications")
                }
            }
            if (!exactAlarmsAllowed) {
                Text(
                    "Exact alarms are off, so reminders may arrive a few minutes late.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedButton(onClick = onEnableExactAlarms) {
                    Text("Allow exact alarms")
                }
            }
        }
    }
}