package io.github.mcristoni.liftoff.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.mcristoni.liftoff.feature.article.navigation.articleScreen
import io.github.mcristoni.liftoff.feature.article.navigation.navigateToArticle
import io.github.mcristoni.liftoff.feature.bookmarks.navigation.bookmarksScreen
import io.github.mcristoni.liftoff.feature.feed.navigation.FeedRoute
import io.github.mcristoni.liftoff.feature.feed.navigation.feedScreen
import io.github.mcristoni.liftoff.navigation.TopLevelDestination

/** Single-activity host: one NavHost, with the bottom bar shown only on top-level screens. */
@Composable
fun LiftoffApp(navController: NavHostController = rememberNavController()) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentEntry?.destination
    val selected = TopLevelDestination.entries.firstOrNull { top ->
        currentDestination?.hierarchy?.any { it.hasRoute(top.routeClass) } == true
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (selected != null) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        NavigationBarItem(
                            selected = destination == selected,
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = { Icon(painterResource(destination.icon), contentDescription = null) },
                            label = { Text(stringResource(destination.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = FeedRoute,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            feedScreen(onArticleClick = navController::navigateToArticle)
            bookmarksScreen(onArticleClick = navController::navigateToArticle)
            articleScreen(onBack = { navController.popBackStack() })
        }
    }
}

private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
