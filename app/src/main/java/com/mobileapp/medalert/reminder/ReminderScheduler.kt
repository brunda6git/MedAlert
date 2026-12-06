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
        scheduleExpiryAlerts(medicine)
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
        setAlarm(millis, pendingIntent)
    }

    /** One-off reminder a few minutes from now, using its own alarm ID so it never touches the daily alarm. */
    fun scheduleSnooze(
        medicineId: Int,
        index: Int,
        name: String,
        dosage: String,
        time: LocalTime,
        date: LocalDate,
        minutes: Long
    ) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_ID, medicineId)
            putExtra(ReminderReceiver.EXTRA_INDEX, index)
            putExtra(ReminderReceiver.EXTRA_NAME, name)
            putExtra(ReminderReceiver.EXTRA_DOSAGE, dosage)
            putExtra(ReminderReceiver.EXTRA_TIME, time.toString())
            putExtra(ReminderReceiver.EXTRA_DATE, date.toString())
            putExtra(ReminderReceiver.EXTRA_SNOOZE, true)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            snoozeRequestCode(medicineId, index),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setAlarm(System.currentTimeMillis() + minutes * 60_000L, pendingIntent)
    }

    fun scheduleExpiryAlerts(medicine: Medicine) {
        EXPIRY_OFFSETS.forEachIndexed { slot, daysBefore ->
            val alertDate = medicine.expiryDate.minusDays(daysBefore.toLong())
            val trigger = LocalDateTime.of(alertDate, EXPIRY_ALERT_TIME)
            if (!trigger.isAfter(LocalDateTime.now())) return@forEachIndexed

            val intent = Intent(context, ExpiryReceiver::class.java).apply {
                putExtra(ExpiryReceiver.EXTRA_ID, medicine.id)
                putExtra(ExpiryReceiver.EXTRA_NAME, medicine.name)
                putExtra(ExpiryReceiver.EXTRA_DAYS, daysBefore)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                expiryRequestCode(medicine.id, slot),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val millis = trigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            // Expiry alerts are not time-critical, so an inexact alarm is enough.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        }
    }

    fun cancel(medicineId: Int) {
        for (index in 0 until MAX_TIMES) {
            cancelAlarm(medicineId * 100 + index, ReminderReceiver::class.java)
            cancelAlarm(snoozeRequestCode(medicineId, index), ReminderReceiver::class.java)
        }
        for (slot in EXPIRY_OFFSETS.indices) {
            cancelAlarm(expiryRequestCode(medicineId, slot), ExpiryReceiver::class.java)
        }
    }

    private fun setAlarm(millis: Long, pendingIntent: PendingIntent) {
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

    private fun cancelAlarm(requestCode: Int, receiver: Class<*>) {
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            Intent(context, receiver),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun expiryRequestCode(medicineId: Int, slot: Int) = 1_000_000 + medicineId * 10 + slot

    private fun snoozeRequestCode(medicineId: Int, index: Int) = 2_000_000 + medicineId * 100 + index

    companion object {
        const val MAX_TIMES = 20
        val EXPIRY_OFFSETS = listOf(30, 7, 0)
        val EXPIRY_ALERT_TIME: LocalTime = LocalTime.of(9, 0)
    }
}