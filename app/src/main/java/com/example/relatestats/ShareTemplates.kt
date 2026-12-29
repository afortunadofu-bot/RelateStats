package com.example.relatestats

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import kotlin.math.cos
import kotlin.math.sin

/**
 * 分享圖的模板。每一種都要一眼看得出不同，不是同一張換顏色。
 * [lead]：這個模板的主角，拿掉就沒有圖了，所以選內容時不給關。
 */
enum class ShareTemplate(val zh: String, val en: String, val lead: ShareItem?) {
    BUBBLES("泡泡", "Bubbles", ShareItem.RATIO),
    BLOCKS("色塊", "Blocks", ShareItem.RATIO),
    CLOCK("時鐘", "Clock", ShareItem.HOURS),
    RECEIPT("收據", "Receipt", null);

    val label: String get() = L.t(zh, en)
}

/** 四種尺寸。[leadW]：橫式時左欄（主圖）的寬度，右欄用剩下的。 */
enum class ShareFormat(
    val ratio: String, val landscape: Boolean, val w: Int, val h: Int,
    val pad: Float, val top: Float, val bottom: Float, val leadW: Float,
    val barH: Float, val step: Float, val gap: Float
) {
    // 直式 16:9 上下留得多：限時動態的頭像與輸入框會蓋住那兩塊
    TALL_16_9("16:9", false, 1080, 1920, 80f, 196f, 114f, 920f, 146f, 116f, 52f),
    TALL_4_3("4:3", false, 1080, 1440, 80f, 76f, 58f, 920f, 112f, 104f, 40f),
    WIDE_16_9("16:9", true, 1920, 1080, 90f, 96f, 66f, 940f, 190f, 124f, 60f),
    WIDE_4_3("4:3", true, 1440, 1080, 72f, 88f, 66f, 700f, 190f, 124f, 60f);

    companion object {
        fun of(ratio: String, landscape: Boolean) = entries.first { it.ratio == ratio && it.landscape == landscape }
    }
}

/** 左上角加寬高 */
data class ShareBox(val x: Float, val y: Float, val w: Float, val h: Float)

/** [lead] 主圖的範圍、[side] 其他區塊各自的範圍、[footerY] 署名的上緣。 */
data class ShareStage(val lead: ShareBox, val side: List<ShareBox>, val footerY: Float)

private const val MARK = 64f

/**
 * 排版：直式由上往下疊，橫式主圖在左、其他在右。
 * 使用者拿掉的區塊不留空位，主圖會跟著變大；橫式右邊全拿掉時，主圖用整個寬度。
 */
fun shareStage(f: ShareFormat, headerH: Float, heights: List<Float>): ShareStage {
    val footerY = f.h - f.bottom - MARK
    val full = f.w - f.pad * 2
    val leadY = f.top + headerH
    val total = heights.sum() + f.gap * (heights.size - 1).coerceAtLeast(0)
    if (!f.landscape) {
        var y = footerY - f.gap - total
        val leadBottom = if (heights.isEmpty()) footerY - f.gap else y - f.gap
        val side = heights.map { hh -> ShareBox(f.pad, y, full, hh).also { y += hh + f.gap } }
        return ShareStage(ShareBox(f.pad, leadY, full, leadBottom - leadY), side, footerY)
    }
    val x = f.pad + f.leadW + (if (f.ratio == "16:9") 100f else 68f)
    var y = maxOf(f.top + 70f, f.top + (footerY + MARK - f.top - total) / 2)
    val side = heights.map { hh -> ShareBox(x, y, f.w - f.pad - x, hh).also { y += hh + f.gap } }
    return ShareStage(ShareBox(f.pad, leadY, if (heights.isEmpty()) full else f.leadW, footerY - 40f - leadY), side, footerY)
}

const val BUBBLE_MIN_R = 58f
fun bubbleMaxR(box: ShareBox) = minOf(box.w, box.h) * 0.49f

/**
 * 把 [box] 切成面積照比例的方塊（squarified treemap），順序跟 [values] 一樣。
 * 太小的會墊大，不然寫不下字；數字有印出來，不會誤導。
 */
