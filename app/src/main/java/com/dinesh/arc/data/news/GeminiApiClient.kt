package com.dinesh.arc.data.news

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.regex.Pattern

/** The news summary text and the web pages Gemini grounded it on. */
data class BriefingResponse(
    val text: String = "",
    val sources: List<String> = emptyList()
)

/** Calls Gemini with Google Search grounding, using the person's own API key. Ported from Pulse. */
class GeminiApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    companion object {
        private val URL_PATTERN = Pattern.compile("https?://[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(?:/[^\\s)\\]]*)?")
    }

    suspend fun search(apiKey: String, model: String, prompt: String): Result<BriefingResponse> = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Gemini API key is not configured. Please set it in Settings."))
        }
        if (prompt.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Prompt cannot be empty."))
        }

        val selectedModel = model.trim().ifBlank { "gemini-2.5-flash" }

        val requestJson = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt.trim())))
                )
            )
            .put("tools", JSONArray().put(JSONObject().put("google_search", JSONObject())))
            .toString()

        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$selectedModel:generateContent")
            .header("Content-Type", "application/json")
            .header("x-goog-api-key", trimmedKey)
            .header("User-Agent", "Arc/2.0 (Android)")
            .post(requestJson.toRequestBody(jsonMediaType))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""

                if (!response.isSuccessful) {
                    val serverMessage = try {
                        JSONObject(responseBody).optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                    } catch (e: Exception) {
                        null
                    }

                    val errorMsg = when (response.code) {
                        400 -> serverMessage ?: "Bad Request (400): Invalid API key, model name ($selectedModel), or parameters."
                        401, 403 -> serverMessage ?: "Unauthorized (403): Invalid Gemini API key. Please check your key in Settings."
                        404 -> serverMessage ?: "Model Not Found (404): The model '$selectedModel' was not found. Please verify the model name in Settings."
                        429 -> serverMessage ?: "Quota Exceeded (429): Rate limit or quota reached for Gemini API. Please wait a moment."
                        500, 503 -> serverMessage ?: "Gemini Server Error (${response.code}): Google Generative AI is currently unavailable. Please retry shortly."
                        else -> serverMessage ?: "Gemini API error (${response.code}): ${responseBody.ifBlank { response.message }}"
                    }
                    return@withContext Result.failure(IOException(errorMsg))
                }

                if (responseBody.isBlank()) {
                    return@withContext Result.failure(IOException("Empty response received from Gemini API."))
                }

                try {
                    Result.success(parseGeminiResponse(responseBody))
                } catch (e: Exception) {
                    Result.success(BriefingResponse(text = responseBody, sources = emptyList()))
                }
            }
        } catch (e: IOException) {
            Result.failure(IOException("Network error: Unable to reach Gemini API (${e.localizedMessage ?: "No connection"}).", e))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseGeminiResponse(responseBody: String): BriefingResponse {
        val root = JSONObject(responseBody)
        val candidates = root.optJSONArray("candidates") ?: return BriefingResponse(text = responseBody)
        if (candidates.length() == 0) return BriefingResponse(text = "No content generated.")

        val firstCandidate = candidates.getJSONObject(0)
        val parts = firstCandidate.optJSONObject("content")?.optJSONArray("parts")

        val textBuilder = StringBuilder()
        if (parts != null) {
            for (i in 0 until parts.length()) {
                val txt = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (txt.isNotBlank()) {
                    if (textBuilder.isNotEmpty()) textBuilder.append("\n\n")
                    textBuilder.append(txt)
                }
            }
        }

        val sourcesList = mutableListOf<String>()
        val seenUrls = mutableSetOf<String>()

        // 1. Grounding sources from Google Search.
        val chunks = firstCandidate.optJSONObject("groundingMetadata")?.optJSONArray("groundingChunks")
        if (chunks != null) {
            for (i in 0 until chunks.length()) {
                val web = chunks.optJSONObject(i)?.optJSONObject("web") ?: continue
                val uri = web.optString("uri").trim()
                val title = web.optString("title").trim()
                if (uri.isNotBlank() && seenUrls.add(uri)) {
                    sourcesList.add(if (title.isNotBlank()) "$title - $uri" else uri)
                }
            }
        }

        val finalText = textBuilder.toString().ifBlank { responseBody }

        // 2. Fallback: inline links in the text, when there was no grounding.
        if (sourcesList.isEmpty()) {
            val matcher = URL_PATTERN.matcher(finalText)
            while (matcher.find()) {
                val url = matcher.group()
                if (url != null && seenUrls.add(url)) sourcesList.add(url)
            }
        }

        return BriefingResponse(text = finalText, sources = sourcesList)
    }
}
