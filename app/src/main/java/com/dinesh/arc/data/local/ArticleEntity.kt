package com.dinesh.arc.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dinesh.arc.data.model.Article

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val url: String,
    val title: String,
    val author: String,
    val authorAvatarUrl: String?,
    val publishedDate: String,
    val source: String,
    val leadImageUrl: String,
    val imageCaption: String,
    val content: String,
    val readTimeMinutes: Int,
    val category: String,
    val tags: String, // Comma-separated
    val isFavourite: Boolean,
    val lastReadAt: Long,
    val isDownloadedOffline: Boolean
) {
    fun toArticle(): Article {
        return Article(
            id = id,
            url = url,
            title = title,
            author = author,
            authorAvatarUrl = authorAvatarUrl,
            publishedDate = publishedDate,
            source = source,
            leadImageUrl = leadImageUrl,
            imageCaption = imageCaption,
            content = content,
            readTimeMinutes = readTimeMinutes,
            category = category,
            tags = if (tags.isBlank()) emptyList() else tags.split(",").map { it.trim() },
            isFavourite = isFavourite,
            lastReadAt = lastReadAt,
            isDownloadedOffline = isDownloadedOffline
        )
    }

    companion object {
        fun fromArticle(article: Article): ArticleEntity {
            return ArticleEntity(
                id = article.id,
                url = article.url,
                title = article.title,
                author = article.author,
                authorAvatarUrl = article.authorAvatarUrl,
                publishedDate = article.publishedDate,
                source = article.source,
                leadImageUrl = article.leadImageUrl,
                imageCaption = article.imageCaption,
                content = article.content,
                readTimeMinutes = article.readTimeMinutes,
                category = article.category,
                tags = article.tags.joinToString(","),
                isFavourite = article.isFavourite,
                lastReadAt = article.lastReadAt,
                isDownloadedOffline = article.isDownloadedOffline
            )
        }
    }
}
