package com.mobileapp.medalert.reminder

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mobileapp.medalert.MainActivity
import java.time.LocalDate
import java.time.LocalTime
import com.mobileapp.medalert.R

object NotificationHelper {
    const val CHANNEL_ID = "medicine_reminders"
    const val EXPIRY_CHANNEL_ID = "expiry_alerts"

    fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ID,
                "Medicine reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Reminders to take your medicines" }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                EXPIRY_CHANNEL_ID,
                "Expiry alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = "Alerts when a medicine is close to its expiry date" }
        )
    }

    private fun openAppIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    private fun actionIntent(
        context: Context,
        actionName: String,
        offset: Int,
        medicineId: Int,
        index: Int,
        name: String,
        dosage: String,
        time: LocalTime,
        date: LocalDate
    ): PendingIntent {
        val intent = Intent(context, DoseActionReceiver::class.java).apply {
            setAction(actionName)
            putExtra(DoseActionReceiver.EXTRA_ID, medicineId)
            putExtra(DoseActionReceiver.EXTRA_INDEX, index)
            putExtra(DoseActionReceiver.EXTRA_NAME, name)
            putExtra(DoseActionReceiver.EXTRA_DOSAGE, dosage)
            putExtra(DoseActionReceiver.EXTRA_TIME, time.toString())
            putExtra(DoseActionReceiver.EXTRA_DATE, date.toString())
        }
        return PendingIntent.getBroadcast(
            context,
            (medicineId * 100 + index) * 10 + offset,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @SuppressLint("MissingPermission")
    fun show(
        context: Context,
        medicineId: Int,
        index: Int,
        name: String,
        dosage: String,
        time: LocalTime,
        date: LocalDate
    ) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        createChannel(context)

        fun action(actionName: String, offset: Int) = actionIntent(
            context, actionName, offset, medicineId, index, name, dosage, time, date
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Time to take $name")
            .setContentText(dosage)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context))
            .addAction(0, "Taken", action(DoseActionReceiver.ACTION_TAKEN, 1))
            .addAction(0, "Skipped", action(DoseActionReceiver.ACTION_SKIPPED, 2))
            .addAction(
                0,
                "Snooze ${DoseActionReceiver.SNOOZE_MINUTES} min",
                action(DoseActionReceiver.ACTION_SNOOZE, 3)
            )
            .build()

        NotificationManagerCompat.from(context)
            .notify(medicineId * 100 + index, notification)
    }

    @SuppressLint("MissingPermission")
    fun showExpiry(context: Context, medicineId: Int, daysLeft: Int, name: String) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        createChannel(context)

        val title = when (daysLeft) {
            0 -> "$name expires today"
            1 -> "$name expires tomorrow"
            else -> "$name expires in $daysLeft days"
        }

        val notification = NotificationCompat.Builder(context, EXPIRY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText("Please check the packaging and your supply.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context))
            .build()

        NotificationManagerCompat.from(context)
            .notify(1_000_000 + medicineId * 100 + daysLeft, notification)
    }
}