package com.mobileapp.medalert.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mobileapp.medalert.model.Medicine
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(medicine: Medicine) {
        medicine.reminderTimes.take(MAX_TIMES).forEachIndexed { index, time ->
            scheduleOne(
                medicineId = medicine.id,
                index = index,
                time = time,
                name = medicine.name,
                dosage = medicine.dosage,
                startDate = medicine.startDate,
                endDate = medicine.endDate
            )
        }
    }

    fun scheduleOne(
        medicineId: Int,
        index: Int,
        time: LocalTime,
        name: String,
        dosage: String,
        startDate: LocalDate,
        endDate: LocalDate?,
        after: LocalDateTime = LocalDateTime.now()
    ) {
        val today = after.toLocalDate()
        val firstDay = if (startDate.isAfter(today)) startDate else today
        var trigger = LocalDateTime.of(firstDay, time)
        if (!trigger.isAfter(after)) trigger = trigger.plusDays(1)
        if (endDate != null && trigger.toLocalDate().isAfter(endDate)) return

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, medicineId)
            putExtra(ReminderReceiver.EXTRA_INDEX, index)
            putExtra(ReminderReceiver.EXTRA_NAME, name)
            putExtra(ReminderReceiver.EXTRA_DOSAGE, dosage)
            putExtra(ReminderReceiver.EXTRA_TIME, time.toString())
            putExtra(ReminderReceiver.EXTRA_END, endDate?.toString() ?: "")
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId * 100 + index,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val millis = trigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val canBeExact = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
        try {
            if (canBeExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        }
    }

    fun cancel(medicineId: Int) {
        for (index in 0 until MAX_TIMES) {
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                medicineId * 100 + index,
                Intent(context, ReminderReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }

    companion object {
        const val MAX_TIMES = 20
    }
}