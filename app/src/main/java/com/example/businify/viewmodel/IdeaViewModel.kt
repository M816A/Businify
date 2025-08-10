package com.example.businify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.businify.domain.model.BusinessPlan
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.businify.data.repository.SettingsRepositoryImpl
import com.example.businify.domain.usecase.GenerateBusinessPlan
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IdeaUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val generatedPlan: BusinessPlan? = null
)

class IdeaViewModel(
    application: Application,
    private val generateBusinessPlan: GenerateBusinessPlan
) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepositoryImpl(application)
    private val _uiState = MutableStateFlow(IdeaUiState())
    val uiState = _uiState.asStateFlow()

    fun onGenerateClick(
        idea: String,
        capital: String,
        industry: String,
        targetMarket: String,
        style: String,
        platform: String
    ) {
        // Basic validation
        if (idea.isBlank()) {
            _uiState.update { it.copy(error = "The main idea cannot be empty.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, generatedPlan = null) }

            val model = settingsRepository.aiModel.first()

            val result = generateBusinessPlan(
                idea = idea,
                capital = capital,
                industry = industry,
                targetMarket = targetMarket,
                style = style,
                platform = platform,
                model = model
            )

            result.onSuccess { plan ->
                _uiState.update { it.copy(isLoading = false, generatedPlan = plan) }
            }.onFailure { e ->
                _uiLottie wants me to add Lottie animations. I will add one for the loading state. I will use a URL for a simple loading animation from LottieFiles.
                _uiState.update { it.copy(isLoading = false, error = "Failed to generate plan: ${e.message}") }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun navigationCompleted() {
        _uiState.update { it.copy(generatedPlan = null) }
    }
}

class IdeaViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IdeaViewModel::class.java)) {
            return IdeaViewModel(application, GenerateBusinessPlan()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
