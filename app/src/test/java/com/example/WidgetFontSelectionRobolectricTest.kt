package com.example

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.widget.FrameLayout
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
import com.example.metric.MetricTimeEngine
import com.example.ui.screens.ChronometerScreen
import com.example.ui.theme.MetricClockTheme
import com.example.widget.MetricClockWidgetProvider
import java.security.MessageDigest
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetFontSelectionRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val sampleSnapshot =
    MetricTimeEngine.fromDateTimeComponents(
      year = 2026,
      monthZeroBased = Calendar.DECEMBER,
      dayOfMonth = 19,
      hour24 = 4,
      minute = 41,
      second = 29,
      millisecond = 0,
      timeZone = TimeZone.getTimeZone("UTC"),
    )

  @Test
  fun all14Fonts_persistLoadAndRenderDistinctWidgetBitmaps() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = ClockPreferences(context)
    val loadedTypefaces = mutableSetOf<Typeface>()
    val bitmapHashes = mutableMapOf<String, WidgetTimeFont>()

    WidgetTimeFont.entries.forEach { font ->
      val updated = prefs.widgetAppearance.copy(timeFont = font)
      prefs.widgetAppearance = updated
      assertEquals(
        "ClockPreferences did not persist ${font.label}",
        font,
        prefs.widgetAppearance.timeFont,
      )

      val typeface = MetricClockWidgetProvider.loadWidgetTypeface(context, font)
      assertNotSame(
        "Widget font ${font.label} fell back to Typeface.MONOSPACE",
        Typeface.MONOSPACE,
        typeface,
      )
      loadedTypefaces.add(typeface)

      val bitmap =
        MetricClockWidgetProvider.renderRoundDialBitmap(
          snapshot = sampleSnapshot,
          use24Hour = true,
          config = updated,
          bgFillColor = Color.BLACK,
          isLightBg = false,
          effectiveBgAlpha = 0,
          timeTypeface = typeface,
          labelTypeface =
            MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.SHARE_TECH_MONO),
        )
      assertEquals(MetricClockWidgetProvider.DIAL_BITMAP_SIZE_PX, bitmap.width)
      assertEquals(MetricClockWidgetProvider.DIAL_BITMAP_SIZE_PX, bitmap.height)
      // Transparent background corners must remain transparent
      assertEquals(0, Color.alpha(bitmap.getPixel(0, 0)))

      val md = MessageDigest.getInstance("SHA-256")
      var visiblePixels = 0
      for (y in 0 until bitmap.height step 2) {
        for (x in 0 until bitmap.width step 2) {
          val px = bitmap.getPixel(x, y)
          md.update(
            byteArrayOf(
              (px shr 24).toByte(),
              (px shr 16).toByte(),
              (px shr 8).toByte(),
              px.toByte(),
            )
          )
          if (Color.alpha(px) > 0) visiblePixels++
        }
      }
      assertTrue(
        "Widget bitmap for ${font.label} rendered empty ($visiblePixels)",
        visiblePixels > 500,
      )
      val hash = md.digest().joinToString("") { "%02x".format(it) }
      val colliding = bitmapHashes.put(hash, font)
      assertTrue(
        "Widget bitmap for ${font.label} matched ${colliding?.label}",
        colliding == null,
      )
      bitmap.recycle()
    }

    assertEquals(
      "Expected 14 distinct Typeface instances loaded by widget",
      14,
      loadedTypefaces.size,
    )
    assertEquals(
      "Expected 14 distinct widget dial bitmaps",
      14,
      bitmapHashes.size,
    )
  }

  @Test
  fun fontDropdown_selectsAllBlockFonts() {
    var selectedFont = WidgetTimeFont.SHARE_TECH_MONO

    composeTestRule.setContent {
      MetricClockTheme {
        ChronometerScreen(
          snapshot = sampleSnapshot,
          use24Hour = true,
          widgetAppearance = WidgetAppearanceConfig(timeFont = selectedFont),
          activeWidgetCount = 1,
          onToggle24Hour = {},
          onOpenDeskClock = {},
          onSelectWidgetBackgroundMode = {},
          onChangeWidgetOpacity = {},
          onSelectWidgetFont = { selectedFont = it },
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
    composeTestRule.onNodeWithTag("widget_font_dropdown").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("widget_font_dropdown").performClick()
    composeTestRule.waitForIdle()

    // Select a newly added block font from the dropdown
    composeTestRule.onNodeWithTag("widget_font_option_anton").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(WidgetTimeFont.ANTON, selectedFont)
  }

  @Test
  fun allTimeFontColors_updateWidgetBitmapPngPayloadAndAllFourActiveWidgets() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = ClockPreferences(context)
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val shadowManager = shadowOf(appWidgetManager)

    // Register 4 active widgets mirroring a multi-widget home screen setup
    val widgetIds =
      shadowManager.createWidgets(
        MetricClockWidgetProvider::class.java,
        R.layout.widget_metric_clock,
        4,
      )
    assertEquals(4, widgetIds.size)
    val providerComponent = ComponentName(context, MetricClockWidgetProvider::class.java)
    assertEquals(4, appWidgetManager.getAppWidgetIds(providerComponent).size)

    val fixedFadeColor = 0xFF38BDF8.toInt()
    val palette =
      listOf(
        0xFFFF2424.toInt() to "Red",
        0xFFF4F6F8.toInt() to "White",
        0xFFFF6B2C.toInt() to "Orange",
        0xFF2DD4BF.toInt() to "Teal",
        0xFFF59E0B.toInt() to "Gold",
        0xFF38BDF8.toInt() to "Cyan",
        0xFFA855F7.toInt() to "Purple",
        0xFF12161C.toInt() to "Ink",
      )

    val labelTypeface =
      MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.SHARE_TECH_MONO)
    val timeTypeface =
      MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.ANTON)
    val bitmapHashes = mutableMapOf<String, String>()

    palette.forEach { (argb, name) ->
      val updated =
        prefs.widgetAppearance.copy(
          timeFont = WidgetTimeFont.ANTON,
          timeSizeSp = 28,
          timeColorArgb = argb,
          fadeRingGradientEnabled = false,
          fadeRingStartColorArgb = fixedFadeColor,
          fadeRingEndColorArgb = fixedFadeColor,
        )
      prefs.widgetAppearance = updated
      assertEquals(
        "ClockPreferences did not persist time color $name",
        argb,
        prefs.widgetAppearance.timeColorArgb,
      )

      val bitmap =
        MetricClockWidgetProvider.renderRoundDialBitmap(
          snapshot = sampleSnapshot,
          use24Hour = true,
          config = updated,
          bgFillColor = Color.BLACK,
          isLightBg = false,
          effectiveBgAlpha = 0,
          timeTypeface = timeTypeface,
          labelTypeface = labelTypeface,
        )

      // Verify PNG encoding stays compact enough to avoid Binder drops across 4 widgets
      val pngBytes = MetricClockWidgetProvider.encodeBitmapAsPngBytes(bitmap)
      assertTrue(
        "PNG payload for $name should be compact (< 80 KB), got ${pngBytes.size} bytes",
        pngBytes.size in 1_000..80_000,
      )
      val decoded = BitmapFactory.decodeByteArray(pngBytes, 0, pngBytes.size)
      assertNotNull("Decoded PNG bitmap for $name should not be null", decoded)

      // Check center band pixels match the selected Time Font Color RGB
      val expectedR = Color.red(argb)
      val expectedG = Color.green(argb)
      val expectedB = Color.blue(argb)
      var exactColorMatches = 0
      val md = MessageDigest.getInstance("SHA-256")
      val yStart = (decoded.height * 0.44f).toInt()
      val yEnd = (decoded.height * 0.56f).toInt()
      val xStart = (decoded.width * 0.25f).toInt()
      val xEnd = (decoded.width * 0.75f).toInt()

      for (y in yStart until yEnd) {
        for (x in xStart until xEnd) {
          val px = decoded.getPixel(x, y)
          md.update(
            byteArrayOf(
              (px shr 24).toByte(),
              (px shr 16).toByte(),
              (px shr 8).toByte(),
              px.toByte(),
            )
          )
          if (
            Color.alpha(px) >= 240 &&
              kotlin.math.abs(Color.red(px) - expectedR) <= 4 &&
              kotlin.math.abs(Color.green(px) - expectedG) <= 4 &&
              kotlin.math.abs(Color.blue(px) - expectedB) <= 4
          ) {
            exactColorMatches++
          }
        }
      }

      assertTrue(
        "Expected center metric digits for $name (#%06X) to contain exact RGB pixels, found $exactColorMatches"
          .format(argb and 0xFFFFFF),
        exactColorMatches > 40,
      )
      val hash = md.digest().joinToString("") { "%02x".format(it) }
      val colliding = bitmapHashes.put(hash, name)
      assertTrue("Center pixels for $name collided with $colliding", colliding == null)

      bitmap.recycle()
      decoded.recycle()

      // Push live update to all 4 active widgets and verify applied View contentDescription & image
      MetricClockWidgetProvider.updateAllWidgets(context, overrideConfig = updated)
      val expectedHex = String.format(java.util.Locale.US, "#%06X", argb and 0xFFFFFF)
      for (id in widgetIds) {
        val view = shadowManager.getViewFor(id)
        assertNotNull("Expected applied View for widget id=$id", view)
        val imageView = view.findViewById<ImageView>(R.id.widget_dial_image)
        assertNotNull("widget_dial_image missing on widget id=$id", imageView)
        assertTrue(
          "Expected contentDescription containing $expectedHex on widget id=$id, got '${imageView.contentDescription}'",
          imageView.contentDescription?.contains(expectedHex) == true,
        )
        assertNotNull(
          "Expected widget_dial_image drawable populated for $name on widget id=$id",
          imageView.drawable,
        )
        assertTrue(
          "Expected BitmapDrawable from PNG Icon on widget id=$id",
          imageView.drawable is BitmapDrawable,
        )
      }
    }

    assertEquals("Expected 8 distinct center color renders", 8, bitmapHashes.size)
  }

  @Test
  fun colorSwatchPicker_emitsSelectedFontColorArgb() {
    var selectedColor = 0xFFFF2424.toInt()

    composeTestRule.setContent {
      MetricClockTheme {
        ChronometerScreen(
          snapshot = sampleSnapshot,
          use24Hour = true,
          widgetAppearance = WidgetAppearanceConfig(timeColorArgb = selectedColor),
          activeWidgetCount = 4,
          onToggle24Hour = {},
          onOpenDeskClock = {},
          onSelectWidgetBackgroundMode = {},
          onChangeWidgetOpacity = {},
          onSelectWidgetFont = {},
          onChangeWidgetTimeSize = {},
          onSelectWidgetTimeColor = { selectedColor = it },
          onToggleFadeGradient = {},
          onSelectFadeStartColor = {},
          onSelectFadeEndColor = {},
          onSelectTikColor = {},
          onRequestAddWidget = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("widget_color_purple").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0xFFA855F7.toInt(), selectedColor)

    composeTestRule.onNodeWithTag("widget_color_gold").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0xFFF59E0B.toInt(), selectedColor)
  }

  @Test
  fun fadeProgressRing_isCompletelyOpaqueInGradientAndSolidModesAcrossAllBackgroundOpacities() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val midDaySnapshot =
      MetricTimeEngine.fromDateTimeComponents(
        year = 2026,
        monthZeroBased = Calendar.DECEMBER,
        dayOfMonth = 19,
        hour24 = 12,
        minute = 28,
        second = 0,
        millisecond = 0,
        timeZone = TimeZone.getTimeZone("UTC"),
      )
    val timeTypeface = MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.ANTON)
    val labelTypeface =
      MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.SHARE_TECH_MONO)

    val bgAlphas = listOf(0, 128, 255)
    val gradientModes = listOf(false, true)
    val size = MetricClockWidgetProvider.DIAL_BITMAP_SIZE_PX.toFloat()
    val cx = size / 2f
    val cy = size / 2f
    val outerRadius = size * 0.365f

    for (gradientEnabled in gradientModes) {
      for (bgAlpha in bgAlphas) {
        val config =
          WidgetAppearanceConfig(
            backgroundOpacityPercent = (bgAlpha * 100) / 255,
            timeColorArgb = 0xFFFFFFFF.toInt(),
            fadeRingGradientEnabled = gradientEnabled,
            fadeRingStartColorArgb = 0xFFFF2424.toInt(),
            fadeRingEndColorArgb = 0xFFA855F7.toInt(),
          )
        val bitmap =
          MetricClockWidgetProvider.renderRoundDialBitmap(
            snapshot = midDaySnapshot,
            use24Hour = true,
            config = config,
            bgFillColor = Color.BLACK,
            isLightBg = false,
            effectiveBgAlpha = bgAlpha,
            timeTypeface = timeTypeface,
            labelTypeface = labelTypeface,
          )

        // Sample points along the filled Fade arc (0° to 150° clockwise from 12 o'clock)
        for (degFromTop in listOf(20.0, 60.0, 90.0, 130.0)) {
          val rad = Math.toRadians(-90.0 + degFromTop)
          val pxX = (cx + outerRadius * kotlin.math.cos(rad)).toInt()
          val pxY = (cy + outerRadius * kotlin.math.sin(rad)).toInt()
          val pixel = bitmap.getPixel(pxX, pxY)
          assertEquals(
            "Filled Fade arc must be fully solid (alpha=255) at ${degFromTop}° " +
              "(gradient=$gradientEnabled, bgAlpha=$bgAlpha), got alpha=${Color.alpha(pixel)}",
            255,
            Color.alpha(pixel),
          )
        }

        // Unfilled portion on the left side (e.g. 270° clockwise from top) remains transparent when bgAlpha == 0
        if (bgAlpha == 0) {
          val unfilledRad = Math.toRadians(-90.0 + 270.0)
          val ux = (cx + outerRadius * kotlin.math.cos(unfilledRad)).toInt()
          val uy = (cy + outerRadius * kotlin.math.sin(unfilledRad)).toInt()
          val unfilledAlpha = Color.alpha(bitmap.getPixel(ux, uy))
          assertTrue(
            "Unfilled Fade track should remain translucent when bg is transparent, got $unfilledAlpha",
            unfilledAlpha < 100,
          )
        }
        bitmap.recycle()
      }
    }
  }

  @Test
  fun tikRingColor_isIndependentFromFadeRingAndTimeFontColor() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = ClockPreferences(context)
    val snapshot =
      MetricTimeEngine.fromDateTimeComponents(
        year = 2026,
        monthZeroBased = Calendar.DECEMBER,
        dayOfMonth = 19,
        hour24 = 12,
        minute = 28,
        second = 0,
        millisecond = 0,
        timeZone = TimeZone.getTimeZone("UTC"),
      )

    val fadeColor = 0xFFFF2424.toInt() // Red Fade ring
    val tikColor = 0xFFF59E0B.toInt() // Gold Tiks ring
    val fontColor = 0xFFA855F7.toInt() // Purple center font

    val config =
      WidgetAppearanceConfig(
        backgroundOpacityPercent = 0,
        timeFont = WidgetTimeFont.ANTON,
        timeSizeSp = 28,
        timeColorArgb = fontColor,
        fadeRingGradientEnabled = false,
        fadeRingStartColorArgb = fadeColor,
        fadeRingEndColorArgb = fadeColor,
        tikRingColorArgb = tikColor,
      )
    prefs.widgetAppearance = config
    assertEquals(tikColor, prefs.widgetAppearance.tikRingColorArgb)
    assertEquals(fadeColor, prefs.widgetAppearance.fadeRingStartColorArgb)
    assertEquals(fontColor, prefs.widgetAppearance.timeColorArgb)

    val bitmap =
      MetricClockWidgetProvider.renderRoundDialBitmap(
        snapshot = snapshot,
        use24Hour = true,
        config = config,
        bgFillColor = Color.BLACK,
        isLightBg = false,
        effectiveBgAlpha = 0,
        timeTypeface = MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.ANTON),
        labelTypeface =
          MetricClockWidgetProvider.loadWidgetTypeface(context, WidgetTimeFont.SHARE_TECH_MONO),
      )

    val size = MetricClockWidgetProvider.DIAL_BITMAP_SIZE_PX.toFloat()
    val cx = size / 2f
    val cy = size / 2f
    val outerRadius = size * 0.365f
    val tikRadius = size * 0.292f

    // Verify outer Fade ring pixel is Red (255, 36, 36)
    val fadeRad = Math.toRadians(-90.0 + 45.0)
    val fadePx =
      bitmap.getPixel(
        (cx + outerRadius * kotlin.math.cos(fadeRad)).toInt(),
        (cy + outerRadius * kotlin.math.sin(fadeRad)).toInt(),
      )
    assertEquals(255, Color.alpha(fadePx))
    assertTrue("Expected Fade ring red", Color.red(fadePx) > 240 && Color.green(fadePx) < 60)

    // Verify inner completed Tik segment pixel (segment 0 at 18° clockwise from top) is Gold (245, 158, 11)
    assertTrue("Expected snapshot.tik >= 1 for this test timestamp", snapshot.tik >= 1)
    val tikRad = Math.toRadians(-90.0 + 18.0)
    val tikPx =
      bitmap.getPixel(
        (cx + tikRadius * kotlin.math.cos(tikRad)).toInt(),
        (cy + tikRadius * kotlin.math.sin(tikRad)).toInt(),
      )
    assertEquals(255, Color.alpha(tikPx))
    assertTrue(
      "Expected Tik ring gold (#F59E0B), got rgba=(${Color.red(tikPx)},${Color.green(tikPx)},${Color.blue(tikPx)},${Color.alpha(tikPx)})",
      Color.red(tikPx) > 230 && Color.green(tikPx) in 140..175 && Color.blue(tikPx) < 30,
    )

    // Verify widget RemoteViews contentDescription includes both time hex and tik hex
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val shadowManager = shadowOf(appWidgetManager)
    val widgetIds =
      shadowManager.createWidgets(
        MetricClockWidgetProvider::class.java,
        R.layout.widget_metric_clock,
        2,
      )
    MetricClockWidgetProvider.updateAllWidgets(context, overrideConfig = config)
    for (id in widgetIds) {
      val imageView = shadowManager.getViewFor(id).findViewById<ImageView>(R.id.widget_dial_image)
      assertTrue(
        "Expected time #A855F7 in cd, got '${imageView.contentDescription}'",
        imageView.contentDescription?.contains("#A855F7") == true,
      )
      assertTrue(
        "Expected tik #F59E0B in cd, got '${imageView.contentDescription}'",
        imageView.contentDescription?.contains("#F59E0B") == true,
      )
    }

    bitmap.recycle()
  }

  @Test
  fun tikColorSwatchPicker_emitsSelectedTikColorArgb() {
    var selectedTikColor = WidgetAppearanceConfig.DEFAULT_TIK_RING_COLOR

    composeTestRule.setContent {
      MetricClockTheme {
        ChronometerScreen(
          snapshot = sampleSnapshot,
          use24Hour = true,
          widgetAppearance = WidgetAppearanceConfig(tikRingColorArgb = selectedTikColor),
          activeWidgetCount = 1,
          onToggle24Hour = {},
          onOpenDeskClock = {},
          onSelectWidgetBackgroundMode = {},
          onChangeWidgetOpacity = {},
          onSelectWidgetFont = {},
          onChangeWidgetTimeSize = {},
          onSelectWidgetTimeColor = {},
          onToggleFadeGradient = {},
          onSelectFadeStartColor = {},
          onSelectFadeEndColor = {},
          onSelectTikColor = { selectedTikColor = it },
          onRequestAddWidget = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("widget_tik_color_gold").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0xFFF59E0B.toInt(), selectedTikColor)
  }
}
