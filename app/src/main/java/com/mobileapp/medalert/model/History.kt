package com.mobileapp.medalert.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.math.roundToInt

/** A dose still unlogged this many minutes after its time counts as missed. */
const val MISSED_GRACE_MINUTES = 60L

enum class HistoryStatus { TAKEN, SKIPPED, MISSED }

data class DoseRecord(
    val date: LocalDate,
    val time: LocalTime,
    val medicine: Medicine,
    val status: HistoryStatus
)

data class AdherenceSummary(val taken: Int, val skipped: Int, val missed: Int) {
    val total: Int get() = taken + skipped + missed
    val percent: Int? get() = if (total == 0) null else (taken * 100f / total).roundToInt()
}

fun List<DoseRecord>.summarize() = AdherenceSummary(
    taken = count { it.status == HistoryStatus.TAKEN },
    skipped = count { it.status == HistoryStatus.SKIPPED },
    missed = count { it.status == HistoryStatus.MISSED }
)

/**
 * Builds the list of past doses between [from] and [to] (inclusive) by combining each
 * medicine's schedule with the Taken/Skipped entries that were logged.
 */
fun buildHistory(
    medicines: List<Medicine>,
    logs: List<DoseLog>,
    from: LocalDate,
    to: LocalDate,
    now: LocalDateTime
): List<DoseRecord> {
    val records = mutableListOf<DoseRecord>()
    var day = from
    while (!day.isAfter(to)) {
        for (medicine in medicines) {
            val firstDay =
                if (medicine.startDate.isAfter(medicine.createdDate)) medicine.startDate
                else medicine.createdDate
            val lastDay = medicine.endDate
            if (day.isBefore(firstDay)) continue
            if (lastDay != null && day.isAfter(lastDay)) continue

            for (time in medicine.reminderTimes) {
                val log = logs.firstOrNull {
                    it.medicineId == medicine.id && it.doseDate == day && it.doseTime == time
                }
                val status = when {
                    log?.status == DoseStatus.TAKEN -> HistoryStatus.TAKEN
                    log?.status == DoseStatus.SKIPPED -> HistoryStatus.SKIPPED
                    day == medicine.createdDate -> null
                    day.atTime(time).plusMinutes(MISSED_GRACE_MINUTES).isBefore(now) -> HistoryStatus.MISSED
                    else -> null
                }
                if (status != null) records.add(DoseRecord(day, time, medicine, status))
            }
        }
        day = day.plusDays(1)
    }
    return records
}