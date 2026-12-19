package io.github.mcristoni.liftoff.feature.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mcristoni.liftoff.core.designsystem.component.ArticleCard
import io.github.mcristoni.liftoff.core.designsystem.component.LiftoffIcons
import io.github.mcristoni.liftoff.core.designsystem.component.MessageState
import io.github.mcristoni.liftoff.core.model.Article

@Composable
fun FeedScreen(
    onArticleClick: (Long) -> Unit,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    FeedScreen(
        uiState = uiState,
        onArticleClick = onArticleClick,
        onToggleBookmark = viewModel::toggleBookmark,
        onRefresh = viewModel::refresh,
        onLoadMore = viewModel::loadMore,
        onRefreshErrorShown = viewModel::refreshErrorShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FeedScreen(
    uiState: FeedUiState,
    onArticleClick: (Long) -> Unit,
    onToggleBookmark: (Article) -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    onRefreshErrorShown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshErrorMessage = stringResource(R.string.feature_feed_refresh_failed)

    if (uiState.refreshFailed && uiState.articles.isNotEmpty()) {
        LaunchedEffect(Unit) {
            snackbarHostState.showSnackbar(refreshErrorMessage)
            onRefreshErrorShown()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.feature_feed_title)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val contentModifier = Modifier
            .padding(padding)
            .fillMaxSize()
        when {
            uiState.articles.isNotEmpty() -> PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                modifier = contentModifier,
            ) {
                ArticleList(uiState, onArticleClick, onToggleBookmark, onLoadMore)
            }

            uiState.isRefreshing -> Box(contentModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.testTag(FeedTestTags.LOADING))
            }

            uiState.refreshFailed -> MessageState(
                icon = LiftoffIcons.CloudOff,
                title = stringResource(R.string.feature_feed_error_title),
                body = stringResource(R.string.feature_feed_error_body),
                modifier = contentModifier,
                action = { Button(onClick = onRefresh) { Text(stringResource(R.string.feature_feed_retry)) } },
            )

            else -> MessageState(
                icon = LiftoffIcons.Article,
                title = stringResource(R.string.feature_feed_empty_title),
                body = stringResource(R.string.feature_feed_empty_body),
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ArticleList(
    uiState: FeedUiState,
    onArticleClick: (Long) -> Unit,
    onToggleBookmark: (Article) -> Unit,
    onLoadMore: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag(FeedTestTags.LIST),
    ) {
        items(uiState.articles, key = { it.id }) { article ->
            ArticleCard(
                article = article,
                onClick = { onArticleClick(article.id) },
                onToggleBookmark = { onToggleBookmark(article) },
            )
        }
        if (uiState.canLoadMore) {
            item(key = "footer") {
                LoadMoreFooter(uiState, onLoadMore)
            }
        }
    }
}

/**
 * The footer is only composed when the user scrolls close to the end of the list,
 * so composing it is the signal to fetch the next page.
 */
@Composable
private fun LoadMoreFooter(uiState: FeedUiState, onLoadMore: () -> Unit) {
    LaunchedEffect(uiState.articles.size) { onLoadMore() }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
    ) {
        if (uiState.loadMoreFailed) {
            TextButton(onClick = onLoadMore) {
                Text(stringResource(R.string.feature_feed_load_more_failed), style = MaterialTheme.typography.labelLarge)
            }
        } else {
            CircularProgressIndicator(Modifier.testTag(FeedTestTags.LOADING_MORE))
        }
    }
}

internal object FeedTestTags {
    const val LIST = "feed:list"
    const val LOADING = "feed:loading"
    const val LOADING_MORE = "feed:loadingMore"
}
