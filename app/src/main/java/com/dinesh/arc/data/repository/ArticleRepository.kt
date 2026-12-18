package com.dinesh.arc.data.repository

import com.dinesh.arc.data.local.ArticleDao
import com.dinesh.arc.data.local.ArticleEntity
import com.dinesh.arc.data.model.Article
import com.dinesh.arc.data.service.ArticleExtractorService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ArticleRepository(
    private val articleDao: ArticleDao,
    private val extractorService: ArticleExtractorService = ArticleExtractorService()
) {
    val allArticles: Flow<List<Article>> = articleDao.getAllArticles().map { list ->
        list.map { it.toArticle() }
    }

    val favouriteArticles: Flow<List<Article>> = articleDao.getFavouriteArticles().map { list ->
        list.map { it.toArticle() }
    }

    fun getArticleById(id: String): Flow<Article?> {
        return articleDao.getArticleById(id).map { it?.toArticle() }
    }

    fun searchArticles(query: String): Flow<List<Article>> {
        return articleDao.searchArticles(query).map { list ->
            list.map { it.toArticle() }
        }
    }

    suspend fun toggleFavourite(articleId: String, currentStatus: Boolean) {
        articleDao.updateFavouriteStatus(articleId, !currentStatus)
    }

    suspend fun deleteArticle(articleId: String) {
        articleDao.deleteArticleById(articleId)
    }

    suspend fun clearAllFavourites() {
        articleDao.clearAllFavourites()
    }

    suspend fun insertOrUpdateArticle(article: Article) {
        articleDao.insertArticle(ArticleEntity.fromArticle(article))
    }

    suspend fun fetchAndSaveArticleFromUrl(url: String): Result<Article> {
        val result = extractorService.extractArticleFromUrl(url)
        if (result.isSuccess) {
            val article = result.getOrThrow()
            articleDao.insertArticle(ArticleEntity.fromArticle(article))
        }
        return result
    }

    suspend fun cleanUpLegacySampleArticles() {
        articleDao.deleteLegacySampleArticles()
    }
}
