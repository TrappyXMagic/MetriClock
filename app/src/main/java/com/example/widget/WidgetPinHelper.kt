package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.WidgetVariant
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object WidgetPinHelper {

  private val _pinEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
  val pinEvents: SharedFlow<Unit> = _pinEvents.asSharedFlow()

  enum class PinRequestOutcome {
    PROMPT_SHOWN,
    UNSUPPORTED,
  }

  fun notifyPinned(context: Context) {
    _pinEvents.tryEmit(Unit)
  }

  fun isPinSupported(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val manager = AppWidgetManager.getInstance(context)
    return manager.isRequestPinAppWidgetSupported
  }

  fun activeWidgetCount(context: Context): Int =
    MetricClockWidgetProvider.allActiveWidgetCount(context)

  fun activeWidgetCountsByVariant(context: Context): Map<WidgetVariant, Int> {
    val manager = AppWidgetManager.getInstance(context)
    return WidgetVariant.entries.associateWith { variant ->
      val provider = ComponentName(context, MetricClockWidgetProvider.providerClassForVariant(variant))
      manager.getAppWidgetIds(provider).size
    }
  }

  fun requestPinWidget(
    context: Context,
    variant: WidgetVariant = WidgetVariant.STANDARD_3X3,
  ): PinRequestOutcome {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      return PinRequestOutcome.UNSUPPORTED
    }
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) {
      return PinRequestOutcome.UNSUPPORTED
    }

    val providerClass = MetricClockWidgetProvider.providerClassForVariant(variant)
    val provider = ComponentName(context, providerClass)
    val callbackIntent =
      Intent(context, providerClass).apply {
        action = MetricClockWidgetProvider.ACTION_PIN_SUCCESS
      }
    val successCallback =
      PendingIntent.getBroadcast(
        context,
        2001 + variant.ordinal,
        callbackIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val requested = manager.requestPinAppWidget(provider, null, successCallback)
    return if (requested) {
      PinRequestOutcome.PROMPT_SHOWN
    } else {
      PinRequestOutcome.UNSUPPORTED
    }
  }
}