fun treemap(values: List<Int>, box: ShareBox): List<ShareBox> {
    if (values.isEmpty()) return emptyList()
    // 細長的框裡 5% 只有一條線，所以另外保證最窄也有 120
    val least = values.sum() * maxOf(0.05f, 120f / maxOf(box.w, box.h))
    val padded = values.map { it.toFloat().coerceAtLeast(least).coerceAtLeast(0.01f) }
    val area = padded.map { it * box.w * box.h / padded.sum() }
    val order = area.indices.sortedByDescending { area[it] }
    val out = arrayOfNulls<ShareBox>(area.size)
    var rest = box
    var i = 0
    while (i < order.size) {
        val short = minOf(rest.w, rest.h)
        fun worst(ids: List<Int>): Float {
            val s = ids.sumOf { area[it].toDouble() }.toFloat()
            return ids.maxOf { maxOf(short * short * area[it] / (s * s), s * s / (short * short * area[it])) }
        }
        var n = 1
        while (i + n < order.size && worst(order.subList(i, i + n + 1)) <= worst(order.subList(i, i + n))) n++
        val ids = order.subList(i, i + n)
        val s = ids.sumOf { area[it].toDouble() }.toFloat()
        val thick = s / short
        var at = 0f
        ids.forEach { id ->
            val len = area[id] / thick
            out[id] = if (rest.w >= rest.h) ShareBox(rest.x, rest.y + at, thick, len) else ShareBox(rest.x + at, rest.y, len, thick)
            at += len
        }
        rest = if (rest.w >= rest.h) ShareBox(rest.x + thick, rest.y, rest.w - thick, rest.h) else ShareBox(rest.x, rest.y + thick, rest.w, rest.h - thick)
        i += n
    }
    return out.map { it!! }
}

/** 顏色固定，不跟 App 的深淺色與圖表配色走。[shades] 給主角以外的關係用。 */
private class Skin(val bg: Int, val ink: Int, val soft: Int, val accent: Int, val dim: Int, val markBg: Int, val shades: IntArray)

private fun rgb(v: Long) = (0xFF000000L or v).toInt()
private val NAVY = rgb(0x0F172A)
private val BLUE = rgb(0x3B82F6)
private val WHITE = rgb(0xFFFFFF)

private val NIGHT = Skin(
    NAVY, WHITE, 0xB3FFFFFF.toInt(), BLUE, rgb(0x5B6B83), rgb(0x1E293B),
    intArrayOf(rgb(0xE2E8F0), rgb(0xB6C0CF), rgb(0x8C99AD), rgb(0x5B6B83), rgb(0x3D4C63), rgb(0x2F3C51))
)
private val PALE = Skin(
    rgb(0xF1F5F9), NAVY, rgb(0x526077), rgb(0x2563EB), rgb(0xA9B6C9), NAVY,
    intArrayOf(NAVY, rgb(0x93C5FD), rgb(0x64748B), rgb(0xCBD5E1), rgb(0x334155), rgb(0xBFDBFE))
)
private val COBALT = Skin(
    rgb(0x1D4ED8), WHITE, rgb(0xD3E0FF), WHITE, rgb(0x7FA6F8), NAVY,
    intArrayOf(rgb(0x93C5FD), NAVY, rgb(0x60A5FA), rgb(0xBFDBFE), rgb(0x5EEAD4), rgb(0x7FA6F8))
)

private fun inkOn(col: Int): Int {
    val light = (android.graphics.Color.red(col) * 299 + android.graphics.Color.green(col) * 587 + android.graphics.Color.blue(col) * 114) / 1000
    return if (light > 145) NAVY else WHITE
}

