package com.intervaltherapy.timer.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 24dp rounded card with a soft shadow. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    padding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = LocalExtras.current.card,
        shadowElevation = 3.dp,
    ) {
        Column(Modifier.padding(padding), content = content)
    }
}

/** Full-width pill button, at least 64dp high. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    container: Color = MaterialTheme.colorScheme.primary,
    content: Color = MaterialTheme.colorScheme.onPrimary,
    border: Color? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        border = border?.let { androidx.compose.foundation.BorderStroke(2.dp, it) },
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 28.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.size(10.dp))
        }
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

/** Circular icon button (tap). */
@Composable
fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    container: Color = MaterialTheme.colorScheme.primary,
    content: Color = MaterialTheme.colorScheme.onPrimary,
    border: Color? = null,
    iconSize: Dp = 32.dp,
) {
    // The caller's lambda can change on every recomposition (the session timer recomposes every 50 ms).
    // Keying pointerInput on it restarted the gesture and cancelled taps while the timer ran.
    val currentOnTap by rememberUpdatedState(onTap)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(container)
            .then(if (border != null) Modifier.border(2.dp, border, CircleShape) else Modifier)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                this.contentDescription = contentDescription
                onClick { currentOnTap(); true }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    val up = waitForUpOrCancellation()
                    if (up != null) currentOnTap()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(iconSize))
    }
}

/**
 * Circular – / + stepper. Tap = one step. Press and hold = repeats, getting faster.
 * [onStep] receives the number of units to move (1, then 5 and 10 when held long).
 */
@Composable
fun RepeatButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onStep: (Int) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 60.dp,
) {
    val scope = rememberCoroutineScope()
    val step by rememberUpdatedState(onStep)
    var pressed by remember { mutableStateOf(false) }
    val base = MaterialTheme.colorScheme.primary
    val bg = when {
        !enabled -> base.copy(alpha = 0.35f)
        pressed -> base.copy(alpha = 0.75f)
        else -> base
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                this.contentDescription = contentDescription
                if (!enabled) disabled()
                onClick {
                    if (enabled) step(1)
                    enabled
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    awaitFirstDown()
                    pressed = true
                    val job = scope.launch {
                        step(1)
                        delay(450)
                        var n = 0
                        var wait = 160L
                        while (true) {
                            n++
                            step(if (n > 30) 10 else if (n > 12) 5 else 1)
                            delay(wait)
                            if (wait > 45) wait -= 10
                        }
                    }
                    waitForUpOrCancellation()
                    job.cancel()
                    pressed = false
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp))
    }
}

/** Circular progress ring that sweeps down as [progress] goes from 1 to 0. */
@Composable
fun TimerRing(
    progress: Float,
    color: Color,
    track: Color,
    modifier: Modifier = Modifier,
    stroke: Dp = 22.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val topLeft = Offset(sw / 2, sw / 2)
            val arcSize = Size(size.width - sw, size.height - sw)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(sw))
            val p = progress.coerceIn(0f, 1f)
            if (p > 0.002f) {
                drawArc(color, -90f, 360f * p, false, topLeft, arcSize, style = Stroke(sw, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

/** App logo: the user's image in a circle, or the default leaf icon. */
@Composable
fun AppLogo(uri: String?, size: Dp, modifier: Modifier = Modifier, description: String? = null) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, uri) {
        value = if (uri == null) null else loadBitmap(context, uri, 256)
    }
    val bmp = bitmap
    val desc = description
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(LocalExtras.current.brandTeal)
            .then(if (desc != null) Modifier.semantics { contentDescription = desc } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (bmp != null) {
            Image(bmp, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Icon(androidx.compose.ui.res.painterResource(com.intervaltherapy.timer.R.drawable.ic_logo_mark), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.fillMaxSize())
        }
    }
}

private suspend fun loadBitmap(context: Context, uriStr: String, maxPx: Int) = withContext(Dispatchers.IO) {
    try {
        val uri = Uri.parse(uriStr)
        val cr = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > maxPx * 2 || bounds.outHeight / sample > maxPx * 2) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}
