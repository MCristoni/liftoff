package io.github.mcristoni.liftoff.core.designsystem.component

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import io.github.mcristoni.liftoff.core.designsystem.theme.LocalClock
import java.time.Instant

/** "5 minutes ago", "Yesterday", "Dec 3"... localized by the platform. */
@Composable
fun relativeTimeText(instant: Instant): String = DateUtils.getRelativeTimeSpanString(
    instant.toEpochMilli(),
    LocalClock.current.millis(),
    DateUtils.MINUTE_IN_MILLIS,
).toString()
