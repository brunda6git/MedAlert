package com.mobileapp.medalert.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.mobileapp.medalert.model.DoseLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM dose_logs WHERE doseDate = :date")
    fun getForDate(date: LocalDate): Flow<List<DoseLog>>

    @Insert
    suspend fun insert(log: DoseLog)

    @Query("DELETE FROM dose_logs WHERE medicineId = :medicineId AND doseDate = :date AND doseTime = :time")
    suspend fun deleteDose(medicineId: Int, date: LocalDate, time: LocalTime)

    @Query("DELETE FROM dose_logs WHERE medicineId = :medicineId")
    suspend fun deleteAllForMedicine(medicineId: Int)

    @Query("SELECT * FROM dose_logs WHERE doseDate >= :from AND doseDate <= :to")
    fun getBetween(from: LocalDate, to: LocalDate): Flow<List<DoseLog>>
}