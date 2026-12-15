package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.BatteryTelemetry
import com.example.data.DynamicPillStyle
import com.example.data.NetworkStyle
import com.example.data.StatusBarBatteryStyle
import com.example.data.TimeFormatStyle
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IosStatusBarPreview(
    telemetry: BatteryTelemetry,
    batteryStyle: StatusBarBatteryStyle,
    pillStyle: DynamicPillStyle,
    networkStyle: NetworkStyle,
    timeFormatStyle: TimeFormatStyle,
    showPercentage: Boolean,
    backdropIndex: Int,
    customPhotoPath: String?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var currentTimeText by remember { mutableStateOf("") }

    LaunchedEffect(timeFormatStyle) {
        while (true) {
            val pattern = when (timeFormatStyle) {
                TimeFormatStyle.FORMAT_12H -> "h:mm"
                TimeFormatStyle.FORMAT_24H -> "HH:mm"
                TimeFormatStyle.WITH_SECONDS -> "HH:mm:ss"
            }
            currentTimeText = SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
            delay(1000L)
        }
    }

    val backdropBrush = when (backdropIndex) {
        0 -> Brush.linearGradient(listOf(Color(0xFF0A1024), Color(0xFF0D2847), Color(0xFF091B2C)))
        1 -> Brush.linearGradient(listOf(Color(0xFF280B3B), Color(0xFF0B2447), Color(0xFF0A4D68)))
        2 -> Brush.linearGradient(listOf(Color(0xFF3E1025), Color(0xFF1D1038), Color(0xFF0A172B)))
        else -> Brush.linearGradient(listOf(Color(0xFFDEE8F5), Color(0xFFC4D6ED), Color(0xFFDCE7F7)))
    }
    val isLightBackdrop = backdropIndex == 3 && (customPhotoPath.isNullOrBlank() || !File(customPhotoPath).exists())
    val fgColor = if (isLightBackdrop) Color(0xFF111827) else Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(26.dp))
            .background(backdropBrush)
    ) {
        if (backdropIndex == 4 && !customPhotoPath.isNullOrBlank() && File(customPhotoPath).exists()) {
            AsyncImage(
                model = File(customPhotoPath),
                contentDescription = "Status bar wallpaper backdrop",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.42f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top simulated phone status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = currentTimeText.ifEmpty { "9:41" },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = fgColor
                )

                if (pillStyle != DynamicPillStyle.OFF) {
                    DynamicIslandPill(
                        pillStyle = pillStyle,
                        telemetry = telemetry,
                        accentColor = accentColor,
                        expanded = expanded,
                        onClick = { expanded = !expanded }
                    )
                } else {
                    Spacer(modifier = Modifier.width(64.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SignalBarsIcon(tint = fgColor)
                    if (networkStyle == NetworkStyle.WIFI_SIGNAL) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = "Wi-Fi",
                            tint = fgColor,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = networkStyle.badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = fgColor
                        )
                    }
                    StatusBarBatteryIcon(
                        style = batteryStyle,
                        level = telemetry.level,
                        isCharging = telemetry.isCharging,
                        showPercent = showPercentage,
                        accentColor = accentColor,
                        contentColor = fgColor
                    )
                }
            }

            AnimatedVisibility(visible = expanded && pillStyle != DynamicPillStyle.OFF) {
                Column(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xEE080B12))
                        .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (telemetry.isCharging) "iOS Charging Pill" else "Battery Ready",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "${telemetry.chargeSource} • ${String.format(Locale.US, "%.1f", telemetry.estimatedWatts)} W",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA3B1CC)
                                )
                            }
                        }
                        Text(
                            text = "${telemetry.level}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (pillStyle != DynamicPillStyle.OFF) {
                    "Tap the Dynamic Pill to expand live charging telemetry"
                } else {
                    "Live iOS Status Bar Preview"
                },
                style = MaterialTheme.typography.labelSmall,
                color = fgColor.copy(alpha = 0.68f)
            )
        }
    }
}

@Composable
fun DynamicIslandPill(
    pillStyle: DynamicPillStyle,
    telemetry: BatteryTelemetry,
    accentColor: Color,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "pill_wave")
    val wave by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave"
    )

    Row(
        modifier = Modifier
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF05060A))
            .border(
                width = 1.dp,
                color = if (telemetry.isCharging || expanded) accentColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(if (telemetry.isCharging) accentColor else Color(0xFF4ADE80))
        )

        when (pillStyle) {
            DynamicPillStyle.IOS_CHARGING_PILL -> {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Dynamic Pill",
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${telemetry.level}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            DynamicPillStyle.WAVE_SPECTRUM -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0.5f, 1.0f, 0.7f, 0.9f).forEachIndexed { idx, factor ->
                        val h = (6f + 8f * factor * if (idx % 2 == 0) wave else (1.3f - wave)).dp
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(h)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentColor)
                        )
                    }
                }
                Text(
                    text = "${telemetry.level}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
            DynamicPillStyle.CYBER_CAPSULE -> {
                Text(
                    text = "${String.format(Locale.US, "%.0f", telemetry.estimatedWatts)}W",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor
                )
                Text(
                    text = "${telemetry.level}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            DynamicPillStyle.MINIMAL_COMPACT -> {
                Spacer(modifier = Modifier.width(18.dp))
            }
            DynamicPillStyle.OFF -> Unit
        }
    }
}

