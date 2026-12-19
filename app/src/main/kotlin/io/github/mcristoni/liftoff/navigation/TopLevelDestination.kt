package io.github.mcristoni.liftoff.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.mcristoni.liftoff.R
import io.github.mcristoni.liftoff.core.designsystem.component.LiftoffIcons
import io.github.mcristoni.liftoff.feature.bookmarks.navigation.BookmarksRoute
import io.github.mcristoni.liftoff.feature.feed.navigation.FeedRoute
import kotlin.reflect.KClass

enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
) {
    LATEST(FeedRoute, FeedRoute::class, R.string.nav_latest, LiftoffIcons.Article),
    SAVED(BookmarksRoute, BookmarksRoute::class, R.string.nav_saved, LiftoffIcons.Bookmark),
}
