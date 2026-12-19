package io.github.mcristoni.liftoff

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.github.mcristoni.liftoff.core.testing.SampleArticles
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** End-to-end navigation through the real activity, ViewModels and Hilt graph. */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LiftoffAppTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val first = SampleArticles[0]
    private val notSaved = SampleArticles[0]
    private val saved = SampleArticles[1]

    @Test
    fun opensAnArticleAndComesBackToTheFeed() {
        composeRule.onNodeWithText(first.title).performClick()

        composeRule.onNodeWithText("Read on ${first.newsSite}").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Saved").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Saved").assertIsDisplayed()
    }

    @Test
    fun bookmarkingAnArticleAddsItToTheSavedTab() {
        composeRule.onNodeWithText("Saved").performClick()
        composeRule.onNodeWithText(saved.title).assertIsDisplayed()
        composeRule.onNodeWithText(notSaved.title).assertDoesNotExist()

        composeRule.onNodeWithText("Latest").performClick()
        composeRule.onNodeWithText(notSaved.title).performClick()
        composeRule.onNodeWithContentDescription("Bookmark").performClick()
        composeRule.onNodeWithContentDescription("Remove bookmark").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Saved").performClick()
        composeRule.onNodeWithText(notSaved.title).assertIsDisplayed()
    }

    @Test
    fun opensAnArticleFromTheSavedTab() {
        composeRule.onNodeWithText("Saved").performClick()
        composeRule.onNodeWithText(saved.title).performClick()

        composeRule.onNodeWithText("Read on ${saved.newsSite}").performScrollTo().assertIsDisplayed()
    }
}
