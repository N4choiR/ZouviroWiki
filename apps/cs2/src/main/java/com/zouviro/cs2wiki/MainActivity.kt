package com.zouviro.cs2wiki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.zouviro.core.database.preferences.ThemePreferencesRepository
import com.zouviro.core.theme.ZouviroTheme
import com.zouviro.cs2wiki.presentation.home.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val repository = remember {
                ThemePreferencesRepository(applicationContext)
            }

            val preferences by repository.preferences.collectAsState(
                initial = com.zouviro.core.database.preferences.ThemePreferences()
            )

            ZouviroTheme(
                darkTheme = preferences.themeMode != "light",
                accentColor = Color(preferences.accentColor)
            ) {
                HomeScreen()
            }
        }
    }
}