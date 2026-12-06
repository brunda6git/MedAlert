package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mobileapp.medalert.model.Medicine
import java.time.LocalDate
import androidx.activity.compose.BackHandler

@Composable
fun MedAlertApp(
    viewModel: MedicineViewModel,
    notificationsEnabled: Boolean,
    exactAlarmsAllowed: Boolean,
    onEnableNotifications: () -> Unit,
    onEnableExactAlarms: () -> Unit
) {
    val medicines by viewModel.medicines.collectAsState(initial = emptyList())
    val today = LocalDate.now()
    val logs by remember(today) { viewModel.logsFor(today) }.collectAsState(initial = emptyList())

    var showForm by remember { mutableStateOf(false) }
    var editingMedicine by remember { mutableStateOf<Medicine?>(null) }
    var selectedTab by remember { mutableStateOf(0) }

    BackHandler(enabled = showForm) {
        showForm = false
        editingMedicine = null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!showForm) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Today, contentDescription = null) },
                        label = { Text("Today") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Medication, contentDescription = null) },
                        label = { Text("Medicines") }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.History, contentDescription = null) },
                        label = { Text("History") }
                    )
                }
            }
        },
        floatingActionButton = {
            if (!showForm && selectedTab == 1) {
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
        } else if (selectedTab == 0) {
            TodayScreen(
                medicines = medicines,
                logs = logs,
                today = today,
                onSetStatus = { medicine, time, status ->
                    viewModel.setDoseStatus(medicine.id, today, time, status)
                },
                onAddMedicine = {
                    selectedTab = 1
                    editingMedicine = null
                    showForm = true
                },
                modifier = Modifier.padding(innerPadding)
            )
        } else if (selectedTab == 1) {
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
                    onAdd = {
                        editingMedicine = null
                        showForm = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            HistoryScreen(
                viewModel = viewModel,
                medicines = medicines,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}