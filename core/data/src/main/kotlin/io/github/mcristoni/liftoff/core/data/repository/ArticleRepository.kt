package io.github.mcristoni.liftoff.core.data.repository

import io.github.mcristoni.liftoff.core.model.Article
import kotlinx.coroutines.flow.Flow

/**
 * The database is the single source of truth: screens observe it, and
 * [refresh] / [loadMore] only write network results into it.
 */
interface ArticleRepository {
    fun observeFeed(): Flow<List<Article>>

    fun observeArticle(id: Long): Flow<Article?>

    /**
     * Replaces the cached feed with the newest page.
     * @return `true` if the server has older articles to load.
     */
    suspend fun refresh(): Boolean

    /**
     * Appends the page that comes after the oldest cached article.
     * @return `true` if the server has even older articles to load.
     */
    suspend fun loadMore(): Boolean
}
