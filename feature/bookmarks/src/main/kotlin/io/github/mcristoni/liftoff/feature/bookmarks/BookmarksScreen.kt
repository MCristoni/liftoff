package io.github.mcristoni.liftoff.feature.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mcristoni.liftoff.core.designsystem.component.ArticleCard
import io.github.mcristoni.liftoff.core.designsystem.component.LiftoffIcons
import io.github.mcristoni.liftoff.core.designsystem.component.MessageState
import io.github.mcristoni.liftoff.core.model.Article

@Composable
fun BookmarksScreen(
    onArticleClick: (Long) -> Unit,
    viewModel: BookmarksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BookmarksScreen(
        uiState = uiState,
        onArticleClick = onArticleClick,
        onRemoveBookmark = viewModel::removeBookmark,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BookmarksScreen(
    uiState: BookmarksUiState,
    onArticleClick: (Long) -> Unit,
    onRemoveBookmark: (Article) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.feature_bookmarks_title)) }) },
    ) { padding ->
        val contentModifier = Modifier
            .padding(padding)
            .fillMaxSize()
        when {
            uiState is BookmarksUiState.Loading -> Box(contentModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            uiState is BookmarksUiState.Loaded && uiState.articles.isNotEmpty() -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = contentModifier,
            ) {
                items(uiState.articles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) },
                        onToggleBookmark = { onRemoveBookmark(article) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            else -> MessageState(
                icon = LiftoffIcons.BookmarkBorder,
                title = stringResource(R.string.feature_bookmarks_empty_title),
                body = stringResource(R.string.feature_bookmarks_empty_body),
                modifier = contentModifier,
            )
        }
    }
}
