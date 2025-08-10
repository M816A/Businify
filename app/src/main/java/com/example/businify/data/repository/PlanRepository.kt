package com.example.businify.data.repository

import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult
import kotlinx.coroutines.flow.Flow

/**
 * A repository that abstracts data operations for business plans and their feasibility results.
 * This acts as the single source of truth for plan-related data for the domain layer.
 */
interface PlanRepository {
    /**
     * Saves a business plan to the data source.
     * @return The saved business plan, which may include a newly generated ID.
     */
    suspend fun savePlan(plan: BusinessPlan): BusinessPlan

    /**
     * Retrieves a specific business plan by its ID.
     */
    suspend fun getPlan(planId: String): BusinessPlan?

    /**
     * Gets a real-time stream of all business plans for the current user.
     */
    fun getAllPlans(): Flow<List<BusinessPlan>>

    /**
     * Deletes a specific business plan.
     */
    suspend fun deletePlan(planId: String)

    /**
     * Saves the feasibility analysis result for a plan.
     */
    suspend fun saveFeasibilityResult(result: FeasibilityResult)

    /**
     * Retrieves the feasibility analysis result for a plan.
     */
    suspend fun getFeasibilityResult(planId: String): FeasibilityResult?
}
