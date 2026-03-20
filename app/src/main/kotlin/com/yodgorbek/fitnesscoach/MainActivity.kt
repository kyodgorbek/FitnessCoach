package com.yodgorbek.fitnesscoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.yodgorbek.fitnesscoach.core.ui.theme.FitnessCoachTheme
import com.yodgorbek.fitnesscoach.core.ui.theme.ThemeViewModel
import com.yodgorbek.fitnesscoach.ui.MainScreen
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.core.app.ActivityCompat

class MainActivity : ComponentActivity() {
    private val themeViewModel: ThemeViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // REQUEST AUDIO PERMISSIONS ON LAUNCH
        androidx.core.app.ActivityCompat.requestPermissions(
            this,
            arrayOf(android.Manifest.permission.RECORD_AUDIO),
            0
        )

        enableEdgeToEdge()
        setContent {
            val currentAura by themeViewModel.currentAura.collectAsState()
            val isDark by themeViewModel.isDarkMode.collectAsState()

            FitnessCoachTheme(darkTheme = isDark, aura = currentAura) {
                MainScreen()
            }
        }
    }
}
