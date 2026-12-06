package com.mobileapp.medalert.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mobileapp.medalert.data.AppDatabase
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MedicineViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).medicineDao()
    private val scheduler = ReminderScheduler(application)

    val medicines: Flow<List<Medicine>> = dao.getAll()

    fun addMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val newId = dao.insert(medicine).toInt()
            scheduler.schedule(medicine.copy(id = newId))
        }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            dao.update(medicine)
            scheduler.cancel(medicine.id)
            scheduler.schedule(medicine)
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            scheduler.cancel(medicine.id)
            dao.delete(medicine)
        }
    }
}