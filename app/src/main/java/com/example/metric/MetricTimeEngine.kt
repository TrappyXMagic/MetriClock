package com.example.metric

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Pure metric decimal time & calendar calculator.
 *
 * - 24 hours (86,400,000 ms) is divided into:
 *   - 100 Fades (00–99): 864,000 ms each (14m 24s)
 *   - 100 Tiks per Fade (00–99): 8,640 ms each (8.64s)
 *   - 100 Toks per Tik (00–99): 86.4 ms each (0.0864s)
 * - Epoch: January 1st, 2025 marks the beginning of Year 1 in metric time.
 */
object MetricTimeEngine {

  const val MILLIS_PER_DAY: Long = 86_400_000L
  const val MILLIS_PER_FADE: Long = 864_000L
  const val MILLIS_PER_TIK: Long = 8_640L
  private const val TENTHS_OF_MILLIS_PER_TOK: Long = 864L
  private const val TOKS_PER_DAY: Long = 1_000_000L
  private const val TIKS_PER_DAY: Long = 10_000L
  private const val FADES_PER_DAY: Long = 100L

  const val EPOCH_YEAR: Int = 2025
  const val EPOCH_MONTH_ZERO_BASED: Int = Calendar.JANUARY
  const val EPOCH_DAY_OF_MONTH: Int = 1

  private val EPOCH_UTC_DAY: Long =
    utcEpochDay(EPOCH_YEAR, EPOCH_MONTH_ZERO_BASED, EPOCH_DAY_OF_MONTH)

  data class MetricSnapshot(
    val fade: Int,
    val tik: Int,
    val tok: Int,
    val fadeProgress: Float,
    val tikProgress: Float,
    val tokProgress: Float,
    val dayFraction: Float,
    val metricYear: Int,
    val dayOfYear: Int,
    val daysSinceEpoch: Long,
    val epochDayNumber: Long,
    val totalFadesSinceEpoch: Long,
    val totalTiksSinceEpoch: Long,
    val totalToksSinceEpoch: Long,
    val isBeforeEpoch: Boolean,
    val standardYear: Int,
    val standardMonthZeroBased: Int,
    val standardDayOfMonth: Int,
    val standardHour24: Int,
    val standardMinute: Int,
    val standardSecond: Int,
    val standardMillis: Int,
    val epochMillis: Long,
    val millisUntilNextTok: Long,
  ) {
    val formattedFade: String
      get() = fade.toString().padStart(2, '0')

    val formattedTik: String
      get() = tik.toString().padStart(2, '0')

    val formattedTok: String
      get() = tok.toString().padStart(2, '0')

    /** Single-digit tens increment (0–9) of the 00–99 toks within the current tik. */
    val tokDigit: Int
      get() = (tok / 10).coerceIn(0, 9)

    val formattedTokDigit: String
      get() = tokDigit.toString()

    val formattedMetricTime: String
      get() = "$formattedFade:$formattedTik:$formattedTokDigit"

    /** Index (0–9) of the current 10-tik decade inside the active fade. */
    val tikDecadeIndex: Int
      get() = (tik / 10).coerceIn(0, 9)

    /** Progress (0f–1f) within the current 10-tik decade for the 10-segment dial ring. */
    val tikDecadeProgress: Float
      get() = (((tik % 10) + tikProgress) / 10f).coerceIn(0f, 1f)

    val formattedMetricYearAndDay: String
      get() = if (isBeforeEpoch) {
        "PRE-EPOCH · YR $metricYear · DAY $dayOfYear"
      } else {
        "YEAR $metricYear · DAY $dayOfYear"
      }

    fun formatStandardDate(locale: Locale = Locale.getDefault()): String {
      val sdf = SimpleDateFormat("EEE, MMM d, yyyy", locale)
      return sdf.format(Date(epochMillis))
    }

    fun formatStandardTime(
      use24Hour: Boolean,
      includeSeconds: Boolean = true,
      locale: Locale = Locale.getDefault(),
    ): String {
      val pattern = when {
        use24Hour && includeSeconds -> "HH:mm:ss"
        use24Hour -> "HH:mm"
        includeSeconds -> "hh:mm:ss a"
        else -> "hh:mm a"
      }
      val sdf = SimpleDateFormat(pattern, locale)
      return sdf.format(Date(epochMillis))
    }
  }

  fun now(timeZone: TimeZone = TimeZone.getDefault()): MetricSnapshot {
    return fromEpochMillis(System.currentTimeMillis(), timeZone)
  }

  fun fromEpochMillis(
    epochMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): MetricSnapshot {
    val cal = Calendar.getInstance(timeZone).apply { timeInMillis = epochMillis }
    return fromCalendar(cal)
  }

  fun fromDateTimeComponents(
    year: Int,
    monthZeroBased: Int,
    dayOfMonth: Int,
    hour24: Int,
    minute: Int,
    second: Int,
    millisecond: Int = 0,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): MetricSnapshot {
    val cal = Calendar.getInstance(timeZone).apply {
      clear()
      set(year, monthZeroBased, dayOfMonth, hour24, minute, second)
      set(Calendar.MILLISECOND, millisecond)
    }
    return fromCalendar(cal)
  }

