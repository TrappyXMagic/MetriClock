package com.example.widget

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas

/**
 * Renders italicized beveled 7-segment LED digits ("fade:roll:tok:tik") with circular LED colons,
 * modeled directly after the classic red senior-citizen large-number digital clock.
 */
object SevenSegmentLedRenderer {

  private const val ITALIC_SKEW_X = -0.14f

  // Segment masks: bit 0=A(top), 1=B(top-right), 2=C(bottom-right), 3=D(bottom), 4=E(bottom-left), 5=F(top-left), 6=G(middle)
  private val DIGIT_SEGMENTS =
    intArrayOf(
      0b0111111, // 0
      0b0000110, // 1
      0b1011011, // 2
      0b1001111, // 3
      0b1100110, // 4
      0b1101101, // 5
      0b1111101, // 6
      0b0000111, // 7
      0b1111111, // 8
      0b1101111, // 9
    )

  fun renderToBitmap(
    fade: Int,
    roll: Int,
    tok: Int,
    tik: Int,
    colorArgb: Int,
    scaleFraction: Float = 1f,
    widthPx: Int = 680,
    heightPx: Int = 200,
  ): Bitmap {
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawMetricDigits(
      canvas = canvas,
      width = widthPx.toFloat(),
      height = heightPx.toFloat(),
      fade = fade,
      roll = roll,
      tok = tok,
      tik = tik,
      colorArgb = colorArgb,
      scaleFraction = scaleFraction,
      showGhostSegments = false,
    )
    return bitmap
  }

  fun DrawScope.drawSevenSegmentMetricTime(
    fade: Int,
    roll: Int,
    tok: Int,
    tik: Int,
    colorArgb: Int,
    scaleFraction: Float = 1f,
    showGhostSegments: Boolean = false,
  ) {
    drawIntoCanvas { composeCanvas ->
      drawMetricDigits(
        canvas = composeCanvas.nativeCanvas,
        width = size.width,
        height = size.height,
        fade = fade,
        roll = roll,
        tok = tok,
        tik = tik,
        colorArgb = colorArgb,
        scaleFraction = scaleFraction,
        showGhostSegments = showGhostSegments,
      )
    }
  }

  private fun drawMetricDigits(
    canvas: Canvas,
    width: Float,
    height: Float,
    fade: Int,
    roll: Int,
    tok: Int,
    tik: Int,
    colorArgb: Int,
    scaleFraction: Float,
    showGhostSegments: Boolean,
  ) {
    val clampedScale = scaleFraction.coerceIn(0.55f, 1.0f)
    val digits = intArrayOf(fade.coerceIn(0, 9), roll.coerceIn(0, 9), tok.coerceIn(0, 9), tik.coerceIn(0, 9))

    // Layout proportions: 4 digits + 3 colons
    val maxDrawHeight = height * 0.88f * clampedScale
    val digitAspect = 0.54f
    val colonWidthFactor = 0.28f
    val gapFactor = 0.10f

    // Total width in units of digitHeight: 4*digitAspect + 3*colonWidthFactor + 6*gapFactor
    val totalUnits = (4f * digitAspect) + (3f * colonWidthFactor) + (6f * gapFactor) + 0.16f
    val digitHeight = minOf(maxDrawHeight, (width * 0.94f) / totalUnits)
    val digitWidth = digitHeight * digitAspect
    val colonWidth = digitHeight * colonWidthFactor
    val elementGap = digitHeight * gapFactor
    val slantOffset = -ITALIC_SKEW_X * digitHeight

    val contentWidth =
      (4f * digitWidth) + (3f * colonWidth) + (6f * elementGap) + slantOffset
    val startX = (width - contentWidth) / 2f
    val startY = (height - digitHeight) / 2f

    val glowColor =
      Color.argb(
        95,
        Color.red(colorArgb),
        Color.green(colorArgb),
        Color.blue(colorArgb),
      )
    val ghostColor =
      Color.argb(
        26,
        Color.red(colorArgb),
        Color.green(colorArgb),
        Color.blue(colorArgb),
      )

    val glowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = glowColor
        maskFilter = BlurMaskFilter((digitHeight * 0.045f).coerceAtLeast(2f), BlurMaskFilter.Blur.NORMAL)
      }

