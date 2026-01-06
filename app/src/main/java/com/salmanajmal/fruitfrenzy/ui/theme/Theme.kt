package com.salmanajmal.fruitfrenzy.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Game uses a consistent dark color scheme
private val GameColorScheme = darkColorScheme(
    primary = SuccessGreen,
    secondary = ScoreGold,
    tertiary = MagnetBlue,
    background = GameUIBackground,
    surface = GameUICard,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun FruitFrenzyTheme(
    darkTheme: Boolean = true, // Always use dark theme for game
    dynamicColor: Boolean = false, // Disable dynamic colors for consistent game look
    content: @Composable () -> Unit
) {
    val colorScheme = GameColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = GameUIBackground.toArgb()
            window.navigationBarColor = GameUIBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}