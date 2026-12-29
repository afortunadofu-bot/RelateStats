package com.example.relatestats

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 分享圖：「我的訊息來自誰」，只有關係和比例。
 *
 * ⚠️ **長相要跟 App 畫面明顯不同**，不然直接截圖就好，沒有人需要這張。
 *    所以是深色底的海報，關係用大小不同的圓表示（跟 App 記號的三個圓同一個語言），
 *    顏色固定，不跟深淺色與圖表配色走。
 * ⚠️ **圖上不可以出現任何聯絡人的名字，也不要放訊息總數以外的個資。**
 *    這張圖是要貼到公開地方的，名字屬於別人，不是使用者一個人能決定的。
 *    自訂標籤是使用者自己取的字，照樣顯示，所以分享前一定要先給他看預覽。
 * ⚠️ 數字是「收到的訊息」（incomingCount），跟標籤分佈卡片同一個口徑，
 *    標題因此寫「來自誰」，不能寫成「我把時間花在誰身上」。
 */
data class ShareRow(val label: String, val percent: Int, val color: Int)
data class ShareStat(val value: String, val label: String)

/**
 * 一次只做**一張**圖，所有資訊都在上面。
 * [hours]：0～23 點各有多少互動。[stats]：最多 6 格重點數字。
 * [hasCustomTag]：圖上有使用者自己取名的標籤，分享前要提醒他看一下。
 */
data class ShareCardData(
    val period: String,
    val hero: ShareRow,
    val rows: List<ShareRow>,
    val hours: List<Int> = emptyList(),
    val stats: List<ShareStat> = emptyList(),
    val hasCustomTag: Boolean = false
)

/** 分享圖專用的 campaign，跟「分享給朋友」分開算，才知道是哪一個帶人來。 */
private const val SHARE_CARD_URL =
    "https://play.google.com/store/apps/details?id=com.relatestats.app&referrer=" +
        "utm_source%3Drelatestats%26utm_medium%3Dapp%26utm_campaign%3Dsharecard"

private const val MAX_ROWS = 6

/** 最大餘數法：四捨五入各算各的會加出 99 或 101，貼出去第一個被抓的就是這個。 */
fun percentsOf(values: List<Int>): List<Int> {
    val total = values.sumOf { it.toLong() }
    if (total <= 0L) return values.map { 0 }
    val floors = values.map { (it * 100L / total).toInt() }.toMutableList()
    val order = values.indices.sortedByDescending { values[it] * 100L % total }
    for (i in order.take(100 - floors.sum())) floors[i]++
    return floors
}

/**
 * 沒有任何一種「已經分類」的關係時回傳 null —— 整張圖只寫「未分類 100%」沒有分享的意義。
 * 系統通知不是人，不算進來。
 */
fun buildShareCardData(b: RelateViewModel.OverviewBundle, filter: DateFilter, weekStart: Int): ShareCardData? {
    val people = b.catStats.filter { it.category.id != ContactCategory.SYSTEM.id && it.incomingCount > 0 }
        .sortedByDescending { it.incomingCount }
    if (people.none { it.category.id != ContactCategory.OTHER.id }) return null
    val pct = percentsOf(people.map { it.incomingCount })
    val all = people.mapIndexed { i, st ->
        st.category.id to ShareRow(ContactCategory.displayLabel(st.category), pct[i], st.category.color.toArgb())
    }
    val hero = all.first { it.first != ContactCategory.OTHER.id }.second
    if (hero.percent == 0) return null
    val rows = all.map { it.second }
    val shown = if (rows.size <= MAX_ROWS) rows else rows.take(MAX_ROWS - 1) + ShareRow(
        L.t("其他", "Others"),
        rows.drop(MAX_ROWS - 1).sumOf { it.percent },
        AppColors.TextTertiary.toArgb()
    )
    val builtIn = ContactCategory.seedCategories.map { it.id }.toSet()
    val shownTags = if (rows.size <= MAX_ROWS) all else all.take(MAX_ROWS - 1)
    return ShareCardData(
        period = sharePeriod(filter, weekStart),
        hero = hero,
        rows = shown,
        hours = (0..23).map { h -> b.heatmap.sumOf { day -> day[h] } },
        stats = shareStats(b, people),
        hasCustomTag = shownTags.any { it.first !in builtIn }
    )
}

