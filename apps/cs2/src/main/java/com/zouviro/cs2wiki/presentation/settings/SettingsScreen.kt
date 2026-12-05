package com.zouviro.cs2wiki.presentation.settings

import com.zouviro.cs2wiki.BuildConfig

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class AccentPreset(
    val name: String,
    val color: Int
)

private val accentPresets = listOf(
    AccentPreset("Gold", 0xFFE5AD45.toInt()),
    AccentPreset("Blue", 0xFF448AFF.toInt()),
    AccentPreset("Red", 0xFFEF5350.toInt()),
    AccentPreset("Green", 0xFF43A047.toInt())
)

@Composable
fun SettingsScreen(
    themeMode: String,
    accentColor: Int,
    onThemeModeChange: (String) -> Unit,
    onAccentColorChange: (Int) -> Unit
) {
    var hexValue by remember { mutableStateOf("#E5AD45") }
    var hue by remember { mutableFloatStateOf(39f) }
    var saturation by remember { mutableFloatStateOf(0.70f) }

    LaunchedEffect(accentColor) {
        hexValue = String.format("#%06X", 0xFFFFFF and accentColor)

        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(accentColor, hsv)
        hue = hsv[0]
        saturation = hsv[1]
    }

    val customColor = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf(hue, saturation, 1f)
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Settings",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Personalize your CS2 Wiki experience",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }

        SettingsSection(
            title = "Appearance",
            subtitle = "Choose your preferred app theme"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ThemeOption(
                    title = "Dark",
                    symbol = "◐",
                    selected = themeMode == "dark",
                    modifier = Modifier.weight(1f),
                    onClick = { onThemeModeChange("dark") }
                )

                ThemeOption(
                    title = "Light",
                    symbol = "☀",
                    selected = themeMode == "light",
                    modifier = Modifier.weight(1f),
                    onClick = { onThemeModeChange("light") }
                )
            }
        }

        SettingsSection(
            title = "Accent Color",
            subtitle = "Choose a preset color"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                accentPresets.forEach { preset ->
                    AccentColorOption(
                        preset = preset,
                        selected = accentColor == preset.color,
                        modifier = Modifier.weight(1f),
                        onClick = { onAccentColorChange(preset.color) }
                    )
                }
            }
        }

        SettingsSection(
            title = "Custom Color",
            subtitle = "Create your own accent color"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(customColor, CircleShape)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Color Preview",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = String.format(
                                "#%06X",
                                0xFFFFFF and android.graphics.Color.HSVToColor(
                                    floatArrayOf(hue, saturation, 1f)
                                )
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }

                    TextButton(
                        onClick = {
                            onAccentColorChange(
                                android.graphics.Color.HSVToColor(
                                    floatArrayOf(hue, saturation, 1f)
                                )
                            )
                        }
                    ) {
                        Text("Apply")
                    }
                }

                Text(
                    text = "Hue",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )

                Slider(
                    value = hue,
                    onValueChange = { hue = it },
                    valueRange = 0f..360f
                )

                Text(
                    text = "Saturation",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )

                Slider(
                    value = saturation,
                    onValueChange = { saturation = it },
                    valueRange = 0.1f..1f
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = hexValue,
                        onValueChange = { input ->
                            val normalized = input
                                .uppercase()
                                .filter { it in "0123456789ABCDEF#" }
                                .take(7)

                            hexValue = normalized
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("HEX Color") },
                        placeholder = { Text("#E5AD45") }
                    )

                    TextButton(
                        onClick = {
                            val parsed = runCatching {
                                android.graphics.Color.parseColor(
                                    if (hexValue.startsWith("#")) {
                                        hexValue
                                    } else {
                                        "#$hexValue"
                                    }
                                )
                            }.getOrNull()

                            if (parsed != null) {
                                onAccentColorChange(parsed)
                            }
                        }
                    ) {
                        Text("Apply")
                    }
                }
            }
        }

        SettingsSection(
            title = "Language",
            subtitle = "Language preferences will be available here"
        ) {
            Text(
                text = "English  •  فارسی",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
            Text(
                text = "Language selection will be connected in a later step.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }

        SettingsSection(
            title = "About ZouviroWiki",
            subtitle = "Your gaming knowledge, all in one place"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ZOUVIRO",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "ZouviroWiki",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "A clean and simple gaming wiki designed to help you explore game information, weapons, maps, ranks and guides.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
                Text(
                    text = "Available offline. No account or internet connection required to browse the content.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Text(
                    text = "Made for the gaming community.",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        SettingsSection(
            title = "How to Use",
            subtitle = "Learn how to get the most out of ZouviroWiki"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HelpStep(
                    number = "01",
                    title = "Explore Content",
                    description = "Open Explore or use the menu to browse weapons, maps, ranks and guides."
                )
                HelpStep(
                    number = "02",
                    title = "Search",
                    description = "Use the search bar on Home to quickly find content by name, description or tag."
                )
                HelpStep(
                    number = "03",
                    title = "View Details",
                    description = "Select any item to see its information and available details."
                )
                HelpStep(
                    number = "04",
                    title = "Save Favorites",
                    description = "Tap the favorite icon on an item to save it. Find your saved items in Favorites."
                )
                HelpStep(
                    number = "05",
                    title = "Customize Appearance",
                    description = "Open Settings to change the theme or choose your own accent color."
                )
            }
        }
    }
}

@Composable
private fun HelpStep(
    number: String,
    title: String,
    description: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = number,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    symbol: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = symbol,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 25.sp
            )

            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )

            if (selected) {
                Text(
                    text = "Selected",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun AccentColorOption(
    preset: AccentPreset,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color(preset.color), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Text(
                    text = "✓",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = preset.name,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
        )
    }
}