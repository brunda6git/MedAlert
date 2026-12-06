package com.mobileapp.medalert.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun DisclaimerDialog(onAccept: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Before you start") },
        text = {
            Text(
                "MedAlert is a reminder tool. It is not a substitute for professional " +
                        "medical advice, diagnosis or treatment. Always follow your doctor's " +
                        "or pharmacist's instructions.\n\n" +
                        "Reminders depend on your phone's settings. Notification permission, " +
                        "battery saver, Do Not Disturb and alarm permissions can delay or " +
                        "block them, so please don't rely on MedAlert alone for critical medicines."
            )
        },
        confirmButton = {
            TextButton(onClick = onAccept) { Text("I understand") }
        }
    )
}