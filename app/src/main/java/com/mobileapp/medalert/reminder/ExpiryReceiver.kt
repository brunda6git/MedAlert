package com.mobileapp.medalert.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ExpiryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(EXTRA_ID, -1)
        if (id == -1) return
        val name = intent.getStringExtra(EXTRA_NAME) ?: "A medicine"
        val daysLeft = intent.getIntExtra(EXTRA_DAYS, 0)
        NotificationHelper.showExpiry(context, id, daysLeft, name)
    }

    companion object {
        const val EXTRA_ID = "expiry_id"
        const val EXTRA_NAME = "expiry_name"
        const val EXTRA_DAYS = "expiry_days"
    }
}