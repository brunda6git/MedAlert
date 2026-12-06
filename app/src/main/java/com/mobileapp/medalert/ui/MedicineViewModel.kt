package com.mobileapp.medalert.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mobileapp.medalert.data.AppDatabase
import com.mobileapp.medalert.model.Medicine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MedicineViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getInstance(application).medicineDao()

    val medicines: Flow<List<Medicine>> = dao.getAll()

    fun addMedicine(medicine: Medicine) {
        viewModelScope.launch { dao.insert(medicine) }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch { dao.update(medicine) }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch { dao.delete(medicine) }
    }
}