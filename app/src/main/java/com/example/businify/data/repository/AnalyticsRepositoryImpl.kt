package com.example.businify.data.repository

import com.example.businify.domain.model.BusinessPlan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

class AnalyticsRepositoryImpl(
    private val planRepository: PlanRepository
) : AnalyticsRepository {

    private val allPlansFlow: Flow<List<BusinessPlan>> = planRepository.getAllPlans()

    override fun getAverageFeasibilityScore(): Flow<Float> {
        return allPlansFlow.map { plans ->
            if (plans.isEmpty() || plans.all { it.successScore == 0 }) {
                0f
            } else {
                plans.map { it.successScore }.average().toFloat()
            }
        }
    }

    override fun getTopScoredPlans(limit: Int): Flow<List<BusinessPlan>> {
        return allPlansFlow.map { plans ->
            plans.filter { it.successScore > 0 }
                 .sortedByDescending { it.successScore }
                 .take(limit)
        }
    }

    override fun getMostCommonIndustries(limit: Int): Flow<List<String>> {
        return allPlansFlow.map { plans ->
            if (plans.isEmpty()) return@map emptyList()

            plans.map { it.industry }
                .filter { it.isNotBlank() }
                .groupingBy { it.trim().replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(limit)
                .map { it.key }
        }
    }

    override fun getPlanCreationTrend(): Flow<List<PlanCreationDataPoint>> {
        return allPlansFlow.map { plans ->
            if (plans.isEmpty()) return@map emptyList()

            plans.sortedBy { it.createdAt }
                .groupBy {
                    // Group by day
                    val dayInMillis = TimeUnit.DAYS.toMillis(1)
                    val roundedTimestamp = (it.createdAt / dayInMillis) * dayInMillis
                    roundedTimestamp
                }
                .map { (dayTimestamp, plansOnDay) ->
                    PlanCreationDataPoint(dayTimestamp, plansOnDay.size)
                }
                .sortedBy { it.timestamp }
        }
    }

    override suspend fun logEvent(eventName: String, params: Map<String, String>) {
        // This is where you would integrate with a service like Firebase Analytics.
        // For this project, it's a no-op.
    }
}
