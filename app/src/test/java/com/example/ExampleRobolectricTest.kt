package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BatteryMonitor
import com.example.data.ChargingCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Battery Indicator iOS", appName)
  }

  @Test
  fun `charging catalog has presets and battery monitor reads state`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertTrue(ChargingCatalog.presets.size >= 12)
    val monitor = BatteryMonitor(context)
    val telemetry = monitor.telemetry.value
    assertTrue(telemetry.level in 0..100)
  }
}
