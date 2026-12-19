package io.github.mcristoni.liftoff.feature.article

import app.cash.turbine.test
import io.github.mcristoni.liftoff.core.data.repository.ArticleRepository
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.model.Article
import io.github.mcristoni.liftoff.core.testing.MainDispatcherRule
import io.github.mcristoni.liftoff.core.testing.testArticle
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ArticleViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val article = MutableSharedFlow<Article?>(replay = 1)
    private val articleRepository = mockk<ArticleRepository> {
        every { observeArticle(42) } returns article
    }
    private val bookmarkRepository = mockk<BookmarkRepository>(relaxUnitFun = true)
    private val viewModel = ArticleViewModel(42, articleRepository, bookmarkRepository)

    @Test
    fun `starts loading and then shows the article`() = runTest {
        viewModel.uiState.test {
            assertEquals(ArticleUiState.Loading, awaitItem())

            article.emit(testArticle(42))

            assertEquals(ArticleUiState.Success(testArticle(42)), awaitItem())
        }
    }

    @Test
    fun `reports a missing article`() = runTest {
        viewModel.uiState.test {
            awaitItem()
            article.emit(null)
            assertEquals(ArticleUiState.NotFound, awaitItem())
        }
    }

    @Test
    fun `toggles the bookmark of the loaded article`() = runTest {
        viewModel.uiState.test {
            awaitItem()
            article.emit(testArticle(42, isBookmarked = true))
            awaitItem()

            viewModel.toggleBookmark()

            coVerify { bookmarkRepository.setBookmarked(42, bookmarked = false) }
        }
    }

    @Test
    fun `ignores bookmark taps before the article is loaded`() = runTest {
        viewModel.toggleBookmark()

        coVerify(exactly = 0) { bookmarkRepository.setBookmarked(any(), any()) }
    }
}