/** 訊息數與人數只算「人」（不含系統通知），跟上面的比例同一個口徑。沒有值的格子不放。 */
private fun shareStats(b: RelateViewModel.OverviewBundle, people: List<CategoryStat>): List<ShareStat> = buildList {
    add(ShareStat(String.format(Locale.US, "%,d", people.sumOf { it.incomingCount }), L.t("收到的訊息", "Messages received")))
    add(ShareStat("${b.leaderboard.count { it.category.id != ContactCategory.SYSTEM.id }}", L.t("互動對象", "People")))
    val appTotal = b.appStats.sumOf { it.incomingCount }
    b.appStats.maxByOrNull { it.incomingCount }?.takeIf { it.incomingCount > 0 }?.let {
        add(ShareStat("${appLabel(it.appName)} ${(it.incomingCount * 100f / appTotal).roundToInt()}%", L.t("最常用的 App", "Top app")))
    }
    // 只有一天的話，「最忙的一天」就是那天，沒有意義
    val busiest = b.extras.busiestDayCount
    if (busiest in 1 until b.extras.weekdayMsgs + b.extras.weekendMsgs) {
        add(ShareStat(b.extras.busiestDayLabel, L.t("最忙的一天．$busiest 則", "Busiest day · $busiest msgs")))
    }
    val stay = b.appStats.sumOf { it.totalDurationSeconds }
    if (stay >= 60) add(ShareStat(formatDuration(stay), L.t("停留時間", "Time in chat")))
    add(ShareStat(b.persona.title, L.t("社交人格", "Social type")))
}

private fun sharePeriod(filter: DateFilter, weekStart: Int): String {
    val fmt = if (L.isEn) SimpleDateFormat("MMM d", Locale.US) else SimpleDateFormat("M/d", Locale.TAIWAN)
    fun span(a: Long, b: Long) = "${fmt.format(Date(a))} – ${fmt.format(Date(b))}"
    return when (filter.type) {
        FilterType.SPECIFIC_DAY -> fmt.format(Date(filter.timestamp))
        FilterType.WEEK -> span(
            getStartOfWeekTimestamp(filter.timestamp, weekStart),
            getEndOfWeekTimestamp(filter.timestamp, weekStart)
        )
        FilterType.RANGE -> span(
            minOf(filter.timestamp, filter.endTimestamp), maxOf(filter.timestamp, filter.endTimestamp)
        )
        FilterType.ALL -> L.t("開始記錄到現在", "Since I started")
    }
}

data class Bubble(val x: Float, val y: Float, val r: Float)

/**
 * 把圓一個一個貼著排進 [w]×[h]，再整團放大到剛好放得下，回傳的座標以左上角為原點。
 * 面積照比例；太小的圓會放大到 [minR]，不然裡面寫不下字（數字有印出來，不會誤導）。
 */
fun packBubbles(values: List<Int>, w: Float, h: Float, minR: Float, maxR: Float, gap: Float): List<Bubble> {
    if (values.isEmpty()) return emptyList()
    var floor = 0f
    var out = emptyList<Bubble>()
    repeat(10) {
        val radii = values.map { sqrt(it.coerceAtLeast(0).toFloat()).coerceAtLeast(maxOf(floor, 0.01f)) }
        val g = gap * (radii.max() / maxR)
        val placed = ArrayList<Bubble>()
        // 整團放進框裡要縮多少：越小越好，最大的那個決定
        fun spread(extra: Bubble?): Float {
            val all = if (extra == null) placed else placed + extra
            val bw = all.maxOf { it.x + it.r } - all.minOf { it.x - it.r }
            val bh = all.maxOf { it.y + it.r } - all.minOf { it.y - it.r }
            return maxOf(bw / w, bh / h)
        }
        radii.forEachIndexed { i, r ->
            if (i == 0) { placed.add(Bubble(0f, 0f, r)); return@forEachIndexed }
            val spots = ArrayList<Bubble>()
            placed.forEach { a ->
                for (deg in 0 until 360 step 6) {
                    val t = Math.toRadians(deg.toDouble())
                    val d = a.r + r + g
                    spots.add(Bubble(a.x + d * cos(t).toFloat(), a.y + d * sin(t).toFloat(), r))
                }
            }
            val ok = spots.filter { p -> placed.all { q -> hypot(p.x - q.x, p.y - q.y) >= p.r + q.r + g * 0.98f } }
            placed.add(ok.minWith(compareBy({ spread(it) }, { hypot(it.x - placed[0].x, it.y - placed[0].y) })))
        }
        val k = minOf(1f / spread(null), maxR / radii.max())
        val minX = placed.minOf { it.x - it.r }
        val minY = placed.minOf { it.y - it.r }
        val offX = (w - (placed.maxOf { it.x + it.r } - minX) * k) / 2
        val offY = (h - (placed.maxOf { it.y + it.r } - minY) * k) / 2
        out = placed.map { Bubble((it.x - minX) * k + offX, (it.y - minY) * k + offY, it.r * k) }
        if (out.minOf { it.r } >= minR * 0.99f) return out
        floor = minR / k
    }
    return out
}

