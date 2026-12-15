package com.example.data

import androidx.compose.ui.graphics.Color

data class BatteryTelemetry(
    val level: Int = 82,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val chargeSource: String = "Unplugged",
    val statusLabel: String = "On Battery",
    val healthLabel: String = "Good",
    val healthScore: Int = 96,
    val temperatureC: Float = 31.4f,
    val voltageMv: Int = 4120,
    val currentNowMa: Int = 0,
    val currentAvgMa: Int = 0,
    val estimatedWatts: Float = 0f,
    val technology: String = "Li-ion",
    val chargeCounterMah: Int = 0,
    val isPowerSaveMode: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

data class TelemetrySample(
    val timestampMs: Long,
    val level: Int,
    val watts: Float,
    val temperatureC: Float
)

enum class AnimationCategory(val label: String) {
    ALL("All"),
    IOS_MINIMAL("iOS & Rings"),
    NEON_CYBER("Neon & Cyber"),
    ELEMENTS("Elements"),
    PULSE_SPEED("Pulse & Speed")
}

enum class AnimationStyleType {
    IOS_MAGSAFE,
    NEON_CORE,
    FIRE_EMBERS,
    WATER_WAVE,
    GALAXY_ORBIT,
    HEART_PULSE,
    BATTERY_RING,
    CYBER_GRID,
    PLASMA_VORTEX,
    SPEED_GAUGE,
    EMERALD_CAPSULE,
    PRISM_AURORA
}

data class ChargingAnimationPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: AnimationCategory,
    val styleType: AnimationStyleType,
    val primaryColor: Color,
    val secondaryColor: Color,
    val badge: String? = null
)

object ChargingCatalog {
    val presets: List<ChargingAnimationPreset> = listOf(
        ChargingAnimationPreset(
            id = "ios_magsafe",
            name = "iOS MagSafe Ring",
            subtitle = "Crisp magnetic snap & emerald arc",
            category = AnimationCategory.IOS_MINIMAL,
            styleType = AnimationStyleType.IOS_MAGSAFE,
            primaryColor = Color(0xFF30D158),
            secondaryColor = Color(0xFF00E5FF),
            badge = "iOS"
        ),
        ChargingAnimationPreset(
            id = "neon_core",
            name = "Neon Pulse Core",
            subtitle = "Dual electric rings & energy sparks",
            category = AnimationCategory.NEON_CYBER,
            styleType = AnimationStyleType.NEON_CORE,
            primaryColor = Color(0xFF00E5FF),
            secondaryColor = Color(0xFFA855F7),
            badge = "POPULAR"
        ),
        ChargingAnimationPreset(
            id = "fire_embers",
            name = "Inferno Embers",
            subtitle = "Rising plasma sparks & molten glow",
            category = AnimationCategory.ELEMENTS,
            styleType = AnimationStyleType.FIRE_EMBERS,
            primaryColor = Color(0xFFFF6B00),
            secondaryColor = Color(0xFFFF2D55)
        ),
        ChargingAnimationPreset(
            id = "water_wave",
            name = "Aqua Liquid Fill",
            subtitle = "Fluid wave rising to battery level",
            category = AnimationCategory.ELEMENTS,
            styleType = AnimationStyleType.WATER_WAVE,
            primaryColor = Color(0xFF0A84FF),
            secondaryColor = Color(0xFF00E5FF)
        ),
        ChargingAnimationPreset(
            id = "galaxy_orbit",
            name = "Galaxy Orbit",
            subtitle = "Cosmic starfield & orbital rings",
            category = AnimationCategory.ELEMENTS,
            styleType = AnimationStyleType.GALAXY_ORBIT,
            primaryColor = Color(0xFFA855F7),
            secondaryColor = Color(0xFF38BDF8)
        ),
        ChargingAnimationPreset(
            id = "heart_pulse",
            name = "Heart Beat Glow",
            subtitle = "Rhythmic radiant pulse wave",
            category = AnimationCategory.PULSE_SPEED,
            styleType = AnimationStyleType.HEART_PULSE,
            primaryColor = Color(0xFFFF375F),
            secondaryColor = Color(0xFFFF9F0A)
        ),
        ChargingAnimationPreset(
            id = "battery_ring",
            name = "iOS Precision Ring",
            subtitle = "Segmented tick dial & clean readout",
            category = AnimationCategory.IOS_MINIMAL,
            styleType = AnimationStyleType.BATTERY_RING,
            primaryColor = Color(0xFF30D158),
            secondaryColor = Color(0xFF64D2FF),
            badge = "iOS"
        ),
        ChargingAnimationPreset(
            id = "cyber_grid",
            name = "Cyber Matrix",
            subtitle = "Scanning laser grid & synth bars",
            category = AnimationCategory.NEON_CYBER,
            styleType = AnimationStyleType.CYBER_GRID,
            primaryColor = Color(0xFF00FFA3),
            secondaryColor = Color(0xFF00E5FF)
        ),
        ChargingAnimationPreset(
            id = "plasma_vortex",
            name = "Plasma Vortex",
            subtitle = "Rotating multi-hue energy halo",
            category = AnimationCategory.NEON_CYBER,
            styleType = AnimationStyleType.PLASMA_VORTEX,
            primaryColor = Color(0xFFE879F9),
            secondaryColor = Color(0xFF22D3EE)
        ),
        ChargingAnimationPreset(
            id = "speed_gauge",
            name = "Turbo Speedometer",
            subtitle = "Live wattage arc & turbo needle",
            category = AnimationCategory.PULSE_SPEED,
            styleType = AnimationStyleType.SPEED_GAUGE,
            primaryColor = Color(0xFFFF9F0A),
            secondaryColor = Color(0xFF30D158)
        ),
        ChargingAnimationPreset(
            id = "emerald_capsule",
            name = "iOS Liquid Pill",
            subtitle = "Vertical glass capsule with bolt",
            category = AnimationCategory.IOS_MINIMAL,
            styleType = AnimationStyleType.EMERALD_CAPSULE,
            primaryColor = Color(0xFF34C759),
            secondaryColor = Color(0xFF5AC8FA)
        ),
        ChargingAnimationPreset(
            id = "prism_aurora",
            name = "Prism Aurora",
            subtitle = "Northern lights ribbon shimmer",
            category = AnimationCategory.ELEMENTS,
            styleType = AnimationStyleType.PRISM_AURORA,
            primaryColor = Color(0xFF2DD4BF),
            secondaryColor = Color(0xFF818CF8)
        )
    )

