package com.bluvo.azora.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.bluvo.azora.AppConfig
import com.bluvo.azora.R
import com.bluvo.azora.data.DayPoint
import com.bluvo.azora.ui.theme.Azora
import kotlinx.coroutines.delay
import java.util.Locale
import java.time.format.TextStyle as JTextStyle
import androidx.compose.animation.core.animateFloat

/** Soft entrance animation (fade + rise), staggered by index. */
fun Modifier.appear(index: Int = 0): Modifier = composed {
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 60L)
        a.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }
    graphicsLayer {
        alpha = a.value
        translationY = (1f - a.value) * 36f
    }
}

@Composable
fun AzoraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val c = Azora.colors
    val t = rememberInfiniteTransition(label = "bg")
    val p = t.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Reverse),
        label = "p"
    )
    Box(
        modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.bgTop, c.bgMid, c.bgBottom)))
            .drawBehind {
                val w = size.width
                val h = size.height
                val r1 = w * 0.75f
                val c1 = Offset(w * (0.15f + 0.45f * p.value), h * 0.16f)
                drawCircle(Brush.radialGradient(listOf(c.blob1, Color.Transparent), center = c1, radius = r1), radius = r1, center = c1)
                val r2 = w * 0.85f
                val c2 = Offset(w * (0.9f - 0.5f * p.value), h * 0.72f)
                drawCircle(Brush.radialGradient(listOf(c.blob2, Color.Transparent), center = c2, radius = r2), radius = r2, center = c2)
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    corner: Dp = 26.dp,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Azora.colors
    val shape = RoundedCornerShape(corner)
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(dampingRatio = 0.6f, stiffness = 400f), label = "scale")
    val tint by animateFloatAsState(if (pressed) 1f else 0f, tween(180), label = "tint")

    var m = modifier
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .shadow(elevation = 14.dp, shape = shape, clip = false, ambientColor = c.shadow, spotColor = c.shadow)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(c.glassTop, c.glassBottom)))
        .background(c.accent2.copy(alpha = 0.25f * tint))
        .border(1.dp, Brush.linearGradient(listOf(c.borderA, c.borderB)), shape)
    if (onClick != null) {
        m = m.clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick)
    }
    Column(m.padding(contentPadding), content = content)
}

@Composable
fun GlassButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, filled: Boolean = true) {
    val c = Azora.colors
    val shape = RoundedCornerShape(16.dp)
    val bg: Brush = if (filled) Brush.horizontalGradient(listOf(c.btnA, c.btnB)) else SolidColor(c.glassTop)
    Box(
        modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, Brush.linearGradient(listOf(c.borderA, c.borderB)), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (filled) c.onAccent else c.accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun RoundIconButton(icon: ImageVector, description: String, onClick: () -> Unit, rotating: Boolean = false) {
    val c = Azora.colors
    val angle = remember { Animatable(0f) }
    LaunchedEffect(rotating) {
        if (rotating) {
            while (true) {
                angle.animateTo(angle.value + 360f, tween(900, easing = LinearEasing))
            }
        }
    }
    GlassCard(Modifier.size(42.dp), onClick = onClick, corner = 21.dp, contentPadding = 0.dp) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, description, tint = c.accent, modifier = Modifier.size(22.dp).graphicsLayer { rotationZ = angle.value })
        }
    }
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color = Azora.colors.accent) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp)) }
}

@Composable
fun AnimatedCounter(
    target: Float,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    color: Color = Azora.colors.text,
    fontWeight: FontWeight = FontWeight.Bold,
    format: (Float) -> String,
) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(target) { anim.animateTo(target, tween(900, easing = FastOutSlowInEasing)) }
    Text(format(anim.value), modifier = modifier, color = color, fontSize = fontSize, fontWeight = fontWeight, maxLines = 1)
}

