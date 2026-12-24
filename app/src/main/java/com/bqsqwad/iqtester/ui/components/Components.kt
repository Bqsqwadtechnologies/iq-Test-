package com.bqsqwad.iqtester.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.ui.theme.C
import kotlin.math.cos
import kotlin.math.sin

fun testIcon(key: String): ImageVector = when (key) {
    "psychology" -> Icons.Rounded.Psychology
    "favorite" -> Icons.Rounded.Favorite
    "bolt" -> Icons.Rounded.Bolt
    "military_tech" -> Icons.Rounded.MilitaryTech
    "visibility" -> Icons.Rounded.Visibility
    "lightbulb" -> Icons.Rounded.Lightbulb
    "groups" -> Icons.Rounded.Groups
    "spa" -> Icons.Rounded.Spa
    "balance" -> Icons.Rounded.Balance
    else -> Icons.Rounded.Palette
}

/** Deep-space background with slowly drifting aurora glows. */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    tint1: Color = C.Violet,
    tint2: Color = C.Cyan,
    content: @Composable BoxScope.() -> Unit,
) {
    val inf = rememberInfiniteTransition(label = "aurora")
    val t by inf.animateFloat(0f, 6.2832f, infiniteRepeatable(tween(18000, easing = LinearEasing)), label = "t")
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(C.Bg, Color(0xFF0E0C2B), C.Bg)))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            fun glow(c: Color, cx: Float, cy: Float, r: Float) = drawCircle(
                Brush.radialGradient(listOf(c.copy(alpha = 0.42f), c.copy(alpha = 0f)), Offset(cx, cy), r), r, Offset(cx, cy)
            )
            glow(tint1, w * (0.15f + 0.1f * cos(t)), h * (0.12f + 0.05f * sin(t)), w * 0.75f)
            glow(tint2, w * (0.95f + 0.08f * sin(t)), h * (0.45f + 0.06f * cos(t)), w * 0.65f)
            glow(C.Pink, w * (0.2f + 0.08f * sin(t * 2)), h * (0.95f), w * 0.55f)
            // starfield
            for (i in 0 until 40) {
                val x = ((i * 73) % 100) / 100f * w
                val y = ((i * 37 + 11) % 100) / 100f * h
                val a = 0.15f + 0.25f * ((sin(t * 2 + i) + 1) / 2)
                drawCircle(Color.White.copy(alpha = a), if (i % 5 == 0) 2.2f else 1.3f, Offset(x, y))
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    padding: Dp = 20.dp,
    brush: Brush? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(corner)
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    Column(
        modifier
            .scale(s)
            .clip(shape)
            .background(brush ?: Brush.linearGradient(listOf(Color(0x1FFFFFFF), Color(0x0AFFFFFF))))
            .border(BorderStroke(1.dp, Brush.linearGradient(listOf(Color(0x40FFFFFF), Color(0x0FFFFFFF)))), shape)
            .then(if (onClick != null) Modifier.clickable(src, null, onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun GradientButton(
    text: String,
    modifier: Modifier = Modifier,
    brush: Brush = C.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    textColor: Color = Color.White,
    onClick: () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.96f else 1f, label = "btn")
    Box(
        modifier
            .scale(s)
            .height(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (enabled) brush else Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x22FFFFFF))))
            .clickable(src, null, enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) CircularProgressIndicator(Modifier.size(24.dp), color = textColor, strokeWidth = 2.5.dp)
        else Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = MaterialTheme.typography.labelLarge, color = if (enabled) textColor else C.Muted)
            if (icon != null) { Spacer(Modifier.width(8.dp)); Icon(icon, null, tint = textColor, modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, onClick: () -> Unit) {
    Box(
        modifier.height(54.dp).clip(RoundedCornerShape(18.dp)).background(Color(0x14FFFFFF))
            .border(1.dp, C.Stroke, RoundedCornerShape(18.dp)).clickable(onClick = onClick).padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = C.Text, modifier = Modifier.size(19.dp)); Spacer(Modifier.width(8.dp)) }
            Text(text, style = MaterialTheme.typography.labelLarge, color = C.Text)
        }
    }
}

@Composable
fun IconBubble(icon: ImageVector, c1: Color, c2: Color, size: Dp = 52.dp, iconSize: Dp = 28.dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.32f)).background(Brush.linearGradient(listOf(c1, c2))),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(iconSize)) }
}

