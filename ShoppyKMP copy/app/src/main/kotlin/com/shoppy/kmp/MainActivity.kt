package com.shoppy.kmp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.shoppy.kmp.ui.screens.ShoppyAssistantScreen
import com.shoppy.kmp.ui.theme.ShoppyKMPTheme
import com.shoppy.kmp.ui.theme.ThemePreferences
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkMode by ThemePreferences.isDarkMode(this).collectAsState(initial = true)
            val coroutineScope = rememberCoroutineScope()

            ShoppyKMPTheme(darkTheme = isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ShoppyAssistantScreen(
                        isDarkMode = isDarkMode,
                        onThemeToggle = {
                            coroutineScope.launch {
                                ThemePreferences.setDarkMode(this@MainActivity, !isDarkMode)
                            }
                        }
                    )
                }
            }
        }
    }
}
