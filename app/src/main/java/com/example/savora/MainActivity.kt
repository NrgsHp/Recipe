package com.example.savora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.savora.data.prefs.ThemeMode
import com.example.savora.ui.AppNavigation
import com.example.savora.ui.theme.SavoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as SavoraApp).container
        setContent {
            val mode by container.settings.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.System)
            val dark = when (mode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }
            SavoraTheme(darkTheme = dark) {
                Surface(Modifier.fillMaxSize()) {
                    AppNavigation(container)
                }
            }
        }
    }
}
