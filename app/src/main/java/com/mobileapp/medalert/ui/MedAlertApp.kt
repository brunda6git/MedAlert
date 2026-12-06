package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mobileapp.medalert.model.Medicine

@Composable
fun MedAlertApp(
    viewModel: MedicineViewModel,
    notificationsEnabled: Boolean,
    exactAlarmsAllowed: Boolean,
    onEnableNotifications: () -> Unit,
    onEnableExactAlarms: () -> Unit
) {
    val medicines by viewModel.medicines.collectAsState(initial = emptyList())
    var showForm by remember { mutableStateOf(false) }
    var editingMedicine by remember { mutableStateOf<Medicine?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            if (!showForm) {
                FloatingActionButton(onClick = {
                    editingMedicine = null
                    showForm = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add medicine")
                }
            }
        }
    ) { innerPadding ->
        if (showForm) {
            AddMedicineScreen(
                existing = editingMedicine,
                onSave = { medicine ->
                    if (editingMedicine == null) {
                        viewModel.addMedicine(medicine)
                    } else {
                        viewModel.updateMedicine(medicine)
                    }
                    showForm = false
                    editingMedicine = null
                },
                onCancel = {
                    showForm = false
                    editingMedicine = null
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            Column(modifier = Modifier.padding(innerPadding)) {
                ReminderInfoCard(
                    notificationsEnabled = notificationsEnabled,
                    exactAlarmsAllowed = exactAlarmsAllowed,
                    onEnableNotifications = onEnableNotifications,
                    onEnableExactAlarms = onEnableExactAlarms
                )
                MedicineListScreen(
                    medicines = medicines,
                    onEdit = { medicine ->
                        editingMedicine = medicine
                        showForm = true
                    },
                    onDelete = { medicine -> viewModel.deleteMedicine(medicine) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}