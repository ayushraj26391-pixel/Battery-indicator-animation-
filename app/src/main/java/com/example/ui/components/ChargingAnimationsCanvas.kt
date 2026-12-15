package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AnimationStyleType
import com.example.data.ChargingAnimationPreset
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ChargingAnimationView(
    preset: ChargingAnimationPreset,
    primaryColor: Color,
    secondaryColor: Color,
    batteryLevel: Int,
    isCharging: Boolean,
    showPercentage: Boolean,
    speedMultiplier: Float = 1.0f,
    customPhotoPath: String? = null,
    isCompactCard: Boolean = false,
    batterySaverMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val effectiveDuration = ((if (batterySaverMode) 5200f else 2600f) / speedMultiplier.coerceIn(0.4f, 2.2f)).toInt()
    val infiniteTransition = rememberInfiniteTransition(label = "charging_anim_${preset.id}")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = effectiveDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (effectiveDuration * 0.55f).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .background(Color(0xFF060911)),
        contentAlignment = Alignment.Center
    ) {
        if (!customPhotoPath.isNullOrBlank() && File(customPhotoPath).exists()) {
            AsyncImage(
                model = File(customPhotoPath),
                contentDescription = "Custom charging background photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xCC060911),
                                Color(0x88060911),
                                Color(0xDD060911)
                            )
                        )
                    )
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val progress = (batteryLevel.coerceIn(0, 100) / 100f)
            when (preset.styleType) {
                AnimationStyleType.IOS_MAGSAFE -> drawIosMagSafe(primaryColor, secondaryColor, progress, phase, pulse)
                AnimationStyleType.NEON_CORE -> drawNeonCore(primaryColor, secondaryColor, progress, phase, pulse)
                AnimationStyleType.FIRE_EMBERS -> drawFireEmbers(primaryColor, secondaryColor, progress, phase, pulse)
                AnimationStyleType.WATER_WAVE -> drawWaterWave(primaryColor, secondaryColor, progress, phase)
                AnimationStyleType.GALAXY_ORBIT -> drawGalaxyOrbit(primaryColor, secondaryColor, progress, phase)
                AnimationStyleType.HEART_PULSE -> drawHeartPulse(primaryColor, secondaryColor, progress, phase, pulse)
                AnimationStyleType.BATTERY_RING -> drawBatteryRing(primaryColor, secondaryColor, progress, phase)
                AnimationStyleType.CYBER_GRID -> drawCyberGrid(primaryColor, secondaryColor, progress, phase)
                AnimationStyleType.PLASMA_VORTEX -> drawPlasmaVortex(primaryColor, secondaryColor, progress, phase)
                AnimationStyleType.SPEED_GAUGE -> drawSpeedGauge(primaryColor, secondaryColor, progress, phase)
                AnimationStyleType.EMERALD_CAPSULE -> drawEmeraldCapsule(primaryColor, secondaryColor, progress, phase)
                AnimationStyleType.PRISM_AURORA -> drawPrismAurora(primaryColor, secondaryColor, progress, phase)
            }
        }

        if (showPercentage && preset.styleType != AnimationStyleType.EMERALD_CAPSULE) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isCharging && !isCompactCard) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(primaryColor.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "CHARGING",
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                } else if (isCharging) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = "$batteryLevel%",
                    style = if (isCompactCard) {
                        MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp)
                    } else {
                        MaterialTheme.typography.displayMedium.copy(fontSize = 44.sp)
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (showPercentage && preset.styleType == AnimationStyleType.EMERALD_CAPSULE) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(if (isCompactCard) 18.dp else 28.dp)
                )
                Text(
                    text = "$batteryLevel%",
                    style = if (isCompactCard) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun DrawScope.drawIosMagSafe(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float,
    pulse: Float
) {
    val radius = size.minDimension * 0.34f
    val stroke = size.minDimension * 0.055f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.28f), Color.Transparent),
            center = center,
            radius = radius * 1.65f * pulse
        ),
        radius = radius * 1.65f * pulse,
        center = center
    )

    drawCircle(
        color = Color.White.copy(alpha = 0.12f),
        radius = radius,
        center = center,
        style = Stroke(width = stroke)
    )

    val sweep = 360f * progress
    drawArc(
        brush = Brush.sweepGradient(
            0f to primary,
            0.5f to secondary,
            1f to primary
        ),
        startAngle = -90f + phase * 360f * 0.15f,
        sweepAngle = sweep.coerceAtLeast(18f),
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = stroke, cap = StrokeCap.Round)
    )

    val rippleRadius = radius * (1.05f + phase * 0.48f)
    drawCircle(
        color = primary.copy(alpha = (1f - phase) * 0.45f),
        radius = rippleRadius,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )
}

