package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WidgetAppearanceConfig
import com.example.data.WidgetBackgroundMode
import com.example.data.WidgetTimeFont
import com.example.data.WidgetVariant
import com.example.metric.MetricTimeEngine
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.ui.theme.toComposeFontFamily
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetVariantSelector(
  selectedVariant: WidgetVariant,
  countsByVariant: Map<WidgetVariant, Int>,
  onSelectVariant: (WidgetVariant) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "WIDGET STYLE & SIZE",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = selectedVariant.sizeBadge,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
      )
    }

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      WidgetVariant.entries.forEach { variant ->
        val isSelected = variant == selectedVariant
        val count = countsByVariant[variant] ?: 0
        val borderColor =
          if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        val containerColor =
          if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          } else {
            MaterialTheme.colorScheme.surfaceContainer
          }

        Surface(
          onClick = { onSelectVariant(variant) },
          modifier = Modifier.width(96.dp).testTag("widget_variant_${variant.id}"),
          shape = RoundedCornerShape(16.dp),
          color = containerColor,
          border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            VariantMiniGlyph(
              variant = variant,
              tint =
                if (isSelected) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Text(
              text = variant.sizeBadge,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color =
                if (isSelected) {
                  MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
              maxLines = 1,
            )
            Text(
              text = variant.shortLabel,
              style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
            if (count > 0) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f),
              ) {
                Text(
                  text = "$count active",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                  color = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                )
              }
            }
          }
        }
      }
    }

    Text(
      text = selectedVariant.description,
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.testTag("widget_variant_description"),
    )
  }
}

