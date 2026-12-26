package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.metric.MetricTimeEngine
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun MetricTimeHeroCard(
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  modifier: Modifier = Modifier,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val onSurface = MaterialTheme.colorScheme.onSurface
  val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

  Card(
    modifier = modifier.fillMaxWidth().testTag("hero_clock_card"),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
        ) {
          Text(
            text = snapshot.formattedMetricYearAndDay,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier =
              Modifier.padding(horizontal = 10.dp, vertical = 5.dp).testTag("metric_year_day_text"),
          )
        }

        Text(
          text =
            if (snapshot.isBeforeEpoch) {
              "PRE-EPOCH"
            } else {
              "EPOCH DAY #${snapshot.epochDayNumber}"
            },
          style = MaterialTheme.typography.labelMedium,
          color = secondaryColor,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Left: Metric time formatted as Fade(00-99):Tik(00-99):Tok(0-9)
        var digitBoxWidthPx by remember { mutableIntStateOf(0) }
        val density = LocalDensity.current
        val digitBoxWidthDp = with(density) { digitBoxWidthPx.toDp() }
        val metricFontSize = if (digitBoxWidthPx > 0 && digitBoxWidthDp < 180.dp) 27.sp else 32.sp

        Column(
          modifier =
            Modifier.weight(1.25f).padding(end = 10.dp).onSizeChanged { size ->
              if (digitBoxWidthPx != size.width) {
                digitBoxWidthPx = size.width
              }
            }
        ) {
          Text(
            text = stringResource(R.string.metric_time_label),
            style = MaterialTheme.typography.labelSmall,
            color = onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              buildAnnotatedString {
                withStyle(SpanStyle(color = onSurface)) {
                  append("${snapshot.formattedFade}:${snapshot.formattedTik}:")
                }
                withStyle(SpanStyle(color = primaryColor)) { append(snapshot.formattedTokDigit) }
              },
            style =
              MaterialTheme.typography.displayMedium.copy(
                fontSize = metricFontSize,
                lineHeight = metricFontSize * 1.1f,
              ),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("metric_time_readout"),
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "FADE : TIK : TOK",
            style = MaterialTheme.typography.labelSmall,
            color = primaryColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        VerticalDivider(
          modifier = Modifier.height(74.dp),
          thickness = 1.dp,
          color = MaterialTheme.colorScheme.outlineVariant,
        )

        // Right: Current Standard Date and Time beside it
        Column(
          modifier = Modifier.weight(1f).padding(start = 12.dp),
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = stringResource(R.string.standard_time_label),
            style = MaterialTheme.typography.labelSmall,
            color = onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = snapshot.formatStandardTime(use24Hour = use24Hour, includeSeconds = true),
            style =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
                fontFeatureSettings = "tnum",
              ),
            color = onSurface,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("standard_time_readout"),
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = snapshot.formatStandardDate(),
            style = MaterialTheme.typography.bodyMedium,
            color = onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("standard_date_readout"),
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(10.dp))

      // Calm Toks (0–100) counter with tens digit larger & bolder than ones digit
      Row(
        modifier = Modifier.fillMaxWidth().testTag("hero_tok_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "TOKS (0–100)",
          style = MaterialTheme.typography.labelSmall,
          color = onSurfaceVariant,
        )
        TokDecimalCounter(
          tok = snapshot.tok,
          tensSize = 24.sp,
          onesSize = 15.sp,
          accentColor = primaryColor,
          mutedColor = onSurfaceVariant,
          modifier = Modifier.testTag("hero_tok_counter"),
        )
      }
    }
  }
}

@Composable
fun TokDecimalCounter(
  tok: Int,
  tensSize: androidx.compose.ui.unit.TextUnit,
  onesSize: androidx.compose.ui.unit.TextUnit,
  accentColor: androidx.compose.ui.graphics.Color,
  mutedColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  val clampedTok = tok.coerceIn(0, 99)
  val tensDigit = clampedTok / 10
  val onesDigit = clampedTok % 10
  val displayFamily = MaterialTheme.typography.displayMedium.fontFamily

  Text(
    text =
      buildAnnotatedString {
        withStyle(
          SpanStyle(
            fontFamily = displayFamily,
            fontSize = tensSize,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            fontFeatureSettings = "tnum",
          )
        ) {
          append(tensDigit.toString())
        }
        withStyle(
          SpanStyle(
            fontFamily = displayFamily,
            fontSize = onesSize,
            fontWeight = FontWeight.Normal,
            color = accentColor.copy(alpha = 0.78f),
            fontFeatureSettings = "tnum",
          )
        ) {
          append(onesDigit.toString())
        }
        withStyle(
          SpanStyle(
            fontFamily = displayFamily,
            fontSize = onesSize * 0.8f,
            fontWeight = FontWeight.Medium,
            color = mutedColor,
            fontFeatureSettings = "tnum",
          )
        ) {
          append(" / 100")
        }
      },
    maxLines = 1,
    softWrap = false,
    modifier = modifier,
  )
}

