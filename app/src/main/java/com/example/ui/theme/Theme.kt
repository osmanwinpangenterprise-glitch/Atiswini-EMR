package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 1. Indigo Slate (Dark) - Default
private val DarkIndigoColorScheme = darkColorScheme(
    primary = DarkPrimary,
    secondary = Emerald600,
    tertiary = DarkTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = Slate950,
    onSecondary = Slate950,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    error = Rose600
)

// 2. Indigo Slate (Light)
private val LightIndigoColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = Emerald600,
    tertiary = LightTertiary,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    error = Rose600
)

// 3. Emerald Forest (Dark)
private val DarkEmeraldColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    secondary = Color(0xFFF59E0B),
    tertiary = Color(0xFF059669),
    background = ForestDarkBg,
    surface = ForestDarkSurface,
    onPrimary = ForestDarkBg,
    onSecondary = ForestDarkBg,
    onBackground = ForestOnBg,
    onSurface = ForestOnBg,
    error = Color(0xFFEF4444)
)

// 4. Emerald Forest (Light)
private val LightEmeraldColorScheme = lightColorScheme(
    primary = EmeraldLightPrimary,
    secondary = Color(0xFFD97706),
    tertiary = MintLightSecondary,
    background = MintLightBg,
    surface = MintLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF064E3B),
    onSurface = Color(0xFF064E3B),
    error = Color(0xFFEF4444)
)

// 5. Sunset Amber (Dark)
private val DarkAmberColorScheme = darkColorScheme(
    primary = AmberDarkPrimary,
    secondary = Emerald600,
    tertiary = Color(0xFFD97706),
    background = StoneDarkBg,
    surface = StoneDarkSurface,
    onPrimary = StoneDarkBg,
    onSecondary = StoneDarkBg,
    onBackground = StoneOnBg,
    onSurface = StoneOnBg,
    error = Color(0xFFEF4444)
)

// 6. Sunset Amber (Light)
private val LightAmberColorScheme = lightColorScheme(
    primary = AmberLightPrimary,
    secondary = Emerald600,
    tertiary = Color(0xFFF59E0B),
    background = SandLightBg,
    surface = SandLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF1C1917),
    onSurface = Color(0xFF1C1917),
    error = Color(0xFFEF4444)
)

// 7. Crimson Rose (Dark)
private val DarkRoseColorScheme = darkColorScheme(
    primary = RoseDarkPrimary,
    secondary = Emerald600,
    tertiary = Color(0xFFE11D48),
    background = BurgundyDarkBg,
    surface = BurgundyDarkSurface,
    onPrimary = BurgundyDarkBg,
    onSecondary = BurgundyDarkBg,
    onBackground = BurgundyOnBg,
    onSurface = BurgundyOnBg,
    error = Color(0xFFEF4444)
)

// 8. Crimson Rose (Light)
private val LightRoseColorScheme = lightColorScheme(
    primary = RoseLightPrimary,
    secondary = Emerald600,
    tertiary = Color(0xFFF43F5E),
    background = PeachLightBg,
    surface = PeachLightSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF4C0519),
    onSurface = Color(0xFF4C0519),
    error = Color(0xFFEF4444)
)

@Composable
fun MyApplicationTheme(
    themeName: String = "Indigo Slate (Dark)",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeName) {
        "Indigo Slate (Light)" -> LightIndigoColorScheme
        "Emerald Forest (Dark)" -> DarkEmeraldColorScheme
        "Emerald Forest (Light)" -> LightEmeraldColorScheme
        "Sunset Amber (Dark)" -> DarkAmberColorScheme
        "Sunset Amber (Light)" -> LightAmberColorScheme
        "Crimson Rose (Dark)" -> DarkRoseColorScheme
        "Crimson Rose (Light)" -> LightRoseColorScheme
        else -> DarkIndigoColorScheme // Default to Indigo Slate (Dark)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
