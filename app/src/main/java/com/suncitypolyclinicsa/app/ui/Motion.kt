package com.suncitypolyclinicsa.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityLightBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityTeal

/** Staggered card entrance: cards slide up and fade in, one after another. */
@Composable
fun StaggeredEntrance(index: Int, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = true,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = tween(durationMillis = 420, delayMillis = index * 70, easing = FastOutSlowInEasing)
        ) + fadeIn(animationSpec = tween(durationMillis = 420, delayMillis = index * 70))
    ) { content() }
}

/** Animated number counter (KPIs, token numbers, stats). */
@Composable
fun AnimatedCounter(target: Int): Int {
    val value by animateIntAsState(
        targetValue = target,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 120f),
        label = "counter"
    )
    return value
}

/** Spring press-scale wrapper for cards and buttons (micro-interaction).
 *  Use this instead of a bare clickable so every tap has tactile feedback. */
@Composable
fun Pressable(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "pressScale"
    )
    Box(
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) { content() }
}

/** Shimmer loading placeholder (blue/teal theme). */
@Composable
fun ShimmerBar(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Restart),
        label = "shimmerX"
    )
    val brush = Brush.linearGradient(
        colors = listOf(Color(0xFFE4EDF9), Color(0xFFC9DCF5), Color(0xFFE4EDF9)),
        start = Offset(x - 400f, 0f), end = Offset(x, 0f)
    )
    Box(modifier = modifier.clip(RoundedCornerShape(12.dp)).background(brush))
}

/** Pulsing scale for the emergency button (draws the eye without being noisy). */
@Composable
fun pulseScale(): Float {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale by transition.animateFloat(
        initialValue = 1f, targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseScale"
    )
    return scale
}

/** Slow Ken Burns zoom for hero photos (1.0 → 1.08 over 9s, reversing). */
@Composable
fun kenBurnsScale(): Float {
    val transition = rememberInfiniteTransition(label = "kenBurns")
    val scale by transition.animateFloat(
        initialValue = 1f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(9000), RepeatMode.Reverse),
        label = "kenBurnsScale"
    )
    return scale
}

/** Pulsing scale for the small green LIVE dot. */
@Composable
fun liveDotPulse(): Float {
    val transition = rememberInfiniteTransition(label = "liveDot")
    val scale by transition.animateFloat(
        initialValue = 1f, targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "liveDotScale"
    )
    return scale
}

/** Press tilt for 3D photo cards: while pressed the card shrinks to 0.97
 *  and tilts a few degrees — the depth feel of a physical card. The caller
 *  owns the pressed state (e.g. from its own interaction source) so the
 *  modifier never swallows the click itself. */
@Composable
fun Modifier.tiltPress(pressed: Boolean): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "tiltScale"
    )
    val rotX by animateFloatAsState(
        targetValue = if (pressed) 3f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "tiltX"
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
        rotationX = rotX
        rotationY = rotX / 2f
    }
}

/** Animated diagonal gradient brush for hero headers (blue → teal). */
@Composable
fun animatedHeaderBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "headerGrad")
    val offset by transition.animateFloat(
        initialValue = 0f, targetValue = 800f,
        animationSpec = infiniteRepeatable(tween(6000), RepeatMode.Reverse),
        label = "headerOffset"
    )
    return Brush.linearGradient(
        colors = listOf(SuncityBlue, Color(0xFF1B6FE0), SuncityTeal, SuncityLightBlue),
        start = Offset(offset - 400f, 0f), end = Offset(offset, 400f)
    )
}

/** Full-width shimmer loading block used while lists "load". */
@Composable
fun LoadingCards() {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        repeat(3) {
            ShimmerBar(modifier = Modifier.fillMaxWidth().height(84.dp))
        }
    }
}