@Composable
private fun VariantMiniGlyph(variant: WidgetVariant, tint: Color) {
  Box(
    modifier = Modifier.size(width = 44.dp, height = 28.dp),
    contentAlignment = Alignment.Center,
  ) {
    when (variant) {
      WidgetVariant.STANDARD_3X3 -> {
        Box(
          modifier = Modifier.size(26.dp).border(2.2.dp, tint, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Box(modifier = Modifier.size(16.dp).border(1.3.dp, tint.copy(alpha = 0.7f), CircleShape))
        }
      }
      WidgetVariant.WIDE_2X4 -> {
        Box(
          modifier = Modifier.size(width = 42.dp, height = 21.dp).border(1.8.dp, tint, RoundedCornerShape(6.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(modifier = Modifier.size(width = 13.dp, height = 4.dp).background(tint, RoundedCornerShape(2.dp)))
            Box(modifier = Modifier.size(width = 1.dp, height = 10.dp).background(tint.copy(alpha = 0.6f)))
            Box(modifier = Modifier.size(width = 11.dp, height = 4.dp).background(tint.copy(alpha = 0.75f), RoundedCornerShape(2.dp)))
          }
        }
      }
      WidgetVariant.COMPACT_2X2 -> {
        Box(
          modifier = Modifier.size(22.dp).border(2.dp, tint, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Box(modifier = Modifier.size(width = 10.dp, height = 3.dp).background(tint, RoundedCornerShape(2.dp)))
        }
      }
      WidgetVariant.MINI_1X1 -> {
        Box(
          modifier = Modifier.size(18.dp).border(2.5.dp, tint, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Box(modifier = Modifier.size(8.dp).border(1.6.dp, tint.copy(alpha = 0.8f), CircleShape))
        }
      }
      WidgetVariant.PILL_1X2 -> {
        Box(
          modifier = Modifier.size(width = 34.dp, height = 17.dp).border(1.8.dp, tint, RoundedCornerShape(6.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Box(modifier = Modifier.size(width = 20.dp, height = 4.dp).background(tint, RoundedCornerShape(2.dp)))
        }
      }
    }
  }
}

@Composable
fun WidgetVariantPreviewSurface(
  variant: WidgetVariant,
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  config: WidgetAppearanceConfig,
) {
  val isLight = config.backgroundMode == WidgetBackgroundMode.LIGHT
  val alphaFraction =
    if (config.backgroundMode == WidgetBackgroundMode.TRANSPARENT) {
      0f
    } else {
      config.backgroundOpacityPercent / 100f
    }
  val bgBase = if (isLight) Color(0xFFFAF9F5) else Color(0xFF12161C)

  // Simulated home-screen wallpaper backdrop so transparency inside every variant is visible
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .height(236.dp)
        .clip(RoundedCornerShape(20.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(Color(0xFF1F303D), Color(0xFF2D4654), Color(0xFF19242E)),
          )
        )
        .padding(12.dp)
        .testTag("widget_preview_container"),
    contentAlignment = Alignment.Center,
  ) {
    when (variant) {
      WidgetVariant.STANDARD_3X3 ->
        RoundDialPreview(
          snapshot = snapshot,
          use24Hour = use24Hour,
          config = config,
          isLight = isLight,
          alphaFraction = alphaFraction,
          bgBase = bgBase,
          showDecadeLabels = true,
          showTokBar = true,
          showYearDay = true,
          dialSizeDp = 212.dp,
        )
      WidgetVariant.COMPACT_2X2 ->
        RoundDialPreview(
          snapshot = snapshot,
          use24Hour = use24Hour,
          config = config,
          isLight = isLight,
          alphaFraction = alphaFraction,
          bgBase = bgBase,
          showDecadeLabels = false,
          showTokBar = false,
          showYearDay = false,
          dialSizeDp = 152.dp,
        )
      WidgetVariant.MINI_1X1 ->
        MiniDialOnlyPreview(
          snapshot = snapshot,
          config = config,
          isLight = isLight,
          alphaFraction = alphaFraction,
          bgBase = bgBase,
        )
      WidgetVariant.WIDE_2X4 ->
        WideDualDigitalPreview(
          snapshot = snapshot,
          use24Hour = use24Hour,
          config = config,
          isLight = isLight,
          alphaFraction = alphaFraction,
          bgBase = bgBase,
        )
      WidgetVariant.PILL_1X2 ->
        DigitalOnlyPillPreview(
          snapshot = snapshot,
          config = config,
          isLight = isLight,
          alphaFraction = alphaFraction,
          bgBase = bgBase,
        )
    }
  }
}

@Composable
private fun RoundDialPreview(
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  config: WidgetAppearanceConfig,
  isLight: Boolean,
  alphaFraction: Float,
  bgBase: Color,
  showDecadeLabels: Boolean,
  showTokBar: Boolean,
  showYearDay: Boolean,
  dialSizeDp: androidx.compose.ui.unit.Dp,
) {
  val timeColor = Color(config.timeColorArgb)
  val mutedTimeColor = timeColor.copy(alpha = 0.85f)
  val fadeStartColor = Color(config.fadeRingStartColorArgb)
  val fadeEndColor =
    if (config.fadeRingGradientEnabled) Color(config.fadeRingEndColorArgb) else fadeStartColor
  val tikRingColor = Color(config.tikRingColorArgb)
  val dayFraction = snapshot.dayFraction.coerceIn(0f, 1f)
  val currentFadeColor = lerp(fadeStartColor, fadeEndColor, dayFraction)
  val midRingColor = lerp(fadeStartColor, fadeEndColor, 0.5f)
  val selectedFontFamily = config.timeFont.toComposeFontFamily()
  val textMeasurer = rememberTextMeasurer()
  val currentFadeDecade = (snapshot.fade / 10) * 10

  val sizeFraction = timeSizeFraction(config)
  val wideScale = wideFontScale(config.timeFont)
  val previewTextSize =
    if (showDecadeLabels) {
      ((12f + sizeFraction * 14f) * wideScale).sp
    } else {
      ((10f + sizeFraction * 8.5f) * wideScale).sp
    }

  Box(modifier = Modifier.size(dialSizeDp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val diameter = min(size.width, size.height)
      val center = Offset(size.width / 2f, size.height / 2f)
      val labelRadius = diameter * 0.455f
      val outerRadius = if (showDecadeLabels) diameter * 0.365f else diameter * 0.42f
      val tikRadius = if (showDecadeLabels) diameter * 0.292f else diameter * 0.33f
      val outerStroke = if (showDecadeLabels) diameter * 0.044f else diameter * 0.060f
      val tikStroke = if (showDecadeLabels) diameter * 0.024f else diameter * 0.036f

      if (alphaFraction > 0.01f) {
        drawCircle(
          color = bgBase.copy(alpha = alphaFraction),
          radius = diameter * 0.485f,
          center = center,
        )
      }

      val trackColor =
        if (isLight && alphaFraction > 0.45f) Color(0x2C12161C) else fadeStartColor.copy(alpha = 0.22f)
      val inactiveTextColor =
        if (isLight && alphaFraction > 0.45f) Color(0xAA12161C) else midRingColor.copy(alpha = 0.74f)

      if (showDecadeLabels) {
        for (i in 0 until 100) {
          val fraction = i / 100f
          val angleRad = Math.toRadians(-90.0 + i * 3.6)
          val isMajor = i % 10 == 0
          val isHalf = i % 5 == 0
          val tickInner = outerRadius + outerStroke * 0.65f
          val tickOuter =
            tickInner +
              when {
                isMajor -> diameter * 0.032f
                isHalf -> diameter * 0.022f
                else -> diameter * 0.013f
              }
          val tickBlend = lerp(fadeStartColor, fadeEndColor, fraction)
          val tickColor =
            when {
              i == snapshot.fade -> tickBlend
              i < snapshot.fade && isMajor -> tickBlend
              i < snapshot.fade -> tickBlend.copy(alpha = 0.64f)
              isMajor -> inactiveTextColor
              else -> fadeStartColor.copy(alpha = 0.36f)
            }
          drawLine(
            color = tickColor,
            start = Offset(center.x + (tickInner * cos(angleRad)).toFloat(), center.y + (tickInner * sin(angleRad)).toFloat()),
            end = Offset(center.x + (tickOuter * cos(angleRad)).toFloat(), center.y + (tickOuter * sin(angleRad)).toFloat()),
            strokeWidth = if (isMajor) 2.2f else if (isHalf) 1.5f else 0.9f,
            cap = StrokeCap.Round,
          )
          if (isMajor) {
            val isCurrentDecade = i == currentFadeDecade
            val decadeColor = lerp(fadeStartColor, fadeEndColor, fraction)
            val labelStyle =
              TextStyle(
                fontFamily = ShareTechMonoFontFamily,
                fontSize = clampTextSize((diameter * 0.043f).toSp(), 8.sp, 12.sp),
                fontWeight = if (isCurrentDecade) FontWeight.Bold else FontWeight.Medium,
                color = if (isCurrentDecade) decadeColor else inactiveTextColor,
              )
            val measured = textMeasurer.measure(i.toString().padStart(2, '0'), style = labelStyle)
            drawText(
              textLayoutResult = measured,
              topLeft =
                Offset(
                  center.x + (labelRadius * cos(angleRad)).toFloat() - measured.size.width / 2f,
                  center.y + (labelRadius * sin(angleRad)).toFloat() - measured.size.height / 2f,
                ),
            )
          }
        }
      } else {
        for (i in 0 until 20) {
          val angleRad = Math.toRadians(-90.0 + i * 18.0)
          val isQuarter = i % 5 == 0
          val innerR = outerRadius + outerStroke * 0.62f
          val outerR = innerR + if (isQuarter) diameter * 0.026f else diameter * 0.014f
          val tickColor = lerp(fadeStartColor, fadeEndColor, i / 20f)
          drawLine(
            color = if (i / 20f <= dayFraction) tickColor else tickColor.copy(alpha = 0.45f),
            start = Offset(center.x + (innerR * cos(angleRad)).toFloat(), center.y + (innerR * sin(angleRad)).toFloat()),
            end = Offset(center.x + (outerR * cos(angleRad)).toFloat(), center.y + (outerR * sin(angleRad)).toFloat()),
            strokeWidth = if (isQuarter) 2.2f else 1.2f,
            cap = StrokeCap.Round,
          )
        }
      }

      val outerTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
      val outerSize = Size(outerRadius * 2f, outerRadius * 2f)
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = outerTopLeft,
        size = outerSize,
        style = Stroke(width = outerStroke),
      )
      val fadeSweep = (360f * dayFraction).coerceAtLeast(1.5f)
      if (config.fadeRingGradientEnabled) {
        val sweepBrush =
          Brush.sweepGradient(
            0f to fadeStartColor,
            0.98f to fadeEndColor,
            1f to fadeStartColor,
            center = center,
          )
        rotate(degrees = -90f, pivot = center) {
          drawArc(
            brush = sweepBrush,
            startAngle = 0f,
            sweepAngle = fadeSweep,
            useCenter = false,
            topLeft = outerTopLeft,
            size = outerSize,
            style = Stroke(width = outerStroke, cap = StrokeCap.Round),
          )
        }
      } else {
        drawArc(
          color = fadeStartColor,
          startAngle = -90f,
          sweepAngle = fadeSweep,
          useCenter = false,
          topLeft = outerTopLeft,
          size = outerSize,
          style = Stroke(width = outerStroke, cap = StrokeCap.Round),
        )
      }

      val fadeHeadRad = Math.toRadians((-90f + fadeSweep).toDouble())
      val dotCenter =
        Offset(
          center.x + (outerRadius * cos(fadeHeadRad)).toFloat(),
          center.y + (outerRadius * sin(fadeHeadRad)).toFloat(),
        )
      drawCircle(color = currentFadeColor.copy(alpha = 0.32f), radius = outerStroke * 1.1f, center = dotCenter)
      drawCircle(color = currentFadeColor, radius = outerStroke * 0.6f, center = dotCenter)

      val tikTrackColor =
        if (isLight && alphaFraction > 0.45f) Color(0x2C12161C) else tikRingColor.copy(alpha = 0.22f)
      val tikTopLeft = Offset(center.x - tikRadius, center.y - tikRadius)
      val tikSize = Size(tikRadius * 2f, tikRadius * 2f)
      for (i in 0 until 10) {
        val startAngle = -90f + (i * 36f) + 2.5f
        val sweep = 31f
        drawArc(
          color = tikTrackColor,
          startAngle = startAngle,
          sweepAngle = sweep,
          useCenter = false,
          topLeft = tikTopLeft,
          size = tikSize,
          style = Stroke(width = tikStroke, cap = StrokeCap.Round),
        )
        when {
          i < snapshot.tikDecadeIndex -> {
            drawArc(
              color = tikRingColor,
              startAngle = startAngle,
              sweepAngle = sweep,
              useCenter = false,
              topLeft = tikTopLeft,
              size = tikSize,
              style = Stroke(width = tikStroke, cap = StrokeCap.Round),
            )
          }
          i == snapshot.tikDecadeIndex -> {
            drawArc(
              color = tikRingColor,
              startAngle = startAngle,
              sweepAngle = (sweep * snapshot.tikDecadeProgress).coerceAtLeast(2f),
              useCenter = false,
              topLeft = tikTopLeft,
              size = tikSize,
              style = Stroke(width = tikStroke, cap = StrokeCap.Round),
            )
          }
        }
      }
    }

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(if (showDecadeLabels) 2.dp else 1.dp),
    ) {
      Text(
        text = snapshot.formatStandardTime(use24Hour = use24Hour, includeSeconds = false),
        style =
          MaterialTheme.typography.labelSmall.copy(
            fontFamily = ShareTechMonoFontFamily,
            fontSize = if (showDecadeLabels) 9.sp else 7.sp,
          ),
        color = mutedTimeColor,
        modifier = Modifier.testTag("widget_preview_standard_time"),
      )

      Text(
        text = snapshot.formattedMetricTime,
        style =
          MaterialTheme.typography.headlineSmall.copy(
            fontFamily = selectedFontFamily,
            fontWeight = if (config.timeFont.needsFakeBold) FontWeight.Bold else FontWeight.Normal,
            fontSize = previewTextSize,
            lineHeight = (previewTextSize.value * 1.1f).sp,
            letterSpacing = (previewTextSize.value * config.timeFont.letterSpacingEm).sp,
          ),
        color = timeColor,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.testTag("widget_preview_metric_time"),
      )

      TikProgressLinePreview(
        progress = snapshot.tikProgress,
        tikColor = tikRingColor,
        isLight = isLight,
        alphaFraction = alphaFraction,
        widthDp = if (showDecadeLabels) 72.dp else 52.dp,
        heightDp = if (showDecadeLabels) 2.5.dp else 2.dp,
        modifier = Modifier.padding(top = 1.dp, bottom = 1.dp).testTag("widget_preview_tik_line"),
      )

      if (showTokBar) {
        Row(
          modifier = Modifier.width(86.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Box(
            modifier =
              Modifier.weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(fadeStartColor.copy(alpha = 0.25f))
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth((snapshot.tok / 99f).coerceIn(0.03f, 1f))
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(999.dp))
                  .background(Brush.horizontalGradient(colors = listOf(fadeStartColor, fadeEndColor)))
            )
          }
          Text(
            text = "${snapshot.formattedTok}/99",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontSize = 8.sp),
            color = mutedTimeColor,
          )
        }
      }

      if (showYearDay) {
        Text(
          text = snapshot.formattedMetricYearAndDay,
          style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontSize = 8.sp),
          color = mutedTimeColor,
        )
      }
    }
  }
}

