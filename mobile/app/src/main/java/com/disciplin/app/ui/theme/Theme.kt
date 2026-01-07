package com.disciplin.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ==================== Colors ====================

// Primary - Electric Indigo (Focus)
private val ElectricIndigo = Color(0xFF6200EE)
private val ElectricIndigoLight = Color(0xFF9D46FF)
private val ElectricIndigoDark = Color(0xFF0A00B6)

// Secondary - Teal (Break)
private val Teal200 = Color(0xFF03DAC6)
private val Teal700 = Color(0xFF018786)

// Backgrounds
private val NeuWhite = Color(0xFFF5F5F7)
private val TrueBlack = Color(0xFF000000)
private val DarkSurface = Color(0xFF121212)
private val DarkSurfaceVariant = Color(0xFF1E1E1E)

// Accent colors
private val Success = Color(0xFF4CAF50)
private val Warning = Color(0xFFFF9800)
private val Error = Color(0xFFB00020)
private val ErrorLight = Color(0xFFCF6679)

// Work/Break session colors
private val WorkColor = Color(0xFFFF6B6B)
private val ShortBreakColor = Color(0xFF4ECDC4)
private val LongBreakColor = Color(0xFF45B7D1)

// ==================== Color Schemes ====================

private val LightColorScheme = lightColorScheme(
    primary = ElectricIndigo,
    onPrimary = Color.White,
    primaryContainer = ElectricIndigoLight.copy(alpha = 0.2f),
    onPrimaryContainer = ElectricIndigoDark,
    
    secondary = Teal200,
    onSecondary = Color.Black,
    secondaryContainer = Teal200.copy(alpha = 0.2f),
    onSecondaryContainer = Teal700,
    
    tertiary = WorkColor,
    onTertiary = Color.White,
    
    background = NeuWhite,
    onBackground = Color(0xFF1C1B1F),
    
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    
    error = Error,
    onError = Color.White,
    
    outline = Color(0xFF79747E),
    outlineVariant = Color(0xFFCAC4D0)
)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricIndigoLight,
    onPrimary = Color.Black,
    primaryContainer = ElectricIndigo.copy(alpha = 0.3f),
    onPrimaryContainer = ElectricIndigoLight,
    
    secondary = Teal200,
    onSecondary = Color.Black,
    secondaryContainer = Teal700.copy(alpha = 0.3f),
    onSecondaryContainer = Teal200,
    
    tertiary = WorkColor,
    onTertiary = Color.Black,
    
    background = TrueBlack,
    onBackground = Color(0xFFE6E1E5),
    
    surface = DarkSurface,
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCAC4D0),
    
    error = ErrorLight,
    onError = Color.Black,
    
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F)
)

// ==================== Session Colors ====================

object SessionColors {
    val work = WorkColor
    val shortBreak = ShortBreakColor
    val longBreak = LongBreakColor
    val idle = Color.Gray
    
    @Composable
    fun getSessionColor(sessionType: String): Color {
        return when (sessionType.uppercase()) {
            "WORK" -> work
            "SHORT_BREAK" -> shortBreak
            "LONG_BREAK" -> longBreak
            else -> idle
        }
    }
}

// ==================== Theme ====================

@Composable
fun DisciplinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Dynamic color disabled for consistent branding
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
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DisciplinTypography,
        content = content
    )
}