private class Pen(val c: Canvas, val skin: Skin) {
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)

    fun text(size: Float, color: Int = skin.ink, bold: Boolean = false, align: Paint.Align = Paint.Align.LEFT, face: Typeface = Typeface.DEFAULT) =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            textAlign = align
            typeface = if (bold) Typeface.create(face, Typeface.BOLD) else face
        }

    /** 自訂標籤可以很長：先縮字，縮到底還是放不下才切斷。回傳實際畫的寬度。 */
    fun put(s: String, x: Float, y: Float, p: TextPaint, maxW: Float, minSize: Float): Float {
        while (p.measureText(s) > maxW && p.textSize > minSize) p.textSize -= 2f
        val shown = TextUtils.ellipsize(s, p, maxW, TextUtils.TruncateAt.END).toString()
        c.drawText(shown, x, y, p)
        return p.measureText(shown)
    }

    fun round(b: ShareBox, r: Float, color: Int) {
        fill.color = color
        c.drawRoundRect(RectF(b.x, b.y, b.x + b.w, b.y + b.h), r, r, fill)
    }

    /** 記號比例同 BrandMark，顏色固定 */
    fun mark(x: Float, y: Float, m: Float) {
        round(ShareBox(x, y, m, m), m * 0.26f, skin.markBg)
        listOf(Triple(0.278f, 0.083f, 0x8CFFFFFF.toInt()), Triple(0.444f, 0.120f, 0xD9FFFFFF.toInt()), Triple(0.648f, 0.167f, BLUE))
            .forEach { (cx, rr, col) ->
                fill.color = col
                c.drawCircle(x + m * cx, y + m / 2, m * rr, fill)
            }
    }

    fun footer(x: Float, y: Float) {
        mark(x, y, MARK)
        c.drawText("RelateStats", x + MARK + 20f, y + 28f, text(32f, bold = true))
        c.drawText(storeLine(), x + MARK + 20f, y + 61f, text(25f, skin.soft))
    }

    /** 24 根長條，最高的那根換強調色 */
    fun bars(box: ShareBox, hours: List<Int>, face: Typeface = Typeface.DEFAULT, tickSize: Float = 24f) {
        val max = hours.max()
        val peak = hours.indexOf(max)
        val step = box.w / 24f
        val side = step * 0.13f
        val bottom = box.y + box.h
        hours.forEachIndexed { hr, v ->
            val barH = (v * box.h / max).coerceAtLeast(6f)
            round(ShareBox(box.x + hr * step + side, bottom - barH, step - side * 2, barH), 6f, if (hr == peak) skin.accent else skin.dim)
        }
        val tick = text(tickSize, skin.soft, align = Paint.Align.CENTER, face = face)
        listOf(0, 6, 12, 18, 23).forEach { c.drawText("$it", box.x + (it + 0.5f) * step, bottom + tickSize * 1.4f, tick) }
    }
}

private fun storeLine() = L.t("Android 限定．Google Play 免費下載", "Android only · Free on Google Play")
private fun peakText(hour: Int) = "$hour:00"

/** 主圖以外的一塊：先報高度，排好位置再畫 */
private class Block(val height: Float, val draw: Pen.(ShareBox) -> Unit)

private fun hoursBlock(d: ShareCardData, f: ShareFormat): Block? {
    if (d.hours.size != 24 || d.hours.max() <= 0) return null
    return Block(56f + f.barH + 36f) { b ->
        c.drawText(L.t("幾點在聊", "Hours you chat"), b.x, b.y + 30f, text(32f, skin.soft))
        val peak = peakText(d.hours.indexOf(d.hours.max()))
        c.drawText(L.t("最熱絡 $peak", "Peak $peak"), b.x + b.w, b.y + 30f, text(32f, bold = true, align = Paint.Align.RIGHT))
        bars(ShareBox(b.x, b.y + 56f, b.w, f.barH), d.hours)
    }
}

