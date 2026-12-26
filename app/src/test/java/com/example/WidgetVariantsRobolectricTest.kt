package com.example

import android.appwidget.AppWidgetManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.ClockPreferences
import com.example.data.WidgetAppearanceConfig
import com.example.data.WidgetTimeFont
import com.example.data.WidgetVariant
import com.example.metric.MetricTimeEngine
import com.example.ui.screens.ChronometerScreen
import com.example.ui.theme.MetricClockTheme
import com.example.widget.MetricClockWidgetProvider
import com.example.widget.WidgetBitmapRenderer
import com.example.widget.WidgetPinHelper
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetVariantsRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val sampleSnapshot =
    MetricTimeEngine.fromDateTimeComponents(
      year = 2026,
      monthZeroBased = Calendar.DECEMBER,
      dayOfMonth = 22,
      hour24 = 12,
      minute = 30,
      second = 0,
      millisecond = 0,
      timeZone = TimeZone.getTimeZone("UTC"),
    )

  @Test
  fun allFiveVariants_renderExpectedDimensionsCompactPngAndUpdateProviders() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = ClockPreferences(context)
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val shadowManager = shadowOf(appWidgetManager)

    val config =
      WidgetAppearanceConfig(
        backgroundOpacityPercent = 0,
        timeFont = WidgetTimeFont.CHAKRA_PETCH,
        timeSizeSp = 26,
        timeColorArgb = 0xFFF4F6F8.toInt(),
        fadeRingGradientEnabled = true,
        fadeRingStartColorArgb = 0xFFFF2424.toInt(),
        fadeRingEndColorArgb = 0xFFA855F7.toInt(),
        tikRingColorArgb = 0xFF2DD4BF.toInt(),
      )
    prefs.widgetAppearance = config

    val timeTypeface =
      MetricClockWidgetProvider.loadWidgetTypeface(context, config.timeFont)
    val labelTypeface =
      MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.SHARE_TECH_MONO)

    val idsByVariant = mutableMapOf<WidgetVariant, IntArray>()
    WidgetVariant.entries.forEach { variant ->
      val providerClass = MetricClockWidgetProvider.providerClassForVariant(variant)
      idsByVariant[variant] =
        shadowManager.createWidgets(providerClass, R.layout.widget_metric_clock, 1)

      val bitmap =
        WidgetBitmapRenderer.renderVariantBitmap(
          variant = variant,
          snapshot = sampleSnapshot,
          use24Hour = false,
          config = config,
          bgFillColor = Color.BLACK,
          isLightBg = false,
          effectiveBgAlpha = 0,
          timeTypeface = timeTypeface,
          labelTypeface = labelTypeface,
        )

      assertEquals(variant.bitmapWidthPx, bitmap.width)
      assertEquals(variant.bitmapHeightPx, bitmap.height)
      assertEquals(0, Color.alpha(bitmap.getPixel(0, 0)))

      val pngBytes = MetricClockWidgetProvider.encodeBitmapAsPngBytes(bitmap)
      assertTrue(
        "PNG payload for ${variant.id} too large: ${pngBytes.size} bytes",
        pngBytes.size in 1_000..80_000,
      )

      // 2x4 must draw visible pixels on BOTH left (metric) and right (standard) halves
      if (variant == WidgetVariant.WIDE_2X4) {
        var leftVisible = 0
        var rightVisible = 0
        for (y in (bitmap.height * 0.30f).toInt() until (bitmap.height * 0.60f).toInt()) {
          for (x in (bitmap.width * 0.08f).toInt() until (bitmap.width * 0.48f).toInt()) {
            if (Color.alpha(bitmap.getPixel(x, y)) > 200) leftVisible++
          }
          for (x in (bitmap.width * 0.60f).toInt() until (bitmap.width * 0.92f).toInt()) {
            if (Color.alpha(bitmap.getPixel(x, y)) > 200) rightVisible++
          }
        }
        assertTrue("Expected metric digits on left half of 2x4 ($leftVisible)", leftVisible > 100)
        assertTrue("Expected standard digits on right half of 2x4 ($rightVisible)", rightVisible > 100)
      }

      // 1x1 must have NO digital text pixels between the pivot dot and the inner Tik ring
      if (variant == WidgetVariant.MINI_1X1) {
        val cx = bitmap.width / 2f
        val cy = bitmap.height / 2f
        var unexpectedPixels = 0
        for (y in 0 until bitmap.height) {
          for (x in 0 until bitmap.width) {
            val dist = kotlin.math.hypot(x - cx, y - cy)
            if (dist in 16f..34f && Color.alpha(bitmap.getPixel(x, y)) > 0) {
              unexpectedPixels++
            }
          }
        }
        assertEquals(
          "1x1 dial-only widget should have empty space with no digits inside Tik ring",
          0,
          unexpectedPixels,
        )
      }

      // 1x2 must render bold digital digits centered horizontally with no round clock rings at top/bottom corners
      if (variant == WidgetVariant.PILL_1X2) {
        var centerVisible = 0
        for (y in (bitmap.height * 0.30f).toInt() until (bitmap.height * 0.70f).toInt()) {
          for (x in (bitmap.width * 0.20f).toInt() until (bitmap.width * 0.80f).toInt()) {
            if (Color.alpha(bitmap.getPixel(x, y)) > 200) centerVisible++
          }
        }
        assertTrue("Expected centered digital metric time on 1x2 ($centerVisible)", centerVisible > 200)
        assertEquals(0, Color.alpha(bitmap.getPixel(bitmap.width / 2, 4)))
        assertEquals(0, Color.alpha(bitmap.getPixel(bitmap.width / 2, bitmap.height - 5)))
      }

      // 2x2 must render solid Fade ring + independent Tik ring + centered text
      if (variant == WidgetVariant.COMPACT_2X2) {
        val cx = bitmap.width / 2f
        val cy = bitmap.height / 2f
        val outerR = bitmap.width * 0.42f
        val fadeRad = Math.toRadians(-90.0 + 45.0)
        val fadePx =
          bitmap.getPixel(
            (cx + outerR * kotlin.math.cos(fadeRad)).toInt(),
            (cy + outerR * kotlin.math.sin(fadeRad)).toInt(),
          )
        assertEquals("2x2 filled Fade ring must stay 100% solid", 255, Color.alpha(fadePx))
      }

      bitmap.recycle()
    }

    assertEquals(5, WidgetPinHelper.activeWidgetCount(context))
    WidgetPinHelper.activeWidgetCountsByVariant(context).forEach { (variant, count) ->
      assertEquals("Expected 1 active widget for ${variant.id}", 1, count)
    }

    // Update all 5 variants at once and inspect every applied View
    MetricClockWidgetProvider.updateAllWidgets(context, overrideConfig = config)
    WidgetVariant.entries.forEach { variant ->
      val widgetId = idsByVariant.getValue(variant).first()
      val view = shadowManager.getViewFor(widgetId)
      assertNotNull("View missing for ${variant.id}", view)
      val imageView = view.findViewById<ImageView>(R.id.widget_dial_image)
      assertNotNull(imageView.drawable)
      assertTrue(imageView.drawable is BitmapDrawable)
      assertTrue(
        "Expected size badge ${variant.sizeBadge} in cd, got '${imageView.contentDescription}'",
        imageView.contentDescription?.contains(variant.sizeBadge) == true,
      )
      val refreshBtn = view.findViewById<ImageButton>(R.id.widget_refresh_btn)
      val expectedVisibility = if (variant.showRefreshButton) View.VISIBLE else View.GONE
      assertEquals(
        "Unexpected refresh button visibility for ${variant.id}",
        expectedVisibility,
        refreshBtn.visibility,
      )
    }
  }

  @Test
  fun variantSelector_switchesBetweenAllFiveSizesAndPreviews() {
    val selectedState = androidx.compose.runtime.mutableStateOf(WidgetVariant.STANDARD_3X3)

    composeTestRule.setContent {
      MetricClockTheme {
        ChronometerScreen(
          snapshot = sampleSnapshot,
          use24Hour = false,
          widgetAppearance = WidgetAppearanceConfig(),
          selectedWidgetVariant = selectedState.value,
          activeWidgetCount = 5,
          activeWidgetCountsByVariant = WidgetVariant.entries.associateWith { 1 },
          onToggle24Hour = {},
          onOpenDeskClock = {},
          onSelectWidgetVariant = { selectedState.value = it },
          onSelectWidgetBackgroundMode = {},
          onChangeWidgetOpacity = {},
          onSelectWidgetFont = {},
          onChangeWidgetTimeSize = {},
          onSelectWidgetTimeColor = {},
          onToggleFadeGradient = {},
          onSelectFadeStartColor = {},
          onSelectFadeEndColor = {},
          onSelectTikColor = {},
          onRequestAddWidget = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    for (variant in WidgetVariant.entries) {
      val node = composeTestRule.onNodeWithTag("widget_variant_${variant.id}")
      node.performScrollTo()
      composeTestRule.waitForIdle()
      node.performClick()
      composeTestRule.waitForIdle()
      assertEquals("Failed after clicking ${variant.id}", variant, selectedState.value)
    }
    composeTestRule.onNodeWithTag("widget_preview_container").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun clockPreferences_persistsSelectedWidgetVariant() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = ClockPreferences(context)
    WidgetVariant.entries.forEach { variant ->
      prefs.selectedWidgetVariant = variant
      assertEquals(variant, prefs.selectedWidgetVariant)
    }
  }
}