private const val POSTER_BG = 0xFF0F172A.toInt()
private const val POSTER_BLUE = 0xFF3B82F6.toInt()
private val POSTER_GREYS = intArrayOf(
    0xFFE2E8F0.toInt(), 0xFFB6C0CF.toInt(), 0xFF8C99AD.toInt(), 0xFF5B6B83.toInt(), 0xFF3D4C63.toInt(), 0xFF2F3C51.toInt()
)

/** 左上角加寬高 */
data class ShareBox(val x: Float, val y: Float, val w: Float, val h: Float)

/**
 * 四種版面的座標。直式由上往下排，橫式分左右兩欄（左邊關係、右邊時段與數字）。
 * [bars] 是長條圖的範圍，標題寫在它上面、刻度寫在它下面。[statsY] 是第一列數字的基線。
 */
enum class ShareFormat(
    val ratio: String, val landscape: Boolean, val w: Int, val h: Int, val pad: Float,
    val titleY: Float, val headY: Float, val bubbles: ShareBox,
    val barsTitleY: Float, val bars: ShareBox,
    val statsY: Float, val statsStep: Float, val footerY: Float
) {
    TALL_16_9("16:9", false, 1080, 1920, 80f, 236f, 396f, ShareBox(80f, 460f, 920f, 670f), 1210f, ShareBox(80f, 1244f, 920f, 146f), 1520f, 116f, 1742f),
    TALL_4_3("4:3", false, 1080, 1440, 80f, 116f, 266f, ShareBox(80f, 320f, 920f, 480f), 862f, ShareBox(80f, 888f, 920f, 112f), 1112f, 104f, 1318f),
    WIDE_16_9("16:9", true, 1920, 1080, 90f, 136f, 300f, ShareBox(90f, 356f, 940f, 550f), 262f, ShareBox(1130f, 310f, 700f, 190f), 640f, 124f, 950f),
    WIDE_4_3("4:3", true, 1440, 1080, 72f, 128f, 286f, ShareBox(72f, 340f, 700f, 570f), 262f, ShareBox(840f, 310f, 528f, 190f), 640f, 124f, 950f);

    companion object {
        fun of(ratio: String, landscape: Boolean) = entries.first { it.ratio == ratio && it.landscape == landscape }
    }
}

const val BUBBLE_MIN_R = 58f
fun bubbleMaxR(box: ShareBox) = minOf(300f, box.h * 0.49f)

