package io.github.mcristoni.liftoff.core.data.model

import io.github.mcristoni.liftoff.core.database.model.ArticleEntity
import io.github.mcristoni.liftoff.core.database.model.PopulatedArticle
import io.github.mcristoni.liftoff.core.model.Article
import io.github.mcristoni.liftoff.core.network.model.NetworkArticle
import java.time.OffsetDateTime

internal fun NetworkArticle.asEntity() = ArticleEntity(
    id = id,
    title = title.trim(),
    summary = summary.trim(),
    url = url,
    imageUrl = imageUrl?.takeIf { it.isNotBlank() },
    newsSite = newsSite,
    // The API sends "Z" most of the time, but older entries carry an explicit offset.
    publishedAt = OffsetDateTime.parse(publishedAt).toInstant(),
    authors = authors.map { it.name.trim() }.filter { it.isNotEmpty() },
    inFeed = true,
)

internal fun PopulatedArticle.asExternalModel() = Article(
    id = article.id,
    title = article.title,
    summary = article.summary,
    url = article.url,
    imageUrl = article.imageUrl,
    newsSite = article.newsSite,
    publishedAt = article.publishedAt,
    authors = article.authors,
    isBookmarked = isBookmarked,
)
