package com.grameenlight.energy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = VillageGreen,
    secondary = ServiceBlue,
    tertiary = WarningAmber,
    background = Mist,
    surface = Mist,
    error = AlertRed
)

private val DarkColors = darkColorScheme(
    primary = FieldGreen,
    secondary = ServiceBlue,
    tertiary = WarningAmber,
    error = AlertRed
)

@Composable
fun GrameenLightTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
