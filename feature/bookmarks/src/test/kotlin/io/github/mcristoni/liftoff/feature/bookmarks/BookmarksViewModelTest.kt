package io.github.mcristoni.liftoff.feature.bookmarks

import app.cash.turbine.test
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

class BookmarksViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val bookmarks = MutableSharedFlow<List<Article>>(replay = 1)
    private val repository = mockk<BookmarkRepository>(relaxUnitFun = true) {
        every { observeBookmarks() } returns bookmarks
    }
    private val viewModel = BookmarksViewModel(repository)

    @Test
    fun `emits the saved articles`() = runTest {
        viewModel.uiState.test {
            assertEquals(BookmarksUiState.Loading, awaitItem())

            bookmarks.emit(listOf(testArticle(1, isBookmarked = true)))

            assertEquals(BookmarksUiState.Loaded(listOf(testArticle(1, isBookmarked = true))), awaitItem())
        }
    }

    @Test
    fun `removing clears the bookmark`() = runTest {
        viewModel.removeBookmark(testArticle(5, isBookmarked = true))

        coVerify { repository.setBookmarked(5, bookmarked = false) }
    }
}
