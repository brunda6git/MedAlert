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

    @SuppressLint("MissingPermission")
    fun show(context: Context, medicineId: Int, index: Int, name: String, dosage: String) {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        createChannel(context)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Time to take $name")
            .setContentText(dosage)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent(context))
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