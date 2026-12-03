package com.mobileapp.medalert.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.model.sampleMedicines

@Composable
fun MedAlertApp() {
    val medicines = remember {
        mutableStateListOf<Medicine>().apply { addAll(sampleMedicines) }
    }
    var showForm by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            if (!showForm) {
                FloatingActionButton(onClick = { showForm = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add medicine")
                }
            }
        }
    ) { innerPadding ->
        if (showForm) {
            AddMedicineScreen(
                onSave = { newMedicine ->
                    val nextId = (medicines.maxOfOrNull { it.id } ?: 0) + 1
                    medicines.add(newMedicine.copy(id = nextId))
                    showForm = false
                },
                onCancel = { showForm = false },
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            MedicineListScreen(
                medicines = medicines,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}