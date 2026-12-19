package io.github.mcristoni.liftoff.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.mcristoni.liftoff.core.designsystem.component.ArticleCard
import io.github.mcristoni.liftoff.core.designsystem.component.LiftoffIcons
import io.github.mcristoni.liftoff.core.designsystem.component.MessageState
import io.github.mcristoni.liftoff.core.designsystem.theme.LiftoffTheme
import io.github.mcristoni.liftoff.core.designsystem.theme.LocalClock
import io.github.mcristoni.liftoff.core.testing.TestNow
import io.github.mcristoni.liftoff.core.testing.testArticle
import java.time.Clock
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val clock = Clock.fixed(TestNow, ZoneOffset.UTC)

    @Test
    fun articleCardShowsSourceAgeAndTitle() {
        var clicks = 0
        var bookmarkClicks = 0
        composeRule.setContent {
            CompositionLocalProvider(LocalClock provides clock) {
                LiftoffTheme {
                    ArticleCard(
                        article = testArticle(1, title = "Rover finds layered rock", minutesAgo = 180),
                        onClick = { clicks++ },
                        onToggleBookmark = { bookmarkClicks++ },
                    )
                }
            }
        }

        composeRule.onNodeWithText("Example Space · 3 hours ago").assertIsDisplayed()
        composeRule.onNodeWithText("Rover finds layered rock").performClick()
        composeRule.onNodeWithContentDescription("Bookmark").performClick()

        assertEquals(1, clicks)
        assertEquals(1, bookmarkClicks)
    }

    @Test
    fun messageStateRendersItsAction() {
        composeRule.setContent {
            LiftoffTheme {
                MessageState(
                    icon = LiftoffIcons.CloudOff,
                    title = "Offline",
                    body = "Check your connection",
                    action = { Text("Retry") },
                )
            }
        }

        composeRule.onNodeWithText("Offline").assertIsDisplayed()
        composeRule.onNodeWithText("Check your connection").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertIsDisplayed()
    }

    @Test
    fun lightAndDarkThemesUseDifferentBackgrounds() {
        var light = Color.Unspecified
        var dark = Color.Unspecified
        composeRule.setContent {
            LiftoffTheme(darkTheme = false) { light = MaterialTheme.colorScheme.background }
            LiftoffTheme(darkTheme = true) { dark = MaterialTheme.colorScheme.background }
        }

        composeRule.waitForIdle()
        assertNotEquals(light, dark)
    }
}
