package com.mobileapp.medalert.model

import java.time.LocalDate
import java.time.LocalTime

data class Medicine(
    val id: Int = 0,
    val name: String,
    val dosage: String,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val expiryDate: LocalDate,
    val reminderTimes: List<LocalTime>
)
