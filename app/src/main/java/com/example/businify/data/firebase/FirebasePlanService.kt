package com.example.businify.data.firebase

import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult
import kotlinx.coroutines.flow.Flow

/**
 * A service that handles all interactions with the Firebase Realtime Database for storing and
 * retrieving plans and feasibility results.
 */
interface FirebasePlanService {
    /**
     * Saves a business plan to the database under a specific user's node.
     */
    suspend fun savePlan(userId: String, plan: BusinessPlan): Result<Unit>

    /**
     * Retrieves a single business plan from the database.
     */
    suspend fun getPlan(userId: String, planId: String): Result<BusinessPlan?>

    /**
     * Retrieves all business plans for a user as a real-time stream.
     */
    fun getAllPlans(userId: String): Flow<Result<List<BusinessPlan>>>

    /**
     * Deletes a business plan from the database.
     */
    suspend fun deletePlan(userId: String, planId: String): Result<Unit>

    /**
     * Saves a feasibility result to the database under the user's node.
     */
    suspend fun saveFeasibilityResult(userId: String, result: FeasibilityResult): Result<Unit>

    /**
     * Retrieves a feasibility result from the database.
     */
    suspend fun getFeasibilityResult(userId: String, planId: String): Result<FeasibilityResult?>
}
