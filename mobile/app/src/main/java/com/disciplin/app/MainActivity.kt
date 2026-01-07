package com.disciplin.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.rememberNavController
import com.disciplin.app.data.CrashRecoveryManager
import com.disciplin.app.data.PermissionHealthManager
import com.disciplin.app.ui.navigation.DisciplineNavHost
import com.disciplin.app.ui.navigation.Routes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * MainActivity - Single Activity Architecture
 * Hosts the entire app through Jetpack Compose Navigation
 */
class MainActivity : ComponentActivity() {
    
    private lateinit var crashRecoveryManager: CrashRecoveryManager
    private lateinit var permissionHealthManager: PermissionHealthManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize managers
        crashRecoveryManager = CrashRecoveryManager(this)
        permissionHealthManager = PermissionHealthManager(this)
        
        // Determine start destination
        val startDestination = determineStartDestination()
        
        setContent {
            DisciplineTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    DisciplineNavHost(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
    
    private fun determineStartDestination(): String {
        // Check for active session recovery
        val hasActiveSession = runBlocking {
            crashRecoveryManager.sessionState.first().isActive
        }
        
        if (hasActiveSession) {
            return Routes.TIMER_LIVE
        }
        
        // Check if onboarding completed
        val prefs = getSharedPreferences("discipline_prefs", MODE_PRIVATE)
        val onboardingComplete = prefs.getBoolean("onboarding_complete", false)
        
        return if (onboardingComplete) {
            Routes.HOME
        } else {
            Routes.ONBOARDING
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Update crash recovery heartbeat
        crashRecoveryManager.updateHeartbeat()
    }
    
    override fun onPause() {
        super.onPause()
        // Save state on pause
        crashRecoveryManager.updateHeartbeat()
    }
}

/**
 * Discipline App Theme
 * Material 3 Dark Theme with custom colors
 */
@Composable
fun DisciplineTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF6366F1),           // Indigo
            onPrimary = Color.White,
            primaryContainer = Color(0xFF312E81),
            onPrimaryContainer = Color(0xFFC7D2FE),
            secondary = Color(0xFF22D3EE),          // Cyan
            onSecondary = Color.Black,
            secondaryContainer = Color(0xFF164E63),
            onSecondaryContainer = Color(0xFFCFFAFE),
            tertiary = Color(0xFF10B981),           // Emerald
            onTertiary = Color.Black,
            tertiaryContainer = Color(0xFF064E3B),
            onTertiaryContainer = Color(0xFFD1FAE5),
            error = Color(0xFFEF4444),
            onError = Color.White,
            errorContainer = Color(0xFF7F1D1D),
            onErrorContainer = Color(0xFFFECACA),
            background = Color(0xFF0F0F23),
            onBackground = Color.White,
            surface = Color(0xFF1A1A2E),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF2D2D44),
            onSurfaceVariant = Color(0xFFA1A1AA),
            outline = Color(0xFF3F3F5C)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF4F46E5),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0E7FF),
            onPrimaryContainer = Color(0xFF1E1B4B),
            secondary = Color(0xFF0891B2),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFCFFAFE),
            onSecondaryContainer = Color(0xFF164E63),
            tertiary = Color(0xFF059669),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFD1FAE5),
            onTertiaryContainer = Color(0xFF064E3B),
            error = Color(0xFFDC2626),
            background = Color(0xFFFAFAFA),
            onBackground = Color(0xFF1F2937),
            surface = Color.White,
            onSurface = Color(0xFF1F2937),
            surfaceVariant = Color(0xFFF3F4F6),
            onSurfaceVariant = Color(0xFF4B5563)
        )
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}