/** 主角不是比例的模板用：一條 100% 的長條加圖例 */
private fun ratioBlock(d: ShareCardData, f: ShareFormat): Block? {
    val rows = d.rows.filter { it.percent > 0 }
    if (rows.isEmpty()) return null
    val cols = if (f.landscape) 2 else 3
    return Block(110f + ((rows.size + cols - 1) / cols) * 48f) { b ->
        c.drawText(L.t("訊息來自誰", "Who messages me"), b.x, b.y + 30f, text(32f, skin.soft))
        val gap = 6f
        val room = b.w - gap * (rows.size - 1)
        val widths = rows.map { it.percent.coerceAtLeast(3).toFloat() }.let { v -> v.map { it * room / v.sum() } }
        var x = b.x
        var shade = 0
        rows.forEachIndexed { i, r ->
            val col = if (r === d.hero) skin.accent else skin.shades[(shade++).coerceAtMost(skin.shades.lastIndex)]
            round(ShareBox(x, b.y + 54f, widths[i], 40f), 8f, col)
            x += widths[i] + gap
            val cell = b.w / cols
            val lx = b.x + (i % cols) * cell
            val ly = b.y + 142f + (i / cols) * 48f
            fill.color = col
            c.drawCircle(lx + 10f, ly - 10f, 10f, fill)
            val pct = text(30f, bold = true)
            val pw = pct.measureText(" ${r.percent}%")
            val used = put(r.label, lx + 32f, ly, text(30f), cell - 32f - pw - 20f, 22f)
            c.drawText(" ${r.percent}%", lx + 32f + used, ly, pct)
        }
    }
}

private fun statsBlock(d: ShareCardData, f: ShareFormat): Block? {
    val n = d.stats.size
    if (n == 0) return null
    val cols = if (f.landscape) minOf(n, 2) else when (n) { 1 -> 1; 2, 4 -> 2; else -> 3 }
    return Block(((n + cols - 1) / cols - 1) * f.step + 88f) { b ->
        val cell = b.w / cols
        d.stats.forEachIndexed { i, st ->
            val x = b.x + (i % cols) * cell
            val y = b.y + 46f + (i / cols) * f.step
            put(st.value, x, y, text(if (f == ShareFormat.TALL_4_3) 46f else 52f, bold = true), cell - 24f, 22f)
            put(st.label, x, y + 37f, text(26f, skin.soft), cell - 24f, 20f)
        }
    }
}

