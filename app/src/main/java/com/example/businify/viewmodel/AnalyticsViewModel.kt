package com.example.businify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.businify.data.repository.*
import com.example.businify.domain.model.BusinessPlan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val averageScore: Float = 0f,
    val topPlans: List<BusinessPlan> = emptyList(),
    val commonIndustries: List<String> = emptyList(),
    val planTrend: List<PlanCreationDataPoint> = emptyList()
)

class AnalyticsViewModel(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Combine all the data flows from the repository into a single UI state flow.
            // This is very efficient as it only triggers a UI update when any of the
            // underlying data streams change.
            combine(
                analyticsRepository.getAverageFeasibilityScore(),
                analyticsRepository.getTopScoredPlans(3),
                analyticsRepository.getMostCommonIndustries(3),
                analyticsRepository.getPlanCreationTrend()
            ) { avgScore, topPlans, industries, trend ->
                AnalyticsUiState(
                    isLoading = false,
                    averageScore = avgScore,
                    topPlans = topPlans,
                    commonIndustries = industries,
                    planTrend = trend
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}

class AnalyticsViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnalyticsViewModel::class.java)) {
            // Manual dependency injection for the factory.
            // In a real app, this would be handled by a DI framework like Hilt.
            val planRepository = PlanRepositoryImpl()
            val analyticsRepository = AnalyticsRepositoryImpl(planRepository)
            return AnalyticsViewModel(analyticsRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
