package com.example.relatestats

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareCardTest {
    @Test fun percentsAlwaysAddUpTo100() {
        listOf(listOf(1, 1, 1), listOf(333, 333, 334), listOf(1), listOf(999_999, 1), List(7) { 5 }).forEach {
            assertEquals(it.toString(), 100, percentsOf(it).sum())
        }
        assertEquals(listOf(34, 33, 33), percentsOf(listOf(1, 1, 1)))
    }

    @Test fun nothingToShare() {
        assertEquals(listOf(0, 0), percentsOf(listOf(0, 0)))
        assertEquals(emptyList<Int>(), percentsOf(emptyList()))
    }

    @Test fun bubblesFitAndNeverOverlap() {
        listOf(listOf(100), listOf(99, 1), listOf(43, 36, 15, 4, 2), listOf(50, 50), listOf(17, 17, 17, 17, 16, 16), listOf(95, 1, 1, 1, 1, 1)).forEach { v ->
            val b = packBubbles(v, 920f, 430f, 58f, 210f, 12f)
            assertEquals(v.size, b.size)
            b.forEach {
                assertTrue("$v $it", it.r >= 57f && it.r <= 211f)
                assertTrue("$v $it", it.x - it.r >= -1f && it.x + it.r <= 921f && it.y - it.r >= -1f && it.y + it.r <= 431f)
            }
            for (i in b.indices) for (j in 0 until i) {
                assertTrue("$v 重疊", kotlin.math.hypot(b[i].x - b[j].x, b[i].y - b[j].y) >= b[i].r + b[j].r)
            }
        }
    }

    @Test fun shareCardGoesAfterKeyNumbersForSavedOrders() {
        assertEquals(emptyList<String>(), withNewOverviewSections(emptyList()))
        assertEquals(listOf("trend"), withNewOverviewSections(listOf("trend")))
        assertEquals(listOf("ov_top", "ov_kpi", "ov_share", "ov_cats"), withNewOverviewSections(listOf("ov_top", "ov_kpi", "ov_cats")))
        assertEquals(listOf("ov_kpi", "ov_share"), withNewOverviewSections(listOf("ov_kpi", "ov_share")))
    }
}
