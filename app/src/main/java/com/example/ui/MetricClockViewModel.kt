package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockPreferences
import com.example.data.WidgetAppearanceConfig
import com.example.data.WidgetBackgroundMode
import com.example.data.WidgetTimeFont
import com.example.data.WidgetVariant
import com.example.metric.MetricTimeEngine
import com.example.widget.MetricClockWidgetProvider
import com.example.widget.WidgetPinHelper
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MetricClockViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs = ClockPreferences(application)

  private val _liveSnapshot = MutableStateFlow(MetricTimeEngine.now())
  val liveSnapshot: StateFlow<MetricTimeEngine.MetricSnapshot> = _liveSnapshot.asStateFlow()

  private val _use24Hour = MutableStateFlow(prefs.use24HourStandardTime)
  val use24Hour: StateFlow<Boolean> = _use24Hour.asStateFlow()

  private val _widgetAppearance = MutableStateFlow(prefs.widgetAppearance)
  val widgetAppearance: StateFlow<WidgetAppearanceConfig> = _widgetAppearance.asStateFlow()

  private val _selectedWidgetVariant = MutableStateFlow(prefs.selectedWidgetVariant)
  val selectedWidgetVariant: StateFlow<WidgetVariant> = _selectedWidgetVariant.asStateFlow()

  private val _activeWidgetCount =
    MutableStateFlow(WidgetPinHelper.activeWidgetCount(application))
  val activeWidgetCount: StateFlow<Int> = _activeWidgetCount.asStateFlow()

  private val _activeWidgetCountsByVariant =
    MutableStateFlow(WidgetPinHelper.activeWidgetCountsByVariant(application))
  val activeWidgetCountsByVariant: StateFlow<Map<WidgetVariant, Int>> =
    _activeWidgetCountsByVariant.asStateFlow()

  private val _converterSnapshot = MutableStateFlow(MetricTimeEngine.now())
  val converterSnapshot: StateFlow<MetricTimeEngine.MetricSnapshot> =
    _converterSnapshot.asStateFlow()

  init {
    viewModelScope.launch {
      while (isActive) {
        _liveSnapshot.value = MetricTimeEngine.now()
        delay(25L)
      }
    }
  }

  fun refreshWidgetStatus() {
    val app = getApplication<Application>()
    _activeWidgetCount.value = WidgetPinHelper.activeWidgetCount(app)
    _activeWidgetCountsByVariant.value = WidgetPinHelper.activeWidgetCountsByVariant(app)
  }

  fun setSelectedWidgetVariant(variant: WidgetVariant) {
    _selectedWidgetVariant.value = variant
    prefs.selectedWidgetVariant = variant
  }

  fun toggle24Hour() {
    val next = !_use24Hour.value
    _use24Hour.value = next
    prefs.use24HourStandardTime = next
    MetricClockWidgetProvider.updateAllWidgets(getApplication())
  }

  fun setWidgetBackgroundMode(mode: WidgetBackgroundMode) {
    val current = _widgetAppearance.value
    val nextOpacity =
      when (mode) {
        WidgetBackgroundMode.TRANSPARENT -> 0
        WidgetBackgroundMode.DARK,
        WidgetBackgroundMode.LIGHT ->
          if (current.backgroundOpacityPercent == 0) 100 else current.backgroundOpacityPercent
      }
    val nextColor =
      when {
        mode == WidgetBackgroundMode.LIGHT &&
          current.timeColorArgb == WidgetAppearanceConfig.DEFAULT_DARK_TIME_COLOR ->
          WidgetAppearanceConfig.DEFAULT_LIGHT_TIME_COLOR
        mode != WidgetBackgroundMode.LIGHT &&
          current.timeColorArgb == WidgetAppearanceConfig.DEFAULT_LIGHT_TIME_COLOR ->
          WidgetAppearanceConfig.DEFAULT_DARK_TIME_COLOR
        else -> current.timeColorArgb
      }
    updateWidgetAppearance(
      current.copy(
        backgroundMode = mode,
        backgroundOpacityPercent = nextOpacity,
        timeColorArgb = nextColor,
      )
    )
  }

  fun setWidgetOpacityPercent(opacityPercent: Int) {
    val clamped = opacityPercent.coerceIn(0, 100)
    val current = _widgetAppearance.value
    val nextMode =
      when {
        clamped == 0 -> WidgetBackgroundMode.TRANSPARENT
        current.backgroundMode == WidgetBackgroundMode.TRANSPARENT -> WidgetBackgroundMode.DARK
        else -> current.backgroundMode
      }
    updateWidgetAppearance(
      current.copy(
        backgroundMode = nextMode,
        backgroundOpacityPercent = clamped,
      )
    )
  }

  fun setWidgetTimeFont(font: WidgetTimeFont) {
    updateWidgetAppearance(_widgetAppearance.value.copy(timeFont = font))
  }

  fun setWidgetTimeSizeSp(sizeSp: Int) {
    val clamped =
      sizeSp.coerceIn(
        WidgetAppearanceConfig.MIN_TIME_SIZE_SP,
        WidgetAppearanceConfig.MAX_TIME_SIZE_SP,
      )
    updateWidgetAppearance(_widgetAppearance.value.copy(timeSizeSp = clamped))
  }

  fun setWidgetTimeColor(colorArgb: Int) {
    updateWidgetAppearance(_widgetAppearance.value.copy(timeColorArgb = colorArgb or (0xFF shl 24)))
  }

  fun setWidgetFadeGradientEnabled(enabled: Boolean) {
    updateWidgetAppearance(_widgetAppearance.value.copy(fadeRingGradientEnabled = enabled))
  }

  fun setWidgetFadeStartColor(colorArgb: Int) {
    updateWidgetAppearance(
      _widgetAppearance.value.copy(fadeRingStartColorArgb = colorArgb or (0xFF shl 24))
    )
  }

  fun setWidgetFadeEndColor(colorArgb: Int) {
    updateWidgetAppearance(
      _widgetAppearance.value.copy(fadeRingEndColorArgb = colorArgb or (0xFF shl 24))
    )
  }

  fun setWidgetTikColor(colorArgb: Int) {
    updateWidgetAppearance(
      _widgetAppearance.value.copy(tikRingColorArgb = colorArgb or (0xFF shl 24))
    )
  }

  private fun updateWidgetAppearance(config: WidgetAppearanceConfig) {
    _widgetAppearance.value = config
    prefs.widgetAppearance = config
    MetricClockWidgetProvider.updateAllWidgets(getApplication(), overrideConfig = config)
  }

  fun setConverterDate(year: Int, monthZeroBased: Int, dayOfMonth: Int) {
    val current = _converterSnapshot.value
    _converterSnapshot.value =
      MetricTimeEngine.fromDateTimeComponents(
        year = year,
        monthZeroBased = monthZeroBased,
        dayOfMonth = dayOfMonth,
        hour24 = current.standardHour24,
        minute = current.standardMinute,
        second = current.standardSecond,
        millisecond = current.standardMillis,
      )
  }

  fun setConverterStandardTime(hour24: Int, minute: Int, second: Int) {
    val current = _converterSnapshot.value
    _converterSnapshot.value =
      MetricTimeEngine.fromDateTimeComponents(
        year = current.standardYear,
        monthZeroBased = current.standardMonthZeroBased,
        dayOfMonth = current.standardDayOfMonth,
        hour24 = hour24.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
        second = second.coerceIn(0, 59),
        millisecond = 0,
      )
  }

  fun setConverterMetricTime(fade: Int, tik: Int, tok: Int) {
    val current = _converterSnapshot.value
    _converterSnapshot.value =
      MetricTimeEngine.fromMetricTime(
        year = current.standardYear,
        monthZeroBased = current.standardMonthZeroBased,
        dayOfMonth = current.standardDayOfMonth,
        fade = fade,
        tik = tik,
        tok = tok,
      )
  }

  fun jumpConverterToNow() {
    _converterSnapshot.value = MetricTimeEngine.now()
  }

  fun jumpConverterToEpoch() {
    _converterSnapshot.value =
      MetricTimeEngine.fromDateTimeComponents(
        year = MetricTimeEngine.EPOCH_YEAR,
        monthZeroBased = Calendar.JANUARY,
        dayOfMonth = 1,
        hour24 = 0,
        minute = 0,
        second = 0,
        millisecond = 0,
      )
  }
}