    val accentColors: List<Pair<String, Long>> = listOf(
        "iOS Green" to 0xFF30D158,
        "Electric Cyan" to 0xFF00E5FF,
        "Plasma Violet" to 0xFFA855F7,
        "Solar Amber" to 0xFFFF9F0A,
        "Ember Coral" to 0xFFFF375F,
        "iOS Blue" to 0xFF0A84FF
    )

    fun findById(id: String): ChargingAnimationPreset =
        presets.firstOrNull { it.id == id } ?: presets.first()
}

enum class StatusBarBatteryStyle(val title: String, val subtitle: String) {
    IOS_PILL_PERCENT("iOS 16+ Pill", "Percentage inside dynamic battery body"),
    IOS_CLASSIC_HORIZONTAL("iOS Classic", "Sleek horizontal capsule + side label"),
    IOS_VERTICAL_CAPSULE("Vertical Pod", "Compact tall iOS widget battery bar"),
    NEON_RING("Neon Ring", "Circular progress halo around %"),
    BOLT_MINIMAL("Bolt Minimal", "Clean badge with high-contrast lightning"),
    DUAL_GRADIENT_BAR("Gradient Pill", "Dual-tone neon status indicator")
}

enum class DynamicPillStyle(val title: String) {
    IOS_CHARGING_PILL("iOS Dynamic Pill"),
    WAVE_SPECTRUM("Wave Spectrum"),
    CYBER_CAPSULE("Cyber Telemetry"),
    MINIMAL_COMPACT("Minimal Dot"),
    OFF("Hidden")
}

enum class NetworkStyle(val title: String, val badge: String) {
    FIVE_G_IOS("5G iOS", "5G"),
    FIVE_G_ULTRA("5G+ UW", "5G+"),
    LTE_PRO("LTE Pro", "LTE"),
    WIFI_SIGNAL("Wi-Fi 6E", "Wi-Fi")
}

enum class TimeFormatStyle(val title: String) {
    FORMAT_12H("12-Hour"),
    FORMAT_24H("24-Hour"),
    WITH_SECONDS("Live Seconds")
}

enum class ChargingSoundOption(val title: String, val subtitle: String) {
    IOS_MAGSAFE("iOS MagSafe Chime", "Crisp two-note rising bell"),
    NEON_SURGE("Neon Power Up", "Electric synth harmonic sweep"),
    CRYSTAL_DING("Crystal Resonance", "Soft pure chime tone"),
    WARP_PULSE("Warp Pulse", "Futuristic dual-pulse chime"),
    CUSTOM_AUDIO("Custom Sound File", "Use your own picked audio track"),
    SILENT("Silent", "No chime on plug-in")
}

data class UserPreferences(
    val selectedAnimationId: String = "ios_magsafe",
    val customAccentArgb: Long = 0xFF30D158,
    val usePresetColors: Boolean = true,
    val animationSpeed: Float = 1.0f,
    val showPercentageInAnim: Boolean = true,
    val customPhotoPath: String? = null,
    val selectedSound: ChargingSoundOption = ChargingSoundOption.IOS_MAGSAFE,
    val customSoundUri: String? = null,
    val customSoundName: String? = null,
    val statusBarBatteryStyle: StatusBarBatteryStyle = StatusBarBatteryStyle.IOS_PILL_PERCENT,
    val dynamicPillStyle: DynamicPillStyle = DynamicPillStyle.IOS_CHARGING_PILL,
    val networkStyle: NetworkStyle = NetworkStyle.FIVE_G_IOS,
    val timeFormatStyle: TimeFormatStyle = TimeFormatStyle.FORMAT_12H,
    val showStatusBarPercent: Boolean = true,
    val statusBarBackdropIndex: Int = 0,
    val liveStatusBarNotification: Boolean = false,
    val fullAlarmEnabled: Boolean = true,
    val fullAlarmThreshold: Int = 100,
    val lowAlarmEnabled: Boolean = false,
    val lowAlarmThreshold: Int = 20,
    val alarmVibrate: Boolean = true,
    val inAppBatterySaver: Boolean = false
)
