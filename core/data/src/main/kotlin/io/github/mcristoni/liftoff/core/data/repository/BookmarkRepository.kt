package io.github.mcristoni.liftoff.core.data.repository

import io.github.mcristoni.liftoff.core.model.Article
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun observeBookmarks(): Flow<List<Article>>

    suspend fun setBookmarked(articleId: Long, bookmarked: Boolean)
}
