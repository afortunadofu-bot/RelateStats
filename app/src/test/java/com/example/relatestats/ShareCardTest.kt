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

    private val samples = listOf(listOf(100), listOf(99, 1), listOf(43, 36, 15, 4, 2), listOf(50, 50), listOf(17, 17, 17, 17, 16, 16), listOf(95, 1, 1, 1, 1, 1))

    /** 使用者可能只留一塊，也可能全留；高度取各版面實際用到的最小與最大。 */
    private fun stages() = ShareFormat.entries.flatMap { f ->
        listOf(emptyList(), listOf(88f), listOf(330f), listOf(330f, 88f), listOf(f.barH + 92f, (if (f.landscape) 2 else 1) * f.step + 88f))
            .flatMap { hs -> listOf(154f, 244f).map { Triple(f, hs, shareStage(f, it, hs)) } }
    }

    @Test fun nothingOverlapsWhicheverPartsAreKept() {
        stages().forEach { (f, hs, st) ->
            val tag = "$f $hs"
            assertTrue("$tag 主圖太小 ${st.lead}", st.lead.h >= 400f && st.lead.w >= 600f)
            assertTrue(tag, st.lead.y + st.lead.h <= st.footerY && st.footerY + 64f <= f.h - 40f)
            st.side.zipWithNext { a, b -> assertTrue(tag, a.y + a.h < b.y) }
            st.side.forEach { b ->
                assertTrue(tag, b.x + b.w <= f.w - f.pad + 1f && b.y + b.h <= f.h - 40f)
                if (f.landscape) assertTrue(tag, b.x > st.lead.x + st.lead.w)
                else assertTrue(tag, b.y > st.lead.y + st.lead.h && b.y + b.h < st.footerY)
            }
        }
    }

    @Test fun bubblesFitAndNeverOverlap() {
        val boxes = stages().map { it.third.lead }.distinct()
        samples.forEach { v ->
            boxes.forEach { box ->
                val b = packBubbles(v, box.w, box.h, BUBBLE_MIN_R, bubbleMaxR(box), 12f)
                assertEquals(v.size, b.size)
                b.forEach {
                    assertTrue("$box $v $it", it.r >= BUBBLE_MIN_R - 1f && it.r <= bubbleMaxR(box) + 1f)
                    assertTrue("$box $v $it", it.x - it.r >= -1f && it.x + it.r <= box.w + 1f && it.y - it.r >= -1f && it.y + it.r <= box.h + 1f)
                }
                for (i in b.indices) for (j in 0 until i) {
                    assertTrue("$box $v 重疊", kotlin.math.hypot(b[i].x - b[j].x, b[i].y - b[j].y) >= b[i].r + b[j].r)
                }
            }
        }
    }

    @Test fun blocksFillTheBox() {
        stages().map { it.third.lead }.distinct().forEach { box ->
            samples.forEach { v ->
                val b = treemap(v, box)
                assertEquals(v.size, b.size)
                assertEquals("$box $v", box.w * box.h, b.sumOf { (it.w * it.h).toDouble() }.toFloat(), box.w * box.h * 0.001f)
                b.forEach {
                    assertTrue("$box $v 太窄 $it", it.w >= 80f && it.h >= 80f)
                    assertTrue("$box $v 出界 $it", it.x >= box.x - 1f && it.y >= box.y - 1f && it.x + it.w <= box.x + box.w + 1f && it.y + it.h <= box.y + box.h + 1f)
                }
            }
        }
    }

    @Test fun hidingOwnTagsMergesThemAndKeepsTheTotal() {
        val rows = listOf(ShareRow("王小明", 60, 0, custom = true), ShareRow("朋友", 25, 0), ShareRow("前同事", 10, 0, custom = true), ShareRow("家人", 5, 0))
        val d = ShareCardData("", rows[0], rows, List(24) { it }, listOf(ShareStat(ShareItem.MSGS, "9", "")))
        assertEquals(listOf(ShareItem.RATIO, ShareItem.TAGS, ShareItem.HOURS, ShareItem.MSGS), d.available)
        val m = d.only(setOf(ShareItem.TAGS), ShareTemplate.BUBBLES)
        assertTrue(m.rows.none { it.custom || it.label == "王小明" || it.label == "前同事" })
        assertEquals(100, m.rows.sumOf { it.percent })
        assertTrue(m.rows.any { it === m.hero })
        assertEquals("朋友", m.hero.label)
        // 全部關掉：主角還在，其他都不在
        val all = ShareItem.entries.toSet()
        assertTrue(d.only(all, ShareTemplate.BLOCKS).let { it.rows.isNotEmpty() && it.hours.isEmpty() && it.stats.isEmpty() })
        assertTrue(d.only(all, ShareTemplate.CLOCK).let { it.rows.isEmpty() && it.hours.isNotEmpty() && it.stats.isEmpty() })
        assertTrue(d.only(all, ShareTemplate.RECEIPT).let { it.rows.isNotEmpty() && it.hours.isEmpty() && it.stats.isEmpty() })
        assertTrue(d.only(all - ShareItem.MSGS, ShareTemplate.RECEIPT).let { it.rows.isEmpty() && it.stats.isNotEmpty() })
    }

    @Test fun formatsMatchTheirRatio() {
        ShareFormat.entries.forEach { f ->
            val (a, b) = f.ratio.split(":").map { it.toInt() }
            assertEquals(f.name, if (f.landscape) f.w * b else f.h * b, if (f.landscape) f.h * a else f.w * a)
            assertEquals(f, ShareFormat.of(f.ratio, f.landscape))
        }
    }

    @Test fun shareCardGoesAfterKeyNumbersForSavedOrders() {
        assertEquals(emptyList<String>(), withNewOverviewSections(emptyList()))
        assertEquals(listOf("trend"), withNewOverviewSections(listOf("trend")))
        assertEquals(listOf("ov_top", "ov_kpi", "ov_share", "ov_cats"), withNewOverviewSections(listOf("ov_top", "ov_kpi", "ov_cats")))
        assertEquals(listOf("ov_kpi", "ov_share"), withNewOverviewSections(listOf("ov_kpi", "ov_share")))
    }
}