  fun fromMetricTime(
    year: Int,
    monthZeroBased: Int,
    dayOfMonth: Int,
    fade: Int,
    tik: Int,
    tok: Int,
    timeZone: TimeZone = TimeZone.getDefault(),
  ): MetricSnapshot {
    val clampedFade = fade.coerceIn(0, 99)
    val clampedTik = tik.coerceIn(0, 99)
    val clampedTok = tok.coerceIn(0, 99)

    val millisOfDay =
      (clampedFade * MILLIS_PER_FADE) +
        (clampedTik * MILLIS_PER_TIK) +
        ((clampedTok * TENTHS_OF_MILLIS_PER_TOK + 9L) / 10L)

    val hour24 = (millisOfDay / 3_600_000L).toInt()
    val remAfterHour = millisOfDay % 3_600_000L
    val minute = (remAfterHour / 60_000L).toInt()
    val remAfterMin = remAfterHour % 60_000L
    val second = (remAfterMin / 1_000L).toInt()
    val millis = (remAfterMin % 1_000L).toInt()

    return fromDateTimeComponents(
      year = year,
      monthZeroBased = monthZeroBased,
      dayOfMonth = dayOfMonth,
      hour24 = hour24,
      minute = minute,
      second = second,
      millisecond = millis,
      timeZone = timeZone,
    )
  }

  private fun fromCalendar(cal: Calendar): MetricSnapshot {
    val year = cal.get(Calendar.YEAR)
    val month0 = cal.get(Calendar.MONTH)
    val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
    val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)
    val millisecond = cal.get(Calendar.MILLISECOND)

    val millisOfDay =
      ((hour24 * 3_600_000L) + (minute * 60_000L) + (second * 1_000L) + millisecond)
        .coerceIn(0L, MILLIS_PER_DAY - 1L)

    val tenthsOfMillisOfDay = millisOfDay * 10L
    val totalToksToday = (tenthsOfMillisOfDay / TENTHS_OF_MILLIS_PER_TOK).coerceIn(0L, TOKS_PER_DAY - 1L)
    val fade = (totalToksToday / TIKS_PER_DAY).toInt().coerceIn(0, 99)
    val tik = ((totalToksToday / 100L) % 100L).toInt().coerceIn(0, 99)
    val tok = (totalToksToday % 100L).toInt().coerceIn(0, 99)

    val fadeProgress = (millisOfDay % MILLIS_PER_FADE).toFloat() / MILLIS_PER_FADE.toFloat()
    val tikProgress = (millisOfDay % MILLIS_PER_TIK).toFloat() / MILLIS_PER_TIK.toFloat()
    val tokProgress =
      (tenthsOfMillisOfDay % TENTHS_OF_MILLIS_PER_TOK).toFloat() /
        TENTHS_OF_MILLIS_PER_TOK.toFloat()
    val dayFraction = millisOfDay.toFloat() / MILLIS_PER_DAY.toFloat()

    val currentUtcDay = utcEpochDay(year, month0, dayOfMonth)
    val daysSinceEpoch = currentUtcDay - EPOCH_UTC_DAY
    val isBeforeEpoch = daysSinceEpoch < 0L
    val metricYear = year - EPOCH_YEAR + 1
    val epochDayNumber = if (daysSinceEpoch >= 0L) daysSinceEpoch + 1L else daysSinceEpoch
    val totalFadesSinceEpoch = (daysSinceEpoch * FADES_PER_DAY) + fade
    val totalTiksSinceEpoch = (daysSinceEpoch * TIKS_PER_DAY) + (fade * 100L) + tik
    val totalToksSinceEpoch = (daysSinceEpoch * TOKS_PER_DAY) + totalToksToday
    val nextTokMillis = ((totalToksToday + 1L) * TENTHS_OF_MILLIS_PER_TOK + 9L) / 10L
    val millisUntilNextTok = (nextTokMillis - millisOfDay).coerceAtLeast(1L)

    return MetricSnapshot(
      fade = fade,
      tik = tik,
      tok = tok,
      fadeProgress = fadeProgress,
      tikProgress = tikProgress,
      tokProgress = tokProgress,
      dayFraction = dayFraction,
      metricYear = metricYear,
      dayOfYear = dayOfYear,
      daysSinceEpoch = daysSinceEpoch,
      epochDayNumber = epochDayNumber,
      totalFadesSinceEpoch = totalFadesSinceEpoch,
      totalTiksSinceEpoch = totalTiksSinceEpoch,
      totalToksSinceEpoch = totalToksSinceEpoch,
      isBeforeEpoch = isBeforeEpoch,
      standardYear = year,
      standardMonthZeroBased = month0,
      standardDayOfMonth = dayOfMonth,
      standardHour24 = hour24,
      standardMinute = minute,
      standardSecond = second,
      standardMillis = millisecond,
      epochMillis = cal.timeInMillis,
      millisUntilNextTok = millisUntilNextTok,
    )
  }

  private fun utcEpochDay(year: Int, monthZeroBased: Int, dayOfMonth: Int): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      clear()
      set(year, monthZeroBased, dayOfMonth, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    return Math.floorDiv(utcCal.timeInMillis, MILLIS_PER_DAY)
  }
}
