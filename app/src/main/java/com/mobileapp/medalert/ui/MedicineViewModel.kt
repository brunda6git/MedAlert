package com.mobileapp.medalert.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mobileapp.medalert.data.AppDatabase
import com.mobileapp.medalert.model.DoseLog
import com.mobileapp.medalert.model.Medicine
import com.mobileapp.medalert.reminder.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class MedicineViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val dao = database.medicineDao()
    private val logDao = database.doseLogDao()
    private val scheduler = ReminderScheduler(application)

    val medicines: Flow<List<Medicine>> = dao.getAll()

    fun logsFor(date: LocalDate): Flow<List<DoseLog>> = logDao.getForDate(date)

    fun logsBetween(from: LocalDate, to: LocalDate): Flow<List<DoseLog>> =
        logDao.getBetween(from, to)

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
            logDao.deleteAllForMedicine(medicine.id)
            dao.delete(medicine)
        }
    }

    /** status = DoseStatus.TAKEN, DoseStatus.SKIPPED, or null to undo. */
    fun setDoseStatus(medicineId: Int, date: LocalDate, time: LocalTime, status: String?) {
        viewModelScope.launch {
            logDao.deleteDose(medicineId, date, time)
            if (status != null) {
                logDao.insert(DoseLog(medicineId = medicineId, doseDate = date, doseTime = time, status = status))
            }
        }
    }
}