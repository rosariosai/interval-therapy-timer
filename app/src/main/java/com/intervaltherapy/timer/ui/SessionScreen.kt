package com.intervaltherapy.timer.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intervaltherapy.timer.Phase
import com.intervaltherapy.timer.SessionState
import com.intervaltherapy.timer.TimerViewModel
import kotlin.math.ceil
import kotlin.math.min

@Composable
fun SessionScreen(vm: TimerViewModel, state: SessionState) {
    val S = LocalStrs.current
    val x = LocalExtras.current
    val scheme = MaterialTheme.colorScheme

    var showStop by remember { mutableStateOf(false) }
    var wasPausedBeforeDialog by remember { mutableStateOf(false) }

    fun askToStop() {
        wasPausedBeforeDialog = state.paused
        vm.setPaused(true)
        showStop = true
    }
    BackHandler { askToStop() }

    // Colours follow the phase and cross-fade over 300 ms.
    val bgTarget = when (state.phase) {
        Phase.READY -> scheme.background
        Phase.EXERCISE -> x.exerciseSurface
        Phase.PAUSE -> x.pauseSurface
    }
    val accentTarget = when (state.phase) {
        Phase.READY -> x.brandTeal
        Phase.EXERCISE -> x.exercise
        Phase.PAUSE -> x.pause
    }
    val inkTarget = when (state.phase) {
        Phase.READY -> scheme.onBackground
        Phase.EXERCISE -> x.exerciseText
        Phase.PAUSE -> x.pauseText
    }
    val spec = tween<Color>(300, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))
    val bg by animateColorAsState(bgTarget, spec, label = "bg")
    val accent by animateColorAsState(accentTarget, spec, label = "accent")
    val ink by animateColorAsState(inkTarget, spec, label = "ink")

    val phaseLabel = when (state.phase) {
        Phase.READY -> S.getReady
        Phase.EXERCISE -> S.exercise
        Phase.PAUSE -> S.pausePhase
    }
    val seconds = ceil(state.remainingMs / 1000.0).toInt().coerceAtLeast(0)
    val phaseProgress = if (state.phaseMs > 0) state.remainingMs.toFloat() / state.phaseMs else 0f
    val sessionProgress = if (state.totalMs > 0) (state.elapsedMs.toFloat() / state.totalMs).coerceIn(0f, 1f) else 0f

    Column(
        Modifier
            .fillMaxSize()
            .background(bg)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // ---- Phase label + cycle ----
        Spacer(Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        ) {
            val phaseIcon = when (state.phase) {
                Phase.EXERCISE -> Icons.Filled.MonitorHeart
                Phase.PAUSE -> Icons.Filled.SelfImprovement
                Phase.READY -> null
            }
            if (phaseIcon != null) {
                Icon(phaseIcon, contentDescription = null, tint = ink, modifier = Modifier.size(40.dp))
                Spacer(Modifier.width(12.dp))
            }
            Text(
                phaseLabel,
                style = timerStyle(40),
                color = ink,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            if (state.phase == Phase.READY) " " else S.cycleXofY(state.cycle, state.totalCycles),
            style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
            color = ink,
        )
        Text(
            if (state.paused) S.paused else " ",
            style = MaterialTheme.typography.titleMedium,
            color = ink,
        )

        // ---- Ring ----
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val ringSize = min(maxWidth.value, maxHeight.value).dp
            TimerRing(
                progress = phaseProgress,
                color = accent,
                track = accent.copy(alpha = 0.22f),
                modifier = Modifier
                    .size(ringSize)
                    .semantics { contentDescription = S.secondsRemaining(seconds) },
                stroke = 22.dp,
            ) {
                val digits = seconds.toString().length
                val fontSize = (ringSize.value * (if (digits >= 3) 0.30f else 0.42f)).toInt()
                Text(
                    seconds.toString(),
                    style = timerStyle(fontSize),
                    color = ink,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        // ---- Whole-session progress ----
        Column(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .semantics { contentDescription = S.sessionProgress((sessionProgress * 100).toInt()) },
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(sessionProgress)
                        .background(accent),
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    S.duration((state.elapsedMs / 1000).toInt()),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = ink,
                )
                Text(
                    S.duration((state.totalMs / 1000).toInt()),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = ink,
                )
            }
        }

        // ---- Controls ----
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Top,
        ) {
            ControlButton(
                label = if (state.paused) S.resumeButton else S.pauseButton,
                ink = ink,
            ) {
                RoundIconButton(
                    icon = if (state.paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = if (state.paused) S.resumeButton else S.pauseButton,
                    onTap = vm::togglePause,
                    size = 88.dp,
                    iconSize = 44.dp,
                    container = scheme.secondaryContainer,
                    content = scheme.onSecondaryContainer,
                    border = ink,
                )
            }
            ControlButton(label = S.stopButton, ink = ink) {
                RoundIconButton(
                    icon = Icons.Filled.Stop,
                    contentDescription = S.stopButton,
                    onTap = { askToStop() },
                    size = 88.dp,
                    iconSize = 44.dp,
                    container = x.card,
                    content = scheme.error,
                    border = scheme.error,
                )
            }
        }
    }

    if (showStop) {
        AlertDialog(
            onDismissRequest = {
                showStop = false
                vm.setPaused(wasPausedBeforeDialog)
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = x.card,
            title = { Text(S.stopTitle, style = MaterialTheme.typography.headlineSmall) },
            text = { Text(S.stopBody, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showStop = false
                        vm.stopSession()
                    },
                    modifier = Modifier.height(52.dp),
                ) { Text(S.stopConfirm, style = MaterialTheme.typography.titleMedium, color = scheme.error) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showStop = false
                        vm.setPaused(wasPausedBeforeDialog)
                    },
                    modifier = Modifier.height(52.dp),
                ) { Text(S.stopCancel, style = MaterialTheme.typography.titleMedium) }
            },
        )
    }
}

@Composable
private fun ControlButton(label: String, ink: Color, button: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        button()
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.titleMedium, color = ink)
    }
}
