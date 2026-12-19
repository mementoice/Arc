package com.dinesh.arc.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dinesh.arc.data.local.AppDatabase
import com.dinesh.arc.data.model.AppColorStyle
import com.dinesh.arc.data.model.AppThemeMode
import com.dinesh.arc.data.model.Article
import com.dinesh.arc.data.repository.ArticleRepository
import com.dinesh.arc.data.repository.SettingsRepository
import com.dinesh.arc.data.repository.UserReaderSettings
import com.dinesh.arc.util.HapticHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UrlLoadState {
    data object Idle : UrlLoadState
    data object Loading : UrlLoadState
    data class Success(val article: Article) : UrlLoadState
    data class Error(val message: String) : UrlLoadState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val articleRepository = ArticleRepository(database.articleDao())
    private val settingsRepository = SettingsRepository(application)

    val settings: StateFlow<UserReaderSettings> = settingsRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserReaderSettings()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val articles: StateFlow<List<Article>> = combine(
        articleRepository.allArticles,
        _searchQuery
    ) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true) ||
                it.content.contains(query, ignoreCase = true) ||
                it.author.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favourites: StateFlow<List<Article>> = articleRepository.favouriteArticles.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _urlLoadState = MutableStateFlow<UrlLoadState>(UrlLoadState.Idle)
    val urlLoadState: StateFlow<UrlLoadState> = _urlLoadState.asStateFlow()

    init {
        viewModelScope.launch {
            articleRepository.cleanUpLegacySampleArticles()
        }
        viewModelScope.launch {
            settings.collect {
                HapticHelper.updateIntensity(it.hapticsIntensity)
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun loadArticleFromUrl(url: String, onLoaded: ((Article) -> Unit)? = null) {
        if (url.isBlank()) {
            _urlLoadState.value = UrlLoadState.Error("Please enter or paste a valid article URL")
            return
        }

        viewModelScope.launch {
            _urlLoadState.value = UrlLoadState.Loading
            val result = articleRepository.fetchAndSaveArticleFromUrl(url)
            if (result.isSuccess) {
                val article = result.getOrThrow()
                _urlLoadState.value = UrlLoadState.Success(article)
                onLoaded?.invoke(article)
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to extract article content"
                _urlLoadState.value = UrlLoadState.Error(errorMsg)
            }
        }
    }

    fun clearUrlLoadState() {
        _urlLoadState.value = UrlLoadState.Idle
    }

    fun toggleFavourite(articleId: String, currentStatus: Boolean) {
        viewModelScope.launch {
            articleRepository.toggleFavourite(articleId, currentStatus)
        }
    }

    fun deleteArticle(articleId: String) {
        viewModelScope.launch {
            articleRepository.deleteArticle(articleId)
        }
    }

    fun clearAllFavourites() {
        viewModelScope.launch {
            articleRepository.clearAllFavourites()
        }
    }

    fun getArticleFlow(articleId: String): StateFlow<Article?> {
        val initial = articles.value.firstOrNull { it.id == articleId }
            ?: favourites.value.firstOrNull { it.id == articleId }
            ?: (_urlLoadState.value as? UrlLoadState.Success)?.takeIf { it.article.id == articleId }?.article
        return articleRepository.getArticleById(articleId).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = initial
        )
    }

    private val _openingLink = MutableStateFlow<String?>(null)

    /** The summary link being opened in the reader, so Home can show progress. */
    val openingLink: StateFlow<String?> = _openingLink.asStateFlow()

    /**
     * Saves the article behind a link from the news summary and hands back its id, without
     * touching the Reader tab's link box. Calls [onFailed] when the page can't be read.
     */
    fun openLinkInReader(url: String, onOpened: (String) -> Unit, onFailed: () -> Unit) {
        if (_openingLink.value != null) return
        viewModelScope.launch {
            _openingLink.value = url
            val result = articleRepository.fetchAndSaveArticleFromUrl(url)
            _openingLink.value = null
            result.onSuccess { onOpened(it.id) }.onFailure { onFailed() }
        }
    }

    fun setAccent(accent: com.dinesh.arc.data.model.AppAccent) {
        viewModelScope.launch {
            settingsRepository.setAccent(accent)
        }
    }

    fun setColorStyle(style: AppColorStyle) {
        viewModelScope.launch {
            settingsRepository.setColorStyle(style)
        }
    }

    fun saveGeminiSettings(apiKey: String, model: String, prompt: String) {
        viewModelScope.launch {
            settingsRepository.setGeminiSettings(apiKey, model, prompt)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setAppFont(fontName: String) {
        viewModelScope.launch {
            settingsRepository.setAppFont(fontName)
        }
    }

    fun setHeadingFont(fontName: String) {
        viewModelScope.launch {
            settingsRepository.setHeadingFont(fontName)
        }
    }

    fun setReadingFont(fontName: String) {
        viewModelScope.launch {
            settingsRepository.setReadingFont(fontName)
        }
    }

    fun setAppScale(scale: Float) {
        viewModelScope.launch {
            settingsRepository.setAppScale(scale)
        }
    }

    fun setHapticsIntensity(intensity: Float) {
        HapticHelper.updateIntensity(intensity)
        viewModelScope.launch {
            settingsRepository.setHapticsIntensity(intensity)
        }
    }

    fun setCustomFontColor(colorHex: String) {
        viewModelScope.launch {
            settingsRepository.setCustomFontColor(colorHex)
        }
    }

    fun setCustomBackgroundColor(colorHex: String) {
        viewModelScope.launch {
            settingsRepository.setCustomBackgroundColor(colorHex)
        }
    }

    fun resetCustomColors() {
        viewModelScope.launch {
            settingsRepository.resetCustomColors()
        }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch {
            settingsRepository.setFontSize(size)
        }
    }

    fun setLineSpacing(spacing: Float) {
        viewModelScope.launch {
            settingsRepository.setLineSpacing(spacing)
        }
    }

    fun setLetterSpacing(spacing: Float) {
        viewModelScope.launch {
            settingsRepository.setLetterSpacing(spacing)
        }
    }

    fun setOfflineDownloads(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setOfflineDownloads(enabled)
        }
    }
}