fun renderShareCard(data: ShareCardData, f: ShareFormat): Bitmap {
    val w = f.w
    val h = f.h
    val pad = f.pad
    val white = 0xFFFFFFFF.toInt()
    val soft = 0xB3FFFFFF.toInt()
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bmp)
    c.drawColor(POSTER_BG)

    fun text(size: Float, color: Int, bold: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }
    // 自訂標籤可以很長：先縮字，縮到底還是放不下才切斷
    fun fitted(s: String, p: TextPaint, maxW: Float, minSize: Float): String {
        while (p.measureText(s) > maxW && p.textSize > minSize) p.textSize -= 2f
        return TextUtils.ellipsize(s, p, maxW, TextUtils.TruncateAt.END).toString()
    }

    val period = text(32f, soft).apply { textAlign = Paint.Align.RIGHT }
    c.drawText(data.period, w - pad, f.titleY, period)
    val title = text(40f, soft)
    c.drawText(fitted(L.t("我的訊息都來自誰？", "Who do my messages come from?"), title, (if (f.landscape) f.bubbles.w else w - pad * 2 - period.measureText(data.period) - 32f), 26f), pad, f.titleY, title)

    val big = text(150f, 0xFF60A5FA.toInt(), bold = true)
    val pct = "${data.hero.percent}%"
    c.drawText(pct, pad - 6f, f.headY, big)
    val lineX = pad + big.measureText(pct) + 26f
    val line = text(74f, white, bold = true)
    c.drawText(fitted(L.t("來自${data.hero.label}", "from ${data.hero.label}"), line, f.bubbles.x + f.bubbles.w - lineX, 36f), lineX, f.headY, line)

    // 關係：圓的大小就是比例
    val rows = data.rows.filter { it.percent > 0 }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    var grey = 0
    packBubbles(rows.map { it.percent }, f.bubbles.w, f.bubbles.h, BUBBLE_MIN_R, bubbleMaxR(f.bubbles), 12f).forEachIndexed { i, b ->
        val r = rows[i]
        val col = if (r === data.hero) POSTER_BLUE else POSTER_GREYS[(grey++).coerceAtMost(POSTER_GREYS.lastIndex)]
        fill.color = col
        val cx = f.bubbles.x + b.x
        val cy = f.bubbles.y + b.y
        c.drawCircle(cx, cy, b.r, fill)
        val light = (android.graphics.Color.red(col) * 299 + android.graphics.Color.green(col) * 587 + android.graphics.Color.blue(col) * 114) / 1000 > 145
        val ink = if (light) POSTER_BG else white
        val np = text((b.r * 0.52f).coerceIn(32f, 140f), ink, bold = true).apply { textAlign = Paint.Align.CENTER }
        val lp = text((b.r * 0.27f).coerceIn(24f, 64f), ink).apply { textAlign = Paint.Align.CENTER }
        c.drawText(fitted(r.label, lp, b.r * 1.62f, 20f), cx, cy - b.r * 0.16f, lp)
        c.drawText("${r.percent}%", cx, cy + np.textSize * 0.78f - b.r * 0.02f, np)
    }

    // 幾點在聊：24 根，最高的那根標藍
    val maxHour = data.hours.maxOrNull() ?: 0
    if (data.hours.size == 24 && maxHour > 0) {
        val peak = data.hours.indexOf(maxHour)
        val box = f.bars
        val bottom = box.y + box.h
        c.drawText(L.t("幾點在聊", "Hours you chat"), box.x, f.barsTitleY, text(32f, soft))
        c.drawText(L.t("最熱絡 $peak:00", "Peak $peak:00"), box.x + box.w, f.barsTitleY, text(32f, white, bold = true).apply { textAlign = Paint.Align.RIGHT })
        val step = box.w / 24f
        val side = step * 0.13f
        data.hours.forEachIndexed { hr, v ->
            val barH = (v * box.h / maxHour).coerceAtLeast(6f)
            fill.color = if (hr == peak) POSTER_BLUE else 0xFF5B6B83.toInt()
            c.drawRoundRect(RectF(box.x + hr * step + side, bottom - barH, box.x + (hr + 1) * step - side, bottom), 6f, 6f, fill)
        }
        val tick = text(24f, 0x99FFFFFF.toInt()).apply { textAlign = Paint.Align.CENTER }
        listOf(0, 6, 12, 18, 23).forEach { c.drawText("$it", box.x + (it + 0.5f) * step, bottom + 34f, tick) }
    }

    // 重點數字：最多六格，直式三欄、橫式兩欄，跟長條圖同寬
    val cols = if (f.landscape || data.stats.size == 4) 2 else 3
    val cell = f.bars.w / cols
    data.stats.take(6).forEachIndexed { i, st ->
        val x = f.bars.x + (i % cols) * cell
        val y = f.statsY + (i / cols) * f.statsStep
        val vp = text(if (f == ShareFormat.TALL_4_3) 46f else 52f, white, bold = true)
        c.drawText(fitted(st.value, vp, cell - 24f, 22f), x, y, vp)
        val lp = text(26f, soft)
        c.drawText(fitted(st.label, lp, cell - 24f, 20f), x, y + 37f, lp)
    }

    // 署名：記號比例同 BrandMark，顏色固定
    val m = 64f
    val my = f.footerY
    fill.color = 0xFF1E293B.toInt()
    c.drawRoundRect(RectF(pad, my, pad + m, my + m), m * 0.26f, m * 0.26f, fill)
    listOf(Triple(0.278f, 0.083f, 0x8CFFFFFF.toInt()), Triple(0.444f, 0.120f, 0xD9FFFFFF.toInt()), Triple(0.648f, 0.167f, POSTER_BLUE))
        .forEach { (cx, rr, col) ->
            fill.color = col
            c.drawCircle(pad + m * cx, my + m / 2, m * rr, fill)
        }
    c.drawText("RelateStats", pad + m + 20f, my + 28f, text(32f, white, bold = true))
    c.drawText(L.t("Android 限定．Google Play 免費下載", "Android only · Free on Google Play"), pad + m + 20f, my + 61f, text(25f, soft))
    return bmp
}

