package io.github.mcristoni.liftoff.feature.bookmarks

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.mcristoni.liftoff.core.designsystem.theme.LiftoffTheme
import io.github.mcristoni.liftoff.core.testing.testArticle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookmarksScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<String>()

    private fun setContent(state: BookmarksUiState) {
        composeRule.setContent {
            LiftoffTheme {
                BookmarksScreen(
                    uiState = state,
                    onArticleClick = { events += "open:$it" },
                    onRemoveBookmark = { events += "remove:${it.id}" },
                )
            }
        }
    }

    @Test
    fun listsSavedArticles() {
        setContent(BookmarksUiState.Loaded(listOf(testArticle(3, title = "Saved one", isBookmarked = true))))

        composeRule.onNodeWithText("Saved one").performClick()
        composeRule.onNodeWithContentDescription("Remove bookmark").performClick()

        assertEquals(listOf("open:3", "remove:3"), events)
    }

    @Test
    fun explainsHowToSaveWhenEmpty() {
        setContent(BookmarksUiState.Loaded(emptyList()))

        composeRule.onNodeWithText("No saved articles").assertIsDisplayed()
    }

    @Test
    fun showsNothingButTheTitleWhileLoading() {
        setContent(BookmarksUiState.Loading)

        composeRule.onNodeWithText("Saved").assertIsDisplayed()
        composeRule.onNodeWithText("No saved articles").assertDoesNotExist()
    }
}
