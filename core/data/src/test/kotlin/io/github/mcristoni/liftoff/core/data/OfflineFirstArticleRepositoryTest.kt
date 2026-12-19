package io.github.mcristoni.liftoff.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import io.github.mcristoni.liftoff.core.data.repository.LocalBookmarkRepository
import io.github.mcristoni.liftoff.core.data.repository.OfflineFirstArticleRepository
import io.github.mcristoni.liftoff.core.database.LiftoffDatabase
import io.github.mcristoni.liftoff.core.network.ArticleNetworkDataSource
import io.github.mcristoni.liftoff.core.network.model.NetworkArticle
import io.github.mcristoni.liftoff.core.network.model.NetworkArticlePage
import io.github.mcristoni.liftoff.core.network.model.NetworkAuthor
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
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
class OfflineFirstArticleRepositoryTest {

    private val network = mockk<ArticleNetworkDataSource>()
    private lateinit var database: LiftoffDatabase
    private lateinit var repository: OfflineFirstArticleRepository
    private lateinit var bookmarks: LocalBookmarkRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            LiftoffDatabase::class.java,
        ).allowMainThreadQueries().build()
        repository = OfflineFirstArticleRepository(network, database.articleDao())
        bookmarks = LocalBookmarkRepository(
            articleDao = database.articleDao(),
            bookmarkDao = database.bookmarkDao(),
            clock = Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC),
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun refreshWritesTheFirstPageIntoTheFeed() = runTest {
        coEvery { network.getArticles(any(), null) } returns page(article(2, "10:00"), article(1, "09:00"), hasNext = true)

        repository.observeFeed().test {
            assertEquals(emptyList<Any>(), awaitItem())

            val hasMore = repository.refresh()

            assertTrue(hasMore)
            assertEquals(listOf(2L, 1L), awaitItem().map { it.id })
        }
    }

    @Test
    fun refreshMapsNetworkFieldsToTheDomainModel() = runTest {
        coEvery { network.getArticles(any(), null) } returns page(
            article(7, "08:30", imageUrl = " ", authors = listOf(" Ada ", "")).copy(
                title = "  Booster lands  ",
                publishedAt = "2026-12-18T10:30:00+02:00",
            ),
        )

        repository.refresh()

        val article = repository.observeArticle(7).first()!!
        assertEquals("Booster lands", article.title)
        assertNull(article.imageUrl)
        assertEquals(listOf("Ada"), article.authors)
        assertEquals(Instant.parse("2026-12-18T08:30:00Z"), article.publishedAt)
        assertFalse(article.isBookmarked)
    }

    @Test
    fun loadMoreAsksForArticlesOlderThanTheOldestCachedOne() = runTest {
        coEvery { network.getArticles(any(), null) } returns page(article(3, "10:00"), article(2, "09:00"), hasNext = true)
        coEvery { network.getArticles(any(), Instant.parse("2026-12-18T09:00:00Z")) } returns page(article(1, "08:00"))

        repository.refresh()
        val hasMore = repository.loadMore()

        assertFalse(hasMore)
        assertEquals(listOf(3L, 2L, 1L), repository.observeFeed().first().map { it.id })
    }

    @Test
    fun loadMoreOnAnEmptyCacheFallsBackToRefresh() = runTest {
        coEvery { network.getArticles(any(), null) } returns page(article(1, "08:00"))

        repository.loadMore()

        coVerify(exactly = 1) { network.getArticles(OfflineFirstArticleRepository.PAGE_SIZE, null) }
        assertEquals(listOf(1L), repository.observeFeed().first().map { it.id })
    }

    @Test
    fun failedRefreshKeepsTheCachedFeed() = runTest {
        coEvery { network.getArticles(any(), null) } returns page(article(1, "08:00"))
        repository.refresh()
        coEvery { network.getArticles(any(), null) } throws IOException("offline")

        val result = runCatching { repository.refresh() }

        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(listOf(1L), repository.observeFeed().first().map { it.id })
    }

    @Test
    fun bookmarkedArticlesSurviveAFeedRefresh() = runTest {
        coEvery { network.getArticles(any(), null) } returns page(article(1, "08:00"))
        repository.refresh()
        bookmarks.setBookmarked(1, bookmarked = true)

        coEvery { network.getArticles(any(), null) } returns page(article(2, "09:00"))
        repository.refresh()

        assertEquals(listOf(2L), repository.observeFeed().first().map { it.id })
        val saved = bookmarks.observeBookmarks().first()
        assertEquals(listOf(1L), saved.map { it.id })
        assertTrue(saved.single().isBookmarked)
    }

    @Test
    fun removingABookmarkUpdatesTheFeed() = runTest {
        coEvery { network.getArticles(any(), null) } returns page(article(1, "08:00"))
        repository.refresh()

        repository.observeArticle(1).test {
            assertFalse(awaitItem()!!.isBookmarked)
            bookmarks.setBookmarked(1, bookmarked = true)
            assertTrue(awaitItem()!!.isBookmarked)
            bookmarks.setBookmarked(1, bookmarked = false)
            assertFalse(awaitItem()!!.isBookmarked)
        }
        assertEquals(emptyList<Any>(), bookmarks.observeBookmarks().first())
    }

    private fun page(vararg articles: NetworkArticle, hasNext: Boolean = false) = NetworkArticlePage(
        count = articles.size,
        next = if (hasNext) "https://example.com/next" else null,
        results = articles.toList(),
    )

    private fun article(
        id: Long,
        time: String,
        imageUrl: String? = "https://example.com/$id.jpg",
        authors: List<String> = listOf("Author"),
    ) = NetworkArticle(
        id = id,
        title = "Article $id",
        url = "https://example.com/$id",
        imageUrl = imageUrl,
        newsSite = "Example",
        summary = "Summary $id",
        publishedAt = "2026-12-18T$time:00Z",
        authors = authors.map(::NetworkAuthor),
    )
}
