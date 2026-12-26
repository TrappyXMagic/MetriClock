package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Icon
import android.os.Build
import android.os.PowerManager
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ClockPreferences
import com.example.data.WidgetAppearanceConfig
import com.example.data.WidgetBackgroundMode
import com.example.data.WidgetTimeFont
import com.example.data.WidgetVariant
import com.example.metric.MetricTimeEngine
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

open class MetricClockWidgetProvider : AppWidgetProvider() {

  open val widgetVariant: WidgetVariant = WidgetVariant.STANDARD_3X3

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    updateVariantWidgets(
      context = context.applicationContext,
      variant = widgetVariant,
      providerClass = this::class.java,
      appWidgetManager = appWidgetManager,
      appWidgetIds = appWidgetIds,
      overrideConfig = null,
    )
    scheduleNextTickIfNeeded(context.applicationContext)
  }

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    updateAllWidgets(context)
  }

  override fun onDisabled(context: Context) {
    super.onDisabled(context)
    if (allActiveWidgetCount(context.applicationContext) == 0) {
      cancelScheduledTick(context.applicationContext)
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    when (intent.action) {
      ACTION_TICK_UPDATE,
      ACTION_REFRESH,
      Intent.ACTION_TIME_CHANGED,
      Intent.ACTION_TIMEZONE_CHANGED,
      Intent.ACTION_DATE_CHANGED,
      Intent.ACTION_USER_PRESENT,
      Intent.ACTION_MY_PACKAGE_REPLACED -> {
        updateAllWidgets(context)
      }
      ACTION_PIN_SUCCESS -> {
        WidgetPinHelper.notifyPinned(context)
        updateAllWidgets(context)
      }
    }
  }

  companion object {
    private const val TAG = "MetricClockWidget"
    const val ACTION_TICK_UPDATE = "com.aistudio.metricclock.ACTION_TICK_UPDATE"
    const val ACTION_REFRESH = "com.aistudio.metricclock.ACTION_REFRESH"
    const val ACTION_PIN_SUCCESS = "com.aistudio.metricclock.ACTION_PIN_SUCCESS"

    private const val REQUEST_CODE_OPEN_APP = 1001
    private const val REQUEST_CODE_REFRESH = 1002
    private const val REQUEST_CODE_TICK = 1003
    internal val DIAL_BITMAP_SIZE_PX = WidgetVariant.STANDARD_3X3.bitmapWidthPx

    private val typefaceCache = ConcurrentHashMap<WidgetTimeFont, Typeface>()

    fun providerClassForVariant(variant: WidgetVariant): Class<out MetricClockWidgetProvider> =
      when (variant) {
        WidgetVariant.STANDARD_3X3 -> MetricClockWidgetProvider::class.java
        WidgetVariant.WIDE_2X4 -> MetricClockWide2x4WidgetProvider::class.java
        WidgetVariant.COMPACT_2X2 -> MetricClockCompact2x2WidgetProvider::class.java
        WidgetVariant.MINI_1X1 -> MetricClockMini1x1WidgetProvider::class.java
        WidgetVariant.PILL_1X2 -> MetricClockPill1x2WidgetProvider::class.java
      }

    fun allActiveWidgetCount(context: Context): Int {
      val appWidgetManager = AppWidgetManager.getInstance(context)
      return WidgetVariant.entries.sumOf { variant ->
        val component = ComponentName(context, providerClassForVariant(variant))
        appWidgetManager.getAppWidgetIds(component).size
      }
    }

    fun updateAllWidgets(
      context: Context,
      overrideConfig: WidgetAppearanceConfig? = null,
    ) {
      val appContext = context.applicationContext
      val appWidgetManager = AppWidgetManager.getInstance(appContext)
      var totalWidgets = 0

      if (overrideConfig != null) {
        cancelScheduledTick(appContext)
      }

      for (variant in WidgetVariant.entries) {
        val providerClass = providerClassForVariant(variant)
        val ids = appWidgetManager.getAppWidgetIds(ComponentName(appContext, providerClass))
        if (ids.isNotEmpty()) {
          totalWidgets += ids.size
          updateVariantWidgets(
            context = appContext,
            variant = variant,
            providerClass = providerClass,
            appWidgetManager = appWidgetManager,
            appWidgetIds = ids,
            overrideConfig = overrideConfig,
          )
        }
      }

      if (totalWidgets == 0) {
        cancelScheduledTick(appContext)
      } else {
        scheduleNextTickIfNeeded(appContext)
      }
    }

    internal fun loadWidgetTypeface(context: Context, font: WidgetTimeFont): Typeface {
      typefaceCache[font]?.let { return it }

      val appContext = context.applicationContext
      val loaded =
        tryFrameworkGetFont(appContext, font)
          ?: tryResourcesCompatGetFont(appContext, font)
          ?: tryCacheFileTypeface(appContext, font)

      if (loaded != null) {
        typefaceCache[font] = loaded
        return loaded
      }

      Log.e(TAG, "Failed to load widget font ${font.id}; falling back to MONOSPACE")
      return Typeface.MONOSPACE
    }

    private fun tryFrameworkGetFont(context: Context, font: WidgetTimeFont): Typeface? {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
      return runCatching { context.resources.getFont(font.fontResId) }
        .onFailure { Log.w(TAG, "resources.getFont failed for ${font.id}: ${it.message}") }
        .getOrNull()
    }

    private fun tryResourcesCompatGetFont(context: Context, font: WidgetTimeFont): Typeface? {
      return runCatching { ResourcesCompat.getFont(context, font.fontResId) }
        .onFailure { Log.w(TAG, "ResourcesCompat.getFont failed for ${font.id}: ${it.message}") }
        .getOrNull()
    }

    private fun tryCacheFileTypeface(context: Context, font: WidgetTimeFont): Typeface? {
      return runCatching {
        val dir = File(context.cacheDir, "widget_fonts").apply { mkdirs() }
        val fontFile = File(dir, "${font.id}.ttf")
        if (!fontFile.exists() || fontFile.length() == 0L) {
          context.resources.openRawResource(font.fontResId).use { input ->
            fontFile.outputStream().use { output -> input.copyTo(output) }
          }
        }
        Typeface.createFromFile(fontFile)
      }
        .onFailure { Log.w(TAG, "createFromFile failed for ${font.id}: ${it.message}") }
        .getOrNull()
    }

    private fun updateVariantWidgets(
      context: Context,
      variant: WidgetVariant,
      providerClass: Class<out MetricClockWidgetProvider>,
      appWidgetManager: AppWidgetManager,
      appWidgetIds: IntArray,
      overrideConfig: WidgetAppearanceConfig?,
    ) {
      val prefs = ClockPreferences(context)
      val snapshot = MetricTimeEngine.now()
      val config = overrideConfig ?: prefs.widgetAppearance
      val use24Hour = prefs.use24HourStandardTime

      val isLightBg = config.backgroundMode == WidgetBackgroundMode.LIGHT
      val effectiveAlpha =
        if (config.backgroundMode == WidgetBackgroundMode.TRANSPARENT) {
          0
        } else {
          ((config.backgroundOpacityPercent.coerceIn(0, 100) * 255) / 100)
        }

      val bgFillColor =
        ContextCompat.getColor(
          context,
          if (isLightBg) R.color.widget_light_bg else R.color.widget_dark_bg,
        )

      val timeTypeface = loadWidgetTypeface(context, config.timeFont)
      val labelTypeface = loadWidgetTypeface(context, WidgetTimeFont.SHARE_TECH_MONO)

      val bitmap =
        WidgetBitmapRenderer.renderVariantBitmap(
          variant = variant,
          snapshot = snapshot,
          use24Hour = use24Hour,
          config = config,
          bgFillColor = bgFillColor,
          isLightBg = isLightBg,
          effectiveBgAlpha = effectiveAlpha,
          timeTypeface = timeTypeface,
          labelTypeface = labelTypeface,
        )

      val dialIcon = encodeBitmapAsPngIcon(bitmap).also { bitmap.recycle() }

      val mutedRefreshColor =
        Color.argb(
          210,
          Color.red(config.timeColorArgb),
          Color.green(config.timeColorArgb),
          Color.blue(config.timeColorArgb),
        )

      val openAppIntent =
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
      val openAppPendingIntent =
        PendingIntent.getActivity(
          context,
          REQUEST_CODE_OPEN_APP,
          openAppIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val refreshIntent = Intent(context, providerClass).apply { action = ACTION_REFRESH }
      val refreshPendingIntent =
        PendingIntent.getBroadcast(
          context,
          REQUEST_CODE_REFRESH + variant.ordinal,
          refreshIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

      val colorHex = String.format(Locale.US, "#%06X", config.timeColorArgb and 0xFFFFFF)
      val tikColorHex = String.format(Locale.US, "#%06X", config.tikRingColorArgb and 0xFFFFFF)
      val contentDesc =
        "Metric Clock ${variant.sizeBadge} ${snapshot.formattedMetricTime}, ${config.timeFont.label} font, time $colorHex, tik $tikColorHex"

      val views =
        RemoteViews(context.packageName, R.layout.widget_metric_clock).apply {
          setImageViewIcon(R.id.widget_dial_image, dialIcon)
          setContentDescription(R.id.widget_dial_image, contentDesc)
          setViewVisibility(
            R.id.widget_refresh_btn,
            if (variant.showRefreshButton) View.VISIBLE else View.GONE,
          )
          if (variant.showRefreshButton) {
            setInt(R.id.widget_refresh_btn, "setColorFilter", mutedRefreshColor)
            setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPendingIntent)
          }
          setOnClickPendingIntent(R.id.widget_root, openAppPendingIntent)
        }

      runCatching { appWidgetManager.updateAppWidget(appWidgetIds, views) }
        .onFailure { err ->
          Log.e(
            TAG,
            "Batched updateAppWidget failed for ${variant.id}, retrying individually: ${err.message}",
          )
          for (appWidgetId in appWidgetIds) {
            runCatching { appWidgetManager.updateAppWidget(appWidgetId, views) }
              .onFailure { singleErr ->
                Log.e(TAG, "updateAppWidget failed for id=$appWidgetId: ${singleErr.message}")
              }
          }
        }
    }

    internal fun renderRoundDialBitmap(
      snapshot: MetricTimeEngine.MetricSnapshot,
      use24Hour: Boolean,
      config: WidgetAppearanceConfig,
      bgFillColor: Int,
      isLightBg: Boolean,
      effectiveBgAlpha: Int,
      timeTypeface: Typeface,
      labelTypeface: Typeface,
    ): Bitmap =
      WidgetBitmapRenderer.renderStandard3x3Bitmap(
        snapshot = snapshot,
        use24Hour = use24Hour,
        config = config,
        bgFillColor = bgFillColor,
        isLightBg = isLightBg,
        effectiveBgAlpha = effectiveBgAlpha,
        timeTypeface = timeTypeface,
        labelTypeface = labelTypeface,
      )

    internal fun encodeBitmapAsPngIcon(bitmap: Bitmap): Icon {
      val bytes = encodeBitmapAsPngBytes(bitmap)
      return Icon.createWithData(bytes, 0, bytes.size)
    }

    internal fun encodeBitmapAsPngBytes(bitmap: Bitmap): ByteArray {
      val out = ByteArrayOutputStream(32 * 1024)
      bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
      return out.toByteArray()
    }

    private fun scheduleNextTickIfNeeded(context: Context) {
      if (allActiveWidgetCount(context) == 0) {
        cancelScheduledTick(context)
        return
      }

      val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
      if (powerManager != null && !powerManager.isInteractive) {
        return
      }

      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
      val snapshot = MetricTimeEngine.now()
      val delayMs = snapshot.millisUntilNextTok.coerceAtLeast(1000L)
      val triggerAtMillis = System.currentTimeMillis() + delayMs

      val tickPendingIntent = buildTickPendingIntent(context)
      alarmManager.set(AlarmManager.RTC, triggerAtMillis, tickPendingIntent)
    }

    private fun cancelScheduledTick(context: Context) {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
      alarmManager.cancel(buildTickPendingIntent(context))
    }

    private fun buildTickPendingIntent(context: Context): PendingIntent {
      val intent =
        Intent(context, MetricClockWidgetProvider::class.java).apply { action = ACTION_TICK_UPDATE }
      return PendingIntent.getBroadcast(
        context,
        REQUEST_CODE_TICK,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    }
  }
}

class MetricClockWide2x4WidgetProvider : MetricClockWidgetProvider() {
  override val widgetVariant: WidgetVariant = WidgetVariant.WIDE_2X4
}

class MetricClockCompact2x2WidgetProvider : MetricClockWidgetProvider() {
  override val widgetVariant: WidgetVariant = WidgetVariant.COMPACT_2X2
}

class MetricClockMini1x1WidgetProvider : MetricClockWidgetProvider() {
  override val widgetVariant: WidgetVariant = WidgetVariant.MINI_1X1
}

class MetricClockPill1x2WidgetProvider : MetricClockWidgetProvider() {
  override val widgetVariant: WidgetVariant = WidgetVariant.PILL_1X2
}
