package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "battery_indicator_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_ANIMATION_ID = stringPreferencesKey("selected_animation_id")
        val CUSTOM_ACCENT_ARGB = longPreferencesKey("custom_accent_argb")
        val USE_PRESET_COLORS = booleanPreferencesKey("use_preset_colors")
        val ANIMATION_SPEED = floatPreferencesKey("animation_speed")
        val SHOW_PERCENTAGE_IN_ANIM = booleanPreferencesKey("show_percentage_in_anim")
        val CUSTOM_PHOTO_PATH = stringPreferencesKey("custom_photo_path")
        val SELECTED_SOUND = stringPreferencesKey("selected_sound")
        val CUSTOM_SOUND_URI = stringPreferencesKey("custom_sound_uri")
        val CUSTOM_SOUND_NAME = stringPreferencesKey("custom_sound_name")
        val STATUS_BAR_BATTERY_STYLE = stringPreferencesKey("status_bar_battery_style")
        val DYNAMIC_PILL_STYLE = stringPreferencesKey("dynamic_pill_style")
        val NETWORK_STYLE = stringPreferencesKey("network_style")
        val TIME_FORMAT_STYLE = stringPreferencesKey("time_format_style")
        val SHOW_STATUS_BAR_PERCENT = booleanPreferencesKey("show_status_bar_percent")
        val STATUS_BAR_BACKDROP_INDEX = intPreferencesKey("status_bar_backdrop_index")
        val LIVE_STATUS_BAR_NOTIFICATION = booleanPreferencesKey("live_status_bar_notification")
        val FULL_ALARM_ENABLED = booleanPreferencesKey("full_alarm_enabled")
        val FULL_ALARM_THRESHOLD = intPreferencesKey("full_alarm_threshold")
        val LOW_ALARM_ENABLED = booleanPreferencesKey("low_alarm_enabled")
        val LOW_ALARM_THRESHOLD = intPreferencesKey("low_alarm_threshold")
        val ALARM_VIBRATE = booleanPreferencesKey("alarm_vibrate")
        val IN_APP_BATTERY_SAVER = booleanPreferencesKey("in_app_battery_saver")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            selectedAnimationId = prefs[Keys.SELECTED_ANIMATION_ID] ?: "ios_magsafe",
            customAccentArgb = prefs[Keys.CUSTOM_ACCENT_ARGB] ?: 0xFF30D158,
            usePresetColors = prefs[Keys.USE_PRESET_COLORS] ?: true,
            animationSpeed = prefs[Keys.ANIMATION_SPEED] ?: 1.0f,
            showPercentageInAnim = prefs[Keys.SHOW_PERCENTAGE_IN_ANIM] ?: true,
            customPhotoPath = prefs[Keys.CUSTOM_PHOTO_PATH],
            selectedSound = parseEnum(prefs[Keys.SELECTED_SOUND], ChargingSoundOption.IOS_MAGSAFE),
            customSoundUri = prefs[Keys.CUSTOM_SOUND_URI],
            customSoundName = prefs[Keys.CUSTOM_SOUND_NAME],
            statusBarBatteryStyle = parseEnum(
                prefs[Keys.STATUS_BAR_BATTERY_STYLE],
                StatusBarBatteryStyle.IOS_PILL_PERCENT
            ),
            dynamicPillStyle = parseEnum(
                prefs[Keys.DYNAMIC_PILL_STYLE],
                DynamicPillStyle.IOS_CHARGING_PILL
            ),
            networkStyle = parseEnum(prefs[Keys.NETWORK_STYLE], NetworkStyle.FIVE_G_IOS),
            timeFormatStyle = parseEnum(prefs[Keys.TIME_FORMAT_STYLE], TimeFormatStyle.FORMAT_12H),
            showStatusBarPercent = prefs[Keys.SHOW_STATUS_BAR_PERCENT] ?: true,
            statusBarBackdropIndex = prefs[Keys.STATUS_BAR_BACKDROP_INDEX] ?: 0,
            liveStatusBarNotification = prefs[Keys.LIVE_STATUS_BAR_NOTIFICATION] ?: false,
            fullAlarmEnabled = prefs[Keys.FULL_ALARM_ENABLED] ?: true,
            fullAlarmThreshold = prefs[Keys.FULL_ALARM_THRESHOLD] ?: 100,
            lowAlarmEnabled = prefs[Keys.LOW_ALARM_ENABLED] ?: false,
            lowAlarmThreshold = prefs[Keys.LOW_ALARM_THRESHOLD] ?: 20,
            alarmVibrate = prefs[Keys.ALARM_VIBRATE] ?: true,
            inAppBatterySaver = prefs[Keys.IN_APP_BATTERY_SAVER] ?: false
        )
    }

    suspend fun updateAnimation(id: String) {
        context.dataStore.edit { it[Keys.SELECTED_ANIMATION_ID] = id }
    }

    suspend fun updateAccentColor(argb: Long, usePresetColors: Boolean) {
        context.dataStore.edit {
            it[Keys.CUSTOM_ACCENT_ARGB] = argb
            it[Keys.USE_PRESET_COLORS] = usePresetColors
        }
    }

    suspend fun updateAnimationSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.ANIMATION_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun updateShowPercentageInAnim(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_PERCENTAGE_IN_ANIM] = show }
    }

    suspend fun saveCustomPhotoFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(context.filesDir, "custom_charging_photo_${System.currentTimeMillis()}.jpg")
            context.filesDir.listFiles()?.filter { it.name.startsWith("custom_charging_photo_") }?.forEach {
                it.delete()
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            context.dataStore.edit { it[Keys.CUSTOM_PHOTO_PATH] = destFile.absolutePath }
            destFile.absolutePath
        }.getOrNull()
    }

    suspend fun clearCustomPhoto() {
        withContext(Dispatchers.IO) {
            context.filesDir.listFiles()?.filter { it.name.startsWith("custom_charging_photo_") }?.forEach {
                it.delete()
            }
        }
        context.dataStore.edit { it.remove(Keys.CUSTOM_PHOTO_PATH) }
    }

    suspend fun updateSoundOption(option: ChargingSoundOption) {
        context.dataStore.edit { it[Keys.SELECTED_SOUND] = option.name }
    }

    suspend fun saveCustomAudioFromUri(uri: Uri, displayName: String?): String? = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(context.filesDir, "custom_charging_sound_${System.currentTimeMillis()}.audio")
            context.filesDir.listFiles()?.filter { it.name.startsWith("custom_charging_sound_") }?.forEach {
                it.delete()
            }
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            val uriString = Uri.fromFile(destFile).toString()
            context.dataStore.edit {
                it[Keys.CUSTOM_SOUND_URI] = uriString
                it[Keys.CUSTOM_SOUND_NAME] = displayName ?: "Custom Audio"
                it[Keys.SELECTED_SOUND] = ChargingSoundOption.CUSTOM_AUDIO.name
            }
            uriString
        }.getOrNull()
    }

    suspend fun updateStatusBarBatteryStyle(style: StatusBarBatteryStyle) {
        context.dataStore.edit { it[Keys.STATUS_BAR_BATTERY_STYLE] = style.name }
    }

    suspend fun updateDynamicPillStyle(style: DynamicPillStyle) {
        context.dataStore.edit { it[Keys.DYNAMIC_PILL_STYLE] = style.name }
    }

    suspend fun updateNetworkStyle(style: NetworkStyle) {
        context.dataStore.edit { it[Keys.NETWORK_STYLE] = style.name }
    }

    suspend fun updateTimeFormatStyle(style: TimeFormatStyle) {
        context.dataStore.edit { it[Keys.TIME_FORMAT_STYLE] = style.name }
    }

    suspend fun updateShowStatusBarPercent(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_STATUS_BAR_PERCENT] = show }
    }

    suspend fun updateStatusBarBackdrop(index: Int) {
        context.dataStore.edit { it[Keys.STATUS_BAR_BACKDROP_INDEX] = index }
    }

    suspend fun updateLiveStatusBarNotification(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LIVE_STATUS_BAR_NOTIFICATION] = enabled }
    }

    suspend fun updateFullAlarm(enabled: Boolean? = null, threshold: Int? = null) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.FULL_ALARM_ENABLED] = it }
            threshold?.let { prefs[Keys.FULL_ALARM_THRESHOLD] = it }
        }
    }

    suspend fun updateLowAlarm(enabled: Boolean? = null, threshold: Int? = null) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.LOW_ALARM_ENABLED] = it }
            threshold?.let { prefs[Keys.LOW_ALARM_THRESHOLD] = it }
        }
    }

    suspend fun updateAlarmVibrate(vibrate: Boolean) {
        context.dataStore.edit { it[Keys.ALARM_VIBRATE] = vibrate }
    }

    suspend fun updateInAppBatterySaver(enabled: Boolean) {
        context.dataStore.edit { it[Keys.IN_APP_BATTERY_SAVER] = enabled }
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
