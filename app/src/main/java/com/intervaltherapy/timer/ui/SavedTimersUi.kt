package com.intervaltherapy.timer.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.draw.drawBehind
import androidx.compose.material3.Icon
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.intervaltherapy.timer.TimerViewModel
import com.intervaltherapy.timer.data.AppSettings
import com.intervaltherapy.timer.data.SaveResult

private sealed interface Dlg {
    data object SaveNew : Dlg
    data class Rename(val old: String) : Dlg
    data class Delete(val name: String) : Dlg
    data class Replace(val name: String) : Dlg
}

private val DlgSaver = Saver<Dlg?, List<String>>(
    save = { d ->
        when (d) {
            null -> listOf("")
            Dlg.SaveNew -> listOf("n")
            is Dlg.Rename -> listOf("r", d.old)
            is Dlg.Delete -> listOf("d", d.name)
            is Dlg.Replace -> listOf("p", d.name)
        }
    },
    restore = { l ->
        when (l[0]) {
            "n" -> Dlg.SaveNew
            "r" -> Dlg.Rename(l[1])
            "d" -> Dlg.Delete(l[1])
            "p" -> Dlg.Replace(l[1])
            else -> null
        }
    },
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SavedTimersSection(settings: AppSettings, vm: TimerViewModel) {
    val S = LocalStrs.current
    var dlg by rememberSaveable(stateSaver = DlgSaver) { mutableStateOf<Dlg?>(null) }
    var menuFor by rememberSaveable { mutableStateOf<String?>(null) }
    val timers = settings.savedTimers

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (timers.isEmpty()) {
            // Empty state: a calm dashed prompt instead of an empty row.
            val ink = LocalExtras.current.accentInk
            Box(
                Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .dashedBorder(ink, 24.dp)
                    .combinedClickable(role = Role.Button, onClick = { dlg = Dlg.SaveNew })
                    .padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) { Text(S.saveRoutine, style = MaterialTheme.typography.titleMedium, color = ink) }
        } else {
            Text(S.savedTimers, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (t in timers) {
                    val selected = t.name.equals(settings.selectedTimer, ignoreCase = true)
                    val shape = RoundedCornerShape(24.dp)
                    Box {
                        Row(
                            Modifier
                                .heightIn(min = 48.dp)
                                .widthIn(min = 48.dp)
                                .clip(shape)
                                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                .border(1.dp, LocalExtras.current.accentInk, shape),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .heightIn(min = 48.dp)
                                    .combinedClickable(
                                        role = Role.Button,
                                        onLongClickLabel = S.moreOptions,
                                        onClick = { vm.selectTimer(t.name) },
                                        onLongClick = { menuFor = t.name },
                                    )
                                    .padding(start = 18.dp, end = if (selected) 6.dp else 18.dp)
                                    .semantics { contentDescription = S.loadTimer(t.name); this.selected = selected },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    t.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                            if (selected) {
                                // Visible menu button next to the active chip (long-press still works).
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .clickable(role = Role.Button, onClickLabel = S.moreOptions) { menuFor = t.name }
                                        .semantics { contentDescription = S.moreFor(t.name) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                        DropdownMenu(expanded = menuFor == t.name, onDismissRequest = { menuFor = null }) {
                            DropdownMenuItem(
                                text = { Text(S.rename) },
                                leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                                onClick = { menuFor = null; dlg = Dlg.Rename(t.name) },
                            )
                            DropdownMenuItem(
                                text = { Text(S.delete) },
                                leadingIcon = { Icon(Icons.Filled.Delete, contentDescription = null) },
                                onClick = { menuFor = null; dlg = Dlg.Delete(t.name) },
                            )
                        }
                    }
                }
            }
            if (settings.isModified) {
                // Contextual bar: only shown when the numbers differ from the loaded timer.
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(onClick = vm::updateSelectedTimer, shape = RoundedCornerShape(50), modifier = Modifier.heightIn(min = 48.dp)) { Text(S.update) }
                    TextButton(onClick = { dlg = Dlg.SaveNew }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(S.saveAsNew, color = LocalExtras.current.accentInk)
                    }
                }
            } else {
                TextButton(onClick = { dlg = Dlg.SaveNew }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(S.saveAs, color = LocalExtras.current.accentInk)
                }
            }
        }
    }

    fun errorText(r: SaveResult): String? = when (r) {
        SaveResult.BadName -> S.errNameEmpty
        SaveResult.TooLong -> S.errNameTooLong
        SaveResult.Full -> S.errFull
        else -> null
    }

    when (val d = dlg) {
        null -> {}
        is Dlg.SaveNew -> NameDialog(
            title = S.saveAs,
            initial = "",
            onDismiss = { dlg = null },
            onConfirm = { name ->
                when (val r = vm.saveTimerAs(name)) {
                    is SaveResult.Ok -> { dlg = null; null }
                    is SaveResult.Duplicate -> { dlg = Dlg.Replace(r.existing); null }
                    else -> errorText(r)
                }
            },
        )
        is Dlg.Rename -> NameDialog(
            title = S.rename,
            initial = d.old,
            onDismiss = { dlg = null },
            onConfirm = { name ->
                when (val r = vm.renameTimer(d.old, name)) {
                    is SaveResult.Ok -> { dlg = null; null }
                    is SaveResult.Duplicate -> S.errNameUsed
                    else -> errorText(r)
                }
            },
        )
        is Dlg.Delete -> AlertDialog(
            onDismissRequest = { dlg = null },
            title = { Text(S.deleteTimerTitle(d.name)) },
            confirmButton = { Button(onClick = { vm.deleteTimer(d.name); dlg = null }, shape = RoundedCornerShape(50), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError), modifier = Modifier.heightIn(min = 48.dp)) { Text(S.delete) } },
            dismissButton = { TextButton(onClick = { dlg = null }) { Text(S.cancel) } },
        )
        is Dlg.Replace -> AlertDialog(
            onDismissRequest = { dlg = null },
            title = { Text(S.overwriteTitle(d.name)) },
            confirmButton = { Button(onClick = { vm.overwriteTimer(d.name); dlg = null }, shape = RoundedCornerShape(50), modifier = Modifier.heightIn(min = 48.dp)) { Text(S.replace) } },
            dismissButton = { TextButton(onClick = { dlg = null }) { Text(S.cancel) } },
        )
    }
}

/** [onConfirm] returns an error text to show in the dialog, or null when it handled the result. */
@Composable
private fun NameDialog(title: String, initial: String, onDismiss: () -> Unit, onConfirm: (String) -> String?) {
    val S = LocalStrs.current
    var text by rememberSaveable { mutableStateOf(initial) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; error = null },
                    label = { Text(S.timerName) },
                    singleLine = true,
                    isError = error != null,
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
                Text(S.namePrivacyTip, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
        },
        confirmButton = { Button(onClick = { error = onConfirm(text) }, shape = RoundedCornerShape(50), modifier = Modifier.heightIn(min = 48.dp)) { Text(S.save) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(S.cancel) } },
    )
}

/** Dashed rounded outline, used for the empty-state prompt. */
private fun Modifier.dashedBorder(color: androidx.compose.ui.graphics.Color, radius: androidx.compose.ui.unit.Dp): Modifier = this.drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius.toPx()),
        style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
        ),
    )
}
