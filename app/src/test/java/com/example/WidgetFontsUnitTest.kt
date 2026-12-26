package com.example

import com.example.data.WidgetTimeFont
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetFontsUnitTest {

  private val fontFileByEnum: Map<WidgetTimeFont, String> =
    mapOf(
      WidgetTimeFont.SHARE_TECH_MONO to "share_tech_mono.ttf",
      WidgetTimeFont.ORBITRON to "orbitron.ttf",
      WidgetTimeFont.JETBRAINS_MONO to "jetbrains_mono.ttf",
      WidgetTimeFont.SPACE_GROTESK to "space_grotesk.ttf",
      WidgetTimeFont.ANTON to "anton.ttf",
      WidgetTimeFont.BEBAS_NEUE to "bebas_neue.ttf",
      WidgetTimeFont.BLACK_OPS_ONE to "black_ops_one.ttf",
      WidgetTimeFont.BUNGEE to "bungee.ttf",
      WidgetTimeFont.CHAKRA_PETCH to "chakra_petch.ttf",
      WidgetTimeFont.OSWALD to "oswald.ttf",
      WidgetTimeFont.PRESS_START_2P to "press_start_2p.ttf",
      WidgetTimeFont.RUSSO_ONE to "russo_one.ttf",
      WidgetTimeFont.SILKSCREEN to "silkscreen.ttf",
      WidgetTimeFont.TEKO to "teko.ttf",
    )

  private fun locateFontFile(fileName: String): File {
    val candidates =
      listOf(
        File("src/main/res/font/$fileName"),
        File("app/src/main/res/font/$fileName"),
      )
    return candidates.firstOrNull { it.exists() }
      ?: error("Font file not found: $fileName (cwd=${File(".").absolutePath})")
  }

  @Test
  fun all14Fonts_haveUniqueIdsLabelsResourcesAndRoundTrip() {
    val entries = WidgetTimeFont.entries
    assertEquals("Expected 14 fonts (4 original + 10 block fonts)", 14, entries.size)
    assertEquals(entries.size, entries.map { it.id }.toSet().size)
    assertEquals(entries.size, entries.map { it.label }.toSet().size)
    assertEquals(entries.size, entries.map { it.fontResId }.toSet().size)

    entries.forEach { font ->
      assertEquals(font, WidgetTimeFont.fromId(font.id))
      assertTrue(
        "Font ${font.name} missing from fontFileByEnum test map",
        fontFileByEnum.containsKey(font),
      )
    }
  }

  @Test
  fun all14Fonts_loadCleanlySupportDigitsAndRenderDistinctGlyphs() {
    val sample = "19:5:48"
    val requiredChars = "0123456789:"
    val renderedHashes = mutableMapOf<String, WidgetTimeFont>()

    WidgetTimeFont.entries.forEach { fontEnum ->
      val fileName = fontFileByEnum.getValue(fontEnum)
      val file = locateFontFile(fileName)
      assertTrue("Font file is empty: $fileName", file.length() > 10_000L)

      val awtFont = Font.createFont(Font.TRUETYPE_FONT, file).deriveFont(Font.PLAIN, 48f)
      requiredChars.forEach { ch ->
        assertTrue(
          "Font ${fontEnum.label} ($fileName) is missing glyph for '$ch'",
          awtFont.canDisplay(ch),
        )
      }

      val img = BufferedImage(360, 100, BufferedImage.TYPE_INT_ARGB)
      val g = img.createGraphics()
      g.setRenderingHint(
        RenderingHints.KEY_TEXT_ANTIALIASING,
        RenderingHints.VALUE_TEXT_ANTIALIAS_ON,
      )
      g.color = Color.WHITE
      g.fillRect(0, 0, img.width, img.height)
      g.color = Color.BLACK
      g.font = awtFont
      g.drawString(sample, 16, 70)
      g.dispose()

      val md = MessageDigest.getInstance("SHA-256")
      var inkPixels = 0
      for (y in 0 until img.height) {
        for (x in 0 until img.width) {
          val rgb = img.getRGB(x, y)
          md.update(byteArrayOf((rgb shr 16).toByte(), (rgb shr 8).toByte(), rgb.toByte()))
          if ((rgb and 0x00FFFFFF) != 0x00FFFFFF) inkPixels++
        }
      }
      assertTrue(
        "Font ${fontEnum.label} ($fileName) rendered too few pixels ($inkPixels)",
        inkPixels > 200,
      )

      val hash = md.digest().joinToString("") { "%02x".format(it) }
      val colliding = renderedHashes.put(hash, fontEnum)
      assertTrue(
        "Font ${fontEnum.label} produced identical pixels to ${colliding?.label}",
        colliding == null,
      )
    }

    assertEquals(14, renderedHashes.size)
  }
}