@Composable
private fun MiniDialOnlyPreview(
  snapshot: MetricTimeEngine.MetricSnapshot,
  config: WidgetAppearanceConfig,
  isLight: Boolean,
  alphaFraction: Float,
  bgBase: Color,
) {
  val fadeStartColor = Color(config.fadeRingStartColorArgb)
  val fadeEndColor =
    if (config.fadeRingGradientEnabled) Color(config.fadeRingEndColorArgb) else fadeStartColor
  val tikRingColor = Color(config.tikRingColorArgb)
  val dayFraction = snapshot.dayFraction.coerceIn(0f, 1f)
  val currentFadeColor = lerp(fadeStartColor, fadeEndColor, dayFraction)

  Canvas(modifier = Modifier.size(104.dp).testTag("widget_preview_mini_dial")) {
    val diameter = min(size.width, size.height)
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = diameter * 0.405f
    val tikRadius = diameter * 0.255f
    val outerStroke = diameter * 0.115f
    val tikStroke = diameter * 0.078f

    if (alphaFraction > 0.01f) {
      drawCircle(color = bgBase.copy(alpha = alphaFraction), radius = diameter * 0.485f, center = center)
    }

    val trackColor =
      if (isLight && alphaFraction > 0.45f) Color(0x2C12161C) else fadeStartColor.copy(alpha = 0.25f)
    for (q in 0 until 4) {
      val rad = Math.toRadians(-90.0 + q * 90.0)
      val mr = outerRadius + outerStroke * 0.62f
      drawCircle(
        color = lerp(fadeStartColor, fadeEndColor, q / 4f).copy(alpha = if (q / 4f <= dayFraction) 1f else 0.45f),
        radius = diameter * 0.018f,
        center = Offset(center.x + (mr * cos(rad)).toFloat(), center.y + (mr * sin(rad)).toFloat()),
      )
    }

    val outerTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
    val outerSize = Size(outerRadius * 2f, outerRadius * 2f)
    drawArc(trackColor, 0f, 360f, false, outerTopLeft, outerSize, style = Stroke(outerStroke))
    val fadeSweep = (360f * dayFraction).coerceAtLeast(1.5f)
    if (config.fadeRingGradientEnabled) {
      rotate(-90f, center) {
        drawArc(
          brush = Brush.sweepGradient(0f to fadeStartColor, 0.98f to fadeEndColor, 1f to fadeStartColor, center = center),
          startAngle = 0f,
          sweepAngle = fadeSweep,
          useCenter = false,
          topLeft = outerTopLeft,
          size = outerSize,
          style = Stroke(outerStroke, cap = StrokeCap.Round),
        )
      }
    } else {
      drawArc(fadeStartColor, -90f, fadeSweep, false, outerTopLeft, outerSize, style = Stroke(outerStroke, cap = StrokeCap.Round))
    }

    val fadeHeadRad = Math.toRadians((-90f + fadeSweep).toDouble())
    drawCircle(
      color = currentFadeColor,
      radius = outerStroke * 0.52f,
      center = Offset(center.x + (outerRadius * cos(fadeHeadRad)).toFloat(), center.y + (outerRadius * sin(fadeHeadRad)).toFloat()),
    )

    val tikTrackColor =
      if (isLight && alphaFraction > 0.45f) Color(0x2C12161C) else tikRingColor.copy(alpha = 0.24f)
    val tikTopLeft = Offset(center.x - tikRadius, center.y - tikRadius)
    val tikSize = Size(tikRadius * 2f, tikRadius * 2f)
    for (i in 0 until 10) {
      val startAngle = -90f + (i * 36f) + 2.5f
      drawArc(tikTrackColor, startAngle, 31f, false, tikTopLeft, tikSize, style = Stroke(tikStroke, cap = StrokeCap.Round))
      if (i < snapshot.tikDecadeIndex) {
        drawArc(tikRingColor, startAngle, 31f, false, tikTopLeft, tikSize, style = Stroke(tikStroke, cap = StrokeCap.Round))
      } else if (i == snapshot.tikDecadeIndex) {
        drawArc(tikRingColor, startAngle, (31f * snapshot.tikDecadeProgress).coerceAtLeast(2f), false, tikTopLeft, tikSize, style = Stroke(tikStroke, cap = StrokeCap.Round))
      }
    }

    drawCircle(color = currentFadeColor, radius = diameter * 0.042f, center = center)
  }
}

