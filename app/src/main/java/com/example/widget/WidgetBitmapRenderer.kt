package com.example.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import androidx.core.graphics.ColorUtils
import com.example.data.WidgetAppearanceConfig
import com.example.data.WidgetVariant
import com.example.metric.MetricTimeEngine
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

internal object WidgetBitmapRenderer {

  fun renderVariantBitmap(
    variant: WidgetVariant,
    snapshot: MetricTimeEngine.MetricSnapshot,
    use24Hour: Boolean,
    config: WidgetAppearanceConfig,
    bgFillColor: Int,
    isLightBg: Boolean,
    effectiveBgAlpha: Int,
    timeTypeface: Typeface,
    labelTypeface: Typeface,
  ): Bitmap =
    when (variant) {
      WidgetVariant.STANDARD_3X3 ->
        renderStandard3x3Bitmap(
          snapshot = snapshot,
          use24Hour = use24Hour,
          config = config,
          bgFillColor = bgFillColor,
          isLightBg = isLightBg,
          effectiveBgAlpha = effectiveBgAlpha,
          timeTypeface = timeTypeface,
          labelTypeface = labelTypeface,
        )
      WidgetVariant.WIDE_2X4 ->
        renderWide2x4Bitmap(
          snapshot = snapshot,
          use24Hour = use24Hour,
          config = config,
          bgFillColor = bgFillColor,
          isLightBg = isLightBg,
          effectiveBgAlpha = effectiveBgAlpha,
          timeTypeface = timeTypeface,
          labelTypeface = labelTypeface,
        )
      WidgetVariant.COMPACT_2X2 ->
        renderCompact2x2Bitmap(
          snapshot = snapshot,
          use24Hour = use24Hour,
          config = config,
          bgFillColor = bgFillColor,
          isLightBg = isLightBg,
          effectiveBgAlpha = effectiveBgAlpha,
          timeTypeface = timeTypeface,
          labelTypeface = labelTypeface,
        )
      WidgetVariant.MINI_1X1 ->
        renderMini1x1Bitmap(
          snapshot = snapshot,
          config = config,
          bgFillColor = bgFillColor,
          isLightBg = isLightBg,
          effectiveBgAlpha = effectiveBgAlpha,
        )
      WidgetVariant.PILL_1X2 ->
        renderPill1x2Bitmap(
          snapshot = snapshot,
          config = config,
          bgFillColor = bgFillColor,
          effectiveBgAlpha = effectiveBgAlpha,
          timeTypeface = timeTypeface,
        )
    }

  private fun timeSizeFraction(config: WidgetAppearanceConfig): Float {
    val clampedSp =
      config.timeSizeSp.coerceIn(
        WidgetAppearanceConfig.MIN_TIME_SIZE_SP,
        WidgetAppearanceConfig.MAX_TIME_SIZE_SP,
      )
    return (clampedSp - WidgetAppearanceConfig.MIN_TIME_SIZE_SP).toFloat() /
      (WidgetAppearanceConfig.MAX_TIME_SIZE_SP - WidgetAppearanceConfig.MIN_TIME_SIZE_SP).toFloat()
  }

  private fun drawFadeRing(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    outerRadius: Float,
    outerStroke: Float,
    dayFraction: Float,
    fadeStartColor: Int,
    fadeEndColor: Int,
    gradientEnabled: Boolean,
    trackColor: Int,
    glowScale: Float = 1.15f,
    dotScale: Float = 0.62f,
  ) {
    val currentFadeColor = ColorUtils.blendARGB(fadeStartColor, fadeEndColor, dayFraction)
    val outerRect = RectF(cx - outerRadius, cy - outerRadius, cx + outerRadius, cy + outerRadius)
    val arcPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = outerStroke
        color = trackColor
      }
    canvas.drawArc(outerRect, 0f, 360f, false, arcPaint)

    val fadeSweep = (360f * dayFraction).coerceAtLeast(1.5f)
    if (gradientEnabled) {
      val gradient =
        SweepGradient(
          cx,
          cy,
          intArrayOf(fadeStartColor, fadeEndColor, fadeStartColor),
          floatArrayOf(0f, 0.98f, 1f),
        )
      val matrix = Matrix().apply { setRotate(-90f, cx, cy) }
      gradient.setLocalMatrix(matrix)
      arcPaint.shader = gradient
      arcPaint.alpha = 255
    } else {
      arcPaint.shader = null
      arcPaint.color = fadeStartColor
      arcPaint.alpha = 255
    }
    canvas.drawArc(outerRect, -90f, fadeSweep, false, arcPaint)
    arcPaint.shader = null

