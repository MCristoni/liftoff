package io.github.mcristoni.liftoff.core.data.repository

import io.github.mcristoni.liftoff.core.data.model.asEntity
import io.github.mcristoni.liftoff.core.data.model.asExternalModel
import io.github.mcristoni.liftoff.core.database.dao.ArticleDao
import io.github.mcristoni.liftoff.core.database.model.PopulatedArticle
import io.github.mcristoni.liftoff.core.model.Article
import io.github.mcristoni.liftoff.core.network.ArticleNetworkDataSource
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class OfflineFirstArticleRepository @Inject constructor(
    private val network: ArticleNetworkDataSource,
    private val articleDao: ArticleDao,
) : ArticleRepository {

    override fun observeFeed(): Flow<List<Article>> =
        articleDao.observeFeed().map { rows -> rows.map(PopulatedArticle::asExternalModel) }

    override fun observeArticle(id: Long): Flow<Article?> =
        articleDao.observeArticle(id).map { it?.asExternalModel() }

    override suspend fun refresh(): Boolean {
        val page = network.getArticles(limit = PAGE_SIZE)
        articleDao.replaceFeed(page.results.map { it.asEntity() })
        return page.next != null
    }

    override suspend fun loadMore(): Boolean {
        val oldest = articleDao.oldestFeedPublishedAt() ?: return refresh()
        val page = network.getArticles(limit = PAGE_SIZE, publishedBefore = oldest)
        articleDao.upsert(page.results.map { it.asEntity() })
        return page.next != null
    }

    internal companion object {
        const val PAGE_SIZE = 20
    }
}
