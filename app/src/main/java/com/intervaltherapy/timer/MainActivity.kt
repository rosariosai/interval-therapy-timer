package com.intervaltherapy.timer

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.intervaltherapy.timer.ui.AppTheme
import com.intervaltherapy.timer.ui.FinishScreen
import com.intervaltherapy.timer.ui.LocalStrs
import com.intervaltherapy.timer.ui.SessionScreen
import com.intervaltherapy.timer.ui.SettingsScreen
import com.intervaltherapy.timer.ui.SetupScreen
import com.intervaltherapy.timer.ui.SoftSand
import com.intervaltherapy.timer.ui.Strs

class MainActivity : ComponentActivity() {

    private val vm: TimerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val loaded by vm.settings.collectAsState()
            val settings = loaded
            if (settings == null) {
                // Stored settings are still loading (a few milliseconds): show the neutral background.
                Box(Modifier.fillMaxSize().background(SoftSand))
            } else {
                val strs = remember(settings.language) { Strs(settings.language) }
                val screen by vm.screen.collectAsState()
                val session by vm.session.collectAsState()
                val summary by vm.summary.collectAsState()

                // Keep the display on while a session is running.
                LaunchedEffect(screen) {
                    if (screen == Screen.SESSION) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                AppTheme(dark = settings.darkTheme, palette = settings.palette) {
                    CompositionLocalProvider(LocalStrs provides strs) {
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                            Crossfade(targetState = screen, animationSpec = tween(250), label = "screen") { target ->
                                when (target) {
                                    Screen.SETUP -> SetupScreen(settings, vm)
                                    Screen.SESSION -> SessionScreen(vm, session)
                                    Screen.FINISH -> FinishScreen(settings, summary, vm)
                                    Screen.SETTINGS -> SettingsScreen(settings, vm)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        super.onDestroy()
    }
}
