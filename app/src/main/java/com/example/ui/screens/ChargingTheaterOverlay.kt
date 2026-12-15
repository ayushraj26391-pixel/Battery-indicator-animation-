package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BatteryTelemetry
import com.example.data.ChargingCatalog
import com.example.data.UserPreferences
import com.example.ui.components.ChargingAnimationView
import com.example.ui.components.DynamicIslandPill
import java.util.Locale

@Composable
fun ChargingTheaterOverlay(
    telemetry: BatteryTelemetry,
    preferences: UserPreferences,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val preset = ChargingCatalog.findById(preferences.selectedAnimationId)
    val primary = if (preferences.usePresetColors) preset.primaryColor else Color(preferences.customAccentArgb)
    val secondary = if (preferences.usePresetColors) preset.secondaryColor else MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04060B))
            .clickable { onDismiss() }
            .testTag("charging_theater_overlay")
    ) {
        ChargingAnimationView(
            preset = preset,
            primaryColor = primary,
            secondaryColor = secondary,
            batteryLevel = telemetry.level,
            isCharging = true,
            showPercentage = preferences.showPercentageInAnim,
            speedMultiplier = preferences.animationSpeed,
            customPhotoPath = preferences.customPhotoPath,
            batterySaverMode = preferences.inAppBatterySaver,
            modifier = Modifier.fillMaxSize()
        )

        // Top Dynamic Island Pill + Close Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.size(48.dp))
            DynamicIslandPill(
                pillStyle = preferences.dynamicPillStyle,
                telemetry = telemetry.copy(isCharging = true),
                accentColor = primary,
                expanded = false,
                onClick = {}
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .testTag("close_theater_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Exit full screen animation",
                    tint = Color.White
                )
            }
        }

        // Bottom Live Telemetry HUD
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xAA0C1220))
                    .border(1.dp, primary.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.1f", telemetry.estimatedWatts)} W",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Thermostat,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${String.format(Locale.US, "%.1f", telemetry.temperatureC)}°C",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
                Text(
                    text = telemetry.chargeSource,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFA3B1CC)
                )
            }
            Text(
                text = "Tap anywhere to return",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}
