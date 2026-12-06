package com.mobileapp.medalert.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.mobileapp.medalert.data.AppDatabase
import com.mobileapp.medalert.model.DoseLog
import com.mobileapp.medalert.model.DoseStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class DoseActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, -1)
        if (id == -1) return
        val index = intent.getIntExtra(EXTRA_INDEX, 0)
        val name = intent.getStringExtra(EXTRA_NAME) ?: return
        val dosage = intent.getStringExtra(EXTRA_DOSAGE) ?: ""
        val time = LocalTime.parse(intent.getStringExtra(EXTRA_TIME) ?: return)
        val date = LocalDate.parse(intent.getStringExtra(EXTRA_DATE) ?: return)

        // Remove the notification the button was on.
        NotificationManagerCompat.from(context).cancel(id * 100 + index)

        when (intent.action) {
            ACTION_TAKEN -> logDose(context, id, date, time, DoseStatus.TAKEN)
            ACTION_SKIPPED -> logDose(context, id, date, time, DoseStatus.SKIPPED)
            ACTION_SNOOZE -> ReminderScheduler(context)
                .scheduleSnooze(id, index, name, dosage, time, date, SNOOZE_MINUTES)
        }
    }

    private fun logDose(
        context: Context,
        medicineId: Int,
        date: LocalDate,
        time: LocalTime,
        status: String
    ) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(context).doseLogDao()
                dao.deleteDose(medicineId, date, time)
                dao.insert(
                    DoseLog(medicineId = medicineId, doseDate = date, doseTime = time, status = status)
                )
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_TAKEN = "com.mobileapp.medalert.ACTION_TAKEN"
        const val ACTION_SKIPPED = "com.mobileapp.medalert.ACTION_SKIPPED"
        const val ACTION_SNOOZE = "com.mobileapp.medalert.ACTION_SNOOZE"

        const val EXTRA_ID = "dose_id"
        const val EXTRA_INDEX = "dose_index"
        const val EXTRA_NAME = "dose_name"
        const val EXTRA_DOSAGE = "dose_dosage"
        const val EXTRA_TIME = "dose_time"
        const val EXTRA_DATE = "dose_date"

        const val SNOOZE_MINUTES = 10L
    }
}