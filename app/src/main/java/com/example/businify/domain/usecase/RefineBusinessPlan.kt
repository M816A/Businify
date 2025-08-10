package com.example.businify.domain.usecase

import com.example.businify.data.repository.AiRepository
import com.example.businify.data.repository.AiRepositoryImpl
import com.example.businify.data.repository.PlanRepository
import com.example.businify.data.repository.PlanRepositoryImpl
import com.example.businify.domain.model.BusinessPlan

class RefineBusinessPlan(
    private val aiRepository: AiRepository = AiRepositoryImpl(),
    private val planRepository: PlanRepository = PlanRepositoryImpl()
) {
    /**
     * Executes the use case to refine a business plan.
     * @param plan The original business plan.
     * @param goal The user's goal for the refinement (e.g., "Reduce cost").
     * @return A Result containing the new, refined business plan.
     */
    suspend operator fun invoke(plan: BusinessPlan, goal: String, model: String): Result<BusinessPlan> {
        val result = aiRepository.refineBusinessPlan(plan, goal, model)

        return result.map { refinedPlan ->
            // The AI generates the core content. We must preserve the original metadata.
            val finalPlan = refinedPlan.copy(
                planId = plan.planId, // IMPORTANT: Keep the same ID to overwrite
                userId = plan.userId,
                createdAt = plan.createdAt,
                // Also preserve the user's original inputs
                idea = plan.idea,
                capital = plan.capital,
                industry = plan.industry,
                targetMarket = plan.targetMarket,
                style = plan.style,
                platform = plan.platform,
                // Carry over the latest success score until a new analysis is run
                successScore = plan.successScore
            )

            // Save the refined plan, which overwrites the old one due to the same planId.
            planRepository.savePlan(finalPlan)

            finalPlan
        }
    }
}
