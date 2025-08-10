package com.example.businify.data.repository

import com.example.businify.data.openrouter.OpenRouterService
import com.example.businify.data.openrouter.OpenRouterServiceImpl
import com.example.businify.domain.model.BusinessPlan
import com.example.businify.domain.model.FeasibilityResult
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class AiRepositoryImpl(
    private val openRouterService: OpenRouterService = OpenRouterServiceImpl(),
    private val jsonParser: Json = Json { ignoreUnknownKeys = true; isLenient = true }
) : AiRepository {

    override suspend fun generateBusinessPlan(
        idea: String, capital: String, industry: String, targetMarket: String, style: String, platform: String, model: String
    ): Result<BusinessPlan> {
        val prompt = """
            You are a world-class business consultant AI. A user wants to turn an idea into a business plan.
            Generate a complete business plan based on the following details.

            User Idea: "$idea"
            Capital Level: "$capital"
            Industry: "$industry"
            Target Market: "$targetMarket"
            Preferred Style: "$style"
            Preferred Platform: "$platform"

            Please respond with ONLY a valid, minified JSON object. Do not include any text, explanation, or markdown before or after the JSON.
            The JSON object should have the following structure and data types:
            {
              "name": "string",
              "vision": "string",
              "mission": "string",
              "mvp": "string",
              "revenueModel": "string",
              "costStructure": "string",
              "monetizationStrategy": "string",
              "goToMarketPlan": "string",
              "suggestedTools": ["string", "string"],
              "techStack": ["string", "string"]
            }
        """.trimIndent()

        return openRouterService.getCompletion(prompt, model).mapCatching { jsonString ->
            // The AI might still include markdown ticks, so we clean the string first.
            val cleanedJson = jsonString.removeSurrounding("```json\n", "\n```").trim()
            jsonParser.decodeFromString<BusinessPlan>(cleanedJson)
        }
    }

    override suspend fun analyzeFeasibility(plan: BusinessPlan, model: String): Result<FeasibilityResult> {
        val prompt = """
            You are a venture capital analyst AI. You are analyzing the feasibility of a business plan.
            Here is the plan:
            Name: "${plan.name}"
            Idea: "${plan.idea}"
            Capital: "${plan.capital}"
            Industry: "${plan.industry}"

            Please analyze the plan and respond with ONLY a valid, minified JSON object.
            The JSON object should have the following structure and data types:
            {
              "successScore": integer,
              "feasibilityFactors": {
                "Demand": "string",
                "Competition": "string",
                "Budget Fit": "string",
                "Timing": "string"
              },
              "suggestions": ["string", "string", "string"]
            }
        """.trimIndent()

        return openRouterService.getCompletion(prompt, model).mapCatching { jsonString ->
            val cleanedJson = jsonString.removeSurrounding("```json\n", "\n```").trim()
            jsonParser.decodeFromString<FeasibilityResult>(cleanedJson)
        }
    }

    override suspend fun refineBusinessPlan(plan: BusinessPlan, refinementGoal: String, model: String): Result<BusinessPlan> {
        val originalPlanJson = jsonParser.encodeToString(BusinessPlan.serializer(), plan)

        val prompt = """
            You are a world-class business strategist AI. You are refining an existing business plan based on a specific goal.

            The user's goal is: "$refinementGoal"

            Here is the original business plan in JSON format:
            $originalPlanJson

            Please generate a new, improved business plan as a valid, minified JSON object. The new plan should reflect the user's goal.
            The JSON object must have the exact same structure as the original plan:
            {
              "name": "string",
              "vision": "string",
              "mission": "string",
              "mvp": "string",
              "revenueModel": "string",
              "costStructure": "string",
              "monetizationStrategy": "string",
              "goToMarketPlan": "string",
              "suggestedTools": ["string", "string"],
              "techStack": ["string", "string"]
            }
            Respond with ONLY the JSON object.
        """.trimIndent()

        return openRouterService.getCompletion(prompt, model).mapCatching { jsonString ->
            val cleanedJson = jsonString.removeSurrounding("```json\n", "\n```").trim()
            jsonParser.decodeFromString<BusinessPlan>(cleanedJson)
        }
    }
}
