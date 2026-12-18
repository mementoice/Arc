package com.dinesh.arc

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.dinesh.arc.data.local.AppDatabase
import com.dinesh.arc.data.local.ArticleDao
import com.dinesh.arc.data.local.ArticleEntity
import com.dinesh.arc.data.model.Article
import com.dinesh.arc.data.repository.ArticleRepository
import com.dinesh.arc.ui.theme.FontProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: ArticleDao
    private lateinit var repository: ArticleRepository

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.articleDao()
        repository = ArticleRepository(dao)
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `verify app name resource`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Arc", appName)
    }

    @Test
    fun `verify MainActivity launches cleanly`() {
        org.robolectric.Robolectric.buildActivity(MainActivity::class.java).setup()
    }

    @Test
    fun `verify insert article and database queries`() = runBlocking {
        val testArticle = Article(
            id = "test-1",
            title = "Architecture and Thought",
            content = "Exploring the spatial dynamics of modern typography.",
            url = "https://example.com/test",
            author = "Elena Vance",
            publishedDate = "2026-08-20",
            source = "Design Quarterly",
            leadImageUrl = "",
            category = "Architecture",
            isFavourite = false
        )
        repository.insertOrUpdateArticle(testArticle)
        val articles = repository.allArticles.first()
        assertTrue(articles.isNotEmpty())

        val firstArticle = articles.first()
        assertEquals("Architecture and Thought", firstArticle.title)
        assertNotNull(firstArticle.content)

        // Toggle favourite
        val initialFav = firstArticle.isFavourite
        repository.toggleFavourite(firstArticle.id, initialFav)
        val updatedArticle = repository.getArticleById(firstArticle.id).first()
        assertEquals(!initialFav, updatedArticle?.isFavourite)
    }

    @Test
    fun `verify search articles`() = runBlocking {
        val testArticle = Article(
            id = "test-2",
            title = "Digital Design Systems",
            content = "A study in minimal layout design.",
            url = "https://example.com/systems",
            author = "Marcus Brody",
            publishedDate = "2026-08-21",
            source = "Modern Systems",
            leadImageUrl = "",
            category = "Design",
            isFavourite = false
        )
        repository.insertOrUpdateArticle(testArticle)
        val results = repository.searchArticles("Systems").first()
        assertTrue(results.isNotEmpty())
    }

    @Test
    fun `verify Google Fonts catalog provides heading and reading choices`() {
        val headingFonts = FontProvider.availableHeadingFonts
        val readingFonts = FontProvider.availableReadingFonts

        assertTrue(headingFonts.any { it.name == "Space Grotesk" })
        assertTrue(headingFonts.any { it.name == "Poppins" })
        assertTrue(headingFonts.any { it.name == "JetBrains Mono" })
        assertTrue(headingFonts.any { it.name == "Space Mono" })
        assertTrue(readingFonts.any { it.name == "Inter" })
        assertTrue(readingFonts.any { it.name == "Lora" })
        assertTrue(readingFonts.any { it.name == "Merriweather" })
    }
}
