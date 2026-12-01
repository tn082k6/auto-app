package de.autoapp.obd.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Glas-Look wie bei iOS („Liquid Glass“): durchscheinende Flächen, helle Lichtkante oben,
 * dunklere unten, darunter ein farbiger Hintergrund, der durchschimmert.
 */

/** Platz unten für die schwebende Leiste (wird von ScreenColumn freigehalten). */
val LocalBottomInset = compositionLocalOf { 0.dp }

/** Glasfläche: Verlauf von hell (oben) nach etwas dunkler, Lichtkante als Verlaufsrahmen. [strong] = deckender (Leiste, gewählte Optionen). */
@Composable
fun Modifier.glass(shape: Shape, strong: Boolean = false, edge: Dp = 0.75.dp): Modifier {
    val c = colors()
    val fill = if (c.isDark) {
        if (strong) listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.08f))
        else listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.05f))
    } else {
        if (strong) listOf(Color.White.copy(alpha = 0.92f), Color.White.copy(alpha = 0.78f))
        else listOf(Color.White.copy(alpha = 0.78f), Color.White.copy(alpha = 0.58f))
    }
    val rim = if (c.isDark) listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.05f), Color.White.copy(alpha = 0.08f))
    else listOf(Color.White, Color.White.copy(alpha = 0.6f), Color.Black.copy(alpha = 0.05f))
    return this
        .clip(shape)
        .background(Brush.verticalGradient(fill), shape)
        .border(edge, Brush.verticalGradient(rim), shape)
}

/** Glanz auf farbigen Knöpfen: oben ein weicher heller Schimmer. */
fun Modifier.gloss(): Modifier = drawWithContent {
    drawContent()
    drawRect(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.03f), Color.Transparent),
            endY = size.height * 0.6f,
        ),
    )
}

/** Hintergrund hinter allem: Grundfarbe mit weichen Farbwolken (Blau, Cyan, Violett), die durchs Glas schimmern. */
@Composable
fun GlassBackground(modifier: Modifier = Modifier) {
    val c = colors()
    val a = if (c.isDark) 0.55f else 0.35f
    Canvas(modifier.fillMaxSize().background(c.bg)) {
        val w = size.width
        val h = size.height
        fun blob(color: Color, x: Float, y: Float, r: Float) = drawCircle(
            Brush.radialGradient(listOf(color, Color.Transparent), center = Offset(x, y), radius = r),
            radius = r, center = Offset(x, y),
        )
        blob(c.accent.copy(alpha = 0.30f * a), w * 0.05f, h * 0.08f, w * 0.95f)
        blob(c.glow.copy(alpha = 0.20f * a), w * 1.0f, h * 0.45f, w * 0.85f)
        blob(Color(0xFF8E5CFF).copy(alpha = 0.18f * a), w * 0.1f, h * 0.88f, w * 0.9f)
    }
}
