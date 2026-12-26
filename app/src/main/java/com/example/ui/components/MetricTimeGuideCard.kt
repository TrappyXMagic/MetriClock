package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@Composable
fun MetricTimeGuideCard(modifier: Modifier = Modifier) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val tertiaryColor = MaterialTheme.colorScheme.tertiary

  Card(
    modifier = modifier.fillMaxWidth().testTag("metric_time_guide_card"),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Section header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.secondaryContainer,
          modifier = Modifier.size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.guide_card_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.guide_card_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // What Metric Time is
      Text(
        text = stringResource(R.string.guide_intro_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Quick day-anchor benchmarks
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
      ) {
        Text(
          text = stringResource(R.string.guide_benchmarks),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        )
      }

      // Unit scale summary tiles
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GuideUnitBadge(
          title = "FADE",
          range = "00–99",
          length = "14m 24s",
          accent = secondaryColor,
          modifier = Modifier.weight(1f),
        )
        GuideUnitBadge(
          title = "TIK",
          range = "00–99",
          length = "8.64s",
          accent = tertiaryColor,
          modifier = Modifier.weight(1f),
        )
        GuideUnitBadge(
          title = "TOK",
          range = "00–99",
          length = "86.4ms",
          accent = primaryColor,
          modifier = Modifier.weight(1f),
        )
      }

      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

      // How to read the Digital Clock
      GuideSubsectionHeader(
        icon = Icons.Outlined.Schedule,
        title = stringResource(R.string.guide_digital_title),
        tint = primaryColor,
      )

      // Color-coded visual breakdown of FF:TT:K
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.Top,
        ) {
          DigitalFormatSegment(
            digits = "50",
            label = stringResource(R.string.guide_digital_fade_label),
            accent = secondaryColor,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = ":",
            style =
              MaterialTheme.typography.headlineMedium.copy(
                fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
              ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
          )
          DigitalFormatSegment(
            digits = "25",
            label = stringResource(R.string.guide_digital_tik_label),
            accent = tertiaryColor,
            modifier = Modifier.weight(1f),
          )
          Text(
            text = ":",
            style =
              MaterialTheme.typography.headlineMedium.copy(
                fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
              ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp),
          )
          DigitalFormatSegment(
            digits = "7",
            label = stringResource(R.string.guide_digital_tok_label),
            accent = primaryColor,
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text(
        text = stringResource(R.string.guide_digital_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

      // How to read the Round Clock
      GuideSubsectionHeader(
        icon = Icons.Outlined.WatchLater,
        title = stringResource(R.string.guide_round_title),
        tint = secondaryColor,
      )

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        RoundClockLegendRow(
          dotColor = secondaryColor,
          title = stringResource(R.string.guide_round_outer_title),
          description = stringResource(R.string.guide_round_outer_body),
        )
        RoundClockLegendRow(
          dotColor = tertiaryColor,
          title = stringResource(R.string.guide_round_inner_title),
          description = stringResource(R.string.guide_round_inner_body),
        )
        RoundClockLegendRow(
          dotColor = primaryColor,
          title = stringResource(R.string.guide_round_center_title),
          description = stringResource(R.string.guide_round_center_body),
        )
      }
    }
  }
}

@Composable
private fun GuideUnitBadge(
  title: String,
  range: String,
  length: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = accent,
      )
      Text(
        text = range,
        style =
          MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
          ),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = length,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun GuideSubsectionHeader(
  icon: ImageVector,
  title: String,
  tint: Color,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun DigitalFormatSegment(
  digits: String,
  label: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = digits,
      style =
        MaterialTheme.typography.headlineMedium.copy(
          fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
          fontFeatureSettings = "tnum",
          fontWeight = FontWeight.Bold,
        ),
      color = accent,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(lineHeight = 13.sp),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun RoundClockLegendRow(
  dotColor: Color,
  title: String,
  description: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Box(
      modifier =
        Modifier.padding(top = 5.dp)
          .size(10.dp)
          .clip(CircleShape)
          .background(dotColor)
    )
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
