package com.example.businify.domain.model

/**
 * Represents the AI-generated feasibility analysis for a given business plan.
 */
data class FeasibilityResult(
    val planId: String = "",
    val successScore: Int = 0,
    // Using a map for flexibility, e.g., "Demand" to "High", "Competition" to "Medium"
    val feasibilityFactors: Map<String, String> = emptyMap(),
    val suggestions: List<String> = emptyList(),
    val analyzedAt: Long = System.currentTimeMillis()
)
