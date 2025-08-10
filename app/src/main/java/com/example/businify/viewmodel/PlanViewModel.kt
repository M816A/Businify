package com.example.businify.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.businify.data.repository.PlanRepository
import com.example.businify.data.repository.PlanRepositoryImpl
import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult
import com.example.businify.domain.usecase.AnalyzeFeasibility
import android.content.Context
import android.os.Environment
import com.example.businify.domain.usecase.RefineBusinessPlan
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.property.TextAlignment
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ... (existing UiState data classes)
data class MyPlansUiState(
    val isLoading: Boolean = true,
    val plans: List<BusinessPlan> = emptyList(),
    val error: String? = null
)

data class PlanDetailUiState(
    val isLoading: Boolean = true,
    val plan: BusinessPlan? = null,
    val error: String? = null
)

data class FeasibilityUiState(
    val isLoading: Boolean = false,
    val result: FeasibilityResult? = null,
    val error: String? = null
)

data class RefineUiState(
    val isLoading: Boolean = false,
    val refinedPlan: BusinessPlan? = null,
    val error: String? = null
)

import com.example.businify.data.repository.SettingsRepositoryImpl

class PlanViewModel(
    application: Application,
    private val planRepository: PlanRepository,
    private val analyzeFeasibility: AnalyzeFeasibility,
    private val refineBusinessPlan: RefineBusinessPlan
) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepositoryImpl(application)
    private val _myPlansState = MutableStateFlow(MyPlansUiState())
    val myPlansState: StateFlow<MyPlansUiState> = _myPlansState.asStateFlow()

    private val _planDetailState = MutableStateFlow(PlanDetailUiState())
    val planDetailState: StateFlow<PlanDetailUiState> = _planDetailState.asStateFlow()

    private val _feasibilityState = MutableStateFlow(FeasibilityUiState())
    val feasibilityState: StateFlow<FeasibilityUiState> = _feasibilityState.asStateFlow()

    private val _refineState = MutableStateFlow(RefineUiState())
    val refineState: StateFlow<RefineUiState> = _refineState.asStateFlow()

    init {
        loadAllPlans()
    }

    private fun loadAllPlans() {
        viewModelScope.launch {
            planRepository.getAllPlans()
                .catch { e -> _myPlansState.update { it.copy(isLoading = false, error = e.message) } }
                .collect { plans -> _myPlansState.update { it.copy(isLoading = false, plans = plans) } }
        }
    }

    fun getPlanDetails(planId: String) {
        _planDetailState.update { it.copy(isLoading = true, error = null, plan = null) }
        viewModelScope.launch {
            try {
                val plan = planRepository.getPlan(planId)
                _planDetailState.update { it.copy(isLoading = false, plan = plan) }
            } catch (e: Exception) {
                _planDetailState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

import kotlinx.coroutines.flow.first

    fun runAnalysis() {
        val currentPlan = _planDetailState.value.plan ?: return
        viewModelScope.launch {
            _feasibilityState.update { it.copy(isLoading = true, error = null, result = null) }
            val model = settingsRepository.aiModel.first()
            val analysisResult = analyzeFeasibility(currentPlan, model)
            analysisResult.onSuccess { result ->
                _feasibilityState.update { it.copy(isLoading = false, result = result) }
                // Also refresh the main plan list to show the updated score
                loadAllPlans()
            }.onFailure { e ->
                _feasibilityState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            planRepository.deletePlan(planId)
        }
    }

    fun refinePlan(goal: String) {
        val currentPlan = _planDetailState.value.plan ?: return
        viewModelScope.launch {
            _refineState.update { it.copy(isLoading = true, error = null, refinedPlan = null) }
            val result = refineBusinessPlan(currentPlan, goal)
            result.onSuccess { newPlan ->
                _refineState.update { it.copy(isLoading = false, refinedPlan = newPlan) }
                // Also update the main detail view to show the new data
                _planDetailState.update { it.copy(plan = newPlan) }
            }.onFailure { e ->
                _refineState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun refinementCompleted() {
        _refineState.update { RefineUiState() }
    }

    fun exportPlanToPdf(plan: BusinessPlan): Result<String> {
        val context = getApplication<Application>().applicationContext
        return try {
            val fileName = "Businify-Plan-${plan.name.replace("[^a-zA-Z0-9.-]", "_")}.pdf"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            // Ensure the directory exists
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }
            val file = File(downloadsDir, fileName)

            val writer = PdfWriter(file)
            val pdf = PdfDocument(writer)
            val document = Document(pdf)

            // Add content to the PDF
            document.add(Paragraph(plan.name).setBold().setFontSize(24f).setTextAlignment(TextAlignment.CENTER))
            document.add(Paragraph("Generated by Businify").setItalic().setFontSize(10f).setTextAlignment(TextAlignment.CENTER))

            fun addSection(title: String, content: String) {
                if (content.isNotBlank()) {
                    document.add(Paragraph(title).setBold().setFontSize(16f).setMarginTop(20f))
                    document.add(Paragraph(content).setFontSize(12f))
                }
            }

            addSection("Core Idea", plan.idea)
            addSection("Vision", plan.vision)
            addSection("Mission", plan.mission)
            addSection("MVP", plan.mvp)
            addSection("Revenue Model", plan.revenueModel)
            addSection("Cost Structure", plan.costStructure)
            addSection("Monetization Strategy", plan.monetizationStrategy)
            addSection("Go-to-Market Plan", plan.goToMarketPlan)

            document.close()
            Result.success("Saved to Downloads/$fileName")
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}

class PlanViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlanViewModel::class.java)) {
            return PlanViewModel(PlanRepositoryImpl(), AnalyzeFeasibility(), RefineBusinessPlan()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
