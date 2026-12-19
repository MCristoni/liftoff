package io.github.mcristoni.liftoff.feature.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.model.Article
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BookmarksUiState {
    data object Loading : BookmarksUiState

    data class Loaded(val articles: List<Article>) : BookmarksUiState
}

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {

    val uiState: StateFlow<BookmarksUiState> = bookmarkRepository.observeBookmarks()
        .map(BookmarksUiState::Loaded)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BookmarksUiState.Loading,
        )

    fun removeBookmark(article: Article) {
        viewModelScope.launch {
            bookmarkRepository.setBookmarked(article.id, bookmarked = false)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
