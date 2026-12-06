package com.zouviro.cs2wiki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.zouviro.core.database.preferences.ThemePreferences
import com.zouviro.core.database.preferences.ThemePreferencesRepository
import com.zouviro.core.theme.ZouviroTheme
import com.zouviro.cs2wiki.presentation.navigation.Cs2Navigation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            val repository = remember {
                ThemePreferencesRepository(applicationContext)
            }

            val preferences by repository.preferences.collectAsState(
                initial = ThemePreferences()
            )

            val coroutineScope = rememberCoroutineScope()
            var showIntro by remember { androidx.compose.runtime.mutableStateOf(true) }

            CompositionLocalProvider(
                LocalLayoutDirection provides if (preferences.language == "fa") LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
            ZouviroTheme(
                darkTheme = preferences.themeMode != "light",
                accentColor = Color(preferences.accentColor)
            ) {
                if (showIntro) {
                    IntroScreen(
                        onFinished = { showIntro = false }
                    )
                } else {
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
                        },
                        language = preferences.language,
                        onLanguageChange = { language ->
                            coroutineScope.launch {
                                repository.setLanguage(language)
                            }
                        }
                    )
                }
            }
        }
    }
}

}
@androidx.compose.runtime.Composable
private fun IntroScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.03f,
            animationSpec = tween(1800, easing = LinearOutSlowInEasing)
        )
        delay(500)
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(450)
        )
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        ) {
            Text(
                text = "Counter-Strike 2",
                color = Color(0xFFFFC107),
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )

            Text(
                text = "WIKI",
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 6.sp
            )
        }
    }
}