@Composable
private fun WideDualDigitalPreview(
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  config: WidgetAppearanceConfig,
  isLight: Boolean,
  alphaFraction: Float,
  bgBase: Color,
) {
  val timeColor = Color(config.timeColorArgb)
  val mutedTimeColor = timeColor.copy(alpha = 0.85f)
  val fadeStartColor = Color(config.fadeRingStartColorArgb)
  val fadeEndColor =
    if (config.fadeRingGradientEnabled) Color(config.fadeRingEndColorArgb) else fadeStartColor
  val fontFamily = config.timeFont.toComposeFontFamily()
  val wideScale = wideFontScale(config.timeFont)
  val sizeFraction = timeSizeFraction(config)
  val metricSp = ((18f + sizeFraction * 12f) * wideScale).sp
  val stdSp = ((15f + sizeFraction * 7f) * wideScale).sp

  Surface(
    modifier = Modifier.fillMaxWidth().height(136.dp),
    shape = RoundedCornerShape(22.dp),
    color = if (alphaFraction > 0.01f) bgBase.copy(alpha = alphaFraction) else Color.Transparent,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1.15f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text("METRIC", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = mutedTimeColor)
          Text(
            text = snapshot.formattedMetricTime,
            style =
              MaterialTheme.typography.headlineSmall.copy(
                fontFamily = fontFamily,
                fontWeight = if (config.timeFont.needsFakeBold) FontWeight.Bold else FontWeight.Normal,
                fontSize = metricSp,
                letterSpacing = (metricSp.value * config.timeFont.letterSpacingEm).sp,
              ),
            color = timeColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("widget_preview_metric_time"),
          )
          TikProgressLinePreview(
            progress = snapshot.tikProgress,
            tikColor = Color(config.tikRingColorArgb),
            isLight = isLight,
            alphaFraction = alphaFraction,
            widthDp = 96.dp,
            heightDp = 3.dp,
            modifier = Modifier.padding(top = 2.dp, bottom = 3.dp).testTag("widget_preview_tik_line"),
          )
          Text(
            text = snapshot.formattedMetricYearAndDay,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontSize = 8.sp),
            color = mutedTimeColor,
            maxLines = 1,
          )
        }

        VerticalDivider(
          modifier = Modifier.height(64.dp),
          thickness = 1.dp,
          color = if (isLight && alphaFraction > 0.45f) Color(0x3C12161C) else timeColor.copy(alpha = 0.35f),
        )

        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text("STANDARD", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = mutedTimeColor)
          Text(
            text = snapshot.formatStandardTime(use24Hour = use24Hour, includeSeconds = false),
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = fontFamily,
                fontWeight = if (config.timeFont.needsFakeBold) FontWeight.Bold else FontWeight.Normal,
                fontSize = stdSp,
              ),
            color = timeColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("widget_preview_standard_time"),
          )
          Text(
            text = snapshot.formatStandardDate(),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontSize = 8.sp),
            color = mutedTimeColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(6.dp)
              .clip(RoundedCornerShape(999.dp))
              .background(fadeStartColor.copy(alpha = 0.25f))
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth((snapshot.tok / 99f).coerceIn(0.03f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(colors = listOf(fadeStartColor, fadeEndColor)))
          )
        }
        Text(
          text = "${snapshot.formattedTok}/99",
          style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontSize = 9.sp),
          color = mutedTimeColor,
        )
      }
    }
  }
}

