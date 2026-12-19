package io.github.mcristoni.liftoff.core.network

import io.github.mcristoni.liftoff.core.network.model.NetworkArticlePage
import java.time.Instant

interface ArticleNetworkDataSource {
    /**
     * Returns the newest articles, or the ones published strictly before [publishedBefore].
     *
     * Paging by publish date instead of offset keeps pages stable while new
     * articles keep arriving at the top of the feed.
     */
    suspend fun getArticles(limit: Int, publishedBefore: Instant? = null): NetworkArticlePage
}
