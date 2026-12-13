package com.intervaltherapy.timer.ui

import androidx.compose.foundation.background
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.filled.MonitorHeart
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.intervaltherapy.timer.TimerViewModel
import com.intervaltherapy.timer.data.AppSettings
import com.intervaltherapy.timer.data.Duration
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
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLogo(settings.logoUri, 40.dp)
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SavedTimersSection(settings, vm)
            if (settings.minutesMode) {
                ParamCard(
                    icon = Icons.Filled.Repeat,
                    label = S.minutesLabel,
                    value = settings.targetMinutes,
                    unit = S.unitMinutes,
                    min = Duration.MINUTES_MIN,
                    max = Duration.MINUTES_MAX,
                    onDelta = vm::adjustMinutes,
                    trailing = { ModeToggle(settings.minutesMode, vm::setMinutesMode) },
                    footer = {
                        Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                S.cyclesResult(settings.cycles),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (settings.totalSeconds != settings.targetMinutes * 60) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    S.minutesNote(settings.totalSeconds, settings.targetMinutes),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    },
                )
            } else {
                ParamCard(
                    icon = Icons.Filled.Repeat,
                    label = S.cycles,
                    value = settings.cycles,
                    unit = S.unitTimes,
                    min = Limits.CYCLES_MIN,
                    max = Limits.CYCLES_MAX,
                    onDelta = vm::adjustCycles,
                    trailing = { ModeToggle(settings.minutesMode, vm::setMinutesMode) },
                )
            }
            ParamCard(
                icon = Icons.Filled.MonitorHeart,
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
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(vertical = 10.dp),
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
    trailing: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
) {
    val S = LocalStrs.current
    AppCard(Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = LocalExtras.current.accentInk, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (trailing != null) {
                Spacer(Modifier.weight(1f))
                trailing()
            }
        }
        Spacer(Modifier.height(4.dp))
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
                size = 52.dp,
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.semantics { contentDescription = "$label: $value $unit" },
            ) {
                Text(value.toString(), style = timerStyle(46), color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.width(8.dp))
                Text(
                    unit,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            RepeatButton(
                icon = Icons.Filled.Add,
                contentDescription = S.increase(label),
                enabled = value < max,
                onStep = { m -> onDelta(m) },
                size = 52.dp,
            )
        }
        footer?.invoke()
    }
}

@Composable
private fun SoundLegend() {
    val S = LocalStrs.current
    val x = LocalExtras.current
    var open by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(x.cardInner),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(role = Role.Button) { open = !open }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(S.soundsLegendTitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Icon(
                if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (open) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LegendRow(x.exercise, S.legendExercise)
                LegendRow(x.pause, S.legendPause)
                LegendRow(x.brandTeal, S.legendFinal)
            }
        }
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

@Composable
private fun ModeToggle(minutesMode: Boolean, onChange: (Boolean) -> Unit) {
    val S = LocalStrs.current
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ModeChip(S.modeCycles, !minutesMode, Modifier) { onChange(false) }
        ModeChip(S.modeMinutes, minutesMode, Modifier) { onChange(true) }
    }
}

@Composable
private fun ModeChip(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier
            .heightIn(min = 48.dp)
            .widthIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
            .border(1.dp, LocalExtras.current.accentInk, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
