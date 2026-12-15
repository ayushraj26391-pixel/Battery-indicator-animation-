package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AlarmsSettingsScreen
import com.example.ui.screens.BatteryHealthScreen
import com.example.ui.screens.ChargingTheaterOverlay
import com.example.ui.screens.HomeAnimationsScreen
import com.example.ui.screens.StatusBarStudioScreen
import com.example.ui.theme.LocalSemanticBatteryColors

const val ROUTE_ANIMATIONS = "animations"
const val ROUTE_STATUS_BAR = "status_bar"
const val ROUTE_HEALTH = "health"
const val ROUTE_ALARMS = "alarms"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val appTabs = listOf(
    NavTab(ROUTE_ANIMATIONS, "Animations", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavTab(ROUTE_STATUS_BAR, "Status Bar", Icons.Rounded.Tune, Icons.Outlined.Tune),
    NavTab(ROUTE_HEALTH, "Health", Icons.Rounded.BatteryChargingFull, Icons.Outlined.BatteryChargingFull),
    NavTab(ROUTE_ALARMS, "Alarms", Icons.Rounded.Alarm, Icons.Outlined.Alarm)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatteryAppRoot(viewModel: MainViewModel = viewModel()) {
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val showTheater by viewModel.showTheaterOverlay.collectAsStateWithLifecycle()
    val isAlarmRinging by viewModel.isAlarmRinging.collectAsStateWithLifecycle()
    val activeAlarmBanner by viewModel.activeAlarmBanner.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val semanticColors = LocalSemanticBatteryColors.current

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Battery iOS",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (telemetry.isCharging) semanticColors.chargeGreen.copy(alpha = 0.16f)
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    if (telemetry.isCharging) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = semanticColors.chargeGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = "${telemetry.level}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (telemetry.isCharging) semanticColors.chargeGreen else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.openTheaterMode() },
                                modifier = Modifier.testTag("topbar_preview_theater")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = "Launch full screen charging animation",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            appTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            appTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        AnimatedVisibility(visible = isAlarmRinging && activeAlarmBanner != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                                    .clip(MaterialTheme.shapes.small)
                                    .background(semanticColors.emberRed.copy(alpha = 0.2f))
                                    .border(1.dp, semanticColors.emberRed, MaterialTheme.shapes.small)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = activeAlarmBanner ?: "Battery Alarm Active",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = { viewModel.stopAlarm() },
                                    colors = ButtonDefaults.buttonColors(containerColor = semanticColors.emberRed),
                                    modifier = Modifier.testTag("banner_stop_alarm")
                                ) {
                                    Icon(Icons.Rounded.NotificationsOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Stop")
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_ANIMATIONS,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(ROUTE_ANIMATIONS) {
                                HomeAnimationsScreen(
                                    telemetry = telemetry,
                                    preferences = preferences,
                                    selectedCategory = selectedCategory,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectAnimation = viewModel::selectAnimation,
                                    onSelectAccentColor = viewModel::selectAccentColor,
                                    onUpdateSpeed = viewModel::updateAnimationSpeed,
                                    onToggleShowPercentage = viewModel::toggleShowPercentageInAnim,
                                    onPickCustomPhoto = viewModel::setCustomPhotoUri,
                                    onClearCustomPhoto = viewModel::clearCustomPhoto,
                                    onLaunchTheater = viewModel::openTheaterMode
                                )
                            }
                            composable(ROUTE_STATUS_BAR) {
                                StatusBarStudioScreen(
                                    telemetry = telemetry,
                                    preferences = preferences,
                                    onSelectBatteryStyle = viewModel::updateStatusBarBatteryStyle,
                                    onSelectPillStyle = viewModel::updateDynamicPillStyle,
                                    onSelectNetworkStyle = viewModel::updateNetworkStyle,
                                    onSelectTimeFormat = viewModel::updateTimeFormatStyle,
                                    onToggleShowPercent = viewModel::toggleShowStatusBarPercent,
                                    onSelectBackdrop = viewModel::updateStatusBarBackdrop,
                                    onToggleLiveNotification = viewModel::setLiveStatusBarNotification
                                )
                            }
                            composable(ROUTE_HEALTH) {
                                BatteryHealthScreen(
                                    telemetry = telemetry,
                                    history = history,
                                    preferences = preferences,
                                    onRefresh = viewModel::refreshTelemetry,
                                    onToggleInAppBatterySaver = viewModel::toggleInAppBatterySaver
                                )
                            }
                            composable(ROUTE_ALARMS) {
                                AlarmsSettingsScreen(
                                    preferences = preferences,
                                    isAlarmRinging = isAlarmRinging,
                                    onUpdateFullAlarm = viewModel::updateFullAlarm,
                                    onUpdateLowAlarm = viewModel::updateLowAlarm,
                                    onToggleVibrate = viewModel::toggleAlarmVibrate,
                                    onSelectSound = viewModel::selectSoundOption,
                                    onSetCustomAudio = viewModel::setCustomAudioUri,
                                    onTestChime = viewModel::testCurrentChime,
                                    onTestAlarm = viewModel::testAlarmSound,
                                    onStopAlarm = viewModel::stopAlarm
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showTheater,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ChargingTheaterOverlay(
                telemetry = telemetry,
                preferences = preferences,
                onDismiss = viewModel::closeTheaterMode
            )
        }
    }
}