    val fadeHeadRad = Math.toRadians((-90f + fadeSweep).toDouble())
    val dotX = cx + (outerRadius * cos(fadeHeadRad)).toFloat()
    val dotY = cy + (outerRadius * sin(fadeHeadRad)).toFloat()
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    dotPaint.color =
      Color.argb(
        82,
        Color.red(currentFadeColor),
        Color.green(currentFadeColor),
        Color.blue(currentFadeColor),
      )
    canvas.drawCircle(dotX, dotY, outerStroke * glowScale, dotPaint)
    dotPaint.color = currentFadeColor
    dotPaint.alpha = 255
    canvas.drawCircle(dotX, dotY, outerStroke * dotScale, dotPaint)
  }

  private fun drawTikSegments(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    tikRadius: Float,
    tikStroke: Float,
    currentTik: Int,
    tikProgress: Float,
    tikColor: Int,
    isLightBg: Boolean,
    effectiveBgAlpha: Int,
  ) {
    val tikTrackColor =
      if (isLightBg && effectiveBgAlpha > 110) {
        Color.argb(44, 18, 22, 28)
      } else {
        Color.argb(56, Color.red(tikColor), Color.green(tikColor), Color.blue(tikColor))
      }
    val tikRect = RectF(cx - tikRadius, cy - tikRadius, cx + tikRadius, cy + tikRadius)
    val tikPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = tikStroke
      }

    for (i in 0 until 10) {
      val startAngle = -90f + (i * 36f) + 2.5f
      val sweep = 31f
      tikPaint.color = tikTrackColor
      canvas.drawArc(tikRect, startAngle, sweep, false, tikPaint)

      when {
        i < currentTik -> {
          tikPaint.color = tikColor
          tikPaint.alpha = 255
          canvas.drawArc(tikRect, startAngle, sweep, false, tikPaint)
        }
        i == currentTik -> {
          tikPaint.color = tikColor
          tikPaint.alpha = 255
          canvas.drawArc(
            tikRect,
            startAngle,
            (sweep * tikProgress).coerceAtLeast(2f),
            false,
            tikPaint,
          )
        }
      }
    }
  }

  private fun drawTikProgressLine(
    canvas: Canvas,
    centerX: Float,
    topY: Float,
    lineWidth: Float,
    lineHeight: Float,
    tikProgress: Float,
    tikColor: Int,
    isLightBg: Boolean,
    effectiveBgAlpha: Int,
  ) {
    val left = centerX - lineWidth / 2f
    val radius = lineHeight / 2f
    val trackRect = RectF(left, topY, left + lineWidth, topY + lineHeight)
    val trackPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color =
          if (isLightBg && effectiveBgAlpha > 110) {
            Color.argb(48, 18, 22, 28)
          } else {
            Color.argb(64, Color.red(tikColor), Color.green(tikColor), Color.blue(tikColor))
          }
      }
    canvas.drawRoundRect(trackRect, radius, radius, trackPaint)

    val fillFraction = tikProgress.coerceIn(0.02f, 1f)
    val fillRect = RectF(left, topY, left + lineWidth * fillFraction, topY + lineHeight)
    val fillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = tikColor
        alpha = 255
      }
    canvas.drawRoundRect(fillRect, radius, radius, fillPaint)
  }

  fun renderStandard3x3Bitmap(
    snapshot: MetricTimeEngine.MetricSnapshot,
    use24Hour: Boolean,
    config: WidgetAppearanceConfig,
    bgFillColor: Int,
    isLightBg: Boolean,
    effectiveBgAlpha: Int,
    timeTypeface: Typeface,
    labelTypeface: Typeface,
  ): Bitmap {
    val size = WidgetVariant.STANDARD_3X3.bitmapWidthPx.toFloat()
    val bitmap = Bitmap.createBitmap(size.toInt(), size.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = size / 2f
    val cy = size / 2f
    val labelRadius = size * 0.455f
    val outerRadius = size * 0.365f
    val tikRadius = size * 0.292f
    val outerStroke = size * 0.044f
    val tikStroke = size * 0.024f

    if (effectiveBgAlpha > 0) {
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color =
            Color.argb(
              effectiveBgAlpha,
              Color.red(bgFillColor),
              Color.green(bgFillColor),
              Color.blue(bgFillColor),
            )
        }
      canvas.drawCircle(cx, cy, size * 0.485f, bgPaint)
    }

    val timeColor = config.timeColorArgb or (0xFF shl 24)
    val fadeStartColor = config.fadeRingStartColorArgb or (0xFF shl 24)
    val fadeEndColor =
      if (config.fadeRingGradientEnabled) {
        config.fadeRingEndColorArgb or (0xFF shl 24)
      } else {
        fadeStartColor
      }
    val tikColor = config.tikRingColorArgb or (0xFF shl 24)
    val dayFraction = snapshot.dayFraction.coerceIn(0f, 1f)
    val midRingColor = ColorUtils.blendARGB(fadeStartColor, fadeEndColor, 0.5f)

    val r = Color.red(fadeStartColor)
    val g = Color.green(fadeStartColor)
    val b = Color.blue(fadeStartColor)

    val trackColor =
      if (isLightBg && effectiveBgAlpha > 110) {
        Color.argb(44, 18, 22, 28)
      } else {
        Color.argb(56, r, g, b)
      }
    val inactiveTextColor =
      if (isLightBg && effectiveBgAlpha > 110) {
        Color.argb(175, 18, 22, 28)
      } else {
        Color.argb(190, Color.red(midRingColor), Color.green(midRingColor), Color.blue(midRingColor))
      }

    val tickPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
      }
    val labelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = labelTypeface
        textSize = size * 0.043f
      }
    val labelMetrics = labelPaint.fontMetrics
    val labelVerticalOffset = -(labelMetrics.ascent + labelMetrics.descent) / 2f
    val currentFadeDecade = (snapshot.fade / 10) * 10

    for (i in 0 until 100) {
      val fraction = i / 100f
      val angleRad = Math.toRadians(-90.0 + i * 3.6)
      val isMajor = i % 10 == 0
      val isHalf = i % 5 == 0
      val tickInner = outerRadius + outerStroke * 0.65f
      val tickOuter =
        tickInner +
          when {
            isMajor -> size * 0.032f
            isHalf -> size * 0.022f
            else -> size * 0.013f
          }

      val tickBlend = ColorUtils.blendARGB(fadeStartColor, fadeEndColor, fraction)
      tickPaint.strokeWidth = if (isMajor) 2.8f else if (isHalf) 1.9f else 1.1f
      tickPaint.color =
        when {
          i == snapshot.fade -> tickBlend
          i < snapshot.fade && isMajor -> tickBlend
          i < snapshot.fade ->
            Color.argb(165, Color.red(tickBlend), Color.green(tickBlend), Color.blue(tickBlend))
          isMajor -> inactiveTextColor
          else -> Color.argb(92, r, g, b)
        }

      canvas.drawLine(
        cx + (tickInner * cos(angleRad)).toFloat(),
        cy + (tickInner * sin(angleRad)).toFloat(),
        cx + (tickOuter * cos(angleRad)).toFloat(),
        cy + (tickOuter * sin(angleRad)).toFloat(),
        tickPaint,
      )

      if (isMajor) {
        val isCurrentDecade = i == currentFadeDecade
        val decadeColor = ColorUtils.blendARGB(fadeStartColor, fadeEndColor, fraction)
        labelPaint.color = if (isCurrentDecade) decadeColor else inactiveTextColor
        labelPaint.isFakeBoldText = isCurrentDecade
        val lx = cx + (labelRadius * cos(angleRad)).toFloat()
        val ly = cy + (labelRadius * sin(angleRad)).toFloat() + labelVerticalOffset
        canvas.drawText(i.toString().padStart(2, '0'), lx, ly, labelPaint)
      }
    }

    drawFadeRing(
      canvas = canvas,
      cx = cx,
      cy = cy,
      outerRadius = outerRadius,
      outerStroke = outerStroke,
      dayFraction = dayFraction,
      fadeStartColor = fadeStartColor,
      fadeEndColor = fadeEndColor,
      gradientEnabled = config.fadeRingGradientEnabled,
      trackColor = trackColor,
    )

    drawTikSegments(
      canvas = canvas,
      cx = cx,
      cy = cy,
      tikRadius = tikRadius,
      tikStroke = tikStroke,
      currentTik = snapshot.tikDecadeIndex,
      tikProgress = snapshot.tikDecadeProgress,
      tikColor = tikColor,
      isLightBg = isLightBg,
      effectiveBgAlpha = effectiveBgAlpha,
    )

    val mutedTimeColor =
      Color.argb(215, Color.red(timeColor), Color.green(timeColor), Color.blue(timeColor))

    val stdPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = labelTypeface
        textSize = size * 0.046f
        color = mutedTimeColor
        isFakeBoldText = true
        letterSpacing = 0.05f
      }
    canvas.drawText(
      snapshot.formatStandardTime(use24Hour = use24Hour, includeSeconds = false),
      cx,
      cy - size * 0.13f,
      stdPaint,
    )

    val sizeFraction = timeSizeFraction(config)
    var metricTextSizePx = size * (0.058f + sizeFraction * 0.082f)
    val maxMetricTextWidth = tikRadius * 1.80f
    val metricPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = timeTypeface
        color = timeColor
        isFakeBoldText = config.timeFont.needsFakeBold
        letterSpacing = config.timeFont.letterSpacingEm
        textSize = metricTextSizePx
      }
    val metricText = snapshot.formattedMetricTime
    val measuredWidth = metricPaint.measureText(metricText)
    if (measuredWidth > maxMetricTextWidth && measuredWidth > 0f) {
      metricTextSizePx *= (maxMetricTextWidth / measuredWidth)
      metricPaint.textSize = metricTextSizePx
    }
    val metricMetrics = metricPaint.fontMetrics
    canvas.drawText(
      metricText,
      cx,
      cy - (metricMetrics.ascent + metricMetrics.descent) / 2f,
      metricPaint,
    )

    // Horizontal Tik completion progress line directly under the digital metric time
    drawTikProgressLine(
      canvas = canvas,
      centerX = cx,
      topY = cy + size * 0.064f,
      lineWidth = size * 0.34f,
      lineHeight = size * 0.012f,
      tikProgress = snapshot.tikProgress,
      tikColor = tikColor,
      isLightBg = isLightBg,
      effectiveBgAlpha = effectiveBgAlpha,
    )

    val barWidth = size * 0.28f
    val barHeight = size * 0.022f
    val barLeft = cx - barWidth * 0.62f
    val barTop = cy + size * 0.104f
    val barRect = RectF(barLeft, barTop, barLeft + barWidth, barTop + barHeight)
    val barTrackPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(65, r, g, b)
      }
    canvas.drawRoundRect(barRect, barHeight / 2f, barHeight / 2f, barTrackPaint)

    val tokFraction = (snapshot.tok / 99f).coerceIn(0.03f, 1f)
    val fillRect = RectF(barLeft, barTop, barLeft + barWidth * tokFraction, barTop + barHeight)
    val barFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    if (config.fadeRingGradientEnabled) {
      barFillPaint.shader =
        LinearGradient(
          barLeft,
          barTop,
          barLeft + barWidth,
          barTop,
          fadeStartColor,
          fadeEndColor,
          Shader.TileMode.CLAMP,
        )
    } else {
      barFillPaint.color = fadeStartColor
    }
    canvas.drawRoundRect(fillRect, barHeight / 2f, barHeight / 2f, barFillPaint)

    val tokLabelPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.LEFT
        typeface = labelTypeface
        textSize = size * 0.038f
        color = mutedTimeColor
        isFakeBoldText = true
      }
    val tokMetrics = tokLabelPaint.fontMetrics
    canvas.drawText(
      "${snapshot.formattedTok}/99",
      barLeft + barWidth + size * 0.02f,
      barRect.centerY() - (tokMetrics.ascent + tokMetrics.descent) / 2f,
      tokLabelPaint,
    )

    val yearPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = labelTypeface
        textSize = size * 0.034f
        color = mutedTimeColor
        isFakeBoldText = true
        letterSpacing = 0.04f
      }
    canvas.drawText(snapshot.formattedMetricYearAndDay, cx, cy + size * 0.172f, yearPaint)

    return bitmap
  }

  /**
   * 2x4 wide horizontal widget: digital metric time on the left,
   * horizontally parallel to digital standard time on the right.
   */
  fun renderWide2x4Bitmap(
    snapshot: MetricTimeEngine.MetricSnapshot,
    use24Hour: Boolean,
    config: WidgetAppearanceConfig,
    bgFillColor: Int,
    isLightBg: Boolean,
    effectiveBgAlpha: Int,
    timeTypeface: Typeface,
    labelTypeface: Typeface,
  ): Bitmap {
    val w = WidgetVariant.WIDE_2X4.bitmapWidthPx.toFloat()
    val h = WidgetVariant.WIDE_2X4.bitmapHeightPx.toFloat()
    val bitmap = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val pad = h * 0.04f
    val cardRect = RectF(pad, pad, w - pad, h - pad)
    if (effectiveBgAlpha > 0) {
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color =
            Color.argb(
              effectiveBgAlpha,
              Color.red(bgFillColor),
              Color.green(bgFillColor),
              Color.blue(bgFillColor),
            )
        }
      canvas.drawRoundRect(cardRect, h * 0.16f, h * 0.16f, bgPaint)
    }

    val timeColor = config.timeColorArgb or (0xFF shl 24)
    val mutedTimeColor =
      Color.argb(215, Color.red(timeColor), Color.green(timeColor), Color.blue(timeColor))
    val fadeStartColor = config.fadeRingStartColorArgb or (0xFF shl 24)
    val fadeEndColor =
      if (config.fadeRingGradientEnabled) {
        config.fadeRingEndColorArgb or (0xFF shl 24)
      } else {
        fadeStartColor
      }

    // Subtle vertical divider splitting Metric (left) and Standard (right)
    val splitX = w * 0.54f
    val dividerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        color =
          if (isLightBg && effectiveBgAlpha > 110) {
            Color.argb(60, 18, 22, 28)
          } else {
            Color.argb(90, Color.red(timeColor), Color.green(timeColor), Color.blue(timeColor))
          }
      }
    canvas.drawLine(splitX, h * 0.20f, splitX, h * 0.72f, dividerPaint)

    val leftCenterX = (pad + splitX) / 2f
    val rightCenterX = (splitX + (w - pad)) / 2f
    val rowCenterY = h * 0.44f
    val labelBaselineY = h * 0.24f
    val subBaselineY = h * 0.68f

    // Column headers
    val headerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = labelTypeface
        textSize = h * 0.068f
        color = mutedTimeColor
        isFakeBoldText = true
        letterSpacing = 0.09f
      }
    canvas.drawText("METRIC", leftCenterX, labelBaselineY, headerPaint)
    canvas.drawText("STANDARD", rightCenterX, labelBaselineY, headerPaint)

    // Left: Digital Metric Time (FF:TT:K)
    val sizeFraction = timeSizeFraction(config)
    val maxMetricWidth = (splitX - pad) * 0.86f
    var metricSizePx = h * (0.20f + sizeFraction * 0.14f)
    val metricPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = timeTypeface
        color = timeColor
        isFakeBoldText = config.timeFont.needsFakeBold
        letterSpacing = config.timeFont.letterSpacingEm
        textSize = metricSizePx
      }
    val metricText = snapshot.formattedMetricTime
    val mWidth = metricPaint.measureText(metricText)
    if (mWidth > maxMetricWidth && mWidth > 0f) {
      metricSizePx *= (maxMetricWidth / mWidth)
      metricPaint.textSize = metricSizePx
    }
    val metricMetrics = metricPaint.fontMetrics
    canvas.drawText(
      metricText,
      leftCenterX,
      rowCenterY - (metricMetrics.ascent + metricMetrics.descent) / 2f,
      metricPaint,
    )

    // Horizontal Tik completion progress line directly under the digital metric time
    val tikColor = config.tikRingColorArgb or (0xFF shl 24)
    drawTikProgressLine(
      canvas = canvas,
      centerX = leftCenterX,
      topY = rowCenterY + h * 0.125f,
      lineWidth = (splitX - pad) * 0.64f,
      lineHeight = h * 0.018f,
      tikProgress = snapshot.tikProgress,
      tikColor = tikColor,
      isLightBg = isLightBg,
      effectiveBgAlpha = effectiveBgAlpha,
    )

    // Right: Standard Digital Time horizontally parallel on the exact same midline
    val maxStdWidth = (w - pad - splitX) * 0.84f
    val stdText = snapshot.formatStandardTime(use24Hour = use24Hour, includeSeconds = false)
    var stdSizePx = h * (0.16f + sizeFraction * 0.09f)
    val stdPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = timeTypeface
        color = timeColor
        isFakeBoldText = config.timeFont.needsFakeBold
        letterSpacing = 0.03f
        textSize = stdSizePx
      }
    val sWidth = stdPaint.measureText(stdText)
    if (sWidth > maxStdWidth && sWidth > 0f) {
      stdSizePx *= (maxStdWidth / sWidth)
      stdPaint.textSize = stdSizePx
    }
    val stdMetrics = stdPaint.fontMetrics
    canvas.drawText(
      stdText,
      rightCenterX,
      rowCenterY - (stdMetrics.ascent + stdMetrics.descent) / 2f,
      stdPaint,
    )

    // Sub-captions directly beneath each time
    val subPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = labelTypeface
        textSize = h * 0.068f
        color = mutedTimeColor
        isFakeBoldText = true
        letterSpacing = 0.04f
      }
    canvas.drawText(snapshot.formattedMetricYearAndDay, leftCenterX, subBaselineY, subPaint)
    canvas.drawText(snapshot.formatStandardDate(), rightCenterX, subBaselineY, subPaint)

    // Bottom horizontal Toks (0-99) progress bar
    val barLeft = w * 0.08f
    val barRight = w * 0.80f
    val barWidth = barRight - barLeft
    val barHeight = h * 0.048f
    val barTop = h * 0.80f
    val barRect = RectF(barLeft, barTop, barRight, barTop + barHeight)
    val trackPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color =
          Color.argb(
            65,
            Color.red(fadeStartColor),
            Color.green(fadeStartColor),
            Color.blue(fadeStartColor),
          )
      }
    canvas.drawRoundRect(barRect, barHeight / 2f, barHeight / 2f, trackPaint)

    val tokFraction = (snapshot.tok / 99f).coerceIn(0.03f, 1f)
    val fillRect = RectF(barLeft, barTop, barLeft + barWidth * tokFraction, barTop + barHeight)
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    if (config.fadeRingGradientEnabled) {
      fillPaint.shader =
        LinearGradient(
          barLeft,
          barTop,
          barRight,
          barTop,
          fadeStartColor,
          fadeEndColor,
          Shader.TileMode.CLAMP,
        )
    } else {
      fillPaint.color = fadeStartColor
    }
    canvas.drawRoundRect(fillRect, barHeight / 2f, barHeight / 2f, fillPaint)

    val tokTextPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.LEFT
        typeface = labelTypeface
        textSize = h * 0.072f
        color = mutedTimeColor
        isFakeBoldText = true
      }
    val tokMetrics = tokTextPaint.fontMetrics
    canvas.drawText(
      "${snapshot.formattedTok}/99",
      barRight + w * 0.025f,
      barRect.centerY() - (tokMetrics.ascent + tokMetrics.descent) / 2f,
      tokTextPaint,
    )

    return bitmap
  }

  /**
   * 2x2 smaller round clock with small digital metric time in the middle
   * and very tiny standard digital time above it.
   */
  fun renderCompact2x2Bitmap(
    snapshot: MetricTimeEngine.MetricSnapshot,
    use24Hour: Boolean,
    config: WidgetAppearanceConfig,
    bgFillColor: Int,
    isLightBg: Boolean,
    effectiveBgAlpha: Int,
    timeTypeface: Typeface,
    labelTypeface: Typeface,
  ): Bitmap {
    val size = WidgetVariant.COMPACT_2X2.bitmapWidthPx.toFloat()
    val bitmap = Bitmap.createBitmap(size.toInt(), size.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = size / 2f
    val cy = size / 2f
    val outerRadius = size * 0.42f
    val tikRadius = size * 0.33f
    val outerStroke = size * 0.060f
    val tikStroke = size * 0.036f

    if (effectiveBgAlpha > 0) {
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color =
            Color.argb(
              effectiveBgAlpha,
              Color.red(bgFillColor),
              Color.green(bgFillColor),
              Color.blue(bgFillColor),
            )
        }
      canvas.drawCircle(cx, cy, size * 0.485f, bgPaint)
    }

    val timeColor = config.timeColorArgb or (0xFF shl 24)
    val mutedTimeColor =
      Color.argb(215, Color.red(timeColor), Color.green(timeColor), Color.blue(timeColor))
    val fadeStartColor = config.fadeRingStartColorArgb or (0xFF shl 24)
    val fadeEndColor =
      if (config.fadeRingGradientEnabled) {
        config.fadeRingEndColorArgb or (0xFF shl 24)
      } else {
        fadeStartColor
      }
    val tikColor = config.tikRingColorArgb or (0xFF shl 24)
    val dayFraction = snapshot.dayFraction.coerceIn(0f, 1f)

    val trackColor =
      if (isLightBg && effectiveBgAlpha > 110) {
        Color.argb(44, 18, 22, 28)
      } else {
        Color.argb(
          56,
          Color.red(fadeStartColor),
          Color.green(fadeStartColor),
          Color.blue(fadeStartColor),
        )
      }

    // Subtle 20 perimeter tick marks (quarter markers emphasized) for clean 2x2 readability
    val tickPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
      }
    for (i in 0 until 20) {
      val angleRad = Math.toRadians(-90.0 + i * 18.0)
      val isQuarter = i % 5 == 0
      val innerR = outerRadius + outerStroke * 0.62f
      val outerR = innerR + if (isQuarter) size * 0.026f else size * 0.014f
      val tickColorAtAngle = ColorUtils.blendARGB(fadeStartColor, fadeEndColor, i / 20f)
      tickPaint.strokeWidth = if (isQuarter) 3.0f else 1.5f
      tickPaint.color =
        if (i / 20f <= dayFraction) {
          tickColorAtAngle
        } else {
          Color.argb(
            120,
            Color.red(tickColorAtAngle),
            Color.green(tickColorAtAngle),
            Color.blue(tickColorAtAngle),
          )
        }
      canvas.drawLine(
        cx + (innerR * cos(angleRad)).toFloat(),
        cy + (innerR * sin(angleRad)).toFloat(),
        cx + (outerR * cos(angleRad)).toFloat(),
        cy + (outerR * sin(angleRad)).toFloat(),
        tickPaint,
      )
    }

    drawFadeRing(
      canvas = canvas,
      cx = cx,
      cy = cy,
      outerRadius = outerRadius,
      outerStroke = outerStroke,
      dayFraction = dayFraction,
      fadeStartColor = fadeStartColor,
      fadeEndColor = fadeEndColor,
      gradientEnabled = config.fadeRingGradientEnabled,
      trackColor = trackColor,
      glowScale = 1.0f,
      dotScale = 0.56f,
    )

    drawTikSegments(
      canvas = canvas,
      cx = cx,
      cy = cy,
      tikRadius = tikRadius,
      tikStroke = tikStroke,
      currentTik = snapshot.tikDecadeIndex,
      tikProgress = snapshot.tikDecadeProgress,
      tikColor = tikColor,
      isLightBg = isLightBg,
      effectiveBgAlpha = effectiveBgAlpha,
    )

    // Very tiny standard digital time above the digital metric time
    val stdPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = labelTypeface
        textSize = size * 0.048f
        color = mutedTimeColor
        isFakeBoldText = true
        letterSpacing = 0.04f
      }
    canvas.drawText(
      snapshot.formatStandardTime(use24Hour = use24Hour, includeSeconds = false),
      cx,
      cy - size * 0.095f,
      stdPaint,
    )

    // Small centered digital metric time
    val sizeFraction = timeSizeFraction(config)
    var metricSizePx = size * (0.070f + sizeFraction * 0.072f)
    val maxMetricWidth = tikRadius * 1.68f
    val metricPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = timeTypeface
        color = timeColor
        isFakeBoldText = config.timeFont.needsFakeBold
        letterSpacing = config.timeFont.letterSpacingEm
        textSize = metricSizePx
      }
    val metricText = snapshot.formattedMetricTime
    val measuredWidth = metricPaint.measureText(metricText)
    if (measuredWidth > maxMetricWidth && measuredWidth > 0f) {
      metricSizePx *= (maxMetricWidth / measuredWidth)
      metricPaint.textSize = metricSizePx
    }
    val metricMetrics = metricPaint.fontMetrics
    canvas.drawText(
      metricText,
      cx,
      cy + size * 0.012f - (metricMetrics.ascent + metricMetrics.descent) / 2f,
      metricPaint,
    )

    // Horizontal Tik completion progress line directly under the digital metric time
    drawTikProgressLine(
      canvas = canvas,
      centerX = cx,
      topY = cy + size * 0.088f,
      lineWidth = size * 0.34f,
      lineHeight = size * 0.016f,
      tikProgress = snapshot.tikProgress,
      tikColor = tikColor,
      isLightBg = isLightBg,
      effectiveBgAlpha = effectiveBgAlpha,
    )

    return bitmap
  }

  /**
   * 1x1 metric round clock only with ZERO digital time text.
   */
  fun renderMini1x1Bitmap(
    snapshot: MetricTimeEngine.MetricSnapshot,
    config: WidgetAppearanceConfig,
    bgFillColor: Int,
    isLightBg: Boolean,
    effectiveBgAlpha: Int,
  ): Bitmap {
    val size = WidgetVariant.MINI_1X1.bitmapWidthPx.toFloat()
    val bitmap = Bitmap.createBitmap(size.toInt(), size.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = size / 2f
    val cy = size / 2f
    val outerRadius = size * 0.405f
    val tikRadius = size * 0.255f
    val outerStroke = size * 0.115f
    val tikStroke = size * 0.078f

    if (effectiveBgAlpha > 0) {
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color =
            Color.argb(
              effectiveBgAlpha,
              Color.red(bgFillColor),
              Color.green(bgFillColor),
              Color.blue(bgFillColor),
            )
        }
      canvas.drawCircle(cx, cy, size * 0.485f, bgPaint)
    }

    val fadeStartColor = config.fadeRingStartColorArgb or (0xFF shl 24)
    val fadeEndColor =
      if (config.fadeRingGradientEnabled) {
        config.fadeRingEndColorArgb or (0xFF shl 24)
      } else {
        fadeStartColor
      }
    val tikColor = config.tikRingColorArgb or (0xFF shl 24)
    val dayFraction = snapshot.dayFraction.coerceIn(0f, 1f)

    val trackColor =
      if (isLightBg && effectiveBgAlpha > 110) {
        Color.argb(44, 18, 22, 28)
      } else {
        Color.argb(
          64,
          Color.red(fadeStartColor),
          Color.green(fadeStartColor),
          Color.blue(fadeStartColor),
        )
      }

    // Minimalist quarter dots (00, 25, 50, 75) outside the ring
    val markerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    for (q in 0 until 4) {
      val rad = Math.toRadians(-90.0 + q * 90.0)
      val mr = outerRadius + outerStroke * 0.62f
      markerPaint.color =
        ColorUtils.blendARGB(fadeStartColor, fadeEndColor, q / 4f)
      markerPaint.alpha = if (q / 4f <= dayFraction) 255 else 115
      canvas.drawCircle(
        cx + (mr * cos(rad)).toFloat(),
        cy + (mr * sin(rad)).toFloat(),
        size * 0.018f,
        markerPaint,
      )
    }

    drawFadeRing(
      canvas = canvas,
      cx = cx,
      cy = cy,
      outerRadius = outerRadius,
      outerStroke = outerStroke,
      dayFraction = dayFraction,
      fadeStartColor = fadeStartColor,
      fadeEndColor = fadeEndColor,
      gradientEnabled = config.fadeRingGradientEnabled,
      trackColor = trackColor,
      glowScale = 0.85f,
      dotScale = 0.52f,
    )

    drawTikSegments(
      canvas = canvas,
      cx = cx,
      cy = cy,
      tikRadius = tikRadius,
      tikStroke = tikStroke,
      currentTik = snapshot.tikDecadeIndex,
      tikProgress = snapshot.tikDecadeProgress,
      tikColor = tikColor,
      isLightBg = isLightBg,
      effectiveBgAlpha = effectiveBgAlpha,
    )

    // Subtle center pivot dot (no text/digits)
    val pivotPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ColorUtils.blendARGB(fadeStartColor, fadeEndColor, dayFraction)
        alpha = 255
      }
    canvas.drawCircle(cx, cy, min(size, size) * 0.042f, pivotPaint)

    return bitmap
  }

  /**
   * 1x2 horizontal metric digital time ONLY with no round clock.
   */
  fun renderPill1x2Bitmap(
    snapshot: MetricTimeEngine.MetricSnapshot,
    config: WidgetAppearanceConfig,
    bgFillColor: Int,
    effectiveBgAlpha: Int,
    timeTypeface: Typeface,
  ): Bitmap {
    val w = WidgetVariant.PILL_1X2.bitmapWidthPx.toFloat()
    val h = WidgetVariant.PILL_1X2.bitmapHeightPx.toFloat()
    val bitmap = Bitmap.createBitmap(w.toInt(), h.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val pad = h * 0.06f
    if (effectiveBgAlpha > 0) {
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.FILL
          color =
            Color.argb(
              effectiveBgAlpha,
              Color.red(bgFillColor),
              Color.green(bgFillColor),
              Color.blue(bgFillColor),
            )
        }
      canvas.drawRoundRect(RectF(pad, pad, w - pad, h - pad), h * 0.24f, h * 0.24f, bgPaint)
    }

    val timeColor = config.timeColorArgb or (0xFF shl 24)
    val sizeFraction = timeSizeFraction(config)
    val maxWidth = w * 0.88f
    var metricSizePx = h * (0.28f + sizeFraction * 0.24f)
    val metricPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = timeTypeface
        color = timeColor
        isFakeBoldText = config.timeFont.needsFakeBold
        letterSpacing = config.timeFont.letterSpacingEm
        textSize = metricSizePx
      }
    val metricText = snapshot.formattedMetricTime
    val measuredWidth = metricPaint.measureText(metricText)
    if (measuredWidth > maxWidth && measuredWidth > 0f) {
      metricSizePx *= (maxWidth / measuredWidth)
      metricPaint.textSize = metricSizePx
    }
    val metrics = metricPaint.fontMetrics
    canvas.drawText(
      metricText,
      w / 2f,
      h * 0.44f - (metrics.ascent + metrics.descent) / 2f,
      metricPaint,
    )

    // Horizontal Tik completion progress line directly under the digital metric time
    val tikColor = config.tikRingColorArgb or (0xFF shl 24)
    val isLightBg =
      ColorUtils.calculateLuminance(bgFillColor) > 0.5 && effectiveBgAlpha > 110
    drawTikProgressLine(
      canvas = canvas,
      centerX = w / 2f,
      topY = h * 0.68f,
      lineWidth = w * 0.64f,
      lineHeight = h * 0.032f,
      tikProgress = snapshot.tikProgress,
      tikColor = tikColor,
      isLightBg = isLightBg,
      effectiveBgAlpha = effectiveBgAlpha,
    )

    return bitmap
  }
}