private fun DrawScope.drawNeonCore(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float,
    pulse: Float
) {
    val outer = size.minDimension * 0.38f
    val inner = size.minDimension * 0.29f
    val stroke = size.minDimension * 0.036f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.22f), secondary.copy(alpha = 0.08f), Color.Transparent),
            center = center,
            radius = outer * 1.6f * pulse
        ),
        radius = outer * 1.6f * pulse,
        center = center
    )

    rotate(degrees = phase * 360f, pivot = center) {
        drawArc(
            brush = Brush.sweepGradient(listOf(primary, Color.Transparent, secondary, primary)),
            startAngle = 0f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(center.x - outer, center.y - outer),
            size = Size(outer * 2, outer * 2),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }

    rotate(degrees = -phase * 360f, pivot = center) {
        drawArc(
            color = secondary.copy(alpha = 0.85f),
            startAngle = 40f,
            sweepAngle = 360f * progress.coerceAtLeast(0.18f),
            useCenter = false,
            topLeft = Offset(center.x - inner, center.y - inner),
            size = Size(inner * 2, inner * 2),
            style = Stroke(width = stroke * 0.85f, cap = StrokeCap.Round)
        )
    }

    for (i in 0 until 6) {
        val angle = (phase * 2f * PI + i * (PI / 3f)).toFloat()
        val px = center.x + cos(angle) * outer
        val py = center.y + sin(angle) * outer
        drawCircle(
            color = if (i % 2 == 0) primary else secondary,
            radius = size.minDimension * 0.018f,
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawFireEmbers(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float,
    pulse: Float
) {
    val radius = size.minDimension * 0.33f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.35f), secondary.copy(alpha = 0.14f), Color.Transparent),
            center = center,
            radius = radius * 1.7f * pulse
        ),
        radius = radius * 1.7f * pulse,
        center = center
    )

    for (i in 0 until 14) {
        val seed = (i * 0.173f) % 1f
        val life = (phase + seed) % 1f
        val xSpread = ((i % 7) - 3) * size.minDimension * 0.085f + sin(life * 6f + i) * 10f
        val yPos = size.height * (0.92f - life * 0.85f)
        val alpha = (1f - life) * 0.85f
        drawCircle(
            color = if (i % 2 == 0) primary.copy(alpha = alpha) else secondary.copy(alpha = alpha),
            radius = size.minDimension * (0.012f + (1f - life) * 0.018f),
            center = Offset(center.x + xSpread, yPos)
        )
    }

    drawArc(
        brush = Brush.linearGradient(listOf(primary, secondary)),
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = size.minDimension * 0.05f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawWaterWave(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val radius = size.minDimension * 0.35f
    val circlePath = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }

    drawCircle(
        color = primary.copy(alpha = 0.12f),
        radius = radius,
        center = center
    )

    clipPath(circlePath) {
        val waterTop = center.y + radius - (radius * 2f * progress.coerceIn(0.08f, 0.96f))
        val waveAmp = radius * 0.09f
        val wavePath = Path().apply {
            moveTo(center.x - radius, center.y + radius)
            lineTo(center.x - radius, waterTop)
            val steps = 28
            for (i in 0..steps) {
                val x = (center.x - radius) + (i / steps.toFloat()) * (radius * 2f)
                val y = waterTop + sin((i / steps.toFloat()) * 2f * PI.toFloat() + phase * 2f * PI.toFloat()) * waveAmp
                lineTo(x, y)
            }
            lineTo(center.x + radius, center.y + radius)
            close()
        }
        drawPath(
            path = wavePath,
            brush = Brush.verticalGradient(
                colors = listOf(secondary.copy(alpha = 0.85f), primary.copy(alpha = 0.9f)),
                startY = waterTop,
                endY = center.y + radius
            )
        )

        for (b in 0 until 6) {
            val bubblePhase = (phase + b * 0.19f) % 1f
            val bx = center.x - radius * 0.6f + (b * radius * 0.24f)
            val by = (center.y + radius) - bubblePhase * radius * 1.4f
            if (by > waterTop) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.35f),
                    radius = size.minDimension * 0.014f,
                    center = Offset(bx, by)
                )
            }
        }
    }

    drawCircle(
        brush = Brush.linearGradient(listOf(secondary, primary)),
        radius = radius,
        center = center,
        style = Stroke(width = size.minDimension * 0.025f)
    )
}

