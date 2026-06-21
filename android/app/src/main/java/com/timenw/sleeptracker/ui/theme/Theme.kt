package com.timenw.sleeptracker.ui.theme

import android.app.Activity
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// 睡眠色系主题 — 深蓝紫色调，助眠放松
val SleepNavy = Color(0xFF1A1B3A)
val SleepDark = Color(0xFF0D0E2A)
val SleepPurple = Color(0xFF4A4E8C)
val SleepBlue = Color(0xFF6B7FD7)
val SleepLight = Color(0xFFB8C5E6)
val SleepGold = Color(0xFFD4A574)
val SleepCream = Color(0xFFE8E0F0)
val SleepLavender = Color(0xFF9B8EC4)
val SleepTeal = Color(0xFF5B8FA8)
val SleepSafe = Color(0xFF4CAF50)
val SleepWarning = Color(0xFFFF9800)
val SleepDanger = Color(0xFFF44336)

private val DarkColorScheme = darkColorScheme(
    primary = SleepBlue,
    onPrimary = SleepCream,
    primaryContainer = SleepPurple,
    onPrimaryContainer = SleepCream,
    secondary = SleepLavender,
    onSecondary = SleepCream,
    secondaryContainer = SleepNavy,
    onSecondaryContainer = SleepLight,
    tertiary = SleepTeal,
    background = Color(0xFF0A0B1A),
    onBackground = SleepCream,
    surface = Color(0xFF141530),
    onSurface = SleepCream,
    surfaceVariant = Color(0xFF1A1B3A),
    onSurfaceVariant = SleepLight,
    error = SleepDanger,
    outline = SleepPurple
)

@Composable
fun SleepTrackerTheme(content: @Composable () -> Unit) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography(), content = content)
}
