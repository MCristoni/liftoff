package io.github.mcristoni.liftoff.core.testing

import io.github.mcristoni.liftoff.core.data.repository.ArticleRepository
import io.github.mcristoni.liftoff.core.data.repository.BookmarkRepository
import io.github.mcristoni.liftoff.core.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * In-memory stand-in for both repositories. Bookmarks are shared, so toggling
 * one on the article screen shows up in the feed and in the bookmarks list.
 */
class FakeNewsRepository(
    articles: List<Article> = SampleArticles,
) : ArticleRepository, BookmarkRepository {

    private val state = MutableStateFlow(articles)

    var refreshError: Throwable? = null
    var loadMoreError: Throwable? = null
    var hasMore: Boolean = false

    override fun observeFeed(): Flow<List<Article>> = state

    override fun observeArticle(id: Long): Flow<Article?> = state.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun refresh(): Boolean {
        refreshError?.let { throw it }
        return hasMore
    }

    override suspend fun loadMore(): Boolean {
        loadMoreError?.let { throw it }
        return hasMore
    }

    override fun observeBookmarks(): Flow<List<Article>> = state.map { list -> list.filter { it.isBookmarked } }

    override suspend fun setBookmarked(articleId: Long, bookmarked: Boolean) {
        state.update { list -> list.map { if (it.id == articleId) it.copy(isBookmarked = bookmarked) else it } }
    }

    fun setArticles(articles: List<Article>) {
        state.value = articles
    }
}
