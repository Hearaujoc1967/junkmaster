package io.github.junkmaster.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Spinner con reloj propio por fotogramas: gira aunque las animaciones del sistema estén en 0. */
@Composable
fun ArcSpinner(
    modifier: Modifier = Modifier,
    diameter: Dp = 72.dp,
    strokeWidth: Dp = 9.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    var timeMs by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        val start = androidx.compose.runtime.withFrameNanos { it }
        while (true) {
            androidx.compose.runtime.withFrameNanos { timeMs = (it - start) / 1_000_000L }
        }
    }
    val rotation = (timeMs % 1100L) / 1100f * 360f
    val phase = (timeMs % 1800L) / 1800f
    val tri = if (phase < 0.5f) phase * 2f else (1f - phase) * 2f
    val sweep = 40f + 210f * tri
    Canvas(modifier.size(diameter)) {
        val w = strokeWidth.toPx()
        val topLeft = Offset(w / 2, w / 2)
        val arcSize = Size(size.width - w, size.height - w)
        drawArc(color.copy(alpha = 0.15f), 0f, 360f, false, topLeft, arcSize, style = Stroke(w))
        drawArc(color, rotation, sweep, false, topLeft, arcSize, style = Stroke(w, cap = StrokeCap.Round))
    }
}
