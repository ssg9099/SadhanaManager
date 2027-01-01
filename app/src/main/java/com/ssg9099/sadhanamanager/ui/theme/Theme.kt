package com.ssg9099.sadhanamanager.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SaffronLight,
    secondary = Color(0xFFA3D5A2),
    secondaryContainer = Color(0xFF214D36),
    primaryContainer = Color(0xFF683314),
    onPrimaryContainer = Color(0xFFFFE2C5),
    onSecondaryContainer = Color(0xFFB7ECC9),
    tertiary = WarmAmber,
    background = Color(0xFF191715),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color(0xFF331A00),
    onSecondary = Color(0xFF001433),
    onBackground = Color(0xFFE0E0E0),
    onSurface = Color(0xFFE0E0E0)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFA54509),
    secondary = Color(0xFF306844),
    secondaryContainer = Color(0xFFD6EFD9),
    onSecondaryContainer = Color(0xFF133D26),
    primaryContainer = Color(0xFFFFDFC1),
    onPrimaryContainer = Color(0xFF4A2300),
    surfaceVariant = Color(0xFFF4EADB),
    tertiary = WarmAmber,
    background = Color(0xFFFFF9EE),      // Warm off-white background
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F)
)

@Composable
fun SadhanaManagerTheme(
    themeMode: String = "SYSTEM",
    // Dynamic color is available on Android 12+ (default to false to showcase our vibrant custom theme, or true if preferred)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
