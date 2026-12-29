package com.example.relatestats

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.rounded.Check
import androidx.compose.ui.semantics.Role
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
 * 分享圖的資料、入口卡片與預覽視窗。畫圖本身在 ShareTemplates.kt。
 *
 * ⚠️ **長相要跟 App 畫面明顯不同**，不然直接截圖就好，沒有人需要這張。
 * ⚠️ **圖上不可以出現任何聯絡人的名字。** 這張圖是要貼到公開地方的，
 *    名字屬於別人，不是使用者一個人能決定的。
 *    自訂標籤是使用者自己取的字，可能就是某個人的名字，所以可以單獨關掉（[ShareItem.TAGS]）。
 * ⚠️ 比例是「收到的訊息」（incomingCount），跟標籤分佈卡片同一個口徑，
 *    標題因此寫「來自誰」，不能寫成「我把時間花在誰身上」。
 */
data class ShareRow(val label: String, val percent: Int, val color: Int, val custom: Boolean = false)
data class ShareStat(val item: ShareItem, val value: String, val label: String)

/** 使用者可以選要不要放的東西，順序就是選項的順序。 */
enum class ShareItem(val zh: String, val en: String) {
    RATIO("訊息來自誰", "Who messages me"),
    TAGS("自訂標籤", "My own tags"),
    HOURS("幾點在聊", "Hours"),
    MSGS("訊息數", "Messages"),
    PEOPLE("互動對象", "People"),
    APP("最常用的 App", "Top app"),
    BUSIEST("最忙的一天", "Busiest day"),
    STAY("停留時間", "Time in chat"),
    PERSONA("社交人格", "Social type");

    val label: String get() = L.t(zh, en)
}

/** [hours]：0～23 點各有多少互動。[stats]：最多 6 格重點數字。 */
data class ShareCardData(
    val period: String,
    val hero: ShareRow,
    val rows: List<ShareRow>,
    val hours: List<Int> = emptyList(),
    val stats: List<ShareStat> = emptyList()
) {
    /** 這段期間有哪些東西可以放。沒有自訂標籤就不會出現那個選項。 */
    val available: List<ShareItem> get() = ShareItem.entries.filter { item ->
        when (item) {
            ShareItem.RATIO -> true
            ShareItem.TAGS -> rows.any { it.custom }
            ShareItem.HOURS -> hours.any { it > 0 }
            else -> stats.any { it.item == item }
        }
    }

    /**
     * 拿掉 [hidden] 之後的資料。[t] 的主角不受影響，拿掉就沒有圖了。
     * 關掉自訂標籤是併進「其他」，不是刪掉，剩下的比例才會是對的。
     */
    fun only(hidden: Set<ShareItem>, t: ShareTemplate): ShareCardData {
        // 收據沒有主角，全部關掉會剩一張空紙，所以至少留下比例
        val nothing = t.lead == null && available.all { it in hidden || it == ShareItem.TAGS }
        fun off(i: ShareItem) = i in hidden && i != t.lead && !(nothing && i == ShareItem.RATIO)
        var shown = rows
        if (off(ShareItem.TAGS) && rows.any { it.custom }) {
            val (merged, kept) = rows.partition { it.custom || it.label == L.t("其他", "Others") }
            shown = kept + ShareRow(L.t("其他", "Others"), merged.sumOf { it.percent }, merged.first().color)
            shown = shown.sortedByDescending { it.percent }
        }
        return copy(
            hero = shown.firstOrNull { it == hero } ?: shown.filter { it.percent > 0 }.let { live ->
                // 「來自其他」「來自未分類」當標題沒有意義，先找叫得出名字的
                val vague = setOf(L.t("其他", "Others"), ContactCategory.displayLabel(ContactCategory.OTHER))
                live.firstOrNull { it.label !in vague } ?: live.first()
            },
            rows = if (off(ShareItem.RATIO)) emptyList() else shown,
            hours = if (off(ShareItem.HOURS)) emptyList() else hours,
            stats = stats.filterNot { off(it.item) }
        )
    }
}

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
    val builtIn = ContactCategory.seedCategories.map { it.id }.toSet()
    val all = people.mapIndexed { i, st ->
        st.category.id to ShareRow(ContactCategory.displayLabel(st.category), pct[i], st.category.color.toArgb(), st.category.id !in builtIn)
    }
    val hero = all.first { it.first != ContactCategory.OTHER.id }.second
    if (hero.percent == 0) return null
    val rows = all.map { it.second }
    val shown = if (rows.size <= MAX_ROWS) rows else rows.take(MAX_ROWS - 1) + ShareRow(
        L.t("其他", "Others"),
        rows.drop(MAX_ROWS - 1).sumOf { it.percent },
        AppColors.TextTertiary.toArgb()
    )
    return ShareCardData(
        period = sharePeriod(filter, weekStart),
        hero = hero,
        rows = shown,
        hours = (0..23).map { h -> b.heatmap.sumOf { day -> day[h] } },
        stats = shareStats(b, people)
    )
}

