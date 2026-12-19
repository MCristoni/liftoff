package io.github.mcristoni.liftoff.feature.article

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import io.github.mcristoni.liftoff.core.model.Article

internal fun Context.openInCustomTab(url: String) {
    try {
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
            .launchUrl(this, url.toUri())
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.feature_article_no_browser, Toast.LENGTH_SHORT).show()
    }
}

internal fun Context.shareArticle(article: Article) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, article.title)
        putExtra(Intent.EXTRA_TEXT, "${article.title}\n${article.url}")
    }
    startActivity(Intent.createChooser(send, null))
}
