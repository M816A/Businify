package com.example.businify.data.repository

import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult

/**
 * A repository that abstracts all interactions with the AI service (OpenRouter).
 */
interface AiRepository {
    /**
     * Sends a structured prompt to the AI to generate a full business plan.
     */
    suspend fun generateBusinessPlan(
        idea: String,
        capital: String,
        industry: String,
        targetMarket: String,
        style: String,
        platform: String,
        model: String
    ): Result<BusinessPlan>

    /**
     * Sends a business plan to the AI for a feasibility analysis.
     */
    suspend fun analyzeFeasibility(plan: BusinessPlan, model: String): Result<FeasibilityResult>

    /**
     * Sends a business plan back to the AI for refinement based on a specific goal.
     */
    suspend fun refineBusinessPlan(plan: BusinessPlan, refinementGoal: String, model: String): Result<BusinessPlan>
}
