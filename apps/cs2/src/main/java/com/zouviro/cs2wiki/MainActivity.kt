package com.zouviro.cs2wiki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import com.zouviro.core.database.preferences.ThemePreferences
import com.zouviro.core.database.preferences.ThemePreferencesRepository
import com.zouviro.core.theme.ZouviroTheme
import com.zouviro.cs2wiki.presentation.navigation.Cs2Navigation
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val repository = remember {
                ThemePreferencesRepository(applicationContext)
            }

            val preferences by repository.preferences.collectAsState(
                initial = ThemePreferences()
            )

            val coroutineScope = rememberCoroutineScope()

            ZouviroTheme(
                darkTheme = preferences.themeMode != "light",
                accentColor = Color(preferences.accentColor)
            ) {
                Cs2Navigation(
                    themeMode = preferences.themeMode,
                    accentColor = preferences.accentColor,
                    onThemeModeChange = { mode ->
                        coroutineScope.launch {
                            repository.setThemeMode(mode)
                        }
                    },
                    onAccentColorChange = { color ->
                        coroutineScope.launch {
                            repository.setAccentColor(color)
                        }
                    }
                )
            }
        }
    }
}