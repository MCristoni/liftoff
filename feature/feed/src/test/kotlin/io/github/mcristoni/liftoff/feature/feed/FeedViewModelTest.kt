package io.github.mcristoni.liftoff.feature.feed

import app.cash.turbine.test
import io.github.mcristoni.liftoff.core.data.repository.ArticleRepository
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.model.Article
import io.github.mcristoni.liftoff.core.testing.MainDispatcherRule
import io.github.mcristoni.liftoff.core.testing.testArticle
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FeedViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val feed = MutableStateFlow<List<Article>>(emptyList())
    private val articleRepository = mockk<ArticleRepository> {
        every { observeFeed() } returns feed
    }
    private val bookmarkRepository = mockk<BookmarkRepository>(relaxUnitFun = true)

    private fun createViewModel() = FeedViewModel(articleRepository, bookmarkRepository)

    @Test
    fun `refreshes on start and follows the database`() = runTest {
        feed.value = listOf(testArticle(1), testArticle(2))
        coEvery { articleRepository.refresh() } returns true
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val state = expectMostRecentItem()
            assertEquals(listOf(1L, 2L), state.articles.map { it.id })
            assertFalse(state.isRefreshing)
            assertTrue(state.canLoadMore)

            feed.value = listOf(testArticle(3))
            assertEquals(listOf(3L), awaitItem().articles.map { it.id })
        }
        coVerify(exactly = 1) { articleRepository.refresh() }
    }

    @Test
    fun `shows the refreshing state while the first request is in flight`() = runTest {
        val response = CompletableDeferred<Boolean>()
        coEvery { articleRepository.refresh() } coAnswers { response.await() }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertTrue(expectMostRecentItem().isRefreshing)
            response.complete(false)
            val state = awaitItem()
            assertFalse(state.isRefreshing)
            assertFalse(state.canLoadMore)
        }
    }

    @Test
    fun `a failed refresh is reported once and keeps the cache`() = runTest {
        feed.value = listOf(testArticle(1))
        coEvery { articleRepository.refresh() } throws IOException("offline")
        val viewModel = createViewModel()

        viewModel.uiState.test {
            val failed = expectMostRecentItem()
            assertTrue(failed.refreshFailed)
            assertEquals(1, failed.articles.size)

            viewModel.refreshErrorShown()
            assertFalse(awaitItem().refreshFailed)
        }
    }

    @Test
    fun `pull to refresh is ignored while a refresh is already running`() = runTest {
        val response = CompletableDeferred<Boolean>()
        coEvery { articleRepository.refresh() } coAnswers { response.await() }
        val viewModel = createViewModel()

        viewModel.refresh()
        viewModel.refresh()
        response.complete(true)

        coVerify(exactly = 1) { articleRepository.refresh() }
    }

    @Test
    fun `pull to refresh fetches again once idle`() = runTest {
        coEvery { articleRepository.refresh() } returns true
        val viewModel = createViewModel()

        viewModel.refresh()

        coVerify(exactly = 2) { articleRepository.refresh() }
    }

    @Test
    fun `load more appends a page and stops at the end`() = runTest {
        coEvery { articleRepository.refresh() } returns true
        coEvery { articleRepository.loadMore() } returns false
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertTrue(expectMostRecentItem().canLoadMore)

            viewModel.loadMore()

            val state = expectMostRecentItem()
            assertFalse(state.canLoadMore)
            assertFalse(state.isLoadingMore)
        }
        viewModel.loadMore()
        coVerify(exactly = 1) { articleRepository.loadMore() }
    }

    @Test
    fun `load more is not attempted before the first page is known`() = runTest {
        coEvery { articleRepository.refresh() } returns false
        val viewModel = createViewModel()

        viewModel.loadMore()

        coVerify(exactly = 0) { articleRepository.loadMore() }
    }

    @Test
    fun `a failed page can be retried`() = runTest {
        coEvery { articleRepository.refresh() } returns true
        coEvery { articleRepository.loadMore() } throws IOException("offline") andThen true
        val viewModel = createViewModel()

        viewModel.uiState.test {
            expectMostRecentItem()
            viewModel.loadMore()
            assertTrue(expectMostRecentItem().loadMoreFailed)

            viewModel.loadMore()
            val state = expectMostRecentItem()
            assertFalse(state.loadMoreFailed)
            assertTrue(state.canLoadMore)
        }
    }

    @Test
    fun `toggling a bookmark flips the current state`() = runTest {
        coEvery { articleRepository.refresh() } returns false
        val viewModel = createViewModel()

        viewModel.toggleBookmark(testArticle(1, isBookmarked = false))
        viewModel.toggleBookmark(testArticle(2, isBookmarked = true))

        coVerify { bookmarkRepository.setBookmarked(1, bookmarked = true) }
        coVerify { bookmarkRepository.setBookmarked(2, bookmarked = false) }
    }
}
