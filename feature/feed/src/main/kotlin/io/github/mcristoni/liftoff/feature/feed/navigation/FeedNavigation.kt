package io.github.mcristoni.liftoff.feature.feed.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.github.mcristoni.liftoff.feature.feed.FeedScreen
import kotlinx.serialization.Serializable

@Serializable
data object FeedRoute

fun NavGraphBuilder.feedScreen(onArticleClick: (Long) -> Unit) {
    composable<FeedRoute> {
        FeedScreen(onArticleClick = onArticleClick)
    }
}
