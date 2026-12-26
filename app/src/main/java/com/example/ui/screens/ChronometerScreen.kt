package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.WidgetAppearanceConfig
import com.example.data.WidgetBackgroundMode
import com.example.data.WidgetTimeFont
import com.example.data.WidgetVariant
import com.example.metric.MetricTimeEngine
import com.example.ui.components.MetricChronometerDial
import com.example.ui.components.MetricTimeGuideCard
import com.example.ui.components.MetricTimeHeroCard
import com.example.ui.components.TokDecimalCounter
import com.example.ui.components.WidgetVariantPreviewSurface
import com.example.ui.components.WidgetVariantSelector
import com.example.ui.theme.ShareTechMonoFontFamily
import com.example.ui.theme.toComposeFontFamily
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val WidgetColorPalette =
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

@Composable
fun ChronometerScreen(
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  widgetAppearance: WidgetAppearanceConfig,
  selectedWidgetVariant: WidgetVariant = WidgetVariant.STANDARD_3X3,
  activeWidgetCount: Int,
  activeWidgetCountsByVariant: Map<WidgetVariant, Int> = emptyMap(),
  onToggle24Hour: () -> Unit,
  onOpenDeskClock: () -> Unit,
  onSelectWidgetVariant: (WidgetVariant) -> Unit = {},
  onSelectWidgetBackgroundMode: (WidgetBackgroundMode) -> Unit,
  onChangeWidgetOpacity: (Int) -> Unit,
  onSelectWidgetFont: (WidgetTimeFont) -> Unit,
  onChangeWidgetTimeSize: (Int) -> Unit,
  onSelectWidgetTimeColor: (Int) -> Unit,
  onToggleFadeGradient: (Boolean) -> Unit,
  onSelectFadeStartColor: (Int) -> Unit,
  onSelectFadeEndColor: (Int) -> Unit,
  onSelectTikColor: (Int) -> Unit,
  onRequestAddWidget: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 840.dp
    val horizontalPadding = if (isExpanded) 28.dp else 16.dp

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = horizontalPadding, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = if (isExpanded) 1080.dp else 600.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        ChronometerTopBar(
          use24Hour = use24Hour,
          onToggle24Hour = onToggle24Hour,
          onOpenDeskClock = onOpenDeskClock,
        )

        // Side-by-side Hero Metric Time + Vertical Minitik Bar + Standard Date/Time
        MetricTimeHeroCard(snapshot = snapshot, use24Hour = use24Hour)

        if (isExpanded) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              DialAndBreakdownCard(snapshot = snapshot)
              MetricTimeGuideCard()
              EpochCounterCard(snapshot = snapshot)
            }
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              HomeScreenWidgetCard(
                snapshot = snapshot,
                use24Hour = use24Hour,
                widgetAppearance = widgetAppearance,
                selectedVariant = selectedWidgetVariant,
                activeWidgetCount = activeWidgetCount,
                countsByVariant = activeWidgetCountsByVariant,
                onSelectVariant = onSelectWidgetVariant,
                onSelectBackgroundMode = onSelectWidgetBackgroundMode,
                onChangeOpacity = onChangeWidgetOpacity,
                onSelectFont = onSelectWidgetFont,
                onChangeTimeSize = onChangeWidgetTimeSize,
                onSelectTimeColor = onSelectWidgetTimeColor,
                onToggleFadeGradient = onToggleFadeGradient,
                onSelectFadeStartColor = onSelectFadeStartColor,
                onSelectFadeEndColor = onSelectFadeEndColor,
                onSelectTikColor = onSelectTikColor,
                onRequestAddWidget = onRequestAddWidget,
              )
            }
          }
        } else {
          DialAndBreakdownCard(snapshot = snapshot)
          MetricTimeGuideCard()
          EpochCounterCard(snapshot = snapshot)
          HomeScreenWidgetCard(
            snapshot = snapshot,
            use24Hour = use24Hour,
            widgetAppearance = widgetAppearance,
            selectedVariant = selectedWidgetVariant,
            activeWidgetCount = activeWidgetCount,
            countsByVariant = activeWidgetCountsByVariant,
            onSelectVariant = onSelectWidgetVariant,
            onSelectBackgroundMode = onSelectWidgetBackgroundMode,
            onChangeOpacity = onChangeWidgetOpacity,
            onSelectFont = onSelectWidgetFont,
            onChangeTimeSize = onChangeWidgetTimeSize,
            onSelectTimeColor = onSelectWidgetTimeColor,
            onToggleFadeGradient = onToggleFadeGradient,
            onSelectFadeStartColor = onSelectFadeStartColor,
            onSelectFadeEndColor = onSelectFadeEndColor,
            onSelectTikColor = onSelectTikColor,
            onRequestAddWidget = onRequestAddWidget,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun ChronometerTopBar(
  use24Hour: Boolean,
  onToggle24Hour: () -> Unit,
  onOpenDeskClock: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Image(
        painter = painterResource(id = R.drawable.ic_metriclock_logo),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(44.dp)
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
            .testTag("app_brand_logo"),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.epoch_badge),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(
        onClick = onOpenDeskClock,
        shape = RoundedCornerShape(999.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("open_desk_clock_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.StayCurrentLandscape,
          contentDescription = stringResource(R.string.tab_desk_clock),
          modifier = Modifier.size(16.dp),
          tint = MaterialTheme.colorScheme.secondary,
        )
      }

      OutlinedButton(
        onClick = onToggle24Hour,
        shape = RoundedCornerShape(999.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_24h_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Schedule,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
          tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(if (use24Hour) R.string.toggle_24h else R.string.toggle_12h),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun DialAndBreakdownCard(snapshot: MetricTimeEngine.MetricSnapshot) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      MetricChronometerDial(
        snapshot = snapshot,
        modifier = Modifier.size(236.dp),
      )

      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        MetricUnitProgressRow(
          label = stringResource(R.string.unit_fade),
          valueText = snapshot.formattedFade,
          duration = stringResource(R.string.unit_fade_desc),
          progress = snapshot.fadeProgress,
          accent = MaterialTheme.colorScheme.secondary,
        )
        MetricUnitProgressRow(
          label = stringResource(R.string.unit_tik),
          valueText = snapshot.formattedTik,
          duration = stringResource(R.string.unit_tik_desc),
          progress = snapshot.tikProgress,
          accent = MaterialTheme.colorScheme.tertiary,
        )
        MetricTokCounterRow(
          label = stringResource(R.string.unit_tok),
          duration = stringResource(R.string.unit_tok_desc),
          tok = snapshot.tok,
          accent = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun MetricTokCounterRow(
  label: String,
  duration: String,
  tok: Int,
  accent: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth().testTag("breakdown_tok_counter_row"),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = duration,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    TokDecimalCounter(
      tok = tok,
      tensSize = 20.sp,
      onesSize = 13.sp,
      accentColor = accent,
      mutedColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun MetricUnitProgressRow(
  label: String,
  valueText: String,
  duration: String,
  progress: Float,
  accent: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = duration,
          style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = valueText,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = accent,
      )
    }
    LinearProgressIndicator(
      progress = { progress.coerceIn(0f, 1f) },
      modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)),
      color = accent,
      trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
  }
}

@Composable
private fun EpochCounterCard(snapshot: MetricTimeEngine.MetricSnapshot) {
  val numberFormat = NumberFormat.getIntegerInstance(Locale.getDefault())
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column {
        Text(
          text = stringResource(R.string.epoch_counter_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.epoch_counter_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        EpochStatTile(
          label = "METRIC YEAR",
          value = if (snapshot.isBeforeEpoch) "Pre-1" else "Year ${snapshot.metricYear}",
          modifier = Modifier.weight(1f),
        )
        EpochStatTile(
          label = "DAYS ELAPSED",
          value = numberFormat.format(snapshot.daysSinceEpoch),
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        EpochStatTile(
          label = "TOTAL FADES",
          value = numberFormat.format(snapshot.totalFadesSinceEpoch),
          modifier = Modifier.weight(1f),
        )
        EpochStatTile(
          label = "TOTAL TOKS",
          value = numberFormat.format(snapshot.totalToksSinceEpoch),
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun EpochStatTile(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
            fontFeatureSettings = "tnum",
            fontWeight = FontWeight.Bold,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeScreenWidgetCard(
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  widgetAppearance: WidgetAppearanceConfig,
  selectedVariant: WidgetVariant,
  activeWidgetCount: Int,
  countsByVariant: Map<WidgetVariant, Int>,
  onSelectVariant: (WidgetVariant) -> Unit,
  onSelectBackgroundMode: (WidgetBackgroundMode) -> Unit,
  onChangeOpacity: (Int) -> Unit,
  onSelectFont: (WidgetTimeFont) -> Unit,
  onChangeTimeSize: (Int) -> Unit,
  onSelectTimeColor: (Int) -> Unit,
  onToggleFadeGradient: (Boolean) -> Unit,
  onSelectFadeStartColor: (Int) -> Unit,
  onSelectFadeEndColor: (Int) -> Unit,
  onSelectTikColor: (Int) -> Unit,
  onRequestAddWidget: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag("widget_section_card"),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column {
        Text(
          text = stringResource(R.string.widget_card_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.widget_card_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      // Widget size & style selector (3x3, 2x4, 2x2, 1x1, 1x2)
      WidgetVariantSelector(
        selectedVariant = selectedVariant,
        countsByVariant = countsByVariant,
        onSelectVariant = onSelectVariant,
      )

      // Live Preview reflecting the selected variant + appearance settings
      WidgetVariantPreviewSurface(
        variant = selectedVariant,
        snapshot = snapshot,
        use24Hour = use24Hour,
        config = widgetAppearance,
      )

      // Background Mode Chips
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "BACKGROUND",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          WidgetBackgroundMode.entries.forEach { mode ->
            val icon =
              when (mode) {
                WidgetBackgroundMode.DARK -> Icons.Outlined.DarkMode
                WidgetBackgroundMode.LIGHT -> Icons.Outlined.LightMode
                WidgetBackgroundMode.TRANSPARENT -> Icons.Outlined.Visibility
              }
            FilterChip(
              selected = widgetAppearance.backgroundMode == mode,
              onClick = { onSelectBackgroundMode(mode) },
              label = { Text(mode.label) },
              leadingIcon = {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
              },
              modifier = Modifier.testTag("widget_bg_${mode.id}_chip"),
            )
          }
        }
      }

      // Opacity Slider (0% = completely transparent, 100% = solid)
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "BACKGROUND OPACITY",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${widgetAppearance.backgroundOpacityPercent}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Slider(
          value = widgetAppearance.backgroundOpacityPercent.toFloat(),
          onValueChange = { onChangeOpacity(it.roundToInt()) },
          valueRange = 0f..100f,
          modifier = Modifier.testTag("widget_opacity_slider"),
        )
      }

      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

      // Font Selector Dropdown (14 options including 10 block-letter fonts)
      TimeFontDropdownPicker(
        selectedFont = widgetAppearance.timeFont,
        sampleTime = snapshot.formattedMetricTime,
        onSelectFont = onSelectFont,
      )

      // Time Size Slider
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "TIME SIZE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "${widgetAppearance.timeSizeSp}sp",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Slider(
          value =
            widgetAppearance.timeSizeSp
              .toFloat()
              .coerceIn(
                WidgetAppearanceConfig.MIN_TIME_SIZE_SP.toFloat(),
                WidgetAppearanceConfig.MAX_TIME_SIZE_SP.toFloat(),
              ),
          onValueChange = { onChangeTimeSize(it.roundToInt()) },
          valueRange =
            WidgetAppearanceConfig.MIN_TIME_SIZE_SP.toFloat()..
              WidgetAppearanceConfig.MAX_TIME_SIZE_SP.toFloat(),
          modifier = Modifier.testTag("widget_size_slider"),
        )
      }

      // Time Font Color Swatches
      ColorSwatchPickerSection(
        title = "TIME FONT COLOR",
        selectedColorArgb = widgetAppearance.timeColorArgb,
        tagPrefix = "widget_color",
        onSelectColor = onSelectTimeColor,
      )

      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

      // Fade Ring Color (Solid or 2-Color Gradient)
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = "FADE RING COLOR",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = !widgetAppearance.fadeRingGradientEnabled,
            onClick = { onToggleFadeGradient(false) },
            label = { Text("Solid") },
            modifier = Modifier.testTag("widget_fade_solid_chip"),
          )
          FilterChip(
            selected = widgetAppearance.fadeRingGradientEnabled,
            onClick = { onToggleFadeGradient(true) },
            label = { Text("Gradient") },
            modifier = Modifier.testTag("widget_fade_gradient_chip"),
          )
        }

        if (widgetAppearance.fadeRingGradientEnabled) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                  Brush.horizontalGradient(
                    colors =
                      listOf(
                        Color(widgetAppearance.fadeRingStartColorArgb),
                        Color(widgetAppearance.fadeRingEndColorArgb),
                      )
                  )
                )
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(999.dp))
                .testTag("widget_fade_gradient_preview"),
          )
          ColorSwatchPickerSection(
            title = "GRADIENT START COLOR",
            selectedColorArgb = widgetAppearance.fadeRingStartColorArgb,
            tagPrefix = "widget_fade_start",
            onSelectColor = onSelectFadeStartColor,
          )
          ColorSwatchPickerSection(
            title = "GRADIENT END COLOR",
            selectedColorArgb = widgetAppearance.fadeRingEndColorArgb,
            tagPrefix = "widget_fade_end",
            onSelectColor = onSelectFadeEndColor,
          )
        } else {
          ColorSwatchPickerSection(
            title = "RING COLOR",
            selectedColorArgb = widgetAppearance.fadeRingStartColorArgb,
            tagPrefix = "widget_fade_solid",
            onSelectColor = onSelectFadeStartColor,
          )
        }
      }

      HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

      // Independent Tiks Ring Color (inner 10 segments)
      ColorSwatchPickerSection(
        title = "TIKS RING COLOR",
        selectedColorArgb = widgetAppearance.tikRingColorArgb,
        tagPrefix = "widget_tik_color",
        onSelectColor = onSelectTikColor,
      )

      Button(
        onClick = onRequestAddWidget,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier =
          Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("add_widget_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.AddToHomeScreen,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.add_widget_variant_button, selectedVariant.sizeBadge),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      if (activeWidgetCount > 0) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text =
              if (activeWidgetCount == 1) {
                "1 Metric Clock widget active on your home screen"
              } else {
                "$activeWidgetCount Metric Clock widgets active on your home screen"
              },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatchPickerSection(
  title: String,
  selectedColorArgb: Int,
  tagPrefix: String,
  onSelectColor: (Int) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      WidgetColorPalette.forEach { (argb, name) ->
        val swatchColor = Color(argb)
        val isSelected = selectedColorArgb == argb
        val borderColor =
          when {
            isSelected -> MaterialTheme.colorScheme.primary
            swatchColor.luminance() < 0.08f -> MaterialTheme.colorScheme.outline
            else -> MaterialTheme.colorScheme.outlineVariant
          }
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .clickable { onSelectColor(argb) }
              .testTag("${tagPrefix}_${name.lowercase()}"),
          contentAlignment = Alignment.Center,
        ) {
          Box(
            modifier =
              Modifier.size(32.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .border(
                  width = if (isSelected) 2.5.dp else 1.dp,
                  color = borderColor,
                  shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
          ) {
            if (isSelected) {
              Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "$name selected",
                tint = if (swatchColor.luminance() > 0.5f) Color.Black else Color.White,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeFontDropdownPicker(
  selectedFont: WidgetTimeFont,
  sampleTime: String,
  onSelectFont: (WidgetTimeFont) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "TIME FONT",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "${WidgetTimeFont.entries.size} styles",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
      )
    }

    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = { expanded = !expanded },
      modifier = Modifier.fillMaxWidth(),
    ) {
      OutlinedTextField(
        value = "${selectedFont.label}  ·  ${selectedFont.styleHint}",
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        shape = RoundedCornerShape(14.dp),
        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
        modifier =
          Modifier.fillMaxWidth()
            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            .testTag("widget_font_dropdown"),
      )

      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
      ) {
        WidgetTimeFont.entries.forEach { font ->
          val isSelected = font == selectedFont
          val sampleScale =
            when (font) {
              WidgetTimeFont.PRESS_START_2P -> 0.65f
              WidgetTimeFont.SILKSCREEN -> 0.78f
              WidgetTimeFont.BUNGEE -> 0.85f
              else -> 1f
            }
          DropdownMenuItem(
            text = {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = font.label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color =
                      if (isSelected) {
                        MaterialTheme.colorScheme.primary
                      } else {
                        MaterialTheme.colorScheme.onSurface
                      },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = font.styleHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = sampleTime,
                  style =
                    MaterialTheme.typography.titleMedium.copy(
                      fontFamily = font.toComposeFontFamily(),
                      fontWeight = if (font.needsFakeBold) FontWeight.Bold else FontWeight.Normal,
                      fontSize = (18f * sampleScale).sp,
                      letterSpacing = (18f * sampleScale * font.letterSpacingEm).sp,
                    ),
                  color =
                    if (isSelected) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                  maxLines = 1,
                  softWrap = false,
                )
              }
            },
            leadingIcon = {
              if (isSelected) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = "Selected",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              } else {
                Spacer(modifier = Modifier.size(18.dp))
              }
            },
            onClick = {
              onSelectFont(font)
              expanded = false
            },
            modifier = Modifier.testTag("widget_font_option_${font.id}"),
          )
        }
      }
    }
  }
}
