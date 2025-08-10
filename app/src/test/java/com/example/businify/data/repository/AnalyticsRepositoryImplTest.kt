package com.example.businify.data.repository

import com.example.businify.domain.model.BusinessPlan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class AnalyticsRepositoryImplTest {

    private lateinit var mockPlanRepository: PlanRepository
    private lateinit var analyticsRepository: AnalyticsRepository

    private val testPlans = listOf(
        BusinessPlan(planId = "1", successScore = 80, industry = "Tech", createdAt = 1000),
        BusinessPlan(planId = "2", successScore = 60, industry = "Health", createdAt = 2000),
        BusinessPlan(planId = "3", successScore = 95, industry = "Tech", createdAt = 3000),
        BusinessPlan(planId = "4", successScore = 0, industry = "Retail", createdAt = 4000),
        BusinessPlan(planId = "5", successScore = 70, industry = "Tech", createdAt = 5000)
    )

    @Before
    fun setUp() {
        mockPlanRepository = mock()
        // Use doReturn().whenever() for suspending functions if needed,
        // but getAllPlans is a regular function returning a Flow.
        whenever(mockPlanRepository.getAllPlans()).thenReturn(flowOf(testPlans))
        analyticsRepository = AnalyticsRepositoryImpl(mockPlanRepository)
    }

    @Test
    fun `getAverageFeasibilityScore calculates average correctly`() = runTest {
        val averageScore = analyticsRepository.getAverageFeasibilityScore().first()
        // (80 + 60 + 95 + 0 + 70) / 5 = 61.0
        assertEquals(61.0f, averageScore)
    }

    @Test
    fun `getTopScoredPlans returns correct plans in descending order`() = runTest {
        val topPlans = analyticsRepository.getTopScoredPlans(3).first()
        assertEquals(3, topPlans.size)
        assertEquals("3", topPlans[0].planId) // Score 95
        assertEquals("1", topPlans[1].planId) // Score 80
        assertEquals("5", topPlans[2].planId) // Score 70
    }

    @Test
    fun `getMostCommonIndustries returns correct industries and counts`() = runTest {
        val commonIndustries = analyticsRepository.getMostCommonIndustries(2).first()
        assertEquals(2, commonIndustries.size)
        assertEquals("Tech", commonIndustries[0]) // Count 3
        assertEquals("Health", commonIndustries[1]) // Count 1
    }
}
