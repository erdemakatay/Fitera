package com.fitera.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.fitera.app.ui.navigation.AppNavHost
import com.fitera.app.ui.theme.FiteraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Tema şimdilik varsayılan (Onyx); tercih saklama gelince MainViewModel'den okunur.
            FiteraTheme {
                AppNavHost()
            }
        }
    }
}
