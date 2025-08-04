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

private const val OPENAI_URL = "https://api.openai.com/v1/chat/completions"

@Serializable
data class ChatMessage(val role: String, val content: String)

@Serializable
data class ChatCompletionRequest(
    val model: String,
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

class ChatGptRepository(
    private val apiKey: String
) {
    private val client = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchListNameSuggestions(existingNames: List<String>): List<String> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildString {
                append("Sugira 3 nomes curtos e criativos para uma nova lista de compras. ")
                if (existingNames.isNotEmpty()) {
                    append("Evite nomes parecidos com: ${existingNames.joinToString(", ")}. ")
                }
                append("Retorne a resposta em JSON no formato {\"names\": [\"nome1\",\"nome2\",\"nome3\"]} e nada mais.")
            }

            val requestBodyObj = ChatCompletionRequest(
                model = "gpt-3.5-turbo",
                messages = listOf(ChatMessage("user", prompt)),
                temperature = 0.5,
                max_tokens = 100
            )

            val bodyString = json.encodeToString(ChatCompletionRequest.serializer(), requestBodyObj)
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = bodyString.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(OPENAI_URL)
                .post(requestBody)
                .addHeader("Authorization", "Bearer $apiKey")
                .build()

            val response = client.newCall(request).execute()
            val respBody = response.body?.string().orEmpty()

            // log bruto para debug (remova em produção)
            android.util.Log.d("ChatGptRepository", "raw response: $respBody")

            if (!response.isSuccessful) {
                android.util.Log.e("ChatGptRepository", "OpenAI error: ${response.code} / $respBody")
                return@withContext emptyList()
            }

            val completion = json.decodeFromString(ChatCompletionResponse.serializer(), respBody)
            val content = completion.choices.firstOrNull()?.message?.content.orEmpty()

            // Tenta desserializar JSON { "names": [...] }
            return@withContext try {
                val parsed = Json.parseToJsonElement(content).jsonObject["names"]
                val list = parsed?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull } ?: emptyList()
                list.filter { it.isNotBlank() }.take(3)
            } catch (e: Exception) {
                // fallback: quebra por vírgula
                android.util.Log.w("ChatGptRepository", "fallback parsing, reason: ${e.message}")
                content
                    .split(",", "\n")
                    .map { it.trim().trim('"', '\'') }
                    .filter { it.isNotBlank() }
                    .take(3)
            }
        } catch (e: Exception) {
            android.util.Log.e("ChatGptRepository", "exception fetching suggestions", e)
            emptyList()
        }
    }

}