private fun DrawScope.drawGalaxyOrbit(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val radius = size.minDimension * 0.34f
    for (s in 0 until 18) {
        val angle = s * 1.3f
        val dist = radius * (0.5f + (s % 5) * 0.22f)
        val sx = center.x + cos(angle) * dist
        val sy = center.y + sin(angle) * dist
        val twinkle = (sin(phase * 2f * PI + s).toFloat() + 1f) * 0.5f
        drawCircle(
            color = Color.White.copy(alpha = 0.2f + twinkle * 0.55f),
            radius = 1.5.dp.toPx(),
            center = Offset(sx, sy)
        )
    }

    for (ring in 0 until 3) {
        rotate(degrees = ring * 55f + phase * 180f, pivot = center) {
            drawOval(
                color = if (ring % 2 == 0) primary.copy(alpha = 0.5f) else secondary.copy(alpha = 0.5f),
                topLeft = Offset(center.x - radius * 1.2f, center.y - radius * 0.48f),
                size = Size(radius * 2.4f, radius * 0.96f),
                style = Stroke(width = 2.dp.toPx())
            )
            val orbAngle = phase * 2f * PI.toFloat() + ring * 2f
            val ox = center.x + cos(orbAngle) * radius * 1.2f
            val oy = center.y + sin(orbAngle) * radius * 0.48f
            drawCircle(
                color = if (ring % 2 == 0) secondary else primary,
                radius = size.minDimension * 0.022f,
                center = Offset(ox, oy)
            )
        }
    }

    drawArc(
        color = primary,
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
        size = Size(radius * 1.56f, radius * 1.56f),
        style = Stroke(width = size.minDimension * 0.032f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawHeartPulse(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float,
    pulse: Float
) {
    val radius = size.minDimension * 0.34f
    val ring1 = radius * (0.95f + phase * 0.55f)
    val ring2 = radius * (0.95f + ((phase + 0.5f) % 1f) * 0.55f)

    drawCircle(
        color = primary.copy(alpha = (1f - phase) * 0.5f),
        radius = ring1,
        center = center,
        style = Stroke(width = 3.dp.toPx())
    )
    drawCircle(
        color = secondary.copy(alpha = (1f - ((phase + 0.5f) % 1f)) * 0.4f),
        radius = ring2,
        center = center,
        style = Stroke(width = 2.dp.toPx())
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.35f), Color.Transparent),
            center = center,
            radius = radius * 1.35f * pulse
        ),
        radius = radius * 1.35f * pulse,
        center = center
    )

    drawArc(
        brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = size.minDimension * 0.045f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBatteryRing(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val radius = size.minDimension * 0.35f
    val ticks = 36
    val litTicks = (ticks * progress).toInt()
    val tickLen = size.minDimension * 0.065f

    for (i in 0 until ticks) {
        val angleDeg = -90f + (i * (360f / ticks))
        val rad = Math.toRadians(angleDeg.toDouble()).toFloat()
        val isLit = i <= litTicks
        val waveBoost = if (isLit && ((i - (phase * ticks).toInt() + ticks) % ticks) < 3) 1.35f else 1f
        val start = Offset(
            center.x + cos(rad) * (radius - tickLen),
            center.y + sin(rad) * (radius - tickLen)
        )
        val end = Offset(
            center.x + cos(rad) * (radius + (waveBoost - 1f) * 8f),
            center.y + sin(rad) * (radius + (waveBoost - 1f) * 8f)
        )
        drawLine(
            color = if (isLit) {
                if (i > ticks * 0.7f) secondary else primary
            } else {
                Color.White.copy(alpha = 0.14f)
            },
            start = start,
            end = end,
            strokeWidth = size.minDimension * 0.022f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawCyberGrid(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val step = size.minDimension * 0.14f
    val offsetY = phase * step
    var y = offsetY
    while (y < size.height) {
        drawLine(
            color = secondary.copy(alpha = 0.13f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
        y += step
    }
    var x = 0f
    while (x < size.width) {
        drawLine(
            color = primary.copy(alpha = 0.1f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.dp.toPx()
        )
        x += step
    }

    val radius = size.minDimension * 0.34f
    val boxSize = radius * 2f
    drawRoundRect(
        color = primary.copy(alpha = 0.25f),
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(radius * 0.35f, radius * 0.35f),
        style = Stroke(width = 2.dp.toPx())
    )
    drawArc(
        brush = Brush.linearGradient(listOf(primary, secondary)),
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.82f, center.y - radius * 0.82f),
        size = Size(radius * 1.64f, radius * 1.64f),
        style = Stroke(width = size.minDimension * 0.04f, cap = StrokeCap.Butt)
    )
}

private fun DrawScope.drawPlasmaVortex(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val radius = size.minDimension * 0.36f
    rotate(degrees = phase * 360f, pivot = center) {
        drawCircle(
            brush = Brush.sweepGradient(
                listOf(primary, secondary, Color(0xFF30D158), primary)
            ),
            radius = radius,
            center = center,
            style = Stroke(width = size.minDimension * 0.06f)
        )
    }
    drawArc(
        color = Color.White.copy(alpha = 0.9f),
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
        size = Size(radius * 1.56f, radius * 1.56f),
        style = Stroke(width = size.minDimension * 0.025f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawSpeedGauge(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val radius = size.minDimension * 0.36f
    val startAngle = 140f
    val totalSweep = 260f

    drawArc(
        color = Color.White.copy(alpha = 0.14f),
        startAngle = startAngle,
        sweepAngle = totalSweep,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = size.minDimension * 0.055f, cap = StrokeCap.Round)
    )

    val animatedProgress = (progress + sin(phase * 2f * PI.toFloat()) * 0.03f).coerceIn(0.05f, 1f)
    drawArc(
        brush = Brush.horizontalGradient(listOf(primary, secondary)),
        startAngle = startAngle,
        sweepAngle = totalSweep * animatedProgress,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = size.minDimension * 0.055f, cap = StrokeCap.Round)
    )

    val needleAngle = Math.toRadians((startAngle + totalSweep * animatedProgress).toDouble()).toFloat()
    val tip = Offset(
        center.x + cos(needleAngle) * radius * 0.85f,
        center.y + sin(needleAngle) * radius * 0.85f
    )
    drawLine(
        color = primary,
        start = center,
        end = tip,
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawEmeraldCapsule(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val capWidth = size.minDimension * 0.42f
    val capHeight = size.minDimension * 0.72f
    val left = center.x - capWidth / 2f
    val top = center.y - capHeight / 2f
    val corner = capWidth * 0.28f

    // Top terminal nub
    drawRoundRect(
        color = Color.White.copy(alpha = 0.4f),
        topLeft = Offset(center.x - capWidth * 0.18f, top - capHeight * 0.055f),
        size = Size(capWidth * 0.36f, capHeight * 0.045f),
        cornerRadius = CornerRadius(8f, 8f)
    )

    // Capsule glass body
    drawRoundRect(
        color = Color.White.copy(alpha = 0.08f),
        topLeft = Offset(left, top),
        size = Size(capWidth, capHeight),
        cornerRadius = CornerRadius(corner, corner)
    )

    val fillHeight = (capHeight - 12f) * progress.coerceIn(0.08f, 1f)
    val fillTop = (top + capHeight - 6f) - fillHeight
    val pulseShift = sin(phase * 2f * PI.toFloat()) * 14f

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(secondary, primary),
            startY = fillTop + pulseShift,
            endY = top + capHeight
        ),
        topLeft = Offset(left + 6f, fillTop),
        size = Size(capWidth - 12f, fillHeight),
        cornerRadius = CornerRadius(corner * 0.75f, corner * 0.75f)
    )

    drawRoundRect(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(left, top),
        size = Size(capWidth, capHeight),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 2.5.dp.toPx())
    )
}

private fun DrawScope.drawPrismAurora(
    primary: Color,
    secondary: Color,
    progress: Float,
    phase: Float
) {
    val radius = size.minDimension * 0.34f
    for (ribbon in 0 until 3) {
        val path = Path().apply {
            val baseY = center.y - radius * 0.4f + ribbon * radius * 0.38f
            moveTo(0f, baseY)
            for (i in 1..10) {
                val x = (i / 10f) * size.width
                val y = baseY + sin(phase * 2f * PI.toFloat() + i * 0.7f + ribbon) * radius * 0.28f
                lineTo(x, y)
            }
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, primary.copy(alpha = 0.45f), secondary.copy(alpha = 0.45f), Color.Transparent)
            ),
            style = Stroke(width = size.minDimension * 0.08f, cap = StrokeCap.Round)
        )
    }

    drawArc(
        brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
        startAngle = -90f,
        sweepAngle = 360f * progress,
        useCenter = false,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2, radius * 2),
        style = Stroke(width = size.minDimension * 0.045f, cap = StrokeCap.Round)
    )
}
