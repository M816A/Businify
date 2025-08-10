package com.example.businify.data.openrouter

/**
 * A service to handle direct, low-level communication with the OpenRouter API.
 */
interface OpenRouterService {
    /**
     * Fetches a completion from a specified AI model.
     *
     * @param prompt The full prompt to send to the model.
     * @param model The identifier of the model to use (e.g., "openrouter/meta-llama-3-8b-instruct").
     * @return The raw string response from the AI.
     */
    suspend fun getCompletion(prompt: String, model: String): Result<String>
}
