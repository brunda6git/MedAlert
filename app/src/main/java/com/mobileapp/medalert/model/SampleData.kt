package com.mobileapp.medalert.model

import java.time.LocalDate
import java.time.LocalTime

val sampleMedicines = listOf(
    Medicine(
        id = 1,
        name = "Paracetamol",
        dosage = "1 tablet after food",
        startDate = LocalDate.of(2026, 12, 1),
        endDate = LocalDate.of(2026, 12, 7),
        expiryDate = LocalDate.of(2027, 6, 30),
        reminderTimes = listOf(LocalTime.of(8, 0), LocalTime.of(20, 0))
    ),
    Medicine(
        id = 2,
        name = "Amoxicillin",
        dosage = "1 capsule every 8 hours",
        startDate = LocalDate.of(2026, 12, 2),
        endDate = LocalDate.of(2026, 12, 9),
        expiryDate = LocalDate.of(2026, 12, 20),
        reminderTimes = listOf(LocalTime.of(7, 0), LocalTime.of(15, 0), LocalTime.of(23, 0))
    ),
    Medicine(
        id = 3,
        name = "Vitamin D",
        dosage = "1 tablet with breakfast",
        startDate = LocalDate.of(2026, 11, 1),
        endDate = null,
        expiryDate = LocalDate.of(2028, 1, 15),
        reminderTimes = listOf(LocalTime.of(9, 0))
    )
)