@Composable
fun MetricChronometerDial(
  snapshot: MetricTimeEngine.MetricSnapshot,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val tertiary = MaterialTheme.colorScheme.tertiary
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val outlineColor = MaterialTheme.colorScheme.outlineVariant
  val onSurface = MaterialTheme.colorScheme.onSurface
  val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
  val displayFamily = MaterialTheme.typography.displayMedium.fontFamily
  val textMeasurer = rememberTextMeasurer()

  val currentFadeDecade = (snapshot.fade / 10) * 10

  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val diameter = min(size.width, size.height)
      val center = Offset(size.width / 2f, size.height / 2f)

      val labelRadius = diameter * 0.455f
      val outerRadius = diameter * 0.365f
      val tikRadius = diameter * 0.285f

      val outerStroke = diameter * 0.044f
      val tikStroke = diameter * 0.028f

      // 100 Fade indicators around the circle (00-99) + decade numerals (00, 10, ..., 90)
      for (i in 0 until 100) {
        val angleRad = Math.toRadians((-90.0 + i * 3.6))
        val isMajor = i % 10 == 0
        val isHalf = i % 5 == 0
        val tickInner =
          outerRadius + outerStroke * 0.65f
        val tickOuter =
          tickInner +
            when {
              isMajor -> diameter * 0.032f
              isHalf -> diameter * 0.022f
              else -> diameter * 0.013f
            }
        val tickColor =
          when {
            i == snapshot.fade -> primary
            i < snapshot.fade && isMajor -> secondary
            i < snapshot.fade -> secondary.copy(alpha = 0.55f)
            isMajor -> onSurfaceVariant.copy(alpha = 0.85f)
            else -> outlineColor.copy(alpha = 0.7f)
          }

        drawLine(
          color = tickColor,
          start =
            Offset(
              center.x + (tickInner * cos(angleRad)).toFloat(),
              center.y + (tickInner * sin(angleRad)).toFloat(),
            ),
          end =
            Offset(
              center.x + (tickOuter * cos(angleRad)).toFloat(),
              center.y + (tickOuter * sin(angleRad)).toFloat(),
            ),
          strokeWidth = if (isMajor) 2.4f else if (isHalf) 1.6f else 1.0f,
          cap = StrokeCap.Round,
        )

        if (isMajor) {
          val label = i.toString().padStart(2, '0')
          val isCurrentDecade = i == currentFadeDecade
          val labelStyle =
            TextStyle(
              fontFamily = displayFamily,
              fontSize = (diameter * 0.045f).toSp().coerceIn(9.sp, 13.sp),
              fontWeight = if (isCurrentDecade) FontWeight.Bold else FontWeight.Medium,
              color = if (isCurrentDecade) primary else onSurfaceVariant,
            )
          val measured = textMeasurer.measure(text = label, style = labelStyle)
          val lx = center.x + (labelRadius * cos(angleRad)).toFloat() - measured.size.width / 2f
          val ly = center.y + (labelRadius * sin(angleRad)).toFloat() - measured.size.height / 2f
          drawText(textLayoutResult = measured, topLeft = Offset(lx, ly))
        }
      }

      // #1: Outermost ring = Fades (00-99). Fills the full circle at midnight.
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
      val fadeSweep = (360f * snapshot.dayFraction).coerceAtLeast(1.5f)
      drawArc(
        color = secondary,
        startAngle = -90f,
        sweepAngle = fadeSweep,
        useCenter = false,
        topLeft = outerTopLeft,
        size = outerSize,
        style = Stroke(width = outerStroke, cap = StrokeCap.Round),
      )

      // Glowing Fade position indicator dot on the outer ring (0-100)
      val fadeHeadRad = Math.toRadians((-90f + fadeSweep).toDouble())
      val fadeDotCenter =
        Offset(
          center.x + (outerRadius * cos(fadeHeadRad)).toFloat(),
          center.y + (outerRadius * sin(fadeHeadRad)).toFloat(),
        )
      drawCircle(color = primary.copy(alpha = 0.28f), radius = outerStroke * 1.15f, center = fadeDotCenter)
      drawCircle(color = primary, radius = outerStroke * 0.62f, center = fadeDotCenter)

      // #2: Inner segmented ring = Tiks (00-99 per Fade, grouped in 10 decades)
      for (i in 0 until 10) {
        val startAngle = -90f + (i * 36f) + 2.5f
        val sweep = 31f
        val topLeft = Offset(center.x - tikRadius, center.y - tikRadius)
        val arcSize = Size(tikRadius * 2f, tikRadius * 2f)

        drawArc(
          color = trackColor,
          startAngle = startAngle,
          sweepAngle = sweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = tikStroke, cap = StrokeCap.Round),
        )

        when {
          i < snapshot.tikDecadeIndex -> {
            drawArc(
              color = primary.copy(alpha = 0.85f),
              startAngle = startAngle,
              sweepAngle = sweep,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = tikStroke, cap = StrokeCap.Round),
            )
          }
          i == snapshot.tikDecadeIndex -> {
            drawArc(
              color = tertiary,
              startAngle = startAngle,
              sweepAngle = (sweep * snapshot.tikDecadeProgress).coerceAtLeast(2f),
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = tikStroke, cap = StrokeCap.Round),
            )
          }
        }
      }
    }

    // Center: Numerical view of metric time (FF:TT:K)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text =
          buildAnnotatedString {
            withStyle(SpanStyle(color = onSurface)) {
              append("${snapshot.formattedFade}:${snapshot.formattedTik}:")
            }
            withStyle(SpanStyle(color = primary)) { append(snapshot.formattedTokDigit) }
          },
        style =
          MaterialTheme.typography.headlineSmall.copy(
            fontFamily = displayFamily,
            fontFeatureSettings = "tnum",
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
          ),
        maxLines = 1,
        softWrap = false,
        modifier = Modifier.testTag("round_dial_metric_time"),
      )
      Text(
        text = "FADE ${snapshot.formattedFade}/99",
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
        color = onSurfaceVariant,
      )
    }
  }
}

private fun androidx.compose.ui.unit.TextUnit.coerceIn(
  min: androidx.compose.ui.unit.TextUnit,
  max: androidx.compose.ui.unit.TextUnit,
): androidx.compose.ui.unit.TextUnit =
  when {
    this.value < min.value -> min
    this.value > max.value -> max
    else -> this
  }
