package com.example.businify.domain.model

/**
 * Represents a complete business plan, including user inputs and AI-generated content.
 */
data class BusinessPlan(
    val planId: String = "",
    val userId: String = "",
    val idea: String = "",
    val capital: String = "", // e.g., "No capital", "<$100", "Mid", "High"
    val industry: String = "",
    val targetMarket: String = "",
    val style: String = "Formal", // "Casual" or "Formal"
    val platform: String = "App", // "App", "Site", "Shop", etc.
    val name: String = "",
    val vision: String = "",
    val mission: String = "",
    val mvp: String = "",
    val revenueModel: String = "",
    val costStructure: String = "",
    val monetizationStrategy: String = "",
    val goToMarketPlan: String = "",
    val suggestedTools: List<String> = emptyList(),
    val techStack: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    // Denormalized field for easy access on plan list screen.
    // Updated whenever a new feasibility analysis is run.
    val successScore: Int = 0
)
