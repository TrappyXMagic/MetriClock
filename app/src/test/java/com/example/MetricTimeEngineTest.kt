package com.example.metric

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MetricTimeEngineTest {

  private val utc = TimeZone.getTimeZone("UTC")

  @Test
  fun epochStart_jan1_2025_isYear1Day1_zeroTime() {
    val snapshot =
      MetricTimeEngine.fromDateTimeComponents(
        year = 2025,
        monthZeroBased = Calendar.JANUARY,
        dayOfMonth = 1,
        hour24 = 0,
        minute = 0,
        second = 0,
        millisecond = 0,
        timeZone = utc,
      )

    assertEquals(1, snapshot.metricYear)
    assertEquals(1, snapshot.dayOfYear)
    assertEquals(0L, snapshot.daysSinceEpoch)
    assertEquals(1L, snapshot.epochDayNumber)
    assertEquals("00:00:0", snapshot.formattedMetricTime)
    assertFalse(snapshot.isBeforeEpoch)
  }

  @Test
  fun noon_isExactHalfway_50_00_0() {
    val snapshot =
      MetricTimeEngine.fromDateTimeComponents(
        year = 2025,
        monthZeroBased = Calendar.JANUARY,
        dayOfMonth = 1,
        hour24 = 12,
        minute = 0,
        second = 0,
        millisecond = 0,
        timeZone = utc,
      )

    assertEquals("50:00:0", snapshot.formattedMetricTime)
    assertEquals(50, snapshot.fade)
    assertEquals(0, snapshot.tik)
    assertEquals(0, snapshot.tok)
    assertEquals(0, snapshot.tokDigit)
    assertEquals(0.5f, snapshot.dayFraction, 0.0001f)
  }

  @Test
  fun endOfDay_is_99_99_9() {
    val snapshot =
      MetricTimeEngine.fromDateTimeComponents(
        year = 2025,
        monthZeroBased = Calendar.DECEMBER,
        dayOfMonth = 31,
        hour24 = 23,
        minute = 59,
        second = 59,
        millisecond = 999,
        timeZone = utc,
      )

    assertEquals("99:99:9", snapshot.formattedMetricTime)
    assertEquals(1, snapshot.metricYear)
    assertEquals(365, snapshot.dayOfYear)
    assertEquals(364L, snapshot.daysSinceEpoch)
    assertEquals(365L, snapshot.epochDayNumber)
  }

  @Test
  fun dec10_2026_isYear2_day344_andExactFadesTiksToks() {
    // 05:45:39 = 20,739,000 ms -> (20,739,000 * 10) / 864 = 240,034 toks -> fade=24, tik=00, tok=34 (digit=3)
    val snapshot =
      MetricTimeEngine.fromDateTimeComponents(
        year = 2026,
        monthZeroBased = Calendar.DECEMBER,
        dayOfMonth = 10,
        hour24 = 5,
        minute = 45,
        second = 39,
        millisecond = 0,
        timeZone = utc,
      )

    assertEquals(2, snapshot.metricYear)
    assertEquals(344, snapshot.dayOfYear)
    assertEquals(708L, snapshot.daysSinceEpoch)
    assertEquals(709L, snapshot.epochDayNumber)
    assertEquals("24:00:3", snapshot.formattedMetricTime)
    assertEquals(24, snapshot.fade)
    assertEquals(0, snapshot.tik)
    assertEquals(34, snapshot.tok)
    assertEquals(3, snapshot.tokDigit)
  }

  @Test
  fun preEpoch_2024_setsIsBeforeEpoch() {
    val snapshot =
      MetricTimeEngine.fromDateTimeComponents(
        year = 2024,
        monthZeroBased = Calendar.DECEMBER,
        dayOfMonth = 31,
        hour24 = 12,
        minute = 0,
        second = 0,
        millisecond = 0,
        timeZone = utc,
      )

    assertTrue(snapshot.isBeforeEpoch)
    assertEquals(-1L, snapshot.daysSinceEpoch)
    assertEquals("50:00:0", snapshot.formattedMetricTime)
  }

  @Test
  fun metricToStandardRoundTrip_preservesFadesTiksToks() {
    val snapshot =
      MetricTimeEngine.fromMetricTime(
        year = 2026,
        monthZeroBased = Calendar.JUNE,
        dayOfMonth = 15,
        fade = 73,
        tik = 84,
        tok = 42,
        timeZone = utc,
      )

    assertEquals("73:84:4", snapshot.formattedMetricTime)
    assertEquals(73, snapshot.fade)
    assertEquals(84, snapshot.tik)
    assertEquals(42, snapshot.tok)
    assertEquals(4, snapshot.tokDigit)

    val maxSnapshot =
      MetricTimeEngine.fromMetricTime(
        year = 2026,
        monthZeroBased = Calendar.JUNE,
        dayOfMonth = 15,
        fade = 99,
        tik = 99,
        tok = 99,
        timeZone = utc,
      )

    assertEquals("99:99:9", maxSnapshot.formattedMetricTime)
    assertEquals(99, maxSnapshot.fade)
    assertEquals(99, maxSnapshot.tik)
    assertEquals(99, maxSnapshot.tok)
    assertEquals(9, maxSnapshot.tokDigit)
  }
}
