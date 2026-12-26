package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.metric.MetricTimeEngine
import com.example.ui.components.MetricTimeHeroCard
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConverterScreen(
  snapshot: MetricTimeEngine.MetricSnapshot,
  use24Hour: Boolean,
  onDatePicked: (year: Int, monthZeroBased: Int, dayOfMonth: Int) -> Unit,
  onMetricChanged: (fade: Int, tik: Int, tok: Int) -> Unit,
  onStandardTimeChanged: (hour24: Int, minute: Int, second: Int) -> Unit,
  onJumpToNow: () -> Unit,
  onJumpToEpoch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDatePicker by remember { mutableStateOf(false) }

  if (showDatePicker) {
    val initialUtcMillis =
      remember(
        snapshot.standardYear,
        snapshot.standardMonthZeroBased,
        snapshot.standardDayOfMonth,
      ) {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
          clear()
          set(snapshot.standardYear, snapshot.standardMonthZeroBased, snapshot.standardDayOfMonth)
        }.timeInMillis
      }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { utcMillis ->
              val cal =
                Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
              onDatePicked(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH),
              )
            }
            showDatePicker = false
          }
        ) {
          Text(stringResource(R.string.ok))
        }
      },
      dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
    ) {
      DatePicker(state = datePickerState)
    }
  }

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
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Image(
            painter = painterResource(id = R.drawable.ic_metriclock_logo),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Crop,
            modifier =
              Modifier.size(40.dp)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                .testTag("converter_brand_logo"),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.converter_title),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = stringResource(R.string.converter_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        MetricTimeHeroCard(snapshot = snapshot, use24Hour = use24Hour)

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AssistChip(
            onClick = { showDatePicker = true },
            label = { Text(stringResource(R.string.converter_pick_date)) },
            leadingIcon = {
              Icon(
                Icons.Filled.CalendarMonth,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier.testTag("converter_pick_date_chip"),
          )
          AssistChip(
            onClick = onJumpToNow,
            label = { Text(stringResource(R.string.converter_use_now)) },
            leadingIcon = {
              Icon(
                Icons.Filled.Schedule,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier.testTag("converter_now_chip"),
          )
          AssistChip(
            onClick = onJumpToEpoch,
            label = { Text(stringResource(R.string.converter_use_epoch)) },
            leadingIcon = {
              Icon(
                Icons.Filled.History,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
            },
            modifier = Modifier.testTag("converter_epoch_chip"),
          )
        }

        // Metric Steppers (Fade 00-99, Tik 00-99, Tok 00-99)
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = "Adjust Metric Time",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              MetricDigitStepper(
                label = "${stringResource(R.string.unit_fade)} (00–99)",
                valueText = snapshot.formattedFade,
                onIncrement = {
                  onMetricChanged((snapshot.fade + 1) % 100, snapshot.tik, snapshot.tok)
                },
                onDecrement = {
                  onMetricChanged((snapshot.fade + 99) % 100, snapshot.tik, snapshot.tok)
                },
                modifier = Modifier.weight(1f),
              )
              MetricDigitStepper(
                label = "${stringResource(R.string.unit_tik)} (00–99)",
                valueText = snapshot.formattedTik,
                onIncrement = {
                  onMetricChanged(snapshot.fade, (snapshot.tik + 1) % 100, snapshot.tok)
                },
                onDecrement = {
                  onMetricChanged(snapshot.fade, (snapshot.tik + 99) % 100, snapshot.tok)
                },
                modifier = Modifier.weight(1f),
              )
              MetricDigitStepper(
                label = "${stringResource(R.string.unit_tok)} (00–99)",
                valueText = snapshot.formattedTok,
                onIncrement = {
                  onMetricChanged(snapshot.fade, snapshot.tik, (snapshot.tok + 1) % 100)
                },
                onDecrement = {
                  onMetricChanged(snapshot.fade, snapshot.tik, (snapshot.tok + 99) % 100)
                },
                modifier = Modifier.weight(1f),
              )
            }

            StandardSliderRow(
              label = "Fade (00–99)",
              value = snapshot.fade,
              maxValue = 99,
              onValueChange = { f -> onMetricChanged(f, snapshot.tik, snapshot.tok) },
            )

            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

            Text(
              text = "Adjust Standard Time",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )

            StandardSliderRow(
              label = "Hour",
              value = snapshot.standardHour24,
              maxValue = 23,
              onValueChange = { h ->
                onStandardTimeChanged(h, snapshot.standardMinute, snapshot.standardSecond)
              },
            )
            StandardSliderRow(
              label = "Minute",
              value = snapshot.standardMinute,
              maxValue = 59,
              onValueChange = { m ->
                onStandardTimeChanged(snapshot.standardHour24, m, snapshot.standardSecond)
              },
            )
            StandardSliderRow(
              label = "Second",
              value = snapshot.standardSecond,
              maxValue = 59,
              onValueChange = { s ->
                onStandardTimeChanged(snapshot.standardHour24, snapshot.standardMinute, s)
              },
            )
          }
        }

        // Quick Benchmarks Card
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(R.string.converter_presets_title),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            val benchmarks =
              listOf(
                Triple("00:00:0", "Midnight (00:00)", Triple(0, 0, 0)),
                Triple("25:00:0", "Quarter Day (06:00)", Triple(25, 0, 0)),
                Triple("50:00:0", "Solar Noon (12:00)", Triple(50, 0, 0)),
                Triple("75:00:0", "Three-Quarter Day (18:00)", Triple(75, 0, 0)),
                Triple("99:99:9", "Final Tok (23:59:59)", Triple(99, 99, 99)),
              )
            benchmarks.forEach { (metricLabel, stdLabel, values) ->
              Surface(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onMetricChanged(values.first, values.second, values.third) },
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = stdLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = metricLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun MetricDigitStepper(
  label: String,
  valueText: String,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FilledTonalIconButton(
        onClick = onIncrement,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Add, contentDescription = "Increase $label")
      }
      Text(
        text = valueText,
        style =
          MaterialTheme.typography.titleLarge.copy(
            fontFamily = MaterialTheme.typography.displayMedium.fontFamily,
            fontFeatureSettings = "tnum",
          ),
        color = MaterialTheme.colorScheme.primary,
      )
      FilledTonalIconButton(
        onClick = onDecrement,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Remove, contentDescription = "Decrease $label")
      }
    }
  }
}

@Composable
private fun StandardSliderRow(
  label: String,
  value: Int,
  maxValue: Int,
  onValueChange: (Int) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value.toString().padStart(2, '0'),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    Slider(
      value = value.toFloat(),
      onValueChange = { onValueChange(it.roundToInt().coerceIn(0, maxValue)) },
      valueRange = 0f..maxValue.toFloat(),
    )
  }
}
