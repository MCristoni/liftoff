package io.github.mcristoni.liftoff.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.mcristoni.liftoff.core.database.dao.ArticleDao
import io.github.mcristoni.liftoff.core.database.dao.BookmarkDao
import io.github.mcristoni.liftoff.core.database.model.ArticleEntity
import io.github.mcristoni.liftoff.core.database.model.BookmarkEntity
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ArticleDaoTest {

    private lateinit var database: LiftoffDatabase
    private lateinit var articleDao: ArticleDao
    private lateinit var bookmarkDao: BookmarkDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            LiftoffDatabase::class.java,
        ).allowMainThreadQueries().build()
        articleDao = database.articleDao()
        bookmarkDao = database.bookmarkDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun feedIsSortedByPublishDateDescending() = runTest {
        articleDao.upsert(listOf(article(1, hour = 8), article(2, hour = 10), article(3, hour = 9)))

        val feed = articleDao.observeFeed().first()

        assertEquals(listOf(2L, 3L, 1L), feed.map { it.article.id })
    }

    @Test
    fun feedRowsCarryBookmarkState() = runTest {
        articleDao.upsert(listOf(article(1), article(2)))
        bookmarkDao.upsert(BookmarkEntity(articleId = 2, savedAt = Instant.EPOCH))

        val feed = articleDao.observeFeed().first().associateBy { it.article.id }

        assertFalse(feed.getValue(1).isBookmarked)
        assertTrue(feed.getValue(2).isBookmarked)
    }

    @Test
    fun replaceFeedKeepsBookmarkedArticlesOutsideTheFeed() = runTest {
        articleDao.upsert(listOf(article(1), article(2)))
        bookmarkDao.upsert(BookmarkEntity(articleId = 1, savedAt = Instant.EPOCH))

        articleDao.replaceFeed(listOf(article(3)))

        assertEquals(listOf(3L), articleDao.observeFeed().first().map { it.article.id })
        assertEquals(listOf(1L), articleDao.observeBookmarked().first().map { it.article.id })
        assertNull(articleDao.observeArticle(2).first())
    }

    @Test
    fun bookmarksAreOrderedByMostRecentlySaved() = runTest {
        articleDao.upsert(listOf(article(1), article(2)))
        bookmarkDao.upsert(BookmarkEntity(articleId = 1, savedAt = Instant.ofEpochSecond(10)))
        bookmarkDao.upsert(BookmarkEntity(articleId = 2, savedAt = Instant.ofEpochSecond(20)))

        val bookmarks = articleDao.observeBookmarked().first()

        assertEquals(listOf(2L, 1L), bookmarks.map { it.article.id })
        assertTrue(bookmarks.all { it.isBookmarked })
    }

    @Test
    fun orphanedArticlesAreCleanedOnTheNextRefreshAfterTheBookmarkIsRemoved() = runTest {
        articleDao.upsert(listOf(article(1)))
        bookmarkDao.upsert(BookmarkEntity(articleId = 1, savedAt = Instant.EPOCH))
        articleDao.replaceFeed(listOf(article(2)))

        bookmarkDao.delete(1)
        assertFalse(articleDao.observeArticle(1).first()!!.isBookmarked)

        articleDao.replaceFeed(listOf(article(3)))
        assertNull(articleDao.observeArticle(1).first())
    }

    @Test
    fun oldestFeedPublishedAtIgnoresArticlesOutsideTheFeed() = runTest {
        assertNull(articleDao.oldestFeedPublishedAt())

        articleDao.upsert(listOf(article(1, hour = 5, inFeed = false), article(2, hour = 9), article(3, hour = 7)))

        assertEquals(timeAt(hour = 7), articleDao.oldestFeedPublishedAt())
    }

    @Test
    fun authorsSurviveTheRoundTrip() = runTest {
        articleDao.upsert(listOf(article(1, authors = listOf("Ada", "Grace")), article(2, authors = emptyList())))

        assertEquals(listOf("Ada", "Grace"), articleDao.observeArticle(1).first()!!.article.authors)
        assertEquals(emptyList<String>(), articleDao.observeArticle(2).first()!!.article.authors)
    }

    private fun timeAt(hour: Int) = Instant.parse("2026-12-18T%02d:00:00Z".format(hour))

    private fun article(
        id: Long,
        hour: Int = 12,
        inFeed: Boolean = true,
        authors: List<String> = listOf("Author $id"),
    ) = ArticleEntity(
        id = id,
        title = "Article $id",
        summary = "Summary $id",
        url = "https://example.com/$id",
        imageUrl = null,
        newsSite = "Example",
        publishedAt = timeAt(hour),
        authors = authors,
        inFeed = inFeed,
    )
}
