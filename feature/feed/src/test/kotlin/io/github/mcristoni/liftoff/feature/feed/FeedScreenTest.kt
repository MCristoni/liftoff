package io.github.mcristoni.liftoff.feature.feed

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.mcristoni.liftoff.core.designsystem.theme.LiftoffTheme
import io.github.mcristoni.liftoff.core.designsystem.theme.LocalClock
import io.github.mcristoni.liftoff.core.testing.SampleArticles
import io.github.mcristoni.liftoff.core.testing.TestNow
import io.github.mcristoni.liftoff.core.testing.testArticle
import java.time.Clock
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FeedScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<String>()

    private fun setContent(state: FeedUiState) {
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides Clock.fixed(TestNow, ZoneOffset.UTC)) {
                LiftoffTheme {
                    FeedScreen(
                        uiState = state,
                        onArticleClick = { events += "open:$it" },
                        onToggleBookmark = { events += "bookmark:${it.id}" },
                        onRefresh = { events += "refresh" },
                        onLoadMore = { events += "loadMore" },
                        onRefreshErrorShown = { events += "errorShown" },
                    )
                }
            }
        }
    }

    @Test
    fun showsArticlesAndForwardsClicks() {
        setContent(FeedUiState(articles = SampleArticles.take(2)))

        composeRule.onNodeWithText(SampleArticles[0].title).assertIsDisplayed().performClick()
        composeRule.onAllNodesWithContentDescription("Bookmark")[0].performClick()
        composeRule.onNodeWithText("Example Space · 25 minutes ago").assertIsDisplayed()

        assertEquals(listOf("open:1", "bookmark:1"), events)
    }

    @Test
    fun bookmarkedArticlesOfferRemoval() {
        setContent(FeedUiState(articles = listOf(testArticle(9, isBookmarked = true))))

        composeRule.onAllNodesWithContentDescription("Remove bookmark")[0].performClick()

        assertEquals(listOf("bookmark:9"), events)
    }

    @Test
    fun showsAProgressIndicatorOnColdStart() {
        setContent(FeedUiState(isRefreshing = true))

        composeRule.onNodeWithTag(FeedTestTags.LOADING).assertIsDisplayed()
    }

    @Test
    fun showsAnErrorWithRetryWhenNothingIsCached() {
        setContent(FeedUiState(refreshFailed = true))

        composeRule.onNodeWithText("No connection").assertIsDisplayed()
        composeRule.onNodeWithText("Try again").performClick()

        assertEquals(listOf("refresh"), events)
    }

    @Test
    fun showsAnEmptyState() {
        setContent(FeedUiState())

        composeRule.onNodeWithText("Nothing here yet").assertIsDisplayed()
    }

    @Test
    fun refreshErrorsOverCachedContentShowASnackbar() {
        setContent(FeedUiState(articles = SampleArticles.take(1), refreshFailed = true))

        composeRule.onNodeWithText("Couldn't refresh. Showing saved articles.").assertIsDisplayed()
    }

    @Test
    fun reachingTheEndOfTheListLoadsTheNextPage() {
        setContent(FeedUiState(articles = SampleArticles.take(1), canLoadMore = true))

        composeRule.onNodeWithTag(FeedTestTags.LOADING_MORE).assertIsDisplayed()
        assertEquals(listOf("loadMore"), events)
    }

    @Test
    fun aFailedPageCanBeRetriedFromTheFooter() {
        setContent(FeedUiState(articles = SampleArticles.take(1), canLoadMore = true, loadMoreFailed = true))

        composeRule.onNodeWithText("Couldn't load more. Tap to retry.").performClick()

        assertEquals(listOf("loadMore", "loadMore"), events)
    }

    @Test
    fun pullingDownRefreshes() {
        setContent(FeedUiState(articles = SampleArticles))

        composeRule.onNodeWithTag(FeedTestTags.LIST).performTouchInput { swipeDown() }

        assertTrue("refresh" in events)
    }
}
