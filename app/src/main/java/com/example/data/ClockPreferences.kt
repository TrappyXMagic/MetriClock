package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.text.format.DateFormat
import androidx.annotation.FontRes
import com.example.R

enum class WidgetBackgroundMode(val id: String, val label: String) {
  TRANSPARENT("transparent", "Transparent"),
  DARK("dark", "Dark"),
  LIGHT("light", "Light");

  companion object {
    fun fromId(id: String?): WidgetBackgroundMode =
      entries.firstOrNull { it.id == id } ?: TRANSPARENT
  }
}

enum class WidgetTimeFont(
  val id: String,
  val label: String,
  val styleHint: String,
  @param:FontRes val fontResId: Int,
  val needsFakeBold: Boolean,
  val letterSpacingEm: Float,
) {
  SHARE_TECH_MONO(
    id = "digital",
    label = "Digital",
    styleHint = "Tech Mono",
    fontResId = R.font.share_tech_mono,
    needsFakeBold = true,
    letterSpacingEm = 0.04f,
  ),
  ORBITRON(
    id = "orbitron",
    label = "Techno",
    styleHint = "Futuristic",
    fontResId = R.font.orbitron,
    needsFakeBold = true,
    letterSpacingEm = 0.03f,
  ),
  JETBRAINS_MONO(
    id = "mono",
    label = "Mono",
    styleHint = "Code Mono",
    fontResId = R.font.jetbrains_mono,
    needsFakeBold = true,
    letterSpacingEm = 0.02f,
  ),
  SPACE_GROTESK(
    id = "sans",
    label = "Sans",
    styleHint = "Clean Sans",
    fontResId = R.font.space_grotesk,
    needsFakeBold = true,
    letterSpacingEm = 0.02f,
  ),
  ANTON(
    id = "anton",
    label = "Anton",
    styleHint = "Heavy Poster",
    fontResId = R.font.anton,
    needsFakeBold = false,
    letterSpacingEm = 0.03f,
  ),
  BEBAS_NEUE(
    id = "bebas_neue",
    label = "Bebas Neue",
    styleHint = "Tall Block",
    fontResId = R.font.bebas_neue,
    needsFakeBold = false,
    letterSpacingEm = 0.05f,
  ),
  BLACK_OPS_ONE(
    id = "black_ops_one",
    label = "Black Ops One",
    styleHint = "Stencil Block",
    fontResId = R.font.black_ops_one,
    needsFakeBold = false,
    letterSpacingEm = 0.02f,
  ),
  BUNGEE(
    id = "bungee",
    label = "Bungee",
    styleHint = "Chunky Urban",
    fontResId = R.font.bungee,
    needsFakeBold = false,
    letterSpacingEm = 0.02f,
  ),
  CHAKRA_PETCH(
    id = "chakra_petch",
    label = "Chakra Petch",
    styleHint = "Square Tech",
    fontResId = R.font.chakra_petch,
    needsFakeBold = true,
    letterSpacingEm = 0.03f,
  ),
  OSWALD(
    id = "oswald",
    label = "Oswald",
    styleHint = "Condensed Block",
    fontResId = R.font.oswald,
    needsFakeBold = true,
    letterSpacingEm = 0.03f,
  ),
  PRESS_START_2P(
    id = "press_start_2p",
    label = "Press Start 2P",
    styleHint = "Arcade Pixel",
    fontResId = R.font.press_start_2p,
    needsFakeBold = false,
    letterSpacingEm = 0.01f,
  ),
  RUSSO_ONE(
    id = "russo_one",
    label = "Russo One",
    styleHint = "Industrial Block",
    fontResId = R.font.russo_one,
    needsFakeBold = false,
    letterSpacingEm = 0.03f,
  ),
  SILKSCREEN(
    id = "silkscreen",
    label = "Silkscreen",
    styleHint = "Retro Pixel",
    fontResId = R.font.silkscreen,
    needsFakeBold = false,
    letterSpacingEm = 0.01f,
  ),
  TEKO(
    id = "teko",
    label = "Teko",
    styleHint = "Tall Square",
    fontResId = R.font.teko,
    needsFakeBold = true,
    letterSpacingEm = 0.04f,
  );

  companion object {
    fun fromId(id: String?): WidgetTimeFont =
      entries.firstOrNull { it.id == id } ?: SHARE_TECH_MONO
  }
}

