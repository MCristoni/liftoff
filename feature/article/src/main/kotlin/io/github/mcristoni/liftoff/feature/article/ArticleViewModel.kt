package io.github.mcristoni.liftoff.feature.article

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mcristoni.liftoff.core.data.repository.ArticleRepository
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.model.Article
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ArticleUiState {
    data object Loading : ArticleUiState

    data object NotFound : ArticleUiState

    data class Success(val article: Article) : ArticleUiState
}

/**
 * The article id comes in through assisted injection rather than SavedStateHandle,
 * which keeps the ViewModel free of navigation types and trivial to build in tests.
 */
@HiltViewModel(assistedFactory = ArticleViewModel.Factory::class)
class ArticleViewModel @AssistedInject constructor(
    @Assisted articleId: Long,
    articleRepository: ArticleRepository,
    private val bookmarkRepository: BookmarkRepository,
) : ViewModel() {

    val uiState: StateFlow<ArticleUiState> = articleRepository.observeArticle(articleId)
        .map { article -> if (article == null) ArticleUiState.NotFound else ArticleUiState.Success(article) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ArticleUiState.Loading,
        )

    fun toggleBookmark() {
        val article = (uiState.value as? ArticleUiState.Success)?.article ?: return
        viewModelScope.launch {
            bookmarkRepository.setBookmarked(article.id, bookmarked = !article.isBookmarked)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(articleId: Long): ArticleViewModel
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
