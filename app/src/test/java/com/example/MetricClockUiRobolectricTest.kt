package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.data.WidgetAppearanceConfig
import com.example.metric.MetricTimeEngine
import com.example.ui.screens.ChronometerScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.DeskClockScreen
import com.example.ui.theme.MetricClockTheme
import java.util.Calendar
import java.util.TimeZone
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MetricClockUiRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val sampleSnapshot =
    MetricTimeEngine.fromDateTimeComponents(
      year = 2026,
      monthZeroBased = Calendar.DECEMBER,
      dayOfMonth = 10,
      hour24 = 5,
      minute = 45,
      second = 39,
      millisecond = 0,
      timeZone = TimeZone.getTimeZone("UTC"),
    )

  @Test
  fun chronometerScreen_rendersFadeTikTokAndBottomTokBar() {
    composeTestRule.setContent {
      MetricClockTheme {
        ChronometerScreen(
          snapshot = sampleSnapshot,
          use24Hour = false,
          widgetAppearance = WidgetAppearanceConfig(),
          activeWidgetCount = 0,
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
          onSelectTikColor = {},
          onRequestAddWidget = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hero_clock_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("metric_time_readout").assertTextEquals("24:00:3")
    composeTestRule.onNodeWithTag("round_dial_metric_time").assertTextEquals("24:00:3")
    composeTestRule.onNodeWithTag("standard_time_readout").assertIsDisplayed()
    composeTestRule.onNodeWithTag("standard_date_readout").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hero_tok_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hero_tok_counter").assertTextEquals("34 / 100")
    composeTestRule.onNodeWithTag("breakdown_tok_counter_row").assertExists()
    composeTestRule.onNodeWithTag("metric_time_guide_card").assertExists()
  }

  @Test
  fun deskClockScreen_rendersGiantDigitsAndTokLoadingBar() {
    composeTestRule.setContent {
      MetricClockTheme {
        DeskClockScreen(
          snapshot = sampleSnapshot,
          use24Hour = true,
          onExit = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("desk_clock_giant_digits").assertTextEquals("24:00:3")
    composeTestRule.onNodeWithTag("desk_clock_tok_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("desk_clock_tok_readout").assertTextEquals("34/99")
  }

  @Test
  fun converterScreen_rendersWithoutCrash() {
    composeTestRule.setContent {
      MetricClockTheme {
        ConverterScreen(
          snapshot = sampleSnapshot,
          use24Hour = false,
          onDatePicked = { _, _, _ -> },
          onMetricChanged = { _, _, _ -> },
          onStandardTimeChanged = { _, _, _ -> },
          onJumpToNow = {},
          onJumpToEpoch = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hero_clock_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("converter_pick_date_chip").assertIsDisplayed()
  }
}