    val litPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = colorArgb
      }

    val ghostPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ghostColor
      }

    var cursorX = startX
    val matrix = Matrix()
    for (i in digits.indices) {
      val mask = DIGIT_SEGMENTS[digits[i]]
      val segmentPaths = buildDigitSegmentPaths(digitWidth, digitHeight)

      matrix.reset()
      matrix.setSkew(ITALIC_SKEW_X, 0f, 0f, digitHeight)
      matrix.postTranslate(cursorX, startY)

      for (segIndex in 0 until 7) {
        val transformed = Path(segmentPaths[segIndex]).apply { transform(matrix) }
        val isLit = (mask and (1 shl segIndex)) != 0
        if (isLit) {
          canvas.drawPath(transformed, glowPaint)
          canvas.drawPath(transformed, litPaint)
        } else if (showGhostSegments) {
          canvas.drawPath(transformed, ghostPaint)
        }
      }

      cursorX += digitWidth + elementGap

      if (i < digits.lastIndex) {
        val dotRadius = (digitHeight * 0.056f).coerceAtLeast(2f)
        val cx = cursorX + colonWidth / 2f
        val topDotY = startY + digitHeight * 0.34f
        val bottomDotY = startY + digitHeight * 0.66f
        val topDotX = cx + (-ITALIC_SKEW_X) * (digitHeight * 0.66f)
        val bottomDotX = cx + (-ITALIC_SKEW_X) * (digitHeight * 0.34f)

        canvas.drawCircle(topDotX, topDotY, dotRadius * 1.35f, glowPaint)
        canvas.drawCircle(bottomDotX, bottomDotY, dotRadius * 1.35f, glowPaint)
        canvas.drawCircle(topDotX, topDotY, dotRadius, litPaint)
        canvas.drawCircle(bottomDotX, bottomDotY, dotRadius, litPaint)

        cursorX += colonWidth + elementGap
      }
    }
  }

  private fun buildDigitSegmentPaths(w: Float, h: Float): Array<Path> {
    val t = w * 0.21f // segment thickness
    val halfT = t * 0.5f
    val midY = h * 0.5f
    val g = h * 0.018f // miter gap between segments

    // A: top horizontal
    val segA =
      Path().apply {
        moveTo(g + halfT * 0.6f, 0f)
        lineTo(w - g - halfT * 0.6f, 0f)
        lineTo(w - g - t, t)
        lineTo(g + t, t)
        close()
      }

    // D: bottom horizontal
    val segD =
      Path().apply {
        moveTo(g + t, h - t)
        lineTo(w - g - t, h - t)
        lineTo(w - g - halfT * 0.6f, h)
        lineTo(g + halfT * 0.6f, h)
        close()
      }

    // G: middle horizontal hexagonal bar
    val segG =
      Path().apply {
        moveTo(g + halfT, midY)
        lineTo(g + t, midY - halfT)
        lineTo(w - g - t, midY - halfT)
        lineTo(w - g - halfT, midY)
        lineTo(w - g - t, midY + halfT)
        lineTo(g + t, midY + halfT)
        close()
      }

    // F: top-left vertical
    val segF =
      Path().apply {
        moveTo(0f, g + halfT * 0.6f)
        lineTo(t, g + t)
        lineTo(t, midY - g - halfT)
        lineTo(halfT, midY - g)
        lineTo(0f, midY - g - halfT * 0.8f)
        close()
      }

    // B: top-right vertical
    val segB =
      Path().apply {
        moveTo(w, g + halfT * 0.6f)
        lineTo(w, midY - g - halfT * 0.8f)
        lineTo(w - halfT, midY - g)
        lineTo(w - t, midY - g - halfT)
        lineTo(w - t, g + t)
        close()
      }

    // E: bottom-left vertical
    val segE =
      Path().apply {
        moveTo(halfT, midY + g)
        lineTo(t, midY + g + halfT)
        lineTo(t, h - g - t)
        lineTo(0f, h - g - halfT * 0.6f)
        lineTo(0f, midY + g + halfT * 0.8f)
        close()
      }

    // C: bottom-right vertical
    val segC =
      Path().apply {
        moveTo(w - halfT, midY + g)
        lineTo(w, midY + g + halfT * 0.8f)
        lineTo(w, h - g - halfT * 0.6f)
        lineTo(w - t, h - g - t)
        lineTo(w - t, midY + g + halfT)
        close()
      }

    return arrayOf(segA, segB, segC, segD, segE, segF, segG)
  }
}
