package com.example.businify.domain.usecase

import com.example.businify.data.repository.AiRepository
import com.example.businify.data.repository.AiRepositoryImpl
import com.example.businify.data.repository.PlanRepository
import com.example.businify.data.repository.PlanRepositoryImpl
import com.example.businify.domain.model.BusinessPlan

/**
 * A use case that encapsulates the logic for generating a business plan.
 * It coordinates between the AI repository and the plan storage repository.
 */
class GenerateBusinessPlan(
    // In a real app with DI, these would be injected interfaces.
    private val aiRepository: AiRepository = AiRepositoryImpl(),
    private val planRepository: PlanRepository = PlanRepositoryImpl()
) {
    /**
     * Executes the use case.
     * 1. Generates the core business plan content from the AI.
     * 2. If successful, enriches the AI response with the original user inputs.
     * 3. Saves the final, complete plan to the user's account.
     * 4. Returns the complete plan, which now includes a unique planId.
     */
    suspend operator fun invoke(
        idea: String,
        capital: String,
        industry: String,
        targetMarket: String,
        style: String,
        platform: String,
        model: String
    ): Result<BusinessPlan> {
        // Generate the core content from the AI.
        val generationResult = aiRepository.generateBusinessPlan(
            idea, capital, industry, targetMarket, style, platform, model
        )

        // Chain the saving operation if the generation was successful.
        return generationResult.map { generatedPlan ->
            // The AI only returns the core fields. We need to add the user's original input
            // and other metadata to the object before saving.
            val completePlan = generatedPlan.copy(
                idea = idea,
                capital = capital,
                industry = industry,
                targetMarket = targetMarket,
                style = style,
                platform = platform
            )

            // Save the plan. The repository will handle adding the userId and planId,
            // and will return the final object.
            planRepository.savePlan(completePlan)
        }
    }
}
