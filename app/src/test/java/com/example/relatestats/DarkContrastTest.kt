package com.example.relatestats

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test

/** 按鈕上的字要看得清楚：深淺兩種模式、每一組配色都要有 4.5:1。 */
class DarkContrastTest {
    private fun ratio(a: Color, b: Color): Float {
        val x = a.luminance() + 0.05f
        val y = b.luminance() + 0.05f
        return maxOf(x, y) / minOf(x, y)
    }

    @After fun reset() {
        AppColors.darkState.value = false
        AppColors.chartPaletteState.value = CHART_PALETTES.first()
    }

    @Test fun textOnButtonsIsReadable() {
        for (dark in listOf(false, true)) {
            AppColors.darkState.value = dark
            CHART_PALETTES.forEach { pal ->
                AppColors.chartPaletteState.value = pal
                listOf(
                    AppColors.OnBrand to AppColors.BrandPrimary,
                    AppColors.OnAccent to AppColors.ActiveBlue,
                    AppColors.OnTint to AppColors.WorkText,
                    AppColors.OnTint to AppColors.FamilyText
                ).forEach { (ink, bg) -> assertTrue("dark=$dark ${pal.accent} ${ratio(ink, bg)}", ratio(ink, bg) >= 4.5f) }
            }
        }
    }
}