/**
 * 概況頁上的分享入口：左邊一句結果加按鈕，右邊是成品縮圖。
 *
 * ⚠️ 不要改回標籤分佈底下的一行小字 —— 實機上看起來像註解，沒有人會發現（2026-12-29）。
 */
@Composable
fun ShareEntryCard(data: ShareCardData) {
    var open by remember { mutableStateOf(false) }
    val thumb by produceState<Bitmap?>(null, data, L.isEn) {
        value = withContext(Dispatchers.Default) {
            runCatching {
                val full = renderShareCard(data, ShareFormat.TALL_4_3)
                Bitmap.createScaledBitmap(full, 432, 576, true).also { if (it !== full) full.recycle() }
            }.getOrNull()
        }
    }
    Panel {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${data.hero.percent}%", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.inkOf(Color(data.hero.color)))
                Text(
                    L.t("的訊息來自${data.hero.label}", "of messages are from ${data.hero.label}"),
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                    maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { open = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary, contentColor = AppColors.OnBrand),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(L.t("做成分享圖", "Make a share image"), fontSize = T.Body, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            // 縮圖還沒畫好時先占位，卡片才不會跳高
            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).width(102.dp).height(136.dp)) {
                thumb?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = L.t("分享圖預覽", "Share image preview"),
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize().rotate(4f).clip(RoundedCornerShape(8.dp)).clickable { open = true }
                    )
                }
            }
        }
    }
    if (open) ShareCardDialog(data) { open = false }
}

private fun shareCardIntent(context: Context, bmp: Bitmap): Intent? = runCatching {
    val dir = File(context.cacheDir, "sharecard").apply { mkdirs() }
    dir.listFiles()?.forEach { runCatching { it.delete() } }
    val file = File(dir, "RelateStats_${System.currentTimeMillis()}.png")
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, L.t("我的訊息都來自誰？你的呢？\n", "Who do my messages come from? How about yours?\n") + SHARE_CARD_URL)
        clipData = ClipData.newRawUri("", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}.getOrNull()

@Composable
fun ShareCardDialog(data: ShareCardData, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var ratio by rememberSaveable { mutableStateOf("16:9") }
    var wide by rememberSaveable { mutableStateOf(false) }
    val format = ShareFormat.of(ratio, wide)
    // 換比例時先留著上一張，畫好才換，不會閃一下空白
    val drawn by produceState<Pair<ShareFormat, Bitmap>?>(null, data, format, L.isEn) {
        value = withContext(Dispatchers.Default) { runCatching { format to renderShareCard(data, format) }.getOrNull() }
    }
    val screenH = LocalConfiguration.current.screenHeightDp
    val maxH = (screenH * 0.86f).dp
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = maxH)
                .background(AppColors.Background, RoundedCornerShape(D.Radius))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                SegBar(listOf("16:9" to "16:9", "4:3" to "4:3"), ratio) { ratio = it }
                SegBar(listOf("V" to L.t("直式", "Portrait"), "H" to L.t("橫式", "Landscape")), if (wide) "H" else "V") { wide = it == "H" }
            }
            Spacer(modifier = Modifier.height(12.dp))
            // 高度固定：換比例時按鈕不會跳位置，直式 16:9 也不會把「分享」擠出畫面
            Box(modifier = Modifier.fillMaxWidth().height((screenH * 0.52f).dp), contentAlignment = Alignment.Center) {
                drawn?.let { (fmt, image) ->
                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = L.t("分享圖預覽：${data.hero.percent}% 來自${data.hero.label}", "Preview: ${data.hero.percent}% from ${data.hero.label}"),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.aspectRatio(fmt.w.toFloat() / fmt.h, matchHeightConstraintsFirst = !fmt.landscape).clip(RoundedCornerShape(D.Radius))
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            if (data.hasCustomTag) {
                Text(
                    L.t("自己取的標籤會照樣顯示，分享前看一下。", "Tags you named yourself appear as written, so check before sharing."),
                    fontSize = T.Label, color = AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    enabled = drawn?.first == format,
                    onClick = {
                        val ok = drawn?.second?.let { shareCardIntent(context, it) }?.let { i ->
                            runCatching { context.startActivity(Intent.createChooser(i, L.t("分享圖片", "Share image"))) }.isSuccess
                        } ?: false
                        if (ok) onDismiss()
                        else Toast.makeText(context, L.t("圖片沒有做出來，請再試一次", "Couldn't create the image. Please try again."), Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary, contentColor = AppColors.OnBrand),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(L.t("分享", "Share"), fontWeight = FontWeight.Bold) }
            }
        }
    }
}
