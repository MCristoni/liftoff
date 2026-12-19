package io.github.mcristoni.liftoff.feature.feed

import io.github.mcristoni.liftoff.core.model.Article

data class FeedUiState(
    val articles: List<Article> = emptyList(),
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = false,
    /** One-off: the screen shows a snackbar and then calls [FeedViewModel.refreshErrorShown]. */
    val refreshFailed: Boolean = false,
    /** Sticky: the list footer offers a retry until the next page loads. */
    val loadMoreFailed: Boolean = false,
)
