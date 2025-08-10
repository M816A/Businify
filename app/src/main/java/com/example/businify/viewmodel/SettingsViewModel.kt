package com.example.businify.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.businify.data.firebase.FirebaseAuthService
import com.example.businify.data.firebase.FirebaseAuthServiceImpl
import com.example.businify.data.repository.SettingsRepository
import com.example.businify.data.repository.SettingsRepositoryImpl
import com.example.businify.data.repository.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    application: Application,
    private val settingsRepository: SettingsRepository,
    private val authService: FirebaseAuthService
) : AndroidViewModel(application) {

    /**
     * Exposes the current theme mode as a StateFlow, which is ideal for Compose UI observation.
     * `stateIn` converts the cold Flow from the repository into a hot StateFlow.
     */
    val themeMode = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val aiModel = settingsRepository.aiModel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "openrouter/meta-llama-3-8b-instruct")

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setAiModel(model: String) {
        viewModelScope.launch {
            settingsRepository.setAiModel(model)
        }
    }

    /**
     * Signs out the current user.
     */
    fun signOut() {
        viewModelScope.launch {
            authService.signOut()
        }
    }
}

/**
 * A factory to manually construct the SettingsViewModel with its dependencies.
 * This is necessary because the ViewModel has constructor arguments (Application, repositories).
 */
class SettingsViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            // In a real app, these dependencies would be provided by a DI framework.
            val settingsRepo = SettingsRepositoryImpl(application.applicationContext)
            val authService = FirebaseAuthServiceImpl()
            return SettingsViewModel(application, settingsRepo, authService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
