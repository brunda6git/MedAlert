package com.mobileapp.medalert.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, -1)
        if (id == -1) return
        val index = intent.getIntExtra(EXTRA_INDEX, 0)
        val name = intent.getStringExtra(EXTRA_NAME) ?: "your medicine"
        val dosage = intent.getStringExtra(EXTRA_DOSAGE) ?: ""
        val time = LocalTime.parse(intent.getStringExtra(EXTRA_TIME) ?: return)
        val endDate = intent.getStringExtra(EXTRA_END)
            ?.takeIf { it.isNotBlank() }
            ?.let { LocalDate.parse(it) }
        val isSnooze = intent.getBooleanExtra(EXTRA_SNOOZE, false)

        // A snoozed reminder belongs to the day it was originally due.
        val date = intent.getStringExtra(EXTRA_DATE)
            ?.takeIf { isSnooze }
            ?.let { LocalDate.parse(it) }
            ?: LocalDate.now()

        NotificationHelper.show(context, id, index, name, dosage, time, date)

        if (isSnooze) return

        ReminderScheduler(context).scheduleOne(
            medicineId = id,
            index = index,
            time = time,
            name = name,
            dosage = dosage,
            startDate = LocalDate.now(),
            endDate = endDate,
            after = LocalDateTime.now().plusMinutes(1)
        )
    }

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_INDEX = "extra_index"
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_DOSAGE = "extra_dosage"
        const val EXTRA_TIME = "extra_time"
        const val EXTRA_END = "extra_end"
        const val EXTRA_DATE = "extra_date"
        const val EXTRA_SNOOZE = "extra_snooze"
    }
}