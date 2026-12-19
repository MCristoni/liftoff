package io.github.mcristoni.liftoff.core.testing

import io.github.mcristoni.liftoff.core.model.Article
import java.time.Instant

/** A fixed "now" shared by tests and screenshots so relative dates never drift. */
val TestNow: Instant = Instant.parse("2026-12-18T20:00:00Z")

fun testArticle(
    id: Long,
    title: String = "Article $id",
    minutesAgo: Long = id * 45,
    isBookmarked: Boolean = false,
    imageUrl: String? = null,
) = Article(
    id = id,
    title = title,
    summary = "Summary for article $id.",
    url = "https://example.com/articles/$id",
    imageUrl = imageUrl,
    newsSite = "Example Space",
    publishedAt = TestNow.minusSeconds(minutesAgo * 60),
    authors = listOf("Jane Doe"),
    isBookmarked = isBookmarked,
)

fun sampleImageUrl(id: Long) = "https://example.com/images/$id.jpg"

/** Made-up headlines used for README screenshots and UI tests. */
val SampleArticles: List<Article> = listOf(
    testArticle(1, "Heavy-lift rocket clears the pad on its third flight", minutesAgo = 25, imageUrl = sampleImageUrl(1)),
    testArticle(
        2,
        "Lunar lander team picks a landing site near the south pole",
        minutesAgo = 95,
        isBookmarked = true,
        imageUrl = sampleImageUrl(2),
    ),
    testArticle(3, "Space station crew wraps up a six-hour spacewalk", minutesAgo = 260, imageUrl = sampleImageUrl(3)),
    testArticle(4, "New weather satellite sends back its first full-disk image", minutesAgo = 1500, imageUrl = sampleImageUrl(4)),
)
