package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BatteryTelemetry
import com.example.data.TelemetrySample
import com.example.data.UserPreferences
import com.example.ui.components.HealthRadialGauge
import com.example.ui.components.TelemetrySparklineChart
import com.example.ui.theme.LocalSemanticBatteryColors
import java.util.Locale

@Composable
fun BatteryHealthScreen(
    telemetry: BatteryTelemetry,
    history: List<TelemetrySample>,
    preferences: UserPreferences,
    onRefresh: () -> Unit,
    onToggleInAppBatterySaver: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semanticColors = LocalSemanticBatteryColors.current
    val healthTint = when {
        telemetry.healthScore >= 85 -> semanticColors.chargeGreen
        telemetry.healthScore >= 65 -> semanticColors.solarAmber
        else -> semanticColors.emberRed
    }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Battery Health & Speed",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "Live hardware diagnostics from BatteryManager",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                            .testTag("refresh_telemetry_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh battery telemetry",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Health Gauge + Live Wattage Overview Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HealthRadialGauge(
                            score = telemetry.healthScore,
                            label = telemetry.healthLabel,
                            accentColor = healthTint
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (telemetry.isCharging) "Fast Power Flow" else "Active Discharge",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.1f", telemetry.estimatedWatts)} W • ${telemetry.currentNowMa} mA",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Source: ${telemetry.chargeSource} • ${telemetry.technology}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Live Power Speed Chart
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Power Speed Monitor (W)", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${history.size.coerceAtLeast(1)} samples",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TelemetrySparklineChart(
                            samples = history,
                            lineColor = if (telemetry.isCharging) semanticColors.chargeGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 2x2 Hardware Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricTile(
                            title = "Temperature",
                            value = "${String.format(Locale.US, "%.1f", telemetry.temperatureC)} °C",
                            subtitle = if (telemetry.temperatureC < 38f) "Optimal thermal range" else "Warm — keep ventilated",
                            icon = Icons.Rounded.Thermostat,
                            tint = if (telemetry.temperatureC < 38f) semanticColors.neonCyan else semanticColors.solarAmber,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            title = "Voltage",
                            value = "${String.format(Locale.US, "%.2f", telemetry.voltageMv / 1000f)} V",
                            subtitle = "${telemetry.voltageMv} mV cell rail",
                            icon = Icons.Rounded.ElectricalServices,
                            tint = semanticColors.plasmaPurple,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricTile(
                            title = "Current Flow",
                            value = "${telemetry.currentNowMa} mA",
                            subtitle = "Avg ${telemetry.currentAvgMa} mA",
                            icon = Icons.Rounded.Bolt,
                            tint = semanticColors.chargeGreen,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            title = "Charge Counter",
                            value = if (telemetry.chargeCounterMah > 0) "${telemetry.chargeCounterMah} mAh" else "${telemetry.level}%",
                            subtitle = "System Power Save: ${if (telemetry.isPowerSaveMode) "ON" else "OFF"}",
                            icon = Icons.Rounded.Memory,
                            tint = semanticColors.iosBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // One-Tap Battery Saver Card
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = if (preferences.inAppBatterySaver || telemetry.isPowerSaveMode) {
                            semanticColors.chargeGreen.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (preferences.inAppBatterySaver || telemetry.isPowerSaveMode) {
                                semanticColors.chargeGreen.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            MaterialTheme.shapes.large
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BatterySaver,
                                    contentDescription = null,
                                    tint = semanticColors.chargeGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "One-Tap Battery Saver",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Reduces animation power draw & opens system Battery Saver",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = preferences.inAppBatterySaver,
                                onCheckedChange = onToggleInAppBatterySaver,
                                modifier = Modifier.testTag("toggle_inapp_battery_saver")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onToggleInAppBatterySaver(true)
                                    val intent = Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
                                    runCatching { context.startActivity(intent) }.onFailure {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_POWER_USAGE_SUMMARY)) }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = semanticColors.chargeGreen,
                                    contentColor = Color(0xFF031F0B)
                                ),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("system_battery_saver_button")
                            ) {
                                Text("System Saver", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            }

                            OutlinedButton(
                                onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }
                                },
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("display_settings_button")
                            ) {
                                Icon(Icons.Rounded.Brightness6, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Brightness")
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
private fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