@Composable
fun ProgressRing(
    progress: Float,
    diameter: Dp,
    stroke: Dp,
    color: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = Azora.colors
    val a = remember { Animatable(0f) }
    LaunchedEffect(progress) { a.animateTo(progress.coerceIn(0f, 1f), tween(1100, easing = FastOutSlowInEasing)) }
    Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = stroke.toPx()
            val topLeft = Offset(s / 2, s / 2)
            val arc = Size(size.width - s, size.height - s)
            drawArc(c.track, -90f, 360f, false, topLeft, arc, style = Stroke(s, cap = StrokeCap.Round))
            if (a.value > 0.001f) {
                drawArc(color, -90f, 360f * a.value, false, topLeft, arc, style = Stroke(s, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

@Composable
fun AnimatedBar(fraction: Float, modifier: Modifier = Modifier, color: Color = Azora.colors.accent) {
    val c = Azora.colors
    val f = remember { Animatable(0f) }
    LaunchedEffect(fraction) { f.animateTo(fraction.coerceIn(0f, 1f), tween(800, easing = FastOutSlowInEasing)) }
    Box(
        modifier
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(c.track)
            .drawBehind {
                val w = size.width * f.value
                val x = if (layoutDirection == LayoutDirection.Rtl) size.width - w else 0f
                drawRoundRect(color, Offset(x, 0f), Size(w, size.height), CornerRadius(size.height / 2))
            }
    )
}

@Composable
fun UsageBarChart(points: List<DayPoint>, modifier: Modifier = Modifier) {
    val c = Azora.colors
    val maxV = (points.maxOfOrNull { it.traffic.total } ?: 0L).coerceAtLeast(1L)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    Row(modifier.height(150.dp), verticalAlignment = Alignment.Bottom) {
        points.forEach { p ->
            Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.weight(1f).fillMaxWidth()) {
                    val barW = 16.dp.toPx()
                    val x = (size.width - barW) / 2f
                    val total = p.traffic.total
                    val corner = CornerRadius(8.dp.toPx())
                    if (total <= 0L) {
                        drawRoundRect(c.track, Offset(x, size.height - 4.dp.toPx()), Size(barW, 4.dp.toPx()), corner)
                    } else {
                        val totalH = (size.height * total.toFloat() / maxV * progress.value).coerceAtLeast(4.dp.toPx())
                        val mobH = totalH * p.traffic.mobile.toFloat() / total
                        val wifiH = totalH - mobH
                        if (wifiH > 0f) drawRoundRect(c.accent2, Offset(x, size.height - wifiH), Size(barW, wifiH), corner)
                        if (mobH > 0f) drawRoundRect(c.accent, Offset(x, size.height - totalH), Size(barW, mobH), corner)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    p.date.dayOfWeek.getDisplayName(JTextStyle.SHORT, Locale("ar")),
                    color = c.textDim, fontSize = 10.sp, maxLines = 1
                )
            }
        }
    }
}

@Composable
fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, color = Azora.colors.textDim, fontSize = 12.sp)
    }
}

@Composable
fun AppIcon(packageName: String, size: Dp = 44.dp) {
    val ctx = LocalContext.current
    val c = Azora.colors
    val bmp = remember(packageName) {
        try { ctx.packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap() } catch (_: Exception) { null }
    }
    if (bmp != null) {
        Image(bmp, null, Modifier.size(size).clip(RoundedCornerShape(size / 3.5f)))
    } else {
        Box(Modifier.size(size).clip(RoundedCornerShape(size / 3.5f)).background(c.track))
    }
}

@Composable
fun PermissionCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Azora.colors
    GlassCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.Lock, c.warn)
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.perm_title), color = c.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.perm_text), color = c.textDim, fontSize = 13.sp, lineHeight = 20.sp)
        Spacer(Modifier.height(14.dp))
        GlassButton(stringResource(R.string.perm_button), onClick)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = Azora.colors.text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
}

@Composable
fun durationText(ms: Long): String {
    val totalMin = ms / 60000
    val h = (totalMin / 60).toInt()
    val m = (totalMin % 60).toInt()
    return if (h > 0) stringResource(R.string.dur_hm, h, m)
    else stringResource(R.string.dur_m, if (ms > 0 && m == 0) 1 else m)
}

@Composable
fun RightsFooter(modifier: Modifier = Modifier) {
    val c = Azora.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(AppConfig.DEVELOPED_BY, color = c.textDim, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(AppConfig.COPYRIGHT, color = c.textDim.copy(alpha = 0.85f), fontSize = 11.sp)
    }
}

// ---------- Logo (glass cube, inspired by the supplied mark) ----------

private val chevron = listOf(10f to 28f, 50f to 5f, 90f to 28f, 90f to 37f, 50f to 15f, 10f to 37f)
private val leftPiece = listOf(10f to 40f, 24f to 40f, 24f to 62f, 47f to 76f, 47f to 90f, 10f to 69f)
private val rightPiece = leftPiece.map { (100f - it.first) to it.second }

private fun DrawScope.poly(
    pts: List<Pair<Float, Float>>, s: Float, ox: Float, oy: Float, fill: Brush, alpha: Float,
) {
    val path = Path()
    pts.forEachIndexed { i, (x, y) ->
        val px = ox + x * s
        val py = oy + y * s
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, fill, alpha = alpha)
    drawPath(path, Color.White.copy(alpha = 0.9f * alpha), style = Stroke(width = 1.3f * s))
}

@Composable
fun AzoraLogo(modifier: Modifier = Modifier, reveal: () -> Float = { 1f }) {
    val c = Azora.colors
    Canvas(modifier) {
        val r = reveal().coerceIn(0f, 1f)
        val s = size.minDimension / 100f
        val ox = (size.width - 100f * s) / 2f
        val oy = (size.height - 100f * s) / 2f
        val fill = Brush.linearGradient(listOf(c.accent2, c.accent), Offset.Zero, Offset(size.width, size.height))
        val d = (1f - r) * 26f * s
        poly(chevron, s, ox, oy - d, fill, r)
        poly(leftPiece, s, ox - d, oy + d * 0.4f, fill, r)
        poly(rightPiece, s, ox + d, oy + d * 0.4f, fill, r)
    }
}
