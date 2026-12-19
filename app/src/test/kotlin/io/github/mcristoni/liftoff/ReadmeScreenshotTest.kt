package io.github.mcristoni.liftoff

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.test.FakeImageLoaderEngine
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.github.mcristoni.liftoff.core.testing.SampleArticles
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Produces the images in docs/screenshots. Run `./gradlew recordRoborazziDebug`
 * to refresh them; during a normal test run the captures are skipped.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ReadmeScreenshotTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val fakeImages = FakeImagesRule()

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    @Config(qualifiers = "+night")
    fun feedDark() = capture("feed_dark")

    @Test
    @Config(qualifiers = "+notnight")
    fun feedLight() = capture("feed_light")

    @Test
    @Config(qualifiers = "+night")
    fun articleDark() {
        composeRule.onNodeWithText(SampleArticles[1].title).performClick()
        capture("article_dark")
    }

    @Test
    @Config(qualifiers = "+night")
    fun savedDark() {
        composeRule.onNodeWithText("Saved").performClick()
        capture("saved_dark")
    }

    private fun capture(name: String) {
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("../docs/screenshots/$name.png")
    }
}

class FakeImagesRule : ExternalResource() {
    @OptIn(DelicateCoilApi::class)
    override fun before() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = FakeImageLoaderEngine.Builder()
            .apply {
                SampleArticles.forEach { article ->
                    intercept(article.imageUrl!!, spaceArt(seed = article.id.toInt()).asImage())
                }
            }
            .build()
        SingletonImageLoader.setUnsafe(ImageLoader.Builder(context).components { add(engine) }.build())
    }

    @OptIn(DelicateCoilApi::class)
    override fun after() {
        SingletonImageLoader.reset()
    }
}
