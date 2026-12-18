package com.dinesh.arc.data.news

import com.dinesh.arc.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

enum class AiProvider(
    val displayName: String,
    val defaultPrompt: String
) {
    GEMINI(
        "Gemini AI",
        "Give me the latest breaking news right now, prioritizing developments from the last few hours. Cover Global, India, and Telangana. Use concise bullet points and reliable sources."
    )
}

sealed interface FetchResult {
    data class Success(val data: BriefingCacheEntity, val fromCache: Boolean) : FetchResult
    data class Error(val message: String, val provider: AiProvider = AiProvider.GEMINI, val cachedFallback: BriefingCacheEntity? = null) : FetchResult
    data class NeedsApiKey(val provider: AiProvider = AiProvider.GEMINI) : FetchResult
}

/** Loads the news summary, keeping each one for an hour before asking Gemini again. Ported from Pulse. */
class BriefingRepository(
    private val geminiApiClient: GeminiApiClient,
    private val cacheDao: BriefingCacheDao,
    private val settingsRepository: SettingsRepository
) {
    companion object {
        const val CACHE_DURATION_MS = 60 * 60 * 1000L
    }

    /** Changes whenever the API key, model or prompt changes. */
    val aiSettingsSignature: Flow<String> = settingsRepository.settingsFlow
        .map { "${it.geminiApiKey}|${it.geminiModel}|${it.geminiPrompt}" }
        .distinctUntilChanged()

    suspend fun getLatestCache(): BriefingCacheEntity? = cacheDao.getLatest()

    suspend fun clearCache() = cacheDao.clearAll()

    suspend fun loadData(forceRefresh: Boolean = false): FetchResult {
        val provider = AiProvider.GEMINI
        val apiKey = settingsRepository.getGeminiApiKey()
        if (apiKey.isBlank()) return FetchResult.NeedsApiKey(provider)

        val prompt = settingsRepository.getGeminiPrompt().ifBlank { provider.defaultPrompt }
        val latest = cacheDao.getLatest()
        val now = System.currentTimeMillis()

        if (!forceRefresh && latest != null && (now - latest.timestamp) < CACHE_DURATION_MS) {
            return FetchResult.Success(data = latest, fromCache = true)
        }

        val result = geminiApiClient.search(
            apiKey = apiKey,
            model = settingsRepository.getGeminiModel(),
            prompt = prompt
        )

        return if (result.isSuccess) {
            val response = result.getOrNull() ?: BriefingResponse()
            val entity = BriefingCacheEntity(prompt = prompt, text = response.text, sources = response.sources, timestamp = now)
            cacheDao.insert(entity)
            cacheDao.trimOldHistory()
            FetchResult.Success(data = entity, fromCache = false)
        } else {
            val err = result.exceptionOrNull()?.localizedMessage ?: "Unknown error communicating with ${provider.displayName}"
            FetchResult.Error(message = err, provider = provider, cachedFallback = latest)
        }
    }
}
