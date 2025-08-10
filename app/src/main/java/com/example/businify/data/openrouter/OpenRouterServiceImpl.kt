package com.example.businify.data.openrouter

import com.example.businify.BuildConfig
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// Data classes for serialization/deserialization of the OpenRouter API
@Serializable
data class ChatRequest(
    val model: String,
    val messages: List<Message>,
    // Request JSON output format from compatible models
    val response_format: ResponseFormat? = ResponseFormat(type = "json_object")
)

@Serializable
data class ResponseFormat(
    val type: String
)

@Serializable
data class Message(
    val role: String,
    val content: String
)

@Serializable
data class ChatResponse(
    val choices: List<Choice>
)

@Serializable
data class Choice(
    val message: Message
)

class OpenRouterServiceImpl : OpenRouterService {

    private val client = HttpClient(OkHttp) {
        // For robust JSON parsing
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        // For debugging network requests
        install(Logging) {
            level = LogLevel.BODY
        }
    }

    override suspend fun getCompletion(prompt: String, model: String): Result<String> {
        // Check if the API key is a placeholder, and if so, return a failure.
        // This prevents the app from making a network call with a fake key.
        if (BuildConfig.OPENROUTER_API_KEY.isBlank() || BuildConfig.OPENROUTER_API_KEY.contains("PASTE_YOUR_KEY_HERE")) {
            return Result.failure(Exception("OpenRouter API key not configured. Please add it to your local.properties file."))
        }

        return try {
            val response: ChatResponse = client.post("https://openrouter.ai/api/v1/chat/completions") {
                header("Authorization", "Bearer ${BuildConfig.OPENROUTER_API_KEY}")
                // OpenRouter requires these headers for identification.
                header("HTTP-Referer", "https://businify.app") // Placeholder value
                header("X-Title", "Businify") // Placeholder value
                contentType(ContentType.Application.Json)
                setBody(
                    ChatRequest(
                        model = model,
                        messages = listOf(Message(role = "user", content = prompt))
                    )
                )
            }.body()

            val content = response.choices.firstOrNull()?.message?.content
            if (content != null) {
                Result.success(content)
            } else {
                Result.failure(Exception("AI response was empty."))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
