package io.github.mcristoni.liftoff.feature.article

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.mcristoni.liftoff.core.testing.testArticle
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf

@RunWith(AndroidJUnit4::class)
class ExternalActionsTest {

    private val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()

    @Test
    fun opensTheArticleUrlInACustomTab() {
        activity.openInCustomTab("https://example.com/articles/1")

        val intent = shadowOf(activity).nextStartedActivity
        assertEquals(Intent.ACTION_VIEW, intent.action)
        assertEquals("https://example.com/articles/1", intent.dataString)
    }

    @Test
    fun sharesTitleAndLink() {
        activity.shareArticle(testArticle(3, title = "Hello orbit"))

        val chooser = shadowOf(activity).nextStartedActivity
        assertEquals(Intent.ACTION_CHOOSER, chooser.action)
        @Suppress("DEPRECATION")
        val send = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
        assertEquals("Hello orbit\nhttps://example.com/articles/3", send.getStringExtra(Intent.EXTRA_TEXT))
    }
}
