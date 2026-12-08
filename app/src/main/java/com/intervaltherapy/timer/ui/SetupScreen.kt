package com.intervaltherapy.timer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.intervaltherapy.timer.TimerViewModel
import com.intervaltherapy.timer.data.AppSettings
import com.intervaltherapy.timer.data.Limits

@Composable
fun SetupScreen(settings: AppSettings, vm: TimerViewModel) {
    val S = LocalStrs.current
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        // ---- Top app bar ----
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLogo(settings.logoUri, 48.dp)
            Spacer(Modifier.width(12.dp))
            Text(
                S.appTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() },
            )
            IconButton(onClick = vm::toggleSound, modifier = Modifier.size(52.dp)) {
                Icon(
                    if (settings.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    contentDescription = if (settings.soundEnabled) S.soundOn else S.soundOff,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp),
                )
            }
            IconButton(onClick = vm::openSettings, modifier = Modifier.size(52.dp)) {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = S.settings,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        // ---- Content ----
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ParamCard(
                icon = Icons.Filled.Repeat,
                label = S.cycles,
                value = settings.cycles,
                unit = S.unitTimes,
                min = Limits.CYCLES_MIN,
                max = Limits.CYCLES_MAX,
                onDelta = vm::adjustCycles,
            )
            ParamCard(
                icon = Icons.Filled.FitnessCenter,
                label = S.exerciseSeconds,
                value = settings.exerciseSec,
                unit = S.unitSeconds,
                min = Limits.EXERCISE_MIN,
                max = Limits.EXERCISE_MAX,
                onDelta = vm::adjustExercise,
            )
            ParamCard(
                icon = Icons.Filled.Pause,
                label = S.pauseSeconds,
                value = settings.pauseSec,
                unit = S.unitSeconds,
                min = Limits.PAUSE_MIN,
                max = Limits.PAUSE_MAX,
                onDelta = vm::adjustPause,
            )

            Text(
                S.totalTime(settings.totalSeconds),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )

            SoundLegend()
            Spacer(Modifier.height(4.dp))
        }

        // ---- START ----
        PillButton(
            text = S.start,
            icon = Icons.Filled.PlayArrow,
            onClick = vm::startSession,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 16.dp)
                .height(72.dp),
        )
    }
}

@Composable
private fun ParamCard(
    icon: ImageVector,
    label: String,
    value: Int,
    unit: String,
    min: Int,
    max: Int,
    onDelta: (Int) -> Unit,
) {
    val S = LocalStrs.current
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RepeatButton(
                icon = Icons.Filled.Remove,
                contentDescription = S.decrease(label),
                enabled = value > min,
                onStep = { m -> onDelta(-m) },
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    value.toString(),
                    style = timerStyle(52),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { contentDescription = "$label: $value $unit" },
                )
                Text(unit, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RepeatButton(
                icon = Icons.Filled.Add,
                contentDescription = S.increase(label),
                enabled = value < max,
                onStep = { m -> onDelta(m) },
            )
        }
    }
}

@Composable
private fun SoundLegend() {
    val S = LocalStrs.current
    val x = LocalExtras.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(x.cardInner)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendRow(x.exercise, S.legendExercise)
        LegendRow(x.pause, S.legendPause)
        LegendRow(x.brandTeal, S.legendFinal)
    }
}

@Composable
private fun LegendRow(dot: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(dot),
        )
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