@Composable
private fun DigitalOnlyPillPreview(
  snapshot: MetricTimeEngine.MetricSnapshot,
  config: WidgetAppearanceConfig,
  isLight: Boolean,
  alphaFraction: Float,
  bgBase: Color,
) {
  val timeColor = Color(config.timeColorArgb)
  val fontFamily = config.timeFont.toComposeFontFamily()
  val wideScale = wideFontScale(config.timeFont)
  val sizeFraction = timeSizeFraction(config)
  val metricSp = ((22f + sizeFraction * 18f) * wideScale).sp

  Surface(
    modifier = Modifier.width(204.dp).height(94.dp),
    shape = RoundedCornerShape(22.dp),
    color = if (alphaFraction > 0.01f) bgBase.copy(alpha = alphaFraction) else Color.Transparent,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
    ) {
      Text(
        text = snapshot.formattedMetricTime,
        style =
          MaterialTheme.typography.headlineMedium.copy(
            fontFamily = fontFamily,
            fontWeight = if (config.timeFont.needsFakeBold) FontWeight.Bold else FontWeight.Normal,
            fontSize = metricSp,
            letterSpacing = (metricSp.value * config.timeFont.letterSpacingEm).sp,
          ),
        color = timeColor,
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.testTag("widget_preview_metric_time"),
      )
      Spacer(modifier = Modifier.height(6.dp))
      TikProgressLinePreview(
        progress = snapshot.tikProgress,
        tikColor = Color(config.tikRingColorArgb),
        isLight = isLight,
        alphaFraction = alphaFraction,
        widthDp = 130.dp,
        heightDp = 3.5.dp,
        modifier = Modifier.testTag("widget_preview_tik_line"),
      )
    }
  }
}

