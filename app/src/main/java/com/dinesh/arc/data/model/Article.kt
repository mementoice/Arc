package com.dinesh.arc.data.model

data class Article(
    val id: String,
    val url: String,
    val title: String,
    val author: String,
    val authorAvatarUrl: String? = null,
    val publishedDate: String,
    val source: String,
    val leadImageUrl: String,
    val imageCaption: String = "",
    val content: String,
    val readTimeMinutes: Int = 5,
    val category: String = "General",
    val tags: List<String> = emptyList(),
    val isFavourite: Boolean = false,
    val lastReadAt: Long = System.currentTimeMillis(),
    val isDownloadedOffline: Boolean = true
)

enum class AppThemeMode(val title: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SEPIA("Sepia"),
    SYSTEM("System")
}

data class GoogleFontItem(
    val name: String,
    val displayName: String,
    val isSerif: Boolean = false,
    val sampleText: String = "The quick brown fox jumps over the lazy dog"
)
