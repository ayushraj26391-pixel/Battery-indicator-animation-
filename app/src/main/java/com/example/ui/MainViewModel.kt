package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ChargingAudioPlayer
import com.example.data.AnimationCategory
import com.example.data.BatteryMonitor
import com.example.data.BatteryTelemetry
import com.example.data.ChargingSoundOption
import com.example.data.DynamicPillStyle
import com.example.data.NetworkStyle
import com.example.data.PreferencesRepository
import com.example.data.StatusBarBatteryStyle
import com.example.data.TelemetrySample
import com.example.data.TimeFormatStyle
import com.example.data.UserPreferences
import com.example.service.BatteryIndicatorService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val batteryMonitor = BatteryMonitor(appContext)
    private val preferencesRepository = PreferencesRepository(appContext)
    private val audioPlayer = ChargingAudioPlayer(appContext)

    val telemetry: StateFlow<BatteryTelemetry> = batteryMonitor.telemetry
    val history: StateFlow<List<TelemetrySample>> = batteryMonitor.history

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    private val _selectedCategory = MutableStateFlow(AnimationCategory.ALL)
    val selectedCategory: StateFlow<AnimationCategory> = _selectedCategory.asStateFlow()

    private val _showTheaterOverlay = MutableStateFlow(false)
    val showTheaterOverlay: StateFlow<Boolean> = _showTheaterOverlay.asStateFlow()

    private val _isAlarmRinging = MutableStateFlow(false)
    val isAlarmRinging: StateFlow<Boolean> = _isAlarmRinging.asStateFlow()

    private val _activeAlarmBanner = MutableStateFlow<String?>(null)
    val activeAlarmBanner: StateFlow<String?> = _activeAlarmBanner.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var triggeredFullLevel = false
    private var triggeredLowLevel = false

    init {
        batteryMonitor.start()

        viewModelScope.launch {
            batteryMonitor.powerConnectedEvents.collect {
                val prefs = preferences.value
                audioPlayer.playChargingChime(
                    option = prefs.selectedSound,
                    customUriString = prefs.customSoundUri,
                    vibrate = prefs.alarmVibrate
                )
            }
        }

        viewModelScope.launch {
            combine(telemetry, preferences) { t, p -> t to p }.collect { (t, p) ->
                if (p.fullAlarmEnabled && t.isCharging && t.level >= p.fullAlarmThreshold) {
                    if (!triggeredFullLevel) {
                        triggeredFullLevel = true
                        triggerInAppAlarm("Full Charge Reached (${t.level}%)! Unplug your charger.")
                    }
                } else if (!t.isCharging || t.level < p.fullAlarmThreshold - 2) {
                    triggeredFullLevel = false
                }

                if (p.lowAlarmEnabled && !t.isCharging && t.level <= p.lowAlarmThreshold) {
                    if (!triggeredLowLevel) {
                        triggeredLowLevel = true
                        triggerInAppAlarm("Low Battery Alert (${t.level}%)! Connect a charger soon.")
                    }
                } else if (t.isCharging || t.level > p.lowAlarmThreshold + 3) {
                    triggeredLowLevel = false
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.stopAlarm()
        batteryMonitor.stop()
    }

    fun selectCategory(category: AnimationCategory) {
        _selectedCategory.value = category
    }

    fun openTheaterMode() {
        _showTheaterOverlay.value = true
    }

    fun closeTheaterMode() {
        _showTheaterOverlay.value = false
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun selectAnimation(id: String) {
        viewModelScope.launch {
            preferencesRepository.updateAnimation(id)
        }
    }

    fun selectAccentColor(argb: Long, usePresetColors: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAccentColor(argb, usePresetColors)
        }
    }

    fun updateAnimationSpeed(speed: Float) {
        viewModelScope.launch {
            preferencesRepository.updateAnimationSpeed(speed)
        }
    }

    fun toggleShowPercentageInAnim(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowPercentageInAnim(show)
        }
    }

    fun setCustomPhotoUri(uri: Uri) {
        viewModelScope.launch {
            val savedPath = preferencesRepository.saveCustomPhotoFromUri(uri)
            _statusMessage.value = if (savedPath != null) {
                "Custom charging photo applied!"
            } else {
                "Could not load selected photo."
            }
        }
    }

    fun clearCustomPhoto() {
        viewModelScope.launch {
            preferencesRepository.clearCustomPhoto()
            _statusMessage.value = "Custom photo removed"
        }
    }

    fun selectSoundOption(option: ChargingSoundOption) {
        viewModelScope.launch {
            preferencesRepository.updateSoundOption(option)
            if (option != ChargingSoundOption.SILENT) {
                audioPlayer.playChargingChime(option, preferences.value.customSoundUri, preferences.value.alarmVibrate)
            }
        }
    }

    fun setCustomAudioUri(uri: Uri, name: String?) {
        viewModelScope.launch {
            val saved = preferencesRepository.saveCustomAudioFromUri(uri, name)
            if (saved != null) {
                audioPlayer.playChargingChime(ChargingSoundOption.CUSTOM_AUDIO, saved, preferences.value.alarmVibrate)
                _statusMessage.value = "Custom charging sound saved!"
            } else {
                _statusMessage.value = "Could not load selected audio file."
            }
        }
    }

    fun testCurrentChime() {
        val prefs = preferences.value
        audioPlayer.playChargingChime(prefs.selectedSound, prefs.customSoundUri, prefs.alarmVibrate)
    }

    fun updateStatusBarBatteryStyle(style: StatusBarBatteryStyle) {
        viewModelScope.launch {
            preferencesRepository.updateStatusBarBatteryStyle(style)
            if (preferences.value.liveStatusBarNotification) {
                BatteryIndicatorService.syncServiceState(appContext, preferences.value.copy(statusBarBatteryStyle = style))
            }
        }
    }

    fun updateDynamicPillStyle(style: DynamicPillStyle) {
        viewModelScope.launch {
            preferencesRepository.updateDynamicPillStyle(style)
        }
    }

    fun updateNetworkStyle(style: NetworkStyle) {
        viewModelScope.launch {
            preferencesRepository.updateNetworkStyle(style)
        }
    }

    fun updateTimeFormatStyle(style: TimeFormatStyle) {
        viewModelScope.launch {
            preferencesRepository.updateTimeFormatStyle(style)
        }
    }

    fun toggleShowStatusBarPercent(show: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateShowStatusBarPercent(show)
        }
    }

    fun updateStatusBarBackdrop(index: Int) {
        viewModelScope.launch {
            preferencesRepository.updateStatusBarBackdrop(index)
        }
    }

    fun setLiveStatusBarNotification(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateLiveStatusBarNotification(enabled)
            BatteryIndicatorService.syncServiceState(
                appContext,
                preferences.value.copy(liveStatusBarNotification = enabled)
            )
            _statusMessage.value = if (enabled) {
                "Live iOS Battery Indicator active in status bar"
            } else {
                "Live Status Bar indicator paused"
            }
        }
    }

    fun updateFullAlarm(enabled: Boolean? = null, threshold: Int? = null) {
        viewModelScope.launch {
            preferencesRepository.updateFullAlarm(enabled, threshold)
        }
    }

    fun updateLowAlarm(enabled: Boolean? = null, threshold: Int? = null) {
        viewModelScope.launch {
            preferencesRepository.updateLowAlarm(enabled, threshold)
        }
    }

    fun toggleAlarmVibrate(vibrate: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAlarmVibrate(vibrate)
        }
    }

    fun toggleInAppBatterySaver(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateInAppBatterySaver(enabled)
            _statusMessage.value = if (enabled) {
                "Eco Preview Mode enabled (reduced animation frame rate)"
            } else {
                "Full 60fps animation quality restored"
            }
        }
    }

    fun testAlarmSound() {
        triggerInAppAlarm("Test Alarm: Battery reached ${preferences.value.fullAlarmThreshold}%!")
    }

    private fun triggerInAppAlarm(message: String) {
        _isAlarmRinging.value = true
        _activeAlarmBanner.value = message
        audioPlayer.startAlarmLoop(preferences.value.alarmVibrate)
    }

    fun stopAlarm() {
        _isAlarmRinging.value = false
        _activeAlarmBanner.value = null
        audioPlayer.stopAlarm()
    }

    fun refreshTelemetry() {
        batteryMonitor.refresh()
    }
}
