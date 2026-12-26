package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.StayCurrentLandscape
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MetricClockViewModel
import com.example.ui.screens.ChronometerScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.DeskClockScreen
import com.example.ui.theme.MetricClockTheme
import com.example.widget.MetricClockWidgetProvider
import com.example.widget.WidgetPinHelper
import kotlinx.coroutines.launch

private enum class MetricDestination {
  CHRONOMETER,
  DESK_CLOCK,
  CONVERTER,
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MetricClockTheme {
        MetricClockApp()
      }
    }
  }
}

@Composable
fun MetricClockApp(viewModel: MetricClockViewModel = viewModel()) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val liveSnapshot by viewModel.liveSnapshot.collectAsStateWithLifecycle()
  val use24Hour by viewModel.use24Hour.collectAsStateWithLifecycle()
  val widgetAppearance by viewModel.widgetAppearance.collectAsStateWithLifecycle()
  val selectedWidgetVariant by viewModel.selectedWidgetVariant.collectAsStateWithLifecycle()
  val activeWidgetCount by viewModel.activeWidgetCount.collectAsStateWithLifecycle()
  val activeWidgetCountsByVariant by
    viewModel.activeWidgetCountsByVariant.collectAsStateWithLifecycle()
  val converterSnapshot by viewModel.converterSnapshot.collectAsStateWithLifecycle()

  var currentDestination by rememberSaveable { mutableStateOf(MetricDestination.CHRONOMETER) }
  var showUnsupportedPinDialog by rememberSaveable { mutableStateOf(false) }

  val pinnedMessage = stringResource(R.string.widget_pinned_message)
  val pinRequestedMessage = stringResource(R.string.widget_pin_requested)

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshWidgetStatus()
        MetricClockWidgetProvider.updateAllWidgets(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(Unit) {
    WidgetPinHelper.pinEvents.collect {
      viewModel.refreshWidgetStatus()
      snackbarHostState.showSnackbar(pinnedMessage)
    }
  }

  if (currentDestination != MetricDestination.CHRONOMETER) {
    BackHandler { currentDestination = MetricDestination.CHRONOMETER }
  }

  if (showUnsupportedPinDialog) {
    AlertDialog(
      onDismissRequest = { showUnsupportedPinDialog = false },
      title = { Text(stringResource(R.string.widget_pin_unsupported_title)) },
      text = { Text(stringResource(R.string.widget_pin_unsupported_body)) },
      confirmButton = {
        TextButton(onClick = { showUnsupportedPinDialog = false }) {
          Text(stringResource(R.string.ok))
        }
      },
    )
  }

  val onRequestAddWidget: () -> Unit = {
    when (WidgetPinHelper.requestPinWidget(context, selectedWidgetVariant)) {
      WidgetPinHelper.PinRequestOutcome.PROMPT_SHOWN -> {
        scope.launch { snackbarHostState.showSnackbar(pinRequestedMessage) }
      }
      WidgetPinHelper.PinRequestOutcome.UNSUPPORTED -> {
        showUnsupportedPinDialog = true
      }
    }
  }

  if (currentDestination == MetricDestination.DESK_CLOCK) {
    DeskClockScreen(
      snapshot = liveSnapshot,
      use24Hour = use24Hour,
      onExit = { currentDestination = MetricDestination.CHRONOMETER },
    )
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 840.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavRail) {
          NavigationBar(windowInsets = WindowInsets.navigationBars) {
            NavigationBarItem(
              selected = currentDestination == MetricDestination.CHRONOMETER,
              onClick = { currentDestination = MetricDestination.CHRONOMETER },
              icon = {
                Icon(
                  imageVector =
                    if (currentDestination == MetricDestination.CHRONOMETER) {
                      Icons.Filled.AccessTimeFilled
                    } else {
                      Icons.Outlined.AccessTime
                    },
                  contentDescription = stringResource(R.string.tab_clock),
                )
              },
              label = { Text(stringResource(R.string.tab_clock)) },
              modifier = Modifier.testTag("nav_chronometer"),
            )
            NavigationBarItem(
              selected = false,
              onClick = { currentDestination = MetricDestination.DESK_CLOCK },
              icon = {
                Icon(
                  imageVector = Icons.Outlined.StayCurrentLandscape,
                  contentDescription = stringResource(R.string.tab_desk_clock),
                )
              },
              label = { Text(stringResource(R.string.tab_desk_clock)) },
              modifier = Modifier.testTag("nav_desk_clock"),
            )
            NavigationBarItem(
              selected = currentDestination == MetricDestination.CONVERTER,
              onClick = { currentDestination = MetricDestination.CONVERTER },
              icon = {
                Icon(
                  imageVector =
                    if (currentDestination == MetricDestination.CONVERTER) {
                      Icons.Filled.SwapHoriz
                    } else {
                      Icons.Outlined.SwapHoriz
                    },
                  contentDescription = stringResource(R.string.tab_converter),
                )
              },
              label = { Text(stringResource(R.string.tab_converter)) },
              modifier = Modifier.testTag("nav_converter"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail {
            NavigationRailItem(
              selected = currentDestination == MetricDestination.CHRONOMETER,
              onClick = { currentDestination = MetricDestination.CHRONOMETER },
              icon = {
                Icon(
                  imageVector =
                    if (currentDestination == MetricDestination.CHRONOMETER) {
                      Icons.Filled.AccessTimeFilled
                    } else {
                      Icons.Outlined.AccessTime
                    },
                  contentDescription = stringResource(R.string.tab_clock),
                )
              },
              label = { Text(stringResource(R.string.tab_clock)) },
              modifier = Modifier.testTag("nav_rail_chronometer"),
            )
            NavigationRailItem(
              selected = false,
              onClick = { currentDestination = MetricDestination.DESK_CLOCK },
              icon = {
                Icon(
                  imageVector = Icons.Filled.StayCurrentLandscape,
                  contentDescription = stringResource(R.string.tab_desk_clock),
                )
              },
              label = { Text(stringResource(R.string.tab_desk_clock)) },
              modifier = Modifier.testTag("nav_rail_desk_clock"),
            )
            NavigationRailItem(
              selected = currentDestination == MetricDestination.CONVERTER,
              onClick = { currentDestination = MetricDestination.CONVERTER },
              icon = {
                Icon(
                  imageVector =
                    if (currentDestination == MetricDestination.CONVERTER) {
                      Icons.Filled.SwapHoriz
                    } else {
                      Icons.Outlined.SwapHoriz
                    },
                  contentDescription = stringResource(R.string.tab_converter),
                )
              },
              label = { Text(stringResource(R.string.tab_converter)) },
              modifier = Modifier.testTag("nav_rail_converter"),
            )
          }
        }

        when (currentDestination) {
          MetricDestination.CHRONOMETER -> {
            ChronometerScreen(
              snapshot = liveSnapshot,
              use24Hour = use24Hour,
              widgetAppearance = widgetAppearance,
              selectedWidgetVariant = selectedWidgetVariant,
              activeWidgetCount = activeWidgetCount,
              activeWidgetCountsByVariant = activeWidgetCountsByVariant,
              onToggle24Hour = viewModel::toggle24Hour,
              onOpenDeskClock = { currentDestination = MetricDestination.DESK_CLOCK },
              onSelectWidgetVariant = viewModel::setSelectedWidgetVariant,
              onSelectWidgetBackgroundMode = viewModel::setWidgetBackgroundMode,
              onChangeWidgetOpacity = viewModel::setWidgetOpacityPercent,
              onSelectWidgetFont = viewModel::setWidgetTimeFont,
              onChangeWidgetTimeSize = viewModel::setWidgetTimeSizeSp,
              onSelectWidgetTimeColor = viewModel::setWidgetTimeColor,
              onToggleFadeGradient = viewModel::setWidgetFadeGradientEnabled,
              onSelectFadeStartColor = viewModel::setWidgetFadeStartColor,
              onSelectFadeEndColor = viewModel::setWidgetFadeEndColor,
              onSelectTikColor = viewModel::setWidgetTikColor,
              onRequestAddWidget = onRequestAddWidget,
              modifier = Modifier.weight(1f),
            )
          }
          MetricDestination.CONVERTER -> {
            ConverterScreen(
              snapshot = converterSnapshot,
              use24Hour = use24Hour,
              onDatePicked = viewModel::setConverterDate,
              onMetricChanged = viewModel::setConverterMetricTime,
              onStandardTimeChanged = viewModel::setConverterStandardTime,
              onJumpToNow = viewModel::jumpConverterToNow,
              onJumpToEpoch = viewModel::jumpConverterToEpoch,
              modifier = Modifier.weight(1f),
            )
          }
          MetricDestination.DESK_CLOCK -> Unit
        }
      }
    }
  }
}