@Composable
fun StatusBarBatteryIcon(
    style: StatusBarBatteryStyle,
    level: Int,
    isCharging: Boolean,
    showPercent: Boolean,
    accentColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    val fillColor = when {
        isCharging -> Color(0xFF30D158)
        level <= 20 -> Color(0xFFFF453A)
        else -> accentColor
    }

    when (style) {
        StatusBarBatteryStyle.IOS_PILL_PERCENT -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
                Box(
                    modifier = Modifier
                        .width(30.dp)
                        .height(15.dp)
                        .clip(RoundedCornerShape(4.5.dp))
                        .background(contentColor.copy(alpha = 0.24f))
                        .border(1.dp, contentColor.copy(alpha = 0.45f), RoundedCornerShape(4.5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(level.coerceIn(5, 100) / 100f)
                                .height(13.dp)
                                .clip(RoundedCornerShape(3.5.dp))
                                .background(fillColor)
                        )
                    }
                    if (showPercent) {
                        Text(
                            text = "$level",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (level > 45) Color(0xFF081018) else contentColor
                        )
                    }
                }
                Spacer(modifier = Modifier.width(1.5.dp))
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                        .background(contentColor.copy(alpha = 0.55f))
                )
            }
        }

        StatusBarBatteryStyle.IOS_CLASSIC_HORIZONTAL -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = modifier
            ) {
                if (showPercent) {
                    Text(
                        text = "$level%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor
                    )
                }
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(12.dp)
                        .clip(RoundedCornerShape(3.5.dp))
                        .border(1.2.dp, contentColor.copy(alpha = 0.7f), RoundedCornerShape(3.5.dp))
                        .padding(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(level.coerceIn(6, 100) / 100f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(fillColor)
                    )
                }
            }
        }

        StatusBarBatteryStyle.IOS_VERTICAL_CAPSULE -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = modifier
            ) {
                Box(
                    modifier = Modifier
                        .width(11.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .border(1.dp, contentColor.copy(alpha = 0.75f), RoundedCornerShape(3.dp))
                        .padding(1.5.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((15f * (level.coerceIn(10, 100) / 100f)).dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(fillColor)
                    )
                }
                if (showPercent) {
                    Text(
                        text = "$level%",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }
        }

        StatusBarBatteryStyle.NEON_RING -> {
            Box(
                modifier = modifier.size(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = contentColor.copy(alpha = 0.2f),
                        style = Stroke(width = 2.2.dp.toPx())
                    )
                    drawArc(
                        color = fillColor,
                        startAngle = -90f,
                        sweepAngle = 360f * (level / 100f),
                        useCenter = false,
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                if (showPercent) {
                    Text(
                        text = "$level",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }
        }

        StatusBarBatteryStyle.BOLT_MINIMAL -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier
                    .clip(RoundedCornerShape(50))
                    .background(fillColor.copy(alpha = 0.22f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = fillColor,
                    modifier = Modifier.size(11.dp)
                )
                if (showPercent) {
                    Text(
                        text = "$level%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }
        }

        StatusBarBatteryStyle.DUAL_GRADIENT_BAR -> {
            Box(
                modifier = modifier
                    .width(34.dp)
                    .height(15.dp)
                    .clip(RoundedCornerShape(50))
                    .background(contentColor.copy(alpha = 0.2f))
                    .padding(1.5.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(level.coerceIn(10, 100) / 100f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(fillColor, Color(0xFF00E5FF))))
                )
                if (showPercent) {
                    Text(
                        text = "$level%",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun SignalBarsIcon(tint: Color) {
    Canvas(modifier = Modifier.size(width = 15.dp, height = 11.dp)) {
        val barWidth = size.width / 5.5f
        val gap = (size.width - barWidth * 4) / 3f
        val heights = listOf(0.35f, 0.55f, 0.78f, 1.0f)
        heights.forEachIndexed { index, ratio ->
            val bh = size.height * ratio
            drawRoundRect(
                color = tint,
                topLeft = Offset(index * (barWidth + gap), size.height - bh),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
    }
}