/** [data] 是 [ShareCardData.only] 篩過的：沒選的東西已經不在裡面，這裡有什麼就畫什麼。 */
fun renderShareCard(data: ShareCardData, f: ShareFormat, t: ShareTemplate = ShareTemplate.BUBBLES): Bitmap {
    val bmp = Bitmap.createBitmap(f.w, f.h, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    when (t) {
        ShareTemplate.BUBBLES -> Pen(c, NIGHT).staged(data, f, 244f, listOfNotNull(hoursBlock(data, f), statsBlock(data, f))) { lead ->
            bubbleHead(data, f, lead)
            bubbles(data, lead)
        }
        ShareTemplate.BLOCKS -> Pen(c, PALE).staged(data, f, 154f, listOfNotNull(hoursBlock(data, f), statsBlock(data, f))) { lead ->
            plainHead(L.t("我的訊息都來自誰？", "Who do my messages come from?"), data, f, lead)
            blocks(data, lead)
        }
        ShareTemplate.CLOCK -> Pen(c, COBALT).staged(data, f, 154f, listOfNotNull(ratioBlock(data, f), statsBlock(data, f))) { lead ->
            plainHead(L.t("我都幾點在聊？", "When do I chat?"), data, f, lead)
            clock(data, lead)
        }
        ShareTemplate.RECEIPT -> Pen(c, PALE).receipt(data, f)
    }
    return bmp
}

private fun Pen.staged(d: ShareCardData, f: ShareFormat, headerH: Float, side: List<Block>, lead: Pen.(ShareBox) -> Unit) {
    c.drawColor(skin.bg)
    // 橫式只剩一兩格數字時，右欄會空一大片：改放到署名同一列，主圖用整個寬度
    val strip = f.landscape && side.size == 1 && d.stats.size in 1..2 && side[0].height < 100f
    val stage = shareStage(f, headerH, if (strip) emptyList() else side.map { it.height })
    lead(stage.lead)
    if (strip) d.stats.forEachIndexed { i, st ->
        val cell = 300f
        val x = f.w - f.pad - (i * cell)
        put(st.value, x, stage.footerY + 26f, text(46f, bold = true, align = Paint.Align.RIGHT), cell - 24f, 22f)
        put(st.label, x, stage.footerY + 61f, text(25f, skin.soft, align = Paint.Align.RIGHT), cell - 24f, 20f)
    } else side.forEachIndexed { i, b -> b.draw(this, stage.side[i]) }
    footer(f.pad, stage.footerY)
}

private fun Pen.plainHead(title: String, d: ShareCardData, f: ShareFormat, lead: ShareBox) {
    put(title, f.pad, f.top + 56f, text(64f, bold = true), lead.w, 36f)
    c.drawText(d.period, f.pad, f.top + 108f, text(32f, skin.soft))
}

// ── 泡泡：圓的大小就是比例，跟 App 記號的三個圓同一個語言 ──

private fun Pen.bubbleHead(d: ShareCardData, f: ShareFormat, lead: ShareBox) {
    val period = text(32f, skin.soft, align = Paint.Align.RIGHT)
    c.drawText(d.period, f.w - f.pad, f.top + 40f, period)
    val room = if (f.landscape) f.leadW else lead.w - period.measureText(d.period) - 32f
    put(L.t("我的訊息都來自誰？", "Who do my messages come from?"), f.pad, f.top + 40f, text(40f, skin.soft), room, 26f)
    val y = f.top + 200f
    val big = text(150f, rgb(0x60A5FA), bold = true)
    val pct = "${d.hero.percent}%"
    c.drawText(pct, f.pad - 6f, y, big)
    val x = f.pad + big.measureText(pct) + 26f
    put(L.t("來自${d.hero.label}", "from ${d.hero.label}"), x, y, text(74f, bold = true), lead.x + lead.w - x, 36f)
}

private fun Pen.bubbles(d: ShareCardData, box: ShareBox) {
    val rows = d.rows.filter { it.percent > 0 }
    var shade = 0
    packBubbles(rows.map { it.percent }, box.w, box.h, BUBBLE_MIN_R, bubbleMaxR(box), 12f).forEachIndexed { i, b ->
        val r = rows[i]
        val col = if (r === d.hero) skin.accent else skin.shades[(shade++).coerceAtMost(skin.shades.lastIndex)]
        val cx = box.x + b.x
        val cy = box.y + b.y
        fill.color = col
        c.drawCircle(cx, cy, b.r, fill)
        val ink = if (r === d.hero) WHITE else inkOn(col)
        val size = (b.r * 0.52f).coerceIn(32f, 170f)
        put(r.label, cx, cy - b.r * 0.16f, text((b.r * 0.27f).coerceIn(24f, 84f), ink, align = Paint.Align.CENTER), b.r * 1.62f, 20f)
        c.drawText("${r.percent}%", cx, cy + size * 0.78f - b.r * 0.02f, text(size, ink, bold = true, align = Paint.Align.CENTER))
    }
}

// ── 色塊：整塊切滿，字越大佔越多 ──

private fun Pen.blocks(d: ShareCardData, box: ShareBox) {
    val rows = d.rows.filter { it.percent > 0 }
    var shade = 0
    treemap(rows.map { it.percent }, box).forEachIndexed { i, b ->
        val r = rows[i]
        val col = if (r === d.hero) skin.accent else skin.shades[(shade++).coerceAtMost(skin.shades.lastIndex)]
        val g = 5f
        val cell = ShareBox(b.x + g, b.y + g, b.w - g * 2, b.h - g * 2)
        round(cell, 18f, col)
        val ink = if (r === d.hero) WHITE else inkOn(col)
        val inset = (minOf(cell.w, cell.h) * 0.12f).coerceIn(12f, 40f)
        val lp = text((minOf(cell.w, cell.h) * 0.15f).coerceIn(24f, 60f), ink)
        put(r.label, cell.x + inset, cell.y + inset + lp.textSize * 0.85f, lp, cell.w - inset * 2, 20f)
        val np = text((minOf(cell.w * 0.42f, cell.h * 0.46f)).coerceIn(30f, 260f), ink, bold = true)
        put("${r.percent}%", cell.x + inset, cell.y + cell.h - inset - np.textSize * 0.02f, np, cell.w - inset * 2, 24f)
    }
}

// ── 時鐘：一圈 24 小時，0 點在正上方 ──

private fun Pen.clock(d: ShareCardData, box: ShareBox) {
    val max = d.hours.max().coerceAtLeast(1)
    val peak = d.hours.indexOf(d.hours.max())
    val cx = box.x + box.w / 2
    val cy = box.y + box.h / 2
    val outer = minOf(box.w, box.h) / 2 - 46f
    val inner = outer * 0.5f
    val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = inner * 0.155f
    }
    fun spoke(hr: Int, to: Float, color: Int) {
        val a = Math.toRadians(hr * 15.0 - 90)
        val (dx, dy) = cos(a).toFloat() to sin(a).toFloat()
        line.color = color
        c.drawLine(cx + dx * inner, cy + dy * inner, cx + dx * to, cy + dy * to, line)
    }
    d.hours.forEachIndexed { hr, v ->
        spoke(hr, outer, rgb(0x2F5FE0))
        if (v > 0) spoke(hr, inner + (outer - inner) * v / max, if (hr == peak) skin.accent else skin.dim)
    }
    val tick = text(30f, skin.soft, align = Paint.Align.CENTER)
    listOf(0, 6, 12, 18).forEach { hr ->
        val a = Math.toRadians(hr * 15.0 - 90)
        c.drawText("$hr", cx + cos(a).toFloat() * (outer + 34f), cy + sin(a).toFloat() * (outer + 34f) + 11f, tick)
    }
    c.drawText(L.t("最熱絡", "Peak"), cx, cy - inner * 0.28f, text((inner * 0.2f).coerceAtLeast(24f), skin.soft, align = Paint.Align.CENTER))
    val size = inner * 0.56f
    put(peakText(peak), cx, cy + size * 0.52f, text(size, bold = true, align = Paint.Align.CENTER), inner * 1.6f, 30f)
}

