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
    DYNAMIC("Material You", 0xFF5F6368)
}

/** Pop accent colours for the Neutral style: one for light screens, one for dark, and the text on each. */
enum class AppAccent(
    val title: String,
    val light: Long,
    val dark: Long,
    val onLight: Long,
    val onDark: Long
) {
    NONE("None", 0xFF1C1C1E, 0xFFE6E6E8, 0xFFFFFFFF, 0xFF111113),
    RED("Red", 0xFFE5322D, 0xFFFF5A4F, 0xFFFFFFFF, 0xFF1A0000),
    BLUE("Blue", 0xFF1F5BFF, 0xFF6B95FF, 0xFFFFFFFF, 0xFF00102E),
    YELLOW("Yellow", 0xFFF2B600, 0xFFFFD43B, 0xFF1A1400, 0xFF1A1400),
    GREEN("Green", 0xFF0E9F4F, 0xFF3DDC84, 0xFFFFFFFF, 0xFF00210E)
}

data class GoogleFontItem(
    val name: String,
    val displayName: String,
    val isSerif: Boolean = false,
    val sampleText: String = "The quick brown fox jumps over the lazy dog"
)
