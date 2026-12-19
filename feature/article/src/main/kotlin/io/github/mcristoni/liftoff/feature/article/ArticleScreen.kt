package io.github.mcristoni.liftoff.feature.article

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mcristoni.liftoff.core.designsystem.R as DesignR
import io.github.mcristoni.liftoff.core.designsystem.component.ARTICLE_IMAGE_ASPECT_RATIO
import io.github.mcristoni.liftoff.core.designsystem.component.ArticleImage
import io.github.mcristoni.liftoff.core.designsystem.component.BookmarkButton
import io.github.mcristoni.liftoff.core.designsystem.component.LiftoffIcons
import io.github.mcristoni.liftoff.core.designsystem.component.MessageState
import io.github.mcristoni.liftoff.core.designsystem.theme.LocalClock
import io.github.mcristoni.liftoff.core.model.Article
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun ArticleScreen(
    articleId: Long,
    onBack: () -> Unit,
    viewModel: ArticleViewModel = hiltViewModel<ArticleViewModel, ArticleViewModel.Factory>(
        key = articleId.toString(),
        creationCallback = { factory -> factory.create(articleId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ArticleScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleBookmark = viewModel::toggleBookmark,
        onOpenInBrowser = { url -> context.openInCustomTab(url) },
        onShare = { article -> context.shareArticle(article) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ArticleScreen(
    uiState: ArticleUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onShare: (Article) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(LiftoffIcons.ArrowBack),
                            contentDescription = stringResource(DesignR.string.core_designsystem_back),
                        )
                    }
                },
                actions = {
                    if (uiState is ArticleUiState.Success) {
                        IconButton(onClick = { onShare(uiState.article) }) {
                            Icon(
                                painter = painterResource(LiftoffIcons.Share),
                                contentDescription = stringResource(R.string.feature_article_share),
                            )
                        }
                        BookmarkButton(isBookmarked = uiState.article.isBookmarked, onClick = onToggleBookmark)
                    }
                },
            )
        },
    ) { padding ->
        val contentModifier = Modifier
            .padding(padding)
            .fillMaxSize()
        when (uiState) {
            ArticleUiState.Loading -> Box(contentModifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            ArticleUiState.NotFound -> MessageState(
                icon = LiftoffIcons.Article,
                title = stringResource(R.string.feature_article_not_found_title),
                body = stringResource(R.string.feature_article_not_found_body),
                modifier = contentModifier,
            )

            is ArticleUiState.Success -> ArticleContent(
                article = uiState.article,
                onOpenInBrowser = onOpenInBrowser,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun ArticleContent(
    article: Article,
    onOpenInBrowser: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
    ) {
        ArticleImage(
            url = article.imageUrl,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ARTICLE_IMAGE_ASPECT_RATIO),
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(20.dp),
        ) {
            Text(
                text = "${article.newsSite} · ${article.formattedDate()}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(text = article.title, style = MaterialTheme.typography.headlineSmall)
            if (article.authors.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.feature_article_by, article.authors.joinToString()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (article.summary.isNotBlank()) {
                Text(text = article.summary, style = MaterialTheme.typography.bodyLarge)
            }
            Spacer(Modifier.size(4.dp))
            Button(onClick = { onOpenInBrowser(article.url) }) {
                Icon(
                    painter = painterResource(LiftoffIcons.OpenInNew),
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                )
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(stringResource(R.string.feature_article_read_on, article.newsSite))
            }
        }
    }
}

@Composable
private fun Article.formattedDate(): String {
    val clock = LocalClock.current
    return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withZone(clock.zone)
        .format(publishedAt)
}