@Composable
fun Pill(text: String, color: Color = C.Cyan, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(CircleShape).background(color.copy(alpha = 0.16f)).border(1.dp, color.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) { Text(text, style = MaterialTheme.typography.labelSmall, color = color) }
}

@Composable
fun TopBar(title: String, onBack: (() -> Unit)?, trailing: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Color(0x14FFFFFF)).border(1.dp, C.Stroke, CircleShape).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = C.Text) }
            Spacer(Modifier.width(14.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = C.Text, modifier = Modifier.weight(1f))
        trailing()
    }
}

/** Animated circular score ring. [progress] is 0–1. */
@Composable
fun ScoreRing(
    progress: Float,
    modifier: Modifier = Modifier,
    stroke: Dp = 16.dp,
    colors: List<Color> = listOf(C.Violet, C.Cyan, C.Mint, C.Violet),
    content: @Composable BoxScope.() -> Unit = {},
) {
    val p by animateFloatAsState(progress, tween(1600, easing = FastOutSlowInEasing), label = "ring")
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val d = size.minDimension - sw
            val tl = Offset((size.width - d) / 2, (size.height - d) / 2)
            drawArc(Color(0x1AFFFFFF), 0f, 360f, false, tl, Size(d, d), style = Stroke(sw, cap = StrokeCap.Round))
            drawArc(Brush.sweepGradient(colors), -90f, 360f * p, false, tl, Size(d, d), style = Stroke(sw, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun ProgressBar(progress: Float, modifier: Modifier = Modifier, brush: Brush = C.Primary, height: Dp = 8.dp) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(700), label = "bar")
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(Color(0x1AFFFFFF))) {
        Box(Modifier.fillMaxWidth(p).height(height).clip(CircleShape).background(brush))
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = C.Text)
        if (action != null) Text(action, style = MaterialTheme.typography.labelMedium, color = C.Cyan, modifier = Modifier.clickable(onClick = onAction))
    }
}

/** Pulsing glow orb used on the analysing and reveal screens. */
@Composable
fun PulseOrb(modifier: Modifier = Modifier, c1: Color = C.Violet, c2: Color = C.Cyan) {
    val inf = rememberInfiniteTransition(label = "orb")
    val s by inf.animateFloat(0.85f, 1.1f, infiniteRepeatable(tween(1100), RepeatMode.Reverse), label = "s")
    val r by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "r")
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val rad = size.minDimension / 2
        drawCircle(Brush.radialGradient(listOf(c1.copy(alpha = 0.55f), Color.Transparent), c, rad * s), rad * s, c)
        drawCircle(Brush.linearGradient(listOf(c1, c2)), rad * 0.42f * s, c)
        for (i in 0 until 3) {
            val a = Math.toRadians((r + i * 120).toDouble())
            val o = Offset(c.x + (rad * 0.7f * cos(a)).toFloat(), c.y + (rad * 0.7f * sin(a)).toFloat())
            drawCircle(Color.White.copy(alpha = 0.9f), 5f + i, o)
        }
        drawCircle(Color.White.copy(alpha = 0.18f), rad * 0.7f, c, style = Stroke(1.5f))
    }
}

/** Celebration confetti that falls once when shown. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "confetti")
    val t by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3800, easing = LinearEasing)), label = "t")
    val colors = listOf(C.Violet, C.Cyan, C.Pink, C.Gold, C.Mint)
    Canvas(modifier) {
        for (i in 0 until 46) {
            val seed = (i * 9301 + 49297) % 233280 / 233280f
            val x = (seed * size.width + sin((t * 6 + i).toDouble()).toFloat() * 24f)
            val y = ((t + seed) % 1f) * size.height * 1.1f - 30f
            val w = 6f + (i % 4) * 2f
            drawRect(colors[i % colors.size].copy(alpha = 0.85f), Offset(x, y), Size(w, w * 1.8f))
        }
    }
}

@Composable
fun Stars(rating: Int, size: Dp = 16.dp, onSelect: ((Int) -> Unit)? = null) {
    Row {
        for (i in 1..5) {
            Icon(
                Icons.Rounded.Star,
                null,
                tint = if (i <= rating) C.Gold else Color(0x33FFFFFF),
                modifier = Modifier.size(size).then(if (onSelect != null) Modifier.clickable { onSelect(i) } else Modifier),
            )
        }
    }
}

@Composable
fun StatTile(value: String, label: String, modifier: Modifier = Modifier, color: Color = C.Cyan) {
    GlassCard(modifier, corner = 20.dp, padding = 16.dp) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = C.Muted)
    }
}
