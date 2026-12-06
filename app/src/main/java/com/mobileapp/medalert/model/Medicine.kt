package com.mobileapp.medalert.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val expiryDate: LocalDate,
    val reminderTimes: List<LocalTime>,
    val createdDate: LocalDate = LocalDate.now()
)