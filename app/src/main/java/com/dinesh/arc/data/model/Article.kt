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
    BLACK("Black"),
    SEPIA("Sepia"),
    SYSTEM("System")
}

/** The accent colours from Pulse. NEUTRAL keeps Arc's own ink-and-blue palette. */
enum class AppColorStyle(val title: String, val swatch: Long) {
    NEUTRAL("Neutral", 0xFF757880),
    DYNAMIC("Material You", 0xFF5F6368),
    LAVENDER("Lavender", 0xFF6F5AA8),
    OCEAN("Ocean", 0xFF0061A6),
    SAGE("Sage", 0xFF356A45),
    CORAL("Coral", 0xFFA23F35)
}

data class GoogleFontItem(
    val name: String,
    val displayName: String,
    val isSerif: Boolean = false,
    val sampleText: String = "The quick brown fox jumps over the lazy dog"
)
