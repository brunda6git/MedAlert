package com.mobileapp.medalert.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mobileapp.medalert.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val medicines = AppDatabase.getInstance(context).medicineDao().getAllOnce()
                val scheduler = ReminderScheduler(context)
                medicines.forEach { scheduler.schedule(it) }
            } finally {
                pending.finish()
            }
        }
    }
}