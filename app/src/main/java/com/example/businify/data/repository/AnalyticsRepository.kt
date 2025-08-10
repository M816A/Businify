package com.example.businify.data.repository

import com.example.businify.domain.model.BusinessPlan
import kotlinx.coroutines.flow.Flow

/**
 * Represents a single data point for charting plan creation over time.
 */
data class PlanCreationDataPoint(val timestamp: Long, val count: Int)

/**
 * A repository that abstracts data operations for the analytics dashboard.
 */
interface AnalyticsRepository {
    /**
     * Retrieves the average feasibility score across all user's plans.
     */
    fun getAverageFeasibilityScore(): Flow<Float>

    /**
     * Retrieves the top N plans with the highest feasibility scores.
     */
    fun getTopScoredPlans(limit: Int): Flow<List<BusinessPlan>>

    /**
     * Retrieves the most common industries the user has generated plans for.
     */
    fun getMostCommonIndustries(limit: Int): Flow<List<String>>

    /**
     * Retrieves a time-series of plan creation counts.
     */
    fun getPlanCreationTrend(): Flow<List<PlanCreationDataPoint>>

    /**
     * Logs a custom analytics event.
     */
    suspend fun logEvent(eventName: String, params: Map<String, String>)
}
