package io.github.mcristoni.liftoff.feature.bookmarks.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import io.github.mcristoni.liftoff.feature.bookmarks.BookmarksScreen
import kotlinx.serialization.Serializable

@Serializable
data object BookmarksRoute

fun NavGraphBuilder.bookmarksScreen(onArticleClick: (Long) -> Unit) {
    composable<BookmarksRoute> {
        BookmarksScreen(onArticleClick = onArticleClick)
    }
}
