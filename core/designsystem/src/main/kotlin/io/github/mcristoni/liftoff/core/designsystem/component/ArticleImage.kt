package io.github.mcristoni.liftoff.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

/** News sites publish mostly 16:9 lead images; cropping everything to it keeps the list even. */
const val ARTICLE_IMAGE_ASPECT_RATIO = 16f / 9f

@Composable
fun ArticleImage(
    url: String?,
    modifier: Modifier = Modifier,
) {
    val placeholder = rememberPlaceholderPainter()
    AsyncImage(
        model = url,
        contentDescription = null,
        placeholder = placeholder,
        error = placeholder,
        fallback = placeholder,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

@Composable
private fun rememberPlaceholderPainter(): Painter {
    val start = MaterialTheme.colorScheme.surfaceContainerHigh
    val end = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    return remember(start, end) { BrushPainter(Brush.linearGradient(listOf(start, end))) }
}
