package io.github.mcristoni.liftoff.feature.article

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.mcristoni.liftoff.core.designsystem.theme.LiftoffTheme
import io.github.mcristoni.liftoff.core.designsystem.theme.LocalClock
import io.github.mcristoni.liftoff.core.testing.TestNow
import io.github.mcristoni.liftoff.core.testing.testArticle
import java.time.Clock
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en-rUS")
class ArticleScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<String>()
    private val article = testArticle(7, title = "Booster lands on the drone ship", minutesAgo = 60)

    private fun setContent(state: ArticleUiState) {
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides Clock.fixed(TestNow, ZoneOffset.UTC)) {
                LiftoffTheme {
                    ArticleScreen(
                        uiState = state,
                        onBack = { events += "back" },
                        onToggleBookmark = { events += "bookmark" },
                        onOpenInBrowser = { events += "open:$it" },
                        onShare = { events += "share:${it.id}" },
                    )
                }
            }
        }
    }

    @Test
    fun showsTheArticleDetails() {
        setContent(ArticleUiState.Success(article))

        composeRule.onNodeWithText("Booster lands on the drone ship").assertIsDisplayed()
        composeRule.onNodeWithText("By Jane Doe").assertIsDisplayed()
        composeRule.onNodeWithText("Summary for article 7.").assertIsDisplayed()
        composeRule.onNodeWithText("Example Space · Dec 18, 2026", substring = true).assertExists()
    }

    @Test
    fun forwardsEveryAction() {
        setContent(ArticleUiState.Success(article))

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithContentDescription("Share").performClick()
        composeRule.onNodeWithContentDescription("Bookmark").performClick()
        composeRule.onNodeWithText("Read on Example Space").performScrollTo().performClick()

        assertEquals(listOf("back", "share:7", "bookmark", "open:https://example.com/articles/7"), events)
    }

    @Test
    fun hidesAuthorsAndSummaryWhenMissing() {
        setContent(ArticleUiState.Success(article.copy(authors = emptyList(), summary = " ")))

        composeRule.onNodeWithText("By", substring = true).assertDoesNotExist()
    }

    @Test
    fun showsANotFoundMessage() {
        setContent(ArticleUiState.NotFound)

        composeRule.onNodeWithText("Article not available").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Share").assertDoesNotExist()
    }

    @Test
    fun showsOnlyTheBackButtonWhileLoading() {
        setContent(ArticleUiState.Loading)

        composeRule.onNodeWithContentDescription("Back").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Bookmark").assertDoesNotExist()
    }
}
