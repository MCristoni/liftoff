package io.github.mcristoni.liftoff.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Mirrors the Spaceflight News API v4 payload. Only the fields the app uses are
 * declared; the JSON parser is configured to ignore the rest.
 */
@Serializable
data class NetworkArticlePage(
    val count: Int,
    val next: String?,
    val results: List<NetworkArticle>,
)

@Serializable
data class NetworkArticle(
    val id: Long,
    val title: String,
    val url: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("news_site") val newsSite: String,
    val summary: String = "",
    @SerialName("published_at") val publishedAt: String,
    val authors: List<NetworkAuthor> = emptyList(),
)

@Serializable
data class NetworkAuthor(
    val name: String,
)
