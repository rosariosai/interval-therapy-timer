package com.intervaltherapy.timer.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.intervaltherapy.timer.TimerViewModel
import com.intervaltherapy.timer.data.AppSettings
import com.intervaltherapy.timer.data.FinalSound
import com.intervaltherapy.timer.data.Lang
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.clip
import com.intervaltherapy.timer.data.Palette

@Composable
fun SettingsScreen(settings: AppSettings, vm: TimerViewModel) {
    val S = LocalStrs.current
    val context = LocalContext.current
    BackHandler { vm.backToSetup() }

    val previewPlaying by vm.sound.previewPlaying.collectAsState()

    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            keepAccess(context, uri)
            vm.setCustomAudio(uri.toString(), displayName(context, uri))
        }
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            keepAccess(context, uri)
            vm.setLogo(uri.toString())
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        // ---- Top bar ----
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = vm::backToSetup, modifier = Modifier.size(56.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = S.back,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                S.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---- Language ----
            AppCard(Modifier.fillMaxWidth()) {
                SectionTitle(S.language)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LangChoice("English", settings.language == Lang.EN, Modifier.weight(1f)) { vm.setLanguage(Lang.EN) }
                    LangChoice("Italiano", settings.language == Lang.IT, Modifier.weight(1f)) { vm.setLanguage(Lang.IT) }
                }
            }

            // ---- Volume + vibration ----
            AppCard(Modifier.fillMaxWidth()) {
                SectionTitle(S.volume)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = LocalExtras.current.accentInk)
                    Slider(
                        value = settings.volume,
                        onValueChange = vm::setVolume,
                        onValueChangeFinished = vm::previewBeep,
                        valueRange = 0f..1f,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .padding(horizontal = 8.dp),
                    )
                    Text(
                        "${(settings.volume * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                        modifier = Modifier.width(56.dp),
                    )
                }
                SwitchRow(S.vibration, settings.vibration, vm::setVibration)
            }

            // ---- Final sound ----
            AppCard(Modifier.fillMaxWidth()) {
                SectionTitle(S.finalSound)
                SoundOption(S.soundChime, settings.finalSound == FinalSound.CHIME) { vm.setFinalSound(FinalSound.CHIME) }
                SoundOption(S.soundTriple, settings.finalSound == FinalSound.TRIPLE) { vm.setFinalSound(FinalSound.TRIPLE) }
                SoundOption(S.soundVoice, settings.finalSound == FinalSound.VOICE) { vm.setFinalSound(FinalSound.VOICE) }
                SoundOption(S.soundCustom, settings.finalSound == FinalSound.CUSTOM) { vm.setFinalSound(FinalSound.CUSTOM) }
                Spacer(Modifier.size(8.dp))
                OutlinedButton(
                    onClick = vm::testFinalSound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(50),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(S.testSound, style = MaterialTheme.typography.titleSmall)
                }
            }

            // ---- Custom audio ----
            AppCard(Modifier.fillMaxWidth()) {
                SectionTitle(S.customAudio)
                Text(
                    settings.customAudioName ?: S.noFile,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { audioPicker.launch(arrayOf("audio/*")) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp),
                        shape = RoundedCornerShape(50),
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(S.chooseFile, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (settings.customAudioUri != null) {
                        RoundIconButton(
                            icon = if (previewPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (previewPlaying) S.stopPreview else S.preview,
                            onTap = {
                                vm.togglePreview { Toast.makeText(context, S.audioError, Toast.LENGTH_SHORT).show() }
                            },
                            size = 56.dp,
                            iconSize = 30.dp,
                        )
                        RoundIconButton(
                            icon = Icons.Filled.Close,
                            contentDescription = S.removeFile,
                            onTap = { vm.setCustomAudio(null, null) },
                            size = 56.dp,
                            iconSize = 28.dp,
                            container = LocalExtras.current.cardInner,
                            content = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // ---- Logo ----
            AppCard(Modifier.fillMaxWidth()) {
                SectionTitle(S.appLogo)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AppLogo(settings.logoUri, 72.dp, description = S.logoPreview)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { imagePicker.launch(arrayOf("image/*")) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp),
                            shape = RoundedCornerShape(50),
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(S.chooseImage, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (settings.logoUri != null) {
                            OutlinedButton(
                                onClick = { vm.setLogo(null) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp),
                                shape = RoundedCornerShape(50),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(S.resetLogo, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // ---- Final message, countdown, theme ----
            AppCard(Modifier.fillMaxWidth()) {
                SectionTitle(S.finalMessage)
                OutlinedTextField(
                    value = settings.finalMessage,
                    onValueChange = vm::setFinalMessage,
                    placeholder = { Text(S.defaultMessage) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    maxLines = 3,
                )
                Spacer(Modifier.size(8.dp))
                SwitchRow(S.getReadyToggle, settings.getReady, vm::setGetReady)
                SwitchRow(S.restAfterLastToggle, settings.restAfterLast, vm::setRestAfterLast)
                SwitchRow(S.darkTheme, settings.darkTheme, vm::setDark)
                PaletteRow(settings.palette, vm::setPalette)
            }
            Spacer(Modifier.size(8.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(bottom = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun LangChoice(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier
            .heightIn(min = 56.dp)
            .background(
                if (selected) scheme.primary else LocalExtras.current.cardInner,
                RoundedCornerShape(50),
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = if (selected) scheme.onPrimary else scheme.onSurface,
        )
    }
}

@Composable
private fun SoundOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(end = 12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Switch(checked = checked, onCheckedChange = null)
    }
}

private fun keepAccess(context: Context, uri: Uri) {
    try {
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    } catch (e: Exception) {
        // Not every provider offers persistable grants; the URI still works for this session.
    }
}

private fun displayName(context: Context, uri: Uri): String? = try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    } ?: uri.lastPathSegment
} catch (e: Exception) {
    uri.lastPathSegment
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun PaletteRow(selected: Palette, onSelect: (Palette) -> Unit) {
    val S = LocalStrs.current
    Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(S.colourSet, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.size(8.dp))
        androidx.compose.foundation.layout.FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val items = listOf(
                Palette.TEAL to S.paletteClassic, Palette.LAZIO to S.paletteLazio, Palette.ROMA to S.paletteRoma,
                Palette.LINEN to S.paletteLinen, Palette.MIST to S.paletteMist,
            )
            for ((p, name) in items) {
                val on = p == selected
                val shape = RoundedCornerShape(24.dp)
                val (fill, accent) = paletteSwatch(p)
                Row(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .background(if (on) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .border(if (on) 2.dp else 1.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape)
                        .selectable(selected = on, role = Role.RadioButton, onClick = { onSelect(p) })
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(Modifier.size(width = 30.dp, height = 18.dp)) {
                        Box(Modifier.size(18.dp).clip(androidx.compose.foundation.shape.CircleShape).background(fill).border(1.dp, MaterialTheme.colorScheme.outlineVariant, androidx.compose.foundation.shape.CircleShape))
                        Box(Modifier.padding(start = 12.dp).size(18.dp).clip(androidx.compose.foundation.shape.CircleShape).background(accent).border(1.dp, MaterialTheme.colorScheme.outlineVariant, androidx.compose.foundation.shape.CircleShape))
                    }
                    Text(
                        name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (on) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
