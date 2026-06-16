package com.beyondbybsi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ByondColorScheme = lightColorScheme(
    primary = ByondTeal,
    secondary = ByondDarkTeal,
    tertiary = ByondGold,
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = Color(0xFF171717),
    onSurface = Color(0xFF171717)
)

@Composable
fun BeyondByBSITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ByondColorScheme,
        typography = Typography,
        content = content
    )
}