/** 訊息數與人數只算「人」（不含系統通知），跟上面的比例同一個口徑。沒有值的格子不放。 */
private fun shareStats(b: RelateViewModel.OverviewBundle, people: List<CategoryStat>): List<ShareStat> = buildList {
    add(ShareStat(ShareItem.MSGS, String.format(Locale.US, "%,d", people.sumOf { it.incomingCount }), L.t("收到的訊息", "Messages received")))
    add(ShareStat(ShareItem.PEOPLE, "${b.leaderboard.count { it.category.id != ContactCategory.SYSTEM.id }}", L.t("互動對象", "People")))
    val appTotal = b.appStats.sumOf { it.incomingCount }
    b.appStats.maxByOrNull { it.incomingCount }?.takeIf { it.incomingCount > 0 }?.let {
        add(ShareStat(ShareItem.APP, "${appLabel(it.appName)} ${(it.incomingCount * 100f / appTotal).roundToInt()}%", L.t("最常用的 App", "Top app")))
    }
    // 只有一天的話，「最忙的一天」就是那天，沒有意義
    val busiest = b.extras.busiestDayCount
    if (busiest in 1 until b.extras.weekdayMsgs + b.extras.weekendMsgs) {
        add(ShareStat(ShareItem.BUSIEST, b.extras.busiestDayLabel, L.t("最忙的一天．$busiest 則", "Busiest day · $busiest msgs")))
    }
    val stay = b.appStats.sumOf { it.totalDurationSeconds }
    if (stay >= 60) add(ShareStat(ShareItem.STAY, formatDuration(stay), L.t("停留時間", "Time in chat")))
    add(ShareStat(ShareItem.PERSONA, b.persona.title, L.t("社交人格", "Social type")))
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

private fun shareCardIntent(context: Context, bmp: Bitmap, t: ShareTemplate): Intent? = runCatching {
    val dir = File(context.cacheDir, "sharecard").apply { mkdirs() }
    dir.listFiles()?.forEach { runCatching { it.delete() } }
    val file = File(dir, "RelateStats_${System.currentTimeMillis()}.png")
    file.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, (
            if (t == ShareTemplate.CLOCK) L.t("我都幾點在聊？你呢？\n", "When do I chat? How about you?\n")
            else L.t("我的訊息都來自誰？你的呢？\n", "Who do my messages come from? How about yours?\n")
        ) + SHARE_CARD_URL)
        clipData = ClipData.newRawUri("", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}.getOrNull()

/** 預覽視窗上選的東西，記住上一次的，不用每次重選。 */
private data class ShareChoice(val template: ShareTemplate, val format: ShareFormat, val hidden: Set<ShareItem>) {
    fun save() = DataRepository.setShareChoice("${template.name}|${format.name}|${hidden.joinToString(",") { it.name }}")

    companion object {
        fun load(): ShareChoice {
            val p = DataRepository.shareChoice().split("|")
            return ShareChoice(
                ShareTemplate.entries.firstOrNull { it.name == p.getOrNull(0) } ?: ShareTemplate.BUBBLES,
                ShareFormat.entries.firstOrNull { it.name == p.getOrNull(1) } ?: ShareFormat.TALL_16_9,
                p.getOrNull(2).orEmpty().split(",").mapNotNull { n -> ShareItem.entries.firstOrNull { it.name == n } }.toSet()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShareCardDialog(data: ShareCardData, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var pick by remember { mutableStateOf(ShareChoice.load()) }
    fun choose(c: ShareChoice) { pick = c; c.save() }
    val format = pick.format
    // 換選項時先留著上一張，畫好才換，不會閃一下空白
    val drawn by produceState<Pair<ShareChoice, Bitmap>?>(null, data, pick, L.isEn) {
        val want = pick
        value = withContext(Dispatchers.Default) {
            runCatching { want to renderShareCard(data.only(want.hidden, want.template), want.format, want.template) }.getOrNull()
        }
    }
    val thumbs by produceState<Map<ShareTemplate, Bitmap>>(emptyMap(), data, L.isEn) {
        ShareTemplate.entries.forEach { t ->
            val small = withContext(Dispatchers.Default) {
                runCatching {
                    val full = renderShareCard(data, ShareFormat.TALL_4_3, t)
                    Bitmap.createScaledBitmap(full, 216, 288, true).also { if (it !== full) full.recycle() }
                }.getOrNull()
            }
            if (small != null) value = value + (t to small)
        }
    }
    val screenH = LocalConfiguration.current.screenHeightDp
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = (screenH * 0.92f).dp)
                .background(AppColors.Surface, RoundedCornerShape(D.Radius))
                .padding(16.dp)
        ) {
            // 小螢幕或大字體時只捲這一段，「分享」永遠看得到
            Column(modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShareTemplate.entries.forEach { t ->
                        val on = t == pick.template
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                                .selectable(selected = on, role = Role.RadioButton) { choose(pick.copy(template = t)) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f)
                                    .border(if (on) 2.dp else 1.dp, if (on) AppColors.ActiveBlue else AppColors.BorderLight, RoundedCornerShape(10.dp))
                                    .padding(4.dp)
                            ) {
                                thumbs[t]?.let {
                                    Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.FillBounds,
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(7.dp)))
                                }
                            }
                            Text(t.label, fontSize = T.Label, maxLines = 1, softWrap = false,
                                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                                color = if (on) AppColors.TextPrimary else AppColors.TextSecondary,
                                modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SegBar(listOf("16:9" to "16:9", "4:3" to "4:3"), format.ratio) { choose(pick.copy(format = ShareFormat.of(it, format.landscape))) }
                    SegBar(listOf("V" to L.t("直式", "Portrait"), "H" to L.t("橫式", "Landscape")), if (format.landscape) "H" else "V") {
                        choose(pick.copy(format = ShareFormat.of(format.ratio, it == "H")))
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                // 高度固定：換比例時下面的選項不會跳位置
                Box(modifier = Modifier.fillMaxWidth().height((screenH * 0.38f).dp), contentAlignment = Alignment.Center) {
                    drawn?.let { (choice, image) ->
                        val fmt = choice.format
                        Image(
                            bitmap = image.asImageBitmap(),
                            contentDescription = L.t("分享圖預覽：${choice.template.label}", "Preview: ${choice.template.label}"),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.aspectRatio(fmt.w.toFloat() / fmt.h, matchHeightConstraintsFirst = !fmt.landscape)
                                .clip(RoundedCornerShape(10.dp)).border(1.dp, AppColors.BorderLight, RoundedCornerShape(10.dp))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(L.t("要放哪些", "What to include"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    data.available.filter { it != pick.template.lead }.forEach { item ->
                        // 不放「訊息來自誰」的話，標籤也不會出現在圖上
                        val hasRows = data.only(pick.hidden, pick.template).rows.isNotEmpty()
                        if (item == ShareItem.TAGS && !hasRows) return@forEach
                        ShareChip(item.label, if (item == ShareItem.RATIO) hasRows else item !in pick.hidden) { on ->
                            choose(pick.copy(hidden = if (on) pick.hidden - item else pick.hidden + item))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    // 只分享畫面上看到的那一張
                    enabled = drawn?.first == pick,
                    onClick = {
                        val ok = drawn?.let { shareCardIntent(context, it.second, it.first.template) }?.let { i ->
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

@Composable
private fun ShareChip(label: String, on: Boolean, onChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier.clip(shape)
            .background(if (on) AppColors.ActiveBlue.copy(alpha = 0.12f) else Color.Transparent)
            .border(1.dp, if (on) AppColors.ActiveBlue else AppColors.BorderStrong, shape)
            .toggleable(value = on, role = Role.Checkbox, onValueChange = onChange)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (on) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = AppColors.ActiveBlue, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(label, fontSize = T.Label, maxLines = 1, softWrap = false,
            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
            color = if (on) AppColors.TextPrimary else AppColors.TextSecondary)
    }
}
