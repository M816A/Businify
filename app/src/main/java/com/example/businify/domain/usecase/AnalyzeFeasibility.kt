package com.example.businify.domain.usecase

import com.example.businify.data.repository.AiRepository
import com.example.businify.data.repository.AiRepositoryImpl
import com.example.businify.data.repository.PlanRepository
import com.example.businify.data.repository.PlanRepositoryImpl
import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult

class AnalyzeFeasibility(
    private val aiRepository: AiRepository = AiRepositoryImpl(),
    private val planRepository: PlanRepository = PlanRepositoryImpl()
) {
    /**
     * Executes the use case.
     * 1. Gets the feasibility analysis from the AI for a given plan.
     * 2. If successful, it saves the result to the database.
     *    - The repository layer handles both saving the result to /feasibility and
     *      updating the denormalized successScore on the plan object itself.
     * @param plan The business plan to be analyzed.
     * @return A Result containing the FeasibilityResult on success, or an exception on failure.
     */
    suspend operator fun invoke(plan: BusinessPlan, model: String): Result<FeasibilityResult> {
        val analysisResult = aiRepository.analyzeFeasibility(plan, model)

        return analysisResult.map { result ->
            // The AI doesn't know the planId, so we add it here before saving.
            val resultWithPlanId = result.copy(planId = plan.planId)
            planRepository.saveFeasibilityResult(resultWithPlanId)
            resultWithPlanId
        }
    }
}
