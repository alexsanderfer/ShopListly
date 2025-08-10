package io.alexsander.shoplistly.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

private const val DEEPSEEK_URL = "https://api.deepseek.com" // Verify correct endpoint

@Serializable
data class ChatMessage(val role: String, val content: String)

@Serializable
data class ChatCompletionRequest(
    val model: String = "deepseek-chat", // DeepSeek model name
    val messages: List<ChatMessage>,
    val temperature: Double = 0.5,
    val max_tokens: Int = 60,
    val n: Int = 1
)

@Serializable
data class ChoiceWrapper(val message: ChatMessage)

@Serializable
data class ChatCompletionResponse(
    val choices: List<ChoiceWrapper>
)

class DeepSeekRepository(
    private val apiKey: String
) {
    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchListNameSuggestions(existingNames: List<String>): List<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                append("Suggest 3 short and creative names for a new shopping list. ")
                if (existingNames.isNotEmpty()) {
                    append("Avoid names similar to: ${existingNames.joinToString(", ")}. ")
                }
                append("Return the response in JSON format {\"names\": [\"name1\",\"name2\",\"name3\"]} and nothing else.")
            }

            val requestBodyObj = ChatCompletionRequest(
                messages = listOf(ChatMessage("user", prompt)),
                temperature = 0.5,
                max_tokens = 100
            )

            val bodyString = json.encodeToString(ChatCompletionRequest.serializer(), requestBodyObj)
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = bodyString.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(DEEPSEEK_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .build()

            val response = client.newCall(request).execute()
            val respBody = response.body?.string().orEmpty()

            // Debug log (remove in production)
            android.util.Log.d("DeepSeekRepository", "raw response: $respBody")

            if (!response.isSuccessful) {
                android.util.Log.e("DeepSeekRepository", "DeepSeek error: ${response.code} / $respBody")
                return@withContext emptyList()
            }

            val completion = json.decodeFromString(ChatCompletionResponse.serializer(), respBody)
            val content = completion.choices.firstOrNull()?.message?.content.orEmpty()

            // Try to parse JSON { "names": [...] }
            return@withContext try {
                val parsed = Json.parseToJsonElement(content).jsonObject["names"]
                val list = parsed?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList()
                list.filter { it.isNotBlank() }.take(3)
            } catch (e: Exception) {
                // Fallback: split by commas
                android.util.Log.w("DeepSeekRepository", "fallback parsing, reason: ${e.message}")
                content
                    .split(",", "\n")
                    .map { it.trim().trim('"', '\'') }
                    .filter { it.isNotBlank() }
                    .take(3)
            }
        } catch (e: Exception) {
            android.util.Log.e("DeepSeekRepository", "exception fetching suggestions", e)
            emptyList()
        }
    }
}