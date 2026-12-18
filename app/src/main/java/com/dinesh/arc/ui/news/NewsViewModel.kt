package com.dinesh.arc.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dinesh.arc.data.news.BriefingCacheEntity
import com.dinesh.arc.data.news.AiProvider
import com.dinesh.arc.data.news.FetchResult
import com.dinesh.arc.data.news.BriefingRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    object Idle : HomeUiState
    object Loading : HomeUiState
    data class NeedsApiKey(val provider: AiProvider = AiProvider.GEMINI) : HomeUiState
    data class Success(
        val data: BriefingCacheEntity,
        val isFromCache: Boolean,
        val cacheAgeMinutes: Long,
        val minutesUntilNextRefresh: Long,
        val shouldAnimateEntrance: Boolean = false
    ) : HomeUiState
    data class Error(
        val message: String,
        val provider: AiProvider = AiProvider.GEMINI,
        val fallbackData: BriefingCacheEntity? = null
    ) : HomeUiState
}

class NewsViewModel(
    private val sciraRepository: BriefingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private var loadJob: Job? = null

    init {
        // Initial auto-load adhering to 1-hour cache rule
        loadData(forceRefresh = false)

        // A new API key, model or prompt fetches a fresh summary straight away.
        viewModelScope.launch {
            sciraRepository.aiSettingsSignature.drop(1).collect { loadData(forceRefresh = true) }
        }
    }

    fun loadData(forceRefresh: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            var hadLoading = false
            if (forceRefresh) {
                _isRefreshing.value = true
                // Keep the current briefing on screen while refreshing it.
                if (_uiState.value !is HomeUiState.Success) {
                    _uiState.value = HomeUiState.Loading
                    hadLoading = true
                } else if ((_uiState.value as HomeUiState.Success).shouldAnimateEntrance) {
                    onEntranceAnimationCompleted()
                }
            } else if (_uiState.value !is HomeUiState.Success) {
                // Peek at cache first — only show the shader animation if we actually
                // need to hit the network (no cache or cache is expired).
                val cached = sciraRepository.getLatestCache()
                val now = System.currentTimeMillis()
                val isFresh = cached != null && (now - cached.timestamp) < BriefingRepository.CACHE_DURATION_MS
                if (!isFresh) {
                    _uiState.value = HomeUiState.Loading
                    hadLoading = true
                }
            }

            when (val result = sciraRepository.loadData(forceRefresh = forceRefresh)) {
                is FetchResult.NeedsApiKey -> {
                    _uiState.value = HomeUiState.NeedsApiKey(result.provider)
                }
                is FetchResult.Success -> {
                    val now = System.currentTimeMillis()
                    val ageMs = (now - result.data.timestamp).coerceAtLeast(0)
                    val ageMinutes = ageMs / (60 * 1000)
                    val minutesUntilNext = ((BriefingRepository.CACHE_DURATION_MS - ageMs) / (60 * 1000)).coerceAtLeast(0)

                    _uiState.value = HomeUiState.Success(
                        data = result.data,
                        isFromCache = result.fromCache,
                        cacheAgeMinutes = ageMinutes,
                        minutesUntilNextRefresh = minutesUntilNext,
                        shouldAnimateEntrance = hadLoading
                    )
                }
                is FetchResult.Error -> {
                    _uiState.value = HomeUiState.Error(
                        message = result.message,
                        provider = result.provider,
                        fallbackData = result.cachedFallback
                    )
                }
            }

            _isRefreshing.value = false
        }
    }

    fun onEntranceAnimationCompleted() {
        val current = _uiState.value
        if (current is HomeUiState.Success && current.shouldAnimateEntrance) {
            _uiState.value = current.copy(shouldAnimateEntrance = false)
        }
    }

    fun manualRefresh() {
        loadData(forceRefresh = true)
    }

    class Factory(
        private val repository: BriefingRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NewsViewModel(repository) as T
        }
    }
}