@Composable
private fun TikProgressLinePreview(
  progress: Float,
  tikColor: Color,
  isLight: Boolean,
  alphaFraction: Float,
  widthDp: androidx.compose.ui.unit.Dp,
  heightDp: androidx.compose.ui.unit.Dp,
  modifier: Modifier = Modifier,
) {
  val trackColor =
    if (isLight && alphaFraction > 0.45f) Color(0x3012161C) else tikColor.copy(alpha = 0.25f)
  Box(
    modifier =
      modifier
        .width(widthDp)
        .height(heightDp)
        .clip(RoundedCornerShape(999.dp))
        .background(trackColor),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth(progress.coerceIn(0.02f, 1f))
          .fillMaxHeight()
          .clip(RoundedCornerShape(999.dp))
          .background(tikColor),
    )
  }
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

private fun wideFontScale(font: WidgetTimeFont): Float =
  when (font) {
    WidgetTimeFont.PRESS_START_2P -> 0.62f
    WidgetTimeFont.SILKSCREEN -> 0.72f
    WidgetTimeFont.BUNGEE -> 0.78f
    WidgetTimeFont.ORBITRON -> 0.86f
    else -> 1f
  }

private fun clampTextSize(value: TextUnit, min: TextUnit, max: TextUnit): TextUnit =
  when {
    value.value < min.value -> min
    value.value > max.value -> max
    else -> value
  }
