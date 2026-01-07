package com.disciplin.app.di

import android.content.Context
import com.disciplin.app.ui.timer.TimerViewModel
import com.disciplin.app.ui.blocking.BlockingViewModel
import com.disciplin.app.ui.insights.InsightsViewModel
import com.disciplin.app.ui.multiplayer.MultiplayerViewModel
import com.disciplin.app.ui.settings.SettingsViewModel
import com.disciplin.app.ui.home.HomeViewModel

/**
 * ViewModelFactory - Simple factory for creating ViewModels with Context
 * 
 * This is a simple DI solution. For production, consider using Hilt or Koin.
 */
object ViewModelFactory {
    
    private var applicationContext: Context? = null
    
    fun init(context: Context) {
        applicationContext = context.applicationContext
    }
    
    private fun requireContext(): Context {
        return applicationContext 
            ?: throw IllegalStateException("ViewModelFactory not initialized. Call init(context) first.")
    }
    
    fun createTimerViewModel(): TimerViewModel {
        return TimerViewModel(requireContext())
    }
    
    fun createBlockingViewModel(): BlockingViewModel {
        return BlockingViewModel(requireContext())
    }
    
    fun createInsightsViewModel(): InsightsViewModel {
        return InsightsViewModel(requireContext())
    }
    
    fun createMultiplayerViewModel(): MultiplayerViewModel {
        return MultiplayerViewModel(requireContext())
    }
    
    fun createSettingsViewModel(): SettingsViewModel {
        return SettingsViewModel(requireContext())
    }
    
    fun createHomeViewModel(): HomeViewModel {
        return HomeViewModel(requireContext())
    }
}

/**
 * Composable helper to get ViewModels
 * Usage: val viewModel = rememberViewModel { ViewModelFactory.createTimerViewModel() }
 */
@androidx.compose.runtime.Composable
fun <T> rememberViewModel(factory: () -> T): T {
    return androidx.compose.runtime.remember { factory() }
}