data class WidgetAppearanceConfig(
  val backgroundMode: WidgetBackgroundMode = WidgetBackgroundMode.TRANSPARENT,
  val backgroundOpacityPercent: Int = 0,
  val timeFont: WidgetTimeFont = WidgetTimeFont.SHARE_TECH_MONO,
  val timeSizeSp: Int = DEFAULT_TIME_SIZE_SP,
  val timeColorArgb: Int = DEFAULT_CLASSIC_RED_TIME_COLOR,
  val fadeRingGradientEnabled: Boolean = false,
  val fadeRingStartColorArgb: Int = DEFAULT_FADE_GRADIENT_START_COLOR,
  val fadeRingEndColorArgb: Int = DEFAULT_FADE_GRADIENT_END_COLOR,
  val tikRingColorArgb: Int = DEFAULT_TIK_RING_COLOR,
) {
  companion object {
    const val MIN_TIME_SIZE_SP: Int = 14
    const val MAX_TIME_SIZE_SP: Int = 36
    const val DEFAULT_TIME_SIZE_SP: Int = 24
    const val DEFAULT_CLASSIC_RED_TIME_COLOR: Int = 0xFFFF2424.toInt()
    const val DEFAULT_DARK_TIME_COLOR: Int = 0xFFF4F6F8.toInt()
    const val DEFAULT_LIGHT_TIME_COLOR: Int = 0xFF12161C.toInt()
    const val DEFAULT_FADE_GRADIENT_START_COLOR: Int = 0xFFFF2424.toInt()
    const val DEFAULT_FADE_GRADIENT_END_COLOR: Int = 0xFFFF9F1C.toInt()
    const val DEFAULT_TIK_RING_COLOR: Int = 0xFF2DD4BF.toInt()
  }
}

class ClockPreferences(context: Context) {

  private val appContext = context.applicationContext
  private val prefs: SharedPreferences =
    appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  init {
    if (prefs.getInt(KEY_SCHEMA_VERSION, 1) < 3) {
      prefs.edit()
        .putInt(KEY_SCHEMA_VERSION, CURRENT_SCHEMA_VERSION)
        .putString(KEY_WIDGET_BG_MODE, WidgetBackgroundMode.TRANSPARENT.id)
        .putInt(KEY_WIDGET_BG_OPACITY, 0)
        .putString(KEY_WIDGET_FONT, WidgetTimeFont.SHARE_TECH_MONO.id)
        .putInt(KEY_WIDGET_TIME_SIZE_SP, WidgetAppearanceConfig.DEFAULT_TIME_SIZE_SP)
        .putInt(KEY_WIDGET_TIME_COLOR, WidgetAppearanceConfig.DEFAULT_CLASSIC_RED_TIME_COLOR)
        .putBoolean(KEY_WIDGET_FADE_GRADIENT_ENABLED, false)
        .putInt(
          KEY_WIDGET_FADE_START_COLOR,
          WidgetAppearanceConfig.DEFAULT_FADE_GRADIENT_START_COLOR,
        )
        .putInt(
          KEY_WIDGET_FADE_END_COLOR,
          WidgetAppearanceConfig.DEFAULT_FADE_GRADIENT_END_COLOR,
        )
        .putInt(KEY_WIDGET_TIK_COLOR, WidgetAppearanceConfig.DEFAULT_TIK_RING_COLOR)
        .commit()
    } else if (prefs.getInt(KEY_SCHEMA_VERSION, 3) < CURRENT_SCHEMA_VERSION) {
      prefs.edit()
        .putInt(KEY_SCHEMA_VERSION, CURRENT_SCHEMA_VERSION)
        .commit()
    }
  }

  var use24HourStandardTime: Boolean
    get() {
      if (!prefs.contains(KEY_USE_24H)) {
        return DateFormat.is24HourFormat(appContext)
      }
      return prefs.getBoolean(KEY_USE_24H, false)
    }
    set(value) {
      prefs.edit().putBoolean(KEY_USE_24H, value).commit()
    }

  var selectedWidgetVariant: WidgetVariant
    get() =
      WidgetVariant.fromId(
        prefs.getString(KEY_SELECTED_WIDGET_VARIANT, WidgetVariant.STANDARD_3X3.id)
      )
    set(value) {
      prefs.edit().putString(KEY_SELECTED_WIDGET_VARIANT, value.id).commit()
    }

