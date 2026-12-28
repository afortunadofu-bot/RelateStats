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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 分享圖：「我的訊息來自誰」，只有關係和比例。
 *
 * ⚠️ **圖上不可以出現任何聯絡人的名字，也不要放訊息總數以外的個資。**
 *    這張圖是要貼到公開地方的，名字屬於別人，不是使用者一個人能決定的。
 *    自訂標籤是使用者自己取的字，照樣顯示，所以分享前一定要先給他看預覽。
 * ⚠️ 數字是「收到的訊息」（incomingCount），跟標籤分佈卡片同一個口徑，
 *    標題因此寫「來自誰」，不能寫成「我把時間花在誰身上」。
 */
data class ShareRow(val label: String, val percent: Int, val color: Int)
data class ShareCardData(val period: String, val hero: ShareRow, val rows: List<ShareRow>)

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
fun buildShareCardData(stats: List<CategoryStat>, filter: DateFilter, weekStart: Int): ShareCardData? {
    val people = stats.filter { it.category.id != ContactCategory.SYSTEM.id && it.incomingCount > 0 }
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
        L.t("其他", "Everyone else"),
        rows.drop(MAX_ROWS - 1).sumOf { it.percent },
        AppColors.TextTertiary.toArgb()
    )
    return ShareCardData(sharePeriod(filter, weekStart), hero, shown)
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

/** 1080×1350（4:5），IG 與 Threads 的動態都不會被裁到。 */
fun renderShareCard(data: ShareCardData): Bitmap {
    val w = 1080
    val h = 1350
    val pad = 88f
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bmp)
    val ink = AppColors.TextPrimary.toArgb()
    val soft = AppColors.TextSecondary.toArgb()
    val track = AppColors.BorderLight.toArgb()
    c.drawColor(AppColors.Surface.toArgb())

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

    val title = text(46f, ink, bold = true)
    c.drawText(fitted(L.t("我的訊息都來自誰？", "Who do my messages come from?"), title, w - pad * 2, 32f), pad, 136f, title)
    c.drawText(data.period, pad, 194f, text(36f, soft))

    val big = text(230f, ink, bold = true)
    c.drawText("${data.hero.percent}%", pad - 8f, 440f, big)
    val heroLine = text(64f, ink, bold = true)
    c.drawText(fitted(L.t("來自${data.hero.label}", "from ${data.hero.label}"), heroLine, w - pad * 2, 40f), pad, 536f, heroLine)

    val top = 640f
    val rowH = 88f
    val labelW = 250f
    val pctW = 120f
    val barX = pad + labelW
    val barW = w - pad * 2 - labelW - pctW
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    data.rows.forEachIndexed { i, r ->
        val y = top + i * rowH
        val lp = text(38f, ink)
        c.drawText(fitted(r.label, lp, labelW - 24f, 28f), pad, y + 13f, lp)
        fill.color = track
        c.drawRoundRect(RectF(barX, y - 11f, barX + barW, y + 11f), 11f, 11f, fill)
        if (r.percent > 0) {
            fill.color = r.color
            c.drawRoundRect(RectF(barX, y - 11f, barX + (barW * r.percent / 100f).coerceAtLeast(22f), y + 11f), 11f, 11f, fill)
        }
        val pp = text(38f, ink, bold = true).apply { textAlign = Paint.Align.RIGHT }
        c.drawText("${r.percent}%", w - pad, y + 13f, pp)
    }

    // 署名：記號比例同 BrandMark，顏色固定
    fill.color = track
    c.drawRect(pad, 1186f, w - pad, 1188f, fill)
    val m = 76f
    val my = 1222f
    fill.color = 0xFF0F172A.toInt()
    c.drawRoundRect(RectF(pad, my, pad + m, my + m), m * 0.26f, m * 0.26f, fill)
    listOf(Triple(0.278f, 0.083f, 0x8CFFFFFF.toInt()), Triple(0.444f, 0.120f, 0xD9FFFFFF.toInt()), Triple(0.648f, 0.167f, 0xFF3B82F6.toInt()))
        .forEach { (cx, rr, col) ->
            fill.color = col
            c.drawCircle(pad + m * cx, my + m / 2, m * rr, fill)
        }
    c.drawText("RelateStats", pad + m + 24f, my + 33f, text(36f, ink, bold = true))
    c.drawText(L.t("Android 限定．Google Play 免費下載", "Android only · Free on Google Play"), pad + m + 24f, my + 74f, text(28f, soft))
    return bmp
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
    val bmp = remember(data) { renderShareCard(data) }
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.86f).dp
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(max = maxH)
                .background(AppColors.Background, RoundedCornerShape(D.Radius))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = L.t("分享圖預覽：${data.hero.percent}% 來自${data.hero.label}", "Preview: ${data.hero.percent}% from ${data.hero.label}"),
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(D.Radius))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                L.t("圖上只有關係和比例，沒有任何人的名字。自己取的標籤會照樣顯示，分享前看一下。",
                    "The image shows only relationships and percentages, never a contact's name. Tags you named yourself appear as written, so check before sharing."),
                fontSize = T.Label, color = AppColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val ok = shareCardIntent(context, bmp)?.let { i ->
                            runCatching { context.startActivity(Intent.createChooser(i, L.t("分享圖片", "Share image"))) }.isSuccess
                        } ?: false
                        if (ok) onDismiss()
                        else Toast.makeText(context, L.t("圖片沒有做出來，請再試一次", "Couldn't create the image. Please try again."), Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(L.t("分享", "Share"), fontWeight = FontWeight.Bold) }
            }
        }
    }
}
