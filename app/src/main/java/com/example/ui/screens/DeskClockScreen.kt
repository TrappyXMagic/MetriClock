package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.metric.MetricTimeEngine
import com.example.ui.theme.CarbonBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SteelMutedText

private enum class DigitalDisplayStyle(val label: String) {
  DIGITAL("LED"),
  TECHNO("TECH"),
}

@Composable
fun DeskClockScreen(
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val view = LocalView.current
  var landscapeLock by rememberSaveable { mutableStateOf(true) }
  var digitalStyle by rememberSaveable { mutableStateOf(DigitalDisplayStyle.DIGITAL) }

  DisposableEffect(landscapeLock, view) {
    val activity = context.findActivity()
    val previousOrientation =
      activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    if (landscapeLock) {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    } else {
      activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }
    view.keepScreenOn = true

    onDispose {
      activity?.requestedOrientation = previousOrientation
      view.keepScreenOn = false
    }
  }

  val primaryAccent = MaterialTheme.colorScheme.primary
  val secondaryAccent = MaterialTheme.colorScheme.secondary
  val displayTextColor = Color(0xFFF4F6F8)

  val clockFontFamily =
    when (digitalStyle) {
      DigitalDisplayStyle.DIGITAL -> ShareTechMonoFontFamily
      DigitalDisplayStyle.TECHNO -> OrbitronFontFamily
    }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.radialGradient(
            colors = listOf(SlateSurface, CarbonBackground),
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 24.dp, vertical = 14.dp)
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top minimal instrument bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedButton(
            onClick = onExit,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, DarkOutline),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("desk_clock_exit_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.desk_clock_exit),
              tint = displayTextColor,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.desk_clock_exit),
              style = MaterialTheme.typography.labelMedium,
              color = displayTextColor,
            )
          }

          Surface(
            shape = RoundedCornerShape(999.dp),
            color = primaryAccent.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, primaryAccent.copy(alpha = 0.4f)),
          ) {
            Text(
              text = snapshot.formattedMetricYearAndDay,
              style = MaterialTheme.typography.labelSmall,
              color = primaryAccent,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedButton(
            onClick = {
              digitalStyle =
                if (digitalStyle == DigitalDisplayStyle.DIGITAL) {
                  DigitalDisplayStyle.TECHNO
                } else {
                  DigitalDisplayStyle.DIGITAL
                }
            },
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, DarkOutline),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("desk_clock_font_button"),
          ) {
            Text(
              text = digitalStyle.label,
              style = MaterialTheme.typography.labelMedium,
              color = secondaryAccent,
            )
          }

          OutlinedButton(
            onClick = { landscapeLock = !landscapeLock },
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, if (landscapeLock) primaryAccent else DarkOutline),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("desk_clock_rotate_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.ScreenRotation,
              contentDescription = stringResource(R.string.desk_clock_rotate_toggle),
              tint = if (landscapeLock) primaryAccent else SteelMutedText,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }

      // Main Giant Digital Clock (FF:TT:K) + Bottom Horizontal Toks (0-99) Loading Bar
      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
      ) {
        val digitFontSize = (maxWidth.value * 0.155f).coerceIn(48f, 144f).sp

        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text =
                buildAnnotatedString {
                  withStyle(SpanStyle(color = displayTextColor)) {
                    append("${snapshot.formattedFade}:${snapshot.formattedTik}:")
                  }
                  withStyle(SpanStyle(color = primaryAccent)) { append(snapshot.formattedTokDigit) }
                },
              style =
                TextStyle(
                  fontFamily = clockFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = digitFontSize,
                  lineHeight = digitFontSize * 1.08f,
                  letterSpacing = 2.sp,
                  fontFeatureSettings = "tnum",
                ),
              maxLines = 1,
              softWrap = false,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("desk_clock_giant_digits"),
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = "FADE (00-99)  :  TIK (00-99)  :  TOK (0-9)",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp),
            color = SteelMutedText,
          )

          Spacer(modifier = Modifier.height(18.dp))

          // Bottom Horizontal Toks (0-99) Loading Bar
          Row(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(0.86f).testTag("desk_clock_tok_bar"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "TOKS",
              style = MaterialTheme.typography.labelSmall,
              color = SteelMutedText,
            )
            Box(
              modifier =
                Modifier.weight(1f)
                  .height(12.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(Color(0x26FF2424))
                  .border(1.dp, Color(0x55FF2424), RoundedCornerShape(999.dp))
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth((snapshot.tok / 99f).coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                      Brush.horizontalGradient(
                        colors = listOf(Color(0xFFD91414), primaryAccent, Color(0xFFFF7A70)),
                      )
                    )
              )
            }
            Text(
              text = "${snapshot.formattedTok}/99",
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontFeatureSettings = "tnum",
                  fontWeight = FontWeight.Bold,
                ),
              color = primaryAccent,
              modifier = Modifier.testTag("desk_clock_tok_readout"),
            )
          }
        }
      }

      // Bottom standard time & epoch footer
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            "${snapshot.formatStandardDate()}  ·  ${snapshot.formatStandardTime(use24Hour = use24Hour, includeSeconds = true)}",
          style =
            MaterialTheme.typography.titleMedium.copy(
              fontFamily = JetBrainsMonoFontFamily,
              fontFeatureSettings = "tnum",
            ),
          color = SteelMutedText,
        )
        Text(
          text =
            if (snapshot.isBeforeEpoch) "PRE-EPOCH" else "EPOCH DAY #${snapshot.epochDayNumber}",
          style = MaterialTheme.typography.labelMedium,
          color = secondaryAccent,
        )
      }
    }
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
