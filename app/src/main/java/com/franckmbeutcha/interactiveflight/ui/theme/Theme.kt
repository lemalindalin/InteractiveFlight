package com.franckmbeutcha.interactiveflight.ui.theme

import android.app.Activity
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
    primary = AppBlue,
    onPrimary = Color.White,
    primaryContainer = AppBlueContainerDark,
    onPrimaryContainer = AppBlueOnContainerDark,
    secondary = AppBlue,
    onSecondary = Color.White,
    secondaryContainer = AppBlueContainerDark,
    onSecondaryContainer = AppBlueOnContainerDark,
    tertiary = AppBlue,
    onTertiary = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = AppBlue,
    onPrimary = Color.White,
    primaryContainer = AppBlueContainerLight,
    onPrimaryContainer = AppBlueOnContainerLight,
    secondary = AppBlue,
    onSecondary = Color.White,
    secondaryContainer = AppBlueContainerLight,
    onSecondaryContainer = AppBlueOnContainerLight,
    tertiary = AppBlue,
    onTertiary = Color.White
)

@Composable
fun InteractiveFlightTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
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