  var widgetAppearance: WidgetAppearanceConfig
    get() {
      val mode =
        WidgetBackgroundMode.fromId(
          prefs.getString(KEY_WIDGET_BG_MODE, WidgetBackgroundMode.TRANSPARENT.id)
        )
      val defaultOpacity = if (mode == WidgetBackgroundMode.TRANSPARENT) 0 else 100
      val opacity = prefs.getInt(KEY_WIDGET_BG_OPACITY, defaultOpacity).coerceIn(0, 100)
      val font =
        WidgetTimeFont.fromId(
          prefs.getString(KEY_WIDGET_FONT, WidgetTimeFont.SHARE_TECH_MONO.id)
        )
      val sizeSp =
        prefs.getInt(KEY_WIDGET_TIME_SIZE_SP, WidgetAppearanceConfig.DEFAULT_TIME_SIZE_SP)
          .coerceIn(
            WidgetAppearanceConfig.MIN_TIME_SIZE_SP,
            WidgetAppearanceConfig.MAX_TIME_SIZE_SP,
          )
      val color =
        prefs.getInt(KEY_WIDGET_TIME_COLOR, WidgetAppearanceConfig.DEFAULT_CLASSIC_RED_TIME_COLOR) or
          (0xFF shl 24)
      val fadeGradientEnabled = prefs.getBoolean(KEY_WIDGET_FADE_GRADIENT_ENABLED, false)
      val fadeStartColor = prefs.getInt(KEY_WIDGET_FADE_START_COLOR, color) or (0xFF shl 24)
      val fadeEndColor =
        prefs.getInt(
          KEY_WIDGET_FADE_END_COLOR,
          WidgetAppearanceConfig.DEFAULT_FADE_GRADIENT_END_COLOR,
        ) or (0xFF shl 24)
      val tikColor =
        prefs.getInt(KEY_WIDGET_TIK_COLOR, WidgetAppearanceConfig.DEFAULT_TIK_RING_COLOR) or
          (0xFF shl 24)

      return WidgetAppearanceConfig(
        backgroundMode = mode,
        backgroundOpacityPercent = opacity,
        timeFont = font,
        timeSizeSp = sizeSp,
        timeColorArgb = color,
        fadeRingGradientEnabled = fadeGradientEnabled,
        fadeRingStartColorArgb = fadeStartColor,
        fadeRingEndColorArgb = fadeEndColor,
        tikRingColorArgb = tikColor,
      )
    }
    set(value) {
      prefs.edit()
        .putInt(KEY_SCHEMA_VERSION, CURRENT_SCHEMA_VERSION)
        .putString(KEY_WIDGET_BG_MODE, value.backgroundMode.id)
        .putInt(KEY_WIDGET_BG_OPACITY, value.backgroundOpacityPercent.coerceIn(0, 100))
        .putString(KEY_WIDGET_FONT, value.timeFont.id)
        .putInt(
          KEY_WIDGET_TIME_SIZE_SP,
          value.timeSizeSp.coerceIn(
            WidgetAppearanceConfig.MIN_TIME_SIZE_SP,
            WidgetAppearanceConfig.MAX_TIME_SIZE_SP,
          ),
        )
        .putInt(KEY_WIDGET_TIME_COLOR, value.timeColorArgb or (0xFF shl 24))
        .putBoolean(KEY_WIDGET_FADE_GRADIENT_ENABLED, value.fadeRingGradientEnabled)
        .putInt(KEY_WIDGET_FADE_START_COLOR, value.fadeRingStartColorArgb or (0xFF shl 24))
        .putInt(KEY_WIDGET_FADE_END_COLOR, value.fadeRingEndColorArgb or (0xFF shl 24))
        .putInt(KEY_WIDGET_TIK_COLOR, value.tikRingColorArgb or (0xFF shl 24))
        .commit()
    }

  companion object {
    private const val PREFS_NAME = "metric_clock_prefs"
    private const val CURRENT_SCHEMA_VERSION = 5
    private const val KEY_SCHEMA_VERSION = "prefs_schema_version"
    private const val KEY_USE_24H = "use_24h_standard_time"
    private const val KEY_WIDGET_BG_MODE = "widget_bg_mode"
    private const val KEY_WIDGET_BG_OPACITY = "widget_bg_opacity"
    private const val KEY_WIDGET_FONT = "widget_font"
    private const val KEY_WIDGET_TIME_SIZE_SP = "widget_time_size_sp"
    private const val KEY_WIDGET_TIME_COLOR = "widget_time_color"
    private const val KEY_WIDGET_FADE_GRADIENT_ENABLED = "widget_fade_gradient_enabled"
    private const val KEY_WIDGET_FADE_START_COLOR = "widget_fade_start_color"
    private const val KEY_WIDGET_FADE_END_COLOR = "widget_fade_end_color"
    private const val KEY_WIDGET_TIK_COLOR = "widget_tik_color"
    private const val KEY_SELECTED_WIDGET_VARIANT = "selected_widget_variant"
  }
}
