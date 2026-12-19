package io.github.mcristoni.liftoff.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mcristoni.liftoff.core.data.repository.ArticleRepository
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.data.util.suspendRunCatching
import io.github.mcristoni.liftoff.core.model.Article
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val articleRepository: ArticleRepository,
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {

    // Everything about loading lives here; the articles themselves always come from the database.
    private val loadState = MutableStateFlow(FeedUiState(isRefreshing = true))

    val uiState: StateFlow<FeedUiState> = combine(articleRepository.observeFeed(), loadState) { articles, state ->
        state.copy(articles = articles)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FeedUiState(isRefreshing = true),
    )

    init {
        refresh(force = true)
    }

    fun refresh() = refresh(force = false)

    private fun refresh(force: Boolean) {
        if (!force && loadState.value.isRefreshing) return
        loadState.update { it.copy(isRefreshing = true, refreshFailed = false) }
        viewModelScope.launch {
            suspendRunCatching { articleRepository.refresh() }
                .onSuccess { hasMore ->
                    loadState.update { it.copy(isRefreshing = false, canLoadMore = hasMore, loadMoreFailed = false) }
                }
                .onFailure {
                    loadState.update { it.copy(isRefreshing = false, refreshFailed = true) }
                }
        }
    }

    fun loadMore() {
        val state = loadState.value
        if (state.isRefreshing || state.isLoadingMore || !state.canLoadMore) return
        loadState.update { it.copy(isLoadingMore = true, loadMoreFailed = false) }
        viewModelScope.launch {
            suspendRunCatching { articleRepository.loadMore() }
                .onSuccess { hasMore -> loadState.update { it.copy(isLoadingMore = false, canLoadMore = hasMore) } }
                .onFailure { loadState.update { it.copy(isLoadingMore = false, loadMoreFailed = true) } }
        }
    }

    fun toggleBookmark(article: Article) {
        viewModelScope.launch {
            bookmarkRepository.setBookmarked(article.id, bookmarked = !article.isBookmarked)
        }
    }

    fun refreshErrorShown() {
        loadState.update { it.copy(refreshFailed = false) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
