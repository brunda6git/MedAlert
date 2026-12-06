package com.mobileapp.medalert.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

const val EXPIRY_WARNING_DAYS = 30L

enum class ExpiryStatus { EXPIRED, EXPIRING_SOON, OK }

fun Medicine.daysUntilExpiry(today: LocalDate = LocalDate.now()): Long =
    ChronoUnit.DAYS.between(today, expiryDate)

fun Medicine.expiryStatus(today: LocalDate = LocalDate.now()): ExpiryStatus {
    val days = daysUntilExpiry(today)
    return when {
        days < 0 -> ExpiryStatus.EXPIRED
        days <= EXPIRY_WARNING_DAYS -> ExpiryStatus.EXPIRING_SOON
        else -> ExpiryStatus.OK
    }
}