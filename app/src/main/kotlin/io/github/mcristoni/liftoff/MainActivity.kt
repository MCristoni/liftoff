package io.github.mcristoni.liftoff

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import dagger.hilt.android.AndroidEntryPoint
import io.github.mcristoni.liftoff.core.designsystem.theme.LiftoffTheme
import io.github.mcristoni.liftoff.core.designsystem.theme.LocalClock
import io.github.mcristoni.liftoff.ui.LiftoffApp
import java.time.Clock
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var clock: Clock

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalClock provides clock) {
                LiftoffTheme {
                    LiftoffApp()
                }
            }
        }
    }
}
