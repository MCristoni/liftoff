package io.github.mcristoni.liftoff.core.data.repository

import io.github.mcristoni.liftoff.core.data.model.asExternalModel
import io.github.mcristoni.liftoff.core.database.dao.ArticleDao
import io.github.mcristoni.liftoff.core.database.dao.BookmarkDao
import io.github.mcristoni.liftoff.core.database.model.BookmarkEntity
import io.github.mcristoni.liftoff.core.database.model.PopulatedArticle
import io.github.mcristoni.liftoff.core.model.Article
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class LocalBookmarkRepository @Inject constructor(
    private val articleDao: ArticleDao,
    private val bookmarkDao: BookmarkDao,
    private val clock: Clock,
) : BookmarkRepository {

    override fun observeBookmarks(): Flow<List<Article>> =
        articleDao.observeBookmarked().map { rows -> rows.map(PopulatedArticle::asExternalModel) }

    override suspend fun setBookmarked(articleId: Long, bookmarked: Boolean) {
        if (bookmarked) {
            bookmarkDao.upsert(BookmarkEntity(articleId = articleId, savedAt = clock.instant()))
        } else {
            bookmarkDao.delete(articleId)
        }
    }
}
