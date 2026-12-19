package io.github.mcristoni.liftoff.core.model

import java.time.Instant

data class Article(
    val id: Long,
    val title: String,
    val summary: String,
    val url: String,
    val imageUrl: String?,
    val newsSite: String,
    val publishedAt: Instant,
    val authors: List<String>,
    val isBookmarked: Boolean,
)
