package com.example.smart_expense_tracker.network

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeepSeekApiService {
    private val client = OkHttpClient()

    companion object {
        private const val DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions"
        private const val API_KEY = "sk-975e9f73d45e495ab27e42f2209f9dee" // Replace with your actual API Key
    }

    private fun buildChatRequestBody(prompt: String, maxTokens: Int): String {
        val messages = JSONArray().apply {
            put(JSONObject().apply {
                put("role", "user")
                put("content", prompt)
            })
        }

        return JSONObject().apply {
            put("model", "deepseek-coder") // Use the new model
            put("messages", messages)
            put("temperature", 0.7)
            put("max_tokens", maxTokens)
        }.toString()
    }

    private suspend fun makeApiCall(prompt: String, maxTokens: Int): Result<String> = withContext(Dispatchers.IO) {
        try {
            val bodyJson = buildChatRequestBody(prompt, maxTokens)
            val requestBody = bodyJson.toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                .url(DEEPSEEK_API_URL)
                .addHeader("Authorization", "Bearer $API_KEY")
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    if (!responseBody.isNullOrEmpty()) {
                        val jsonResponse = JSONObject(responseBody)
                        val content = jsonResponse.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                        Result.success(content)
                    } else {
                        Result.failure(Exception("Empty response body"))
                    }
                } else {
                    Result.failure(Exception("API call failed with code: ${response.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun analyzeExpenses(prompt: String): Result<String> {
        return makeApiCall(prompt, 1000)
    }

    suspend fun getSpendingInsights(prompt: String): Result<String> {
        return makeApiCall(prompt, 200)
    }
}
