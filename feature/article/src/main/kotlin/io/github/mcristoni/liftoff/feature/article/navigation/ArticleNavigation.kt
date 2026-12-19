package io.github.mcristoni.liftoff.feature.article.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.github.mcristoni.liftoff.feature.article.ArticleScreen
import kotlinx.serialization.Serializable

@Serializable
data class ArticleRoute(val id: Long)

fun NavController.navigateToArticle(id: Long) = navigate(ArticleRoute(id)) {
    launchSingleTop = true
}

fun NavGraphBuilder.articleScreen(onBack: () -> Unit) {
    composable<ArticleRoute> { entry ->
        ArticleScreen(articleId = entry.toRoute<ArticleRoute>().id, onBack = onBack)
    }
}
