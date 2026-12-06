package com.mobileapp.medalert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.mobileapp.medalert.ui.MedAlertApp
import com.mobileapp.medalert.ui.MedicineViewModel
import com.mobileapp.medalert.ui.theme.MedAlertTheme
import kotlin.getValue

class MainActivity : ComponentActivity() {
    private val viewModel: MedicineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MedAlertTheme {
                MedAlertApp(viewModel)
            }
        }
    }
}