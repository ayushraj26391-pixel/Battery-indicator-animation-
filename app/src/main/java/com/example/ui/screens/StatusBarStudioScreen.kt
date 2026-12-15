package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.BatteryTelemetry
import com.example.data.ChargingCatalog
import com.example.data.DynamicPillStyle
import com.example.data.NetworkStyle
import com.example.data.StatusBarBatteryStyle
import com.example.data.TimeFormatStyle
import com.example.data.UserPreferences
import com.example.ui.components.IosStatusBarPreview
import com.example.ui.components.StatusBarBatteryIcon
import com.example.ui.theme.LocalSemanticBatteryColors

@Composable
fun StatusBarStudioScreen(
    telemetry: BatteryTelemetry,
    preferences: UserPreferences,
    onSelectBatteryStyle: (StatusBarBatteryStyle) -> Unit,
    onSelectPillStyle: (DynamicPillStyle) -> Unit,
    onSelectNetworkStyle: (NetworkStyle) -> Unit,
    onSelectTimeFormat: (TimeFormatStyle) -> Unit,
    onToggleShowPercent: (Boolean) -> Unit,
    onSelectBackdrop: (Int) -> Unit,
    onToggleLiveNotification: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semanticColors = LocalSemanticBatteryColors.current
    val activePreset = ChargingCatalog.findById(preferences.selectedAnimationId)
    val accentColor = if (preferences.usePresetColors) {
        activePreset.primaryColor
    } else {
        Color(preferences.customAccentArgb)
    }

    var permissionDeniedTip by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                permissionDeniedTip = false
                onToggleLiveNotification(true)
            } else {
                permissionDeniedTip = true
                onToggleLiveNotification(false)
            }
        }
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "iOS Status Bar Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Customize battery icon, Dynamic Island pill, 5G badge & clock",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Live Interactive iOS Status Bar + Dynamic Pill Preview
            item {
                IosStatusBarPreview(
                    telemetry = telemetry,
                    batteryStyle = preferences.statusBarBatteryStyle,
                    pillStyle = preferences.dynamicPillStyle,
                    networkStyle = preferences.networkStyle,
                    timeFormatStyle = preferences.timeFormatStyle,
                    showPercentage = preferences.showStatusBarPercent,
                    backdropIndex = preferences.statusBarBackdropIndex,
                    customPhotoPath = preferences.customPhotoPath,
                    accentColor = accentColor,
                    modifier = Modifier.testTag("ios_status_bar_preview")
                )
            }

            // Live System Status Bar Notification Toggle
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = if (preferences.liveStatusBarNotification) {
                            semanticColors.chargeGreen.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (preferences.liveStatusBarNotification) {
                                semanticColors.chargeGreen.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            MaterialTheme.shapes.medium
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Live Android Status Bar Icon",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Pin your iOS battery % icon to the system status bar",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = preferences.liveStatusBarNotification,
                                onCheckedChange = { wantEnable ->
                                    if (!wantEnable) {
                                        onToggleLiveNotification(false)
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            permissionDeniedTip = false
                                            onToggleLiveNotification(true)
                                        } else {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    } else {
                                        onToggleLiveNotification(true)
                                    }
                                },
                                modifier = Modifier.testTag("toggle_live_statusbar_notif")
                            )
                        }
                        if (permissionDeniedTip) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Notification permission is needed to pin the live battery icon in your status bar.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = semanticColors.emberRed
                            )
                        }
                    }
                }
            }

            // Battery Icon Styles
            item {
                SectionCard(
                    title = "iOS Battery Indicator Style",
                    icon = Icons.Rounded.BatteryChargingFull
                ) {
                    val rows = StatusBarBatteryStyle.entries.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { style ->
                                    val selected = style == preferences.statusBarBatteryStyle
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(MaterialTheme.shapes.small)
                                            .background(
                                                if (selected) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                } else {
                                                    MaterialTheme.colorScheme.surface
                                                }
                                            )
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                shape = MaterialTheme.shapes.small
                                            )
                                            .clickable { onSelectBatteryStyle(style) }
                                            .padding(12.dp)
                                            .testTag("battery_style_${style.name}"),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF0A0F1A)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            StatusBarBatteryIcon(
                                                style = style,
                                                level = telemetry.level,
                                                isCharging = telemetry.isCharging,
                                                showPercent = true,
                                                accentColor = accentColor,
                                                contentColor = Color.White
                                            )
                                        }
                                        Text(
                                            text = style.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = style.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Show Percentage Label", style = MaterialTheme.typography.bodyLarge)
                            Switch(
                                checked = preferences.showStatusBarPercent,
                                onCheckedChange = onToggleShowPercent,
                                modifier = Modifier.testTag("toggle_statusbar_percent")
                            )
                        }
                    }
                }
            }

            // Dynamic Island Pill Styles
            item {
                SectionCard(
                    title = "Dynamic Island Pill",
                    icon = Icons.Rounded.Wallpaper
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DynamicPillStyle.entries) { pill ->
                            FilterChip(
                                selected = pill == preferences.dynamicPillStyle,
                                onClick = { onSelectPillStyle(pill) },
                                label = { Text(pill.title) },
                                modifier = Modifier.testTag("pill_style_${pill.name}")
                            )
                        }
                    }
                }
            }

            // Network 5G & Clock Style
            item {
                SectionCard(
                    title = "Network 5G & Time Format",
                    icon = Icons.Rounded.SignalCellularAlt
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NetworkStyle.entries) { net ->
                                FilterChip(
                                    selected = net == preferences.networkStyle,
                                    onClick = { onSelectNetworkStyle(net) },
                                    label = { Text(net.title) },
                                    modifier = Modifier.testTag("network_style_${net.name}")
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Clock", style = MaterialTheme.typography.labelLarge)
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TimeFormatStyle.entries) { tf ->
                                FilterChip(
                                    selected = tf == preferences.timeFormatStyle,
                                    onClick = { onSelectTimeFormat(tf) },
                                    label = { Text(tf.title) },
                                    modifier = Modifier.testTag("time_format_${tf.name}")
                                )
                            }
                        }

                        val backdrops = listOf("Obsidian", "Cosmic", "Sunset", "iOS Light", "My Photo")
                        Text("Preview Backdrop", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(backdrops.indices.toList()) { idx ->
                                FilterChip(
                                    selected = idx == preferences.statusBarBackdropIndex,
                                    onClick = { onSelectBackdrop(idx) },
                                    label = { Text(backdrops[idx]) },
                                    modifier = Modifier.testTag("backdrop_chip_$idx")
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}