// ── 收據：等寬字、虛線、鋸齒邊 ──

private fun Pen.receipt(d: ShareCardData, f: ShareFormat) {
    c.drawColor(rgb(0xC9D5E6))
    val mono = Typeface.MONOSPACE
    val rows = d.rows.filter { it.percent > 0 }
    val hasHours = d.hours.size == 24 && d.hours.max() > 0
    val two = f.landscape && rows.isNotEmpty() && (d.stats.size >= 3 || hasHours)

    // 每一段的高度，單位是 1 倍字級
    val headH = 178f
    val rowsH = if (rows.isEmpty()) 0f else 44f + 56f + rows.size * 54f
    val statsH = if (d.stats.isEmpty()) 0f else 44f + d.stats.size * 54f
    val hoursH = if (!hasHours) 0f else 44f + 56f + 120f + 44f
    val footH = 44f + 84f
    val margin = 64f
    val contentH = if (two) maxOf(headH + rowsH + footH, statsH + hoursH) else headH + rowsH + statsH + hoursH + footH
    val maxPaperH = f.h - f.top - f.bottom + (if (f.landscape || f.ratio == "4:3") 20f else 0f)
    val paperW = if (two) f.w - f.pad * 2 else minOf(f.w - f.pad * 2, 860f)
    // 內容少就放大，內容多就縮小，紙張永遠放得進畫面
    val k = ((maxPaperH - margin * 2) / contentH).coerceIn(0.6f, if (two) 1.35f else 1.45f)
    val paperH = contentH * k + margin * 2
    val paper = ShareBox((f.w - paperW) / 2, (f.h - paperH) / 2, paperW, paperH)

    val teeth = (paper.w / 34f).toInt()
    val tw = paper.w / teeth
    val path = Path().apply {
        moveTo(paper.x, paper.y)
        for (i in 0 until teeth) { lineTo(paper.x + (i + 0.5f) * tw, paper.y + 16f); lineTo(paper.x + (i + 1) * tw, paper.y) }
        for (i in teeth downTo 1) { lineTo(paper.x + i * tw, paper.y + paper.h); lineTo(paper.x + (i - 0.5f) * tw, paper.y + paper.h - 16f) }
        lineTo(paper.x, paper.y + paper.h)
        close()
    }
    fill.color = WHITE
    c.drawPath(path, fill)

    val dash = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = rgb(0x94A3B8)
        pathEffect = DashPathEffect(floatArrayOf(12f, 10f), 0f)
    }
    val inset = 60f
    val colW = if (two) (paper.w - inset * 2 - 100f) / 2 else paper.w - inset * 2
    var x = paper.x + inset
    var y = paper.y + margin
    fun rule() { c.drawPath(Path().apply { moveTo(x, y + 14f * k); lineTo(x + colW, y + 14f * k) }, dash); y += 44f * k }
    fun item(label: String, value: String, strong: Boolean) {
        val vp = text(34f * k, NAVY, bold = true, align = Paint.Align.RIGHT, face = mono)
        while (vp.measureText(value) > colW * 0.56f && vp.textSize > 20f) vp.textSize -= 1f
        val vw = vp.measureText(value)
        c.drawText(value, x + colW, y + 36f * k, vp)
        val lw = put(label, x, y + 36f * k, text(32f * k, if (strong) NAVY else rgb(0x475569), bold = strong, face = mono), colW - vw - 24f, 20f)
        // 中間的點點
        fill.color = rgb(0xCBD5E1)
        var dx = x + lw + 18f
        while (dx < x + colW - vw - 14f) { c.drawCircle(dx, y + 28f * k, 2.4f, fill); dx += 15f }
        y += 54f * k
    }

    val mid = x + colW / 2
    mark(mid - 32f * k, y, 64f * k)
    put(L.t("聊天收據", "CHAT RECEIPT"), mid, y + 122f * k, text(52f * k, NAVY, bold = true, align = Paint.Align.CENTER, face = mono), colW, 28f)
    put(d.period, mid, y + 162f * k, text(28f * k, rgb(0x64748B), align = Paint.Align.CENTER, face = mono), colW, 20f)
    y += headH * k
    if (rows.isNotEmpty()) {
        rule()
        put(L.t("訊息來自誰", "Who messages me"), x, y + 28f * k, text(27f * k, rgb(0x64748B), face = mono), colW, 18f)
        y += 56f * k
        rows.forEach { item(it.label, "${it.percent}%", it === d.hero) }
    }
    val leftEnd = y
    if (two) {
        x += colW + 100f
        val used = (statsH + hoursH) * k
        y = paper.y + (paper.h - used) / 2
        val vx = paper.x + paper.w / 2
        c.drawPath(Path().apply { moveTo(vx, paper.y + 46f); lineTo(vx, paper.y + paper.h - 46f) }, dash)
    }
    if (d.stats.isNotEmpty()) {
        if (!two) rule() else y += 22f * k
        d.stats.forEach { item(it.label, it.value, false) }
    }
    if (hasHours) {
        if (!two || d.stats.isNotEmpty()) rule()
        val peak = peakText(d.hours.indexOf(d.hours.max()))
        c.drawText(L.t("幾點在聊", "Hours you chat"), x, y + 28f * k, text(27f * k, rgb(0x64748B), face = mono))
        c.drawText(L.t("最熱絡 $peak", "Peak $peak"), x + colW, y + 28f * k, text(27f * k, NAVY, bold = true, align = Paint.Align.RIGHT, face = mono))
        bars(ShareBox(x, y + 48f * k, colW, 120f * k), d.hours, mono, 22f * k)
        y += (56f + 120f + 44f) * k
    }
    if (two) { x = paper.x + inset; y = leftEnd }
    rule()
    put("RelateStats", x + colW / 2, y + 26f * k, text(30f * k, NAVY, bold = true, align = Paint.Align.CENTER, face = mono), colW, 20f)
    put(storeLine(), x + colW / 2, y + 64f * k, text(24f * k, rgb(0x64748B), align = Paint.Align.CENTER, face = mono), colW, 16f)
}
