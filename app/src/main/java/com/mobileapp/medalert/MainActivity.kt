package com.mobileapp.medalert

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.mobileapp.medalert.reminder.NotificationHelper
import com.mobileapp.medalert.ui.DisclaimerDialog
import com.mobileapp.medalert.ui.MedAlertApp
import com.mobileapp.medalert.ui.MedicineViewModel
import com.mobileapp.medalert.ui.theme.MedAlertTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MedicineViewModel by viewModels()

    private var notificationsEnabled by mutableStateOf(true)
    private var exactAlarmsAllowed by mutableStateOf(true)
    private var disclaimerAccepted by mutableStateOf(true)
    private var askedForPermission = false

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            refreshStatus()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)
        enableEdgeToEdge()
        refreshStatus()

        val prefs = getSharedPreferences("medalert_prefs", MODE_PRIVATE)
        disclaimerAccepted = prefs.getBoolean("disclaimer_accepted", false)

        setContent {
            MedAlertTheme {
                MedAlertApp(
                    viewModel = viewModel,
                    notificationsEnabled = notificationsEnabled,
                    exactAlarmsAllowed = exactAlarmsAllowed,
                    onEnableNotifications = { enableNotifications() },
                    onEnableExactAlarms = { openExactAlarmSettings() }
                )
                if (!disclaimerAccepted) {
                    DisclaimerDialog(onAccept = {
                        prefs.edit().putBoolean("disclaimer_accepted", true).apply()
                        disclaimerAccepted = true
                        if (!notificationsEnabled) enableNotifications()
                    })
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        notificationsEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled()
        exactAlarmsAllowed = Build.VERSION.SDK_INT < 31 ||
                getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    }

    private fun enableNotifications() {
        val needsRuntimePermission = Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED

        if (needsRuntimePermission && !askedForPermission) {
            askedForPermission = true
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            )
        }
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= 31) {
            startActivity(
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:$packageName")
                )
            )
        }
    }
}