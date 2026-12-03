package com.mobileapp.medalert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mobileapp.medalert.ui.MedAlertApp
import com.mobileapp.medalert.ui.theme.MedAlertTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedAlertTheme {
                MedAlertApp()
            }
        }
    }
}