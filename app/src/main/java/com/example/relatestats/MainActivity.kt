package com.example.relatestats

import android.accessibilityservice.AccessibilityService
import android.app.Activity
import android.app.AppOpsManager
import android.app.Notification
import com.example.relatestats.BuildConfig
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.text.SimpleDateFormat
import android.app.usage.UsageStatsManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Process
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.text.TextUtils
import android.util.Base64
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.graphics.drawable.ColorDrawable
import android.widget.Toast
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.foundation.verticalScroll
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

// ==========================================
// 1. 視覺設計系統
// ==========================================
/**
 * 一組圖表配色。
 *
 * ⚠️ 這個只換**圖表**的顏色，不換 App 本身。
 *    App 的灰白藍是介面骨架（背景、卡片、按鈕、連結），換掉會變成另一個 App；
 *    使用者要挑的是資料的顏色 —— 圓餅圖切片、長條、格子色階。
 *
 * colors[0] 同時是單色圖表（長條圖、色階格子）的主色，所以每組的第一個
 * 都必須是「單獨用也夠深、看得清楚」的顏色。
 *
 * 不進配色的東西：
 *  · 標籤色（家人／同事…）—— 使用者自己挑的，覆蓋掉等於把設定弄丟
 *  · 「上升／下降」的綠紅 —— 那是語意，不是裝飾
 */
/**
 * 一個標籤 chip 的樣式。
 *
 * ⚠️ bg 與 text 是**各自獨立的色值**，不是從彼此算出來的。
 *    舊版是「text 壓到 15% 透明度當 bg」，那在同一組裡會讓所有標籤的底色
 *    深淺一模一樣，只剩文字色有差 —— 小色塊上根本分不出來。
 *    現在兩個都明寫，底色也刻意做出深淺差。
 * @param dashed 透明底＋虛線框。留給「未分類」——它代表「還沒分」，
 *               不該長得像一個真正的標籤。
 */
data class TagStyle(val bg: Color, val text: Color, val dashed: Boolean = false)

data class ChartPalette(
    val id: String,
    /**
     * 介面強調色：連結、被選中的日期、導覽列高亮、輸入框游標。
     * ⚠️ 這個一定要跟著配色走。只換圖表與標籤的話，
     *    選了暖色配色卻看到藍色的「本週」與藍色的分頁高亮，整個畫面就是散的。
     */
    val accent: Color,
    /** 深色：填色按鈕、被選中的分頁、App 標記。配色的最深階。 */
    val brand: Color,
    /**
     * 圖表用色（6 色）。colors[0] 同時是單色圖表（長條、色階格子）的主色，必須夠深。
     * ⚠️ 設定頁色盤選擇畫面上方的預覽色條吃的就是這 6 色。
     */
    val colors: List<Color>,
    /**
     * 標籤 chip 用色（7 組），固定順序：
     *   0 伴侶／男友　1 家人　2 朋友　3 工作　4 其他　5 系統通知　6 未分類
     * ⚠️ 跟 colors 是**兩份獨立的資料**，不互相衍生，只要求色相彼此呼應。
     * ⚠️ 0–4 要靠明度差分開，不能只差色相 —— chip 很小，只有明度差看得出來。
     * ⚠️ 索引 6（未分類）是 dashed 的，所以自訂標籤配色只能挑 0–5，
     *    不然使用者會挑到一個「看起來沒分類」的樣式。
     */
    val tags: List<TagStyle>
) {
    val primary: Color get() = colors[0]
    fun at(i: Int): Color = colors[((i % colors.size) + colors.size) % colors.size]
    fun tagStyle(i: Int): TagStyle = tags[((i % tags.size) + tags.size) % tags.size]
    fun tag(i: Int): Color = tagStyle(i).text
    fun tagBg(i: Int): Color = tagStyle(i).bg
}

/**
 * 配色。
 *
 * 換的是「強調色 + 圖表色 + 標籤色」，**不換中性色** ——
 * 背景、卡片、文字、分隔線永遠是那套灰白，所以不管選哪一組，
 * App 看起來都還是同一個 App，只是換了個調性。
 */
val CHART_PALETTES = listOf(
    // A 霧灰藍
    ChartPalette(
        "mistblue",
        accent = Color(0xFF4A6373), brand = Color(0xFF3E4A54),
        colors = listOf(
            Color(0xFF3E4A54), Color(0xFF6E8695), Color(0xFFC08A85),
            Color(0xFFD3A45E), Color(0xFF6E8078), Color(0xFFDEDEDC)
        ),
        tags = listOf(
            TagStyle(Color(0xFFF4E3E1), Color(0xFF9A554F)),   // 伴侶：霧玫瑰
            TagStyle(Color(0xFFE3ECF3), Color(0xFF3C5B6E)),   // 家人：霧藍
            TagStyle(Color(0xFFE7EEEA), Color(0xFF4A6459)),   // 朋友：霧綠
            TagStyle(Color(0xFFF8EEDB), Color(0xFF8A6418)),   // 工作：赭黃
            TagStyle(Color(0xFFDFE3E7), Color(0xFF39454F)),   // 其他：深板岩
            TagStyle(Color(0xFFEFEFEE), Color(0xFF7C8287)),   // 系統通知：安靜灰
            TagStyle(Color.Transparent, Color(0xFF8C939A), dashed = true) // 未分類
        )
    ),
    // B 酒紅暖調
    ChartPalette(
        "wine",
        accent = Color(0xFFA8483C), brand = Color(0xFF6B322C),
        colors = listOf(
            Color(0xFF6B322C), Color(0xFFC0685C), Color(0xFFCC7C9C),
            Color(0xFFB49B6C), Color(0xFF6E9A97), Color(0xFFE6DCD6)
        ),
        tags = listOf(
            TagStyle(Color(0xFFF8E2DD), Color(0xFFA8483C)),   // 伴侶：赤陶
            TagStyle(Color(0xFFF4DCE5), Color(0xFF9C4466)),   // 家人：玫瑰
            TagStyle(Color(0xFFDFEDEC), Color(0xFF3C6E6A)),   // 朋友：霧青
            TagStyle(Color(0xFFF3ECD9), Color(0xFF7A652C)),   // 工作：卡其
            TagStyle(Color(0xFFEBDBD8), Color(0xFF5E2A25)),   // 其他：酒紅
            TagStyle(Color(0xFFF0EBE8), Color(0xFF877C75)),   // 系統通知
            TagStyle(Color.Transparent, Color(0xFF9C918A), dashed = true)
        )
    ),
    // C 抹茶灰綠
    ChartPalette(
        "matcha",
        accent = Color(0xFF5F7A2E), brand = Color(0xFF46463E),
        colors = listOf(
            Color(0xFF46463E), Color(0xFF84847C), Color(0xFFC79290),
            Color(0xFF92B356), Color(0xFF93A38F), Color(0xFFDCDCD4)
        ),
        tags = listOf(
            TagStyle(Color(0xFFF6E4E2), Color(0xFF9E5B57)),   // 伴侶：霧粉
            TagStyle(Color(0xFFE9F1DA), Color(0xFF587522)),   // 家人：抹茶
            TagStyle(Color(0xFFE6EDE5), Color(0xFF48634C)),   // 朋友：灰綠
            TagStyle(Color(0xFFF1EEDC), Color(0xFF6B5F30)),   // 工作：橄欖
            TagStyle(Color(0xFFE4E4DF), Color(0xFF3F3F37)),   // 其他：深橄欖
            TagStyle(Color(0xFFF1F1ED), Color(0xFF87877D)),   // 系統通知
            TagStyle(Color.Transparent, Color(0xFF95958C), dashed = true)
        )
    ),
    // D 大地棕調
    ChartPalette(
        "earth",
        accent = Color(0xFFA85F14), brand = Color(0xFF3A2E2C),
        colors = listOf(
            Color(0xFF3A2E2C), Color(0xFF6E5F5A), Color(0xFFBC8CA8),
            Color(0xFFDD8C34), Color(0xFF7E8E80), Color(0xFFE0D6CC)
        ),
        tags = listOf(
            TagStyle(Color(0xFFF5E2EC), Color(0xFF8A4A6C)),   // 伴侶：藕紫
            TagStyle(Color(0xFFFBEAD4), Color(0xFFA05A10)),   // 家人：琥珀
            TagStyle(Color(0xFFE7EDE7), Color(0xFF4C6350)),   // 朋友：灰綠
            TagStyle(Color(0xFFEDE7E4), Color(0xFF5C4E49)),   // 工作：灰褐
            TagStyle(Color(0xFFE5DDD9), Color(0xFF352A28)),   // 其他：深棕
            TagStyle(Color(0xFFF2EDEA), Color(0xFF8C817B)),   // 系統通知
            TagStyle(Color.Transparent, Color(0xFF9E938D), dashed = true)
        )
    ),
    // E 山巒暮色
    ChartPalette(
        "dusk",
        accent = Color(0xFF3A554E), brand = Color(0xFF22332E),
        colors = listOf(
            Color(0xFF22332E), Color(0xFF4A625C), Color(0xFFE0AE86),
            Color(0xFF92A896), Color(0xFF6E6A5E), Color(0xFFDCDAD2)
        ),
        tags = listOf(
            TagStyle(Color(0xFFFBEADA), Color(0xFFA4663A)),   // 伴侶：杏
            TagStyle(Color(0xFFE1ECE8), Color(0xFF35534C)),   // 家人：松綠
            TagStyle(Color(0xFFE8EFE9), Color(0xFF4C6A56)),   // 朋友：霧綠
            TagStyle(Color(0xFFDFE6E2), Color(0xFF1E2F2A)),   // 工作：深林
            TagStyle(Color(0xFFEEEBE2), Color(0xFF5C584C)),   // 其他：暖灰
            TagStyle(Color(0xFFF2F1EB), Color(0xFF8A8778)),   // 系統通知
            TagStyle(Color.Transparent, Color(0xFF929182), dashed = true)
        )
    )
)

object AppColors {
    /**
     * ⚠️ 必須是 Compose 的 MutableState，不能是普通 var。
     *    Chart 寫成 get()，讀取時等於讀了這個 state ——
     *    這樣換配色才會自動觸發重組。改成普通 var 的話畫面不會更新。
     */
    val chartPaletteState = mutableStateOf(CHART_PALETTES[0])
    val Chart: ChartPalette get() = chartPaletteState.value

    /**
     * 深色模式。
     * ⚠️ 跟 chartPaletteState 一樣必須是 MutableState，而且每個顏色都要寫成 get()，
     *    否則切換模式時畫面不會重組。
     * ⚠️ 只有「中性色」（底、卡片、框線、文字）跟著深淺走；
     *    圖表與標籤配色仍然由使用者選的色盤決定。
     */
    val darkState = mutableStateOf(false)
    private val dk: Boolean get() = darkState.value

    // ── 底層 ──
    val Background: Color get() = if (dk) Color(0xFF0B1020) else Color(0xFFF4F6F8)
    val Surface: Color get() = if (dk) Color(0xFF151B2B) else Color(0xFFFFFFFF)
    val SurfaceAlt: Color get() = if (dk) Color(0xFF1B2233) else Color(0xFFF7F9FB)
    val BorderLight: Color get() = if (dk) Color(0xFF2A3348) else Color(0xFFE4E8ED)
    val BorderStrong: Color get() = if (dk) Color(0xFF3C4962) else Color(0xFFCBD5E1)

    // ── 文字階層 ──
    val TextPrimary: Color get() = if (dk) Color(0xFFE9EDF6) else Color(0xFF0F172A)
    val TextSecondary: Color get() = if (dk) Color(0xFFA9B4C6) else Color(0xFF64748B)
    val TextTertiary: Color get() = if (dk) Color(0xFF7C8799) else Color(0xFF94A3B8)

    // ── 強調（跟著配色走）──
    // ⚠️ 中性色（Background / Surface / Text / Border）**不跟著變**，那是骨架。
    //    但強調色一定要跟 —— 選了粉色配色卻看到藍色的「本週」跟藍色分頁高亮，
    //    畫面就是散的。這是 v3.16 的判斷失誤，v3.21 修正。
    // ⚠️ 畫資料還是請用 AppColors.Chart，不要用 ActiveBlue。
    //    兩者在預設配色下同色，但換了配色就不一樣了。
    /**
     * 深色模式用的提亮。
     * ⚠️ 色盤本身是莫蘭迪低彩度暗色（預設的 brand 是 #3E4A54），
     *    直接壓在 #0B1020 的深底上幾乎跟背景融在一起 ——
     *    v3.42 的「本週」按鈕與月曆選到的日期就是這樣看不見的。
     *    這裡只在深色模式把明度拉到看得見的水準，色相不動，
     *    才不會跟使用者挑的配色脫節（圖表用的 Chart.* 一律不經過這裡）。
     */
    private fun liftForDark(c: Color): Color {
        val mx = maxOf(c.red, c.green, c.blue)
        val mn = minOf(c.red, c.green, c.blue)
        val l = (mx + mn) / 2f
        val target = 0.66f
        if (l >= target) return c
        // 提亮同時把彩度拉開，不然低彩度的暗色提亮後會整個變成灰
        val avg = (c.red + c.green + c.blue) / 3f
        val k = (1f - target) / (1f - l).coerceAtLeast(0.01f)
        fun ch(x: Float): Float {
            val sat = (avg + (x - avg) * 1.6f).coerceIn(0f, 1f)
            return 1f - (1f - sat) * k
        }
        return Color(ch(c.red), ch(c.green), ch(c.blue))
    }

    /** 文字壓在強調色上時該用黑還是白 —— 提亮後的底色配白字會糊成一片 */
    private fun readableOn(bg: Color): Color =
        if (bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f > 0.6f) Color(0xFF111827)
        else Color(0xFFFFFFFF)

    /** 拿關係的代表色當文字時用這個：深色模式下原色會沉進底色裡 */
    fun inkOf(c: Color): Color = if (dk) liftForDark(c) else c

    val BrandPrimary: Color get() = Chart.brand.let { if (dk) liftForDark(it) else it }
    val ActiveBlue: Color get() = Chart.accent.let { if (dk) liftForDark(it) else it }

    /**
     * 壓在 BrandPrimary / ActiveBlue 上的文字、圖示色。
     * ⚠️ 不要再寫死 Color.White：深色模式的底色會被提亮，白字就看不見了。
     */
    val OnBrand: Color get() = if (dk) OnTint else readableOn(BrandPrimary)
    val OnAccent: Color get() = if (dk) OnTint else readableOn(ActiveBlue)

    /**
     * 壓在 BrandPrimary / ActiveBlue / *Text 這些會跟著深色模式提亮的底色上。
     * 深色模式的 onPrimary 也是它，所以一般的 Button 不必自己指定字色。
     * ⚠️ 底色沒有提亮的（Chart.*、pal.*、標籤代表色）不要用，那些照舊用白字。
     */
    val OnTint: Color get() = if (dk) Color(0xFF111827) else Color.White
    /** ⚠️ 語意色：專門表示「上升／正向」。不要拿它來畫圖表。 */
    val Positive: Color get() = if (dk) Color(0xFF34D399) else Color(0xFF059669)

    // 語意色：深色模式下底色壓暗、文字提亮，才不會在深底上發光刺眼
    val WorkBg: Color get() = if (dk) Color(0xFF3A1D1D) else Color(0xFFFEE2E2)
    val WorkText: Color get() = if (dk) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
    val FamilyBg: Color get() = if (dk) Color(0xFF1B2B4D) else Color(0xFFDBEAFE)
    val FamilyText: Color get() = if (dk) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
    val FriendBg: Color get() = if (dk) Color(0xFF13322A) else Color(0xFFD1FAE5)
    val FriendText: Color get() = if (dk) Color(0xFF6EE7B7) else Color(0xFF047857)
    val OtherBg: Color get() = if (dk) Color(0xFF232A38) else Color(0xFFF3F4F6)
    val OtherText: Color get() = if (dk) Color(0xFFCBD5E1) else Color(0xFF4B5563)
    val GroupBg: Color get() = if (dk) Color(0xFF3A2C12) else Color(0xFFFEF3C7)
    val GroupText: Color get() = if (dk) Color(0xFFFCD34D) else Color(0xFFB45309)
    val PartnerBg: Color get() = if (dk) Color(0xFF3A1B2C) else Color(0xFFFCE7F3)
    val PartnerText: Color get() = if (dk) Color(0xFFF9A8D4) else Color(0xFFBE185D)

    val AppBrands = mapOf(
        "LINE" to Color(0xFF06C755), "Instagram" to Color(0xFFE1306C),
        "Messenger" to Color(0xFF00B2FF), "WhatsApp" to Color(0xFF25D366),
        "Threads" to Color(0xFF000000), "Telegram" to Color(0xFF24A1DE),
        "電話" to Color(0xFF4ADE80)
    )

// 標籤可挑選的配色。⚠️ 直接來自目前的圖表配色 ——
    // 標籤與圖表是同一批資料的兩種呈現，配色分家會很怪。
    // ⚠️ 只給 0..5，不給 6（未分類的虛線樣式）
    val CategoryPalette: List<Pair<Color, Color>> get() =
        (0..5).map { Chart.tag(it) to Chart.tagBg(it) }

    /** 舊版寫死的標籤色，只用於把舊資料轉成索引 */
    val LegacyTagColors = listOf(
        Color(0xFF1D4ED8), Color(0xFFBE185D), Color(0xFF047857), Color(0xFFB91C1C),
        Color(0xFFB45309), Color(0xFF4B5563), Color(0xFF9333EA), Color(0xFFC026D3),
        Color(0xFFE11D48), Color(0xFF0D9488), Color(0xFF0284C7), Color(0xFF4F46E5),
        Color(0xFF059669)
    )
}

/** 字級與間距代幣。儀錶板風格：小字、緊湊、階層靠字重與顏色區分而非放大字體。 */
/**
 * 介面文字。中英並排寫在同一行。
 *
 * ⚠️ 刻意**不用 strings.xml**。這個 App 是單一檔案的 Compose，
 *    1,400 多條字串拆成資源 id 會變成「看程式時完全不知道這句在說什麼」，
 *    而且字串裡大量用到 ${'$'}變數內插，搬進 XML 要全部改寫。
 *    中英寫在一起，改文案時兩邊一定會一起看到，不會有「中文改了英文沒改」。
 * ⚠️ lang 是 mutableStateOf 不是 StateFlow —— Compose 直接讀，
 *    切語言時整個畫面會自己重組。
 * ⚠️ 還沒翻的地方照樣顯示中文，不會變成空白或 key 名。
 *    這一版先翻介面，長說明與 FAQ 下一期。
 */
object L {
    val lang = androidx.compose.runtime.mutableStateOf("zh")
    fun t(zh: String, en: String): String = if (lang.value == "en") en else zh
    val isEn: Boolean get() = lang.value == "en"
}

object T {
    val Kpi = 22.sp        // KPI 主數字
    val KpiSm = 17.sp      // 次級數字
    val Title = 14.sp      // 區塊標題
    val Body = 13.sp
    val Label = 11.sp
    val Micro = 9.sp
}

object D {
    val Gutter = 12.dp     // 頁面左右內距
    val Gap = 8.dp         // 區塊間距
    val CardPad = 12.dp    // 卡片內距
    val Radius = 12.dp
    val RowH = 40.dp       // 表格列高
}

/**
 * 標籤。
 *
 * ⚠️ colorInt / bgColorInt 有兩種意義：
 *   · 0..15  → 配色裡的第幾個顏色（跟著「圖表配色」一起變）
 *   · 其他    → 舊資料留下的絕對色值，照原樣用
 * 真正的 ARGB 一定帶 alpha（0xFF……），轉成 Int 是負數，不可能落在 0..15，
 * 所以兩者不會撞在一起。舊資料會在 loadData 時一次性轉成索引。
 */
data class ContactCategory(val id: String, val label: String, val colorInt: Int, val bgColorInt: Int) {
    val color: Color get() = if (colorInt in 0..15) AppColors.Chart.tag(colorInt) else Color(colorInt)
    val bgColor: Color get() = if (bgColorInt in 0..15) AppColors.Chart.tagBg(bgColorInt) else Color(bgColorInt)
    /** 透明底＋虛線框（只有「未分類」是這樣）。舊資料用絕對色值的一律不是。 */
    val dashed: Boolean get() = colorInt in 0..15 && AppColors.Chart.tagStyle(colorInt).dashed
    fun toCsvString() = listOf(id, label, colorInt.toString(), bgColorInt.toString()).joinToString("|cat|")
    companion object {
// 數字是配色索引，不是色值 —— 換配色時這些標籤會跟著換色。
        // ⚠️ 索引對應 ChartPalette.tags 的固定順序：
        //    0 伴侶　1 家人　2 朋友　3 工作　4 其他　5 系統通知　6 未分類
        val PARTNER = ContactCategory("PARTNER", "伴侶", 0, 0)
        val FAMILY = ContactCategory("FAMILY", "家人", 1, 1)
        val FRIEND = ContactCategory("FRIEND", "朋友", 2, 2)
        val WORK = ContactCategory("WORK", "工作", 3, 3)
        // IG 讚／追蹤者／串文推播等非真人通知統一歸到這裡，排行預設不顯示
        val SYSTEM = ContactCategory("SYSTEM", "系統通知", 5, 5)
        val OTHER = ContactCategory("OTHER", "未分類", 6, 6)

        /**
         * 內建標籤的顯示名稱。
         *
         * ⚠️ **不要改建構子裡的 label**。那個值會被寫進
         *    `all_categories` 存檔，舊使用者存的是中文；改了常數也蓋不過存檔，
         *    而且會讓「使用者自己改過的名字」跟「內建預設」分不出來。
         *    改成顯示時才依語言換，存的東西原封不動。
         * ⚠️ 使用者自訂的標籤照他打的字顯示，不翻 —— 那是他的字。
         */
        fun displayLabel(c: ContactCategory): String = when (c.id) {
            "PARTNER" -> L.t("伴侶", "Partner")
            "FAMILY" -> L.t("家人", "Family")
            "FRIEND" -> L.t("朋友", "Friend")
            "WORK" -> L.t("工作", "Work")
            "SYSTEM" -> L.t("系統通知", "System notice")
            "OTHER" -> L.t("未分類", "Unsorted")
            else -> c.label
        }

        // 首次啟動的預設清單。名稱與顏色之後都可以在「標籤管理」裡改，
        // 但 OTHER / SYSTEM 這兩個 id 程式內部會用到，不可刪除。
        val seedCategories = listOf(FAMILY, PARTNER, FRIEND, WORK, OTHER, SYSTEM)
        val PROTECTED_IDS = setOf(OTHER.id, SYSTEM.id)

        /** 確保 OTHER / SYSTEM 一定存在 */
        fun ensureEssential(list: List<ContactCategory>): List<ContactCategory> {
            val out = list.distinctBy { it.id }.toMutableList()
            if (out.none { it.id == OTHER.id }) out.add(OTHER)
            if (out.none { it.id == SYSTEM.id }) out.add(SYSTEM)
            return out
        }
        fun fromCsvString(csv: String): ContactCategory? {
            try {
                val parts = csv.split("|cat|")
                if (parts.size >= 4) return ContactCategory(parts[0], parts[1], parts[2].toInt(), parts[3].toInt())
            } catch (_: Exception) { }
            return null
        }
    }
}

enum class FilterType { SPECIFIC_DAY, WEEK, RANGE, ALL }

/**
 * @param timestamp SPECIFIC_DAY/WEEK 是「這一天」；RANGE 是區間起點。
 * @param endTimestamp 只有 RANGE 會用到，區間終點（含）。
 */
data class DateFilter(
    val type: FilterType,
    val timestamp: Long = System.currentTimeMillis(),
    val endTimestamp: Long = System.currentTimeMillis()
) {
    fun isSameDay(otherTime: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = this@DateFilter.timestamp }
        val cal2 = Calendar.getInstance().apply { timeInMillis = otherTime }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}

// ⚠️ 標籤一律用 get()。寫成建構參數的話只在類別第一次載入時算一次，切語言後會停在舊的那個語言。
enum class SortType {
    TIME, MESSAGES;
    val label: String get() = if (this == TIME) L.t("停留時間", "Time in chat") else L.t("互動頻率", "Message count")
}
enum class GroupFilter {
    ALL, PERSON, GROUP;
    val label: String get() = when (this) {
        ALL -> L.t("全部", "All")
        PERSON -> L.t("個人", "1-on-1")
        GROUP -> L.t("群組", "Group")
    }
}

/** 去掉 emoji、標點、空白後的比對用名稱 */
fun normalizeContactName(raw: String): String {
    val sb = StringBuilder()
    raw.forEach { c ->
        when {
            c.code in 0x4e00..0x9fa5 -> sb.append(c)
            c.code < 0x2000 && c.isLetterOrDigit() -> sb.append(c.lowercaseChar())
        }
    }
    return sb.toString()
}

private val NON_PERSON_PATTERNS = listOf(
    Regex("^\\d+\\+?\\s*(位|個|則)?\\s*新?(的)?(讚|追蹤者|粉絲|留言|通知|互動|訊息邀請)"),
    Regex("(的串文|的貼文|的限時動態|的近況|開始追蹤你|追蹤了你|正在直播|開始直播|標註了你|提到了你|對你的貼文|新增了|優惠|折扣|限時搶|活動通知|官方帳號)"),
    Regex("^(LINE TODAY|LINE 貼文串|Instagram|Threads|Facebook|Messenger)$", RegexOption.IGNORE_CASE),
    /**
     * LINE 的官方服務帳號：LINE 禮物、LINE 購物、LINE Pay、LINE VOOM…
     *
     * ⚠️ 這些是服務推播，不是跟你聊天的人。
     *    舊規則只比對得到完全相等的「LINE TODAY」，
     *    「LINE 禮物」、「LINE 禮物 小幫手」這種都漏掉了。
     * ⚠️ 鎖在開頭的 LINE 加服務名，不要單拿「禮物」當關鍵字 ——
     *    「交換禮物」、「生日禮物小組」這種群組是真的。
     */
    Regex("^LINE\\s*(禮物|購物|旅遊|音樂|貼圖|漫畫|錢包|Pay|Points|VOOM|GIFT|MUSIC|SPOT|TAXI|Bank|官方|客服)",
        RegexOption.IGNORE_CASE),
    // ⚠️ 以下是社群「動態牆推播」的固定句型。它們會被當成聯絡人名稱收進來，
    //    一週就累積上百個，使用者得手動一個個勾起來刪。
    //    這些規則只把它們歸到「系統通知」標籤，不刪資料，判錯了隨時改得回來。
    // 「ee_days 於 50 分鐘前發佈了 1 則貼文」「mollycute 發佈了貼文」
    Regex("(發[佈布]了|發文了)"),
    // 「xxx 的 Reel。點按兩下可以說讚」
    Regex("(的\\s*Reels?\\b|點按兩下|輕觸兩下)", RegexOption.IGNORE_CASE),
    // 「來自 Threads」這種來源標籤
    Regex("^來自\\s"),
    // 只有日期的標題：「8月27日」「12/25」
    Regex("^\\d{1,2}[月/]\\d{1,2}日?$"),
    // 「主功能表, 1 則未讀聊天訊息」這種介面摘要
    Regex("(未讀聊天訊息|主功能表)"),
    // 「第238章 报平安」——閱讀類 App 或分享出來的章節標題，不是聊天室
    // ⚠️ 要求「第 + 數字 + 章/話/回/集」整組出現，
    //    「第一次見面」「第三者」這種不會中。
    Regex("^第\\s*[\\d一二三四五六七八九十百千]+\\s*[章話回集節]"),
    // 「分享 611」這種介面字加數字
    Regex("^分享\\s*\\d+$"),
    // 「讚 92」「讚 49950」「留言 8」「轉發 1.2萬」—— Threads／IG 貼文下方的計數按鈕。
    // ⚠️ 跟 NON_PERSON_EXTRA 裡那條「92 個讚」是**兩種語序**，兩條都要留：
    //    中文介面是「讚 92」（標籤在前），文案裡才是「92 個讚」。
    //    只補一條會漏掉另一半。
    // ⚠️ 收尾用 $：只擋「整個名字就是計數」的情況。
    //    真人的名字不會長這樣，但群組可能叫「讚聲 2024」——
    //    那種中間有別的字，不會中。
    // ⚠️ 前綴是**白名單**，不是「任意 0~3 個中文字」。
    //    Threads 的計數鈕會變成「收回讚 34」「取消讚 12」——
    //    動詞加在前面，原本的 ^讚 錨點就打不到了。
    //    但如果放寬成任意前綴，「電影分享 2024」這種群組名也會被誤殺，
    //    所以只列實際出現過的那幾個動詞。
    Regex("^(收回|取消|已|按|說|想|加|給)?(讚|留言|回覆|轉發|引用|分享|瀏覽|觀看|追蹤者|粉絲)\\s*[\\d.,]+\\s*(萬|k|K|M)?$"),
    // 「[lavender_0806] 1 個新的讚」——Threads 把帳號用方括號包在最前面，
    // 上面那條錨在 ^ 就打不到了。
    // ⚠️ 這條**不錨定位置**，但要求「數字＋量詞＋新」三件事同時出現，
    //    所以「3 個新的讚」會中、「新竹」「個人」這種單獨的詞不會中。
    Regex("\\d+\\s*(位|個|則)\\s*新(的)?(讚|追蹤者|粉絲|留言|通知|互動|訊息邀請)"),
    // IG 限時動態的介面字：「限時動態典藏」「限時動態縮圖，1／2，24位瀏覽」
    // 「這則限時動態的發佈日期：10月5日」
    // ⚠️ 用「限時動態」當關鍵字比較寬，但真人聊天室叫這個名字的機率極低，
    //    而且判錯只是歸到「系統通知」標籤，隨時改得回來。
    Regex("(限時動態|精選動態|連續短片)"),
    /**
     * 「@2131955775」這種。
     * ⚠️ 那是 Android 的**資源 ID**（0x7f13xxxx 的十進位），
     *    App 把字串資源指錯時無障礙節點就會回這個。它不是帳號、不是名字。
     * ⚠️ 要求 @ 後面全是數字而且至少六碼 —— IG 帳號不會長這樣，
     *    「@abc123」這種真的帳號也不會中。
     */
    Regex("^@\\d{6,}$"),
    /**
     * 「24分鐘」「3 小時」這種相對時間標籤。
     * ⚠️ 收尾用 $，只擋「整個名字就是一段時間」。
     *    群組叫「30分鐘健身團」中間有別的字，不會中。
     */
    Regex("^\\d+\\s*(秒|分鐘|分|小時|天|週|個月|年)$"),
    // 「搜尋 按鍵」「返回 按鈕」：無障礙節點的角色描述被當成名字
    Regex("(按鍵|按鈕)$")
)

/**
 * 無障礙服務掃畫面時抓到的**介面文字**，不是聊天室。
 *
 * 這些名字光靠「刪掉垃圾聯絡人」處理沒有用 —— 下次掃到又會重建，
 * 使用者還得重新分類一次。真正的解法是在源頭就不要收，
 * 所以 ChatTrackerService 接受標題前也會查這張表。
 */
private val UI_LABEL_NAMES = setOf(
    "返回", "關閉", "全部", "更多", "設定", "搜尋", "首頁", "新訊息", "訊息", "聊天",
    "編輯", "取消", "確定", "完成", "刪除", "分享", "儲存", "選項", "通知", "相機",
    "串文", "貼文", "限時動態", "探索", "個人檔案", "大頭貼照", "大頭照", "頭像",
    "留言", "珍藏", "摘要", "動態", "訊息要求", "已傳送", "傳送", "輸入訊息",
    "back", "close", "all", "more", "settings", "search", "home", "messages",
    "reels", "explore", "profile", "story", "stories", "notifications",
    // 以下是實際在使用者機器上被誤收成「聯絡人」的介面字，逐一補進來。
    // ⚠️ 只放「不可能有人叫這個名字」的字。像「回覆」「社群」這種兩字詞很安全，
    //    但不要放「小明」「阿姨」這類可能是暱稱的字。
    "回覆", "社群", "返回首頁", "關閉瀏覽器", "功能表", "相片預覽", "洞察報告",
    "追蹤", "追蹤中", "已追蹤", "粉絲", "動態", "訊息",
    // IG／Threads 動態牆的介面字，實際被收成「聯絡人」過
    "追蹤對象和粉絲", "自訂動態消息", "動態消息", "主功能表", "來自 threads", "來自 instagram",
    "更多選項", "上一頁", "下一頁", "開啟", "展開", "收合", "選取", "全選",
    "播放", "暫停", "靜音", "新增", "草稿", "已讀", "輸入中", "表情符號",
    "相簿", "檔案", "位置資訊", "搜尋訊息", "封鎖", "檢舉", "說明", "隱私權", "服務條款",
    // Threads／IG 貼文下方那排按鈕，沒有數字時抓到的就是光禿禿的標籤字
    "讚", "已讚", "按讚", "轉發", "引用", "轉發貼文", "like", "likes", "repost", "quote",
    "收回讚", "取消讚", "取消追蹤", "取消轉發", "unlike", "unfollow",
    "已儲存截圖", "儲存截圖", "搜尋結果", "最近搜尋", "搜尋訊息、聯絡人",
    // LINE 通話畫面上的按鈕，測試者回報被記成聯絡人
    "keep 筆記", "keep", "靜音", "擴音", "視訊通話", "語音通話", "結束通話", "切換鏡頭",
    // 英文介面的按鈕與分頁名。⚠️ 跟中文那批一起生效，不看語言設定。
    "keep note", "mute", "unmute", "speaker", "video call", "voice call", "end call",
    "flip camera", "chats", "calls", "status", "communities", "updates", "new chat",
    "camera", "gallery", "saved", "archived", "requests", "activity", "for you",
    "following", "followers", "suggested", "see all", "view all", "share", "repost",
    "add to story", "your story", "close friends", "screenshot saved",
    "facebook 應用程式", "instagram 應用程式", "訊息應用程式", "你的限時動態", "新增到限時動態"
)

/**
 * 英文介面的非真人句型。
 *
 * ⚠️ 跟中文那套**同時生效**，不看使用者的語言設定。
 *    很多人手機介面是英文、LINE 卻是中文，或反過來；
 *    照介面語言挑規則會漏掉一半。兩套都跑的成本只是多幾條 Regex。
 * ⚠️ 全部 IGNORE_CASE，而且盡量錨在開頭或要求數字 ——
 *    英文單字比中文短很多，不設邊界的話
 *    「Amy Liked」這種真人名字也會中。
 * ⚠️ 這些是照各 App 英文介面的實際字串寫的，但**還沒在英文手機上實測過**。
 *    漏掉或誤判要拿偵測記錄回來對，不要憑印象加。
 */
private val NON_PERSON_EN = listOf(
    // 「3 new likes」「12 new followers」「5 messages」
    Regex("^\\d+\\+?\\s*(new\\s+)?(likes?|followers?|comments?|messages?|notifications?|mentions?|requests?)\\b",
        RegexOption.IGNORE_CASE),
    // 「92 likes」「1.2K views」
    Regex("^[\\d.,]+\\s*[kKmM]?\\s*(likes?|views?|comments?|reposts?|shares?)\\b", RegexOption.IGNORE_CASE),
    // 計數按鈕：「Like 92」「Unlike 34」「Repost 5」
    Regex("^(un)?(like|comment|reply|repost|quote|share|view)d?\\s*[\\d.,]+\\s*[kKmM]?$", RegexOption.IGNORE_CASE),
    // 動態牆推播的固定句型
    Regex("(liked your|started following you|followed you|mentioned you|replied to your|" +
        "tagged you|sent you a|shared a|posted a|is live|went live|suggested for you|" +
        "double tap to|tap to see|added to (their|his|her) story)", RegexOption.IGNORE_CASE),
    // 限時動態／連續短片的介面字
    Regex("(story|stories|reels?|highlights?)\\s*(thumbnail|archive|tray)?\\s*$", RegexOption.IGNORE_CASE),
    // 「2 minutes ago」「3h」這種相對時間
    Regex("^\\d+\\s*(s|m|h|d|w|y|sec|min|hour|day|week|month|year)s?(\\s+ago)?$", RegexOption.IGNORE_CASE),
    // 無障礙節點的角色描述：「Search button」「Back, button」
    Regex("[,\\s](button|tab|switch|checkbox)$", RegexOption.IGNORE_CASE),
    // 機構／官方：跟中文那條同一個理由，判錯只是歸到「系統通知」標籤
    Regex("(verification code|one-?time password|otp|your order|receipt|invoice|" +
        "security alert|official account|no-?reply)", RegexOption.IGNORE_CASE)
)

private val NON_PERSON_EXTRA = listOf(
    // 「1.2萬 個讚」「按讚數 345」這種數字型標籤
    Regex("^[\\d.,]+\\s*(萬|k|K|M)?\\s*(個)?\\s*(讚|留言|次觀看|views|likes)"),
    Regex("^(按讚數|觀看次數|留言數|分享次數)"),
    // Reels / 貼文殘骸
    Regex("(reels?|限時動態|連續短片)\\s*$", RegexOption.IGNORE_CASE),
    // 機構／官方帳號：這些字出現在名稱裡幾乎都是推播來源。
    // ⚠️ 這條規則比較寬，理論上會誤傷名字裡有「銀行」的群組。
    //    可接受的原因是判定結果只是「歸到系統通知標籤」，不是刪除，隨時可以改回來。
    Regex("(禮物通知|系統通知|安全通知|驗證碼|一次性密碼|銀行|人壽|產險|證券|信用卡|客服中心|官方)")
)

/**
 * 動態牆貼文下方那排操作鈕的文字。
 * 畫面上同時出現兩個以上＝這是動態牆，不是聊天室。
 */
private val FEED_ACTION_LABELS = setOf(
    "讚", "按讚", "已讚", "留言", "回覆", "轉發", "引用", "分享", "轉發貼文",
    "like", "likes", "comment", "comments", "repost", "quote", "share"
)

/**
 * 個人主頁上的操作鈕。
 *
 * ⚠️ 點開某個人的個人檔案（LINE 的個人主頁、IG 的 profile），
 *    畫面正中央就是**那個人的名字**，而且常常掛在標題用的 view id 上 ——
 *    採信條件第 1 條直接通過，於是「看了某人的主頁 30 秒」
 *    被記成「跟他聊了 30 秒」。那是看，不是聊。
 * ⚠️ 用操作鈕判斷：主頁一定有「聊天／通話／視訊通話」或
 *    「加入好友／封鎖／分享／檢舉」這幾顆，聊天室裡沒有。
 */
private val PROFILE_ACTION_LABELS = setOf(
    "聊天", "通話", "視訊通話", "語音通話", "加入好友", "加好友", "封鎖", "檢舉",
    "分享該帳號", "設為最愛", "編輯名稱", "追蹤中", "傳訊息", "發訊息",
    "message", "follow", "following", "unfollow", "block", "report",
    "add friend", "video call", "voice call", "audio call", "profile",
    "共同好友", "追蹤者", "追蹤中的帳號", "mutual", "followers", "following"
)

/**
 * 通話畫面上的控制鈕。
 *
 * ⚠️ 通話的秒數是**從通知拿的**（通話中那則常駐通知出現到消失），
 *    已經是一筆完整的通話紀錄。無障礙服務如果又把通話畫面
 *    當成聊天室記一次停留時間，同一通會被算兩次 ——
 *    一次在「通話統計」、一次在「停留時間」。
 * ⚠️ 1.1.3 的 stripCallTimer() 只解決了「每秒一個新聯絡人」，
 *    沒解決重複計算。這裡直接否決整個畫面。
 *    計時器那段還是留著，當作抓不到控制鈕時的退路。
 */
private val CALL_SCREEN_LABELS = setOf(
    "靜音", "取消靜音", "擴音", "外放", "翻轉鏡頭", "切換鏡頭", "結束通話", "挂斷",
    "關閉視訊", "開啟視訊", "通話中", "正在通話", "呼叫中", "連線中",
    "mute", "unmute", "speaker", "flip camera", "switch camera", "end call",
    "hang up", "turn off video", "turn on video", "calling", "connecting", "ringing"
)

/** 「讚 92」這種帶數字的計數鈕 */
private val FEED_COUNT_BUTTON = Regex("^(讚|留言|轉發|分享|瀏覽)\\s*[\\d.,]+")

/** 中文句子裡的高頻功能詞。名字裡偶爾會有一兩個，整句話才會有一堆。 */
private val SENTENCE_WORDS = listOf(
    "的", "了", "我", "你", "是", "有", "不", "在", "也", "都", "就", "很", "可以", "要", "會",
    "把", "跟", "嗎", "呢", "吧", "請", "還", "沒", "們", "這", "那", "什麼", "怎麼", "因為", "所以"
)

/**
 * 這段文字讀起來像「一句話」而不是「一個名字」。
 *
 * ⚠️ 這是**猜**的，一定會有誤判，所以門檻訂得很保守：
 *    「有沒有人要一起吃晚餐的群組」這種真的存在的群組名不能被擋掉。
 *    長度門檻 14 就是為了讓它活下來（它 13 個字）。
 *    真正負責擋短貼文的是無障礙那邊的動態牆偵測（看畫面上有沒有
 *    讚／留言／轉發那排鈕），不是這個函式。
 * ⚠️ 判錯的代價：這個名字會被歸到「系統通知」標籤、不列入統計。
 *    資料不會刪，聯絡人頁的提醒卡可以選「確認是真人」放它一馬。
 */
fun looksLikeSentence(text: String): Boolean {
    val t = text.trim()
    if (t.length < 8) return false
    // 句號、問號、驚嘆號、刪節號：名字不會有這些
    if (t.any { it in "。！？…" }) return true
    if (t.length < 14) return false
    return SENTENCE_WORDS.count { t.contains(it) } >= 3
}

/**
 * 判斷是否為非真人通知（讚、追蹤、推播、促銷、介面文字）。
 *
 * ⚠️ 這個函式是統計的熱點：活躍密度、新出現的人、連續互動都會**逐筆紀錄**呼叫它，
 *    五萬多筆就是五萬多次、每次跑十幾條 Regex —— 這是「切日期要跑很久」的主因之一。
 *    名稱其實只有幾百種，所以結果直接記憶化。
 *    ConcurrentHashMap：統計跑在背景執行緒，通知服務也會呼叫，兩邊會同時進來。
 */
private val nonPersonCache = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

fun isNonPersonContact(name: String): Boolean {
    // 名稱數量正常是幾百個；真的爆掉就整個丟掉重算，不要無限長大
    if (nonPersonCache.size > 8000) nonPersonCache.clear()
    return nonPersonCache.getOrPut(name) {
        val n = name.trim()
        when {
            n.isEmpty() -> true
            n.lowercase() in UI_LABEL_NAMES -> true
            NON_PERSON_PATTERNS.any { it.containsMatchIn(n) } -> true
            NON_PERSON_EXTRA.any { it.containsMatchIn(n) } -> true
            // ⚠️ 英文規則永遠一起跑，不看介面語言設定
            NON_PERSON_EN.any { it.containsMatchIn(n) } -> true
            else -> looksLikeSentence(n)
        }
    }
}

/**
 * 這個名稱為什麼被判成非真人 —— 給使用者看的白話版。
 *
 * ⚠️ 順序必須跟 isNonPersonContact 完全一致，否則理由會對不上實際命中的規則。
 * 規則本來就有可能誤判（群組真的叫「推薦好物」就會中），
 * 所以一定要把理由攤開來，使用者才有辦法判斷要不要放它一馬。
 */
fun junkReason(name: String): String {
    val n = name.trim()
    if (n.isEmpty()) return L.t("名稱是空的", "The name is empty")
    if (n.lowercase() in UI_LABEL_NAMES) return L.t("這是 App 介面上的字，不是聊天室", "This is interface text, not a chat")
    if (NON_PERSON_PATTERNS.any { it.containsMatchIn(n) }) return L.t("名稱符合系統通知格式（讚／追蹤／貼文／推播）", "Matches a system-notice pattern (like / follow / post / push)")
    if (NON_PERSON_EXTRA.any { it.containsMatchIn(n) }) return L.t("名稱是數字型標籤（讚數、觀看次數等）", "A numeric label (like counts, view counts)")
    if (NON_PERSON_EN.any { it.containsMatchIn(n) }) return L.t("名稱符合英文介面的系統通知格式", "Matches an English system-notice pattern")
    if (looksLikeSentence(n)) return L.t("讀起來像貼文內文，不像名字（太長、有句號或整句都是口語）", "Reads like post text rather than a name (long, punctuated, conversational)")
    return L.t("手動標記", "Marked by you")
}

/** 統計時要不要排除這個人：非真人，或被歸到「系統通知」標籤 */
fun isExcludedFromStats(name: String, catsMap: Map<String, String>): Boolean =
    isNonPersonContact(name) || catsMap[name] == ContactCategory.SYSTEM.id

private val WORD_STOPWORDS = setOf(
    "的", "了", "是", "我", "你", "他", "她", "在", "有", "和", "就", "不", "都", "也", "很", "到", "去", "會", "著", "沒", "把", "被", "跟", "但", "而", "又", "還",
    "https", "http", "com", "www", "the", "you", "and", "for", "that", "this", "with", "have", "are", "was",
    "我們", "你們", "他們", "這個", "那個", "一個", "就是", "不是", "沒有", "可是", "所以", "因為", "但是", "然後", "如果", "還有", "已經", "這樣", "那樣", "什麼", "怎麼"
)

/**
 * 「已傳送貼圖」「傳送了一張照片」這類是 LINE / IG 自動產生的系統文字，
 * 不是使用者真的打的字。整句符合就完全不計入詞頻，
 * 否則詞頻榜會被「傳送 / 送了 / 貼圖 / 了貼 / 照片」洗版。
 */
// ⚠️ 這個 Regex 絕對不能加 ^ $ 錨點。
//    真實通知長這樣：「王小明傳送了一則貼圖」——前面掛著人名，
//    加了錨點就變成整句要完全吻合才算數，結果一句都過濾不到，
//    連人名都被切成詞算進常用詞。要能在句子「任何位置」命中。
private val SYSTEM_PHRASE = Regex(
    "(傳送|傳了|送出|發送|分享|收回|撤回|貼上)了?\\s*(一[張個則段份支部條]|一則)?\\s*" +
    "(貼圖|表情|照片|圖片|影片|檔案|文件|語音訊息|語音|音檔|位置|訊息|連結|網址|禮物|紅包|名片|動態|限時動態|GIF)" +
    "|(sent|shared)\\s+(you\\s+)?(an?\\s+)?(photo|video|sticker|attachment|message|voice|file|gif|link|reel|post|story)" +
    "|\\[(貼圖|照片|圖片|影片|檔案|語音|位置|禮物|紅包|動畫貼圖)\\]" +
    "|(拍了拍|已加入群組|已退出群組|開始了通話|結束了通話|發起了通話|邀請你|加你為好友)" +
    // 使用者實際回報的字樣
    "|(標註[了]?[您你]的|標註您的訊息|對[你您]的訊息按了|按了[^\\s]{0,4}的?表情|傳達了|" +
    "回覆了[你您]的限時動態|回覆了[你您]的|已回覆|回應了[你您]的|提及了[你您]|在留言中提到)"
)
private val SYSTEM_HINT = Regex(
    "(已傳送|傳送了|收回了訊息|已收回|正在輸入|加入了聊天|退出了聊天|邀請|已讀|" +
    "未接來電|未接電話|通話時間|通話時長|則新訊息|個新的讚|位新追蹤者|開始追蹤|" +
    "標註|按了讚|限時動態|傳達了|已讀取|訊息要求|新的訊息|查看全部)"
)

/**
 * 已經存進詞頻裡的垃圾詞。
 *
 * v2.2 修好了「之後」不再計入，但舊資料還在。而且 n-gram 會把
 * 人名跟片語黏在一起（「王小明傳送了一則貼圖」切出「明傳送」「了貼圖」），
 * 光比對完整片語清不掉，所以双軌：
 *   (a) 詞裡含有只會出現在系統通知的標記字串 → 垃圾
 *   (b) 詞本身是系統句的任一子串（「了一」「一則」「則貼」） → 垃圾
 */
private val JUNK_WORD_MARKERS = listOf(
    "傳送", "傳了", "送出", "發送", "收回", "撤回", "貼圖", "貼文", "照片", "圖片",
    "影片", "檔案", "語音", "音檔", "限時", "已讀", "追蹤", "新的讚", "按讚", "未接",
    "來電", "通話時", "則新", "新訊息", "邀請", "加入了", "退出了", "拍了拍", "分享了", "回覆了",
    // ⚠️ 以下是實際回報漏掉的。整句過濾（isSystemGeneratedText）本來就擋得住這些句子，
    //    但**已經存進詞頻的是 n-gram 碎片**：「標註您的訊息內容」會被切成
    //    「標註」「註您」「您的」「訊息」「內容」…… 沒有一個含有上面舊的標記字串，
    //    所以清理完全清不到。清理用的標記必須跟得上過濾規則。
    "標註", "傳達", "按了", "回覆", "回應", "提及", "動態", "訊息", "內容", "留言",
    "貼上", "撤銷", "已傳", "新增了", "查看全部", "訊息要求",
    // ⚠️ 社群動態牆的推播留下的碎片。以前這些推播的「發話者」沒被判成非真人，
    //    所以整段推播文都被切成 n-gram 存進常用詞。
    "發佈", "發布", "點按", "兩下", "粉絲", "追蹤對象", "動態消息", "功能表", "未讀"
)
private val JUNK_WORD_EXACT: Set<String> by lazy {
    // 這份語料要涵蓋 SYSTEM_PHRASE / SYSTEM_HINT 擋得住的每一種句型，
    // 否則「過濾擋得住、清理清不掉」，使用者看到的還是舊資料。
    val corpus = listOf(
        "傳送了一則貼圖", "傳送了一張照片", "傳送了一個檔案", "傳送了一段影片",
        "傳送了語音訊息", "傳送了一則訊息", "收回了訊息", "分享了一則貼文",
        "你有一則新訊息", "已傳送", "正在輸入中", "加入了聊天", "退出了聊天",
        // 使用者實際點名的五種
        "標註您的訊息內容", "標註你的訊息內容", "已傳送貼圖", "對你的訊息按了讚",
        "對您的訊息按了", "傳達了", "已傳達了", "已回覆了你的限時動態",
        "回覆了你的限時動態", "回應了你的限時動態", "提及了你", "在留言中提到你",
        "拍了拍你", "邀請你加入", "開始追蹤你", "查看全部訊息", "訊息要求",
        // 動態牆推播的固定句型
        "於 3 小時前發佈了", "分鐘前發佈了", "發佈了貼文", "發佈了 1 則貼文",
        "點按兩下可以說讚", "追蹤對象和粉絲", "自訂動態消息", "則未讀聊天訊息"
    )
    val out = HashSet<String>()
    corpus.forEach { c -> for (n in 2..4) for (i in 0..c.length - n) out.add(c.substring(i, i + n)) }
    out
}

fun isJunkWord(w: String): Boolean =
    JUNK_WORD_MARKERS.any { w.contains(it) } || w in JUNK_WORD_EXACT

fun isSystemGeneratedText(text: String): Boolean {
    val t = text.trim()
    if (t.isEmpty()) return true
    // 命中就整句丟棄。系統句裡夾帶的人名同樣不是「常用詞」，
    // 不能只切掉片語留下名字。
    if (SYSTEM_PHRASE.containsMatchIn(t)) return true
    if (SYSTEM_HINT.containsMatchIn(t)) return true
    // 沒有任何中文或英文字母（純數字符號）的也不是詞彙
    return t.none { it.code in 0x4e00..0x9fa5 || it.isLetter() }
}

/**
 * 只累計詞頻，不保留原文。
 * 中文同時產生 2/3/4 字組合，顯示時再依使用者選擇的字數過濾 ——
 * 因為只存詞頻不存原文，事後無法重新切詞，必須先都算好。
 */
/**
 * 通知本文常常是「小明：今天要吃什麼」這種「發言人：內容」格式。
 * 前綴是名字不是詞彙，切詞前必須先砍掉，否則名字會被算成常用詞。
 */
fun stripSpeakerPrefix(text: String): String {
    val idx = text.indexOfFirst { it == '\uff1a' || it == ':' }
    // 名字不會太長；冒號後面要真的還有內容才切
    if (idx in 1..20 && text.length > idx + 1) {
        val rest = text.substring(idx + 1).trim()
        if (rest.isNotEmpty()) return rest
    }
    return text
}

fun tokenizeForWordFreq(rawText: String): List<String> {
    val text = stripSpeakerPrefix(rawText.trim())
    if (text.isBlank() || text.length > 500) return emptyList()
    if (isSystemGeneratedText(rawText) || isSystemGeneratedText(text)) return emptyList()
    val out = ArrayList<String>()
    Regex("[A-Za-z][A-Za-z']{1,15}").findAll(text).forEach { out.add(it.value.lowercase()) }
    Regex("[\\u4e00-\\u9fa5]{2,}").findAll(text).forEach { m ->
        val s = m.value
        for (n in 2..4) {
            if (s.length < n) break
            for (i in 0..s.length - n) out.add(s.substring(i, i + n))
        }
    }
    return out.filter { it.length >= 2 && it !in WORD_STOPWORDS }
}
enum class ContactSortType {
    NAME, INTERACTIONS;
    val label: String get() = if (this == NAME) L.t("名稱", "Name") else L.t("互動量", "Activity")
}

// 用 Long 累加，避免資料量大時 Int 溢位
// 單次停留上限，同時作為異常紀錄的判定門檻
const val MAX_STAY_SECONDS = 1800

fun formatDuration(seconds: Long): String {
    val s = seconds.coerceAtLeast(0L)
    return when {
        s >= 3600 -> "${s / 3600}h ${(s % 3600) / 60}m"
        s >= 60 -> "${s / 60}m ${s % 60}s"
        else -> "${s}s"
    }
}

fun formatDuration(seconds: Int): String = formatDuration(seconds.toLong())

// 名稱含分隔符會讓 CSV 解析錯位
private val CSV_SEPARATORS = listOf("|#|", "|=|", "|cat|", "||", ";")
fun sanitizeForCsv(raw: String): String {
    var out = raw
    CSV_SEPARATORS.forEach { out = out.replace(it, " ") }
    return out.replace('\n', ' ').replace('\r', ' ').trim()
}

fun getStartOfWeekTimestamp(timestamp: Long, startDay: Int): Long {
    // startDay 值異常時避免無限迴圈
    val safeDay = if (startDay in Calendar.SUNDAY..Calendar.SATURDAY) startDay else Calendar.MONDAY
    val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
    cal.firstDayOfWeek = safeDay
    var guard = 0
    while (cal.get(Calendar.DAY_OF_WEEK) != safeDay && guard < 7) {
        cal.add(Calendar.DATE, -1)
        guard++
    }
    cal.apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

fun getEndOfWeekTimestamp(timestamp: Long, startDay: Int): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = getStartOfWeekTimestamp(timestamp, startDay) }
    cal.add(Calendar.DATE, 6)
    cal.apply {
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 59)
        set(Calendar.MILLISECOND, 999)
    }
    return cal.timeInMillis
}

// ==========================================
// 2. 資料模型
// ==========================================
data class InteractionRecord(
    val id: String = UUID.randomUUID().toString(),
    val rawSenderName: String,
    val appName: String,
    val isIncoming: Boolean,
    val wordCount: Int,
    val durationSeconds: Int = 0,
    val isGroup: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val isMissedCall: Boolean = false,
    val isCall: Boolean = false,
    val subSender: String? = null,
    /**
     * 通話方向：0 不知道、1 對方打來、2 我打出去。
     * ⚠️ 只有真的抓得到證據才標（先看到來電鈴響＝對方打來），抓不到就留 0 顯示「通話」，不要猜。
     */
    val callDirection: Int = 0
) {
    // 12 個欄位；仍相容舊的 8 欄位資料
    fun toCsvString() = listOf(
        id,
        sanitizeForCsv(rawSenderName),
        sanitizeForCsv(appName),
        isIncoming.toString(),
        wordCount.toString(),
        durationSeconds.toString(),
        isGroup.toString(),
        timestamp.toString(),
        isMissedCall.toString(),
        isCall.toString(),
        subSender?.let { sanitizeForCsv(it) } ?: "",
        callDirection.toString()
    ).joinToString("|#|")

    companion object {
        fun fromCsvString(csv: String): InteractionRecord? {
            try {
                val parts = csv.split("|#|")
                if (parts.size < 8) return null
                return InteractionRecord(
                    id = parts[0],
                    rawSenderName = parts[1],
                    appName = parts[2],
                    isIncoming = parts[3].toBoolean(),
                    wordCount = parts[4].toIntOrNull() ?: 0,
                    durationSeconds = parts[5].toIntOrNull() ?: 0,
                    isGroup = parts[6].toBoolean(),
                    timestamp = parts[7].toLongOrNull() ?: 0L,
                    isMissedCall = parts.getOrNull(8)?.toBoolean() ?: false,
                    isCall = parts.getOrNull(9)?.toBoolean() ?: false,
                    subSender = parts.getOrNull(10)?.takeIf { it.isNotBlank() },
                    callDirection = parts.getOrNull(11)?.toIntOrNull() ?: 0
                )
            } catch (_: Exception) { }
            return null
        }
    }
}


data class HourlyStat(val hour: Int, var durationSeconds: Long = 0L, var msgCount: Int = 0, var missedCalls: Int = 0) {
    val score: Long get() = (durationSeconds / 60) + (if (durationSeconds % 60 > 0) 1 else 0) + msgCount + (missedCalls * 5L)
}

data class SenderStat(
    val unifiedName: String,
    // recordCount = 全部紀錄；incomingCount = 對方傳進來的次數
    val recordCount: Int,
    val incomingCount: Int,
    val msgCount: Int,
    val callCount: Int,
    val incomingWords: Int,
    val avgWordsPerMessage: Int,
    val totalDurationSeconds: Long,
    val callDurationSeconds: Long,
    val appNames: Set<String>,
    val category: ContactCategory,
    val isGroup: Boolean,
    val subSenders: Map<String, Int> = emptyMap()
)

// ── 深度分析用的模型 ──
data class TrendPoint(val label: String, val dayStart: Long, val durationSeconds: Long, val msgCount: Int)

/**
 * 釘在列表頂端的日期列。
 *
 * 往下滑之後還是要看得出「現在在看哪一天」，否則捲到一半根本忘了範圍。
 * 背景必須不透明並帶下緣分隔線，不然捲動的內容會從底下透出來。
 */
@Composable
fun StickyDateBar(
    filter: DateFilter,
    onChange: (DateFilter) -> Unit,
    weekStartDay: Int,
    trailing: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(AppColors.Background)
            // 上方留白：頂端標題列的分隔線緊貼著分頁列，看起來很擠。
            // 背景寫在 padding 之前，捲動時內容才不會從留白處透出來。
            .padding(top = 5.dp, bottom = 8.dp)
    ) {
        TimeFilterSelector(filter, onChange, weekStartDay, trailing)
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = AppColors.BorderLight)
    }
}

/**
 * 左右滑動切換日期／週。
 *
 * ⚠️ 掛在整頁的容器上，不是掛在日期列上。
 *    掛在日期列的話，分頁鈕與箭頭都有自己的 clickable，會先吃掉手勢，滑起來時靈時不靈。
 * ⚠️ 垂直捲動不受影響：LazyColumn 只消費垂直方向的拖曳，
 *    水平方向沒人消費，事件才會冒泡到這裡。頁面內用了 horizontalScroll 的橫向清單
 *    （標籤列、平台列）會自己消費掉，滑那幾條不會誤觸換日期，這是對的。
 * 「全部」與「區間」沒有上一期／下一期可言，直接不掛。
 */
fun Modifier.dateSwipe(filter: DateFilter, onChange: (DateFilter) -> Unit): Modifier =
    if (filter.type == FilterType.ALL || filter.type == FilterType.RANGE) this
    else this.pointerInput(filter) {
        var total = 0f
        detectHorizontalDragGestures(
            onDragStart = { total = 0f },
            onDragEnd = {
                val step = if (filter.type == FilterType.SPECIFIC_DAY) 1 else 7
                // 門檻要夠大，不然直向捲動時手指稍微歪掉就換日期
                if (total <= -90f) onChange(filter.copy(timestamp = shiftDays(filter.timestamp, step)))
                else if (total >= 90f) onChange(filter.copy(timestamp = shiftDays(filter.timestamp, -step)))
            }
        ) { _, dragAmount -> total += dragAmount }
    }

private val shiftCal = ThreadLocal.withInitial { Calendar.getInstance() }

fun shiftDays(ts: Long, days: Int): Long {
    val c = shiftCal.get()!!
    c.timeInMillis = ts
    c.add(Calendar.DATE, days)
    return c.timeInMillis
}

/** 頂層版的當日零點；ViewModel 內另有一份私有實作 */
private val topDayCal = ThreadLocal.withInitial { Calendar.getInstance() }

fun startOfDayMs(ts: Long): Long {
    val c = topDayCal.get()!!
    c.timeInMillis = ts
    c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

private val dowCal = ThreadLocal.withInitial { Calendar.getInstance() }

/** ⚠️ 會被逐筆呼叫，不能在裡面 new Calendar */
fun isWeekend(ts: Long): Boolean {
    val c = dowCal.get()!!
    c.timeInMillis = ts
    val d = c.get(Calendar.DAY_OF_WEEK)
    return d == Calendar.SATURDAY || d == Calendar.SUNDAY
}

/**
 * 洞察頁的一個可排序區塊。
 * body 是 @Composable，先收集起來、依使用者存的順序再輸出。
 */
class Sec(val id: String, val label: String, val body: @Composable () -> Unit)

/**
 * 洞察區塊的完整清單（id 與顯示名稱）。
 * ⚠️ 排序對話框吃這份常數，不是吃「這次畫了哪些」——
 *    有些區塊在沒資料時不會畫出來（例如通話統計），
 *    但使用者還是應該能先幫它排好位置。
 *    新增區塊時這裡要一起加，順序即預設順序。
 */
/**
 * 概況頁可排序／可隱藏的區塊。
 *
 * %s id 一律加 `ov_` 前綴。順序與隱藏是**兩頁共用同一份存檔**，
 *    id 撞到的話，在分析頁隱藏一個區塊會連帶把概況頁的也藏起來。
 * %s 服務提醒、日期列、未分類提示不在這份清單裡：
 *    前兩個是導覽，第三個是待辦。把待辦藏起來等於讓人忘記做。
 */
val OVERVIEW_SECTIONS: List<Pair<String, String>> = listOf(
    "ov_kpi" to "重點數字",
    "ov_share" to "分享圖",
    "ov_apps" to "平台分佈",
    "ov_cats" to "標籤分佈",
    "ov_top" to "互動對象 Top 5",
    "ov_msgtime" to "訊息 vs 停留",
    "ov_group" to "個人 vs 群組",
    "ov_lengths" to "訊息長度分佈",
    "ov_calls" to "通話統計"
)

/**
 * 排過順序的人，存檔裡沒有新區塊的 id，照原本的規則會掉到最後面。
 * 分享圖放最後面等於沒有，所以補在重點數字後面；使用者之後自己拖過就照他的。
 */
fun withNewOverviewSections(order: List<String>): List<String> {
    if ("ov_share" in order || order.none { it.startsWith("ov_") }) return order
    val at = order.indexOf("ov_kpi") + 1
    return order.take(at) + "ov_share" + order.drop(at)
}

val INSIGHT_SECTIONS: List<Pair<String, String>> = listOf(
    "delta" to "與上期比較",
    "trend" to "逐日趨勢",
    "avg" to "每日平均",
    // ⚠️ 這兩張都是格子圖，長得像但問的問題完全不同。
    //    名稱一定要直接寫出「它回答什麼」，不然第一次看只看得到兩片色塊：
    //      哪幾天在聊 = 看**日曆**（近 17 週，哪幾天熱）
    //      幾點在聊   = 看**時鐘**（一天 24 小時，哪幾個鐘頭熱）
    "contrib" to "哪幾天在聊",
    "timeofday" to "時段分佈",
    "heatmap" to "幾點在聊",
    "words" to "常用詞",
    "conc" to "社交集中度",
    "weekday" to "平日 vs 週末",
    "night" to "深夜社交",
    "streaks" to "連續互動排行",
    "cross" to "跨平台聯絡",
    "persona" to "社交人格",
    "churn" to "新出現的人"
)

/** 活躍密度的一格：某一天的互動次數與聊天人數 */
data class ContribDay(val dayStart: Long, val count: Int, val people: Int)

data class PeriodDelta(val current: Long, val previous: Long) {
    /** 與上一個同長度區間相比的變化百分比；上期為 0 時無法計算成長率 */
    val deltaPct: Int? get() = if (previous <= 0L) null else (((current - previous) * 100.0) / previous).toInt()
}

data class ConcentrationStat(val activeContacts: Int, val top1Pct: Int, val top3Pct: Int, val gini: Int)
data class ChurnStat(val newcomers: List<String>, val dormant: List<Pair<String, Int>>)
/**
 * @param timed 真正抓到通話秒數的通數。平均時長只能除以它，
 *   不能除以 answered —— 多數 Android 原生撥號 App 接通後根本不發通知，
 *   那些通話沒有秒數，除進去只會把平均值稀釋成 0。
 */
data class CallSummary(
    val total: Int, val answered: Int, val missed: Int,
    val totalSeconds: Long, val timed: Int = 0,
    /** 對方打來（含未接）、我打出去、分不出方向的通數 */
    val incoming: Int = 0, val outgoing: Int = 0, val unknownDir: Int = 0
) {
    val avgSeconds: Long get() = if (timed > 0) totalSeconds / timed else 0L
    val missRate: Int get() = if (total > 0) (missed * 100) / total else 0
    val hasDuration: Boolean get() = timed > 0
}
data class CoverageStat(val activeDays: Int, val totalDays: Int, val longestStreak: Int, val currentStreak: Int) {
    val pct: Int get() = if (totalDays > 0) (activeDays * 100) / totalDays else 0
}
data class GroupSplit(val groupDuration: Long, val personDuration: Long, val groupMsgs: Int, val personMsgs: Int)

data class AppUsageStat(val appName: String, val totalDurationSeconds: Long, val incomingCount: Int)
data class CategoryStat(
    val category: ContactCategory,
    val totalDurationSeconds: Long,
    val incomingCount: Int,
    /** 這個標籤底下有幾位聯絡人（本期有互動的）*/
    val peopleCount: Int = 0
)
data class TimeOfDayStat(val period: String, val percentage: Float, val color: Color, val explicitTimeRange: String)

/**
 * 時段與星期的顯示名稱。
 *
 * ⚠️ 原始值保持中文，因為它同時是**比對用的 key**：
 *    下鑽時用 "早晨" 去決定要篩哪幾個小時，
 *    星期則是用索引排的。把資料本身翻成英文，比對會整個失效。
 *    所以只在印出來的時候換。
 */
fun periodLabel(zh: String): String = when (zh) {
    "早晨" -> L.t("早晨", "Morning")
    "下午" -> L.t("下午", "Afternoon")
    "夜晚" -> L.t("夜晚", "Evening")
    else -> zh
}

fun weekdayLabel(zh: String): String = when (zh) {
    "日" -> L.t("日", "Sun")
    "一" -> L.t("一", "Mon")
    "二" -> L.t("二", "Tue")
    "三" -> L.t("三", "Wed")
    "四" -> L.t("四", "Thu")
    "五" -> L.t("五", "Fri")
    "六" -> L.t("六", "Sat")
    else -> zh
}

/**
 * 「電話」與「未顯示來電者」的顯示名稱。
 * ⚠️ 兩個都是**資料值**：「電話」寫在紀錄檔裡，「未顯示來電者」是下鑽名單的 key。
 *    只能在印出來的那一刻換，不能改存的值，否則舊紀錄會對不上。
 */
const val UNKNOWN_CALLER = "未顯示來電者"
fun appLabel(name: String): String = if (name == "電話") L.t("電話", "Phone") else name
fun callerLabel(name: String): String = if (name == UNKNOWN_CALLER) L.t("未顯示來電者", "Unknown caller") else name

/** 訊息長度級距。原始值跟著快取走，所以也是顯示時才換 */
fun lengthLabel(zh: String): String = if (L.isEn) zh.replace(" 字", " chars") else zh

/** 「調整區塊」清單上的名稱。英文要跟各區塊 Sec(...) 的標題一致 */
fun sectionLabel(id: String, zh: String): String = if (!L.isEn) zh else when (id) {
    "ov_kpi" -> "Key numbers"
    "ov_share" -> "Share image"
    "ov_apps" -> "By app"
    "ov_cats" -> "By tag"
    "ov_top" -> "Top 5 contacts"
    "ov_msgtime" -> "Messages vs time"
    "ov_group" -> "1-on-1 vs group"
    "ov_lengths" -> "Message length"
    "ov_calls" -> "Calls"
    "delta" -> "vs last period"
    "trend" -> "Daily trend"
    "avg" -> "Daily average"
    "contrib" -> "Days you chat"
    "timeofday" -> "Time of day"
    "heatmap" -> "Hours you chat"
    "words" -> "Common words"
    "conc" -> "Social concentration"
    "weekday" -> "Weekday vs weekend"
    "night" -> "Late-night chats"
    "streaks" -> "Longest streaks"
    "cross" -> "Cross-app contacts"
    "persona" -> "Your social type"
    "churn" -> "New people"
    else -> zh
}

/** 「M/d（E）」：括號與星期都跟著語言 */
fun dayWithWeekFormat(): SimpleDateFormat =
    if (L.isEn) SimpleDateFormat("M/d (EEE)", Locale.US) else SimpleDateFormat("M/d（E）", Locale.TAIWAN)

data class SocialPersona(val title: String, val description: String, val emoji: String) {
    companion object {
        // getter：寫成常數的話只在第一次載入時算一次，切語言後會停在舊的語言
        val ALL_TYPES: List<SocialPersona> get() = listOf(
            SocialPersona(L.t("與世無爭", "Off the grid"), L.t("保留了能量給自己，享受遠離喧囂的寧靜。\n(無任何互動紀錄)", "You kept your energy for yourself and enjoyed the quiet.\n(No activity recorded)"), "🍃"),
            SocialPersona(L.t("靜默傾聽者", "Silent listener"), L.t("花了不少時間在對話中，或許正反覆閱讀或默默陪伴。\n(有較長停留時間但無訊息)", "You spend real time in conversations — rereading, or simply being there.\n(Long stays, no messages)"), "🦉"),
            SocialPersona(L.t("潛水觀察員", "Quiet observer"), L.t("快速滑過對話不留痕跡，偶爾看看大家在聊什麼。\n(極短暫停留且無訊息)", "You skim through chats without leaving a trace, checking in now and then.\n(Very brief stays, no messages)"), "🤿"),
            SocialPersona(L.t("深度交流家", "Deep talker"), L.t("傾向與他人進行深度的文字或語音交流，而非敷衍回覆。\n(平均每則訊息停留時間極長)", "You tend towards long, real exchanges rather than quick replies.\n(Very high time spent per message)"), "☕"),
            SocialPersona(L.t("訊息機關槍", "Rapid-fire texter"), L.t("訊息來得快回得也快！總能迅速處理大量對話，不拖泥帶水。\n(短時間內接收高頻率訊息)", "Messages come fast and go fast. You clear a lot of conversations without dawdling.\n(High message frequency in short bursts)"), "⚡"),
            SocialPersona(L.t("守護型陪伴者", "Steady companion"), L.t("回話不多，但總是長時間開著對話框陪伴對方。\n(極長總停留時間但訊息量稀少)", "You don't reply much, but you keep the chat open and stay present.\n(Very long total time, few messages)"), "🛡️"),
            SocialPersona(L.t("平衡社交者", "Balanced socialiser"), L.t("社交節奏拿捏得恰到好處，不冷落他人也不過度消耗自己。\n(適度的停留時間與互動比例)", "You pace your social life well — no one is neglected, and you don't burn out.\n(Balanced time and activity)"), "⚖️")
        )
    }
}

// ==========================================
// 3. 資料中心 (Repository)
// ==========================================
object DataRepository {
    private val _interactions = MutableStateFlow<List<InteractionRecord>>(emptyList())
    val interactions: StateFlow<List<InteractionRecord>> = _interactions.asStateFlow()

    private val _categories = MutableStateFlow<Map<String, String>>(emptyMap())
    val categories: StateFlow<Map<String, String>> = _categories.asStateFlow()

    private val _aliases = MutableStateFlow<Map<String, String>>(emptyMap())
    val aliases: StateFlow<Map<String, String>> = _aliases.asStateFlow()

    private val _availableCategories = MutableStateFlow(ContactCategory.seedCategories)
    val availableCategories: StateFlow<List<ContactCategory>> = _availableCategories.asStateFlow()

    var isFirstLaunch = MutableStateFlow(true)
    var weekStartDay = MutableStateFlow(Calendar.MONDAY)
    val chartPaletteId = MutableStateFlow(CHART_PALETTES[0].id)
    /** 外觀：system／light／dark */
    /**
     * 介面語言："system"／"zh"／"en"。
     *
     * ⚠️ 這是**介面語言**，跟偵測規則無關。
     *    偵測規則（NON_PERSON_PATTERNS、UI_LABEL_NAMES）中英兩套永遠同時生效，
     *    不跟著這個設定走 —— 很多人手機介面是英文、LINE 卻是中文，
     *    或反過來。照介面語言挑規則會漏掉一半。
     * ⚠️ 存的是 "system" 時才跟著系統跑；使用者明確選過就固定住，
     *    不要因為他換了系統語言就偷偷改掉他的選擇。
     */
    val language = MutableStateFlow("system")

    fun setLanguage(mode: String) {
        language.value = mode
        prefs?.edit()?.putString("ui_language", mode)?.apply()
        L.lang.value = resolveLanguage(mode)
    }

    fun resolveLanguage(mode: String): String = when (mode) {
        "zh", "en" -> mode
        // ⚠️ 只認 zh 開頭當中文。zh-TW／zh-HK／zh-CN 都回 "zh"，
        //    其餘（含完全沒設定）一律英文 —— 看不懂中文的人至少看得懂英文，
        //    反過來則不成立。
        else -> if (java.util.Locale.getDefault().language.startsWith("zh")) "zh" else "en"
    }

    val themeMode = MutableStateFlow("system")

    fun setThemeMode(mode: String) {
        themeMode.value = mode
        prefs?.edit()?.putString("theme_mode", mode)?.apply()
    }

    /** 分享圖上一次選的模板、比例與內容，格式見 ShareCard.kt 的 ShareChoice */
    fun shareChoice(): String = prefs?.getString("share_choice", null).orEmpty()
    fun setShareChoice(v: String) { prefs?.edit()?.putString("share_choice", v)?.apply() }

    val recapEnabled = MutableStateFlow(true)
    /**
     * 每晚回顧的時間。
     * %s 預設 21:00，但這是個人作息的東西 —— 有人九點還在外面，
     *    有人十一點才有空看。寫死就等於叫使用者遷就 App。
     * %s 改時間之後一定要重排鬧鐘（setRecapTime 會做），
     *    只存偏好設定的話要等下一次開 App 才生效。
     */
    val recapHour = MutableStateFlow(21)
    val recapMinute = MutableStateFlow(0)

    /**
     * 「還沒分類的人太多了」提醒。
     *
     * ⚠️ 分類不是為了整齊，是為了「關係分布」那張圖有意義 ——
     *    全部都掛在未分類的話，那張圖只會告訴你「你的時間都花在未分類身上」。
     * ⚠️ 但這種提醒最容易變成騷擾。三道閘門：
     *    人數要夠多（UNCLASSIFIED_MIN）、距離上次提醒要夠久（UNCLASSIFIED_COOLDOWN_DAYS）、
     *    使用者可以直接關掉。不要為了「提高分類率」把任何一道拿掉。
     */
    val unclassifiedAlertEnabled = MutableStateFlow(true)
    /** 從提醒通知點進來時設成 true，概況頁看到就直接開分類流程 */
    val pendingClassify = MutableStateFlow(false)

    const val UNCLASSIFIED_MIN = 20
    const val UNCLASSIFIED_COOLDOWN_DAYS = 1

    fun setUnclassifiedAlert(on: Boolean) {
        unclassifiedAlertEnabled.value = on
        prefs?.edit()?.putBoolean("unclassified_alert", on)?.apply()
    }

    /**
     * 有幾個人「還沒分類、而且互動多到值得分類」。
     * ⚠️ 條件要跟概況頁那張提示卡一致（未分類 + 至少 minMsgs 則訊息），
     *    不然通知說 12 位、點進去只剩 3 位，使用者會覺得數字在亂跳。
     */
    fun countUnclassified(minMsgs: Int = 3): Int {
        val cats = _categories.value
        val al = _aliases.value
        val counts = HashMap<String, Int>()
        _interactions.value.forEach { r ->
            if (!r.isIncoming || r.isCall || r.isMissedCall) return@forEach
            val u = al[r.rawSenderName] ?: r.rawSenderName
            if (isExcludedFromStats(u, cats)) return@forEach
            if ((cats[u] ?: ContactCategory.OTHER.id) != ContactCategory.OTHER.id) return@forEach
            counts[u] = (counts[u] ?: 0) + 1
        }
        return counts.count { it.value >= minMsgs }
    }

    /**
     * 距離上次提醒夠久了嗎。真的要發才會把時間記下去（見 markUnclassifiedNotified）。
     *
     * ⚠️ 要扣 3 小時的容差，跟雲端備份同一個道理：
     *    鬧鐘是 setWindow（一小時的窗），兩次觸發之間可能只隔 23 小時多一點。
     *    嚴格比對「滿 N 天」的話會差那幾十分鐘而跳過，
     *    設定 1 天實際會變成兩天發一次。
     */
    fun unclassifiedAlertDue(): Boolean {
        val p = prefs ?: return false
        val last = p.getLong("unclassified_notified", 0L)
        return System.currentTimeMillis() - last >=
            UNCLASSIFIED_COOLDOWN_DAYS * 86_400_000L - 3 * 3_600_000L
    }

    fun markUnclassifiedNotified() {
        prefs?.edit()?.putLong("unclassified_notified", System.currentTimeMillis())?.apply()
    }

    /**
     * 本機許願清單：自己許過什麼願、什麼時候許的（時間, 內容）。
     * ⚠️ 只存在這支手機。App 沒有網路權限，不可能把願望傳出去 ——
     *    要讓別人看到只能靠使用者自己按「寄出」或開外部許願板。
     *    （但存在 RelateStatsData.xml 裡，會跟著 Android 系統層級的自動備份
     *    進到使用者自己的 Google 帳號。那是 OS 做的，不是 App 傳的。）
     * ⚠️ 存一整串字串而不是 StringSet：StringSet 沒有順序，
     *    許願清單要照時間由新到舊排。欄位用 \u001E、筆數用 \u001D 分隔，
     *    使用者打得出來的字元不會撞到。
     */
    val wishes = MutableStateFlow<List<Pair<Long, String>>>(emptyList())
    private const val WISH_SEP = "\u001D"
    private const val WISH_FIELD = "\u001E"

    private fun saveWishes() {
        prefs?.edit()?.putString(
            "wishes",
            wishes.value.joinToString(WISH_SEP) { it.first.toString() + WISH_FIELD + it.second }
        )?.apply()
    }

    fun addWish(text: String) {
        val t = text.trim()
        if (t.isBlank()) return
        // 留最近 50 筆就夠了，不讓它無限長大
        wishes.value = (listOf(System.currentTimeMillis() to t) + wishes.value).take(50)
        saveWishes()
    }

    fun removeWish(ts: Long) {
        wishes.value = wishes.value.filterNot { it.first == ts }
        saveWishes()
    }
    /** 從回顧通知點進來時設成 true，主畫面看到就開概要彈窗 */
    val pendingRecap = MutableStateFlow(false)

    /**
     * 開場畫面這次啟動播過了沒有。
     * ⚠️ 放在這裡（process 層）而不是 remember：旋轉、切深淺色、從設定頁回來
     *    都會重組，用 remember 的話每次都重播一次開場。
     * ⚠️ 要等**淡出完**才設 true，而且要是 StateFlow：啟動時會自己跳出來的彈窗
     *    （每日報告、分類、更新說明、更新已下載）都在等它。Dialog 有自己的視窗，
     *    永遠疊在開場畫面上面，跟組合裡的先後順序無關。
     */
    val splashDone = MutableStateFlow(false)

    var autoBackupEnabled = MutableStateFlow(false)
    var lastAutoBackupTime = MutableStateFlow(0L)

    // 自動清理掉的異常紀錄數（設定頁顯示用）
    val lastCleanupRemoved = MutableStateFlow(0)

    // 服務心跳：讓使用者一眼看出無障礙服務到底還活著沒有
    val lastServiceBeat = MutableStateFlow(0L)
    fun beat() { lastServiceBeat.value = System.currentTimeMillis() }

    private const val CRASH_FILE = "RelateStats_LastCrash.txt"

    /**
     * 攔截未捕捉例外並寫檔。
     * 沒有裝置可以看 logcat 時，這是唯一能問出閃退原因的方法；
     * 寫完一定要交回原本的 handler，否則系統無法正常結束程序。
     */
    fun installCrashReporter(context: Context) {
        val ctx = context.applicationContext
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, err ->
            runCatching {
                val sw = java.io.StringWriter()
                err.printStackTrace(java.io.PrintWriter(sw))
                val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                File(ctx.filesDir, CRASH_FILE).writeText(
                    L.t("時間：", "Time: ") + "$stamp\n" + L.t("版本：", "Version: ") + "$APP_VERSION\n" + L.t("執行緒：", "Thread: ") + "${thread.name}\n\n$sw"
                )
            }
            prev?.uncaughtException(thread, err)
        }
    }

    /**
     * 記錄「有接住、但不該發生」的例外。
     *
     * 統計算到一半丟例外時，如果讓它往上冒就是整個 App 閃退，
     * 而且沒有裝置在手邊根本無從得知是哪一行。改成接住 + 寫檔，
     * 使用者只要到設定頁按「複製」就能把堆疊給我。
     */
    fun recordError(tag: String, err: Throwable) {
        val ctx = appContext ?: return
        runCatching {
            val sw = java.io.StringWriter()
            err.printStackTrace(java.io.PrintWriter(sw))
            val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            File(ctx.filesDir, CRASH_FILE).writeText(
                L.t("時間：", "Time: ") + "$stamp\n" + L.t("版本：", "Version: ") + "$APP_VERSION\n" + L.t("位置：", "Where: ") + "$tag" + L.t("（已接住，未閃退）", " (caught, no crash)") + "\n\n$sw"
            )
        }
        lastErrorTag.value = tag
    }

    val lastErrorTag = MutableStateFlow<String?>(null)

    fun readLastCrash(): String? {
        val ctx = appContext ?: return null
        return runCatching {
            val f = File(ctx.filesDir, CRASH_FILE)
            if (f.exists()) f.readText() else null
        }.getOrNull()
    }

    fun clearLastCrash() {
        val ctx = appContext ?: return
        runCatching { File(ctx.filesDir, CRASH_FILE).delete() }
    }

    // 偵測診斷用的環狀日誌。無法在開發機上重現使用者的 App 版本時，
    // 這是唯一能問出「服務到底看到什麼」的方法。
    val debugLog = MutableStateFlow<List<String>>(emptyList())
    private var lastLogLine = ""
    private const val DBG_L = "\u2991"
    private const val DBG_R = "\u2992"
    private val DBG_RE = Regex("\u2991(.*?)\u2992")

    fun logDetect(line: String) {
        if (line == lastLogLine) return
        lastLogLine = line
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        debugLog.update { (it + "$stamp  $line").takeLast(60) }
    }

    fun clearDetectLog() { debugLog.value = emptyList(); lastLogLine = "" }

    /**
     * 診斷紀錄裡的聯絡人／聊天室名字，用這一對標記包起來。
     *
     * ⚠️ 偵測紀錄會寫進「服務到底看到什麼」——那一定包含真實的聊天室名字。
     *    它只存在記憶體（不進備份），使用者自己在畫面上看是自己的資料、照舊顯示真名；
     *    但「複製紀錄貼給開發者」這條路會把名字帶出這支手機，跟隱私權政策
     *    「開發者也看不到」衝突。所以：**存進紀錄時把名字用標記包住**，
     *    畫面上 dbgStrip 拿掉標記還原真名，複製時 dbgMask 換成穩定代號。
     * ⚠️ 標記用 U+2991/2992（⦑⦒），正常名字不會有；萬一使用者名字真的有，
     *    dbgStrip／dbgMask 也只是多還原一次，不會出錯。
     */
    fun dbgName(real: String): String = "$DBG_L$real$DBG_R"

    /** 畫面上顯示：拿掉標記，露出真名（使用者看自己的資料） */
    fun dbgStrip(line: String): String = line.replace(DBG_L, "").replace(DBG_R, "")

    /** 複製出去：把標記包住的名字換成穩定代號，其餘（含堆疊）原封不動 */
    fun dbgMask(line: String): String =
        DBG_RE.replace(line) { m ->
            val real = m.groupValues[1]
            L.t("聯絡人#", "Contact#") + (Math.floorMod(real.hashCode(), 900) + 100)
        }

    private val _wordFreq = MutableStateFlow<Map<String, Int>>(emptyMap())
    val wordFreq: StateFlow<Map<String, Int>> = _wordFreq.asStateFlow()
    // 同時存 2/3/4 字組合，上限需放大
    private const val MAX_WORDS = 9000

    /**
     * 逐日詞頻：天 → (詞 → 次數)。這是「常用詞能跟著日期篩選走」的唯一來源。
     *
     * ⚠️ 本來只有 _wordFreq 一張全期間累計表，沒有任何時間維度 ——
     *    所以不管選今天、本週還是指定區間，看到的都是同一份。
     *    那不是篩選壞掉，是資料裡根本沒有日期可以篩。
     * ⚠️ 只保留最近 WORD_DAYS_KEEP 天、每天最多 MAX_WORDS_PER_DAY 個詞。
     *    不設上限的話：90 天 × 每天上千個 2~4 字組合，光這個檔就會比
     *    互動紀錄還大，每次存檔都要重寫一遍。
     * ⚠️ 每天超過上限時留次數最高的，所以把一週加起來會略少於真實值。
     *    這是刻意的取捨 —— 畫面上只顯示前 12 名，被丟掉的本來也排不進去。
     * ⚠️ 「全部」仍然走 _wordFreq，因為它涵蓋 WORD_DAYS_KEEP 以前的歷史。
     */
    private val _wordDays = MutableStateFlow<Map<Int, Map<String, Int>>>(emptyMap())
    val wordDays: StateFlow<Map<Int, Map<String, Int>>> = _wordDays.asStateFlow()

    /**
     * 從哪一天開始有逐日資料（epoch day，0 = 還沒有）。
     * ⚠️ 一定要存這個。使用者選的區間比它早時，看到的數字會偏少，
     *    畫面上要講明白是「從某天才開始分日統計」，不然會被當成算錯。
     */
    private val _wordDaysSince = MutableStateFlow(0)
    val wordDaysSince: StateFlow<Int> = _wordDaysSince.asStateFlow()

    /**
     * 上次問過 Play「有沒有新版」的時間，以及使用者看過哪一版的更新說明。
     *
     * ⚠️ 要節流。每次回到前景都問一次，等於每切換一次 App 就彈一次對話框，
     *    使用者會直接關掉通知權限。一天問一次就夠了。
     */
    private const val UPDATE_CHECK_INTERVAL_MS = 24L * 3600_000L

    fun updateCheckDue(): Boolean {
        val p = prefs ?: return false
        return System.currentTimeMillis() - p.getLong("last_update_check", 0L) > UPDATE_CHECK_INTERVAL_MS
    }

    fun markUpdateChecked() {
        prefs?.edit()?.putLong("last_update_check", System.currentTimeMillis())?.apply()
    }

    /**
     * Play 回報的「商店上架的版本號」。0 = 已經是最新，或還沒問到。
     *
     * ⚠️ 存下來是為了**下次開 App 立刻看得到**。
     *    不存的話每次冷啟動都要等 Play 回答，那幾百毫秒裡設定頁上
     *    什麼提示都沒有，使用者以為沒有新版。
     * ⚠️ 讀回來時要跟目前版本比一次：更新完之後這個值還留在 prefs 裡，
     *    不比就會一直顯示「有新版」，提醒變成狼來了。
     */
    private val _storeVersionCode = MutableStateFlow(0)
    val storeVersionCode: StateFlow<Int> = _storeVersionCode.asStateFlow()

    fun setStoreVersion(code: Int) {
        val v = if (code > BuildConfig.VERSION_CODE) code else 0
        if (_storeVersionCode.value == v) return
        _storeVersionCode.value = v
        prefs?.edit()?.putInt("store_version_code", v)?.apply()
    }

    /**
     * 這個新版號提醒過了沒。
     * ⚠️ 同一版只提醒一次 —— 按過「稍後」就不要再追著問，
     *    那比不提醒更讓人想關掉整個 App 的通知。
     */
    fun updatePromptDone(versionCode: Int): Boolean =
        (prefs?.getInt("update_prompted_for", 0) ?: 0) >= versionCode

    fun markUpdatePrompted(versionCode: Int) {
        prefs?.edit()?.putInt("update_prompted_for", versionCode)?.apply()
    }

    /**
     * 這次開啟是不是「更新之後第一次開」。
     *
     * ⚠️ 第一次安裝不算 —— 新使用者第一眼看到的不該是更新說明。
     *    所以沒有存過版本號時只記下目前版本，回 null。
     * ⚠️ 回傳的是**舊版號**，呼叫端用它判斷要不要顯示；
     *    這個函式有副作用（會把版本號寫進去），一次啟動只能呼叫一次。
     */
    fun consumeVersionBump(): Int? {
        val p = prefs ?: return null
        val seen = p.getInt("last_seen_version", 0)
        val now = BuildConfig.VERSION_CODE
        if (seen != now) p.edit().putInt("last_seen_version", now).apply()
        return if (seen == 0 || seen >= now) null else seen
    }

    private const val WORD_DAYS_KEEP = 90
    private const val MAX_WORDS_PER_DAY = 250
    private const val WORD_DAYS_FILE = "RelateStats_WordDays.txt"
    @Volatile
    private var lastWrittenWordDays: Map<Int, Map<String, Int>>? = null

    /** 本地時區的第幾天。時區固定時遞增且唯一，拿來當 key 比字串便宜。 */
    fun epochDayOf(ts: Long): Int = (startOfDayMs(ts) / 86_400_000L).toInt()

    @Volatile
    private var prefs: SharedPreferences? = null
    @Volatile
    private var appContext: Context? = null

    // 存檔一律在背景執行
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pendingSaveJob: Job? = null

    // 避免資料無限膨脹拖慢存檔
    private const val MAX_RECORDS = 200000

    /** v2.3：舊詞頻裡的系統通知殘渣只需要清一次 */
    private fun runWordPurgeIfNeeded() {
        val p = prefs ?: return
        // ⚠️ 每次補強 JUNK_WORD_MARKERS 或語料就要換一次旗標名稱，
        //    否則升級後不會重跑，使用者看到的還是舊的髒資料。
        if (p.getBoolean("word_purge_v30_done", false)) return
        lastWordPurge.value = purgeJunkWords()
        p.edit().putBoolean("word_purge_v30_done", true).apply()
    }

    fun init(context: Context) {
        if (prefs != null) return
        synchronized(this) {
            if (prefs != null) return
            appContext = context.applicationContext
            prefs = context.getSharedPreferences("RelateStatsData", Context.MODE_PRIVATE)
        }
        loadData()
        loadCloudBackupState()
        loadGroupState()
        loadPermDeclines()
        prefs?.getString("theme_mode", "system")?.let { themeMode.value = it }
        prefs?.getString("ui_language", "system")?.let { language.value = it }
        L.lang.value = resolveLanguage(language.value)
        val appContext = context.applicationContext
        ioScope.launch {
            runOneTimeCleanupIfNeeded(appContext)
            runWordPurgeIfNeeded()
            purgeExpiredTrash()
            performAutoBackupIfNeeded(appContext)
        }
    }

    // 每段獨立防護，單筆資料損毀不影響其餘載入
    fun loadData() {
        val p = prefs ?: return
        isFirstLaunch.value = p.getBoolean("is_first_launch", true)
        weekStartDay.value = p.getInt("week_start_day", Calendar.MONDAY)
        applyChartPalette(p.getString("chart_palette", null) ?: CHART_PALETTES[0].id)
        recapEnabled.value = p.getBoolean("recap_enabled", true)
        // ⚠️ 「我的頭貼」功能已移除。舊版挑過照片的人，App 私有目錄裡會留下一張
        //    再也沒有任何地方讀得到、使用者也刪不掉的 avatar.jpg，順手清掉。
        //    相簿裡的原圖不受影響（當初只複製了一份進來）。
        appContext?.let { c -> runCatching { File(c.filesDir, "avatar.jpg").delete() } }
        wishes.value = (p.getString("wishes", "") ?: "").split(WISH_SEP).mapNotNull { line ->
            val i = line.indexOf(WISH_FIELD)
            if (i <= 0) null
            else line.substring(0, i).toLongOrNull()?.let { ts -> ts to line.substring(i + 1) }
        }
        unclassifiedAlertEnabled.value = p.getBoolean("unclassified_alert", true)
        recapHour.value = p.getInt("recap_hour", 21).coerceIn(0, 23)
        recapMinute.value = p.getInt("recap_minute", 0).coerceIn(0, 59)
        autoBackupEnabled.value = p.getBoolean("auto_backup_enabled", false)
        // ⚠️ 舊版把備份密碼明文存在這裡。欄位已經拿掉，值也要一起清掉 ——
        //    留著就是一行誰都讀得到的密碼，而且使用者多半在別處也用同一組。
        if (p.contains("auto_backup_pwd")) p.edit().remove("auto_backup_pwd").apply()
        lastAutoBackupTime.value = p.getLong("last_auto_backup_time", 0L)

        // 先讀新的檔案；沒有就從舊版的 SharedPreferences 搬過來（只會發生一次）
        val fromFile = readRecordsFile()
        if (fromFile != null) {
            _interactions.value = fromFile.sortedBy { it.timestamp }
            // 剛從檔案讀進來，內容跟檔案一致，不需要立刻回寫
            lastWrittenRecords = _interactions.value
        } else {
            _interactions.value = runCatching {
                (p.getStringSet("interactions", emptySet()) ?: emptySet())
                    .mapNotNull { InteractionRecord.fromCsvString(it) }
                    .sortedBy { it.timestamp }
            }.getOrDefault(emptyList())
            if (_interactions.value.isNotEmpty()) {
                writeRecordsFile()
                // 搬完就把舊鍵拿掉，否則每次啟動都要多解析一次幾萬筆
                runCatching { p.edit().remove("interactions").apply() }
            }
        }

        _aliases.value = runCatching { parsePairs(p.getStringSet("aliases", emptySet())) }.getOrDefault(emptyMap())
        _blockedNames.value = runCatching { p.getStringSet("blocked_names", emptySet())?.toSet() ?: emptySet() }.getOrDefault(emptySet())
        _junkIgnored.value = runCatching { p.getStringSet("junk_ignored", emptySet())?.toSet() ?: emptySet() }.getOrDefault(emptySet())
        // 更新完之後這個值還是舊的，一定要跟目前版本比，不然會一直說「有新版」
        _storeVersionCode.value = runCatching {
            p.getInt("store_version_code", 0).takeIf { it > BuildConfig.VERSION_CODE } ?: 0
        }.getOrDefault(0)
        _sectionOrder.value = runCatching {
            p.getString("section_order", "")?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
        }.getOrDefault(emptyList())
        _hiddenSections.value = runCatching { p.getStringSet("hidden_sections", emptySet())?.toSet() ?: emptySet() }.getOrDefault(emptySet())
        _deletedNames.value = runCatching {
            (p.getStringSet("deleted_names", emptySet()) ?: emptySet()).mapNotNull { line ->
                val i = line.lastIndexOf("|=|")
                if (i > 0) line.substring(0, i) to (line.substring(i + 3).toLongOrNull() ?: 0L) else null
            }.toMap()
        }.getOrDefault(emptyMap())
        _categories.value = runCatching { parsePairs(p.getStringSet("categories", emptySet())) }.getOrDefault(emptyMap())

        _availableCategories.value = runCatching {
            val stored = p.getString("all_categories", null)
            if (!stored.isNullOrBlank()) {
                ContactCategory.ensureEssential(stored.split("|;|").mapNotNull { ContactCategory.fromCsvString(it) })
            } else {
                // 舊版只存自訂標籤，內建是寫死的 —— 合併後改用新格式
                val old = (p.getStringSet("custom_categories", emptySet()) ?: emptySet())
                    .mapNotNull { ContactCategory.fromCsvString(it) }
                ContactCategory.ensureEssential(ContactCategory.seedCategories + old)
            }
        }.getOrDefault(ContactCategory.seedCategories)

        // ⚠️ 必須在 _availableCategories 讀完之後才跑。
        //    放在前面的話會對著舊值（或空清單）做轉換，然後把旗標設成已完成 ——
        //    既沒轉到東西，之後也不會再跑。
        migrateTagColorsToIndex(p)
        migrateTagSlots(p)

        _wordSenders.value = runCatching {
            val out = HashMap<String, HashMap<String, Int>>()
            (p.getStringSet("word_senders", emptySet()) ?: emptySet()).forEach { line ->
                val parts = line.split("\u0001")
                if (parts.size == 3) {
                    val c = parts[2].toIntOrNull() ?: return@forEach
                    out.getOrPut(parts[0]) { HashMap() }[parts[1]] = c
                }
            }
            out as Map<String, Map<String, Int>>
        }.getOrDefault(emptyMap())

        _wordFreq.value = runCatching {
            (p.getStringSet("word_freq", emptySet()) ?: emptySet()).mapNotNull { line ->
                val i = line.lastIndexOf("|w|")
                if (i <= 0) null else line.substring(0, i) to (line.substring(i + 3).toIntOrNull() ?: return@mapNotNull null)
            }.toMap()
        }.getOrDefault(emptyMap())

        _wordDays.value = readWordDaysFile()
        lastWrittenWordDays = _wordDays.value
        _wordDaysSince.value = p.getInt("word_days_since", 0).let { saved ->
            // ⚠️ 檔案可能因為保留天數到期被裁掉，since 要跟著往後推，
            //    不然畫面會說「從三個月前開始統計」但其實只剩最近 90 天。
            val earliest = _wordDays.value.keys.minOrNull()
            when {
                earliest == null -> saved
                saved == 0 -> earliest
                else -> maxOf(saved, earliest)
            }
        }
    }

    private fun parsePairs(raw: Set<String>?): Map<String, String> {
        if (raw.isNullOrEmpty()) return emptyMap()
        val out = HashMap<String, String>(raw.size)
        raw.forEach { line ->
            val idx = line.indexOf("|=|")
            if (idx > 0 && idx + 3 < line.length) {
                out[line.substring(0, idx)] = line.substring(idx + 3)
            }
        }
        return out
    }

    fun completeOnboarding() {
        isFirstLaunch.value = false
        prefs?.edit()?.putBoolean("is_first_launch", false)?.apply()
    }

    /**
     * 把舊資料的標籤色（絕對 ARGB）轉成配色索引，讓它們跟著配色走。
     *
     * ⚠️ 只跑一次，用旗標擋住。跑第二次沒有壞處（索引不在 LegacyTagColors 裡就不動），
     * 但每次啟動都掃一遍沒有意義。
     * ⚠️ 對不上舊色票的（使用者從別版本帶過來的怪色）保留原樣，
     * 不要硬塞一個索引 —— 那會讓他挑好的顏色無聲無息被換掉。
     */
    private fun migrateTagColorsToIndex(p: SharedPreferences) {
        if (p.getBoolean("tag_palette_v317_done", false)) return
        val legacy = AppColors.LegacyTagColors.map { it.toArgb() }
        val migrated = _availableCategories.value.map { c ->
            val idx = legacy.indexOf(c.colorInt)
            if (c.colorInt in 0..15 || idx < 0) c else c.copy(colorInt = idx, bgColorInt = idx)
        }
        if (migrated != _availableCategories.value) {
            _availableCategories.value = migrated
            saveData(immediate = true)
        }
        p.edit().putBoolean("tag_palette_v317_done", true).apply()
    }

    /**
     * 把舊的標籤色索引搬到新的七格順序。
     *
     * 舊順序：家人 0、伴侶 1、朋友 2、工作 3、未分類 6、系統通知 7
     * 新順序：伴侶 0、家人 1、朋友 2、工作 3、其他 4、系統通知 5、未分類 6
     *
     * ⚠️ 不搬的話會出兩個問題：
     *   1. 家人與伴侶的顏色對調（純外觀，但看起來像壞掉）
     *   2. 系統通知停在索引 7 —— 新的 tags 只有 0..6，取模之後會拿到索引 0，
     *      「系統通知」會長得跟「伴侶」一模一樣。
     * ⚠️ 自訂標籤如果落在 5 或 6，也要拉回來 ——
     *    那兩格是系統通知與未分類的保留樣式（尤其 6 是虛線，代表「還沒分類」）。
     */
    private fun migrateTagSlots(p: SharedPreferences) {
        if (p.getBoolean("tag_slots_v323_done", false)) return
        val fixed = mapOf(
            ContactCategory.PARTNER.id to 0, ContactCategory.FAMILY.id to 1,
            ContactCategory.FRIEND.id to 2, ContactCategory.WORK.id to 3,
            ContactCategory.SYSTEM.id to 5, ContactCategory.OTHER.id to 6
        )
        val next = _availableCategories.value.map { c ->
            val slot = fixed[c.id]
            when {
                slot != null -> c.copy(colorInt = slot, bgColorInt = slot)
                c.colorInt in 5..15 -> c.copy(colorInt = 4, bgColorInt = 4)
                else -> c
            }
        }
        if (next != _availableCategories.value) {
            _availableCategories.value = next
            saveData(immediate = true)
        }
        p.edit().putBoolean("tag_slots_v323_done", true).apply()
    }

    private fun applyChartPalette(id: String) {
        val p = CHART_PALETTES.find { it.id == id } ?: CHART_PALETTES[0]
        chartPaletteId.value = p.id
        AppColors.chartPaletteState.value = p
    }

    fun setRecapEnabled(on: Boolean) {
        recapEnabled.value = on
        prefs?.edit()?.putBoolean("recap_enabled", on)?.apply()
    }

    fun setRecapTime(hour: Int, minute: Int) {
        recapHour.value = hour.coerceIn(0, 23)
        recapMinute.value = minute.coerceIn(0, 59)
        prefs?.edit()?.putInt("recap_hour", recapHour.value)?.putInt("recap_minute", recapMinute.value)?.apply()
        // ⚠️ 一定要重排：鬧鐘是一次性的 setWindow，不重排就還是舊時間
        appContext?.let { DailyRecap.schedule(it) }
    }

    fun setChartPalette(id: String) {
        applyChartPalette(id)
        prefs?.edit()?.putString("chart_palette", chartPaletteId.value)?.apply()
    }

    fun setWeekStartDay(day: Int) {
        weekStartDay.value = day
        prefs?.edit()?.putInt("week_start_day", day)?.apply()
    }

    fun setAutoBackup(enabled: Boolean) {
        autoBackupEnabled.value = enabled
        prefs?.edit()?.putBoolean("auto_backup_enabled", enabled)?.apply()
    }

    // 背景執行緒 + 1.5 秒去抖動，避免每則通知都全量寫檔
    private fun saveData(immediate: Boolean = false) {
        pendingSaveJob?.cancel()
        if (immediate) {
            ioScope.launch { writeToDisk() }
        } else {
            pendingSaveJob = ioScope.launch {
                // 4 秒：訊息常常是一串一串進來，合併成一次寫入
                delay(4000)
                writeToDisk()
            }
        }
    }

    /**
     * ⚠️ 互動紀錄**不能**放 SharedPreferences。
     *
     * 舊版每次存檔都把全部紀錄（實測 55,000+ 筆）轉成 CSV、丟進 HashSet、
     * 再交給 SharedPreferences 寫 XML —— 光序列化就要好幾秒，而通知一來
     * 就觸發一次（1.5 秒防抖），所以「每次通知跳出來 App 都會 LAG」。
     *
     * 改成單一純文字檔：一行一筆，順序寫入，沒有 XML 跳脫也沒有 HashSet。
     * 另外加 dirty 旗標，紀錄沒變動時連檔案都不碰。
     */
    private const val RECORDS_FILE = "RelateStats_Records.txt"

    /**
     * 上次寫進檔案的那份清單「本身」。
     *
     * ⚠️ 用參考比對而不是手動的 dirty 旗標：紀錄有十幾個地方會被改
     * （新增、批次匯入、刪除、還原、清理、匯入備份…），
     * 漏標任何一個就是資料沒存到。每次修改都會產生新的 List 實例，
     * 所以 `!==` 一定抓得到，而且是 O(1)。
     */
    private var lastWrittenRecords: List<InteractionRecord>? = null

    private fun writeRecordsFile() {
        val ctx = appContext ?: return
        val snapshot = _interactions.value
        runCatching {
            File(ctx.filesDir, RECORDS_FILE).bufferedWriter().use { w ->
                snapshot.forEach { w.write(it.toCsvString()); w.newLine() }
            }
            lastWrittenRecords = snapshot
        }
    }

    /**
     * 逐日詞頻存成獨立檔案，不放 SharedPreferences。
     * ⚠️ prefs 會在啟動時整包載進記憶體，塞幾萬行進去會拖慢冷啟動。
     * 格式：天<TAB>次數<TAB>詞。詞是 2~4 字中文或純英文單字，
     * 不可能含 TAB 或換行，所以用 TAB 當分隔是安全的。
     */
    private fun writeWordDaysFile() {
        val ctx = appContext ?: return
        val snapshot = _wordDays.value
        runCatching {
            File(ctx.filesDir, WORD_DAYS_FILE).bufferedWriter().use { w ->
                snapshot.forEach { (day, words) ->
                    words.forEach { (word, count) ->
                        w.write(day.toString()); w.write("\t")
                        w.write(count.toString()); w.write("\t")
                        w.write(word); w.newLine()
                    }
                }
            }
            lastWrittenWordDays = snapshot
        }
    }

    private fun readWordDaysFile(): Map<Int, Map<String, Int>> {
        val ctx = appContext ?: return emptyMap()
        return runCatching {
            val f = File(ctx.filesDir, WORD_DAYS_FILE)
            if (!f.exists()) return emptyMap()
            val cutoff = epochDayOf(System.currentTimeMillis()) - WORD_DAYS_KEEP
            val out = HashMap<Int, HashMap<String, Int>>()
            f.forEachLine { line ->
                val a = line.indexOf('\t')
                if (a <= 0) return@forEachLine
                val b = line.indexOf('\t', a + 1)
                if (b <= a) return@forEachLine
                val day = line.substring(0, a).toIntOrNull() ?: return@forEachLine
                if (day < cutoff) return@forEachLine
                val count = line.substring(a + 1, b).toIntOrNull() ?: return@forEachLine
                val word = line.substring(b + 1)
                if (word.isNotEmpty()) out.getOrPut(day) { HashMap() }[word] = count
            }
            out as Map<Int, Map<String, Int>>
        }.getOrDefault(emptyMap())
    }

    private fun readRecordsFile(): List<InteractionRecord>? {
        val ctx = appContext ?: return null
        return runCatching {
            val f = File(ctx.filesDir, RECORDS_FILE)
            if (!f.exists()) return null
            f.readLines().mapNotNull { InteractionRecord.fromCsvString(it) }
        }.getOrNull()
    }

    private fun writeToDisk() {
        val p = prefs ?: return
        if (_interactions.value !== lastWrittenRecords) writeRecordsFile()
        if (_wordDays.value !== lastWrittenWordDays) writeWordDaysFile()
        runCatching {
            val aliases = _aliases.value.map { "${it.key}|=|${it.value}" }.toSet()
            val cats = _categories.value.map { "${it.key}|=|${it.value}" }.toSet()
            val allCats = _availableCategories.value.joinToString("|;|") { it.toCsvString() }
            val words = _wordFreq.value.entries.map { "${it.key}|w|${it.value}" }.toSet()
            p.edit().apply {
                putStringSet("aliases", aliases)
                putStringSet("categories", cats)
                putString("all_categories", allCats)
                putStringSet("word_freq", words)
                putInt("word_days_since", _wordDaysSince.value)
                // word \u0001 sender \u0001 count —— 用控制字元當分隔，名字裡不可能出現
                putStringSet("word_senders", _wordSenders.value.flatMap { (w, senders) ->
                    senders.map { (n, c) -> w + "\u0001" + n + "\u0001" + c }
                }.toSet())
                putStringSet("blocked_names", _blockedNames.value)
                putString("section_order", _sectionOrder.value.joinToString(","))
                putStringSet("hidden_sections", _hiddenSections.value)
                putStringSet("deleted_names", _deletedNames.value.map { it.key + "|=|" + it.value }.toSet())
            }.apply()
        }
    }

    // ── 權限拒絕次數 ──────────────────────────────────────
    /**
     * 各權限在說明畫面按了幾次「不同意」。
     * ⚠️ 拒絕兩次以上的，提醒就收成一行灰字 —— 有些人就是不想開，
     *    一直用紅字大卡追著跑只會讓人想刪 App。不開權限 App 一樣能用，只是少了那部分數據。
     */
    val permDeclines = MutableStateFlow<Map<String, Int>>(emptyMap())

    /**
     * 無障礙服務曾經連線過。
     * ⚠️ 用來分辨「被系統關掉」與「從來沒開過」：前者要警示，後者只是還沒決定，
     *    不可以說「被關掉了」，也不要每晚發通知。
     */
    val accessEverOn = MutableStateFlow(false)

    fun markAccessEverOn() {
        if (accessEverOn.value) return
        accessEverOn.value = true
        prefs?.edit()?.putBoolean("access_ever_on", true)?.apply()
    }

    /**
     * 服務實際開起來了，之前按過的「先不用」就不算數。
     * ⚠️ 不清掉的話，日後被系統關掉時只會剩一行小字，使用者不會發現停留時間沒在記。
     */
    fun clearPermissionDeclined(kind: String) {
        if ((permDeclines.value[kind] ?: 0) == 0) return
        permDeclines.value = permDeclines.value + (kind to 0)
        prefs?.edit()?.remove("perm_decline_$kind")?.apply()
    }

    /**
     * 無障礙服務的說明頁已經給使用者看過、而且他按了同意或不同意。
     * ⚠️ 按返回鍵離開不算回答，不要在那裡設成 true。
     */
    val accessAsked = MutableStateFlow(false)
    /** 從首頁或設定打開無障礙說明頁。只是畫面狀態，不存檔 */
    val accessPageOpen = MutableStateFlow(false)

    fun markAccessAsked() {
        accessAsked.value = true
        prefs?.edit()?.putBoolean("access_asked", true)?.apply()
    }

    /** 「先不用」：直接記成兩次拒絕，提醒立刻收成一行小字，不必按第二次。 */
    fun snoozePermissions(kinds: List<String>) {
        kinds.forEach { k -> while ((permDeclines.value[k] ?: 0) < 2) notePermissionDeclined(k) }
    }

    fun notePermissionDeclined(kind: String) {
        val n = (permDeclines.value[kind] ?: 0) + 1
        permDeclines.update { it + (kind to n) }
        prefs?.edit()?.putInt("perm_decline_$kind", n)?.apply()
    }

    private fun loadPermDeclines() {
        val p = prefs ?: return
        permDeclines.value = listOf("notif", "access", "usage").associateWith { p.getInt("perm_decline_$it", 0) }
        // 以前就在說明視窗按過「不同意」的人也算問過了，更新後不要再跳出來
        accessAsked.value = p.getBoolean("access_asked", false) || (permDeclines.value["access"] ?: 0) > 0
        // 這個旗標是 1.1.17 才有的；舊版使用者看有沒有停留時間的紀錄就知道開過沒有
        if (p.getBoolean("access_ever_on", false) || _interactions.value.any { !it.isCall && it.durationSeconds > 0 }) markAccessEverOn()
    }

    // ── 群組判定 ──────────────────────────────────────────
    /** 使用者手動指定：名稱 → true 群組／false 個人。比自動判斷優先。 */
    val groupOverrides = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    /**
     * 曾經被判定為群組的名稱。
     * ⚠️ 同一個 LINE 群組有時帶群組訊號、有時沒有（例如停留時間紀錄一律不帶），
     *    只看單筆紀錄會讓同一個群組一半算群組、一半算個人。只要有一次是群組，整個對話都算群組。
     */
    private val knownGroups = java.util.Collections.newSetFromMap(java.util.concurrent.ConcurrentHashMap<String, Boolean>())

    fun isGroupName(unified: String): Boolean = groupOverrides.value[unified] ?: (unified in knownGroups)

    private fun resolveGroup(r: InteractionRecord): InteractionRecord {
        val unified = _aliases.value[r.rawSenderName] ?: r.rawSenderName
        val o = groupOverrides.value[unified]
        val g = o ?: (r.isGroup || unified in knownGroups)
        if (g && o == null) knownGroups.add(unified)
        return if (g == r.isGroup) r else r.copy(isGroup = g)
    }

    private fun loadGroupState() {
        val p = prefs ?: return
        groupOverrides.value = (p.getStringSet("group_overrides", emptySet()) ?: emptySet()).mapNotNull { e ->
            val parts = e.split("|=|")
            if (parts.size == 2) parts[0] to (parts[1] == "1") else null
        }.toMap()
        val aliases = _aliases.value
        _interactions.value.forEach { if (it.isGroup) knownGroups.add(aliases[it.rawSenderName] ?: it.rawSenderName) }
        applyGroupState()
    }

    /** 把群組判定套回所有既有紀錄，讓統計、篩選、群組 vs 個人卡片看到的是同一個答案 */
    private fun applyGroupState() {
        val aliases = _aliases.value
        val ov = groupOverrides.value
        var changed = false
        val next = _interactions.value.map { r ->
            val u = aliases[r.rawSenderName] ?: r.rawSenderName
            val g = ov[u] ?: (r.isGroup || u in knownGroups)
            if (g != r.isGroup) { changed = true; r.copy(isGroup = g) } else r
        }
        if (changed) {
            _interactions.value = next
            saveData()
        }
    }

    /** 使用者在聯絡人選單手動改：true 群組、false 個人 */
    /**
     * 截圖模式開著時擋下所有「用名字改資料」的動作。回傳 true 代表被擋下。
     * ⚠️ 新增任何以名字為參數的寫入函式，第一行都要呼叫這個。
     */
    private fun screenshotGuard(): Boolean {
        if (!ScreenshotMode.enabled.value) return false
        val ctx = appContext ?: return true
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(ctx, L.t("截圖模式中，暫停編輯聯絡人。到「設定 → 截圖模式」關閉即可。", "Editing contacts is paused in screenshot mode. Turn it off in Settings → Screenshot mode."), Toast.LENGTH_SHORT).show()
        }
        return true
    }

    fun setGroupOverride(unified: String, isGroup: Boolean) {
        if (screenshotGuard()) return
        groupOverrides.update { it + (unified to isGroup) }
        if (isGroup) knownGroups.add(unified) else knownGroups.remove(unified)
        prefs?.edit()?.putStringSet(
            "group_overrides",
            groupOverrides.value.map { it.key + "|=|" + (if (it.value) "1" else "0") }.toSet()
        )?.apply()
        applyGroupState()
    }

    fun addInteraction(incoming: InteractionRecord) {
        // 服務可能先於 Activity 啟動，prefs 未就緒時不能靜靜丟資料
        if (prefs == null) return
        /**
         * ⚠️ 永不記錄要擋在這裡，不是掛在其中一條路上。
         *    通知訊息、通話中通知結束、通話通知、無障礙停留時間 ——
         *    四條路都從這個漏斗進來，之前只有「通知訊息」那一條有檢查，
         *    所以封完的東西照樣從其他三條長回來。
         * ⚠️ 連合併後的名字一起比：帳號 A 被併進已封鎖的 B，A 也不記。
         */
        val unifiedIn = _aliases.value[incoming.rawSenderName] ?: incoming.rawSenderName
        if (isBlocked(incoming.rawSenderName) || isBlocked(unifiedIn)) return
        val record = resolveGroup(incoming)

        _interactions.update { list ->
            val next = list + record
            if (next.size > MAX_RECORDS) next.takeLast(MAX_RECORDS) else next
        }
        val unifiedName = _aliases.value[record.rawSenderName] ?: record.rawSenderName
        if (!_categories.value.containsKey(unifiedName)) {
            val cat = if (isNonPersonContact(unifiedName)) ContactCategory.SYSTEM.id else ContactCategory.OTHER.id
            _categories.update { it + (unifiedName to cat) }
        }
        saveData()
    }

    // ── 紀錄垃圾桶 ──────────────────────────────────────────
    // snapshotForUndo 只有「上一步」一份。刪錯東西常常過幾天才發現，
    // 所以刪掉的紀錄再另存一份，保留 7 天，可個別還原。
    private const val TRASH_PREFIX = "RelateStats_Trash_"
    private const val TRASH_KEEP_MS = 7L * 86_400_000L

    data class TrashBatch(val file: String, val deletedAt: Long, val label: String, val count: Int)

    private fun trashDir(): File? = appContext?.filesDir

    /** 刪除前呼叫：把即將消失的紀錄存進垃圾桶 */
    fun moveToTrash(label: String, records: List<InteractionRecord>) {
        if (records.isEmpty()) return
        val dir = trashDir() ?: return
        runCatching {
            val now = System.currentTimeMillis()
            // 檔名自帶時間與標籤，列表不用另外存索引
            val safe = label.replace(Regex("[^\\u4e00-\\u9fa5A-Za-z0-9]"), "")
            File(dir, TRASH_PREFIX + now + "_" + safe + ".txt")
                .writeText(records.joinToString("\n") { it.toCsvString() })
        }
    }

    fun listTrash(): List<TrashBatch> {
        val dir = trashDir() ?: return emptyList()
        return runCatching {
            (dir.listFiles { f -> f.name.startsWith(TRASH_PREFIX) } ?: emptyArray()).mapNotNull { f ->
                val body = f.name.removePrefix(TRASH_PREFIX).removeSuffix(".txt")
                val ts = body.substringBefore('_').toLongOrNull() ?: return@mapNotNull null
                val label = body.substringAfter('_', "").ifBlank { L.t("刪除紀錄", "Delete records") }
                TrashBatch(f.name, ts, label, f.readLines().count { it.isNotBlank() })
            }.sortedByDescending { it.deletedAt }
        }.getOrDefault(emptyList())
    }

    /** @return 還原了幾筆 */
    fun restoreTrash(fileName: String): Int {
        val dir = trashDir() ?: return 0
        return runCatching {
            val f = File(dir, fileName)
            if (!f.exists()) return 0
            val recs = f.readLines().mapNotNull { InteractionRecord.fromCsvString(it) }
            // 用 id 去重，重複按還原不會變成兩份
            val existing = _interactions.value.mapTo(HashSet()) { it.id }
            val fresh = recs.filter { it.id !in existing }
            if (fresh.isNotEmpty()) {
                _interactions.update { (it + fresh).sortedBy { r -> r.timestamp } }
                saveData(immediate = true)
            }
            f.delete()
            fresh.size
        }.getOrDefault(0)
    }

    /** 某一批垃圾桶裡有哪些對象、各幾筆、時間範圍 —— 不還原也要看得到內容 */
    fun peekTrash(fileName: String): List<Triple<String, Int, String>> {
        val dir = trashDir() ?: return emptyList()
        return runCatching {
            val f = File(dir, fileName)
            if (!f.exists()) return emptyList()
            val recs = f.readLines().mapNotNull { InteractionRecord.fromCsvString(it) }
            val fmt = SimpleDateFormat("M/d", Locale.US)
            recs.groupBy { _aliases.value[it.rawSenderName] ?: it.rawSenderName }
                .map { (name, list) ->
                    val from = list.minOf { it.timestamp }
                    val to = list.maxOf { it.timestamp }
                    val span = if (fmt.format(Date(from)) == fmt.format(Date(to))) fmt.format(Date(from))
                    else fmt.format(Date(from)) + "-" + fmt.format(Date(to))
                    Triple(name, list.size, span)
                }
                .sortedByDescending { it.second }
        }.getOrDefault(emptyList())
    }

    /**
     * 只還原某一批裡的特定對象，其餘留在垃圾桶。
     *
     * ⚠️ 還原完要把檔案「重寫成剩下的」而不是整個刪掉，
     *    否則還原一個人等於順手永久刪掉同一批的其他人。
     */
    fun restoreTrashNames(fileName: String, names: Set<String>): Int {
        if (screenshotGuard()) return 0
        val dir = trashDir() ?: return 0
        return runCatching {
            val f = File(dir, fileName)
            if (!f.exists()) return 0
            val recs = f.readLines().mapNotNull { InteractionRecord.fromCsvString(it) }
            val (take, keep) = recs.partition { (_aliases.value[it.rawSenderName] ?: it.rawSenderName) in names }
            if (take.isEmpty()) return 0
            val existing = _interactions.value.mapTo(HashSet()) { it.id }
            val fresh = take.filter { it.id !in existing }
            if (fresh.isNotEmpty()) {
                _interactions.update { (it + fresh).sortedBy { r -> r.timestamp } }
                saveData(immediate = true)
            }
            if (keep.isEmpty()) f.delete() else f.writeText(keep.joinToString("\n") { it.toCsvString() })
            fresh.size
        }.getOrDefault(0)
    }

    fun purgeTrash(fileName: String) {
        val dir = trashDir() ?: return
        runCatching { File(dir, fileName).delete() }
    }

    /** 每次啟動清掉超過 7 天的批次 */
    fun purgeExpiredTrash() {
        val dir = trashDir() ?: return
        val cutoff = System.currentTimeMillis() - TRASH_KEEP_MS
        runCatching {
            listTrash().filter { it.deletedAt < cutoff }.forEach { File(dir, it.file).delete() }
        }
    }

    /** 批次新增：匯入時用，避免每筆都觸發一次存檔與分類建立 */
    fun addInteractions(incoming: List<InteractionRecord>) {
        if (incoming.isEmpty() || prefs == null) return
        val records = incoming.map { resolveGroup(it) }
        _interactions.update { list ->
            val next = list + records
            if (next.size > MAX_RECORDS) next.takeLast(MAX_RECORDS) else next
        }
        val newCats = HashMap<String, String>()
        records.forEach { r ->
            val unified = _aliases.value[r.rawSenderName] ?: r.rawSenderName
            if (!_categories.value.containsKey(unified) && !newCats.containsKey(unified)) {
                newCats[unified] = if (isNonPersonContact(unified)) ContactCategory.SYSTEM.id else ContactCategory.OTHER.id
            }
        }
        if (newCats.isNotEmpty()) _categories.update { it + newCats }
        saveData(immediate = true)
    }

    /**
     * 每個對話「已處理到哪一則訊息」的時間戳。
     * 通知服務被系統殺掉重啟後，若沒有這張表，通知裡夾帶的整段歷史會被重算一次。
     * 資料極小（一個對話一個 Long），直接放 prefs。
     */
    private val handledTimes = HashMap<String, Long>()

    fun loadHandledTimes(): Map<String, Long> {
        val p = prefs ?: return emptyMap()
        if (handledTimes.isEmpty()) {
            runCatching {
                (p.getStringSet("handled_times", emptySet()) ?: emptySet()).forEach { line ->
                    val i = line.lastIndexOf("|=|")
                    if (i > 0) handledTimes[line.substring(0, i)] = line.substring(i + 3).toLongOrNull() ?: 0L
                }
            }
        }
        return handledTimes
    }

    fun saveHandledTime(key: String, value: Long) {
        val p = prefs ?: return
        handledTimes[key] = value
        // 只留最近 300 個對話，避免無限成長
        val trimmed = handledTimes.entries.sortedByDescending { it.value }.take(300)
        handledTimes.clear()
        trimmed.forEach { handledTimes[it.key] = it.value }
        runCatching {
            p.edit().putStringSet("handled_times", trimmed.map { it.key + "|=|" + it.value }.toSet()).apply()
        }
    }

    /**
     * 每個常用詞是誰傳的。
     *
     * ⚠️ 只記「前幾位發話者與次數」，不記訊息內容 —— 那個前提不能破。
     * ⚠️ 兩層上限是必要的：詞最多 400 個、每個詞最多 6 位發話者。
     *    不設上限的話這份資料會變成「詞數 × 聯絡人數」，比詞頻本身大一個量級。
     * ⚠️ 這份資料只能從現在開始累積 —— 過去的訊息早就沒留內容了，回不去。
     */
    private const val MAX_WORD_SENDER_WORDS = 400
    private const val MAX_SENDERS_PER_WORD = 6

    private val _wordSenders = MutableStateFlow<Map<String, Map<String, Int>>>(emptyMap())
    val wordSenders: StateFlow<Map<String, Map<String, Int>>> = _wordSenders

    private fun recordWordSenders(words: List<String>, senderName: String) {
        _wordSenders.update { cur ->
            val m = HashMap(cur)
            words.distinct().forEach { w ->
                val inner = HashMap(m[w] ?: emptyMap())
                inner[senderName] = (inner[senderName] ?: 0) + 1
                m[w] = if (inner.size > MAX_SENDERS_PER_WORD)
                    inner.entries.sortedByDescending { it.value }.take(MAX_SENDERS_PER_WORD)
                        .associate { it.key to it.value }
                else inner
            }
            if (m.size > MAX_WORD_SENDER_WORDS)
                m.entries.sortedByDescending { e -> e.value.values.sum() }
                    .take(MAX_WORD_SENDER_WORDS).associate { it.key to it.value }
            else m
        }
    }

    fun addWords(words: List<String>, senderName: String? = null) {
        if (words.isEmpty() || prefs == null) return
        // 發話者名字的碎片不是詞彙，先擋掉
        val nameFrags: Set<String> = senderName?.trim()?.takeIf { it.length in 2..24 }?.let { nm ->
            HashSet<String>().apply { for (n in 2..4) for (i in 0..nm.length - n) add(nm.substring(i, i + n)) }
        } ?: emptySet()
        val clean = words.filter { it !in nameFrags }
        if (clean.isEmpty()) return
        _wordFreq.update { cur ->
            val m = HashMap(cur)
            clean.forEach { m[it] = (m[it] ?: 0) + 1 }
            if (m.size > MAX_WORDS) m.entries.sortedByDescending { it.value }.take(MAX_WORDS).associate { it.key to it.value }
            else m
        }
        // 同一批詞也記進「今天」那一格，常用詞才有辦法跟著日期篩選走
        val today = epochDayOf(System.currentTimeMillis())
        _wordDays.update { cur ->
            val m = HashMap(cur)
            val day = HashMap(m[today] ?: emptyMap())
            clean.forEach { day[it] = (day[it] ?: 0) + 1 }
            m[today] = if (day.size > MAX_WORDS_PER_DAY)
                day.entries.sortedByDescending { it.value }.take(MAX_WORDS_PER_DAY)
                    .associate { it.key to it.value }
            else day
            // 太舊的整天丟掉。⚠️ 用 keys.filter 先收集再刪，
            //    直接在迭代中 remove 會 ConcurrentModificationException。
            val cutoff = today - WORD_DAYS_KEEP
            m.keys.filter { it < cutoff }.forEach { m.remove(it) }
            m
        }
        if (_wordDaysSince.value == 0 || today < _wordDaysSince.value) _wordDaysSince.value = today

        if (!senderName.isNullOrBlank()) recordWordSenders(clean, senderName)
        saveData()
    }

    val lastWordPurge = MutableStateFlow(0)

    /**
     * 把已經存進詞頻的系統通知殘渣刪掉，保留其他累積。
     *
     * 除了系統片語，**人名碎片也要清**。通知長「王小明傳送了一則貼圖」，
     * n-gram 會切出「王小」「小明」「王小明」——那是聯絡人名字，不是常用詞。
     * 名字沒辦法用規則認出來，但我們手上就有完整聯絡人清單，直接拿來比對最準。
     *
     * @return 刪掉幾個詞
     */
    /** 所有聯絡人名字的 2~4 字子字串，用來認出被切碎的人名 */
    private fun nameFragments(): HashSet<String> {
        val out = HashSet<String>()
        val names = (_interactions.value.map { _aliases.value[it.rawSenderName] ?: it.rawSenderName } +
            _aliases.value.keys + _aliases.value.values).toHashSet()
        names.forEach { raw ->
            val nm = raw.trim()
            if (nm.length in 2..24) {
                for (n in 2..4) for (i in 0..nm.length - n) out.add(nm.substring(i, i + n))
            }
        }
        return out
    }

    /**
     * 這次會被清掉哪些詞 —— 按出現次數由多到少。
     *
     * ⚠️ 一定要能先看再刪。這個動作一次會清掉幾百個詞而且無法復原，
     *    只丟一句「已清掉 N 個」使用者根本不知道自己失去了什麼。
     */
    fun previewJunkWords(): List<Pair<String, Int>> {
        val cur = _wordFreq.value
        if (cur.isEmpty()) return emptyList()
        val frags = nameFragments()
        return cur.filterKeys { isJunkWord(it) || it in frags }
            .toList().sortedByDescending { it.second }
    }

    /** 只清掉指定的詞。⚠️ 使用者一定要能挑，整批清掉是不可復原的。 */
    fun purgeWords(words: Set<String>): Int {
        if (words.isEmpty()) return 0
        val cur = _wordFreq.value
        val kept = cur.filterKeys { it !in words }
        val removed = cur.size - kept.size
        if (removed > 0) {
            _wordFreq.value = kept
            // ⚠️ 逐日那份也要清。只清累計表的話，選區間時被刪掉的詞會原地復活。
            purgeFromDays(words)
            saveData(immediate = true)
        }
        return removed
    }

    private fun purgeFromDays(words: Set<String>) {
        if (words.isEmpty()) return
        _wordDays.update { cur ->
            cur.mapValues { (_, m) -> m.filterKeys { it !in words } }.filterValues { it.isNotEmpty() }
        }
    }

    fun purgeJunkWords(): Int {
        val cur = _wordFreq.value
        if (cur.isEmpty()) return 0
        val frags = nameFragments()
        val kept = cur.filterKeys { !isJunkWord(it) && it !in frags }
        val removed = cur.size - kept.size
        if (removed > 0) {
            _wordFreq.value = kept
            purgeFromDays(cur.keys - kept.keys)
            saveData(immediate = true)
        }
        return removed
    }

    fun clearWordFreq() {
        _wordFreq.value = emptyMap()
        _wordSenders.value = emptyMap()
        _wordDays.value = emptyMap()
        _wordDaysSince.value = 0
        saveData(immediate = true)
    }

    // 任何破壞性操作前先存一份完整快照到 App 內部空間，
    // 存檔案而不是 SharedPreferences —— 快照可達十幾 MB，塞進 prefs 會讓主檔案膨脹一倍
    private const val UNDO_FILE = "RelateStats_Undo.txt"

    val undoAvailable = MutableStateFlow(false)
    val undoLabel = MutableStateFlow("")

    /**
     * ⚠️ 狀態必須「同步」擷取。呼叫端會在這個函式回傳後立刻修改資料，
     * 若把讀取也丟進背景協程，快照可能拍到已經刪除後的狀態，復原就失效了。
     * 因此這裡先抓住不可變的引用，序列化與寫檔才交給背景。
     */
    fun snapshotForUndo(label: String) {
        val ctx = appContext ?: return
        val snapRecords = _interactions.value
        val snapAliases = _aliases.value
        val snapCats = _categories.value
        val snapAvail = _availableCategories.value
        undoLabel.value = label
        undoAvailable.value = true
        ioScope.launch {
            runCatching {
                val payload = buildBackupString(snapRecords, snapAliases, snapCats, snapAvail)
                File(ctx.filesDir, UNDO_FILE).writeText(payload)
            }.onFailure { undoAvailable.value = false }
        }
    }

    /** 復原上一次破壞性操作 */
    fun undoLastDestructive(): Boolean {
        val ctx = appContext ?: return false
        return runCatching {
            val f = File(ctx.filesDir, UNDO_FILE)
            if (!f.exists()) return false
            val ok = importBackupString(f.readText())
            if (ok) { f.delete(); undoAvailable.value = false; undoLabel.value = "" }
            ok
        }.getOrDefault(false)
    }

    fun refreshUndoState() {
        val ctx = appContext ?: return
        undoAvailable.value = runCatching { File(ctx.filesDir, UNDO_FILE).exists() }.getOrDefault(false)
    }

    /** 依 id 刪除指定紀錄 */
    fun deleteRecordsByIds(ids: Set<String>): Int {
        if (ids.isEmpty()) return 0
        snapshotForUndo(L.t("刪除 ${ids.size} 筆紀錄", "Delete ${ids.size} records"))
        val before = _interactions.value.size
        _interactions.value = _interactions.value.filterNot { it.id in ids }
        saveData(immediate = true)
        return before - _interactions.value.size
    }

    /** 批次設定標籤，只寫一次檔 */
    fun updateCategories(names: Collection<String>, categoryId: String) {
        if (screenshotGuard()) return
        if (names.isEmpty()) return
        _categories.update { cur -> cur + names.associateWith { categoryId } }
        saveData(immediate = true)
    }

    /** 刪除指定聯絡人的所有紀錄，連同別名與標籤設定一起清掉。回傳刪除筆數 */
    /**
     * 改顯示名稱。
     * 作法是把所有指向舊名的別名（含舊名本身）改指向新名，
     * 互動紀錄不動 —— 紀錄存的是原始發話者名，歸戶一律走 aliases。
     */
    fun renameContact(oldName: String, newName: String) {
        if (screenshotGuard()) return
        val target = newName.trim()
        if (target.isEmpty() || target == oldName) return
        snapshotForUndo(L.t("修改顯示名稱", "Edit display name"))
        val raws = _interactions.value.map { it.rawSenderName }.distinct()
            .filter { (_aliases.value[it] ?: it) == oldName }
        val nextAliases = HashMap(_aliases.value)
        raws.forEach { nextAliases[it] = target }
        // 原本就指向舊名的別名也要一起搬過去
        _aliases.value.forEach { (k, v) -> if (v == oldName) nextAliases[k] = target }
        _aliases.value = nextAliases

        val cat = _categories.value[oldName]
        if (cat != null) {
            _categories.update { (it - oldName) + (target to cat) }
        }
        saveData(immediate = true)
    }

    fun deleteContactsWithTrash(names: Set<String>): Int {
        if (screenshotGuard()) return 0
        val doomed = _interactions.value.filter { (_aliases.value[it.rawSenderName] ?: it.rawSenderName) in names }
        moveToTrash(L.t("刪除聯絡人", "Deleted contacts"), doomed)
        return deleteContacts(names)
    }

    // ── 刪除過的對象 ────────────────────────────────────────
    // 刪掉之後對方又傳訊息，紀錄就會重建、聯絡人又冒出來，
    // 使用者得一直重刪。所以記住刪過誰、什麼時候刪的，
    // 之後偵測到又有新紀錄就主動問一次。
    private val _deletedNames = MutableStateFlow<Map<String, Long>>(emptyMap())
    val deletedNames: StateFlow<Map<String, Long>> = _deletedNames

    /** 永久忽略名單：通知服務直接不收，不會再產生任何紀錄 */
    // 洞察區塊的顯示順序與隱藏清單。只存 id，新版新增的區塊會自動接在後面。
    private val _sectionOrder = MutableStateFlow<List<String>>(emptyList())
    val sectionOrder: StateFlow<List<String>> = _sectionOrder
    private val _hiddenSections = MutableStateFlow<Set<String>>(emptySet())
    val hiddenSections: StateFlow<Set<String>> = _hiddenSections

    /**
     * %s 存的是**兩頁共用**的一份順序，所以要合併不能整個蓋掉。
     *    概況頁送進來的只有 ov_ 開頭那幾個；直接覆蓋的話，
     *    分析頁排好的順序會在使用者動概況頁時被清光。
     *    各頁讀取時本來就會用自己的 id 過濾，混在一起不影響顯示。
     */
    fun setSectionOrder(ids: List<String>) {
        _sectionOrder.value = ids + _sectionOrder.value.filter { it !in ids }
        saveData(immediate = true)
    }

    fun toggleSectionHidden(id: String) {
        _hiddenSections.update { if (id in it) it - id else it + id }
        saveData(immediate = true)
    }

    fun resetSections() {
        _sectionOrder.value = emptyList()
        _hiddenSections.value = emptySet()
        saveData(immediate = true)
    }

    /**
     * 「這些不是垃圾，別再問我」的名單。
     *
     * ⚠️ 沒有這個的話使用者會被卡死：規則判定某個名字是非真人，
     *    但它其實是真人（群組名撞到關鍵字就會發生）——
     *    使用者既不想標成系統通知、也不想刪，於是橫幅每次開 App 都跳出來。
     *    這是第三個出口：記住它是真人，不再列入提醒。
     */
    private val _junkIgnored = MutableStateFlow<Set<String>>(emptySet())
    val junkIgnored: StateFlow<Set<String>> = _junkIgnored

    fun ignoreJunk(names: Collection<String>) {
        if (screenshotGuard()) return
        if (names.isEmpty()) return
        _junkIgnored.update { it + names }
        prefs?.edit()?.putStringSet("junk_ignored", _junkIgnored.value)?.apply()
    }

    fun unignoreJunk(name: String) {
        if (screenshotGuard()) return
        _junkIgnored.update { it - name }
        prefs?.edit()?.putStringSet("junk_ignored", _junkIgnored.value)?.apply()
    }

    private val _blockedNames = MutableStateFlow<Set<String>>(emptySet())
    val blockedNames: StateFlow<Set<String>> = _blockedNames

    /** 半形與全形數字連成一段 */
    private val DIGIT_RUN = Regex("[0-9\uff10-\uff19]+")

    /**
     * 永不記錄名單的比對鍵。
     *
     * ⚠️ 以前是**整串字一模一樣**才算封鎖。所以封掉「收回讚 34」之後，
     *    下一則「收回讚 35」照樣被記進來 —— 同一個東西要封幾十次。
     * ⚠️ 解法：名字裡的數字一律當通配，數字以外的骨架必須完全相同。
     *    「笨・12:03」會連「笨・13:40」一起擋掉，但不會擋到「笨」。
     * ⚠️ 整串沒有一個文字（純數字、純符號）時**不做通配** ——
     *    電話號碼就是這種，封掉一支不能變成封掉所有號碼。
     */
    fun blockKey(name: String): String {
        val flat = name.trim().replace(Regex("\\s+"), " ").lowercase()
        if (flat.none { it.isLetter() }) return flat
        return DIGIT_RUN.replace(flat, "#")
    }

    /** 名單上要給使用者看的樣子：「收回讚 #」。沒有通配效果時回 null */
    fun blockPattern(name: String): String? {
        val flat = name.trim().replace(Regex("\\s+"), " ")
        if (!DIGIT_RUN.containsMatchIn(flat) || flat.none { it.isLetter() }) return null
        return DIGIT_RUN.replace(flat, "#")
    }

    // 比對鍵算過就快取。整組一起換（單一個 reference 的寫入是原子的），
    // 通知服務與 UI 兩條執行緒讀到的永遠是配對正確的一組。
    @Volatile
    private var blockKeyCache: Pair<Set<String>, Set<String>> = emptySet<String>() to emptySet()

    private fun blockKeySet(): Set<String> {
        val src = _blockedNames.value
        val cached = blockKeyCache
        if (cached.first === src) return cached.second
        val built = src.mapTo(HashSet<String>()) { blockKey(it) }
        blockKeyCache = src to built
        return built
    }

    fun isBlocked(name: String): Boolean {
        if (_blockedNames.value.isEmpty()) return false
        val k = blockKey(name)
        return k.isNotEmpty() && k in blockKeySet()
    }

    /**
     * 跟這些名字「同一種」的現有對象（只差數字的那些）。
     * 封鎖前先算出來攤在確認框上，使用者才知道這一按會掃掉幾個。
     */
    fun sameKindNames(seeds: Collection<String>): List<String> {
        if (seeds.isEmpty()) return emptyList()
        val keys = seeds.mapTo(HashSet<String>()) { blockKey(it) }
        val seen = HashSet<String>(seeds)
        val out = ArrayList<String>()
        _interactions.value.forEach { r ->
            val nm = _aliases.value[r.rawSenderName] ?: r.rawSenderName
            if (nm in seen) return@forEach
            if (blockKey(nm) in keys) { seen.add(nm); out.add(nm) }
        }
        return out.sorted()
    }

    fun blockName(name: String) {
        if (screenshotGuard()) return
        _blockedNames.update { it + name }
        _deletedNames.update { it - name }
        saveData(immediate = true)
    }

    /** 使用者說「這個人要留著」：從刪除名單移除，之後不再詢問 */
    fun forgetDeleted(name: String) {
        if (screenshotGuard()) return
        _deletedNames.update { it - name }
        _blockedNames.update { it - name }
        saveData(immediate = true)
    }

    fun unblockName(name: String) {
        if (screenshotGuard()) return
        _blockedNames.update { it - name }
        saveData(immediate = true)
    }

    /** 刪除過、而且刪除之後又有新紀錄的對象 */
    fun resurrectedNames(): List<Pair<String, Int>> {
        val del = _deletedNames.value
        if (del.isEmpty()) return emptyList()
        val counts = HashMap<String, Int>()
        _interactions.value.forEach { r ->
            val nm = _aliases.value[r.rawSenderName] ?: r.rawSenderName
            val since = del[nm] ?: return@forEach
            if (r.timestamp > since) counts[nm] = (counts[nm] ?: 0) + 1
        }
        return counts.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    fun deleteContacts(names: Set<String>): Int {
        if (screenshotGuard()) return 0
        if (names.isEmpty()) return 0
        snapshotForUndo(L.t("刪除 ${names.size} 位聯絡人", "Delete ${names.size} contacts"))
        val now = System.currentTimeMillis()
        _deletedNames.update { m -> m + names.associateWith { now } }
        val before = _interactions.value.size
        _interactions.value = _interactions.value.filterNot {
            (_aliases.value[it.rawSenderName] ?: it.rawSenderName) in names
        }
        _aliases.update { m -> m.filterNot { (k, v) -> k in names || v in names } }
        _categories.update { m -> m.filterNot { (k, _) -> k in names } }
        saveData(immediate = true)
        return before - _interactions.value.size
    }

    /** 目前被判定為垃圾的聯絡人（非真人通知，或已被歸到系統通知） */
    /**
     * 還沒處理的非真人來源。
     *
     * ⚠️ 條件是「是非真人」**而且**「還沒被標成系統通知」。
     *    舊版寫成 `isNonPersonContact(it) || categories[it] == SYSTEM`：
     *    用 or 又把「已標為系統通知」的算進來，等於標記完數字一個都不會少，
     *    橫幅永遠關不掉 —— 使用者按了「標為系統通知」看起來完全沒反應。
     *    定義跟 previewRetagTargets 保持一致。
     */
    fun listJunkContacts(): List<String> =
        _interactions.value.map { _aliases.value[it.rawSenderName] ?: it.rawSenderName }
            .distinct()
            .filter {
                isNonPersonContact(it) &&
                    _categories.value[it] != ContactCategory.SYSTEM.id &&
                    it !in _junkIgnored.value
            }

    /** 預覽「整理系統通知」會影響哪些聯絡人（尚未歸類的） */
    fun previewRetagTargets(): List<String> =
        _interactions.value.map { _aliases.value[it.rawSenderName] ?: it.rawSenderName }.distinct()
            .filter { isNonPersonContact(it) && _categories.value[it] != ContactCategory.SYSTEM.id }

    /** 把現有聯絡人裡的非真人通知重新歸到「系統通知」，回傳筆數 */
    fun retagSystemContacts(): Int {
        val names = _interactions.value.map { _aliases.value[it.rawSenderName] ?: it.rawSenderName }.distinct()
        var n = 0
        val updates = HashMap<String, String>()
        names.forEach { name ->
            if (isNonPersonContact(name) && _categories.value[name] != ContactCategory.SYSTEM.id) {
                updates[name] = ContactCategory.SYSTEM.id
                n++
            }
        }
        if (n > 0) {
            _categories.update { it + updates }
            saveData(immediate = true)
        }
        return n
    }

    /**
     * 找出可能是同一個人的名稱群組。
     * 先比對「去掉 emoji/標點/空白」後完全相同的，再比對一方包含另一方的。
     */
    fun findSimilarGroups(names: List<String>): List<List<String>> {
        val valid = names.filter { it.isNotBlank() && !isNonPersonContact(it) }.distinct()
        val byNorm = LinkedHashMap<String, MutableList<String>>()
        valid.forEach { n ->
            val k = normalizeContactName(n)
            if (k.length >= 2) byNorm.getOrPut(k) { ArrayList() }.add(n)
        }
        val used = HashSet<String>()
        val groups = ArrayList<List<String>>()

        byNorm.values.forEach { list ->
            if (list.size > 1) {
                groups.add(list.toList())
                used.addAll(list)
            }
        }

        val remaining = byNorm.entries.filter { it.value.size == 1 && it.value[0] !in used }
        for (i in remaining.indices) {
            val (ka, la) = remaining[i]
            if (la[0] in used) continue
            val bucket = ArrayList<String>()
            for (j in i + 1 until remaining.size) {
                val (kb, lb) = remaining[j]
                if (lb[0] in used) continue
                val shortK = if (ka.length <= kb.length) ka else kb
                val longK = if (ka.length <= kb.length) kb else ka
                if (shortK.length >= 3 && longK.contains(shortK)) bucket.add(lb[0])
            }
            if (bucket.isNotEmpty()) {
                bucket.add(0, la[0])
                groups.add(bucket.toList())
                used.addAll(bucket)
            }
        }
        return groups
    }

    fun updateCategory(unifiedName: String, categoryId: String) { if (screenshotGuard()) return; _categories.update { it + (unifiedName to categoryId) }; saveData(immediate = true) }
    /**
     * 帳號合併。
     * 目標解析到最終節點，並把原本指向來源的別名一起改指，支援鏈式合併。
     */
    /**
     * 批次合併：把 others 全部併進 keep。
     *
     * ⚠️ 不要在迴圈裡呼叫 setAlias() —— 它每次都 saveData(immediate)，
     *    45 個人就是 45 次全量寫檔，畫面會整個卡住。
     *    這裡一次算完再寫一次。
     * ⚠️ 先拍快照：一次併掉幾十個人，按錯的代價很大。
     *    設定頁的「復原」吃的就是這份快照。
     *    個別綁錯也可以在「帳號與名稱」取消綁定，紀錄跟著走不會遺失。
     */
    fun mergeInto(rawNames: List<String>, unifiedName: String) {
        if (screenshotGuard()) return
        val keep = unifiedName.trim()
        if (keep.isBlank()) return
        val others = rawNames.map { it.trim() }.filter { it.isNotBlank() && it != keep }.distinct()
        if (others.isEmpty()) return
        snapshotForUndo(L.t("批次合併 ${others.size} 個聯絡人", "Merged ${others.size} contacts"))
        _aliases.update { current ->
            val target = resolveAlias(keep, current)
            val next = HashMap(current)
            others.forEach { raw ->
                // 併進來的那個就是最終歸戶對象時會形成循環，跳過
                if (raw == target) return@forEach
                next[raw] = target
                // 原本指向 raw 的，一起改指向 target，否則會斷成兩層
                current.forEach { (k, v) -> if (v == raw) next[k] = target }
            }
            next
        }
        saveData(immediate = true)
    }

    fun setAlias(rawName: String, unifiedName: String) {
        if (screenshotGuard()) return
        if (rawName == unifiedName || rawName.isBlank() || unifiedName.isBlank()) return
        _aliases.update { current ->
            val target = resolveAlias(unifiedName, current)
            if (target == rawName) return@update current  // 會形成循環，放棄
            val next = HashMap(current)
            next[rawName] = target
            current.forEach { (k, v) -> if (v == rawName) next[k] = target }
            next
        }
        saveData(immediate = true)
    }

    /**
     * 取消綁定：把某個原始帳號從合併裡拆出來，變回獨立的聯絡人，它的紀錄跟著它走。
     * ⚠️ 只刪別名，不動紀錄 —— 綁錯了要能無損拆回來。
     */
    fun unmergeAccount(rawName: String) {
        if (screenshotGuard()) return
        if (!_aliases.value.containsKey(rawName)) return
        snapshotForUndo(L.t("取消綁定帳號", "Unlink account"))
        _aliases.update { it - rawName }
        saveData(immediate = true)
    }

    private fun resolveAlias(name: String, map: Map<String, String>): String {
        var cur = name
        var guard = 0
        while (guard++ < 10) {
            val next = map[cur] ?: return cur
            if (next == cur) return cur
            cur = next
        }
        return cur
    }
    fun addCustomCategory(cat: ContactCategory) { _availableCategories.update { it + cat }; saveData(immediate = true) }

    /** 改名並換色；id 不變，已分類的聯絡人不受影響 */
    fun updateCategoryMeta(id: String, label: String, colorInt: Int, bgColorInt: Int) {
        val name = label.trim()
        if (name.isEmpty()) return
        _availableCategories.update { list ->
            list.map { if (it.id == id) it.copy(label = name, colorInt = colorInt, bgColorInt = bgColorInt) else it }
        }
        saveData(immediate = true)
    }

    /** 刪除標籤，原本屬於它的聯絡人退回「未分類」。OTHER / SYSTEM 不可刪 */
    fun deleteCategory(id: String): Boolean {
        if (id in ContactCategory.PROTECTED_IDS) return false
        if (_availableCategories.value.none { it.id == id }) return false
        _availableCategories.update { list -> list.filterNot { it.id == id } }
        _categories.update { m -> m.mapValues { (_, v) -> if (v == id) ContactCategory.OTHER.id else v } }
        saveData(immediate = true)
        return true
    }

    /** 調整順序（delta = -1 上移、+1 下移） */
    fun moveCategory(id: String, delta: Int) {
        _availableCategories.update { list ->
            val i = list.indexOfFirst { it.id == id }
            val j = i + delta
            if (i < 0 || j !in list.indices) list
            else list.toMutableList().apply { add(j, removeAt(i)) }
        }
        saveData(immediate = true)
    }

    fun clearInteractions(scope: String) {
        snapshotForUndo(when (scope) { "TODAY" -> L.t("清除今日資料", "Erase today's data"); "WEEK" -> L.t("清除本週資料", "Erase this week's data"); else -> L.t("清除所有資料", "Erase all data") })
        val now = System.currentTimeMillis()
        val newRecords = when (scope) {
            "TODAY" -> {
                val startOfToday = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                _interactions.value.filter { it.timestamp < startOfToday }
            }
            "WEEK" -> {
                val startOfWeek = getStartOfWeekTimestamp(now, weekStartDay.value)
                _interactions.value.filter { it.timestamp < startOfWeek }
            }
            else -> emptyList()
        }
        _interactions.value = newRecords
        if (scope == "ALL") {
            _aliases.value = emptyMap()
            _categories.value = emptyMap()
            _availableCategories.value = ContactCategory.seedCategories
        }
        saveData(immediate = true)
    }

    /**
     * 依「範圍 + 要保留的對象」清除紀錄。
     * 使用者常常只想清掉某幾個對象在某段時間的資料，全刪太粗暴。
     * @param keep 這些歸戶名稱的紀錄不動
     * @return 實際刪掉幾筆
     */
    fun clearInteractionsInRange(start: Long, end: Long, keep: Set<String>): Int {
        snapshotForUndo(L.t("清除區間資料", "Erase data in range"))
        val before = _interactions.value.size
        val doomed = _interactions.value.filter { r ->
            val nm = _aliases.value[r.rawSenderName] ?: r.rawSenderName
            r.timestamp in start..end && nm !in keep
        }
        moveToTrash(L.t("清除區間", "Erased range"), doomed)
        _interactions.update { list ->
            list.filterNot { r ->
                val nm = _aliases.value[r.rawSenderName] ?: r.rawSenderName
                r.timestamp in start..end && nm !in keep
            }
        }
        val removed = before - _interactions.value.size
        if (removed > 0) saveData(immediate = true)
        return removed
    }

    /** 預覽某個區間內、每位對象各有幾筆紀錄 */
    fun previewRange(start: Long, end: Long): List<Pair<String, Int>> =
        _interactions.value.filter { it.timestamp in start..end }
            .groupingBy { _aliases.value[it.rawSenderName] ?: it.rawSenderName }
            .eachCount().entries.sortedByDescending { it.value }.map { it.key to it.value }

    fun clearInteractionsByDate(timestamp: Long) {
        snapshotForUndo(L.t("清除指定日期資料", "Erase data for chosen dates"))
        val targetCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val targetYear = targetCal.get(Calendar.YEAR)
        val targetDay = targetCal.get(Calendar.DAY_OF_YEAR)

        _interactions.update { list ->
            list.filterNot { record ->
                val rCal = Calendar.getInstance().apply { timeInMillis = record.timestamp }
                rCal.get(Calendar.YEAR) == targetYear && rCal.get(Calendar.DAY_OF_YEAR) == targetDay
            }
        }
        saveData(immediate = true)
    }

    /**
     * 異常紀錄判定。
     * 停留時間超過上限者為舊版計時錯誤的產物，無法還原只能剔除。
     * 訊息紀錄的 durationSeconds 是 0，不會被誤刪。
     */
    private fun isAbnormal(r: InteractionRecord): Boolean =
        r.durationSeconds < 0 || r.durationSeconds > MAX_STAY_SECONDS || r.timestamp <= 0L

    fun countAbnormalRecords(): Int = _interactions.value.count { isAbnormal(it) }

    fun removeAbnormalRecords(): Int {
        snapshotForUndo(L.t("清理異常紀錄", "Clean up bad records"))
        val before = _interactions.value.size
        _interactions.value = _interactions.value.filterNot { isAbnormal(it) }
        val removed = before - _interactions.value.size
        if (removed > 0) saveData(immediate = true)
        return removed
    }

    /** 升級後自動執行一次；清理前會先把原始資料另存一份到 App 內部空間 */
    private fun runOneTimeCleanupIfNeeded(context: Context) {
        val p = prefs ?: return
        if (p.getBoolean("cleanup_v2_done", false)) return
        val bad = countAbnormalRecords()
        if (bad > 0) {
            runCatching {
                File(context.filesDir, "RelateStats_PreCleanup_${System.currentTimeMillis()}.txt")
                    .writeText(exportBackupString())
            }
            removeAbnormalRecords()
        }
        retagSystemContacts()
        lastCleanupRemoved.value = bad
        p.edit().putBoolean("cleanup_v2_done", true).apply()
    }

    /**
     * 產生備份檔並交給系統分享選單。
     * 走 Share Intent，不需 Drive API/OAuth。
     * 用 FileProvider 傳檔：備份可達十幾 MB，塞 EXTRA_TEXT 會超過 Binder 上限。
     */
    fun buildShareBackupIntent(context: Context): Intent? = runCatching {
        val dir = File(context.cacheDir, "backups").apply { mkdirs() }
        dir.listFiles()?.forEach { runCatching { it.delete() } }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        val file = File(dir, "RelateStats_Backup_$stamp.txt")
        file.writeText(exportBackupString())
        val uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, L.t("RelateStats 備份 $stamp", "RelateStats backup $stamp"))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }.getOrNull()

    fun performAutoBackupIfNeeded(context: Context) {
        if (!autoBackupEnabled.value) return
        val now = System.currentTimeMillis()
        if (now - lastAutoBackupTime.value > 86400000L) {
            forceAutoBackup(context)
        }
    }

    fun forceAutoBackup(context: Context) {
        try {
            val backupStr = exportBackupString()
            val file = File(context.filesDir, "RelateStats_AutoBackup.txt")
            file.writeText(backupStr)

            val now = System.currentTimeMillis()
            lastAutoBackupTime.value = now
            prefs?.edit()?.putLong("last_auto_backup_time", now)?.apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun restoreAutoBackup(context: Context): Boolean {
        try {
            val file = File(context.filesDir, "RelateStats_AutoBackup.txt")
            if (!file.exists()) return false
            val backupStr = file.readText()
            return importBackupString(backupStr)
        } catch (e: Exception) {
            return false
        }
    }

    // ── 雲端備份 ──────────────────────────────────────────
    /**
     * 綁定 Google 雲端硬碟備份。
     *
     * ⚠️ 刻意不走「Google 登入＋Drive API」：那要加 INTERNET 權限、串 OAuth，
     *    「App 沒有網路權限、資料傳不出去」這個最重要的隱私保證就沒了，
     *    上架的資料安全性表單也會多出一堆要申報的項目。
     *    改用系統檔案選擇器（SAF）：使用者在選擇器裡挑「雲端硬碟」建立一個檔案，
     *    App 拿到那個檔案的長期寫入權限，之後每晚覆寫它，上傳由雲端硬碟 App 自己處理。
     * ⚠️ 雲端硬碟的上傳是非同步的，手機離線時會等連上網才傳。
     */
    val cloudBackupUri = MutableStateFlow<String?>(null)
    val cloudBackupLast = MutableStateFlow(0L)
    /** 自動備份週期（天）。0 = 不自動，只在按「立即備份」時更新 */
    val cloudBackupInterval = MutableStateFlow(1)
    /** 給人看的位置，例如「Google 雲端硬碟 › RelateStats_雲端備份.txt」 */
    val cloudBackupLocation = MutableStateFlow<String?>(null)
    /**
     * 備份存在哪個 Google 帳號。
     * ⚠️ 雲端硬碟的檔案網址裡只有「第幾個帳號」的編號，沒有 email，
     *    而列出帳號的 API 一般 App 沒有權限呼叫 —— 能從檔案資訊裡找到 email 就自動填，
     *    找不到就讓使用者自己標註。手機上登入好幾個 Google 帳號時，這是唯一分得清楚的辦法。
     */
    val cloudBackupAccount = MutableStateFlow<String?>(null)

    fun setCloudBackupAccount(account: String?) {
        val v = account?.trim()?.takeIf { it.isNotBlank() }
        cloudBackupAccount.value = v
        prefs?.edit()?.apply { if (v == null) remove("cloud_backup_account") else putString("cloud_backup_account", v) }?.apply()
    }

    /** 連續幾次沒寫成功。成功一次就歸零 */
    val cloudBackupFails = MutableStateFlow(0)
    /** 這一串失敗從什麼時候開始 */
    private var cloudBackupFailSince = 0L
    /** 最近一次失敗的原因：1 找不到檔案、2 沒有權限、3 其他 */
    @Volatile
    var cloudBackupFailKind = 0
        private set

    private fun noteCloudBackup(ok: Boolean) {
        if (ok) { cloudBackupFails.value = 0; cloudBackupFailSince = 0L; cloudBackupFailKind = 0 }
        else {
            if (cloudBackupFails.value == 0) cloudBackupFailSince = System.currentTimeMillis()
            cloudBackupFails.value += 1
        }
        prefs?.edit()?.putInt("cloud_backup_fails", cloudBackupFails.value)?.putLong("cloud_backup_fail_since", cloudBackupFailSince)
            ?.apply { if (ok) remove("cloud_backup_fail_notified") }?.apply()
    }

    /**
     * 備份從哪一天開始沒有成功；正常的話回 null。
     * ⚠️ 除了「最近一次寫入失敗」，太久沒有成功也算：鬧鐘沒響、或舊版沒記下失敗的人也要看得到。
     *    以前寫入失敗時什麼都不顯示，有使用者將近四週沒備份到都不知道。
     */
    fun cloudBackupProblemSince(now: Long = System.currentTimeMillis()): Long? {
        if (cloudBackupUri.value == null) return null
        val days = cloudBackupInterval.value
        val due = if (days > 0 && cloudBackupLast.value > 0) cloudBackupLast.value + days * 86_400_000L else Long.MAX_VALUE
        val failing = cloudBackupFails.value > 0
        if (!failing && (due == Long.MAX_VALUE || now < due + 2 * 86_400_000L)) return null
        return minOf(due, if (failing && cloudBackupFailSince > 0) cloudBackupFailSince else now)
    }

    /** 要不要發「雲端備份停了」：連續兩次失敗才發，之後最多每週一次。會順便記下這次的時間 */
    fun takeCloudBackupAlert(now: Long = System.currentTimeMillis()): Boolean {
        if (cloudBackupUri.value == null || cloudBackupInterval.value <= 0 || cloudBackupFails.value < 2) return false
        val p = prefs ?: return false
        // 容許 3 小時誤差，理由同 cloudBackupIfDue
        if (now - p.getLong("cloud_backup_fail_notified", 0L) < 7 * 86_400_000L - 3 * 3_600_000L) return false
        p.edit().putLong("cloud_backup_fail_notified", now).apply()
        return true
    }

    /** 點了「雲端備份停了」的通知，要直接打開備份頁 */
    val pendingBackup = MutableStateFlow(false)

    private fun loadCloudBackupState() {
        val p = prefs ?: return
        cloudBackupFails.value = p.getInt("cloud_backup_fails", 0)
        cloudBackupFailSince = p.getLong("cloud_backup_fail_since", 0L)
        cloudBackupUri.value = p.getString("cloud_backup_uri", null)
        cloudBackupLast.value = p.getLong("cloud_backup_last", 0L)
        cloudBackupInterval.value = p.getInt("cloud_backup_interval", 1)
        cloudBackupLocation.value = p.getString("cloud_backup_label", null)
        cloudBackupAccount.value = p.getString("cloud_backup_account", null)
    }

    fun setCloudBackupInterval(days: Int) {
        cloudBackupInterval.value = days
        prefs?.edit()?.putInt("cloud_backup_interval", days)?.apply()
    }

    /**
     * 每晚鬧鐘呼叫：距離上次備份滿週期才寫。
     * ⚠️ 容許 3 小時誤差 —— 鬧鐘給了一小時的窗，每天觸發時間不固定，
     *    嚴格比「滿 24 小時」會常常差幾分鐘沒到，變成隔一天才備份。
     */
    fun cloudBackupIfDue(context: Context): Boolean {
        val days = cloudBackupInterval.value
        if (cloudBackupUri.value == null || days <= 0) return false
        if (System.currentTimeMillis() - cloudBackupLast.value < days * 86_400_000L - 3 * 3_600_000L) return false
        return writeCloudBackup(context)
    }

    /**
     * 把 SAF 的 content:// 網址翻成人看得懂的位置。
     * ⚠️ SAF 拿不到資料夾路徑，只拿得到「哪個提供者」＋「檔名」，所以只顯示這兩段。
     * ⚠️ 綁定當下算好存進偏好設定，不要每次開設定頁都去查 —— 查雲端硬碟可能要等網路。
     */
    /** 盡量從檔案資訊或網址裡找出 email；找不到回 null */
    private fun findAccountEmail(ctx: Context, uri: Uri): String? {
        val re = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
        re.find(Uri.decode(uri.toString()))?.let { return it.value }
        return runCatching {
            ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
                if (!c.moveToFirst()) null
                else (0 until c.columnCount).firstNotNullOfOrNull { i ->
                    runCatching { c.getString(i) }.getOrNull()?.let { v -> re.find(v)?.value }
                }
            }
        }.getOrNull()
    }

    private fun describeCloudLocation(ctx: Context, uri: Uri): String {
        val auth = uri.authority.orEmpty()
        val app = when {
            auth.startsWith("com.google.android.apps.docs") -> L.t("Google 雲端硬碟", "Google Drive")
            auth == "com.android.externalstorage.documents" -> L.t("手機儲存空間", "Phone storage")
            auth == "com.android.providers.downloads.documents" -> L.t("手機「下載」資料夾", "The phone's Downloads folder")
            auth == "com.android.providers.media.documents" -> L.t("手機媒體資料夾", "Phone media folder")
            else -> runCatching {
                ctx.packageManager.resolveContentProvider(auth, 0)?.loadLabel(ctx.packageManager)?.toString()
            }.getOrNull()
        }
        val name = runCatching {
            ctx.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
        }.getOrNull()
        return listOfNotNull(app?.takeIf { it.isNotBlank() }, name?.takeIf { it.isNotBlank() })
            .joinToString(" › ").ifEmpty { L.t("已選擇的位置", "Selected location") }
    }

    private val uriRw = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION

    /** @return 0 成功且之後會自動更新；1 這次寫入成功，但該位置不給長期權限（無法自動）；-1 寫入失敗 */
    fun bindCloudBackup(context: Context, uri: Uri): Int {
        val ctx = context.applicationContext
        val persisted = runCatching { ctx.contentResolver.takePersistableUriPermission(uri, uriRw) }.isSuccess
        if (!writeBackupTo(ctx, uri)) return -1
        if (!persisted) return 1
        // 換位置時放掉舊檔案的權限 —— 系統對每個 App 能保留的長期權限數量有上限
        cloudBackupUri.value?.takeIf { it != uri.toString() }?.let { old ->
            runCatching { ctx.contentResolver.releasePersistableUriPermission(Uri.parse(old), uriRw) }
        }
        val label = describeCloudLocation(ctx, uri)
        val account = findAccountEmail(ctx, uri)
        cloudBackupUri.value = uri.toString()
        cloudBackupLocation.value = label
        // 換了位置，舊的帳號標註就不一定對了
        cloudBackupAccount.value = account
        prefs?.edit()?.putString("cloud_backup_uri", uri.toString())?.putString("cloud_backup_label", label)
            ?.apply { if (account == null) remove("cloud_backup_account") else putString("cloud_backup_account", account) }
            ?.apply()
        noteCloudBackup(true)
        return 0
    }

    fun unbindCloudBackup(context: Context) {
        cloudBackupUri.value?.let { old ->
            runCatching { context.applicationContext.contentResolver.releasePersistableUriPermission(Uri.parse(old), uriRw) }
        }
        cloudBackupUri.value = null
        cloudBackupLocation.value = null
        cloudBackupAccount.value = null
        prefs?.edit()?.remove("cloud_backup_uri")?.remove("cloud_backup_label")?.remove("cloud_backup_account")?.apply()
        noteCloudBackup(true)
    }

    /** 覆寫已綁定的雲端備份檔。沒綁定或寫入失敗（檔案被移動、刪除）回 false。 */
    fun writeCloudBackup(context: Context): Boolean {
        val u = cloudBackupUri.value ?: return false
        val ctx = context.applicationContext
        val uri = Uri.parse(u)
        val ok = writeBackupTo(ctx, uri)
        if (!ok) {
            // 系統裡已經沒有這個檔案的長期寫入權限 → 一定是權限問題，不用猜
            val allowed = runCatching {
                ctx.contentResolver.persistedUriPermissions.any { it.uri == uri && it.isWritePermission }
            }.getOrDefault(true)
            if (!allowed) cloudBackupFailKind = 2
        }
        noteCloudBackup(ok)
        return ok
    }

    /** 這次備份為什麼沒成功，給人看的 */
    fun cloudBackupFailText(): String = when (cloudBackupFailKind) {
        1 -> L.t("找不到備份檔，可能被刪除或移走了。請按「更換位置」重新選一次。", "The backup file can't be found. It may have been deleted or moved. Tap Change location to choose it again.")
        2 -> L.t("沒有權限寫入備份檔。請按「更換位置」重新選一次。", "RelateStats no longer has permission to write to the backup file. Tap Change location to choose it again.")
        else -> L.t("這次沒有備份成功。請確認雲端硬碟 App 能正常打開，再試一次。", "This backup didn't go through. Check that the Drive app opens normally, then try again.")
    }

    private fun writeBackupTo(ctx: Context, uri: Uri): Boolean {
        cloudBackupFailKind = 3
        val payload = runCatching { exportBackupString().toByteArray() }.getOrNull() ?: return false
        // ⚠️ 先用 "wt"（先清空再寫）。部分文件提供者不認 "wt"，才退回 "w"。
        //    "w" 在某些提供者不會截斷，新檔比舊檔短時尾巴會殘留舊內容，所以只當備援。
        val ok = listOf("wt", "w").any { mode ->
            runCatching {
                ctx.contentResolver.openOutputStream(uri, mode)?.use { it.write(payload); it.flush() } != null
            }.onFailure { e ->
                cloudBackupFailKind = when (e) { is java.io.FileNotFoundException -> 1; is SecurityException -> 2; else -> 3 }
            }.getOrDefault(false)
        }
        if (ok) {
            cloudBackupFailKind = 0
            val now = System.currentTimeMillis()
            cloudBackupLast.value = now
            prefs?.edit()?.putLong("cloud_backup_last", now)?.apply()
        }
        return ok
    }

    fun exportBackupString(): String = buildBackupString(
        _interactions.value, _aliases.value, _categories.value, _availableCategories.value
    )

    /**
     * ⚠️ 這裡以前有一條「密碼」分支，做的是**重複金鑰 XOR**（維吉尼亞）。
     *    那不是加密：檔頭固定 "V12"、分隔符 |#| 與 ; 整份重複出現，
     *    已知明文攻擊幾秒就能把金鑰還原。而且密碼是明文存在
     *    同一個 SharedPreferences 的 auto_backup_pwd 裡 ——
     *    鎖跟鑰匙放同一個抽屜。
     * ⚠️ 現在是純 Base64，**沒有加密**。這樣是誠實的：
     *    備份檔會被分享到雲端硬碟／Keep／Gmail，使用者應該知道
     *    那個檔案本身沒有保護，而不是以為有。
     *    真要加密就用 AES-GCM ＋ PBKDF2／Argon2 導出金鑰，不要自己接 XOR。
     */
    private fun buildBackupString(
        recordList: List<InteractionRecord>,
        aliasMap: Map<String, String>,
        catMap: Map<String, String>,
        availCats: List<ContactCategory>
    ): String {
        val records = recordList.joinToString(";") { it.toCsvString() }
        val aliases = aliasMap.map { "${it.key}|=|${it.value}" }.joinToString(";")
        val categories = catMap.map { "${it.key}|=|${it.value}" }.joinToString(";")
        val customCats = availCats.joinToString(";") { it.toCsvString() }
        // V12：區段改用 \u001D 分隔（見 splitBackupSections）
        val combined = listOf("V12", records, aliases, categories, customCats).joinToString(BACKUP_SECTION_SEP)
        return Base64.encodeToString(combined.toByteArray(), Base64.NO_WRAP)
    }

    private const val BACKUP_SECTION_SEP = "\u001D"
    /** 上次還原時，保留下來的「這支手機上的新紀錄」筆數（給還原完成的提示用） */
    @Volatile var lastRestoreKept = 0

    /**
     * 把備份字串切成 [版本, 紀錄, 別名, 標籤對照, 自訂標籤]。
     *
     * ⚠️ V11 用「||」切區段，但 v3.30 起每筆紀錄結尾是「…|#||#|0」
     *    （空的 subSender 夾在兩個欄位分隔中間），紀錄本身就含「||」——
     *    直接 split("||") 會把第一筆之後全部切爛，還原後只剩一筆。
     *    做法：先把所有欄位分隔符換成佔位字元，剩下的「||」才是真正的區段分隔，切完再換回來。
     *    這樣 v3.30～v3.37 產生的 V11 備份檔也能完整還原。
     * ⚠️ V12 起改用 \u001D（群組分隔字元），任何聯絡人名稱或訊息都不會出現。
     */
    private fun splitBackupSections(s: String): List<String> {
        if (s.startsWith("V12")) return s.split(BACKUP_SECTION_SEP)
        val guarded = s.replace("|#|", "\u0001").replace("|=|", "\u0002").replace("|cat|", "\u0003")
        return guarded.split("||").map {
            it.replace("\u0001", "|#|").replace("\u0002", "|=|").replace("\u0003", "|cat|")
        }
    }

    fun importBackupString(backupStr: String): Boolean {
        try {
            val decodedStr = String(Base64.decode(backupStr, Base64.NO_WRAP))
            val parts = splitBackupSections(decodedStr)
            // 欄位數不足代表備份檔損毀
            if (parts.size < 5 || !parts[0].startsWith("V")) return false
            val newRecords = parts[1].split(";").filter { it.isNotBlank() }
                .mapNotNull { InteractionRecord.fromCsvString(it) }.sortedBy { it.timestamp }
            val newAliases = parsePairs(parts[2].split(";").filter { it.isNotBlank() }.toSet())
            val newCategories = parsePairs(parts[3].split(";").filter { it.isNotBlank() }.toSet())
            val newCustomCats = parts[4].split(";").filter { it.isNotBlank() }.mapNotNull { ContactCategory.fromCsvString(it) }
            if (newRecords.isEmpty() && newAliases.isEmpty() && newCategories.isEmpty()) return false
            // ⚠️ 合併，不是整份取代：這支手機在備份之後又記到的新紀錄要留著。
            //    同一筆可能兩邊都有（備份前就在這支手機上），用 id 加內容指紋去重。
            fun fp(r: InteractionRecord) = r.rawSenderName + "|" + r.appName + "|" + r.timestamp + "|" +
                r.wordCount + "|" + r.durationSeconds + "|" + r.isCall + "|" + r.isMissedCall
            val ids = newRecords.mapTo(HashSet()) { it.id }
            val fps = newRecords.mapTo(HashSet()) { fp(it) }
            val kept = _interactions.value.filter { it.id !in ids && fp(it) !in fps }
            lastRestoreKept = kept.size
            val merged = (newRecords + kept).sortedBy { it.timestamp }
            _interactions.value = if (merged.size > MAX_RECORDS) merged.takeLast(MAX_RECORDS) else merged
            // 別名、標籤：兩邊都留，同一個名字以備份為準
            _aliases.value = _aliases.value + newAliases
            _categories.value = _categories.value + newCategories
            val cats = _availableCategories.value.filter { c -> newCustomCats.none { it.id == c.id } } + newCustomCats
            _availableCategories.value = ContactCategory.ensureEssential(
                // 舊備份只含自訂標籤（沒有 OTHER），要補回種子清單
                if (cats.none { it.id == ContactCategory.OTHER.id }) ContactCategory.seedCategories + cats else cats
            )
            saveData(immediate = true)
            return true
        } catch (_: Exception) { return false }
    }
}

/// ==========================================
// 4. 核心服務
// ==========================================
/**
 * 每晚回顧＋服務異常提醒。
 *
 * ⚠️ 用 AlarmManager 而不是 WorkManager：這個 App 沒有其他背景工作，
 *    為了一天一次的鬧鐘多拉一個函式庫不划算。
 * ⚠️ 必須用 setExactAndAllowWhileIdle 之外的方式（setWindow），
 *    因為精確鬧鐘在 Android 12+ 要另外的權限，而回顧通知本來就不需要分秒不差。
 * ⚠️ 時間由使用者在「設定 → 偏好 → 每晚回顧通知」決定（預設 21:00），
 *    改時間會立刻重排鬧鐘。
 * ⚠️ 每次觸發後要自己排下一次 —— setWindow 是一次性的。
 */
object DailyRecap {
    const val CHANNEL_RECAP = "relate_recap"
    const val CHANNEL_ALERT = "relate_alert"
    const val CHANNEL_TIDY = "relate_tidy"
    private const val REQ = 8801

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_RECAP, L.t("每日回顧", "Daily recap"), NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = L.t("每天晚上整理今天的互動", "Sums up each day's activity in the evening") }
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ALERT, L.t("服務提醒", "Service alerts"), NotificationManager.IMPORTANCE_HIGH)
                .apply { description = L.t("偵測服務被系統關掉、或雲端備份停了的時候通知你", "Tells you when the system switches the service off or cloud backup stops") }
        )
        // ⚠️ 用 LOW：這是「有空再處理」的事，不該有聲音、不該蓋在別人的通知上面。
        //    獨立頻道也讓使用者可以只關掉這一種，不必連每日回顧一起關。
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_TIDY, L.t("整理提醒", "Tidy-up reminders"), NotificationManager.IMPORTANCE_LOW)
                .apply { description = L.t("還沒分類的聯絡人太多時提醒你整理", "Reminds you when too many contacts are unsorted") }
        )
    }

    private fun pending(ctx: Context): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, REQ, Intent(ctx, RecapReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, DataRepository.recapHour.value)
            set(Calendar.MINUTE, DataRepository.recapMinute.value)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DATE, 1)
        }
        runCatching {
            // 給一小時的窗，系統可以挑省電的時機發，不需要分秒不差
            am.setWindow(AlarmManager.RTC_WAKEUP, c.timeInMillis, 3_600_000L, pending(ctx))
        }
    }

    fun cancel(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching { am.cancel(pending(ctx)) }
    }

    /** 排行榜上的一位：顯示名、筆數、主要在哪個 App、關係標籤（頭像配色跟著標籤走） */
    data class TopPerson(val name: String, val count: Int, val app: String, val cat: ContactCategory)

    /**
     * 「這天哪裡不一樣」的事實。
     *
     * ⚠️ 這裡只放數字與名字，**不要放句子** —— RecapStat 是 remember(day) 住的，
     *    把組好的中文字串存進來，使用者切成英文之後那一句不會跟著換。
     * kind：1 一個人佔比高　2 這週第一次聊到的人數　3 跟第一名連續幾天　4 夜間佔比　5 人數比平常多／少（n 可為負）
     */
    data class Insight(val kind: Int, val n: Int, val name: String = "")

    /** 回顧用的數字：今天與昨天並排，才能比 */
    data class RecapStat(
        val msgs: Int, val people: Int, val dur: Long,
        val yMsgs: Int, val yPeople: Int, val yDur: Long,
        /** 聊最多的五個人。版面上是第一個區塊，所以放寬到五位 */
        val top: List<TopPerson>,
        /** 今天每小時的互動筆數（24 格） */
        val hourly: List<Int>,
        /** 依標籤分的互動對象人數，由多到少 */
        val catShare: List<Pair<ContactCategory, Int>>,
        /** 這天哪裡不一樣。沒有一條夠反常就是 null */
        val insight: Insight?
    )

    /** 今天沒有真人互動就回 null —— 沒事就不要吵人。 */
    fun buildRecap(now: Long = System.currentTimeMillis()): RecapStat? {
        val today = startOfDayMs(now)
        // ⚠️ 看過去某一天時一定要有結束時間，不然「那天」會把之後每一天都算進來
        val dayEnd = today + 86_400_000L
        val yStart = today - 86_400_000L
        val cats = DataRepository.categories.value
        val aliases = DataRepository.aliases.value
        fun nameOf(r: InteractionRecord) = aliases[r.rawSenderName] ?: r.rawSenderName
        val all = DataRepository.interactions.value
        val t = all.filter { it.timestamp in today until dayEnd && !isExcludedFromStats(nameOf(it), cats) }
        if (t.isEmpty()) return null
        val y = all.filter { it.timestamp in yStart until today && !isExcludedFromStats(nameOf(it), cats) }

        val cal = Calendar.getInstance()
        val hourly = IntArray(24)
        t.forEach { cal.timeInMillis = it.timestamp; hourly[cal.get(Calendar.HOUR_OF_DAY)]++ }

        val catList = DataRepository.availableCategories.value
        fun catOf(n: String) = catList.firstOrNull { it.id == cats[n] } ?: ContactCategory.OTHER
        val people = t.mapTo(HashSet()) { nameOf(it) }
        val catShare = people
            .groupingBy { n -> catOf(n) }
            .eachCount().entries.sortedByDescending { it.value }.map { it.key to it.value }

        val byName = t.groupBy { nameOf(it) }

        // ── 這天哪裡不一樣 ──
        // ⚠️ 規則有五條，但一天只講一句：每條算一個「反常分數」（1.0 剛好踩到門檻），
        //    取分數最高的那條，都不到 1.0 就不講。寧可空著 —— 每天都看到同一種句子，兩週就麻木了。
        // ⚠️ 分母一律用 t.size（這天的全部紀錄），不要拿 msgs（只算收到的訊息）去除，
        //    那會算出一個對不起來的百分比。
        // ⚠️ 剛裝好的人沒有「平常」可以比：前七天的每個人都是「這週第一次」，
        //    人數平均也只有一兩天撐著。規則 2、5 要等前七天至少有三天有紀錄才算。
        // ⚠️ 分數是「超過門檻幾倍」，各條的倍率尺度不一樣，所以上限壓在 3 倍 ——
        //    不然一天認識十個新朋友（5 倍）會永遠蓋過「一個人佔了 95%」（2.4 倍）。
        val totalRec = t.size
        val topEntry = byName.entries.maxByOrNull { it.value.size }
        val topName = topEntry?.key ?: ""
        val weekAgo = today - 7 * 86_400_000L
        val wk = all.filter { it.timestamp in weekAgo until today && !isExcludedFromStats(nameOf(it), cats) }
        val seenBefore = wk.mapTo(HashSet()) { nameOf(it) }
        val fresh = people.count { it !in seenBefore }
        var streak = 0
        if (topEntry != null) {
            val daysWithTop = wk.filter { nameOf(it) == topName }.mapTo(HashSet()) { startOfDayMs(it.timestamp) }
            streak = 1
            while (streak <= 7 && (today - streak * 86_400_000L) in daysWithTop) streak++
        }
        val topShare = if (totalRec > 0) (topEntry?.value?.size ?: 0).toFloat() / totalRec else 0f
        val eveShare = if (totalRec > 0) (18..23).sumOf { hourly[it] }.toFloat() / totalRec else 0f
        val dayPeople = wk.groupBy { startOfDayMs(it.timestamp) }
            .map { (_, rs) -> rs.mapTo(HashSet()) { nameOf(it) }.size }
        val avgPeople = if (dayPeople.isEmpty()) 0f else dayPeople.sum().toFloat() / dayPeople.size
        val peopleGap = people.size - avgPeople
        val peopleBar = maxOf(5f, avgPeople * 0.3f)
        val hasPast = dayPeople.size >= 3
        // 一天跟 47 個人互動的人，兩個新面孔是日常；一天只跟 5 個人互動的人，兩個就是事件。
        val freshBar = maxOf(2f, people.size * 0.15f)
        val topDisplay = ScreenshotMode.display(topName)
        val insight = listOf(
            (topShare / 0.40f) to Insight(1, (topShare * 100).toInt(), topDisplay),
            (if (hasPast) fresh / freshBar else 0f) to Insight(2, fresh),
            (streak / 3f) to Insight(3, streak, topDisplay),
            (eveShare / 0.60f) to Insight(4, (eveShare * 100).toInt()),
            (if (hasPast && avgPeople >= 1f) kotlin.math.abs(peopleGap) / peopleBar else 0f) to
                Insight(5, Math.round(peopleGap))
        ).map { (score, ins) -> minOf(score, 3f) to ins }
            .filter { it.first >= 1f }.maxByOrNull { it.first }?.second

        return RecapStat(
            msgs = t.count { it.isIncoming && !it.isCall },
            people = people.size,
            dur = t.sumOf { it.durationSeconds.toLong() },
            yMsgs = y.count { it.isIncoming && !it.isCall },
            yPeople = y.mapTo(HashSet()) { nameOf(it) }.size,
            yDur = y.sumOf { it.durationSeconds.toLong() },
            top = byName.entries.sortedByDescending { it.value.size }.take(5).map { (n, rs) ->
                TopPerson(ScreenshotMode.display(n), rs.size,
                    rs.groupingBy { it.appName }.eachCount().maxByOrNull { it.value }?.key ?: "", catOf(n))
            },
            hourly = hourly.toList(),
            catShare = catShare,
            insight = insight
        )
    }

    /**
     * ⚠️ 通知只負責「叫你點進來」，不要把數字塞進通知裡。
     *    以前把「189 則 · 54 位 · 停留 22m 23s」塞在通知內文，
     *    不同手機的通知寬度不一樣，全形空白一換行就整個歪掉，也看不出跟昨天比如何。
     *    數字留給 App 裡的概要彈窗，那裡排版是我們自己控制的。
     */
    fun notifyRecap(ctx: Context) {
        if (buildRecap() == null) return
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureChannels(ctx)
        val open = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java)
                .putExtra(EXTRA_OPEN_RECAP, true)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(ctx, CHANNEL_RECAP)
            // ⚠️ 用自己的記號，不要用 Android 內建圖示 ——
            //    每晚的回顧通知是使用者最常看到 RelateStats 的地方。
            .setSmallIcon(R.drawable.ic_stat_relate)
            .setContentTitle(L.t("今日互動報告", "Today's report"))
            .setContentText(L.t("點開看今天聊了誰，跟昨天比起來如何", "See who you talked to today and how it compares"))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(9001, n) }
    }

    const val EXTRA_OPEN_RECAP = "open_recap"
    const val EXTRA_OPEN_CLASSIFY = "open_classify"
    const val EXTRA_OPEN_BACKUP = "open_backup"

    /** 雲端備份連續失敗。發不發由 takeCloudBackupAlert 決定；恢復正常就把通知收掉 */
    fun notifyBackupStopped(ctx: Context) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (DataRepository.cloudBackupFails.value == 0) { runCatching { nm.cancel(9004) }; return }
        if (!DataRepository.takeCloudBackupAlert()) return
        ensureChannels(ctx)
        val open = PendingIntent.getActivity(
            ctx, 3,
            Intent(ctx, MainActivity::class.java).putExtra(EXTRA_OPEN_BACKUP, true)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val last = DataRepository.cloudBackupLast.value
        val day = SimpleDateFormat("M/d", Locale.TAIWAN).format(Date(last))
        val text = if (last > 0) L.t("上次成功是 $day，點這裡重新設定", "Last successful backup: $day. Tap to set it up again")
            else L.t("點這裡重新設定", "Tap to set it up again")
        val n = Notification.Builder(ctx, CHANNEL_ALERT)
            .setSmallIcon(R.drawable.ic_stat_relate)
            .setContentTitle(L.t("雲端備份停了", "Cloud backup has stopped"))
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(9004, n) }
    }

    /**
     * 「還沒分類的人太多了」的提醒。
     *
     * ⚠️ 通知本身就要把「為什麼要分類」講完 ——
     *    只寫「有 12 位未分類」的話，使用者只會覺得 App 在給他派工作。
     * ⚠️ 三道閘門都要過：開關開著、人數夠多、距離上次夠久。
     *    真的發出去才記時間，沒發不要記（否則冷卻期會被沒發生的提醒吃掉）。
     */
    fun notifyUnclassified(ctx: Context) {
        if (!DataRepository.unclassifiedAlertEnabled.value) return
        if (!DataRepository.unclassifiedAlertDue()) return
        val n = DataRepository.countUnclassified()
        if (n < DataRepository.UNCLASSIFIED_MIN) return

        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureChannels(ctx)
        val open = PendingIntent.getActivity(
            ctx, 2,
            Intent(ctx, MainActivity::class.java)
                .putExtra(EXTRA_OPEN_CLASSIFY, true)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val note = Notification.Builder(ctx, CHANNEL_TIDY)
            .setSmallIcon(R.drawable.ic_stat_relate)
            .setContentTitle(if (L.isEn) "$n contacts are still unsorted" else "有 $n 位聯絡人還沒分類")
            .setContentText(L.t("分好之後才看得出時間花在哪種關係上", "Only once they're sorted can you see where your time goes"))
            .setStyle(Notification.BigTextStyle().bigText(
                L.t("目前有 $n 位常聊的人還掛在「未分類」。\n\n", "$n of the people you talk to regularly are still Unsorted.\n\n") +
                    L.t("分類之後，概況頁的「關係分布」才看得出你的時間是給了伴侶、家人、朋友還是工作 —— ", "Once they're tagged, the relationship breakdown on the Overview page can show whether your time went to a partner, family, friends or work — ") +
                    L.t("全部掛在未分類的話，那張圖只會告訴你「都花在未分類身上」。\n\n", "Leave everyone Unsorted and the chart can only tell you your time went to Unsorted.\n\n") +
                    L.t("點這裡會一位一位問，每位只要點一下標籤，分到一半關掉也沒關係。", "This asks about one person at a time — just tap a tag. You can stop halfway without losing anything.")
            ))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        if (runCatching { nm.notify(9003, note) }.isSuccess) DataRepository.markUnclassifiedNotified()
    }

    /**
     * 無障礙服務被關掉時提醒。
     * ⚠️ Android 每次重新安裝 App 都會自動停用它，使用者通常不會發現 ——
     *    等到發現「停留時間都是 0」已經漏掉好幾天了。
     */
    fun notifyServiceOff(ctx: Context) {
        if (isAccessibilityServiceEnabled(ctx, ChatTrackerService::class.java)) {
            runCatching {
                (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager)?.cancel(9002)
            }
            return
        }
        // 從來沒開過的人不是「被關掉」，不發
        if (!DataRepository.accessEverOn.value) return
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureChannels(ctx)
        val open = PendingIntent.getActivity(
            ctx, 1, Intent(ctx, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(ctx, CHANNEL_ALERT)
            .setSmallIcon(R.drawable.ic_stat_relate)
            .setContentTitle(L.t("停留時間沒有在記錄", "Chat time is not being recorded"))
            .setContentText(L.t("無障礙服務被關掉了，點這裡重新開啟", "The accessibility service was turned off — tap to re-enable"))
            .setStyle(Notification.BigTextStyle().bigText(
                L.t("「停留時間偵測」目前是關閉的，這段期間不會累積任何停留時間。\n", "Chat-time detection is currently off, so no time is being recorded in this period.\n") +
                    L.t("Android 在每次重新安裝 App 後都會自動停用它。", "Android disables it every time the app is reinstalled.")
            ))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(9002, n) }
    }
}

/** 重開機後重新排程 —— AlarmManager 的錳鐘不會跨重啟保留 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // ⚠️ 一定要先 init：schedule() 會讀使用者設定的回顧時間，
        //    沒讀偏好設定就排程，重開機後會退回預設的 21:00。
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            runCatching { DataRepository.init(context.applicationContext) }
            DailyRecap.schedule(context)
        }
    }
}

class RecapReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        runCatching {
            DataRepository.init(context.applicationContext)
            if (DataRepository.recapEnabled.value) DailyRecap.notifyRecap(context)
            DailyRecap.notifyServiceOff(context)
            // 借用同一個鬧鐘檢查，不另外排程 —— 自己有冷卻期，不會天天發
            DailyRecap.notifyUnclassified(context)
        }
        // 每晚順便更新雲端備份。備份檔可能有好幾 MB，不能在主執行緒寫。
        if (DataRepository.cloudBackupUri.value != null) {
            val pr = goAsync()
            Thread {
                runCatching { DataRepository.cloudBackupIfDue(context); DailyRecap.notifyBackupStopped(context) }
                pr.finish()
            }.start()
        }
        // setWindow 是一次性的，排下一次
        DailyRecap.schedule(context)
    }
}

class RelateNotificationService : NotificationListenerService() {

    private val targetApps = mapOf(
        "jp.naver.line.android" to "LINE", "com.facebook.orca" to "Messenger",
        "com.instagram.android" to "Instagram", "com.whatsapp" to "WhatsApp",
        "com.instagram.barcelona" to "Threads", "org.telegram.messenger" to "Telegram",
        "com.google.android.dialer" to "電話", "com.samsung.android.dialer" to "電話", "com.samsung.android.incallui" to "電話"
    )

    // 只在「整則內容就是雜訊」或「以雜訊前綴開頭」時略過，
    // 用 contains 比對會把含這些字的真實訊息一起丟掉。
    private val noiseExact = setOf(
        "貼圖", "照片", "圖片", "影片", "語音訊息", "檔案", "位置資訊",
        "[貼圖]", "[照片]", "[影片]", "[語音訊息]",
        "Sent a sticker", "Sent a photo", "Sent an attachment", "串文"
    )
    private val noisePrefix = listOf("正在傳送", "傳送中", "收回了", "已收回", "sending", "sent a ")

    /**
     * 進行中的通話：通知 key → (對象, App, 開始時間)。
     *
     * LINE、Messenger 這類 App 通話時會掛一則「通話中」的常駐通知，
     * 通話結束那則通知就會被移除。所以「post 到 remove」的時間差就是通話長度 ——
     * 這是不讀取任何內容、也不需要額外權限就能拿到秒數的方法。
     * ⚠️ 用 putIfAbsent：通話中通知每秒都會重新 post（上面的計時在跳），只能記第一次。
     */
    private data class CallStart(val name: String, val app: String, val start: Long, val dir: Int)
    private val ongoingCalls = java.util.concurrent.ConcurrentHashMap<String, CallStart>()
    /**
     * 最近看到「來電鈴響中」通知的對象 → 時間。
     * 對方打來時會先跳鈴響通知，接著才變成「通話中」；我自己撥出去則只有「通話中」。
     * 這是不讀通話紀錄、也沒有權限可問的情況下，唯一分得出方向的線索。
     */
    private val ringingCalls = java.util.concurrent.ConcurrentHashMap<String, Long>()
    /** 對象 → 最近一次靠「通知移除」算出通話的時間，用來避免跟「通話結束」通知重複計算 */
    private val recentEndedCalls = java.util.concurrent.ConcurrentHashMap<String, Long>()

    /**
     * 通知監聽服務從什麼時候開始連著。
     *
     * ⚠️ ringingCalls 是**記憶體裡**的表，服務被系統殺掉重啟就空了。
     *    「沒看到鈴響」只有在我們一直看著的時候才算證據；服務剛連上的
     *    那幾分鐘裡沒看到鈴響，可能只是因為鈴響的時候我們還不在。
     *    那種情況寧可說「分不出方向」，也不要把對方打來的算成我打出去的。
     */
    @Volatile
    private var listenerSince = 0L
    private val WATCH_WARMUP_MS = 5 * 60_000L
    private fun hasBeenWatching(): Boolean =
        listenerSince > 0L && System.currentTimeMillis() - listenerSince > WATCH_WARMUP_MS

    // 去重：LINE / IG 會為同一則訊息重複 post
    private val lastHandledLoaded = java.util.concurrent.atomic.AtomicBoolean(false)

    private val seenMessages = object : LinkedHashMap<String, Long>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>?) = size > 400
    }
    // 每個對話已處理到哪個訊息時間點（避免同一則通知被重複 post 時重算）
    private val lastHandledTime = object : LinkedHashMap<String, Long>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>?) = size > 300
    }

    override fun onCreate() {
        super.onCreate()
        DataRepository.init(applicationContext)
        if (listenerSince == 0L) listenerSince = System.currentTimeMillis()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        DataRepository.init(applicationContext)
        // 斷線重連＝鈴響可能發生在我們不在的時候，計時重算
        listenerSince = System.currentTimeMillis()
        ringingCalls.clear()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        listenerSince = 0L
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        try {
            val start = ongoingCalls.remove(sbn.key) ?: return
            val secs = ((System.currentTimeMillis() - start.start) / 1000L).toInt()
            // 3 秒以下多半是沒接通就掛掉；超過 6 小時一定是通知卡住沒被移除
            if (secs < 3 || secs > 6 * 3600) return
            recentEndedCalls[start.name] = System.currentTimeMillis()
            ringingCalls.remove(start.name)
            DataRepository.addInteraction(
                InteractionRecord(
                    rawSenderName = start.name,
                    appName = start.app,
                    isIncoming = start.dir != 2,
                    wordCount = 0,
                    durationSeconds = secs,
                    isGroup = false,
                    isMissedCall = false,
                    isCall = true,
                    callDirection = start.dir
                )
            )
        } catch (_: Exception) {
            // 拋例外會被系統停用服務
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        try {
            handleNotification(sbn)
        } catch (_: Exception) {
            // 拋例外會被系統停用服務，之後全部收不到
        }
    }

    private fun handleNotification(sbn: StatusBarNotification) {
        val appName = targetApps[sbn.packageName] ?: return
        val n = sbn.notification ?: return

        // 群組摘要與常駐通知不是真實訊息
        val flags = n.flags
        if (flags and Notification.FLAG_GROUP_SUMMARY != 0) return
        if (flags and Notification.FLAG_ONGOING_EVENT != 0) {
            // 常駐通知不是訊息，但「通話中」那則要記下開始時間。
            // ⚠️ 手機原生電話也要走這裡：撥號 App 接通後不會發一般通知，
            //    只靠通知偵測的話，「我打出去的電話」永遠不會被記錄，
            //    使用者看到的就只有別人打給他的未接來電。
            val ex = n.extras
            val title = ex?.getString("android.title")?.trim().orEmpty()
            val body = ex?.getCharSequence("android.text")?.toString().orEmpty()
            val callWords = listOf(L.t("通話中", "On a call"), L.t("語音通話", "Voice call"), L.t("視訊通話", "Video call"), L.t("正在通話", "In a call"), "Ongoing call", "voice call", "video call")
            val isCallNotif = n.category == Notification.CATEGORY_CALL ||
                callWords.any { title.contains(it, ignoreCase = true) || body.contains(it, ignoreCase = true) }
            if (isCallNotif) {
                val name = stripCallSuffix(title)
                    .replace(Regex("(語音通話|視訊通話|通話中|正在通話|LINE|Messenger)"), "")
                    .trim().trim('-', '·', '•', ' ')
                if (name.isNotBlank() && !isNonPersonContact(name)) {
                    val blob = "$title $body"
                    // ⚠️ 撥號 App 從「撥號中」就掛著常駐通知，要等真的接通才開始計時，
                    //    否則響很久沒人接也會被記成一通。接通的證據＝通知上開始跳 0:07 這種計時。
                    if (appName == "電話" &&
                        !Regex("\\d{1,2}:\\d{2}").containsMatchIn(blob) &&
                        !blob.contains("通話中")
                    ) {
                        if (listOf("來電", "Incoming call").any { blob.contains(it, ignoreCase = true) }) {
                            ringingCalls[name] = System.currentTimeMillis()
                        }
                        return
                    }
                    // ⚠️ 鈴響中的通知不是通話本身，只拿來記「這通是對方打來的」——
                    //    接通後會換成「通話中」通知，那時才開始計時。
                    val ringing = appName != "電話" &&
                        listOf("來電", "通話邀請", "邀請你", "正在響鈴", "Incoming call", "is calling")
                            .any { blob.contains(it, ignoreCase = true) }
                    if (ringing) {
                        ringingCalls[name] = System.currentTimeMillis()
                    } else {
                        val ring = ringingCalls[name]
                        val dir = if (ring != null && System.currentTimeMillis() - ring < 120_000L) 1 else 2
                        ongoingCalls.putIfAbsent(sbn.key, CallStart(name, appName, System.currentTimeMillis(), dir))
                    }
                }
            }
            return
        }

        val extras = n.extras ?: return
        val convTitle = extras.getString("android.conversationTitle")
        val baseTitle = extras.getString("android.title") ?: convTitle ?: return

        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val bigText = extras.getCharSequence("android.bigText")?.toString() ?: ""
        val fallbackContent = if (bigText.isNotBlank()) bigText else text

        // ---- 通話類優先處理 ----
        val callInfo = detectCall(appName, baseTitle, fallbackContent)
        if (callInfo != null) {
            // ⚠️ 撥號 App 的未接通知，標題常常只寫「未接來電」「2 通未接來電」，來電者寫在內文。
            //    只看標題會記成空白或「未接來電」這種非真人名稱 —— 名單裡就看不到是誰打的。
            val countPrefix = Regex("^\\d+\\s*通")
            var cleanName = stripCallSuffix(baseTitle).replace(countPrefix, "").trim()
            if (cleanName.isBlank() || isNonPersonContact(cleanName)) {
                val fromBody = stripCallSuffix(fallbackContent.lineSequence().firstOrNull().orEmpty())
                    .replace(countPrefix, "").trim().trim('-', '·', '•', ' ', ':', '：')
                if (fromBody.isNotBlank() && fromBody.length <= 40 && !isNonPersonContact(fromBody)) cleanName = fromBody
            }
            if (cleanName.isBlank()) return
            // 同一通電話剛剛已經用「通話中通知被移除」算過秒數了，不要再記一次
            if (!callInfo.first && appName != "電話") {
                val ended = recentEndedCalls[cleanName]
                if (ended != null && System.currentTimeMillis() - ended < 120_000L) return
            }
            if (!markSeen(sbn.key, n.`when`, cleanName + "|" + fallbackContent)) return
            DataRepository.addInteraction(
                InteractionRecord(
                    rawSenderName = cleanName,
                    appName = appName,
                    isIncoming = true,
                    wordCount = 0,
                    durationSeconds = callInfo.second,
                    isGroup = false,
                    isMissedCall = callInfo.first,
                    isCall = true,
                    /**
                     * ⚠️ 這裡以前是「沒鈴響過就寫 0（分不出方向）」，
                     *    但隔壁那條路（常駐通知出現→消失）用的是**同一個證據**，
                     *    結論卻是 2：對方打來一定先跳鈴響通知，我自己撥出去只有通話中。
                     *    同樣的線索給出兩種答案，所以凡是沒走到常駐通知那條路的
                     *    撥出電話，全部掉進「分不出方向」—— 使用者看到的就是
                     *    「我打出去 0 通，分不出方向 2 通」。
                     * ⚠️ 但「沒看到鈴響」只有在我們**一直看著**的時候才算證據。
                     *    服務剛重啟（ringingCalls 是空的）就不能這樣推，
                     *    那時候寧可承認分不出方向，也不要把對方打來的算成我打的。
                     */
                    callDirection = when {
                        callInfo.first -> 1
                        ringingCalls[cleanName]?.let { System.currentTimeMillis() - it < 300_000L } == true -> 1
                        hasBeenWatching() -> 2
                        else -> 0
                    }
                )
            )
            return
        }
        // 撥號 App 只產生通話紀錄，否則「通話中」通知會被當成訊息
        if (appName == "電話") return

        // ---- 一般訊息 ----
        // 一次多則訊息只會 post 一則通知，逐則計入才不會短少。
        // extractMessagingStyleFromNotification() 在公開 SDK 已隱藏，只能走 extras。
        val parsed = extractMessages(extras)
        // MessagingStyle 規格：sender 為 null 代表「這則是使用者本人發的」。
        // selfDisplayName 是本人在這個對話裡的顯示名稱，同樣要排除。
        val selfName = extras.getCharSequence("android.selfDisplayName")?.toString()?.trim()
        val incoming = parsed.filter { m ->
            val s = m.sender?.trim()
            !s.isNullOrBlank() && (selfName == null || !s.equals(selfName, ignoreCase = true))
        }

        // ⚠️ 群組判定「只」能信官方旗標 android.isGroupConversation。
        //  - 不能用 conversationTitle 是否存在：IG 連一對一私訊都會帶。
        //  - 也不能用「多位不同發言人」：Instagram 會把多個不同私訊串
        //    打包進同一則通知，發言人自然不只一位，但那是好幾段一對一對話，
        //    不是群組。誤判會讓不同的人被併成同一個「群組」。
        //    非群組時每則訊息各自歸戶到自己的發話者即可正確拆開。
        val isGroupFlag = extras.getBoolean("android.isGroupConversation", false)
        // ⚠️ LINE 的群組通知常常「沒有」帶官方群組旗標，只看旗標會把大部分 LINE 群組當成個人。
        //    LINE 群組的通知：對話名＝群組名、發言人＝群組裡的某個人，兩者不同；
        //    一對一則沒有對話名、或對話名就是對方名字。群組名後面帶「(人數)」也一定是群組。
        //    這個判斷只套在 LINE —— IG 一對一私訊也會帶對話名，不能沿用。
        fun lineGroup(conv: String?, speaker: String?): Boolean {
            if (appName != "LINE") return false
            val c = conv?.trim()?.takeIf { it.isNotBlank() } ?: return false
            if (Regex("[（(]\\s*\\d{1,4}\\s*[)）]\\s*$").containsMatchIn(c)) return true
            val sp = speaker?.trim()?.takeIf { it.isNotBlank() } ?: return false
            return !c.equals(sp, ignoreCase = true)
        }

        if (incoming.isNotEmpty()) {
            val convName = convTitle?.trim()?.takeIf { it.isNotBlank() }
            val convKey = sbn.key + "|" + (convName ?: baseTitle)
            if (lastHandledLoaded.compareAndSet(false, true)) {
                lastHandledTime.putAll(DataRepository.loadHandledTimes())
            }
            val since = lastHandledTime[convKey] ?: 0L
            var newest = since
            var handled = 0
            incoming.forEach { msg ->
                if (msg.time <= since) return@forEach
                if (msg.time > newest) newest = msg.time
                if (isNoise(msg.text)) return@forEach
                val speaker = msg.sender?.trim()?.takeIf { it.isNotBlank() }
                /**
                 * ⚠️ LINE 社群（OpenChat）與部分群組的通知**不帶** android.conversationTitle，
                 *    這時社群名稱就在通知標題裡。以前只看 convName，convName 是 null 就
                 *    退回用發話者當歸戶對象 —— 於是整個社群被拆成一個個「聯絡人」，
                 *    而不是一個社群。
                 * ⚠️ 標題跟發話者相同時代表一對一（LINE 私訊的標題就是對方名字），
                 *    這種情況 lineGroup() 會回 false，不受影響。
                 */
                val roomName = convName ?: baseTitle.trim().takeIf { it.isNotBlank() }
                val grp = isGroupFlag || lineGroup(roomName, speaker)
                // 群組才用對話名當歸戶對象；一對一一律用實際發話者
                val senderName = if (grp && roomName != null) roomName else (speaker ?: roomName ?: baseTitle)
                val subSender = if (grp) speaker else null
                addMessage(appName, senderName, subSender, msg.text, grp, msg.time)
                handled++
            }
            lastHandledTime[convKey] = newest
            // ⚠️ 一定要存檔。一則通知會夾帶整段對話歷史，靠 lastHandledTime 擋重複；
            //    這張表只放在記憶體，服務一被系統殺掉重啟就歸零，
            //    整段歷史會被重新計入一次 —— 這就是「常用詞次數比實際多」的來源。
            DataRepository.saveHandledTime(convKey, newest)
            if (handled > 0) return
            if (since > 0L) return
        } else if (parsed.isNotEmpty()) {
            // 整則通知都是自己發的訊息，不計入
            return
        }

        // ---- 沒有 MessagingStyle 的後備路徑 ----
        var senderName = baseTitle.trim()
        var subSender: String? = null
        var isGroup = isGroupFlag || lineGroup(convTitle, baseTitle)
        var content = fallbackContent

        // 只有官方旗標說是群組時，才用對話名歸戶、把標題當發話者
        if (isGroup && !convTitle.isNullOrBlank() && convTitle.trim() != baseTitle.trim()) {
            senderName = convTitle.trim()
            subSender = baseTitle.trim()
        }

        if (appName == "Instagram") {
            // 「(你的帳號) 群組名」→ 群組；「帳號 : 朋友名」→ 私訊
            if (baseTitle.startsWith("(") && baseTitle.contains(") ")) {
                isGroup = true
                senderName = baseTitle.substringAfter(") ").trim()
                val sepIdx = content.indexOf(" : ").takeIf { it > 0 } ?: content.indexOf(": ")
                if (sepIdx > 0) {
                    subSender = content.substring(0, sepIdx).trim()
                    content = content.substring(sepIdx).removePrefix(" : ").removePrefix(": ")
                }
            } else if (baseTitle.contains(" : ")) {
                isGroup = false
                senderName = baseTitle.substringAfterLast(" : ").trim()
            }
        } else if (isGroup && subSender != null && content.contains(" : ")) {
            // LINE 群組：內文為「發言人 : 訊息」
            val speaker = content.substringBefore(" : ").trim()
            if (speaker.isNotBlank() && speaker.length <= 40) {
                subSender = speaker
                content = content.substringAfter(" : ")
            }
        }

        if (senderName.isBlank() || isNoise(content)) return
        if (!markSeen(sbn.key, n.`when`, senderName + "|" + subSender + "|" + content)) return
        addMessage(appName, senderName, subSender, content, isGroup, sbn.postTime)
    }

    private class ParsedMessage(val text: String, val time: Long, val sender: String?)

    /** 讀取 Notification.EXTRA_MESSAGES ("android.messages")：一則通知可包含多則訊息 */
    private fun extractMessages(extras: android.os.Bundle): List<ParsedMessage> {
        val arr = runCatching {
            @Suppress("DEPRECATION")
            extras.getParcelableArray("android.messages")
        }.getOrNull() ?: return emptyList()

        val out = ArrayList<ParsedMessage>(arr.size)
        arr.forEach { item ->
            val b = item as? android.os.Bundle ?: return@forEach
            val text = b.getCharSequence("text")?.toString()?.trim().orEmpty()
            if (text.isEmpty()) return@forEach
            val time = b.getLong("time", 0L)
            val sender = b.getCharSequence("sender")?.toString()
            out.add(ParsedMessage(text, time, sender))
        }
        return out.sortedBy { it.time }
    }

    private fun addMessage(appName: String, senderName: String, subSender: String?, body: String, isGroup: Boolean, ts: Long) {
        val name = senderName.trim()
        if (name.isBlank()) return
        // 使用者說過「這個永遠不要記」——在最源頭擋掉，不產生任何紀錄
        if (DataRepository.isBlocked(name)) return
        // 非真人通知不累計詞頻
        // 連人名一起排除：通知本文有時會夾帶對方名字，切成 n-gram 就變成「常用詞」
        if (!isNonPersonContact(name)) DataRepository.addWords(tokenizeForWordFreq(body), name)
        DataRepository.addInteraction(
            InteractionRecord(
                rawSenderName = name,
                appName = appName,
                isIncoming = true,
                // 不含「發言人 :」前綴
                wordCount = body.trim().length,
                durationSeconds = 0,
                isGroup = isGroup,
                timestamp = if (ts in 1..System.currentTimeMillis() + 60000L) ts else System.currentTimeMillis(),
                isMissedCall = false,
                isCall = false,
                // 群組發言排行需要 subSender
                subSender = subSender?.trim()?.takeIf { it.isNotBlank() && it != name }
            )
        )
    }

    /** @return null = 不是通話；否則 (是否未接, 通話秒數) */
    private fun detectCall(appName: String, title: String, content: String): Pair<Boolean, Int>? {
        val blob = "$title $content"
        // ⚠️ 台灣原生撥號 App 的字樣是「未接電話」不是「未接來電」。
        // 只比對「未接來電」會讓所有未接來電偵測失敗，實機資料驗證過。
        val missed = listOf("未接來電", "未接電話", "未接的電話", "取消通話", "未接視訊", "Missed call")
            .any { blob.contains(it, ignoreCase = true) }
        val answered = listOf("通話時間", "通話時長", "已通話", "通話結束", "結束通話", "Call ended")
            .any { blob.contains(it, ignoreCase = true) }
        if (appName != "電話" && !missed && !answered) return null
        if (appName == "電話" && !missed && !answered) {
            // 通話中的常駐通知等結束後那則再算
            return null
        }
        if (missed) return true to 0
        return false to parseCallSeconds(content)
    }

    // 支援 1:02:03 / 1小時2分 / 12分34秒 / 90秒 等寫法
    private fun parseCallSeconds(content: String): Int {
        Regex("(\\d{1,2}):(\\d{2}):(\\d{2})").find(content)?.let {
            return it.groupValues[1].toInt() * 3600 + it.groupValues[2].toInt() * 60 + it.groupValues[3].toInt()
        }
        Regex("(\\d{1,3})\\s*小時\\s*(\\d{1,2})\\s*分").find(content)?.let {
            val sec = Regex("(\\d{1,2})\\s*秒").find(content)?.groupValues?.get(1)?.toInt() ?: 0
            return it.groupValues[1].toInt() * 3600 + it.groupValues[2].toInt() * 60 + sec
        }
        Regex("(\\d{1,3})\\s*[:：分]\\s*(\\d{1,2})\\s*秒?").find(content)?.let {
            return it.groupValues[1].toInt() * 60 + it.groupValues[2].toInt()
        }
        Regex("(\\d{1,4})\\s*秒").find(content)?.let { return it.groupValues[1].toInt() }
        return 0
    }

    private fun stripCallSuffix(title: String): String =
        listOf("未接來電", "未接電話", "未接的電話", "未接視訊通話", "未接視訊", "Missed call")
            .fold(title) { acc, w -> acc.replace(w, "", ignoreCase = true) }
            .replace("通話時間", "").trim().trim('-', '·', '•', ' ')

    private fun isNoise(content: String): Boolean {
        val c = content.trim()
        if (c.isEmpty()) return true
        if (c in noiseExact) return true
        return noisePrefix.any { c.startsWith(it, ignoreCase = true) }
    }

    /** 同一則訊息在短時間內重複 post 就略過 */
    private fun markSeen(key: String?, whenMs: Long, payload: String): Boolean {
        val id = (key ?: "") + "|" + whenMs + "|" + payload.hashCode()
        val now = System.currentTimeMillis()
        val prev = seenMessages[id]
        if (prev != null && now - prev < 60_000L) return false
        seenMessages[id] = now
        return true
    }
}

class ChatTrackerService : AccessibilityService() {

    private companion object {
        const val MAX_SESSION_SECONDS = MAX_STAY_SECONDS
        const val CONTENT_THROTTLE_MS = 800L
        const val MAX_TREE_NODES = 1500
        const val MAX_TREE_DEPTH = 20
        // 連續幾次抓不到標題才算真的離開。單次抓不到多半只是畫面重繪，
        // 立刻結算會把一段連續停留切成無數碎片，每片不足 1 秒就被丟掉。
        const val MISS_TOLERANCE = 3
        // 這段時間內回到同一個聊天室視為同一段停留，接續累加而不是重開一段
        const val RESUME_WINDOW_MS = 25_000L
    }

    private var currentChatName: String? = null
    private var currentAppName: String? = null
    private var chatStartTime: Long = 0
    private var lastContentScan: Long = 0
    private var missStreak = 0
    private var lastCandidate: String? = null
    private var screenReceiver: BroadcastReceiver? = null

    // 暫存的一段停留，等確定不會回來才寫入
    private var pendingName: String? = null
    private var pendingApp: String? = null
    private var pendingSeconds: Long = 0
    private val handler = Handler(Looper.getMainLooper())
    private val flushRunnable = Runnable { flushPending() }

    private val targetApps = mapOf(
        "jp.naver.line.android" to "LINE", "com.facebook.orca" to "Messenger",
        "com.instagram.android" to "Instagram", "com.instagram.barcelona" to "Threads",
        "com.whatsapp" to "WhatsApp", "org.telegram.messenger" to "Telegram",
        "com.google.android.dialer" to "電話", "com.samsung.android.incallui" to "電話"
    )

    // 用「view id 的後綴」比對，不寫死完整 id。
    // IG / Threads 幾乎每次改版都會換 id 前綴，寫死等於下次改版就失效。
    private val titleIdSuffixes = setOf(
        "header_title", "chathistory_title", "chat_title", "chat_ui_header_title",
        "thread_title", "thread_title_name", "thread_title_textview", "direct_thread_title",
        "action_bar_title", "action_bar_textview_title", "toolbar_title",
        "conversation_contact_name", "contactgrid_contact_name",
        "igds_headline_headline", "title", "name"
    )

    private val ignoreTitles = setOf(
        "LINE", "主頁", "聊天", "通話", "Instagram", "Messenger", "Threads", "WhatsApp", "Telegram",
        "搜尋", "設定", "動態", "貼文", "留言", "分享", "限時動態", "觀看完整 Reel",
        "更多選項", "應用程式圖示", "查看洞察報告", "新增", "相機", "通知", "訊息", "收件匣",
        "Direct", "Chats", "Search", "Home",
        // 使用者實際回報混進聯絡人清單的介面文字
        "返回", "關閉", "全部", "更多", "編輯", "取消", "確定", "完成", "刪除", "儲存",
        "新訊息", "串文", "探索", "個人檔案", "珍藏", "摘要", "訊息要求", "已傳送",
        "連續短片", "Reels", "reels", "Explore", "Profile", "Back", "Close", "All", "More"
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        DataRepository.init(applicationContext)
        DataRepository.beat()
        DataRepository.markAccessEverOn()
        DataRepository.clearPermissionDeclined("access")
        DataRepository.logDetect("無障礙服務已連線")
        // 關螢幕／解鎖時強制結算，避免整夜掛在聊天室
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) { endTrackingNow() }
        }
        screenReceiver = receiver
        runCatching { ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED) }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val appName = targetApps[event.packageName?.toString()]

        // 離開目標 App：先暫停並排程結算，短時間內切回來還能接續同一段
        if (appName == null) {
            pauseTracking()
            return
        }

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> Unit
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                val now = SystemClock.elapsedRealtime()
                if (now - lastContentScan < CONTENT_THROTTLE_MS) return
                lastContentScan = now
            }
            else -> return
        }

        val root = rootInActiveWindow ?: return
        val hit = scanScreen(root)

        // ⚠️ 先剪掉通話計時器再判斷，否則同一通電話的每一秒都是新聯絡人
        val name = hit.title?.let { stripCallTimer(it) }?.trim()

        // 採信條件（任一成立）：
        //  1. 標題來自已知的 view id —— 高信賴，直接採信
        //  2. 畫面上有輸入框 —— 典型的聊天室特徵
        //  3. 連續兩次掃到同一個標題 —— 動態瀏覽（動態牆、探索）的頂端文字會一直變，
        //     穩定不變才可能是聊天室標題。這條是為了 IG/Threads：它們的輸入框常包在
        //     摺疊容器裡或未取得焦點時不回報 isEditable，只靠前兩條會永遠判定不在聊天室。
        // ⚠️ 動態牆上不採信「連續兩次掃到同一個標題」。
        //    那條規則本來是為了 IG／Threads 的私訊（它們的輸入框常常
        //    偵測不到），但在動態牆上，使用者停下來看一則貼文時，
        //    頂端那段內文也會連續兩次相同 —— 貼文內文就是這樣被
        //    讀成聊天室的。有輸入框或標題來自已知 view id 時不受影響，
        //    所以真正的私訊照常記錄。
        val stable = name != null && name == lastCandidate && !hit.feedLike
        /**
         * ⚠️ 動態牆與**串文內頁**一律不採信，連 view id 抓到的標題也不採信。
         *
         *    點進一則 Threads 串文來看，那一頁有讚／留言／轉發／分享整排按鈕，
         *    而且底下有回覆輸入框 —— 前三條採信規則（view id、有輸入框、連續兩次相同）
         *    它每一條都過得了，於是「正在看的那則貼文」就被當成聊天室記了幾分鐘。
         *    只靠 stable 擋不住，所以把 feedLike 提成**硬性否決**。
         *    IG／Threads 的私訊頁不會同時出現兩種以上的動態操作鈕，不受影響。
         */
        /**
         * ⚠️ 三種畫面一律否決，連 view id 抓到的標題也不採信：
         *      動態牆／串文 —— 在看貼文，不是在聊天
         *      個人主頁     —— 在看人，不是在聊天
         *      通話畫面     —— 秒數已經從通知拿到了，再記一次會雙重計算
         *    這三種的標題都剛好是「一個真人的名字」，
         *    所以**不可能**靠名字的規則擋掉，只能看畫面長相。
         * ⚠️ 手機原生電話（appName == "電話"）不受 callLike 影響：
         *    它本來就沒有聊天室可記，整個流程只走通知。
         */
        val blockedScreen = hit.feedLike || hit.profileLike || hit.callLike
        val trustworthy = !blockedScreen &&
            (hit.fromViewId || appName == "電話" || hit.hasEditText || stable)
        val valid = !name.isNullOrEmpty() && name.length <= 60 && name !in ignoreTitles && trustworthy
        lastCandidate = name

        if (!valid) {
            missStreak++
            DataRepository.logDetect(
                "$appName 未採用 · 標題=${name?.let { DataRepository.dbgName(it) } ?: "(抓不到)"} · viewId=${hit.fromViewId} · " +
                    "輸入框=${hit.hasEditText}" +
                    (if (hit.feedLike) " · 動態牆" else "") +
                    (if (hit.profileLike) " · 個人主頁" else "") +
                    (if (hit.callLike) " · 通話畫面" else "")
            )
            if (missStreak >= MISS_TOLERANCE) pauseTracking()
            return
        }

        missStreak = 0
        DataRepository.beat()
        DataRepository.logDetect("$appName 記錄中 · ${DataRepository.dbgName(name!!)} · viewId=${hit.fromViewId} · 輸入框=${hit.hasEditText}")
        enterChat(name!!, appName)
    }

    private class ScanResult(
        val title: String?, val hasEditText: Boolean, val fromViewId: Boolean,
        /** 畫面上有動態牆那排操作鈕（讚／留言／轉發…）＝這不是聊天室 */
        val feedLike: Boolean,
        /** 個人主頁（聊天／通話／加好友／封鎖…）＝在看人，不是在聊 */
        val profileLike: Boolean,
        /** 通話畫面（靜音／擴音／結束通話…）＝秒數已經從通知拿到了 */
        val callLike: Boolean
    )

    /**
     * 一次走訪就同時找出「聊天室標題」與「是否有輸入框」。
     * 標題優先用 view id 後綴比對；找不到就退而取畫面頂端 20% 內最上方的文字，
     * 這樣即使 App 改版換掉 id 仍然抓得到。
     */
    private fun scanScreen(root: AccessibilityNodeInfo): ScanResult {
        @Suppress("NAME_SHADOWING")
        val screen = Rect()
        root.getBoundsInScreen(screen)
        val topLimit = screen.top + (screen.height() * 0.20f).toInt()

        var byId: String? = null
        var fallback: String? = null
        var fallbackTop = Int.MAX_VALUE
        var hasEdit = false
        var visited = 0
        // 輸入框裡的字，最後要把它們從候選標題裡排除（見下面的說明）
        val editTexts = HashSet<String>()
        // ⚠️ 動態牆偵測：這是擋掉「把貼文內文讀成聊天室」最可靠的訊號。
        //    用畫面長相判斷，不是用名字猜 —— 名字猜一定會誤殺真的群組。
        //    收集到兩種以上才算數，單一個「分享」可能只是選單項目。
        val feedSignals = HashSet<String>()
        val profileSignals = HashSet<String>()
        val callSignals = HashSet<String>()

        val bounds = Rect()
        // ⚠️ 必須用 BFS（removeFirst）。標題列在節點樹的淺層，訊息列表則又深又寬；
        // 用 DFS 會先鑽進訊息列表，節點預算在碰到標題前就耗盡 → 抓不到聊天室名稱。
        val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        queue.addLast(root to 0)

        while (queue.isNotEmpty() && visited < MAX_TREE_NODES) {
            val (node, depth) = queue.removeFirst()
            visited++
            if (depth > MAX_TREE_DEPTH) continue

            val editable = node.isEditable || node.className?.toString()?.contains("EditText") == true
            if (!hasEdit && editable) hasEdit = true

            // 有些 App 的標題只放在 contentDescription
            val text = (node.text?.toString() ?: node.contentDescription?.toString())?.trim()
            /**
             * ⚠️ 輸入框裡的字**不是**聊天室標題。
             *
             *    LINE 的搜尋頁最上面就是一個輸入框。你打「tw」兩個字，
             *    它就成了畫面最上方的文字被抓走；而搜尋頁本來就有輸入框
             *    （hasEdit = true），採信條件第 2 條直接通過 ——
             *    於是「tw」變成一個聊天室，被記了幾十秒。
             *    聊天室的標題永遠是獨立的 TextView，訊息輸入框在下面而且通常是空的，
             *    所以跳過可編輯節點不會傷到正常的聊天室。
             */
            if (editable && !text.isNullOrBlank()) editTexts.add(text)
            if (!editable && !text.isNullOrBlank() && text.length <= 12) {
                val low = text.lowercase()
                if (low in FEED_ACTION_LABELS) feedSignals.add(low)
                if (low in PROFILE_ACTION_LABELS) profileSignals.add(low)
                if (low in CALL_SCREEN_LABELS) callSignals.add(low)
                // 「讚 92」這種帶數字的計數鈕，算同一種訊號
                FEED_COUNT_BUTTON.find(text)?.let { feedSignals.add(it.groupValues[1]) }
            }
            if (!editable && !text.isNullOrBlank() && text.length <= 60) {
                if (byId == null) {
                    val suffix = node.viewIdResourceName?.substringAfterLast('/')
                    if (suffix != null && suffix in titleIdSuffixes && looksLikeTitle(text)) byId = text
                }
                if (byId == null && looksLikeTitle(text)) {
                    node.getBoundsInScreen(bounds)
                    if (bounds.top in screen.top..topLimit && bounds.height() > 0 && bounds.top < fallbackTop) {
                        fallbackTop = bounds.top
                        fallback = text
                    }
                }
            }

            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.addLast(it to depth + 1) }
            }
            if (byId != null && hasEdit) break
        }

        // ⚠️ 最後再擋一次：標題是從別的節點抓到、但內容跟輸入框一樣時
        //    （搜尋頁常常把查詢字串同時放在標題列），一樣不採信。
        val title = (byId ?: fallback)?.takeIf { it !in editTexts }
        /**
         * ⚠️ 三種畫面都要**兩個以上**的訊號才算數。
         *    只憑一顆「分享」或一顆「通話」會誤判 ——
         *    聊天室的選單裡也有分享，長按訊息也會跳出來。
         */
        return ScanResult(
            title, hasEdit, title != null && title == byId,
            feedSignals.size >= 2, profileSignals.size >= 2, callSignals.size >= 2
        )
    }

    /**
 * 通話畫面標題上的計時器：「笨・25:46」「Amy · 12:14」。
 *
 * ⚠️ IG／Messenger 通話時，畫面頂端是「對方名字＋已通話時間」，
 *    而那個秒數**每秒都在跳**。不處理的話，一通五分鐘的電話會長出
 *    三百個聯絡人（笨・25:41、笨・25:42、笨・25:43…），
 *    而且每一個都只有一兩秒的停留，統計整個被稀釋。
 * ⚠️ 做法是把計時器剪掉、保留名字，不是整筆丟掉 ——
 *    那是一通真的通話，停留時間應該算在那個人身上。
 * ⚠️ 只剪**結尾**的計時器。中間有時間的（「晚上8:30開會」）不動。
 */
private val CALL_TIMER_SUFFIX = Regex("\\s*[\u30fb\u00b7\u2022\\-]?\\s*\\d{1,3}:\\d{2}(:\\d{2})?\\s*$")

fun stripCallTimer(text: String): String {
    val cut = CALL_TIMER_SUFFIX.replace(text, "").trim()
    // ⚠️ 剪完變空的（整個標題就是一個時間）就維持原樣，
    //    讓後面的規則去判斷，不要在這裡無聲吃掉。
    return if (cut.isEmpty()) text else cut
}

/** 排除時鐘、純數字、單一符號等明顯不是聊天室名稱的文字 */
    /**
     * 聊天室標題長什麼樣子。
     *
     * ⚠️ IG / Threads 的動態牆會把貼文內文、按讚數、大頭貼的 contentDescription
     * 一起丟進節點樹，這些以前全被當成聊天室名字建成聯絡人。
     * 只靠事後刪除沒有用（下次滑動態又會重建），必須在這裡擋掉。
     */
    private fun looksLikeTitle(text: String): Boolean {
        if (text.length < 2) return false
        if (text in ignoreTitles) return false
        // 共用同一套「非真人」規則，設定頁刪過的東西才不會一直長回來
        if (isNonPersonContact(text)) return false
        if (Regex("^\\d{1,2}:\\d{2}").containsMatchIn(text)) return false
        if (Regex("^[\\d\\s%+\\-.,]+$").matches(text)) return false
        // 按讚數／觀看數／留言數這類數字標籤
        if (Regex("^[\\d.,]+\\s*(萬|k|K|M)?\\s*(個)?\\s*(讚|留言|次|views?|likes?|comments?)", RegexOption.IGNORE_CASE)
                .containsMatchIn(text)) return false
        // 大頭貼／頭像的 contentDescription 幾乎都是「XXX 的大頭貼照」
        if (Regex("(的大頭貼|大頭貼照|個人檔案相片|profile picture|avatar)", RegexOption.IGNORE_CASE)
                .containsMatchIn(text)) return false
        // 貼文內文通常帶句號、換行或很長；聊天室標題是人名，不會這樣
        if (looksLikeSentence(text)) return false
        if (text.length > 28) return false
        if (text.contains('\n')) return false
        // 帶連結、hashtag 的一定是貼文
        if (text.contains("http", ignoreCase = true) || text.contains('#')) return false
        return true
    }

    private fun enterChat(chatName: String, appName: String) {
        if (currentChatName == chatName && currentAppName == appName) return

        stashCurrent()
        handler.removeCallbacks(flushRunnable)

        if (pendingName == chatName && pendingApp == appName) {
            // 短時間內回到同一個聊天室：接續先前累積的秒數
            chatStartTime = System.currentTimeMillis() - pendingSeconds * 1000L
            pendingName = null; pendingApp = null; pendingSeconds = 0
        } else {
            flushPending()
            chatStartTime = System.currentTimeMillis()
        }
        currentChatName = chatName
        currentAppName = appName
    }

    /** 把目前這段移到暫存區（還不寫入） */
    private fun stashCurrent() {
        val name = currentChatName ?: return
        val app = currentAppName
        val start = chatStartTime
        currentChatName = null; currentAppName = null; chatStartTime = 0
        if (start <= 0L) return

        val elapsed = (System.currentTimeMillis() - start) / 1000L
        if (elapsed < 0L) return

        if (pendingName == name && pendingApp == app) {
            pendingSeconds += elapsed
        } else {
            flushPending()
            pendingName = name; pendingApp = app; pendingSeconds = elapsed
        }
    }

    /** 暫停：移到暫存並排程結算，期間切回同一個聊天室可接續 */
    private fun pauseTracking() {
        stashCurrent()
        missStreak = 0
        if (pendingName != null) {
            handler.removeCallbacks(flushRunnable)
            handler.postDelayed(flushRunnable, RESUME_WINDOW_MS)
        }
    }

    /** 立即結束並寫入（關螢幕、服務停止） */
    private fun endTrackingNow() {
        stashCurrent()
        handler.removeCallbacks(flushRunnable)
        flushPending()
        missStreak = 0
    }

    private fun flushPending() {
        val name = pendingName
        val app = pendingApp
        val secs = pendingSeconds
        pendingName = null; pendingApp = null; pendingSeconds = 0
        if (name == null || secs < 1L) return
        // 超過上限視為背景掛機，直接丟棄（記成上限值一樣會虛胖）
        if (secs > MAX_SESSION_SECONDS) {
            DataRepository.logDetect("丟棄 · ${DataRepository.dbgName(name)} 累積 ${secs}s 超過上限")
            return
        }
        DataRepository.logDetect("寫入 · ${DataRepository.dbgName(name)} ${secs}s（$app）")

        DataRepository.addInteraction(
            InteractionRecord(
                rawSenderName = name,
                appName = app ?: "Unknown",
                isIncoming = false,
                wordCount = 0,
                durationSeconds = secs.toInt()
            )
        )
    }

    override fun onInterrupt() { endTrackingNow() }

    override fun onUnbind(intent: Intent?): Boolean {
        endTrackingNow()
        screenReceiver?.let { runCatching { unregisterReceiver(it) } }
        screenReceiver = null
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        endTrackingNow()
        screenReceiver?.let { runCatching { unregisterReceiver(it) } }
        screenReceiver = null
        super.onDestroy()
    }
}

// ==========================================
// 5. ViewModel
// ==========================================
/**
 * 截圖模式：把畫面上所有聯絡人名字換成假名字，方便截圖、錄影、分享。
 *
 * ⚠️ 只在「顯示」這一層換（ViewModel 提供給畫面的資料），DataRepository 裡的真實資料完全不動，
 *    通知服務照常用真名記錄，備份也是真名。
 * ⚠️ 開啟期間所有「會用名字去改資料」的動作一律暫停（DataRepository.screenshotGuard）——
 *    畫面上拿到的是假名字，拿去改標籤、合併、刪除，會把假名字寫進真實資料。
 * ⚠️ 不存檔：重開 App 自動關閉，避免忘記關掉以為資料壞了。
 * ⚠️ 假名字必須一對一（兩個真人不能拿到同一個假名字），否則統計會把兩個人併成一個。
 */
object ScreenshotMode {
    val enabled = MutableStateFlow(false)
    /** 真名（統一後名稱與群組發言人）→ 假名 */
    @Volatile var mapping: Map<String, String> = emptyMap()

    /**
     * 英文版的假名字池。
     *
     * ⚠️ 截圖模式是拿來做宣傳圖的。英文介面配一串中文假名，
     *    那張圖就不能用在英文市場 —— 翻了介面卻沒翻這裡等於白做。
     * ⚠️ 名字數量要跟中文那組差不多：聯絡人常常好幾百位，
     *    池子太小會一直重複，一看就是假的。
     * ⚠️ 不要用真實名人的名字。
     */
    private val PEOPLE_EN = listOf(
        "Alex", "Sam", "Mia", "Jordan", "Riley", "Ruby", "Chris", "Taylor", "Kevin", "Jamie",
        "Casey", "Zoe", "Morgan", "Robin", "Leo", "Quinn", "Avery", "Nina", "Skyler", "Dana",
        "Amy", "Parker", "Reese", "Jason", "Rowan", "Elliot", "Ivy", "Hayden", "Emery", "Ryan",
        "Sasha", "Blake", "Chloe", "Harper", "Marley", "Emma", "Peyton", "Tatum", "Ben", "Nico",
        "Devon", "Lily", "Charlie", "Frankie", "Tina", "Jesse", "Angie", "Max", "Wren", "Toby"
    )
    private val GROUPS_EN = listOf(
        "Weekend Hikers", "Uni Reunion", "Family Group", "Book Club", "Project Team",
        "Badminton Crew", "Lunch Plans", "Trip Planning", "Committee", "Flatmates",
        "Gym Check-in", "Coffee People", "Board Game Night", "Mum, Dad & Us", "Freshers Group"
    )
    private val SURNAMES_EN = listOf(
        "Chen", "Lin", "Huang", "Chang", "Lee", "Wang", "Wu", "Liu", "Tsai", "Yang",
        "Hsu", "Cheng", "Hsieh", "Kuo", "Hung", "Tseng", "Chiu", "Liao", "Lai", "Chou",
        "Yeh", "Su", "Chuang", "Lu"
    )
    private val GIVEN_EN = listOf(
        "Aiden", "Bella", "Caleb", "Daisy", "Ethan", "Freya", "Gavin", "Hazel", "Ivan", "Jade",
        "Kyle", "Lana", "Milo", "Nora", "Oscar", "Paige", "Quentin", "Rosa", "Silas", "Tessa",
        "Umar", "Vera", "Wyatt", "Xena", "Yusuf", "Zara", "Arlo", "Beth", "Cody", "Delia",
        "Eli", "Fiona", "Gus", "Hana", "Ira", "June", "Kian", "Lena", "Mason", "Nadia",
        "Omar", "Pia", "Rhys", "Sana", "Theo", "Uma", "Vince", "Willa", "Yara", "Zane"
    )

    private val PEOPLE = listOf(
        "小安", "阿哲", "Mia", "品妤", "家豪", "Ruby", "志明", "思涵", "Kevin", "雅婷",
        "柏宇", "Zoe", "宥廷", "怡君", "Leo", "佳穎", "冠廷", "Nina", "子晴", "俊傑",
        "Amy", "承恩", "詠晴", "Jason", "若瑜", "彥廷", "Ivy", "書豪", "欣妤", "Ryan",
        "宜蓁", "明哲", "Chloe", "郁婷", "家瑋", "Emma", "昱辰", "語彤", "Ben", "芷若",
        "宗翰", "Lily", "詩涵", "威廷", "Tina", "偉誠", "安琪", "Max", "雨柔", "峻宇"
    )
    private val GROUPS = listOf(
        "週末爬山團", "大學同學會", "家族群", "讀書會", "專案小組", "羽球揪團", "午餐吃什麼",
        "旅行規劃", "社團幹部", "室友群", "健身打卡", "咖啡同好", "桌遊之夜", "爸媽與我們", "新生群組"
    )

    // ⚠️ 假名字不能帶編號（「明哲 8」）—— 截圖是拿來宣傳的，編號一看就是假的。
    //    聯絡人常常好幾百位，所以用「姓＋名」組合出上千個不重複的全名，
    //    前面先用暱稱，讓排行前幾名看起來最自然。
    private val SURNAMES = listOf(
        "陳", "林", "黃", "張", "李", "王", "吳", "劉", "蔡", "楊",
        "許", "鄭", "謝", "郭", "洪", "曾", "邱", "廖", "賴", "周", "葉", "蘇", "莊", "呂"
    )
    private val GIVEN = listOf(
        "品妤", "家豪", "思涵", "雅婷", "柏宇", "宥廷", "怡君", "佳穎", "冠廷", "子晴",
        "俊傑", "承恩", "詠晴", "若瑜", "彥廷", "書豪", "欣妤", "宜蓁", "明哲", "郁婷",
        "家瑋", "昱辰", "語彤", "芷若", "宗翰", "詩涵", "威廷", "偉誠", "安琪", "雨柔",
        "峻宇", "心怡", "建宏", "婉婷", "志豪", "佩珊", "翊安", "品睿", "采潔", "育綸",
        "政霖", "筱涵", "韋翔", "靜宜", "奕辰", "語喬", "士傑", "亭妤", "宇軒", "沛瑜"
    )
    private val GROUP_HEAD = listOf(
        "大學", "高中", "公司", "社區", "週末", "研究所", "籃球", "登山", "烘焙", "攝影",
        "美食", "旅遊", "專案", "跑步", "露營", "咖啡", "電影", "親子", "寵物", "吉他"
    )
    private val GROUP_TAIL = listOf("同學會", "小群", "揪團", "討論區", "夥伴", "分享團", "聊天室", "俱樂部")
    private val GROUP_HEAD_EN = listOf(
        "Uni", "High School", "Work", "Neighbourhood", "Weekend", "Postgrad", "Basketball",
        "Hiking", "Baking", "Photography", "Food", "Travel", "Project", "Running",
        "Camping", "Coffee", "Film", "Parenting", "Pets", "Guitar"
    )
    private val GROUP_TAIL_EN = listOf(
        " Reunion", " Group", " Crew", " Forum", " Buddies", " Share", " Chat", " Club"
    )

    /**
     * ⚠️ 名字池要**跟著語言切換**，而且不能先算好存成 val ——
     *    L.lang 是可以在執行期改的，by lazy 會在第一次讀取時定住，
     *    切成英文之後還是會吐出中文假名。用 get() 每次重算。
     * ⚠️ 重算的成本是幾千個字串串接，只有開啟截圖模式時才會走到，
     *    不在任何逐筆迴圈裡，可以接受。
     */
    private val PEOPLE_POOL: List<String>
        get() = if (L.isEn)
            (PEOPLE_EN + SURNAMES_EN.flatMap { sn -> GIVEN_EN.map { "$sn $it" } }).distinct()
        else
            (PEOPLE + SURNAMES.flatMap { sn -> GIVEN.map { sn + it } }).distinct()

    private val GROUP_POOL: List<String>
        get() = if (L.isEn)
            (GROUPS_EN + GROUP_HEAD_EN.flatMap { h -> GROUP_TAIL_EN.map { h + it } }).distinct()
        else
            (GROUPS + GROUP_HEAD.flatMap { h -> GROUP_TAIL.map { h + it } }).distinct()

    private fun pick(pool: List<String>, i: Int): String =
        if (i < pool.size) pool[i] else pool[i % pool.size] + "・" + (i / pool.size + 1)

    /** 沒在對照表裡的名字也不能露出真名 */
    fun display(real: String): String =
        if (!enabled.value) real
        else mapping[real] ?: (L.t("聯絡人 ", "Contact ") + (Math.floorMod(real.hashCode(), 900) + 100))

    /**
     * ⚠️ 故意不是 data class。
     *    StateFlow 會用 equals 決定要不要送出新值，data class 的 equals
     *    等於把十幾萬筆紀錄逐筆比一次 —— 每則通知進來都比一次，就是卡頓。
     *    用預設的參考比對：內容有變一定是新物件，沒變一定是同一個物件。
     */
    class Masked(
        val records: List<InteractionRecord>,
        val aliases: Map<String, String>,
        val categories: Map<String, String>
    )

    fun mask(recs: List<InteractionRecord>, al: Map<String, String>, cats: Map<String, String>): Masked {
        val groups = HashSet<String>()
        val all = LinkedHashSet<String>()
        recs.forEach { r ->
            val u = al[r.rawSenderName] ?: r.rawSenderName
            all.add(u)
            if (r.isGroup) groups.add(u)
        }
        all.addAll(cats.keys)
        all.addAll(al.values)
        val map = HashMap<String, String>()
        var p = 0; var g = 0; var n = 0
        // 互動越多排越前面，拿到最自然的暱稱；同樣多的再依雜湊排序，同一份資料每次得到一樣的對照
        val activity = HashMap<String, Int>()
        recs.forEach { r ->
            val u = al[r.rawSenderName] ?: r.rawSenderName
            activity[u] = (activity[u] ?: 0) + 1
        }
        all.sortedWith(compareBy<String>({ -(activity[it] ?: 0) }, { it.hashCode() }, { it })).forEach { u ->
            map[u] = when {
                // ⚠️ 非真人來源要換成「還是會被判定成非真人」的假名字，不然會混進排行
                isNonPersonContact(u) || cats[u] == ContactCategory.SYSTEM.id -> "${++n} 則新訊息"
                u in groups -> pick(GROUP_POOL, g++)
                else -> pick(PEOPLE_POOL, p++)
            }
        }
        recs.mapNotNullTo(HashSet()) { it.subSender }
            .sortedWith(compareBy<String>({ it.hashCode() }, { it }))
            .forEach { s -> if (s !in map) map[s] = pick(PEOPLE_POOL, p++) }
        // 被合併的帳號：「假名（帳號 2）」，帳號與名稱對話框裡才分得出幾個
        val rawMap = HashMap<String, String>()
        val counter = HashMap<String, Int>()
        al.entries.sortedBy { it.key.hashCode() }.forEach { (raw, u) ->
            if (raw != u) {
                val k = (counter[u] ?: 1) + 1
                counter[u] = k
                rawMap[raw] = (map[u] ?: display(u)) + "（帳號 $k）"
            }
        }
        fun rawName(raw: String) = rawMap[raw] ?: map[raw] ?: display(raw)
        mapping = map
        return Masked(
            records = recs.map { r ->
                r.copy(rawSenderName = rawName(r.rawSenderName), subSender = r.subSender?.let { map[it] ?: display(it) })
            },
            aliases = al.entries.associate { rawName(it.key) to (map[it.value] ?: display(it.value)) },
            categories = cats.entries.associate { (map[it.key] ?: display(it.key)) to it.value }
        )
    }
}

class RelateViewModel : ViewModel() {
    val isFirstLaunch = DataRepository.isFirstLaunch
    val screenshotMode = ScreenshotMode.enabled
    fun setScreenshotMode(on: Boolean) { ScreenshotMode.enabled.value = on }

    /**
     * 畫面用的資料。截圖模式關著時原封不動傳遞（同一個物件，快取照常命中）；
     * 開著時換成假名字的版本。
     */
    private val masked = combine(
        DataRepository.interactions, DataRepository.aliases, DataRepository.categories, ScreenshotMode.enabled
    ) { recs, al, cats, on ->
        if (on) ScreenshotMode.mask(recs, al, cats) else ScreenshotMode.Masked(recs, al, cats)
    }.flowOn(Dispatchers.Default).stateIn(
        viewModelScope, SharingStarted.Eagerly,
        ScreenshotMode.Masked(DataRepository.interactions.value, DataRepository.aliases.value, DataRepository.categories.value)
    )
    /**
     * ⚠️ 這三條以前是 combine(masked, ScreenshotMode.enabled)。
     *    masked 本身已經把 enabled 併進去了，再 combine 一次只是讓
     *    每次改暱稱、改標籤都多送一份「內容一樣的新清單」出去，
     *    下游所有 produceState 會整批重算一次（十幾萬筆的排行榜）。
     *    改成 map + 參考比對：真的換了物件才往下送。
     */
    val interactions: StateFlow<List<InteractionRecord>> =
        masked.map { it.records }.distinctUntilChanged { a, b -> a === b }
            .stateIn(viewModelScope, SharingStarted.Eagerly, DataRepository.interactions.value)
    val categories: StateFlow<Map<String, String>> =
        masked.map { it.categories }.distinctUntilChanged { a, b -> a === b }
            .stateIn(viewModelScope, SharingStarted.Eagerly, DataRepository.categories.value)
    val aliases: StateFlow<Map<String, String>> =
        masked.map { it.aliases }.distinctUntilChanged { a, b -> a === b }
            .stateIn(viewModelScope, SharingStarted.Eagerly, DataRepository.aliases.value)
    val availableCategories = DataRepository.availableCategories
    val weekStartDay = DataRepository.weekStartDay
    val chartPaletteId = DataRepository.chartPaletteId
    fun setChartPalette(id: String) = DataRepository.setChartPalette(id)
    val recapEnabled = DataRepository.recapEnabled
    val recapHour = DataRepository.recapHour
    val recapMinute = DataRepository.recapMinute
    val wishes = DataRepository.wishes
    fun addWish(text: String) = DataRepository.addWish(text)
    fun removeWish(ts: Long) = DataRepository.removeWish(ts)
    fun setRecapTime(h: Int, m: Int) = DataRepository.setRecapTime(h, m)
    val themeMode = DataRepository.themeMode
    fun setThemeMode(m: String) = DataRepository.setThemeMode(m)
    val language = DataRepository.language
    fun setLanguage(m: String) = DataRepository.setLanguage(m)
    val pendingRecap = DataRepository.pendingRecap
    val pendingClassify = DataRepository.pendingClassify
    val unclassifiedAlertEnabled = DataRepository.unclassifiedAlertEnabled
    fun setUnclassifiedAlert(on: Boolean) = DataRepository.setUnclassifiedAlert(on)
    fun setRecapEnabled(on: Boolean) = DataRepository.setRecapEnabled(on)

    // 預設看「單週」。預設單日的話，只要今天還沒互動就整片空白，
    // 一開 App 什麼都看不到。
    var timeFilter = MutableStateFlow(DateFilter(FilterType.WEEK, System.currentTimeMillis()))
    // 預設依訊息數排序：停留時間需要無障礙服務，訊息數涵蓋面較廣
    var sortType = MutableStateFlow(SortType.MESSAGES)
    var categoryFilter = MutableStateFlow<ContactCategory?>(null)
    var appFilter = MutableStateFlow<String?>(null)
    var groupFilter = MutableStateFlow(GroupFilter.ALL)

    var contactsSearchQuery = MutableStateFlow("")
    var contactsSortType = MutableStateFlow(ContactSortType.INTERACTIONS)
    var contactsCatFilter = MutableStateFlow<ContactCategory?>(null)
    var contactsAppFilter = MutableStateFlow<String?>(null)

    val autoBackupEnabled = DataRepository.autoBackupEnabled
    val lastAutoBackupTime = DataRepository.lastAutoBackupTime

    fun completeOnboarding() { DataRepository.completeOnboarding() }
    fun setWeekStartDay(day: Int) { DataRepository.setWeekStartDay(day) }
    fun checkAutoBackup(context: Context) { DataRepository.performAutoBackupIfNeeded(context) }
    fun setAutoBackup(enabled: Boolean) { DataRepository.setAutoBackup(enabled) }
    fun restoreAutoBackup(context: Context): Boolean { return DataRepository.restoreAutoBackup(context) }

    /**
     * ⚠️ 這個函式是分析頁效能的關鍵路徑。
     *
     * 舊版每次呼叫都 `Calendar.getInstance()` —— 那會做時區與地區設定查詢並配置物件。
     * 分析頁一次重算會經過 getStreaks、getContributionMap、extraStatsOf、
     * getDailyTrend、getCoverage 等好幾條全表掃描，每條都對五萬多筆各呼叫一次，
     * 等於一次產生數十萬個 Calendar，這就是「分析要跑很久才出來」。
     *
     * 改法有二：
     *  1. Calendar 放 ThreadLocal 重複使用，不再配置（背景執行緒各持一份，安全）
     *  2. 加一格「上一天」快取 —— 紀錄依時間排序，相鄰筆數大多同一天，
     *     絕大部分呼叫會在第一個 if 就回傳
     */
    private val dayCal = ThreadLocal.withInitial { Calendar.getInstance() }
    private val dayLo = ThreadLocal.withInitial { 0L }
    private val dayHi = ThreadLocal.withInitial { -1L }

    private fun startOfDay(ts: Long): Long {
        val lo = dayLo.get()!!
        if (ts >= lo && ts < dayHi.get()!!) return lo
        val c = dayCal.get()!!
        c.timeInMillis = ts
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        val start = c.timeInMillis
        c.add(Calendar.DATE, 1)
        dayLo.set(start)
        dayHi.set(c.timeInMillis)
        return start
    }

    fun getFilteredRecords(records: List<InteractionRecord>, filter: DateFilter): List<InteractionRecord> {
        return when (filter.type) {
            FilterType.SPECIFIC_DAY -> {
                val start = startOfDay(filter.timestamp)
                val end = start + 86_399_999L
                records.filter { it.timestamp in start..end }
            }
            FilterType.WEEK -> {
                val start = getStartOfWeekTimestamp(filter.timestamp, weekStartDay.value)
                val end = getEndOfWeekTimestamp(filter.timestamp, weekStartDay.value)
                records.filter { it.timestamp in start..end }
            }
            FilterType.RANGE -> {
                val start = startOfDay(minOf(filter.timestamp, filter.endTimestamp))
                val end = startOfDay(maxOf(filter.timestamp, filter.endTimestamp)) + 86_399_999L
                records.filter { it.timestamp in start..end }
            }
            FilterType.ALL -> records
        }
    }

    fun getSocialPersona(records: List<InteractionRecord>, filter: DateFilter): SocialPersona {
        val filtered = getFilteredRecords(records, filter)
        if (filtered.isEmpty()) return SocialPersona.ALL_TYPES[0]

        val totalDurSecs = filtered.sumOf { it.durationSeconds.toLong() }
        val totalMsg = filtered.count { it.isIncoming }

        if (totalMsg == 0 && totalDurSecs > 60) return SocialPersona.ALL_TYPES[1]
        if (totalMsg == 0) return SocialPersona.ALL_TYPES[2]

        val avgSecsPerMsg = if (totalMsg > 0) totalDurSecs / totalMsg else totalDurSecs
        return when {
            avgSecsPerMsg > 120 -> SocialPersona.ALL_TYPES[3]
            totalMsg > 50 && avgSecsPerMsg < 15 -> SocialPersona.ALL_TYPES[4]
            totalDurSecs > 1800 && totalMsg < 20 -> SocialPersona.ALL_TYPES[5]
            else -> SocialPersona.ALL_TYPES[6]
        }
    }

    fun getTimeOfDayStats(records: List<InteractionRecord>, filter: DateFilter): List<TimeOfDayStat> {
        val filtered = getFilteredRecords(records, filter)
        if (filtered.isEmpty()) return emptyList()
        var morning = 0; var afternoon = 0; var night = 0
        filtered.forEach {
            val hour = Calendar.getInstance().apply { timeInMillis = it.timestamp }.get(Calendar.HOUR_OF_DAY)
            when (hour) { in 5..11 -> morning++; in 12..17 -> afternoon++; else -> night++ }
        }
        val total = filtered.size.toFloat()
        return listOf(
            // ⚠️ label 同時是**比對用的 key**（下鑽時用 "早晨" 去判斷時段），
            //    所以這裡保持中文，顯示時才翻。改成英文會讓下鑽整個失效。
            TimeOfDayStat("早晨", morning / total, Color(0xFFFCD34D), "05:00 - 11:59"),
            TimeOfDayStat("下午", afternoon / total, Color(0xFF60A5FA), "12:00 - 17:59"),
            TimeOfDayStat("夜晚", night / total, Color(0xFF818CF8), "18:00 - 04:59")
        ).filter { it.percentage > 0 }
    }

    fun getAppUsageStats(records: List<InteractionRecord>, filter: DateFilter): List<AppUsageStat> {
        return getFilteredRecords(records, filter).groupBy { it.appName }.map { (appName, appRecords) ->
            AppUsageStat(
                appName = appName,
                totalDurationSeconds = appRecords.sumOf { it.durationSeconds.toLong() },
                incomingCount = appRecords.count { it.isIncoming }
            )
        }.filter { it.totalDurationSeconds > 0 || it.incomingCount > 0 }
            .sortedByDescending { it.totalDurationSeconds + (it.incomingCount * 5L) }
    }

    fun getCategoryStats(records: List<InteractionRecord>, filter: DateFilter, catsMap: Map<String, String>, currentAliases: Map<String, String>, availableCats: List<ContactCategory>): List<CategoryStat> {
        return getFilteredRecords(records, filter).groupBy {
            val unifiedName = currentAliases[it.rawSenderName] ?: it.rawSenderName
            val catId = catsMap[unifiedName] ?: ContactCategory.OTHER.id
            availableCats.find { c -> c.id == catId } ?: ContactCategory.OTHER
        }.map { (category, catRecords) ->
            CategoryStat(
                category = category,
                totalDurationSeconds = catRecords.sumOf { it.durationSeconds.toLong() },
                incomingCount = catRecords.count { it.isIncoming },
                // 「這個標籤有幾個人」是使用者最常想知道的一件事，但以前完全沒算
                peopleCount = catRecords.mapTo(HashSet()) { currentAliases[it.rawSenderName] ?: it.rawSenderName }.size
            )
        }.filter { it.totalDurationSeconds > 0 || it.incomingCount > 0 }.sortedByDescending { it.totalDurationSeconds }
    }

    /**
     * 唯一的統計建構器。
     * 總覽與排行分頁共用同一套規則，數字才會一致。
     */
    private fun buildStats(
        records: List<InteractionRecord>,
        catsMap: Map<String, String>,
        currentAliases: Map<String, String>,
        availableCats: List<ContactCategory>
    ): List<SenderStat> {
        return records.groupBy { currentAliases[it.rawSenderName] ?: it.rawSenderName }
            .map { (unifiedName, userRecords) ->
                // 舊資料沒有 isCall 欄位，靠 appName 補判斷
                val calls = userRecords.filter { it.isCall || it.isMissedCall || it.appName == "電話" }
                val msgIncoming = userRecords.filter { it.isIncoming && !it.isCall && !it.isMissedCall && it.appName != "電話" }
                val avgWords = if (msgIncoming.isNotEmpty()) msgIncoming.sumOf { it.wordCount } / msgIncoming.size else 0
                val catId = catsMap[unifiedName] ?: ContactCategory.OTHER.id
                val categoryObj = availableCats.find { it.id == catId } ?: ContactCategory.OTHER

                val subSenderCounts = msgIncoming.mapNotNull { it.subSender }
                    .filter { it.isNotBlank() && it != unifiedName }
                    .groupingBy { it }.eachCount()

                SenderStat(
                    unifiedName = unifiedName,
                    recordCount = userRecords.size,
                    incomingCount = userRecords.count { it.isIncoming },
                    msgCount = msgIncoming.size,
                    callCount = calls.size,
                    incomingWords = msgIncoming.sumOf { it.wordCount },
                    avgWordsPerMessage = avgWords,
                    totalDurationSeconds = userRecords.sumOf { it.durationSeconds.toLong() },
                    callDurationSeconds = calls.sumOf { it.durationSeconds.toLong() },
                    appNames = userRecords.map { it.appName }.toSet(),
                    category = categoryObj,
                    isGroup = userRecords.any { it.isGroup },
                    subSenders = subSenderCounts.toList().sortedByDescending { it.second }.toMap()
                )
            }.filter { it.totalDurationSeconds > 0 || it.recordCount > 0 }
    }

    /**
     * 「互動對象」用的排行。
     *
     * ⚠️ 一定要排除系統通知與非真人來源：這份結果會被總覽的 Top 5、
     * 「訊息最多／停留最久」KPI、集中度、關係變化共用。以前沒濾，
     * 於是「新訊息」「串文」這種東西會擠進排行、甚至變成停留最久的第一名。
     *
     * 同時把「正規化後同名」的項目合併（差一個空白或 emoji 的重複聯絡人）。
     */
    fun getDynamicLeaderboard(baseRecords: List<InteractionRecord>, catsMap: Map<String, String>, currentAliases: Map<String, String>, availableCats: List<ContactCategory>): List<SenderStat> {
        val raw = buildStats(baseRecords, catsMap, currentAliases, availableCats)
            .filter { !isExcludedFromStats(it.unifiedName, catsMap) }
        return mergeDuplicateStats(raw)
            .sortedByDescending { it.totalDurationSeconds + (it.incomingCount * 60L) }
    }

    /**
     * 下鑽（點卡片看「是誰」）用的排行。
     *
     * ⚠️ 挑出來的紀錄如果全是通話，一定要走 getCallLeaderboard。
     *    未接來電的來電者常被記成電話號碼、或系統只給「未接來電」四個字，
     *    套一般排行的「非真人」排除規則會整筆消失 ——
     *    概況頁在 v3.45 以前就是這樣：通話統計寫 2 通，
     *    點「點看是誰」卻只列得出 1 個人，另一通憑空不見。
     * ⚠️ 兩頁（概況、分析）都要走這裡。以前只有分析頁修好，
     *    概況頁自己寫一份 getDynamicLeaderboard，於是又漏了一次。
     */
    fun getDrillLeaderboard(
        rs: List<InteractionRecord>, catsMap: Map<String, String>,
        currentAliases: Map<String, String>, availableCats: List<ContactCategory>
    ): List<SenderStat> {
        val allCalls = rs.isNotEmpty() && rs.all { it.isCall || it.isMissedCall || it.appName == "電話" }
        val out = if (allCalls) getCallLeaderboard(rs, catsMap, currentAliases, availableCats)
        else getDynamicLeaderboard(rs, catsMap, currentAliases, availableCats)
        /**
         * ⚠️ 有紀錄卻算不出任何對象，代表全部被「非真人」規則濾掉了。
         *    對使用者來說就是「卡片寫 6 筆，點下去說沒有資料」——
         *    比誠實列出「未顯示來電者」還糟。
         *    這種時候一律退回不做排除的版本，寧可列出看不懂的名字，
         *    也不要讓數字跟名單對不起來。
         */
        return if (out.isEmpty() && rs.isNotEmpty())
            getCallLeaderboard(rs, catsMap, currentAliases, availableCats) else out
    }

    /**
     * 下鑽對話框用：把挑出來的通話依「歸戶後的名字」分組，好列出每一通的時長。
     *
     * ⚠️ 歸戶規則必須跟 getCallLeaderboard 一模一樣（含把抓不到來電者的
     *    改成「未顯示來電者」），否則 key 對不上 SenderStat.unifiedName，
     *    明細就會整段不見。
     */
    fun groupCallsByPerson(
        rs: List<InteractionRecord>, currentAliases: Map<String, String>
    ): Map<String, List<InteractionRecord>> =
        rs.filter { it.isCall || it.isMissedCall || it.appName == "電話" }
            .groupBy {
                val u = currentAliases[it.rawSenderName] ?: it.rawSenderName
                if (u.isBlank() || isNonPersonContact(u)) UNKNOWN_CALLER else u
            }

    /** 通話對象名單：不排除非真人名稱，抓不到來電者的歸成「未顯示來電者」 */
    fun getCallLeaderboard(rs: List<InteractionRecord>, catsMap: Map<String, String>, currentAliases: Map<String, String>, availableCats: List<ContactCategory>): List<SenderStat> {
        val renamed = rs.map { r ->
            val u = currentAliases[r.rawSenderName] ?: r.rawSenderName
            if (u.isBlank() || isNonPersonContact(u)) r.copy(rawSenderName = UNKNOWN_CALLER) else r
        }
        return mergeDuplicateStats(buildStats(renamed, catsMap, currentAliases, availableCats))
            .sortedByDescending { it.callCount }
    }

    /** 名稱正規化後相同就視為同一人（「小明 」與「小明✨」） */
    fun mergeDuplicateStats(stats: List<SenderStat>): List<SenderStat> {
        val byNorm = stats.groupBy { normalizeContactName(it.unifiedName).ifBlank { it.unifiedName } }
        if (byNorm.size == stats.size) return stats
        return byNorm.values.map { group ->
            if (group.size == 1) group[0]
            else {
                // 保留互動最多的那個名字當代表
                val head = group.maxByOrNull { it.incomingCount } ?: group[0]
                head.copy(
                    recordCount = group.sumOf { it.recordCount },
                    incomingCount = group.sumOf { it.incomingCount },
                    msgCount = group.sumOf { it.msgCount },
                    callCount = group.sumOf { it.callCount },
                    incomingWords = group.sumOf { it.incomingWords },
                    totalDurationSeconds = group.sumOf { it.totalDurationSeconds },
                    callDurationSeconds = group.sumOf { it.callDurationSeconds },
                    appNames = group.flatMap { it.appNames }.toSet(),
                    isGroup = group.any { it.isGroup }
                )
            }
        }
    }

    fun getLeaderboard(
        records: List<InteractionRecord>, catsMap: Map<String, String>, currentAliases: Map<String, String>,
        availableCats: List<ContactCategory>, filter: DateFilter, sort: SortType,
        catFilter: ContactCategory?, appFlt: String?, groupFlt: GroupFilter = GroupFilter.ALL
    ): List<SenderStat> {
        val scoped = getFilteredRecords(records, filter).let { if (appFlt != null) it.filter { r -> r.appName == appFlt } else it }
        val baseStats = buildStats(scoped, catsMap, currentAliases, availableCats)

        val filteredByCategory = if (catFilter != null) {
            baseStats.filter { it.category.id == catFilter.id }
        } else {
            // 預設不顯示系統通知，避免佔滿排行
            baseStats.filter { it.category.id != ContactCategory.SYSTEM.id }
        }

        val filteredByGroup = when (groupFlt) {
            GroupFilter.ALL -> filteredByCategory
            GroupFilter.PERSON -> filteredByCategory.filter { !it.isGroup }
            GroupFilter.GROUP -> filteredByCategory.filter { it.isGroup }
        }

        return if (sort == SortType.TIME) {
            filteredByGroup.sortedByDescending { it.totalDurationSeconds }
        } else {
            // 互動頻率＝真正收到的訊息＋通話數
            filteredByGroup.sortedByDescending { it.msgCount + it.callCount }
        }
    }

    /** 星期 x 小時 的互動熱力圖（0=週日） */
    fun getWeekHourHeatmap(records: List<InteractionRecord>, filter: DateFilter): Array<IntArray> {
        val grid = Array(7) { IntArray(24) }
        val cal = Calendar.getInstance()
        getFilteredRecords(records, filter).forEach {
            if (!it.isIncoming && it.durationSeconds <= 0) return@forEach
            cal.timeInMillis = it.timestamp
            val d = cal.get(Calendar.DAY_OF_WEEK) - 1
            val h = cal.get(Calendar.HOUR_OF_DAY)
            if (d in 0..6 && h in 0..23) grid[d][h]++
        }
        return grid
    }

    // ══════════════ 深度分析 ══════════════

    /** 目前篩選對應的時間範圍；「全部」回 null */
    fun rangeOf(filter: DateFilter, weekStart: Int): Pair<Long, Long>? = when (filter.type) {
        FilterType.SPECIFIC_DAY -> startOfDay(filter.timestamp).let { it to it + 86_399_999L }
        FilterType.WEEK -> getStartOfWeekTimestamp(filter.timestamp, weekStart) to getEndOfWeekTimestamp(filter.timestamp, weekStart)
        FilterType.RANGE -> startOfDay(minOf(filter.timestamp, filter.endTimestamp)) to
            (startOfDay(maxOf(filter.timestamp, filter.endTimestamp)) + 86_399_999L)
        FilterType.ALL -> null
    }

    /** 逐日趨勢。「全部」時取最近 30 天，避免圖表被拉到看不清。 */
    fun getDailyTrend(records: List<InteractionRecord>, filter: DateFilter, weekStart: Int): List<TrendPoint> {
        if (records.isEmpty()) return emptyList()
        val range = rangeOf(filter, weekStart)
        val end = range?.second ?: (records.maxOf { it.timestamp })
        val start = range?.first ?: maxOf(records.minOf { it.timestamp }, end - 29L * 86_400_000L)
        val dayStart = startOfDay(start)
        val days = (((startOfDay(end) - dayStart) / 86_400_000L) + 1).toInt().coerceIn(1, 92)

        val dur = LongArray(days)
        val msg = IntArray(days)
        records.forEach { r ->
            val idx = ((startOfDay(r.timestamp) - dayStart) / 86_400_000L).toInt()
            if (idx in 0 until days) {
                dur[idx] += r.durationSeconds.toLong()
                if (r.isIncoming) msg[idx]++
            }
        }
        val cal = Calendar.getInstance()
        return (0 until days).map { i ->
            val ts = dayStart + i * 86_400_000L
            cal.timeInMillis = ts
            TrendPoint("${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.DAY_OF_MONTH)}", ts, dur[i], msg[i])
        }
    }

    /** 本期與「上一個同長度區間」的對比 */
    fun getPeriodDeltas(records: List<InteractionRecord>, filter: DateFilter, weekStart: Int, aliasMap: Map<String, String>): Triple<PeriodDelta, PeriodDelta, PeriodDelta>? {
        val range = rangeOf(filter, weekStart) ?: return null
        val span = range.second - range.first + 1
        val prevStart = range.first - span
        val prevEnd = range.first - 1

        var curDur = 0L; var curMsg = 0L
        var prevDur = 0L; var prevMsg = 0L
        val curPeople = HashSet<String>(); val prevPeople = HashSet<String>()
        records.forEach { r ->
            val name = aliasMap[r.rawSenderName] ?: r.rawSenderName
            when (r.timestamp) {
                in range.first..range.second -> { curDur += r.durationSeconds; if (r.isIncoming) curMsg++; curPeople.add(name) }
                in prevStart..prevEnd -> { prevDur += r.durationSeconds; if (r.isIncoming) prevMsg++; prevPeople.add(name) }
            }
        }
        return Triple(
            PeriodDelta(curDur, prevDur),
            PeriodDelta(curMsg, prevMsg),
            PeriodDelta(curPeople.size.toLong(), prevPeople.size.toLong())
        )
    }

    /**
     * 社交集中度。gini 為基尼係數 x100：0 = 時間平均分給每個人，
     * 100 = 全部集中在一個人身上。
     */
    fun getConcentration(stats: List<SenderStat>): ConcentrationStat {
        val vals = stats.map { it.totalDurationSeconds + it.msgCount * 60L }.filter { it > 0 }.sorted()
        val n = vals.size
        if (n == 0) return ConcentrationStat(0, 0, 0, 0)
        val total = vals.sum().toDouble()
        val desc = vals.reversed()
        val top1 = ((desc[0] / total) * 100).toInt()
        val top3 = ((desc.take(3).sum() / total) * 100).toInt()
        var cum = 0.0
        vals.forEachIndexed { i, v -> cum += (2.0 * (i + 1) - n - 1) * v }
        val gini = if (n > 1 && total > 0) ((cum / (n * total)) * 100).toInt().coerceIn(0, 100) else 0
        return ConcentrationStat(n, top1, top3, gini)
    }

    /**
     * 「每個人的第一次／最後一次／活躍過哪些天」——三份跟日期篩選**完全無關**的索引。
     *
     * ⚠️ 這是效能的關鍵。新出現的人與連續互動各自掃過全表一次，
     *    切一次日期就是兩趟五萬筆。但這三份索引只跟「紀錄」和「別名」有關，
     *    換日期根本不會變，所以用引用比對（===）快取起來共用。
     *    新紀錄進來時 _interactions 會換成新的 List 物件，引用自然對不上，快取就失效重算——
     *    不需要另外維護任何 dirty flag。
     * ⚠️ 統計跑在背景執行緒，洞察頁與排行頁可能同時進來，所以要同步。
     */
    private class FullScan(
        val firstSeen: HashMap<String, Long>,
        val lastSeen: HashMap<String, Long>,
        val daysByPerson: HashMap<String, MutableSet<Long>>
    )

    private var scanRecords: List<InteractionRecord>? = null
    private var scanAlias: Map<String, String>? = null
    private var scanResult: FullScan? = null

    @Synchronized
    private fun fullScan(records: List<InteractionRecord>, aliasMap: Map<String, String>): FullScan {
        val cached = scanResult
        if (cached != null && records === scanRecords && aliasMap === scanAlias) return cached
        val firstSeen = HashMap<String, Long>()
        val lastSeen = HashMap<String, Long>()
        val days = HashMap<String, MutableSet<Long>>()
        records.forEach { r ->
            val name = aliasMap[r.rawSenderName] ?: r.rawSenderName
            val ts = r.timestamp
            val f = firstSeen[name]
            if (f == null || ts < f) firstSeen[name] = ts
            val l = lastSeen[name]
            if (l == null || ts > l) lastSeen[name] = ts
            days.getOrPut(name) { HashSet() }.add(startOfDay(ts))
        }
        val res = FullScan(firstSeen, lastSeen, days)
        scanRecords = records; scanAlias = aliasMap; scanResult = res
        return res
    }

    /** 本期新出現的人，以及已沉寂（超過 14 天沒互動）的人 */
    fun getChurn(records: List<InteractionRecord>, aliasMap: Map<String, String>, filter: DateFilter, weekStart: Int): ChurnStat {
        if (records.isEmpty()) return ChurnStat(emptyList(), emptyList())
        val range = rangeOf(filter, weekStart)
        // ⚠️ 基準是「區間結束日」不是今天。翻到上個月時，
        //    「沉寂了幾天」要以那個月底來算，否則所有人看起來都沉寂很久。
        val now = range?.second ?: System.currentTimeMillis()
        val scan = fullScan(records, aliasMap)
        // ⚠️ 這裡要用 isExcludedFromStats 而不是 isNonPersonContact。
        //    規則認不出的推播來源（銀行、官方帳號…）是靠使用者手動標成「系統通知」處理的，
        //    只查規則的話，標記完它們照樣會出現在「新出現的人」裡。
        val cats = categories.value

        val newcomers = if (range == null) emptyList() else
            scan.firstSeen.entries.asSequence()
                .filter { it.value in range.first..range.second && !isExcludedFromStats(it.key, cats) }
                .sortedBy { it.value }
                .map { it.key }
                .toList().takeLast(20).reversed()

        val dormant = scan.lastSeen.entries
            .mapNotNull { (name, ts) ->
                if (ts > now || isExcludedFromStats(name, cats)) return@mapNotNull null
                val days = ((now - ts) / 86_400_000L).toInt()
                if (days in 14..365) name to days else null
            }
            .sortedByDescending { it.second }
            .take(20)

        return ChurnStat(newcomers, dormant)
    }

    /** 深夜社交佔比（22:00–04:59） */
    fun getNightOwlPct(records: List<InteractionRecord>, filter: DateFilter): Int {
        val f = getFilteredRecords(records, filter)
        if (f.isEmpty()) return 0
        val cal = Calendar.getInstance()
        val night = f.count { cal.timeInMillis = it.timestamp; cal.get(Calendar.HOUR_OF_DAY).let { h -> h >= 22 || h < 5 } }
        return (night * 100) / f.size
    }

    /** 每位聯絡人的連續互動天數（到今天為止） */
    /**
     * 連續互動天數。
     *
     * ⚠️ 連續的「天」必須回頭看完整歷史（否則跨出區間的那幾天會被截斷），
     *    但**基準日要跟著使用者選的區間走**，而且只列出「最後一次互動落在區間內」的人。
     *    舊版一律以今天為基準，所以翻到上個月看到的還是今天的連續天數，完全對不上。
     */
    fun getStreaks(
        records: List<InteractionRecord>, aliasMap: Map<String, String>,
        filter: DateFilter, weekStart: Int
    ): List<Pair<String, Int>> {
        if (records.isEmpty()) return emptyList()
        val range = rangeOf(filter, weekStart)
        val anchor = startOfDay(range?.second ?: System.currentTimeMillis())
        val rangeStart = range?.first ?: 0L

        // 跟「新出現的人」共用同一份索引，不再各掃一次全表
        val byPerson = fullScan(records, aliasMap).daysByPerson
        return byPerson.mapNotNull { (name, days) ->
            // 非真人、或被歸到「系統通知」標籤的都不該出現在連續互動排行
            if (isExcludedFromStats(name, DataRepository.categories.value)) return@mapNotNull null
            // 最後一次互動必須落在這個區間裡，否則這個人跟本期無關
            val last = days.max()
            if (last < startOfDay(rangeStart) || last > anchor) return@mapNotNull null
            var streak = 0
            var cursor = last
            while (days.contains(cursor)) { streak++; cursor -= 86_400_000L }
            if (streak >= 2) name to streak else null
        }.sortedByDescending { it.second }.take(10)
    }

    /** 近 N 週的每日活躍度，用於貢獻圖 */
    /**
     * 活躍密度用的資料。除了次數，也要帶當天「跟幾個人聊過」——
     * 一天 50 則全來自同一個人，跟來自 10 個人，意義完全不同。
     */
    // 活躍密度固定看最近數月，跟日期篩選無關 —— 切日期不該重算。
    // 快取鍵除了紀錄與別名，還要帶「今天」：跨日之後格子要往前推一格。
    private var contribKey: Triple<List<InteractionRecord>?, Map<String, String>?, Long> = Triple(null, null, -1L)
    private var contribResult: List<ContribDay> = emptyList()

    @Synchronized
    fun getContributionMap(
        records: List<InteractionRecord>, aliasMap: Map<String, String>, weeks: Int = 17
    ): List<ContribDay> {
        val today = startOfDay(System.currentTimeMillis())
        val key = Triple(records, aliasMap, today)
        if (contribResult.isNotEmpty() &&
            contribKey.first === records && contribKey.second === aliasMap && contribKey.third == today
        ) return contribResult
        val days = weeks * 7
        val start = today - (days - 1L) * 86_400_000L
        val counts = IntArray(days)
        val people = Array(days) { HashSet<String>() }
        records.forEach { r ->
            val idx = ((startOfDay(r.timestamp) - start) / 86_400_000L).toInt()
            if (idx in 0 until days) {
                counts[idx]++
                val nm = aliasMap[r.rawSenderName] ?: r.rawSenderName
                if (!isNonPersonContact(nm)) people[idx].add(nm)
            }
        }
        val out = (0 until days).map { ContribDay(start + it * 86_400_000L, counts[it], people[it].size) }
        contribKey = key; contribResult = out
        return out
    }

    /**
     * 通話統計（依日期篩選）。
     * ⚠️ 實作一律放 callSummaryOf()，這裡只負責先切日期範圍。
     *    以前這裡有一份完整實作、callSummaryOf 有一份殘缺實作，
     *    而畫面上實際跑的是殘缺的那份 —— 見 callSummaryOf 的註解。
     */
    fun getCallSummary(records: List<InteractionRecord>, filter: DateFilter): CallSummary =
        callSummaryOf(getFilteredRecords(records, filter))

    /** 收到訊息的字數分佈 */
    fun getLengthBuckets(records: List<InteractionRecord>, filter: DateFilter): List<Triple<String, Int, Float>> {
        val msgs = getFilteredRecords(records, filter).filter { it.isIncoming && !it.isCall && it.wordCount > 0 }
        if (msgs.isEmpty()) return emptyList()
        val buckets = intArrayOf(0, 0, 0, 0, 0)
        msgs.forEach {
            val i = when {
                it.wordCount <= 5 -> 0
                it.wordCount <= 15 -> 1
                it.wordCount <= 40 -> 2
                it.wordCount <= 100 -> 3
                else -> 4
            }
            buckets[i]++
        }
        val labels = listOf("1-5 字", "6-15 字", "16-40 字", "41-100 字", "100+ 字")
        val total = msgs.size.toFloat()
        return labels.mapIndexed { i, l -> Triple(l, buckets[i], buckets[i] / total) }
    }

    /** 同時使用多個平台聯絡的人 */
    fun getCrossPlatform(records: List<InteractionRecord>, aliasMap: Map<String, String>): List<Pair<String, Int>> {
        val m = HashMap<String, MutableSet<String>>()
        records.forEach { r ->
            m.getOrPut(aliasMap[r.rawSenderName] ?: r.rawSenderName) { mutableSetOf() }.add(r.appName)
        }
        return m.filter { it.value.size >= 2 }.map { it.key to it.value.size }
            .sortedByDescending { it.second }.take(10)
    }

    /** 本期有互動的天數、最長與目前連續天數 */
    /**
     * ⚠️ 活躍天數必須排除系統通知與非真人來源。
     *
     * 舊版是「這天有任何一筆紀錄就算活躍」—— 但一天裡只要有一則 IG 推播、
     * 一個「11 位新追蹤者」，那天就被算成有互動。
     * 結果就是使用者說的「我的總聊天天數沒那麼多」：數字是對的，但算的不是聊天。
     * 現在只算真人的互動。
     */
    fun getCoverage(
        records: List<InteractionRecord>, filter: DateFilter, weekStart: Int,
        aliasMap: Map<String, String> = emptyMap(), catsMap: Map<String, String> = emptyMap()
    ): CoverageStat {
        if (records.isEmpty()) return CoverageStat(0, 0, 0, 0)
        val range = rangeOf(filter, weekStart)
        val human = records.filter { r ->
            val n = aliasMap[r.rawSenderName] ?: r.rawSenderName
            !isExcludedFromStats(n, catsMap)
        }
        if (human.isEmpty()) return CoverageStat(0, 0, 0, 0)
        val scoped = if (range == null) human else human.filter { it.timestamp in range.first..range.second }
        val activeDays = scoped.map { startOfDay(it.timestamp) }.toSortedSet()
        val totalDays = if (range != null)
            (((startOfDay(range.second) - startOfDay(range.first)) / 86_400_000L) + 1).toInt()
        else if (records.isEmpty()) 0
        else (((startOfDay(human.maxOf { it.timestamp }) - startOfDay(human.minOf { it.timestamp })) / 86_400_000L) + 1).toInt()

        var longest = 0; var run = 0; var prev = -1L
        activeDays.forEach { d ->
            run = if (prev >= 0 && d - prev == 86_400_000L) run + 1 else 1
            if (run > longest) longest = run
            prev = d
        }
        val today = startOfDay(System.currentTimeMillis())
        var current = 0
        var cursor = if (activeDays.contains(today)) today else today - 86_400_000L
        while (activeDays.contains(cursor)) { current++; cursor -= 86_400_000L }
        return CoverageStat(activeDays.size, totalDays.coerceAtLeast(activeDays.size), longest, current)
    }

    fun getGroupSplit(records: List<InteractionRecord>, filter: DateFilter): GroupSplit {
        val f = getFilteredRecords(records, filter)
        var gd = 0L; var pd = 0L; var gm = 0; var pm = 0
        f.forEach {
            if (it.isGroup) { gd += it.durationSeconds; if (it.isIncoming) gm++ }
            else { pd += it.durationSeconds; if (it.isIncoming) pm++ }
        }
        return GroupSplit(gd, pd, gm, pm)
    }

    // ══════════════ 一次算完的資料包 ══════════════
    // 舊版在 composition 期間同步跑十幾次全表掃描（每次都重新 getFilteredRecords），
    // 資料量大時直接凍住畫面。改成一次算完並丟到背景執行緒。

    data class OverviewBundle(
        val appStats: List<AppUsageStat> = emptyList(),
        val timeStats: List<TimeOfDayStat> = emptyList(),
        val persona: SocialPersona = SocialPersona.ALL_TYPES[0],
        val leaderboard: List<SenderStat> = emptyList(),
        val catStats: List<CategoryStat> = emptyList(),
        val heatmap: Array<IntArray> = Array(7) { IntArray(24) },
        val scoped: List<InteractionRecord> = emptyList(),
        // 「構成」類卡片從洞察搬過來，資料也一起搬
        val calls: CallSummary = CallSummary(0, 0, 0, 0L),
        val lengths: List<Triple<String, Int, Float>> = emptyList(),
        val split: GroupSplit = GroupSplit(0L, 0L, 0, 0),
        val extras: ExtraStats = ExtraStats(),
        val ready: Boolean = false
    )

    // 算好的結果留一份在 ViewModel 裡。分頁切走再切回來時，
    // produceState 用它當初始值，畫面直接是上次的內容，不會先空一下再重畫。
    // ⚠️ 只是「不閃空白」，資料仍然會在背景重算並覆蓋，不會拿到過期數字。
    var cachedOverview = OverviewBundle()
        private set
    var cachedInsights = InsightsBundle()
        private set
    var cachedLeader = LeaderBundle()
        private set
    var cachedContacts = ContactsBundle()
        private set

    fun buildOverview(
        records: List<InteractionRecord>, filter: DateFilter, weekStart: Int,
        catsMap: Map<String, String>, aliasMap: Map<String, String>, cats: List<ContactCategory>
    ): OverviewBundle {
        val scoped = getFilteredRecords(records, filter)
        val all = DateFilter(FilterType.ALL)
        return OverviewBundle(
            appStats = getAppUsageStats(scoped, all),
            timeStats = getTimeOfDayStats(scoped, all),
            persona = getSocialPersona(scoped, all),
            leaderboard = getDynamicLeaderboard(scoped, catsMap, aliasMap, cats),
            catStats = getCategoryStats(scoped, all, catsMap, aliasMap, cats),
            heatmap = getWeekHourHeatmap(scoped, all),
            scoped = scoped,
            calls = callSummaryOf(scoped),
            lengths = lengthBucketsOf(scoped),
            split = groupSplitOf(scoped),
            extras = extraStatsOf(scoped, records, filter, weekStart),
            ready = true
        ).also { cachedOverview = it }
    }

    data class ContactInsight(
        val msgCount: Int = 0,
        val words: Long = 0L,
        val avgWords: Int = 0,
        val callCount: Int = 0,
        val missedCalls: Int = 0,
        val callSeconds: Long = 0L,
        val staySeconds: Long = 0L,
        val firstSeen: Long = 0L,
        val lastSeen: Long = 0L,
        val activeDays: Int = 0,
        val spanDays: Int = 0,
        val longestStreak: Int = 0,
        val daysSinceLast: Int = 0,
        val sharePct: Int = 0,
        val rank: Int = 0,
        val totalContacts: Int = 0,
        val topHour: Int = -1,
        val topWeekday: Int = -1,
        val platforms: List<Pair<String, Int>> = emptyList(),
        val weekly: List<Pair<String, Int>> = emptyList(),
        val hourly: Array<HourlyStat> = Array(24) { HourlyStat(it) },
        val ready: Boolean = false
    )

    /**
     * 一次算完單一聯絡人的所有指標。
     * 必須在背景執行緒呼叫：這裡會掃兩次全表（全期間 + 本期）。
     */
    fun buildContactInsight(
        records: List<InteractionRecord>, aliasMap: Map<String, String>,
        unifiedName: String, filter: DateFilter
    ): ContactInsight {
        val mine = records.filter { (aliasMap[it.rawSenderName] ?: it.rawSenderName) == unifiedName }
        if (mine.isEmpty()) return ContactInsight(ready = true)

        val scoped = getFilteredRecords(mine, filter)
        val msgs = scoped.filter { it.isIncoming && !it.isCall && !it.isMissedCall }
        val calls = scoped.filter { it.isCall || it.isMissedCall }
        val words = msgs.sumOf { it.wordCount.toLong() }

        // 排名與佔比都只看目前篩選期間，才跟畫面上其他數字一致
        val allScoped = getFilteredRecords(records, filter)
            .filter { it.isIncoming && !it.isCall && !it.isMissedCall }
        val perContact = allScoped.groupingBy { aliasMap[it.rawSenderName] ?: it.rawSenderName }.eachCount()
        val ordered = perContact.entries.sortedByDescending { it.value }
        val rank = ordered.indexOfFirst { it.key == unifiedName } + 1
        val totalMsgs = allScoped.size

        val cal = Calendar.getInstance()
        fun dayKey(ts: Long): Long {
            cal.timeInMillis = ts
            cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }

        val days = scoped.map { dayKey(it.timestamp) }.distinct().sorted()
        var longest = 0
        var run = 0
        var prev = 0L
        days.forEach { d ->
            run = if (prev != 0L && d - prev == 86_400_000L) run + 1 else 1
            if (run > longest) longest = run
            prev = d
        }

        val hourly = Array(24) { HourlyStat(it) }
        val byWeekday = IntArray(7)
        scoped.forEach { r ->
            cal.timeInMillis = r.timestamp
            val h = cal.get(Calendar.HOUR_OF_DAY)
            if (r.isIncoming && !r.isCall) hourly[h].msgCount += 1
            hourly[h].durationSeconds += r.durationSeconds.toLong()
            if (r.isMissedCall) hourly[h].missedCalls += 1
            byWeekday[cal.get(Calendar.DAY_OF_WEEK) - 1] += 1
        }

        // 近 8 週趨勢刻意不受日期篩選影響，看的是長期關係變化
        val now = System.currentTimeMillis()
        val weekly = (7 downTo 0).map { back ->
            val end = now - back * 604_800_000L
            val start = end - 604_800_000L
            // 八根柱子一根只有三十幾 dp 寬，"This week" 放不下會被切掉
            val label = if (back == 0) L.t("本週", "Now") else "-" + back + "w"
            label to mine.count { it.timestamp in start..end && it.isIncoming && !it.isCall }
        }

        val firstTs = mine.minOf { it.timestamp }
        val lastTs = mine.maxOf { it.timestamp }
        return ContactInsight(
            msgCount = msgs.size,
            words = words,
            avgWords = if (msgs.isNotEmpty()) (words / msgs.size).toInt() else 0,
            callCount = calls.size,
            missedCalls = calls.count { it.isMissedCall },
            callSeconds = calls.filter { !it.isMissedCall }.sumOf { it.durationSeconds.toLong() },
            staySeconds = scoped.filter { !it.isCall && !it.isMissedCall }.sumOf { it.durationSeconds.toLong() },
            firstSeen = firstTs,
            lastSeen = lastTs,
            activeDays = days.size,
            spanDays = (((lastTs - firstTs) / 86_400_000L) + 1).toInt().coerceAtLeast(1),
            longestStreak = longest,
            daysSinceLast = ((dayKey(now) - dayKey(lastTs)) / 86_400_000L).toInt().coerceAtLeast(0),
            sharePct = if (totalMsgs > 0) (msgs.size * 100) / totalMsgs else 0,
            rank = rank,
            totalContacts = ordered.size,
            topHour = hourly.maxByOrNull { it.score }?.takeIf { it.score > 0 }?.hour ?: -1,
            topWeekday = byWeekday.indices.maxByOrNull { byWeekday[it] }?.takeIf { byWeekday[it] > 0 } ?: -1,
            platforms = scoped.groupingBy { it.appName }.eachCount().entries
                .sortedByDescending { it.value }.map { it.key to it.value },
            weekly = weekly,
            hourly = hourly,
            ready = true
        )
    }

    data class LeaderBundle(
        val list: List<SenderStat> = emptyList(),
        val apps: List<String> = emptyList(),
        val ready: Boolean = false
    )

    fun buildLeaderboard(
        records: List<InteractionRecord>, catsMap: Map<String, String>, aliasMap: Map<String, String>,
        cats: List<ContactCategory>, filter: DateFilter, sort: SortType,
        catFlt: ContactCategory?, appFlt: String?, groupFlt: GroupFilter
    ): LeaderBundle = LeaderBundle(
        list = getLeaderboard(records, catsMap, aliasMap, cats, filter, sort, catFlt, appFlt, groupFlt),
        apps = records.map { it.appName }.distinct().sorted(),
        ready = true
    ).also { cachedLeader = it }

    data class ContactsBundle(
        val unifiedNames: List<String> = emptyList(),
        val counts: Map<String, Int> = emptyMap(),
        val contactApps: Map<String, Set<String>> = emptyMap(),
        val apps: List<String> = emptyList(),
        val junk: List<String> = emptyList(),
        val similar: List<List<String>> = emptyList(),
        // 歸戶名 -> 被合併進來的原始名稱，給卡片上的「已合併」標示用。
        // 先算好成 Map，否則每張卡片都要 filter 一次全部名稱。
        val rawByUnified: Map<String, List<String>> = emptyMap(),
        val ready: Boolean = false
    )

    /** @param catsMap 只是拿來當重算依據，內容由 listJunkContacts 直接讀 Repository */
    fun buildContacts(
        records: List<InteractionRecord>, aliasMap: Map<String, String>,
        @Suppress("UNUSED_PARAMETER") catsMap: Map<String, String> = emptyMap()
    ): ContactsBundle {
        val unified = (records.map { aliasMap[it.rawSenderName] ?: it.rawSenderName } + aliasMap.values).distinct()
        val appsOf = HashMap<String, MutableSet<String>>()
        records.forEach { r ->
            appsOf.getOrPut(aliasMap[r.rawSenderName] ?: r.rawSenderName) { mutableSetOf() }.add(r.appName)
        }
        return ContactsBundle(
            unifiedNames = unified,
            counts = records.groupingBy { aliasMap[it.rawSenderName] ?: it.rawSenderName }.eachCount(),
            contactApps = appsOf,
            apps = records.map { it.appName }.distinct().sorted(),
            junk = listJunkContacts(),
            similar = findSimilarGroups(unified),
            rawByUnified = records.map { it.rawSenderName }.distinct()
                .groupBy { aliasMap[it] ?: it },
            ready = true
        ).also { cachedContacts = it }
    }

    data class InsightsBundle(
        val trend: List<TrendPoint> = emptyList(),
        val deltas: Triple<PeriodDelta, PeriodDelta, PeriodDelta>? = null,
        val conc: ConcentrationStat = ConcentrationStat(0, 0, 0, 0),
        val churn: ChurnStat = ChurnStat(emptyList(), emptyList()),
        val nightPct: Int = 0,
        val streaks: List<Pair<String, Int>> = emptyList(),
        val contrib: List<ContribDay> = emptyList(),
        val calls: CallSummary = CallSummary(0, 0, 0, 0L),
        val lengths: List<Triple<String, Int, Float>> = emptyList(),
        val cross: List<Pair<String, Int>> = emptyList(),
        val coverage: CoverageStat = CoverageStat(0, 0, 0, 0),
        val split: GroupSplit = GroupSplit(0L, 0L, 0, 0),
        val extras: ExtraStats = ExtraStats(),
        val persona: SocialPersona = SocialPersona.ALL_TYPES[0],
        // 「時間模式」類卡片從總覽搬過來
        val timeStats: List<TimeOfDayStat> = emptyList(),
        val heatmap: Array<IntArray> = Array(7) { IntArray(24) },
        val ready: Boolean = false
    )

    fun buildInsights(
        records: List<InteractionRecord>, filter: DateFilter, weekStart: Int,
        catsMap: Map<String, String>, aliasMap: Map<String, String>, cats: List<ContactCategory>
    ): InsightsBundle {
        val scoped = getFilteredRecords(records, filter)
        val stats = getDynamicLeaderboard(scoped, catsMap, aliasMap, cats)
        return InsightsBundle(
            trend = getDailyTrend(records, filter, weekStart),
            deltas = getPeriodDeltas(records, filter, weekStart, aliasMap),
            conc = getConcentration(stats),
            churn = getChurn(records, aliasMap, filter, weekStart),
            nightPct = nightPctOf(scoped),
            streaks = getStreaks(records, aliasMap, filter, weekStart),
            contrib = getContributionMap(records, aliasMap),
            calls = callSummaryOf(scoped),
            lengths = lengthBucketsOf(scoped),
            // 「本期有幾個人從多個平台找你」是一個期間問題，要跟隨篩選
            cross = getCrossPlatform(scoped, aliasMap),
            coverage = getCoverage(records, filter, weekStart, aliasMap, catsMap),
            split = groupSplitOf(scoped),
            extras = extraStatsOf(scoped, records, filter, weekStart),
            persona = getSocialPersona(scoped, DateFilter(FilterType.ALL)),
            timeStats = getTimeOfDayStats(scoped, DateFilter(FilterType.ALL)),
            heatmap = getWeekHourHeatmap(scoped, DateFilter(FilterType.ALL)),
            ready = true
        ).also { cachedInsights = it }
    }

    /** 額外的補充統計 */
    data class ExtraStats(
        val avgMsgPerActiveDay: Int = 0,
        val avgDurPerActiveDay: Long = 0L,
        val busiestDayLabel: String = "—",
        val busiestDayCount: Int = 0,
        // 下鑽需要實際日期，label 只是「8/12」這種字串，回推不回去
        val busiestDayStart: Long = 0L,
        val longestSessionSec: Long = 0L,
        val weekdayMsgs: Int = 0,
        val weekendMsgs: Int = 0,
        val avgWordsPerMsg: Int = 0,
        val openedChats: Int = 0
    )

    private fun extraStatsOf(scoped: List<InteractionRecord>, all: List<InteractionRecord>, filter: DateFilter, weekStart: Int): ExtraStats {
        if (scoped.isEmpty()) return ExtraStats()
        val cal = Calendar.getInstance()
        val perDayMsg = HashMap<Long, Int>()
        var weekday = 0; var weekend = 0
        var words = 0L; var msgs = 0
        var longest = 0L
        var opened = 0
        scoped.forEach { r ->
            if (r.isIncoming && !r.isCall) {
                val d = startOfDay(r.timestamp)
                perDayMsg[d] = (perDayMsg[d] ?: 0) + 1
                cal.timeInMillis = r.timestamp
                val dow = cal.get(Calendar.DAY_OF_WEEK)
                if (dow == Calendar.SATURDAY || dow == Calendar.SUNDAY) weekend++ else weekday++
                words += r.wordCount; msgs++
            }
            if (r.durationSeconds > 0) {
                opened++
                if (r.durationSeconds > longest) longest = r.durationSeconds.toLong()
            }
        }
        val activeDays = scoped.map { startOfDay(it.timestamp) }.distinct().size.coerceAtLeast(1)
        val busiest = perDayMsg.maxByOrNull { it.value }
        val label = busiest?.let {
            cal.timeInMillis = it.key
            "${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.DAY_OF_MONTH)}"
        } ?: "—"
        return ExtraStats(
            avgMsgPerActiveDay = msgs / activeDays,
            avgDurPerActiveDay = scoped.sumOf { it.durationSeconds.toLong() } / activeDays,
            busiestDayLabel = label,
            busiestDayCount = busiest?.value ?: 0,
            busiestDayStart = busiest?.key ?: 0L,
            longestSessionSec = longest,
            weekdayMsgs = weekday,
            weekendMsgs = weekend,
            avgWordsPerMsg = if (msgs > 0) (words / msgs).toInt() else 0,
            openedChats = opened
        )
    }

    private fun nightPctOf(scoped: List<InteractionRecord>): Int {
        if (scoped.isEmpty()) return 0
        val cal = Calendar.getInstance()
        val night = scoped.count { cal.timeInMillis = it.timestamp; cal.get(Calendar.HOUR_OF_DAY).let { h -> h >= 22 || h < 5 } }
        return (night * 100) / scoped.size
    }

    /**
     * 通話統計。**這是唯一的實作**，getCallSummary 也走這裡。
     *
     * ⚠️ 以前這個函式只算了總數／接通／未接／總秒數，
     *    incoming、outgoing、unknownDir、timed 四個欄位全部吃預設值 0。
     *    概況頁的通話卡用的就是它，於是：
     *      「對方打來」= incoming - missed = 0 - 6 = **負數** → 被 n>0 濾掉
     *      「我打出去」「分不出方向」= 0 → 也被濾掉
     *    結果比例條永遠 100% 紅、永遠只剩「未接」一個標籤，
     *    平均通話時長也永遠不顯示（timed = 0）。
     *    分析頁另有一份完整實作，兩邊算出來的東西不一樣。
     * ⚠️ 不要再開第二份實作。要改條件就改這裡。
     */
    private fun callSummaryOf(scoped: List<InteractionRecord>): CallSummary {
        val calls = scoped.filter { it.isCall || it.isMissedCall || it.appName == "電話" }
        val missed = calls.count { it.isMissedCall }
        val answered = calls.filter { !it.isMissedCall }
        // 只有真的帶秒數的才能拿來算平均
        val timed = answered.filter { it.durationSeconds > 0 }
        // 未接一定是對方打來；舊資料沒有方向欄位，算進「分不出方向」而不是硬塞給某一邊
        val incoming = calls.count { it.callDirection == 1 || (it.callDirection == 0 && it.isMissedCall) }
        val outgoing = calls.count { it.callDirection == 2 }
        return CallSummary(
            total = calls.size,
            answered = answered.size,
            missed = missed,
            totalSeconds = timed.sumOf { it.durationSeconds.toLong() },
            timed = timed.size,
            incoming = incoming,
            outgoing = outgoing,
            unknownDir = calls.size - incoming - outgoing
        )
    }

    private fun lengthBucketsOf(scoped: List<InteractionRecord>): List<Triple<String, Int, Float>> {
        val msgs = scoped.filter { it.isIncoming && !it.isCall && it.wordCount > 0 }
        if (msgs.isEmpty()) return emptyList()
        val buckets = intArrayOf(0, 0, 0, 0, 0)
        msgs.forEach {
            val i = when {
                it.wordCount <= 5 -> 0
                it.wordCount <= 15 -> 1
                it.wordCount <= 40 -> 2
                it.wordCount <= 100 -> 3
                else -> 4
            }
            buckets[i]++
        }
        val labels = listOf("1-5 字", "6-15 字", "16-40 字", "41-100 字", "100+ 字")
        val total = msgs.size.toFloat()
        return labels.mapIndexed { i, l -> Triple(l, buckets[i], buckets[i] / total) }
    }

    private fun groupSplitOf(scoped: List<InteractionRecord>): GroupSplit {
        var gd = 0L; var pd = 0L; var gm = 0; var pm = 0
        scoped.forEach {
            if (it.isGroup) { gd += it.durationSeconds; if (it.isIncoming) gm++ }
            else { pd += it.durationSeconds; if (it.isIncoming) pm++ }
        }
        return GroupSplit(gd, pd, gm, pm)
    }

    fun getHourlyActivityForContact(records: List<InteractionRecord>, aliases: Map<String, String>, unifiedName: String, filter: DateFilter): Array<HourlyStat> {
        val hourlyData = Array(24) { HourlyStat(it) }
        getFilteredRecords(records, filter).filter { (aliases[it.rawSenderName] ?: it.rawSenderName) == unifiedName }.forEach {
            val hour = Calendar.getInstance().apply { timeInMillis = it.timestamp }.get(Calendar.HOUR_OF_DAY)
            hourlyData[hour].durationSeconds += it.durationSeconds.toLong()
            if (it.isMissedCall) hourlyData[hour].missedCalls += 1
            else if (it.wordCount > 0 || it.isIncoming) hourlyData[hour].msgCount += 1
        }
        return hourlyData
    }

    fun getMissedCallsForContact(records: List<InteractionRecord>, aliases: Map<String, String>, unifiedName: String, filter: DateFilter): Int {
        return getFilteredRecords(records, filter).count { (aliases[it.rawSenderName] ?: it.rawSenderName) == unifiedName && it.isMissedCall }
    }

    fun addNewCategory(label: String, targetUnifiedName: String? = null) {
        // 存的是配色索引，不是色值 —— 換配色時這個新標籤才會跟著變
        // ⚠️ 不能挑到 6 —— 那是「未分類」的虛線樣式，自訂標籤長成那樣會很怪
        val slot = (0..4).random()
        val newCat = ContactCategory(id = UUID.randomUUID().toString(), label = label, colorInt = slot, bgColorInt = slot)
        DataRepository.addCustomCategory(newCat)
        if (targetUnifiedName != null) DataRepository.updateCategory(targetUnifiedName, newCat.id)
    }

    fun setCategory(name: String, categoryId: String) { DataRepository.updateCategory(name, categoryId) }
    fun isGroupName(name: String) = DataRepository.isGroupName(name)
    fun setGroupOverride(name: String, isGroup: Boolean) = DataRepository.setGroupOverride(name, isGroup)
    fun setTimeFilter(filter: DateFilter) { timeFilter.value = filter }
    fun setSortType(type: SortType) { sortType.value = type }
    fun setCategoryFilter(cat: ContactCategory?) { categoryFilter.value = cat }
    fun setAppFilter(app: String?) { appFilter.value = app }
    fun setGroupFilter(g: GroupFilter) { groupFilter.value = g }
    fun setContactsSearch(q: String) { contactsSearchQuery.value = q }
    fun setContactsSort(type: ContactSortType) { contactsSortType.value = type }
    fun setContactsCatFilter(cat: ContactCategory?) { contactsCatFilter.value = cat }
    fun setContactsAppFilter(app: String?) { contactsAppFilter.value = app }
    fun forceRefresh() { DataRepository.loadData() }
    fun clearInteractions(scope: String) { DataRepository.clearInteractions(scope) }
    fun clearInteractionsByDate(timestamp: Long) { DataRepository.clearInteractionsByDate(timestamp) }
    fun previewRange(start: Long, end: Long) = DataRepository.previewRange(start, end)
    fun clearInteractionsInRange(start: Long, end: Long, keep: Set<String>) =
        DataRepository.clearInteractionsInRange(start, end, keep)
    fun mergeContact(rawName: String, unifiedName: String) { DataRepository.setAlias(rawName, unifiedName) }
    fun mergeContacts(rawNames: List<String>, unifiedName: String) = DataRepository.mergeInto(rawNames, unifiedName)
    fun renameContact(oldName: String, newName: String) = DataRepository.renameContact(oldName, newName)
    fun unmergeAccount(rawName: String) = DataRepository.unmergeAccount(rawName)
    val lastCleanupRemoved = DataRepository.lastCleanupRemoved
    val wordFreq = DataRepository.wordFreq
    val wordDays = DataRepository.wordDays
    val wordDaysSince = DataRepository.wordDaysSince
    fun clearWordFreq() = DataRepository.clearWordFreq()
    fun purgeJunkWords() = DataRepository.purgeJunkWords()
    fun previewJunkWords() = DataRepository.previewJunkWords()
    fun purgeWords(words: Set<String>) = DataRepository.purgeWords(words)
    val lastWordPurge = DataRepository.lastWordPurge
    val wordSenders: StateFlow<Map<String, Map<String, Int>>> =
        combine(DataRepository.wordSenders, masked) { ws, _ ->
            if (!ScreenshotMode.enabled.value) ws
            else ws.mapValues { (_, senders) ->
                senders.entries.groupBy({ ScreenshotMode.display(it.key) }, { it.value }).mapValues { it.value.sum() }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, DataRepository.wordSenders.value)
    fun retagSystemContacts() = DataRepository.retagSystemContacts()
    fun previewRetagTargets() = DataRepository.previewRetagTargets()
    val debugLog = DataRepository.debugLog
    fun clearDetectLog() = DataRepository.clearDetectLog()
    val lastServiceBeat = DataRepository.lastServiceBeat
    fun readLastCrash() = DataRepository.readLastCrash()
    val lastErrorTag = DataRepository.lastErrorTag
    fun recordError(tag: String, e: Throwable) = DataRepository.recordError(tag, e)
    fun clearLastCrash() = DataRepository.clearLastCrash()
    fun setCategories(names: Collection<String>, categoryId: String) = DataRepository.updateCategories(names, categoryId)
    fun updateCategoryMeta(id: String, label: String, colorInt: Int, bgColorInt: Int) = DataRepository.updateCategoryMeta(id, label, colorInt, bgColorInt)
    fun deleteCategory(id: String) = DataRepository.deleteCategory(id)
    fun moveCategory(id: String, delta: Int) = DataRepository.moveCategory(id, delta)
    fun addCategory(label: String, colorInt: Int, bgColorInt: Int) {
        val name = label.trim()
        if (name.isEmpty()) return
        DataRepository.addCustomCategory(ContactCategory(UUID.randomUUID().toString(), name, colorInt, bgColorInt))
    }
    fun deleteContacts(names: Set<String>) = DataRepository.deleteContactsWithTrash(names)
    val blockedNames: StateFlow<Set<String>> =
        combine(DataRepository.blockedNames, masked) { b, _ ->
            if (ScreenshotMode.enabled.value) b.mapTo(LinkedHashSet()) { ScreenshotMode.display(it) } else b
        }.stateIn(viewModelScope, SharingStarted.Eagerly, DataRepository.blockedNames.value)
    val sectionOrder = DataRepository.sectionOrder
    val hiddenSections = DataRepository.hiddenSections
    fun setSectionOrder(ids: List<String>) = DataRepository.setSectionOrder(ids)
    fun toggleSectionHidden(id: String) = DataRepository.toggleSectionHidden(id)
    fun resetSections() = DataRepository.resetSections()
    fun resurrectedNames() = DataRepository.resurrectedNames()
    fun blockName(n: String) = DataRepository.blockName(n)
    fun sameKindNames(n: Collection<String>) = DataRepository.sameKindNames(n)
    fun forgetDeleted(n: String) = DataRepository.forgetDeleted(n)
    fun unblockName(n: String) = DataRepository.unblockName(n)
    fun listTrash() = DataRepository.listTrash().let { list ->
        if (ScreenshotMode.enabled.value) list.map { it.copy(label = L.t("已刪除的紀錄", "Deleted records")) } else list
    }
    fun restoreTrashNames(file: String, names: Set<String>) = DataRepository.restoreTrashNames(file, names)
    fun restoreTrash(f: String) = DataRepository.restoreTrash(f)
    fun purgeTrash(f: String) = DataRepository.purgeTrash(f)
    fun peekTrash(f: String) = DataRepository.peekTrash(f).let { list ->
        if (ScreenshotMode.enabled.value) list.map { it.copy(first = ScreenshotMode.display(it.first)) } else list
    }
    fun listJunkContacts() = DataRepository.listJunkContacts().let { list ->
        if (ScreenshotMode.enabled.value) list.map { ScreenshotMode.display(it) } else list
    }
    val junkIgnored: StateFlow<Set<String>> =
        combine(DataRepository.junkIgnored, masked) { k, _ ->
            if (ScreenshotMode.enabled.value) k.mapTo(LinkedHashSet()) { ScreenshotMode.display(it) } else k
        }.stateIn(viewModelScope, SharingStarted.Eagerly, DataRepository.junkIgnored.value)
    fun ignoreJunk(names: Collection<String>) = DataRepository.ignoreJunk(names)
    fun unignoreJunk(name: String) = DataRepository.unignoreJunk(name)
    val undoAvailable = DataRepository.undoAvailable
    val undoLabel = DataRepository.undoLabel
    fun undoLastDestructive() = DataRepository.undoLastDestructive()
    fun refreshUndoState() = DataRepository.refreshUndoState()
    val cloudBackupUri = DataRepository.cloudBackupUri
    val cloudBackupLast = DataRepository.cloudBackupLast
    val cloudBackupInterval = DataRepository.cloudBackupInterval
    val cloudBackupLocation = DataRepository.cloudBackupLocation
    val cloudBackupAccount = DataRepository.cloudBackupAccount
    fun setCloudBackupAccount(a: String?) = DataRepository.setCloudBackupAccount(a)
    fun setCloudBackupInterval(days: Int) = DataRepository.setCloudBackupInterval(days)
    fun bindCloudBackup(context: Context, uri: Uri) = DataRepository.bindCloudBackup(context, uri)
    fun unbindCloudBackup(context: Context) = DataRepository.unbindCloudBackup(context)
    fun backupToCloudNow(context: Context) = DataRepository.writeCloudBackup(context)
    fun deleteRecordsByIds(ids: Set<String>) = DataRepository.deleteRecordsByIds(ids)
    fun findSimilarGroups(names: List<String>) = DataRepository.findSimilarGroups(names)
    fun countAbnormalRecords() = DataRepository.countAbnormalRecords()
    fun removeAbnormalRecords() = DataRepository.removeAbnormalRecords()
    fun buildShareBackupIntent(context: Context) = DataRepository.buildShareBackupIntent(context)
    fun exportBackup() = DataRepository.exportBackupString()
    fun importBackup(str: String) = DataRepository.importBackupString(str)
}

fun getDeviceUsageTimeSec(context: Context, filter: DateFilter, weekStartDay: Int, allRangeStart: Long = 0L): Long {
    if (!hasUsageStatsPermission(context)) return 0L
    val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return 0L
    val (start, end) = when (filter.type) {
        FilterType.SPECIFIC_DAY -> {
            val s = Calendar.getInstance().apply {
                timeInMillis = filter.timestamp
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            s to (s + 86_399_999L)
        }
        FilterType.WEEK -> getStartOfWeekTimestamp(filter.timestamp, weekStartDay) to getEndOfWeekTimestamp(filter.timestamp, weekStartDay)
        FilterType.RANGE -> {
            val cal = Calendar.getInstance()
            fun dayStart(t: Long) = cal.apply {
                timeInMillis = t
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            dayStart(minOf(filter.timestamp, filter.endTimestamp)) to
                (dayStart(maxOf(filter.timestamp, filter.endTimestamp)) + 86_399_999L)
        }
        // 「全部」以最早一筆紀錄為起點
        FilterType.ALL -> {
            if (allRangeStart <= 0L) return 0L
            allRangeStart to System.currentTimeMillis()
        }
    }
    if (end <= start) return 0L

    return runCatching {
        // 注意：`a ?: 0L / 1000L` 會因為 `/` 優先序較高而只套用在預設值上，
        // 導致回傳毫秒卻被當成秒。務必先取值再除。
        val aggregated = usm.queryAndAggregateUsageStats(start, end)
        val totalMs = aggregated?.values?.sumOf { it.totalTimeInForeground } ?: 0L
        totalMs / 1000L
    }.getOrDefault(0L)
}

fun hasUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    return mode == AppOpsManager.MODE_ALLOWED
}

// ==========================================
// 6. UI 視圖層
// ==========================================
class MainActivity : ComponentActivity() {
    // ⚠️ App 已經開著時點通知不會走 onCreate，只會進這裡 ——
    //    少了這個，App 在背景時點回顧通知只會把 App 叫到前景，彈窗不會出現。
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(DailyRecap.EXTRA_OPEN_RECAP, false)) {
            DataRepository.pendingRecap.value = true
        }
        if (intent.getBooleanExtra(DailyRecap.EXTRA_OPEN_BACKUP, false)) DataRepository.pendingBackup.value = true
        if (intent.getBooleanExtra(DailyRecap.EXTRA_OPEN_CLASSIFY, false)) {
            DataRepository.pendingClassify.value = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // ⚠️ 要在 super.onCreate 之前換回一般主題。
        //    Manifest 上掛的是 Theme.RelateStats.Launch（墨藍底 + 記號），
        //    那是給冷啟動那幾百毫秒用的；不換回來的話整個 App 的視窗底色
        //    都會是墨藍，Compose 還沒畫到的地方會透出深色。
        setTheme(R.style.Theme_RelateStats)
        super.onCreate(savedInstanceState)

        /**
         * 無邊框（edge-to-edge）。
         *
         * ⚠️ 不要再用 window.statusBarColor / navigationBarColor ——
         *    Android 15 已經淘汰這兩個參數，Play Console 會把它列進
         *    「下次發布版本前應處理的問題」。它們在 15 以上也不再有效果。
         * ⚠️ 也不能只靠 targetSdk 35 以上的系統預設無邊框：那只在 Android 15
         *    以上生效，14 以下的使用者看到的還是有邊框的版本 ——
         *    Play 的另一則警告（「可能不會向所有使用者顯示無邊框畫面」）就是在講這個。
         *    enableEdgeToEdge() 會一路往回相容到 minSdk。
         * ⚠️ 兩條系統列都給透明 scrim，維持原本「系統列透出畫面底色」的外觀。
         *    畫面內容是靠 Scaffold 的 contentWindowInsets、systemBarsPadding()
         *    與 safeDrawingPadding() 避開系統列的，那些已經寫在各頁了，
         *    不要為了這個改回 fitsSystemWindows。
         * ⚠️ 要在 setContent 之前呼叫。
         * ⚠️ **androidx.activity 的版本會影響 Play 的警告。**
         *    1.8.x 的 enableEdgeToEdge 內部是直接寫 window.statusBarColor／
         *    navigationBarColor，那兩個在 Android 15 已淘汰 ——
         *    所以就算這裡改用了 enableEdgeToEdge，Play 掃出來的還是
         *    「使用已淘汰的無邊框 API」，警告不會消。
         *    1.10.1 起改成在 API 35 以上走新的路徑，警告才會清掉。
         *    **不要把 androidx.activity 降回去。**
         */
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )

        // 每晚回顧與「服務被關掉」提醒。
        // ⚠️ 排程要每次啟動都做 —— AlarmManager 的錳鐘會被「強制停止」清掉，
        //    只靠開機廣播補不回來。重複排同一個 PendingIntent 不會累加。
        DailyRecap.ensureChannels(this)
        DailyRecap.schedule(this)
        if (Build.VERSION.SDK_INT >= 33) {
            runCatching {
                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7701)
                }
            }
        }

        // 系統列圖示的亮暗：這裡只給起始值，之後跟著深淺模式走（見下面的 SideEffect）。
        // ⚠️ 顏色不要在這裡設，無邊框交給上面的 enableEdgeToEdge()。
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        DataRepository.installCrashReporter(applicationContext)
        DataRepository.init(applicationContext)
        if (intent?.getBooleanExtra(DailyRecap.EXTRA_OPEN_RECAP, false) == true) {
            DataRepository.pendingRecap.value = true
        }
        if (intent?.getBooleanExtra(DailyRecap.EXTRA_OPEN_BACKUP, false) == true) DataRepository.pendingBackup.value = true
        if (intent?.getBooleanExtra(DailyRecap.EXTRA_OPEN_CLASSIFY, false) == true) {
            DataRepository.pendingClassify.value = true
        }
        setContent {
            // ⚠️ 以前是空的 MaterialTheme{}，等於整包吃 Material3 預設的紫色配色 ——
            //    導覽列選中的膠囊、Checkbox、TextButton 文字、輸入框游標全都是紫的，
            //    跟 App 自己的藍完全對不起來。這就是「色調不統一」最大的來源。
            // 外觀：跟隨系統／淺色／深色。⚠️ 要在組合裡讀，切換時才會重畫。
            val mode by DataRepository.themeMode.collectAsState()
            val sysDark = isSystemInDarkTheme()
            val dark = when (mode) {
                "dark" -> true
                "light" -> false
                else -> sysDark
            }
            AppColors.darkState.value = dark
            // 深色底配深色系統列圖示會看不見
            // ⚠️ 開場畫面是墨藍底，期間一律用白色圖示。只能在這一處決定 ——
            //    以前開場畫面自己也設一份，這個 SideEffect 重跑時就把它蓋回深色。
            val splashDone by DataRepository.splashDone.collectAsState()
            // ⚠️ lightBars 要在 SideEffect **外面**算。寫在裡面的話這一層沒有讀到
            //    splashDone，它變了也不會重組，圖示就永遠停在白色。
            val lightBars = !dark && splashDone
            val view = LocalView.current
            SideEffect {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = lightBars
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = lightBars
                // ⚠️ 視窗底色也要跟著深淺模式。主題是固定的淺色，
                //    深色模式下畫面還沒組好的瞬間（啟動、旋轉重建）會閃一片白。
                window.setBackgroundDrawable(ColorDrawable(AppColors.Background.toArgb()))
            }
            MaterialTheme(colorScheme = appColorScheme()) {
                Surface(color = AppColors.Background, modifier = Modifier.fillMaxSize()) {
                    RelateStatsApp()
                    // 有新版時由 Play 跳出更新提示；更新之後跳出「這一版改了什麼」。
                    // 兩者都不會讓 App 連網，詳見各自的註解。
                    // ⚠️ 兩者都會開彈窗，要等開場播完才掛上去（見 splashDone 的註解）。
                    if (splashDone) {
                        InAppUpdateWatcher()
                        WhatsNewGate()
                    }
                    // ⚠️ 要放在最後 —— 它是蓋在整個畫面上的一層，先畫的會被壓在下面。
                    //    但這只對同一個視窗裡的東西有效，蓋不住 Dialog。
                    LaunchSplash()
                }
            }
        }
    }
}

/** 開場畫面停留多久（不含淡出）。再長會變成擋路，再短就看不清楚。 */
private const val SPLASH_MS = 1100L
private const val SPLASH_FADE_MS = 280

/**
 * 開場畫面：墨藍底、記號、標語、一條進度條。
 *
 * ⚠️ **這一層不是在等資料。** DataRepository.init() 在 setContent 之前就跑完了，
 *    真正的冷啟動等待是由系統啟動畫面（values-v31 那張，同樣是墨藍底＋記號）蓋掉的。
 *    這一層是接在它後面的品牌畫面 —— 底色與記號刻意跟系統那張一模一樣，
 *    看起來才像同一張畫面長出文字與進度條，而不是閃兩次。
 * ⚠️ 所以進度條跑的是時間，不是進度。**不要**在上面寫「載入中」「整理資料中」，
 *    那是假的。底下那句是產品標語，它是真的。
 * ⚠️ 系統關掉動畫時（開發者選項的動畫比例 0，或無障礙的「移除動畫」）整個跳過。
 *    那個開關的意思就是「不要給我看這些」。
 * ⚠️ 記號的大小與位置要跟系統那張對得起來，不然交接時會突然縮放一下：
 *    Android 12 以上系統把圖示畫成 288dp、放在正中央；11 以下是
 *    launch_background.xml 裡的 128dp。文字往下掛，不能把記號往上推。
 * ⚠️ 期間系統列圖示要是白的，由 setContent 裡的 SideEffect 統一處理，不要在這裡設。
 * ⚠️ 進度條用白色不用配色的 accent：accent 會跟著使用者選的圖表配色換，
 *    不保證每一組在墨藍底上都看得見。
 */
@Composable
fun LaunchSplash() {
    val view = LocalView.current
    var show by remember {
        val animOff = runCatching {
            android.provider.Settings.Global.getFloat(
                view.context.contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
        mutableStateOf(!DataRepository.splashDone.value && !animOff)
    }
    var target by remember { mutableStateOf(0f) }
    val p by animateFloatAsState(target, tween(SPLASH_MS.toInt() - 150, easing = FastOutSlowInEasing), label = "splash")

    LaunchedEffect(Unit) {
        if (!show) {
            DataRepository.splashDone.value = true
            return@LaunchedEffect
        }
        target = 1f
        delay(SPLASH_MS)
        show = false
    }
    // 時間到或使用者點掉都走這裡：等淡出完才放行彈窗
    LaunchedEffect(show) {
        if (!show) {
            delay(SPLASH_FADE_MS.toLong())
            DataRepository.splashDone.value = true
        }
    }

    AnimatedVisibility(visible = show, enter = fadeIn(tween(0)), exit = fadeOut(tween(SPLASH_FADE_MS))) {
        val ink = Color(0xFF0F172A)
        Box(
            modifier = Modifier.fillMaxSize().background(ink)
                // 點一下就跳過。不要有漣漪 —— 整片畫面亮一下很醜。
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    show = false
                },
            contentAlignment = Alignment.Center
        ) {
            val mark = if (Build.VERSION.SDK_INT >= 31) 288.dp else 128.dp
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.requiredSize(mark)
            )
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.weight(1f))
                // 下半部從正中央開始。最大的圓半徑是 18/108，再留 32dp 的空隙
                Column(
                    modifier = Modifier.weight(1f).padding(top = mark / 6 + 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.width(168.dp).height(3.dp)
                            .clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.16f))
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(p).fillMaxHeight()
                            .clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.9f)))
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        L.t(PRODUCT_TAGLINE, "See who your time actually goes to"),
                        fontSize = T.Label, color = Color.White.copy(alpha = 0.6f),
                        letterSpacing = 1.5.sp, maxLines = 1, softWrap = false
                    )
                }
            }
        }
    }
}

/** 把 App 自己的色票交給 Material3，內建元件才不會用預設的紫 */
@Composable
fun appColorScheme(): ColorScheme {
    val accent = AppColors.ActiveBlue
    val brand = AppColors.BrandPrimary
    // secondaryContainer 就是導覽列選中膠囊的底色
    return if (AppColors.darkState.value) {
        darkColorScheme(
            primary = accent, onPrimary = AppColors.OnTint,
            primaryContainer = accent.copy(alpha = 0.22f), onPrimaryContainer = accent,
            secondary = brand, onSecondary = AppColors.OnTint,
            secondaryContainer = accent.copy(alpha = 0.22f), onSecondaryContainer = accent,
            tertiary = accent, onTertiary = AppColors.OnTint,
            background = AppColors.Background, onBackground = AppColors.TextPrimary,
            surface = AppColors.Surface, onSurface = AppColors.TextPrimary,
            surfaceVariant = AppColors.SurfaceAlt, onSurfaceVariant = AppColors.TextSecondary,
            outline = AppColors.BorderStrong, outlineVariant = AppColors.BorderLight,
            error = AppColors.WorkText, onError = AppColors.OnTint
        )
    } else {
        lightColorScheme(
            primary = accent, onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.14f), onPrimaryContainer = accent,
            secondary = brand, onSecondary = Color.White,
            secondaryContainer = accent.copy(alpha = 0.14f), onSecondaryContainer = accent,
            tertiary = accent, onTertiary = Color.White,
            background = AppColors.Background, onBackground = AppColors.TextPrimary,
            surface = AppColors.Surface, onSurface = AppColors.TextPrimary,
            surfaceVariant = AppColors.SurfaceAlt, onSurfaceVariant = AppColors.TextSecondary,
            outline = AppColors.BorderStrong, outlineVariant = AppColors.BorderLight,
            error = AppColors.WorkText, onError = Color.White
        )
    }
}

/** 這天 vs 前一天的差：(文字, 方向) 方向 1 多、-1 少、0 一樣或前一天沒有 */
private fun recapDelta(cur: Long, prev: Long, prevLabel: String, fmt: (Long) -> String): Pair<String, Int> = when {
    prev == 0L && cur == 0L -> L.t("跟${prevLabel}一樣", "Same as ${prevLabel}") to 0
    prev == 0L -> L.t("${prevLabel}沒有", "Nothing ${prevLabel}") to 0
    cur == prev -> L.t("跟${prevLabel}一樣", "Same as ${prevLabel}") to 0
    cur > prev -> ("+" + fmt(cur - prev)) to 1
    else -> ("−" + fmt(prev - cur)) to -1
}

/**
 * 洞察句：事實在 DailyRecap 算好，句子在這裡組。
 * ⚠️ d 是「今天／這天」，翻到過去某一天的時候不能寫死「今天」。
 */
private fun insightText(ins: DailyRecap.Insight, d: String): String = when (ins.kind) {
    1 -> L.t("${ins.name} 一個人就佔了${d}的 ${ins.n}%", "${ins.name} alone is ${ins.n}% of ${d}")
    2 -> L.t("${d}有 ${ins.n} 個人是這週第一次聊到", "${ins.n} people you had not talked to all week")
    3 -> L.t("連續 ${ins.n} 天都跟 ${ins.name} 聊", "${ins.n} days in a row with ${ins.name}")
    4 -> L.t("${d} ${ins.n}% 的互動在 18:00 之後", "${ins.n}% of ${d} happened after 6 PM")
    else -> if (ins.n >= 0) L.t("${d}聊到的人比平常多 ${ins.n} 位", "${ins.n} more people than usual ${d}")
            else L.t("${d}聊到的人比平常少 ${-ins.n} 位", "${-ins.n} fewer people than usual ${d}")
}

/** 標頭那句話：用訊息量跟前一天比，給一個有溫度的總結，而不是再重複一次數字 */
private fun recapHeadline(r: DailyRecap.RecapStat, isToday: Boolean): String {
    val d = if (isToday) L.t("今天", "today") else L.t("這天", "that day")
    val p = if (isToday) L.t("昨天", "yesterday") else L.t("前一天", "the day before")
    val y = r.yMsgs
    return when {
        y == 0 -> L.t("${d}跟 ${r.people} 個人有互動", "You were in touch with ${r.people} people ${d}")
        r.msgs >= y * 1.3 -> L.t("${d}比${p}熱鬧不少", "A lot busier ${d} than ${p}")
        r.msgs >= y * 1.05 -> L.t("${d}比${p}多聊了一些", "A bit more chatting ${d} than ${p}")
        r.msgs <= y * 0.7 -> L.t("${d}比${p}安靜許多", "Much quieter ${d} than ${p}")
        r.msgs <= y * 0.95 -> L.t("${d}比${p}少聊了一點", "A little quieter ${d} than ${p}")
        else -> L.t("${d}跟${p}差不多熱絡", "About as busy ${d} as ${p}")
    }
}

/**
 * 每日報告的概要。
 *
 * 版面由上而下：彩色標頭（日期切換＋總結一句＋主數字）→ 聊最多的五個人 →
 * 聊天對象的關係分布 → 這天的節奏（24 小時長條）→ 三張數字卡（各自跟前一天比）。
 * ⚠️ 順序是刻意的：打開第一眼要看到「人」，不是三個第一眼無感的數字。
 *    數字卡還在，只是降到最後 —— 它的用途是回頭對照，不是當開場白。
 * ⚠️ 顏色全部取自目前的圖表配色（brand／accent／colors／tags），換配色時這裡會一起換。
 * ⚠️ 高度上限是螢幕的 78%，內容區自己捲動 —— 不設上限時，資料多的日子會把卡片撐到螢幕底，
 *    「看完整報告」就跟系統導覽列疊在一起。
 * ⚠️ 關掉（✕、點外面、按返回、按「看完整報告」）一律帶到分析頁的「這一天」。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RecapDialog(day: Long, onDayChange: (Long) -> Unit, onClose: () -> Unit) {
    val pal = AppColors.Chart
    val todayStart = remember { startOfDayMs(System.currentTimeMillis()) }
    val isToday = day >= todayStart
    val earliest = remember {
        DataRepository.interactions.value.minOfOrNull { it.timestamp }?.let { startOfDayMs(it) } ?: todayStart
    }
    val recap = remember(day) { DailyRecap.buildRecap(day + 12 * 3_600_000L) }
    val dateText = remember(day, L.isEn) {
        (if (L.isEn) SimpleDateFormat("EEEE, MMMM d", Locale.US) else SimpleDateFormat("M 月 d 日 EEEE", Locale.TAIWAN)).format(Date(day))
    }
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.78f).dp
    // ⚠️ 英文是接在句子中間用的（"Same as yesterday"），所以小寫
    val prevLabel = if (isToday) L.t("昨天", "yesterday") else L.t("前一天", "the day before")
    val d = if (isToday) L.t("今天", "today") else L.t("這天", "that day")
    fun shift(days: Int) {
        val c = Calendar.getInstance().apply { timeInMillis = day; add(Calendar.DATE, days) }
        onDayChange(startOfDayMs(c.timeInMillis))
    }
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            // ⚠️ decorFitsSystemWindows = false 才拿得到系統列的邊界；再加 safeDrawingPadding()
            //    與額外的下邊距，卡片底緣一定會停在導覽列上方。
            modifier = Modifier.fillMaxSize().safeDrawingPadding()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
            contentAlignment = Alignment.Center
        ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().heightIn(max = maxH)
                .clip(RoundedCornerShape(28.dp)).background(AppColors.Surface)
        ) {
            // ── 標頭 ──
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(pal.brand, pal.accent)))
                    .padding(start = 18.dp, end = 10.dp, top = 12.dp, bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(end = 40.dp)) {
                    Text(if (isToday) L.t("今日互動報告", "Today's report") else L.t("每日互動報告", "Daily report"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f), letterSpacing = 1.sp)
                    // 日期切換：‹ 前一天　日期　後一天 ›
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        val canPrev = day > earliest
                        Text("‹", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = if (canPrev) 0.95f else 0.3f),
                            modifier = Modifier.clip(CircleShape).clickable(enabled = canPrev) { shift(-1) }
                                .padding(horizontal = 8.dp))
                        Text(dateText, fontSize = T.Label, fontWeight = FontWeight.Bold, color = Color.White,
                            maxLines = 1, softWrap = false)
                        Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = if (!isToday) 0.95f else 0.3f),
                            modifier = Modifier.clip(CircleShape).clickable(enabled = !isToday) { shift(1) }
                                .padding(horizontal = 8.dp))
                        if (!isToday) {
                            Text(L.t("回今天", "Today"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = pal.brand,
                                maxLines = 1, softWrap = false,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.9f))
                                    .clickable { onDayChange(todayStart) }.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (recap == null) {
                        Text(L.t("${d}很安靜", "A quiet ${d}"), fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    } else {
                        Text(recapHeadline(recap, isToday), fontSize = 18.sp, fontWeight = FontWeight.Black,
                            color = Color.White, lineHeight = 24.sp)
                        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 2.dp)) {
                            Text("${recap.msgs}", fontSize = 34.sp, fontWeight = FontWeight.Black,
                                color = Color.White, maxLines = 1, softWrap = false)
                            Text(L.t(" 則訊息", " messages"), fontSize = T.Body, fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.85f), modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                }
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).size(34.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)).clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Close, contentDescription = L.t("關閉", "Close"), tint = Color.White, modifier = Modifier.size(18.dp)) }
            }

            Column(
                modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (recap == null) {
                    Text(L.t("${d}沒有跟真人的互動紀錄。", "No activity with real people ${d}."), fontSize = T.Body, color = AppColors.TextSecondary)
                } else {
                    // ── 聊最多（排第一：先看到人，數字放後面）──
                    if (recap.top.isNotEmpty()) {
                        RecapSectionTitle(L.t("${d}聊最多", "Most chatted ${d}"),
                            L.t("前 ${recap.top.size} 位", "Top ${recap.top.size}"), topPad = 2.dp)
                        val topMax = recap.top.first().count.toFloat()
                        recap.top.forEachIndexed { i, (name, cnt, app, cat) ->
                            // ⚠️ 頭像吃關係標籤的顏色，不要用圖表配色 —— 正下方「跟誰聊」那條色帶
                            //    就是標籤色，同一個人在兩個區塊若是兩種顏色，看起來像兩件事。
                            val c = if (cat.dashed) AppColors.TextTertiary else cat.color
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${i + 1}", fontSize = T.Micro, fontWeight = FontWeight.Black,
                                    color = if (i == 0) pal.accent else AppColors.TextTertiary,
                                    maxLines = 1, softWrap = false, modifier = Modifier.width(13.dp))
                                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(c.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center) {
                                    Text(name.trim().take(1).ifEmpty { "?" }, fontSize = T.Body, fontWeight = FontWeight.Black,
                                        color = c, maxLines = 1, softWrap = false)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(name, fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (app.isNotBlank()) {
                                            Text(" · $app", fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                                        }
                                    }
                                    Box(modifier = Modifier.padding(top = 4.dp).fillMaxWidth().height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)).background(AppColors.BorderLight.copy(alpha = 0.6f))) {
                                        Box(modifier = Modifier.fillMaxWidth(cnt / topMax).fillMaxHeight()
                                            .clip(RoundedCornerShape(3.dp)).background(c))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(L.t("$cnt 筆", "$cnt records"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary,
                                    maxLines = 1, softWrap = false)
                            }
                            // 洞察句掛在第一名下面：這件事本來就是關於他的，而且不佔一個獨立區塊
                            if (i == 0) recap.insight?.let { ins ->
                                Text(insightText(ins, d), fontSize = T.Micro, color = AppColors.TextTertiary,
                                    modifier = Modifier.padding(start = 55.dp, bottom = 4.dp))
                            }
                        }
                    }

                    // ── 關係分布 ──
                    val shares = recap.catShare.filter { it.second > 0 }
                    if (shares.isNotEmpty()) {
                        RecapSectionTitle(L.t("跟誰聊", "Who you talked to"), L.t("${recap.people} 位", "${recap.people} people"))
                        val total = shares.sumOf { it.second }.toFloat()
                        Row(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            shares.forEach { (cat, n) ->
                                Box(modifier = Modifier.weight(n / total).fillMaxHeight()
                                    .background(if (cat.dashed) AppColors.BorderLight else cat.color))
                            }
                        }
                        FlowRow(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            shares.forEach { (cat, n) ->
                                Text("${ContactCategory.displayLabel(cat)} $n", fontSize = T.Micro, fontWeight = FontWeight.Bold, color = cat.color,
                                    maxLines = 1, softWrap = false,
                                    modifier = Modifier.tagChip(cat, 8.dp).padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                    }

                    // ── 這天的節奏 ──
                    val maxHour = recap.hourly.maxOrNull() ?: 0
                    if (maxHour > 0) {
                        val peak = recap.hourly.indexOf(maxHour)
                        RecapSectionTitle(L.t("${d}的節奏", "${d}'s rhythm"), L.t("最熱絡 $peak:00–${peak + 1}:00", "Busiest $peak:00–${peak + 1}:00"))
                        Row(
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            recap.hourly.forEachIndexed { h, c ->
                                val frac = if (c == 0) 0.04f else 0.12f + 0.88f * c / maxHour
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxHeight(frac)
                                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                        .background(
                                            when {
                                                h == peak -> pal.accent
                                                c == 0 -> AppColors.BorderLight
                                                else -> pal.primary.copy(alpha = 0.35f)
                                            }
                                        )
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 3.dp)) {
                            listOf("0", "6", "12", "18", "24").forEachIndexed { i, l ->
                                Text(l, fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false,
                                    textAlign = when (i) { 0 -> TextAlign.Start; 4 -> TextAlign.End; else -> TextAlign.Center },
                                    modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // ── 三張數字卡（擺最後：這是「回頭對照」用的，不是第一眼要看的）──
                    RecapSectionTitle(L.t("跟${prevLabel}比", "Compared with ${prevLabel}"), null)
                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RecapTile(L.t("訊息", "Messages"), "${recap.msgs}", L.t("則", "msgs"),
                            recapDelta(recap.msgs.toLong(), recap.yMsgs.toLong(), prevLabel) { "$it" }, pal.tagStyle(1), Modifier.weight(1f))
                        RecapTile(L.t("對象", "People"), "${recap.people}", L.t("位", "people"),
                            recapDelta(recap.people.toLong(), recap.yPeople.toLong(), prevLabel) { "$it" }, pal.tagStyle(2), Modifier.weight(1f))
                        RecapTile(L.t("停留", "Time"), formatDuration(recap.dur), "",
                            recapDelta(recap.dur, recap.yDur, prevLabel) { formatDuration(it) }, pal.tagStyle(3), Modifier.weight(1f))
                    }
                }
            }

            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = pal.brand, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp).heightIn(min = 46.dp)
            ) { Text(L.t("看${d}的完整報告  →", "See the full ${d} report  →"), fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
        }
        }
    }
}

@Composable
private fun RecapSectionTitle(title: String, trailing: String?, topPad: Dp = 18.dp) {
    Row(modifier = Modifier.fillMaxWidth().padding(top = topPad, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextPrimary, modifier = Modifier.weight(1f))
        if (trailing != null) Text(trailing, fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
    }
}

/** 回顧的數字卡：底色吃標籤配色，差值用小膠囊標出多或少 */
@Composable
private fun RecapTile(label: String, value: String, unit: String, delta: Pair<String, Int>, style: TagStyle, modifier: Modifier) {
    val bg = if (style.dashed) AppColors.BorderLight.copy(alpha = 0.4f) else style.bg
    Column(
        modifier = modifier.fillMaxHeight().clip(RoundedCornerShape(16.dp)).background(bg)
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Text(label, fontSize = T.Micro, fontWeight = FontWeight.Bold, color = style.text.copy(alpha = 0.85f), maxLines = 1)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 2.dp)) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = style.text,
                maxLines = 1, softWrap = false, overflow = TextOverflow.Visible)
            if (unit.isNotEmpty()) Text(" $unit", fontSize = T.Micro, fontWeight = FontWeight.Bold, color = style.text,
                modifier = Modifier.padding(bottom = 3.dp))
        }
        Spacer(modifier = Modifier.weight(1f))
        val (txt, dir) = delta
        Text(
            (when (dir) { 1 -> "▲ "; -1 -> "▼ "; else -> "" }) + txt,
            fontSize = T.Micro, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
            color = style.text,
            modifier = Modifier.padding(top = 6.dp).clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.6f)).padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun RelateStatsApp(viewModel: RelateViewModel = viewModel()) {
    val context = LocalContext.current
    val isFirstLaunch by viewModel.isFirstLaunch.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.checkAutoBackup(context)
    }

    if (isFirstLaunch) {
        OnboardingScreen(onFinish = { viewModel.completeOnboarding() })
    } else {
        AccessDisclosureGate { MainAppContent(viewModel) }
    }
}

@Composable
fun DemoDashboardScreen(onClose: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background).systemBarsPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(L.t("👀 App 視覺預覽", "👀 Visual preview"), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppColors.TextPrimary)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = L.t("關閉", "Close"), tint = AppColors.TextPrimary) }
        }

        // 🏆 防閃退：明確宣告 weight(1f) 佔滿剩餘空間，避免無限高度計算
        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = AppColors.BrandPrimary), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(L.t("你的社交人格解讀", "Your social type"), color = AppColors.OnBrand.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("☕", fontSize = 28.sp, modifier = Modifier.padding(end=8.dp))
                            Text(L.t("深度交流家", "Deep talker"), color = AppColors.OnBrand, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        }
                        Text(L.t("傾向與他人進行深度的文字或語音交流，而非敷衍回覆。\n(平均每則訊息停留時間極長)", "You tend towards long, real exchanges rather than quick replies.\n(Very high time spent per message)"), color = AppColors.OnBrand.copy(alpha=0.9f), fontSize = 13.sp, modifier = Modifier.padding(top=8.dp), lineHeight = 18.sp)
                    }
                }
            }

            item { Text(L.t("排行榜範例", "Ranking preview"), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, modifier = Modifier.padding(top = 8.dp)) }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = AppColors.Surface), border = BorderStroke(1.dp, AppColors.BorderLight), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)) {
                                Box(modifier = Modifier.background(AppColors.FamilyBg, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 3.dp)) { Text(L.t("家人", "Family"), color = AppColors.FamilyText, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(L.t("老媽", "Mum"), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text("2h 15m", fontSize = 18.sp, fontWeight = FontWeight.Black, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                        }
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(AppColors.BorderLight)) {
                            Box(modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight().background(AppColors.ActiveBlue))
                        }
                        Column {
                            Text(L.t("💬 45 則訊息 | 共 120 字 (平均 2 字)", "💬 45 messages | 120 chars (avg 2)"), fontSize = 12.sp, color = AppColors.TextPrimary, modifier = Modifier.padding(bottom = 4.dp))
                            Text(L.t("📞 2 通電話 | 總時長 45 分 30 秒", "📞 2 calls | 45m 30s total"), fontSize = 12.sp, color = AppColors.WorkText, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = AppColors.Surface), border = BorderStroke(1.dp, AppColors.BorderLight), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)) {
                                Box(modifier = Modifier.background(AppColors.GroupBg, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 3.dp)) { Text(L.t("群組", "Group"), color = AppColors.GroupText, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(L.t("大學死黨群", "Uni crew"), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text("1h 05m", fontSize = 18.sp, fontWeight = FontWeight.Black, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                        }
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp).height(6.dp).clip(RoundedCornerShape(3.dp)).background(AppColors.BorderLight)) {
                            Box(modifier = Modifier.fillMaxWidth(0.5f).fillMaxHeight().background(AppColors.ActiveBlue))
                        }
                        Text(L.t("💬 120 則訊息 | 共 650 字 (平均 5 字)", "💬 120 messages | 650 chars (avg 5)"), fontSize = 12.sp, color = AppColors.TextPrimary, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
            }

            item {
                Button(onClick = onClose, modifier = Modifier.fillMaxWidth().padding(top = 16.dp), colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary), shape = RoundedCornerShape(12.dp)) {
                    Text(L.t("結束預覽並開始使用", "Finish preview and start"), fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

/**
 * 品牌記號：三個大小遞增、彼此交疊的圓 ＝ 人，以及你跟他們重疊多少。
 * 圓越大表示佔掉你越多注意力；最大的那顆用品牌藍點出重點。
 *
 * ⚠️ 固定色，不跟著配色走 —— 換配色是換「資料的顏色」，
 *    識別記號跟著換就像換了一個 App。深色模式也只補一圈輪廓，顏色不動。
 * ⚠️ 比例必須跟 ic_launcher_foreground.xml、ic_stat_relate.xml 一致
 *    （108 畫布上的 30/48/70 與 9/13/18）。改這裡就要三個一起改，
 *    否則桌面圖示、狀態列圖示、App 內的記號會長得不一樣。
 * ⚠️ 藍色用 #3B82F6，跟圖示與 colors.xml 的 brand_blue 同一個值。
 *    標題列原本寫的是 #2563EB，跟桌面圖示差一階 —— v3.44 統一掉。
 */
/**
 * 小數據所的 4x4 點陣記號。
 *
 * ⚠️ 這是**品牌**的記號，跟 RelateStats 自己的三圓記號（BrandMark）是兩個東西。
 *    它只出現在署名層（設定頁品牌區），不要拿去當 App 圖示或放進其他畫面。
 * ⚠️ 點位是品牌規範定死的，**不要重畫、不要改點位**：
 *      . W . A
 *      W A . .
 *      . . A W
 *      A . W .
 * ⚠️ 琥珀色固定；白點與暗點跟著深淺模式走，才不會在淺色底上看不見
 *    （網站頁尾在白底上也是這樣處理）。
 */
@Composable
fun HouseMark(markSize: Dp) {
    val rows = listOf(".W.A", "WA..", "..AW", "A.W.")
    Canvas(modifier = Modifier.size(markSize)) {
        val step = size.minDimension / 4f
        val r = step * 0.30f
        rows.forEachIndexed { row, line ->
            line.forEachIndexed { col, ch ->
                val c = when (ch) {
                    'A' -> Color(0xFFF2A73B)
                    'W' -> AppColors.TextPrimary
                    else -> AppColors.TextPrimary.copy(alpha = 0.22f)
                }
                drawCircle(color = c, radius = r,
                    center = Offset(step * (col + 0.5f), step * (row + 0.5f)))
            }
        }
    }
}

@Composable
fun BrandMark(markSize: Dp) {
    val dark = AppColors.darkState.value
    Canvas(modifier = Modifier.size(markSize)) {
        val corner = size.minDimension * 0.26f
        drawRoundRect(color = Color(0xFF0F172A), cornerRadius = CornerRadius(corner, corner))
        // ⚠️ 深色模式下墨藍底壓在深色卡片上幾乎沒有輪廓，記號會糊成一塊。
        //    只補一圈細框，記號本身的顏色不動。
        if (dark) drawRoundRect(
            color = AppColors.BorderStrong,
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = size.minDimension * 0.05f)
        )
        val cy = size.height * 0.5f
        listOf(
            Triple(0.278f, 0.083f, 0.55f),
            Triple(0.444f, 0.120f, 0.85f),
            Triple(0.648f, 0.167f, -1f)
        ).forEach { (cx, rr, alpha) ->
            drawCircle(
                color = if (alpha < 0f) Color(0xFF3B82F6) else Color.White.copy(alpha = alpha),
                radius = size.minDimension * rr,
                center = Offset(size.width * cx, cy)
            )
        }
    }
}

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val (step, setStep) = remember { mutableStateOf(0) }
    val (showDemo, setShowDemo) = remember { mutableStateOf(false) }

    if (showDemo) {
        Dialog(onDismissRequest = { setShowDemo(false) }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            DemoDashboardScreen(onClose = { setShowDemo(false); onFinish() })
        }
        return
    }

    // %s 第一頁的標題就是品牌標語，跟商店簡短說明、分享文案同一句。
    //    原本寫「洞察社交能量」，跟 App 其他地方、商店頁都對不起來。
    // %s 第三頁原本寫「四大分頁」而且列的是「總覽」—— 實際上有五個分頁，
    //    而且第一個叫「概況」。首次啟動就講錯名稱，使用者會找不到。
    val titles = listOf(
        L.t(PRODUCT_TAGLINE, "See who your time actually goes to"),
        L.t("資料只存在這支手機", "Your data stays on this phone"),
        L.t("五個分頁在做什麼", "What the five tabs do")
    )
    val descs = listOf(
        L.t("RelateStats 把 LINE、Messenger、Instagram、WhatsApp、Telegram、Threads 與電話的互動整理成圖表：跟誰聊最多、在哪個聊天室停留最久、什麼時段在聊。", "RelateStats turns your LINE, Messenger, Instagram, WhatsApp, Telegram, Threads and phone activity into charts: who you talk to most, which chats you stay in longest, and when you chat."),
        L.t("開啟「通知存取」就會開始記錄。「無障礙服務」和「使用紀錄存取」可以之後再決定。開啟前都會先說明讀取哪些資料、怎麼開。App 沒有網路權限，資料無法離開這支手機，開發者也看不到。", "Turn on Notification access and recording starts. You can decide on the Accessibility service and Usage access later. Before you turn each one on, the app explains what it reads and how to do it. The app has no internet permission, so it can't send your data anywhere, and the developer can't see it."),
        L.t("【概況】今天與本週聊了多少、什麼時段在聊\n【排行】跟誰互動最多，可依標籤與平台篩選\n【分析】新出現的人、跟上期的變化、每日報告\n【聯絡人】合併跨平台帳號、設定標籤與暱稱\n【設定】備份還原、配色、深淺模式、權限", "Overview: how much you chatted today and this week, and when\nRanking: who you interact with most, filtered by tag or app\nInsights: new people, changes since last period, the daily report\nContacts: merge accounts across apps, set tags and nicknames\nSettings: backup and restore, colours, light or dark, permissions")
    )
    val icons = listOf(Icons.Rounded.Face, Icons.Rounded.Lock, Icons.AutoMirrored.Rounded.List)

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background).systemBarsPadding()) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onFinish) { Text(L.t("跳過", "Skip"), color = AppColors.TextSecondary, fontWeight = FontWeight.Bold) }
        }

        Column(modifier = Modifier.weight(1f).padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            AnimatedContent(targetState = step, label = "onboarding") { currentStep ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(120.dp).background(AppColors.BrandPrimary.copy(alpha=0.05f), CircleShape), contentAlignment = Alignment.Center) {
                        // 第一頁放品牌記號本身：使用者第一次看到這個 App 的畫面，
                        // 應該是它的識別，不是 Material 內建的人臉圖示。
                        if (currentStep == 0) BrandMark(markSize = 64.dp)
                        else Icon(icons[currentStep], contentDescription = null, modifier = Modifier.size(60.dp), tint = AppColors.BrandPrimary)
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(titles[currentStep], fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(descs[currentStep], fontSize = 15.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center, lineHeight = 24.sp)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(32.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row {
                for (i in 0..2) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (i == step) AppColors.BrandPrimary else AppColors.BorderLight))
                    if(i < 2) Spacer(modifier = Modifier.width(8.dp))
                }
            }
            if (step < 2) {
                Button(onClick = { setStep(step + 1) }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary), shape = RoundedCornerShape(12.dp)) {
                    Text(L.t("下一步", "Next"), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            } else {
                Button(onClick = { setShowDemo(true) }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.ActiveBlue), shape = RoundedCornerShape(12.dp)) {
                    Text(L.t("觀看排版範例", "See a preview"), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: RelateViewModel) {
    /**
     * 分頁的返回堆疊。
     *
     * ⚠️ 沒有這個，按實體返回鍵會直接退出 App —— 不管你在第幾層都一樣。
     * 也不要改成「一律回概況」：那樣從排行→分析按返回會跳到概況，
     * 使用者要的是回到剛剛那一頁。
     * 切到已經在堆疊裡的分頁時先移除舊的再推入，堆疊才不會長出一堆重複項。
     */
    val tabStack = rememberSaveable(saver = listSaver(
        save = { it.toList() },
        restore = { it.toMutableStateList() }
    )) { mutableStateListOf("overview") }
    val activeTab = tabStack.last()
    val setActiveTab: (String) -> Unit = { t ->
        if (t != tabStack.last()) {
            tabStack.remove(t)
            tabStack.add(t)
            // 只是為了「回上一頁」，不需要保留整段瀏覽史
            while (tabStack.size > 6) tabStack.removeAt(0)
        }
    }
    BackHandler(enabled = tabStack.size > 1) { tabStack.removeAt(tabStack.lastIndex) }

    // 每日報告：通知點進來、或上方「每日報告」按鈕 → 概要彈窗（可翻前後天）→ 關掉就看那天的完整分析
    val pendingRecap by viewModel.pendingRecap.collectAsState()
    // 分類流程住在概況頁；從通知進來時先把分頁切過去，否則旗標沒人接
    val pendingClassify by viewModel.pendingClassify.collectAsState()
    LaunchedEffect(pendingClassify) { if (pendingClassify) setActiveTab("overview") }
    val pendingBackup by DataRepository.pendingBackup.collectAsState()
    LaunchedEffect(pendingBackup) { if (pendingBackup) setActiveTab("settings") }
    var recapDay by rememberSaveable { mutableStateOf<Long?>(null) }
    LaunchedEffect(pendingRecap) {
        if (pendingRecap) {
            recapDay = startOfDayMs(System.currentTimeMillis())
            viewModel.pendingRecap.value = false
        }
    }
    // ⚠️ 等開場播完才開（見 DataRepository.splashDone），不然會疊在開場畫面上
    val splashDone by DataRepository.splashDone.collectAsState()
    recapDay?.takeIf { splashDone }?.let { day ->
        RecapDialog(day, onDayChange = { recapDay = it }) {
            recapDay = null
            viewModel.setTimeFilter(DateFilter(FilterType.SPECIFIC_DAY, day + 12 * 3_600_000L))
            setActiveTab("insights")
        }
    }

    Scaffold(
        containerColor = AppColors.Background,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().background(AppColors.Surface).statusBarsPadding().padding(top = 8.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = D.Gutter, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(markSize = 26.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    // 隨時都能打開每日報告，不必等晚上的通知；打開後可以往前翻
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(50))
                            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(50))
                            .clickable { recapDay = startOfDayMs(System.currentTimeMillis()) }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.DateRange, contentDescription = null, tint = AppColors.ActiveBlue, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L.t("每日報告", "Daily report"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                            maxLines = 1, softWrap = false)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text("RelateStats", color = AppColors.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp)
                }
                HorizontalDivider(color = AppColors.BorderLight)
            }
        },
        bottomBar = {
            // ⚠️ tonalElevation 必須是 0。
            //    containerColor 跟 colorScheme.surface 相等時，M3 會拿 primary 色疊一層「色調膜」上去，
            //    整條分頁列就變成淡藍的 —— 跟白底的內容區對不起來。
            //    改成平的白底，跟內容的分隔靠上緣的細線。
            Column {
            HorizontalDivider(color = AppColors.BorderLight)
            NavigationBar(containerColor = AppColors.Surface, tonalElevation = 0.dp) {
                NavigationBarItem(selected = activeTab == "overview", onClick = { setActiveTab("overview") }, icon = { Icon(Icons.Rounded.Home, L.t("概況", "Overview")) }, label = { Text(L.t("概況", "Overview"), fontSize = 10.sp, maxLines = 1, softWrap = false) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = AppColors.ActiveBlue, selectedTextColor = AppColors.ActiveBlue))
                NavigationBarItem(selected = activeTab == "leaderboard", onClick = { setActiveTab("leaderboard") }, icon = { Icon(Icons.AutoMirrored.Rounded.List, L.t("排行", "Ranking")) }, label = { Text(L.t("排行", "Ranking"), fontSize = 10.sp, maxLines = 1, softWrap = false) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = AppColors.ActiveBlue, selectedTextColor = AppColors.ActiveBlue))
                NavigationBarItem(selected = activeTab == "insights", onClick = { setActiveTab("insights") }, icon = { Icon(Icons.Rounded.Star, L.t("分析", "Insights")) }, label = { Text(L.t("分析", "Insights"), fontSize = 10.sp, maxLines = 1, softWrap = false) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = AppColors.ActiveBlue, selectedTextColor = AppColors.ActiveBlue))
                NavigationBarItem(selected = activeTab == "contacts", onClick = { setActiveTab("contacts") }, icon = { Icon(Icons.Rounded.Person, L.t("聯絡人", "Contacts")) }, label = { Text(L.t("聯絡人", "Contacts"), fontSize = 10.sp, maxLines = 1, softWrap = false) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = AppColors.ActiveBlue, selectedTextColor = AppColors.ActiveBlue))
                NavigationBarItem(selected = activeTab == "settings", onClick = { setActiveTab("settings") }, icon = { Icon(Icons.Rounded.Settings, L.t("設定", "Settings")) }, label = { Text(L.t("設定", "Settings"), fontSize = 10.sp, maxLines = 1, softWrap = false) }, colors = NavigationBarItemDefaults.colors(selectedIconColor = AppColors.ActiveBlue, selectedTextColor = AppColors.ActiveBlue))
            }
            }
        }
    ) { paddingValues ->
        // ⚠️ when(activeTab) 會把上一個分頁整個移出組合樹，
        //    裡面的 rememberSaveable（含捲動位置）就跟著被丟掉 ——
        //    所以切回來永遠是最上面。SaveableStateProvider 會按 key 保存並還原。
        val stateHolder = rememberSaveableStateHolder()
        // ⚠️ 不要再加 navigationBarsPadding()。
        //    paddingValues 已經含了「導覽列高度 + 系統手勢列」的內距，
        //    再加一次等於多墊一條系統列的高度，中間就露出 Scaffold 的底色 ——
        //    那就是分頁列上方那條固定的灰帶。
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            stateHolder.SaveableStateProvider(activeTab) {
                when (activeTab) {
                    "overview" -> OverviewView(viewModel)
                    "leaderboard" -> LeaderboardView(viewModel)
                    "insights" -> InsightsView(viewModel)
                    "contacts" -> ContactsCategoryView(viewModel)
                    "settings" -> SettingsView(viewModel)
                }
            }
        }
    }
}

@Composable
fun MinimalCalendar(selectedTime: Long, onDateSelected: (Long) -> Unit, weekStartDay: Int = Calendar.MONDAY) {
    val (currentMonthCal, setCurrentMonthCal) = remember(selectedTime) { mutableStateOf(Calendar.getInstance().apply { timeInMillis = selectedTime }) }
    val records by DataRepository.interactions.collectAsState()

    val year = currentMonthCal.get(Calendar.YEAR)
    val month = currentMonthCal.get(Calendar.MONTH)
    val todayCal = remember { Calendar.getInstance() }

    val firstDayCal = Calendar.getInstance().apply {
        set(year, month, 1)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }
    // 依設定的一週起始日排列，否則日期會整排錯位
    val safeStart = if (weekStartDay in Calendar.SUNDAY..Calendar.SATURDAY) weekStartDay else Calendar.MONDAY
    val firstDayOfWeek = ((firstDayCal.get(Calendar.DAY_OF_WEEK) - safeStart) + 7) % 7
    val daysInMonth = firstDayCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val allWeekdays = listOf("日", "一", "二", "三", "四", "五", "六")
    val weekdays = List(7) { weekdayLabel(allWeekdays[(safeStart - 1 + it) % 7]) }

    /**
     * 這個月哪幾天有紀錄。
     * ⚠️ 沒有標示的話，使用者只能一天一天點進去才知道是空的 ——
     *    尤其是剛裝 App、或中間關掉服務的那段期間。
     * 只算真人互動（跟其他統計同一套排除規則），不然系統通知會讓每天看起來都有資料。
     */
    val daysWithData = remember(year, month, records) {
        val cats = DataRepository.categories.value
        val aliases = DataRepository.aliases.value
        val start = Calendar.getInstance().apply {
            set(year, month, 1, 0, 0, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = Calendar.getInstance().apply { timeInMillis = start; add(Calendar.MONTH, 1) }.timeInMillis
        val out = HashSet<Int>()
        val c = Calendar.getInstance()
        DataRepository.interactions.value.forEach { r ->
            if (r.timestamp in start until end &&
                !isExcludedFromStats(aliases[r.rawSenderName] ?: r.rawSenderName, cats)
            ) {
                c.timeInMillis = r.timestamp
                out.add(c.get(Calendar.DAY_OF_MONTH))
            }
        }
        out
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            /**
             * 左右滑動換月份。
             * ⚠️ 只有兩顆小箭頭可以翻月份，要往回找三個月得點六下。
             * ⚠️ 掛在月曆容器上，事件會先被這裡消費掉，
             *    不會同時觸發頁面層的 dateSwipe（那個是換日／換週）——
             *    子層先收到事件，消費了就不會往上冒泡。
             * ⚠️ pointerInput 的 key 要放 currentMonthCal：
             *    不然區塊只建立一次，onDragEnd 會一直拿到第一次的月份。
             */
            .pointerInput(currentMonthCal) {
                var total = 0f
                detectHorizontalDragGestures(
                    onDragStart = { total = 0f },
                    onDragEnd = {
                        // 門檻跟 dateSwipe 一致取向：太小的話直向捲動歪一下就換月
                        val step = if (total <= -70f) 1 else if (total >= 70f) -1 else 0
                        if (step != 0) setCurrentMonthCal(
                            Calendar.getInstance().apply {
                                timeInMillis = currentMonthCal.timeInMillis
                                add(Calendar.MONTH, step)
                            }
                        )
                    }
                ) { _, dragAmount -> total += dragAmount }
            }
            .background(AppColors.Surface, RoundedCornerShape(16.dp))
            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { setCurrentMonthCal(Calendar.getInstance().apply { timeInMillis = currentMonthCal.timeInMillis; add(Calendar.MONTH, -1) }) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = L.t("上個月", "Last month"), tint = AppColors.TextPrimary)
            }
            Text(L.t("${year}年 ${month + 1}月", "${month + 1}/${year}"), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.TextPrimary)
            IconButton(onClick = { setCurrentMonthCal(Calendar.getInstance().apply { timeInMillis = currentMonthCal.timeInMillis; add(Calendar.MONTH, 1) }) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = L.t("下個月", "Next month"), tint = AppColors.TextPrimary)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            weekdays.forEach { day -> Text(day, fontSize = 12.sp, color = AppColors.TextSecondary, modifier = Modifier.weight(1f), textAlign = TextAlign.Center) }
        }
        Spacer(modifier = Modifier.height(8.dp))

        val totalCells = firstDayOfWeek + daysInMonth
        val rows = Math.ceil(totalCells / 7.0).toInt()

        // ⚠️ 選取日拆成三個 Int 先算好。
        //    原本每一格都 Calendar.getInstance()，一次重組就配 42 個物件，
        //    滑動換月時每一幀都在配置，會頓。
        val selCal = remember(selectedTime) { Calendar.getInstance().apply { timeInMillis = selectedTime } }
        val selYear = selCal.get(Calendar.YEAR)
        val selMonth = selCal.get(Calendar.MONTH)
        val selDay = selCal.get(Calendar.DAY_OF_MONTH)

        for (r in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceAround) {
                for (c in 0 until 7) {
                    val index = r * 7 + c
                    val dayNumber = index - firstDayOfWeek + 1
                    if (index < firstDayOfWeek || dayNumber > daysInMonth) {
                        Box(modifier = Modifier.weight(1f))
                    } else {
                        val isSelected = selYear == year && selMonth == month && selDay == dayNumber
                        // 今天永遠要看得出來，不然翻到別的月份就失去方位感
                        val isToday = todayCal.get(Calendar.YEAR) == year &&
                            todayCal.get(Calendar.MONTH) == month &&
                            todayCal.get(Calendar.DAY_OF_MONTH) == dayNumber
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) AppColors.ActiveBlue else Color.Transparent)
                                .then(
                                    if (isToday && !isSelected)
                                        Modifier.border(1.5.dp, AppColors.ActiveBlue, CircleShape)
                                    else Modifier
                                )
                                .clickable {
                                    val cal = Calendar.getInstance().apply {
                                        set(year, month, dayNumber)
                                        set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                                    }
                                    onDateSelected(cal.timeInMillis)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            val hasData = dayNumber in daysWithData
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = dayNumber.toString(),
                                    // 沒紀錄的日子刻意變淡：點得進去，但一眼看得出是空的
                                    color = when {
                                        isSelected -> AppColors.OnAccent
                                        hasData -> AppColors.TextPrimary
                                        else -> AppColors.TextTertiary
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected || hasData) FontWeight.Bold else FontWeight.Normal
                                )
                                Box(
                                    modifier = Modifier.padding(top = 2.dp).size(4.dp).clip(CircleShape)
                                        .background(
                                            when {
                                                !hasData -> Color.Transparent
                                                isSelected -> AppColors.OnAccent
                                                else -> AppColors.ActiveBlue
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 只有箭頭的話沒人知道可以滑；寫一行比畫箭頭動畫便宜也清楚
        Text(
            L.t("左右滑動可以換月份", "Swipe sideways to change month"),
            fontSize = 11.sp, color = AppColors.TextTertiary,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp), textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TimeFilterSelector(
    currentFilter: DateFilter,
    onFilterChange: (DateFilter) -> Unit,
    weekStartDay: Int,
    /**
     * 頁面專屬的按鈕，畫在「單日／單週／區間／全部」這一列的右邊。
     *
     * ⚠️ 為什麼要有這個插槽：像洞察頁的「排序」這種一頁只有一顆的入口，
     *    自己站一整列會多吃掉一個列高（大字體下更明顯），但畫面上其實整列都是空的。
     *    塞進本來就一定會出現的日期列，等於不花任何垂直空間。
     *    不要改放在「‹ 日期 ›」那一列 —— 選「全部」時那一列根本不會出現，按鈕會跟著消失。
     */
    trailing: (@Composable () -> Unit)? = null
) {
    val (showCalendar, setShowCalendar) = remember { mutableStateOf(false) }
    // 選區間時要記住現在在挑起點還是終點
    var pickingEnd by remember { mutableStateOf(false) }
    val mdFmt = remember { SimpleDateFormat("M/d", Locale.US) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // height(IntrinsicSize.Min) + fillMaxHeight()：讓右邊的按鈕自動長到跟分頁列一樣高。
        // 寫死 dp 高度在大字體下一定會對不齊 —— 分頁列會被 sp 撐高，按鈕不會。
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
        Row(modifier = Modifier.weight(1f).background(AppColors.Surface, RoundedCornerShape(10.dp)).border(1.dp, AppColors.BorderLight, RoundedCornerShape(10.dp)).padding(3.dp)) {
            val types = listOf(
                FilterType.SPECIFIC_DAY to L.t("單日", "Day"),
                FilterType.WEEK to L.t("單週", "Week"),
                FilterType.RANGE to L.t("區間", "Range"),
                FilterType.ALL to L.t("全部", "All")
            )
            types.forEach { (type, label) ->
                val isSelected = currentFilter.type == type
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(7.dp)).background(if (isSelected) AppColors.BrandPrimary else Color.Transparent)
                    .clickable {
                        // ⚠️ 保留目前停在哪一天。舊版一律帶 System.currentTimeMillis()，
                        //    所以往回翻到 8/10 再按「單週」會跳回本週，翻到一半就被拉走。
                        if (type == FilterType.RANGE) {
                            // 進區間模式時給一個合理預設：從 7 天前到今天
                            val end = currentFilter.timestamp
                            val start = end - 6L * 86_400_000L
                            onFilterChange(DateFilter(type, start, end))
                            pickingEnd = false
                            setShowCalendar(true)
                        } else {
                            onFilterChange(DateFilter(type, currentFilter.timestamp, currentFilter.timestamp))
                            setShowCalendar(false)
                        }
                    }.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                    Text(label, color = if (isSelected) AppColors.OnBrand else AppColors.TextSecondary, fontSize = T.Body, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(6.dp))
                trailing()
            }
        }

        if (currentFilter.type == FilterType.RANGE) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(false to L.t("起", "From"), true to L.t("迄", "To")).forEach { (isEnd, tag) ->
                    val active = pickingEnd == isEnd
                    val ts = if (isEnd) currentFilter.endTimestamp else currentFilter.timestamp
                    Row(
                        modifier = Modifier.weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) AppColors.ActiveBlue.copy(alpha = 0.12f) else AppColors.Surface)
                            .border(1.dp, if (active) AppColors.ActiveBlue else AppColors.BorderLight, RoundedCornerShape(8.dp))
                            .clickable { pickingEnd = isEnd; setShowCalendar(true) }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tag, fontSize = T.Micro, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(mdFmt.format(Date(ts)), fontSize = T.Body, fontWeight = FontWeight.Bold,
                            color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                    }
                }
            }
            val days = (((startOfDayMs(maxOf(currentFilter.timestamp, currentFilter.endTimestamp)) -
                startOfDayMs(minOf(currentFilter.timestamp, currentFilter.endTimestamp))) / 86_400_000L) + 1).toInt()
            Text(L.t("共 $days 天　·　點上面的日期再從下方月曆挑", "$days days　·　tap the date above, then pick from the calendar"),
                fontSize = T.Micro, color = AppColors.TextTertiary, modifier = Modifier.padding(top = 4.dp))
        } else if (currentFilter.type != FilterType.ALL) {
            Spacer(modifier = Modifier.height(6.dp))
            // 現在停的是不是「今天／本週」。翻走了才需要「回今天」那顆鈕。
            val onCurrent = remember(currentFilter, weekStartDay) {
                val now = System.currentTimeMillis()
                if (currentFilter.type == FilterType.SPECIFIC_DAY)
                    DateFilter(FilterType.SPECIFIC_DAY, now).isSameDay(currentFilter.timestamp)
                else getStartOfWeekTimestamp(currentFilter.timestamp, weekStartDay) ==
                    getStartOfWeekTimestamp(now, weekStartDay)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val days = if (currentFilter.type == FilterType.SPECIFIC_DAY) -1 else -7
                    val shifted = Calendar.getInstance().apply { timeInMillis = currentFilter.timestamp; add(Calendar.DATE, days) }.timeInMillis
                    onFilterChange(currentFilter.copy(timestamp = shifted))
                }, modifier = Modifier.background(AppColors.Surface, CircleShape).size(30.dp).border(1.dp, AppColors.BorderLight, CircleShape)) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = L.t("上一筆", "Previous"), tint = AppColors.TextPrimary, modifier = Modifier.size(18.dp))
                }

                Row(modifier = Modifier.clickable { setShowCalendar(!showCalendar) }.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.DateRange, contentDescription = null, modifier = Modifier.size(16.dp), tint = AppColors.ActiveBlue)
                    Spacer(modifier = Modifier.width(6.dp))

                    val dateText = if (currentFilter.type == FilterType.SPECIFIC_DAY) {
                        val cal = Calendar.getInstance().apply { timeInMillis = currentFilter.timestamp }
                        val isToday = DateFilter(FilterType.SPECIFIC_DAY, System.currentTimeMillis()).isSameDay(currentFilter.timestamp)
                        // 「今日」也要寫出是哪一天，否則截圖或回頭看都認不出來
                        val md = "${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.DAY_OF_MONTH)}"
                        val wd = weekdayLabel(listOf("日", "一", "二", "三", "四", "五", "六")[cal.get(Calendar.DAY_OF_WEEK) - 1])
                        if (isToday) L.t("今日 $md（$wd）", "Today $md ($wd)") else L.t("$md（$wd）", "$md ($wd)")
                    } else {
                        val startMs = getStartOfWeekTimestamp(currentFilter.timestamp, weekStartDay)
                        val endMs = getEndOfWeekTimestamp(currentFilter.timestamp, weekStartDay)
                        val startCal = Calendar.getInstance().apply { timeInMillis = startMs }
                        val endCal = Calendar.getInstance().apply { timeInMillis = endMs }

                        val currentStartMs = getStartOfWeekTimestamp(System.currentTimeMillis(), weekStartDay)
                        // 一律顯示實際區間，才看得出「一週起始日」設定有沒有生效
                        val range = "${startCal.get(Calendar.MONTH) + 1}/${startCal.get(Calendar.DAY_OF_MONTH)} - ${endCal.get(Calendar.MONTH) + 1}/${endCal.get(Calendar.DAY_OF_MONTH)}"
                        if (startMs == currentStartMs) L.t("本週 $range", "This week $range") else range
                    }

                    Text(dateText, color = AppColors.ActiveBlue, fontSize = T.Body, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = AppColors.ActiveBlue)
                }

                // ⚠️ 翻到第五週之後要回到本週，只能一直按箭頭 —— 這顆是唯一的捷徑。
                //    只在「不在今天／本週」時出現，平常不佔位置。
                if (!onCurrent) {
                    Text(
                        if (currentFilter.type == FilterType.SPECIFIC_DAY) L.t("今天", "Today") else L.t("本週", "This week"),
                        fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.OnBrand,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.padding(end = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.BrandPrimary)
                            .clickable { onFilterChange(currentFilter.copy(timestamp = System.currentTimeMillis())) }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }

                IconButton(onClick = {
                    val days = if (currentFilter.type == FilterType.SPECIFIC_DAY) 1 else 7
                    val shifted = Calendar.getInstance().apply { timeInMillis = currentFilter.timestamp; add(Calendar.DATE, days) }.timeInMillis
                    onFilterChange(currentFilter.copy(timestamp = shifted))
                }, modifier = Modifier.background(AppColors.Surface, CircleShape).size(30.dp).border(1.dp, AppColors.BorderLight, CircleShape)) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = L.t("下一筆", "Next"), tint = AppColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }

        AnimatedVisibility(visible = showCalendar, enter = expandVertically(), exit = shrinkVertically()) {
            Box(modifier = Modifier.padding(top = 12.dp)) {
                MinimalCalendar(selectedTime = if (pickingEnd) currentFilter.endTimestamp else currentFilter.timestamp, onDateSelected = {
                    onFilterChange(
                        if (currentFilter.type == FilterType.RANGE && pickingEnd) currentFilter.copy(endTimestamp = it)
                        else if (currentFilter.type == FilterType.RANGE) currentFilter.copy(timestamp = it)
                        else currentFilter.copy(timestamp = it, endTimestamp = it)
                    )
                    setShowCalendar(false)
                }, weekStartDay = weekStartDay)
            }
        }
    }
}

@Composable
fun OverviewDetailDialog(
    title: String,
    stats: List<SenderStat>,
    /**
     * 這批下鑽結果裡，每個人各自的通話紀錄（key = SenderStat.unifiedName）。
     * ⚠️ 空的時候整個「每一通」區塊不出現 —— 訊息類的下鑽本來就沒有通話可列。
     */
    callsByPerson: Map<String, List<InteractionRecord>> = emptyMap(),
    onDismiss: () -> Unit
) {
    val callFmt = remember { SimpleDateFormat("M/d HH:mm", Locale.US) }
    AlertDialog(
        containerColor = AppColors.Surface, onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            if (stats.isEmpty()) {
                Text(L.t("此條件下沒有互動數據", "No activity for this filter"), color = AppColors.TextSecondary, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(stats) { stat ->
                        Column(modifier = Modifier.fillMaxWidth().background(AppColors.Background, RoundedCornerShape(8.dp)).padding(12.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(callerLabel(stat.unifiedName), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    /**
                                     * ⚠️ 以前這一行的「⏳」寫的是 totalDurationSeconds ——
                                     *    那是**聊天室停留時間＋通話時間**的總和。
                                     *    在「通話對象」的名單裡看到一個比通話還大的數字，
                                     *    使用者只會以為通話時長算錯了。
                                     *    拆成「通話」與「停留」兩個數字，各自講清楚。
                                     */
                                    val stayed = (stat.totalDurationSeconds - stat.callDurationSeconds).coerceAtLeast(0L)
                                    val parts = buildList {
                                        if (stat.msgCount > 0) add(L.t("💬 ${stat.msgCount} 則", "💬 ${stat.msgCount} msgs"))
                                        if (stat.callCount > 0) add(L.t("📞 ${stat.callCount} 通 ", "📞 ${stat.callCount} calls ") + formatDuration(stat.callDurationSeconds))
                                        if (stayed > 0) add(L.t("⏳ 停留 ", "⏳ in chat ") + formatDuration(stayed))
                                    }
                                    Text(parts.joinToString(" · ").ifBlank { L.t("沒有互動", "No activity") },
                                        fontSize = T.Label, color = AppColors.TextSecondary,
                                        modifier = Modifier.padding(top = 2.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Box(modifier = Modifier.tagChip(stat.category, 4.dp).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text(ContactCategory.displayLabel(stat.category), color = stat.category.color, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            /**
                             * 每一通的時長。預設收起，點一下展開。
                             * ⚠️ 只列最近 30 通：通話多的人一展開就是幾百列，
                             *    對話框會卡住，而且看不完。
                             */
                            val myCalls = callsByPerson[stat.unifiedName].orEmpty()
                            if (myCalls.isNotEmpty()) {
                                var callsOpen by remember(stat.unifiedName) { mutableStateOf(false) }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = AppColors.BorderLight)
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { callsOpen = !callsOpen },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(L.t("每一通的時長（${myCalls.size}）", "Length of each call (${myCalls.size})"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                        color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f))
                                    Icon(
                                        if (callsOpen) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = if (callsOpen) L.t("收合", "Collapse") else L.t("展開", "Expand"),
                                        tint = AppColors.ActiveBlue, modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (callsOpen) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    myCalls.sortedByDescending { it.timestamp }.take(30).forEach { c ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                callFmt.format(Date(c.timestamp)) + " · " +
                                                    (if (c.isMissedCall) L.t("未接", "Missed") else callDirectionLabel(c)),
                                                fontSize = T.Micro, color = AppColors.TextSecondary,
                                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                                            )
                                            // 未接沒有秒數；接通但抓不到秒數的寫「沒抓到秒數」，不要顯示 0s 讓人以為是零秒
                                            Text(
                                                when {
                                                    c.isMissedCall -> "—"
                                                    c.durationSeconds > 0 -> formatDuration(c.durationSeconds)
                                                    else -> L.t("沒抓到秒數", "no duration")
                                                },
                                                fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                                color = if (c.durationSeconds > 0) AppColors.ActiveBlue else AppColors.TextTertiary,
                                                maxLines = 1, softWrap = false
                                            )
                                        }
                                    }
                                    if (myCalls.size > 30) {
                                        Text(L.t("只列最近 30 通", "Showing the last 30 calls"), fontSize = T.Micro, color = AppColors.TextTertiary,
                                            modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }

                            // 群組發言排行預設收起，點一下展開再點一下收合
                            if (stat.isGroup && stat.subSenders.isNotEmpty()) {
                                var expanded by remember(stat.unifiedName) { mutableStateOf(false) }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = AppColors.BorderLight)
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(L.t("群組發言排行（${stat.subSenders.size} 人）", "Who talks most in this group (${stat.subSenders.size})"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                        color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    Icon(
                                        if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = if (expanded) L.t("收合", "Collapse") else L.t("展開", "Expand"),
                                        tint = AppColors.ActiveBlue, modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (expanded) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val maxCount = stat.subSenders.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
                                    stat.subSenders.entries.sortedByDescending { it.value }.take(8).forEach { (name, count) ->
                                        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(name, fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(end = 8.dp))
                                                Text(L.t("$count 則", "$count msgs"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                                            }
                                            Box(modifier = Modifier.fillMaxWidth().height(4.dp).padding(top = 2.dp).background(AppColors.BorderLight, RoundedCornerShape(2.dp))) {
                                                Box(modifier = Modifier.fillMaxWidth(count / maxCount).fillMaxHeight().background(AppColors.ActiveBlue, RoundedCornerShape(2.dp)))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) { Text(L.t("關閉", "Close")) } }
    )
}

// ══════════════════════════════════════════
//  儀錶板共用元件
// ══════════════════════════════════════════

/** 通用的破壞性操作確認框，會列出實際會被影響的項目 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    details: List<String> = emptyList(),
    confirmLabel: String = L.t("確認", "Confirm"),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column {
                Text(message, fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 18.sp)
                if (details.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                        items(details.take(60)) {
                            Text("• $it", fontSize = T.Label, color = AppColors.TextPrimary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                    if (details.size > 60) {
                        Text(L.t("…等共 ${details.size} 項", "…${details.size} items in total"), fontSize = T.Micro, color = AppColors.TextTertiary, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = AppColors.WorkText)) {
                Text(confirmLabel, maxLines = 1, softWrap = false)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 服務關閉警示，兼第一次使用的開權限引導。
 *
 * ⚠️ 一次只問一項。一口氣列三項權限、三顆按鈕，第一次打開的人多半直接離開。
 *    順序：通知存取（只開這項就有訊息數與排行）→ 無障礙 → 最後才是使用紀錄。
 * ⚠️ 「本來有開、後來被關掉」要走下面的警示卡，不要跟「還沒開過」混在一起。
 * ⚠️ 每次重新安裝 App，Android 都會自動停用無障礙服務與通知存取權限，
 * 這是系統行為不是 bug。沒有明顯提示的話，使用者會誤以為是統計壞掉。
 */
@Composable
fun ServiceAlertBanner() {
    val context = LocalContext.current
    var accOn by remember { mutableStateOf(true) }
    var notifOn by remember { mutableStateOf(true) }
    var usageOn by remember { mutableStateOf(true) }
    val declines by DataRepository.permDeclines.collectAsState()
    val owner = LocalLifecycleOwner.current

    DisposableEffect(owner) {
        val obs = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_RESUME) {
                accOn = isAccessibilityServiceEnabled(context, ChatTrackerService::class.java)
                notifOn = isNotificationServiceEnabled(context)
                usageOn = hasUsageStatsPermission(context)
            }
        }
        owner.lifecycle.addObserver(obs)
        onDispose { owner.lifecycle.removeObserver(obs) }
    }

    // (種類, 名稱, 少了什麼, 按鈕文字)
    val missing = buildList {
        if (!notifOn) add(listOf("notif", L.t("通知存取", "Notification access"), L.t("訊息不會記錄", "messages aren't recorded"), L.t("開啟通知存取", "Notifications")))
        if (!accOn) add(listOf("access", L.t("無障礙服務", "Accessibility service"), L.t("聊天室停留時間不會記錄", "time in chat isn't recorded"), L.t("開啟無障礙", "Accessibility")))
        if (!usageOn) add(listOf("usage", L.t("使用紀錄存取", "Usage access"), L.t("看不到聊天 App 佔手機用量多少", "can't show chat apps' share of screen time"), L.t("開啟使用紀錄", "Usage")))
    }
    if (missing.isEmpty()) return
    val records by DataRepository.interactions.collectAsState()
    val accessEverOn by DataRepository.accessEverOn.collectAsState()
    // 已經有紀錄卻沒有通知存取 ＝ 本來開著
    val lost = missing.filter { (it[0] == "notif" && records.isNotEmpty()) || (it[0] == "access" && accessEverOn) }
    // 還沒開過的，挑下一個該問的。通知存取沒開之前不問別的。
    // ⚠️ 不要再加「有紀錄之後才問」：審查用的手機沒有聊天紀錄，走一般流程就看不到
    //    無障礙服務的說明，1.1.18（128）就是這樣被退件的。
    val next = when {
        lost.isNotEmpty() -> null
        !notifOn -> "notif"
        else -> missing.map { it[0] }.firstOrNull { (declines[it] ?: 0) < 2 }
    }

    var disclose by remember { mutableStateOf<String?>(null) }
    disclose?.let { k ->
        PermissionDisclosureDialog(k, onAgree = { disclose = null; openPermissionSettings(context, k) },
            onDismiss = { disclose = null })
    }

    // ⚠️ 每一項都拒絕過兩次以上 → 使用者就是不想開，只留一行灰字，不要再用大卡片催
    val quiet = if (lost.isNotEmpty()) lost.all { (declines[it[0]] ?: 0) >= 2 } else next == null || (declines[next] ?: 0) >= 2
    if (quiet) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                .clickable { disclose = missing.first()[0] }
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(L.t("未開啟：", "Off: ") + missing.joinToString(L.t("、", ", ")) { it[1] } + L.t("　不開也能用，只是少了這部分數據", "　The app still works without it — you just lose this data"),
                fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp, modifier = Modifier.weight(1f))
            Text(L.t("開啟 ›", "Open ›"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                maxLines = 1, softWrap = false, modifier = Modifier.padding(start = 8.dp))
        }
        return
    }

    if (next != null) {
        PermissionStepCard(next, onOpen = { disclose = next }, onLater = {
            // 後面那項也一起收起來，不然按完「先不用」馬上又跳出另一張
            DataRepository.snoozePermissions(missing.map { it[0] })
        })
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth()
            .background(AppColors.WorkBg, RoundedCornerShape(D.Radius))
            .border(1.dp, AppColors.WorkText.copy(alpha = 0.25f), RoundedCornerShape(D.Radius))
            .padding(D.CardPad)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Warning, contentDescription = null, tint = AppColors.WorkText, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(L.t("有些數據目前沒有記錄", "Some data isn't being recorded"), fontSize = T.Title, fontWeight = FontWeight.Bold, color = AppColors.WorkText,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(modifier = Modifier.height(5.dp))
        lost.forEach {
            Text(L.t("「", "\"") + it[1] + L.t("」未開啟 → ", "\" is off → ") + it[2], fontSize = T.Label,
                color = AppColors.WorkText.copy(alpha = 0.9f), lineHeight = 17.sp)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(L.t("不開也能用，只是少了這部分數據。重新安裝 App 時，Android 也會自動關掉這些權限。", "The app works without it — you just lose this data. Android also turns these off when you reinstall."),
            fontSize = T.Micro, color = AppColors.WorkText.copy(alpha = 0.75f), lineHeight = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            lost.forEach { m ->
                Button(
                    onClick = { disclose = m[0] },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.WorkText),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                ) { Text(m[3], fontSize = T.Label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
    }
}

/**
 * 還沒開過的權限，一次只問一項。這不是警示，用一般卡片的顏色。
 * ⚠️ 按鈕只負責叫出說明視窗（PermissionDisclosureDialog），不要直接跳系統設定。
 */
@Composable
private fun PermissionStepCard(kind: String, onOpen: () -> Unit, onLater: () -> Unit) {
    val (title, body, action) = when (kind) {
        "notif" -> Triple(
            L.t("開啟「通知存取」就能開始", "Turn on Notification access to start"),
            L.t("開了就會記錄訊息數、排行和聊天時段。其他權限可以之後再決定。\nApp 沒有網路權限，資料傳不出手機。", "This records message counts, your ranking and when you chat. You can decide on the other permissions later.\nThe app has no internet permission, so it can't send your data anywhere."),
            L.t("開啟通知存取", "Turn on Notification access"))
        "access" -> Triple(
            L.t("想知道在哪個聊天室待最久嗎？", "Want to see which chats you spend the most time in?"),
            L.t("需要另外開啟「無障礙服務」。不開也能繼續用。", "This needs the Accessibility service. The app keeps working without it."),
            L.t("看看怎麼開", "See how"))
        else -> Triple(
            L.t("想知道聊天佔手機多少時間嗎？", "Want to see how much of your screen time is chatting?"),
            L.t("需要另外開啟「使用紀錄存取」。不開也能繼續用。", "This needs Usage access. The app keeps working without it."),
            L.t("看看怎麼開", "See how"))
    }
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(AppColors.Surface, RoundedCornerShape(D.Radius))
            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(D.Radius))
            .padding(D.CardPad)
    ) {
        Text(title, fontSize = T.Title, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, lineHeight = 21.sp)
        Text(body, fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = onOpen, modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.ActiveBlue),
                shape = RoundedCornerShape(10.dp)
            ) { Text(action, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            if (kind != "notif") TextButton(onClick = onLater) {
                Text(L.t("先不用", "Not now"), fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
            }
        }
    }
}

/**
 * 長清單右側的捲動指示條，可以直接拖。
 *
 * ⚠️ 位置用「第幾筆」估算，不是像素。LazyColumn 的每一列高度不一定一樣，
 *    要拿到精確的像素位移得把所有列都量過，那就失去 lazy 的意義了。
 *    對「快速跳到中間」這個用途，用索引估算已經夠準。
 * ⚠️ 只有夠長的清單才畫。二十筆以內出現捲動條只是多一條線在旁邊晃。
 */
@Composable
fun BoxScope.ListScrollbar(listState: LazyListState, minItems: Int = 20) {
    val total = listState.layoutInfo.totalItemsCount
    if (total < minItems) return
    val scope = rememberCoroutineScope()
    val visible = listState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
    val maxIndex = (total - visible).coerceAtLeast(1)
    val progress = (listState.firstVisibleItemIndex.toFloat() / maxIndex).coerceIn(0f, 1f)
    val thumbFrac = (visible.toFloat() / total).coerceIn(0.06f, 1f)

    BoxWithConstraints(
        modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(20.dp)
            .pointerInput(total, maxIndex) {
                detectVerticalDragGestures { change, _ ->
                    val f = (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    scope.launch { listState.scrollToItem((f * maxIndex).toInt()) }
                }
            }
    ) {
        val trackH = maxHeight
        val thumbH = trackH * thumbFrac
        Box(
            modifier = Modifier.align(Alignment.TopEnd)
                .offset(y = (trackH - thumbH) * progress)
                .padding(end = 3.dp)
                .width(4.dp).height(thumbH)
                .clip(RoundedCornerShape(2.dp))
                .background(AppColors.BorderStrong.copy(alpha = 0.75f))
        )
    }
}

/** 捲動一段距離後浮出的回頂端按鈕 */
@Composable
fun BoxScope.ScrollTopButton(listState: LazyListState) {
    val show by remember { derivedStateOf { listState.firstVisibleItemIndex > 2 } }
    val scope = rememberCoroutineScope()
    AnimatedVisibility(
        visible = show,
        enter = fadeIn(), exit = fadeOut(),
        modifier = Modifier.align(Alignment.BottomEnd).padding(end = D.Gutter, bottom = 16.dp)
    ) {
        Box(
            modifier = Modifier.size(42.dp).shadow(6.dp, CircleShape).clip(CircleShape)
                .background(AppColors.BrandPrimary)
                .clickable { scope.launch { listState.animateScrollToItem(0) } },
            contentAlignment = Alignment.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = L.t("回到頂端", "Back to top"), tint = AppColors.OnBrand, modifier = Modifier.size(22.dp))
            }
        }
    }
}

/**
 * 未分類聯絡人的逐一快速分類。
 * 一次只問一位（依訊息數由多到少），避免一次面對幾百人不知從何開始。
 */
@Composable
fun QuickClassifyDialog(
    pending: List<SenderStat>,
    categories: List<ContactCategory>,
    onAssign: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var index by remember { mutableStateOf(0) }
    val current = pending.getOrNull(index)

    if (current == null) {
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = onDismiss,
            title = { Text(L.t("分類完成", "All sorted"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary) },
            text = { Text(L.t("這批未分類的聯絡人都處理完了。", "This batch of unsorted contacts is done."), fontSize = T.Body, color = AppColors.TextSecondary) },
            confirmButton = { Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) { Text(L.t("關閉", "Close")) } }
        )
        return
    }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("快速分類", "Quick sort"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(L.t("第 ${index + 1} / ${pending.size} 位", "${index + 1} of ${pending.size}"), fontSize = T.Label, color = AppColors.TextSecondary)
            }
        },
        text = {
            Column {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(AppColors.SurfaceAlt, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (current.isGroup) {
                            Box(modifier = Modifier.background(AppColors.GroupBg, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 1.dp)) {
                                Text(L.t("群", "groups"), color = AppColors.GroupText, fontSize = T.Micro, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(current.unifiedName, fontSize = T.Title, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        L.t("${current.msgCount} 則 · ${formatDuration(current.totalDurationSeconds)}", "${current.msgCount} msgs · ${formatDuration(current.totalDurationSeconds)}") +
                            (if (current.callCount > 0) L.t(" · ${current.callCount} 通", " · ${current.callCount} calls") else "") +
                            " · " + current.appNames.joinToString(L.t("／", " · ")) { appLabel(it) },
                        fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(L.t("選一個標籤", "Pick a tag"), fontSize = T.Micro, color = AppColors.TextSecondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                categories.filter { it.id != ContactCategory.OTHER.id }.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { cat ->
                            Box(
                                modifier = Modifier.weight(1f)
                                    .tagChip(cat, 8.dp)
                                    .clickable { onAssign(current.unifiedName, cat.id); index++ }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ContactCategory.displayLabel(cat), color = cat.color, fontSize = T.Body, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        repeat(2 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { index++ }) { Text(L.t("跳過", "Skip"), color = AppColors.TextSecondary) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("稍後再說", "Later"), color = AppColors.TextSecondary) } }
    )
}

/** 單一聯絡人的快速標籤選擇 */
@Composable
fun QuickTagDialog(
    name: String,
    categories: List<ContactCategory>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
    currentId: String? = null,
    onAddNew: (() -> Unit)? = null
) {
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("設定標籤", "Set tag"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(name, fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            // 標籤可能不少，超過畫面高度時要能捲
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())
            ) {
                categories.forEach { cat ->
                    val on = currentId == cat.id
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .tagChip(cat, 8.dp)
                            .then(if (on) Modifier.border(2.dp, cat.color, RoundedCornerShape(8.dp)) else Modifier)
                            .clickable { onPick(cat.id) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(cat.color))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(ContactCategory.displayLabel(cat), color = cat.color, fontSize = T.Body, fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        if (on) Text(L.t("目前", "Current"), color = cat.color, fontSize = T.Micro, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
                if (onAddNew != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.Background)
                            .clickable { onAddNew() }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = AppColors.ActiveBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(L.t("新增自訂標籤", "Add custom tag"), color = AppColors.ActiveBlue, fontSize = T.Body, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/** 多選時的底部操作列：批次設定標籤 */
@Composable
fun BoxScope.BatchTagBar(
    selectedCount: Int,
    totalCount: Int,
    categories: List<ContactCategory>,
    onSelectAll: () -> Unit,
    onApply: (String) -> Unit,
    onExit: () -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Surface(
        color = AppColors.Surface,
        shadowElevation = 12.dp,
        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = D.Gutter, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (selectedCount == 0) L.t("點列選取", "Tap a row to select") else L.t("已選 $selectedCount", "$selectedCount selected"),
                fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false
            )
            Text(
                if (selectedCount == totalCount && totalCount > 0) L.t("取消全選", "Deselect all") else L.t("全選", "Select all"),
                fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue, maxLines = 1, softWrap = false,
                modifier = Modifier.clickable { onSelectAll() }.padding(4.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Box {
                Button(
                    onClick = { open = true },
                    enabled = selectedCount > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) { Text(L.t("設定標籤", "Set tag"), fontSize = T.Label, maxLines = 1, softWrap = false) }
                DropdownMenu(expanded = open, onDismissRequest = { open = false }, modifier = Modifier.background(AppColors.Surface)) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(ContactCategory.displayLabel(cat), color = cat.color, fontWeight = FontWeight.Bold) },
                            onClick = { open = false; onApply(cat.id) }
                        )
                    }
                }
            }
            TextButton(onClick = onExit, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text(L.t("完成", "Done"), fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
            }
        }
    }
}

/** 區塊外框：白底、細框、小圓角 */
@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.fillMaxWidth()
            .background(AppColors.Surface, RoundedCornerShape(D.Radius))
            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(D.Radius))
            .padding(D.CardPad),
        content = content
    )
}

/**
 * 提醒卡：需要使用者處理、但還沒到「出事了」等級的通知。
 *
 * ⚠️ 不要再用「整塊粉紅底 + 兩顆整寬紅按鈕」。
 *    那是警告等級的視覺語言，但這些其實只是待辦提醒；
 *    滿版紅色一進聯絡人頁就搶走全部注意力，看起來像 App 壞了。
 *    改成白底卡 + 左側一條細色帶 + 文字型動作，跟銀行 App 的通知列同一個調性。
 * ⚠️ 左色帶用 height(IntrinsicSize.Min) + fillMaxHeight()，
 *    不要寫死高度 —— 卡片高度會隨字體縮放改變。
 */
@Composable
fun NoticeCard(
    title: String,
    subtitle: String? = null,
    accent: Color = AppColors.WorkText,
    onOpen: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    body: (@Composable ColumnScope.() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(12.dp))
            .height(IntrinsicSize.Min)
    ) {
        Box(modifier = Modifier.width(3.dp).fillMaxHeight().background(accent))
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp, top = 11.dp, bottom = 11.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                        .let { m -> if (onOpen != null) m.clip(RoundedCornerShape(6.dp)).clickable { onOpen() } else m }
                ) {
                    Text(title, fontSize = T.Body, fontWeight = FontWeight.Bold,
                        color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (subtitle != null) {
                        Text(subtitle, fontSize = T.Micro, color = AppColors.TextTertiary,
                            lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                }
                if (onOpen != null) {
                    Text("\u203a", fontSize = 17.sp, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                }
                if (onDismiss != null) {
                    Text("\u2715", fontSize = T.Label, color = AppColors.TextTertiary,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { onDismiss() }.padding(6.dp))
                }
            }
            body?.let { Spacer(modifier = Modifier.height(8.dp)); it() }
        }
    }
}

/** 提醒卡上的文字型動作。填色的只留給主要動作，其他一律描邊。 */
@Composable
fun NoticeAction(label: String, tint: Color, filled: Boolean = false, onClick: () -> Unit) {
    Text(
        label, fontSize = T.Label, fontWeight = FontWeight.Bold,
        color = if (filled) AppColors.OnTint else tint, maxLines = 1, softWrap = false,
        modifier = Modifier.clip(RoundedCornerShape(8.dp))
            .background(if (filled) tint else Color.Transparent)
            .let { m -> if (filled) m else m.border(1.dp, AppColors.BorderLight, RoundedCornerShape(8.dp)) }
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    )
}

/**
 * 標籤 chip 的底。
 *
 * ⚠️ 一般標籤是實心底色；「未分類」是透明底＋虛線框 ——
 *    它代表「還沒分」，不該長得像一個真正的標籤。
 *    全 App 的 chip 都走這裡，不要再各自寫 .background(cat.bgColor, ...)，
 *    不然新增樣式時會漏掉幾處。
 */
fun Modifier.tagChip(cat: ContactCategory, radius: Dp): Modifier =
    if (cat.dashed) this.drawBehind {
        val r = radius.toPx()
        drawRoundRect(
            color = cat.color.copy(alpha = 0.55f),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f)))
        )
    } else this.background(cat.bgColor, RoundedCornerShape(radius))

/**
 * 全部的社交人格類型。
 * 只告訴使用者「你是 X」卻不說還有哪些，那個結果就沒有參照點，看了等於沒看。
 */
@Composable
fun PersonaListDialog(current: SocialPersona, onDismiss: () -> Unit) {
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("社交人格", "Your social type"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = AppColors.TextPrimary)
                Text(L.t("依本期的訊息量、停留時間、平均訊息長度判定；換日期範圍可能換人格", "Based on this period's message count, chat time and average length — a different range may give a different type"),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 440.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(SocialPersona.ALL_TYPES, key = { it.title }) { p ->
                    val on = p.title == current.title
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (on) AppColors.ActiveBlue.copy(alpha = 0.08f) else AppColors.SurfaceAlt)
                            .then(if (on) Modifier.border(1.5.dp, AppColors.ActiveBlue, RoundedCornerShape(10.dp)) else Modifier)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(p.emoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(p.title, fontSize = T.Body, fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                                if (on) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(L.t("你目前", "You are"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.OnAccent,
                                        maxLines = 1, softWrap = false,
                                        modifier = Modifier.clip(RoundedCornerShape(5.dp)).background(AppColors.ActiveBlue)
                                            .padding(horizontal = 5.dp, vertical = 1.dp))
                                }
                            }
                            Text(p.description.substringBefore("\n"), fontSize = T.Label,
                                color = AppColors.TextSecondary, lineHeight = 17.sp)
                            val rule = p.description.substringAfter("\n", "").trim('(', ')', '（', '）')
                            if (rule.isNotBlank()) {
                                Text(L.t("判定：$rule", "Matched: $rule"), fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp,
                                    modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 讓文字塞得進甜甜圈的空心。
 *
 * ⚠️ 空心內徑只有約 65dp。「55123」「6h 57m」這種值用固定 17sp，
 *    系統字體一放大就溢出圓環（「總停留時數跑版」就是這個）。
 *    依字數與 fontScale 反推字級：中日文字算一個字寬，數字與英文算 0.6。
 */
fun fitInHoleSp(text: String, fontScale: Float, maxSp: Float, usableDp: Float = 56f): Float {
    val units = text.sumOf { c -> if (c.code >= 0x2E80) 1.0 else 0.6 }.toFloat().coerceAtLeast(1f)
    return (usableDp / units / fontScale.coerceAtLeast(1f)).coerceIn(8f, maxSp)
}

/**
 * 單行文字，放不下就縮小字級，不切掉也不加「…」。
 * ⚠️ 給數字和短按鈕用：「22h 55m」變成「22h 5…」等於沒有寫。長句子請讓它換行，不要用這個。
 */
@Composable
fun FitText(text: String, fontSize: androidx.compose.ui.unit.TextUnit, color: Color, modifier: Modifier = Modifier, fontWeight: FontWeight? = null) {
    var scale by remember(text, LocalDensity.current.fontScale, fontSize) { mutableStateOf(1f) }
    Text(text, fontSize = fontSize * scale, color = color, fontWeight = fontWeight, maxLines = 1, softWrap = false, modifier = modifier,
        onTextLayout = {
            // 一次算到位，不要一步一步縮：後面幾步不一定會再觸發
            val need = it.getLineRight(0) - it.getLineLeft(0)
            if (need > it.size.width + 0.5f) scale = (scale * it.size.width / need * 0.98f).coerceAtLeast(0.6f)
        })
}

/**
 * 區塊標題列：左標題、右可放切換器或說明。
 * 字體放大、一排放不下時，右邊那組會換到下一行。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SectionHead(title: String, trailing: (@Composable RowScope.() -> Unit)? = null) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, fontSize = T.Title, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.CenterVertically).padding(end = 8.dp))
        trailing?.let { Row(modifier = Modifier.align(Alignment.CenterVertically), verticalAlignment = Alignment.CenterVertically, content = it) }
    }
}

/**
 * 指標說明的小 ⓘ。
 * 以前解釋文字直接印在卡片下面，字小又佔位置；改成統一用這顆點開。
 */
@Composable
fun InfoDot(title: String, body: String, tint: Color = AppColors.TextTertiary) {
    var open by remember { mutableStateOf(false) }
    // ⚠️ 不要寫死 size()。以前是 20.dp 的圓框裝 13.sp 的字 ——
    //    系統字體放大之後字比框大，ⓘ 就被切掉一半。
    //    改成讓框跟著字長，點擊範圍靠 padding 撐開。
    Box(
        modifier = Modifier.clip(CircleShape).clickable { open = true }.padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text("ⓘ", fontSize = T.Label, color = tint, maxLines = 1, softWrap = false)
    }
    if (open) {
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { open = false },
            title = { Text(title, fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary) },
            text = { Text(body, fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 19.sp) },
            confirmButton = {
                Button(onClick = { open = false }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) {
                    Text(L.t("知道了", "Got it"))
                }
            }
        )
    }
}

/**
 * 甜甜圈圖。用在「佔比」類的資料 —— 標籤分佈、平台分佈。
 *
 * 佔比用角度比用長條直覺：一眼看得出誰過半。
 * 但小切片在圓餅上讀不出來，所以右邊一定要配圖例與百分比。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DonutChart(
    slices: List<Triple<String, Long, Color>>,
    centerLabel: String,
    centerValue: String,
    onSliceClick: ((String) -> Unit)? = null
) {
    val total = slices.sumOf { it.second }.coerceAtLeast(1L)
    // 點扇形＝預覽（中心顯示該項數字），長按＝下鑽。
    // 只有圖例能點的話，圖本身看起來像裝飾品。
    var picked by remember(slices.size) { mutableStateOf<Int?>(null) }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(116.dp)
                .pointerInput(slices) {
                    fun hit(offset: Offset): Int? {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val r = kotlin.math.sqrt(dx * dx + dy * dy)
                        val outer = minOf(size.width, size.height) / 2f
                        // 圓環內外緣之外的點擊不算（中間的空心與圓外都略過）
                        if (r > outer || r < outer * 0.45f) return null
                        // 從 12 點鐘方向順時針量角度，跟繪圖的 startAngle = -90 對齊
                        var deg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
                        if (deg < 0f) deg += 360f
                        var acc = 0f
                        slices.forEachIndexed { i, sl ->
                            val sweep = (sl.second.toFloat() / total) * 360f
                            if (deg >= acc && deg < acc + sweep) return i
                            acc += sweep
                        }
                        return null
                    }
                    detectTapGestures(
                        onTap = { off -> hit(off)?.let { i -> picked = if (picked == i) null else i } },
                        onLongPress = { off -> hit(off)?.let { i -> onSliceClick?.invoke(slices[i].first) } }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = size.minDimension * 0.22f
                val inset = stroke / 2f
                var startAngle = -90f
                slices.forEachIndexed { i, sl ->
                    val sweep = (sl.second.toFloat() / total) * 360f
                    if (sweep > 0f) {
                        val on = picked == i
                        drawArc(
                            color = if (picked == null || on) sl.third else sl.third.copy(alpha = 0.35f),
                            startAngle = startAngle, sweepAngle = sweep - 1.2f, useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - stroke, size.height - stroke),
                            style = Stroke(width = if (on) stroke * 1.25f else stroke, cap = StrokeCap.Butt)
                        )
                    }
                    startAngle += sweep
                }
            }
            val p = picked
            val fsc = LocalDensity.current.fontScale
            // 寬度鎖在空心裡面，字級依內容縮放
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.widthIn(max = 62.dp)) {
                if (p != null && p in slices.indices) {
                    val sl = slices[p]
                    val pctText = "${((sl.second.toFloat() / total) * 100).toInt()}%"
                    Text(pctText, fontSize = fitInHoleSp(pctText, fsc, 17f).sp,
                        fontWeight = FontWeight.Black, color = sl.third, maxLines = 1, softWrap = false)
                    Text(appLabel(sl.first), fontSize = fitInHoleSp(appLabel(sl.first), fsc, 9f).sp, color = AppColors.TextSecondary,
                        maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                } else {
                    Text(centerValue, fontSize = fitInHoleSp(centerValue, fsc, 17f).sp, fontWeight = FontWeight.Black,
                        color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                    Text(centerLabel, fontSize = fitInHoleSp(centerLabel, fsc, 9f).sp,
                        color = AppColors.TextTertiary, maxLines = 2, textAlign = TextAlign.Center, lineHeight = 10.sp)
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        // ⚠️ 「＋其他 N 項」以前只是一行灰字，看起來像按鈕卻按不下去。現在點了會展開。
        var showAllSlices by remember(slices.size) { mutableStateOf(false) }
        Column(modifier = Modifier.weight(1f)) {
            (if (showAllSlices) slices else slices.take(6)).forEachIndexed { i, sl ->
                val (name, v, c) = sl
                val pct = ((v.toFloat() / total) * 100).toInt()
                val on = picked == i
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .let { m ->
                            if (onSliceClick != null) m.combinedClickable(
                                onClick = { picked = if (on) null else i },
                                onLongClick = { onSliceClick(name) }
                            ) else m
                        }
                        .padding(vertical = 3.dp, horizontal = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(c))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(appLabel(name), fontSize = T.Label,
                        color = if (on) c else AppColors.TextPrimary,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text("$pct%", fontSize = T.Label, fontWeight = FontWeight.Bold,
                        color = if (on) c else AppColors.TextPrimary, maxLines = 1, softWrap = false)
                }
            }
            if (slices.size > 6) {
                Text(
                    if (showAllSlices) L.t("收合", "Collapse") else L.t("＋其他 ${slices.size - 6} 項", "＋${slices.size - 6} more"),
                    fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                    maxLines = 1, softWrap = false,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp))
                        .clickable { showAllSlices = !showAllSlices }
                        .padding(horizontal = 3.dp, vertical = 5.dp)
                )
            }

        }
    }
}

/** 小型分段切換器 */
@Composable
fun SegBar(options: List<Pair<String, String>>, current: String, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.background(AppColors.Background, RoundedCornerShape(7.dp)).padding(2.dp)) {
        options.forEach { (key, label) ->
            val on = key == current
            Box(
                modifier = Modifier.clip(RoundedCornerShape(5.dp))
                    .background(if (on) AppColors.Surface else Color.Transparent)
                    .clickable { onSelect(key) }
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(label, fontSize = T.Label, maxLines = 1, softWrap = false,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                    color = if (on) AppColors.TextPrimary else AppColors.TextSecondary)
            }
        }
    }
}

/** KPI 方塊 */
@Composable
fun KpiTile(
    label: String, value: String, sub: String?, accent: Color,
    modifier: Modifier = Modifier, onClick: (() -> Unit)? = null
) {
    // ⚠️ 不可以寫死 .height()。方塊高度是 dp、裡面的字是 sp，
    //    使用者把系統字體放大時 sp 會變大、dp 不會，第三行就會被裁掉。
    //    改成內容決定高度；同列要等高，由外層 Row 的 IntrinsicSize.Min + fillMaxHeight 負責。
    Column(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(D.Radius))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(D.Radius))
            .let { m -> if (onClick != null) m.clickable { onClick() } else m }
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(accent))
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, fontSize = T.Micro, color = AppColors.TextSecondary, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Spacer(modifier = Modifier.weight(1f))
        // 這裡的值可能是聯絡人名稱，長度不可控，必須省略而不是溢出裁切。
        // 不指定 lineHeight：用字型自己的行高才含得下中文下緣，寫死反而會裁字。
        Text(value, fontSize = T.KpiSm, fontWeight = FontWeight.Black, color = AppColors.TextPrimary,
            maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        FitText(sub ?: "", T.Micro, AppColors.TextTertiary)
    }
}

/** 表格資料列：色點 + 名稱 + 迷你長條 + 右側數值 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
fun DataRow(
    name: String,
    dotColor: Color,
    progress: Float,
    primary: String,
    secondary: String? = null,
    badge: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    // 名稱靠左、長條置中、數值靠右的單列表格。
    // ⚠️ 這個元件被平台分佈、標籤分佈、訊息長度、Top 5、聯絡人詳情共用，
    //    高度改一次全部跟著改。主／次數值以前上下疊成兩行、外加 7dp 上下留白，
    //    一列就要 ~39dp，五六列就吃掉半個螢幕。改成同一行並排 + 4dp 留白，
    //    一列 ~24dp，資訊完全沒少。
    Row(
        modifier = Modifier.fillMaxWidth()
            .let { if (onClick != null) it.clickable { onClick() } else it }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        Spacer(modifier = Modifier.width(6.dp))
        badge?.let { it(); Spacer(modifier = Modifier.width(4.dp)) }
        Text(
            name, fontSize = T.Body, fontWeight = FontWeight.Medium, color = AppColors.TextPrimary,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 6.dp)
        )
        Box(modifier = Modifier.width(48.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(AppColors.Background)) {
            Box(modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).fillMaxHeight().background(dotColor))
        }
        Spacer(modifier = Modifier.width(8.dp))
        // ⚠️ 主／次數值各自給固定欄寬並靠右，整欄的數字才會對齊。
        //    只用 Row 排在一起的話，名稱長度不同就會參差不齊。
        Text(primary, fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
            maxLines = 1, softWrap = false, textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 52.dp))
        if (secondary != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(secondary, fontSize = T.Micro, color = AppColors.TextTertiary,
                maxLines = 1, softWrap = false, textAlign = TextAlign.End,
                modifier = Modifier.widthIn(min = 46.dp))
        }
    }
}

/** 變化幅度徽章 */
@Composable
fun DeltaBadge(pct: Int?) {
    if (pct == null) {
        Text("—", fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
        return
    }
    val up = pct >= 0
    val c = if (up) AppColors.Positive else AppColors.WorkText
    Text(
        (if (up) "▲" else "▼") + "${kotlin.math.abs(pct)}%",
        fontSize = T.Micro, fontWeight = FontWeight.Bold, color = c, maxLines = 1, softWrap = false,
        modifier = Modifier.background(c.copy(alpha = 0.10f), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 1.dp)
    )
}

/** 兩欄小統計 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
fun StatPair(
    label: String, value: String, sub: String? = null,
    modifier: Modifier = Modifier, onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(AppColors.SurfaceAlt)
            .let { m ->
                if (onClick != null) m.combinedClickable(onClick = onClick, onLongClick = onClick) else m
            }
            .padding(horizontal = 9.dp, vertical = 7.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = T.Micro, color = AppColors.TextSecondary, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
            // 可以點的要看得出來，否則使用者不會知道還有東西
            if (onClick != null) {
                Spacer(modifier = Modifier.width(3.dp))
                Text("›", fontSize = T.Body, color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
            }
        }
        Text(value, fontSize = T.KpiSm, fontWeight = FontWeight.Black, color = AppColors.TextPrimary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        // ⚠️ 副標一定要畫，沒有就畫空字串。這個元件都是兩兩並排，
        //    只要一格有副標、另一格沒有，兩格高度就會差一行，看起來就是跑版。
        FitText(sub ?: "", T.Micro, AppColors.TextTertiary)
    }
}

/** 逐日趨勢長條圖 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
fun TrendChart(points: List<TrendPoint>, showDuration: Boolean) {
    if (points.isEmpty()) {
        Text(L.t("尚無資料", "No data yet"), fontSize = T.Label, color = AppColors.TextSecondary)
        return
    }
    val max = points.maxOf { if (showDuration) it.durationSeconds else it.msgCount.toLong() }.coerceAtLeast(1L)
    var picked by remember { mutableStateOf<TrendPoint?>(null) }
    val dayFmt = remember(L.isEn) { dayWithWeekFormat() }
    Column {
        // 選到的那天顯示在圖上方，不用另外跳對話框
        Box(modifier = Modifier.fillMaxWidth().heightIn(min = 26.dp), contentAlignment = Alignment.CenterStart) {
            val p = picked
            if (p != null) {
                Text(
                    dayFmt.format(Date(p.dayStart)) + " · " + p.msgCount + L.t(" 則 · 停留 ", " msgs · ") + formatDuration(p.durationSeconds),
                    fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.Chart.primary, maxLines = 1, softWrap = false
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(84.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            points.forEach { pt ->
                val v = if (showDuration) pt.durationSeconds else pt.msgCount.toLong()
                val frac = (v.toFloat() / max).coerceIn(if (v > 0) 0.04f else 0.02f, 1f)
                val on = picked?.dayStart == pt.dayStart
                // 整根欄位都要可點：只有長條可點的話矮的那幾天根本點不到
                Column(
                    // ⚠️ 長按要跟點擊做同一件事。
                    //    手指停在長條上等它出現說明是很自然的動作，
                    //    只綁 onClick 的話長按等於什麼都沒發生，使用者會以為圖表壞了。
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .combinedClickable(
                            onClick = { picked = if (on) null else pt },
                            onLongClick = { picked = pt }
                        ),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().fillMaxHeight(frac)
                            .background(
                                if (on) AppColors.BrandPrimary else if (v > 0) AppColors.Chart.primary else AppColors.BorderLight,
                                RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                            )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(points.first().label, fontSize = T.Micro, color = AppColors.TextTertiary)
            Text(L.t("最高 ", "peak ") + (if (showDuration) formatDuration(max) else L.t("$max 則", "$max msgs")), fontSize = T.Micro, color = AppColors.TextTertiary)
            Text(points.last().label, fontSize = T.Micro, color = AppColors.TextTertiary)
        }
    }
}

/** 近數週每日活躍密度圖 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
fun ContributionGrid(data: List<ContribDay>, weekStartDay: Int = Calendar.MONDAY) {
    if (data.isEmpty()) return
    val max = data.maxOf { it.count }.coerceAtLeast(1)
    val cal = remember { Calendar.getInstance() }

    // 對齊星期：第一欄可能不是完整的一週，前面補空格
    // ⚠️ 這裡以前寫死從週日開始，設定頁的「一週起始日」對它完全沒作用 ——
    //    使用者選週一，貢獻格還是週日開頭，兩邊對不起來。
    val firstDow = remember(data, weekStartDay) {
        cal.timeInMillis = data.first().dayStart
        (cal.get(Calendar.DAY_OF_WEEK) - weekStartDay + 7) % 7
    }
    val cells: List<ContribDay?> = remember(data, firstDow) {
        List(firstDow) { null } + data
    }
    val weekLabels = remember(weekStartDay) { rotatedWeekLabels(weekStartDay) }

    var picked by remember { mutableStateOf<ContribDay?>(null) }
    val dayFmt = remember(L.isEn) { dayWithWeekFormat() }

    Column {

        // ⚠️ 星期標籤與格子的邊長必須是「同一個數字」。
        //    舊寫法讓兩邊各自用 aspectRatio(1f) 推導高度：
        //    標籤區寬 20dp → 每格 20dp；格子區是 weight 平分 → 每格約 22dp。
        //    差 2dp，堆七列就差十幾 dp，看起來就是沒對齊。
        //    改成自己算邊長，兩邊都用 .size(cell)。
        val allWeeks = remember(cells) { cells.chunked(7) }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // 字是 sp、欄寬是 dp，要跟著字體大小一起放大，不然星期會被切掉
            val labelW = (if (L.isEn) 20.dp else 18.dp) * LocalDensity.current.fontScale.coerceAtLeast(1f)
            val gap = 2.dp
            // ⚠️ 格子邊長同時也是「星期」標籤那一列的高度。
            //    塞滿 17 週時每格只剩約 16dp，使用者把系統字體放大後
            //    9sp 的中文連行高都不夠，字就被切掉 —— 這是「字還是被卡掉」的原因。
            //    所以先訂下最小格子邊長，再回推畫得下幾週，多的週直接不顯示。
            val minCell = 20.dp
            val avail = maxWidth - labelW - 4.dp
            val fitWeeks = ((avail + gap) / (minCell + gap)).toInt().coerceIn(4, 26)
            val weeks = if (allWeeks.size > fitWeeks) allWeeks.takeLast(fitWeeks) else allWeeks
            val cell = ((avail - gap * (weeks.size - 1).coerceAtLeast(0)) /
                weeks.size.coerceAtLeast(1)).coerceIn(minCell, 32.dp)

            Column {
                // 月份刻度：橫軸到底是哪段時間，光看格子看不出來
                Row(modifier = Modifier.padding(start = labelW + 4.dp, bottom = 3.dp), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    val mcal = Calendar.getInstance()
                    var lastMonth = -1
                    weeks.forEach { week ->
                        val firstDay = week.firstOrNull { it != null }
                        val m = if (firstDay != null) {
                            mcal.timeInMillis = firstDay.dayStart
                            mcal.get(Calendar.MONTH)
                        } else -1
                        val showLabel = m >= 0 && m != lastMonth
                        if (showLabel) lastMonth = m
                        Box(modifier = Modifier.width(cell)) {
                            if (showLabel) {
                                Text(L.t("${m + 1}月", "${m + 1}"), fontSize = 8.sp, color = AppColors.TextTertiary,
                                    maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            Row {
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    weekLabels.forEach {
                        Box(modifier = Modifier.width(labelW).height(cell), contentAlignment = Alignment.CenterStart) {
                            Text(it, fontSize = 9.sp, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    weeks.forEach { week ->
                        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                            week.forEach { cellData ->
                                val c = cellData?.count
                                val on = cellData != null && picked?.dayStart == cellData.dayStart
                                // ⚠️ 圖表一律用 ActiveBlue（主題色），不要用 Positive。
                                //    Positive 是「上升／正向」的語意色，拿來畫格子會讓
                                //    這張圖跟隔壁那張藍色的熱力圖看起來像兩個 App。
                                val bg = when {
                                    cellData == null -> Color.Transparent
                                    c == 0 -> AppColors.BorderLight.copy(alpha = 0.5f)
                                    else -> AppColors.Chart.primary.copy(alpha = 0.25f + 0.75f * (c!!.toFloat() / max))
                                }
                                Box(
                                    modifier = Modifier.size(cell)
                                        .background(bg, RoundedCornerShape(2.dp))
                                        .then(if (on) Modifier.border(1.5.dp, AppColors.BrandPrimary, RoundedCornerShape(2.dp)) else Modifier)
                                        .then(
                                            if (cellData != null) Modifier.combinedClickable(
                                                onClick = { picked = if (on) null else cellData },
                                                onLongClick = { picked = cellData }
                                            ) else Modifier
                                        )
                                )
                            }
                            repeat(7 - week.size) { Spacer(modifier = Modifier.size(cell)) }
                        }
                    }
                }
            }
            }
        }
        picked?.let { d ->
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().background(AppColors.SurfaceAlt, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dayFmt.format(Date(d.dayStart)), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                Text(
                    // 次數＋人數一起看才有意義：50 則全來自同一人 vs 來自 10 個人差很多
                    L.t("${d.count} 次 · ${d.people} 人", "${d.count} times · ${d.people} people"),
                    fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.Chart.primary, maxLines = 1, softWrap = false
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        // 圖例那一行本來右邊是空的 —— 把「一欄＝一週」塞在左邊，
        // 不用另外開一行小字就能講清楚橫軸是什麼。
        /**
         * ⚠️ 軸說明與色階圖例分兩行，不要並排。
         *    以前是 SpaceBetween 的一列，兩邊都 maxLines=1 + softWrap=false；
         *    中文剛好塞得下，英文長了一截就直接疊在一起 ——
         *    畫面上會看到「0–23hlow ████ high (p」這種黏成一團的字。
         *    分兩行在兩種語言下都安全，也不用為了排版去縮寫英文。
         */
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(L.t("每一欄＝一週", "Each column = one week"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
            Spacer(modifier = Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
            Text(L.t("少", "low"), fontSize = T.Micro, color = AppColors.TextTertiary)
            Spacer(modifier = Modifier.width(4.dp))
            listOf(0f, 0.3f, 0.55f, 0.8f, 1f).forEach { a ->
                Box(modifier = Modifier.size(9.dp).background(
                    if (a == 0f) AppColors.BorderLight.copy(alpha = 0.5f) else AppColors.Chart.primary.copy(alpha = 0.25f + 0.75f * a),
                    RoundedCornerShape(2.dp)
                ))
                Spacer(modifier = Modifier.width(2.dp))
            }
            Spacer(modifier = Modifier.width(2.dp))
            Text(L.t("多（最高 $max）", "high (peak $max)"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
            }
        }
        val avgPeople = data.filter { it.count > 0 }.let { d -> if (d.isEmpty()) 0 else d.sumOf { it.people } / d.size }
        if (avgPeople > 0) {
            Text(L.t("平均每天 $avgPeople 人", "$avgPeople people a day on average"), fontSize = T.Micro, color = AppColors.TextTertiary,
                modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/** 水平比例條（群組 vs 個人之類的二分佔比） */
@Composable
@OptIn(ExperimentalFoundationApi::class)
fun SplitBar(
    leftLabel: String, leftValue: Long, rightLabel: String, rightValue: Long,
    leftColor: Color, rightColor: Color,
    // ⚠️ fmt 必須留在最後一個參數：呼叫端都是用尾隨 lambda 傳它的，
    //    把別的參數排在它後面會讓尾隨 lambda 改綁到那個參數上。
    onLeftClick: (() -> Unit)? = null, onRightClick: (() -> Unit)? = null,
    fmt: (Long) -> String
) {
    val total = (leftValue + rightValue).coerceAtLeast(1L)
    // ⚠️ 某一邊是 0 的時候也要留一截顏色（4%）。
    //    寬度給 0 的話那一邊會整個消失，看起來像圖表壞了 ——
    //    使用者分不出「這一邊是 0」跟「這張圖沒畫出來」。
    //    也順便讓那一截可以點，行為跟有值時一致。
    val leftFrac = when {
        leftValue == 0L && rightValue == 0L -> 0.5f
        else -> (leftValue.toFloat() / total).coerceIn(0.04f, 0.96f)
    }
    // 長條與底下的圖例都可點：使用者想點哪邊看哪邊，兩處都要有反應
    Column {
        Row(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
            Box(
                modifier = Modifier.weight(leftFrac).fillMaxHeight()
                    .background(leftColor)
                    .let { m -> if (onLeftClick != null) m.combinedClickable(onClick = onLeftClick, onLongClick = onLeftClick) else m }
            )
            Box(
                modifier = Modifier.weight(1f - leftFrac).fillMaxHeight()
                    .background(rightColor)
                    .let { m -> if (onRightClick != null) m.combinedClickable(onClick = onRightClick, onLongClick = onRightClick) else m }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                    .let { m -> if (onLeftClick != null) m.clickable { onLeftClick() } else m }
                    .padding(vertical = 3.dp, horizontal = 2.dp)
            ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(leftColor))
                Spacer(modifier = Modifier.width(4.dp))
                Text("$leftLabel ${fmt(leftValue)} · ${(leftValue * 100 / total)}%", fontSize = T.Micro, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                    .let { m -> if (onRightClick != null) m.clickable { onRightClick() } else m }
                    .padding(vertical = 3.dp, horizontal = 2.dp)
            ) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(rightColor))
                Spacer(modifier = Modifier.width(4.dp))
                Text("$rightLabel ${fmt(rightValue)} · ${(rightValue * 100 / total)}%", fontSize = T.Micro, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
            }
        }
    }
}

// ══════════════════════════════════════════
//  洞察（深度分析）
// ══════════════════════════════════════════

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun InsightsView(viewModel: RelateViewModel) {
    val records by viewModel.interactions.collectAsState()
    val aliases by viewModel.aliases.collectAsState()
    val categoriesMap by viewModel.categories.collectAsState()
    val availableCats by viewModel.availableCategories.collectAsState()
    val filter by viewModel.timeFilter.collectAsState()
    val weekStartDay by viewModel.weekStartDay.collectAsState()
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    // 圖表點下去要看得到「是哪些人」，不能只給一個總數
    var drill by remember { mutableStateOf<Pair<String, List<SenderStat>>?>(null) }
    // 下鑽結果裡每個人的通話紀錄，給對話框列出「每一通多久」
    var drillCalls by remember { mutableStateOf<Map<String, List<InteractionRecord>>>(emptyMap()) }
    val wordFreq by viewModel.wordFreq.collectAsState()
    val wordSenders by viewModel.wordSenders.collectAsState()
    val wordDays by viewModel.wordDays.collectAsState()
    val wordSince by viewModel.wordDaysSince.collectAsState()
    // ⚠️ 在 remember 裡算沒問題：逐日表最多 90 天 × 250 個詞，
    //    跟排行榜那種要掃全表的運算不是同一個量級，不需要 produceState。
    val wordScope = remember(wordFreq, wordDays, wordSince, filter, weekStartDay) {
        scopeWords(
            wordFreq, wordDays, wordSince,
            viewModel.rangeOf(filter, weekStartDay),
            when (filter.type) {
                FilterType.SPECIFIC_DAY -> L.t("這一天", "This day")
                FilterType.WEEK -> L.t("這一週", "This week")
                FilterType.RANGE -> L.t("這段期間", "This range")
                FilterType.ALL -> L.t("全期間", "All time")
            }
        )
    }
    val secOrder by viewModel.sectionOrder.collectAsState()
    val secHidden by viewModel.hiddenSections.collectAsState()
    var showSectionEditor by remember { mutableStateOf(false) }
    // 「新出現的人」點下去就能改標籤，不用記住名字再切去聯絡人頁找
    var tagTarget by remember { mutableStateOf<String?>(null) }
    // 依存檔順序排好的完整區塊清單；沒排到的接在後面
    val orderedMeta = remember(secOrder) {
        val byId = INSIGHT_SECTIONS.associateBy { it.first }
        secOrder.mapNotNull { byId[it] } + INSIGHT_SECTIONS.filter { it.first !in secOrder }
    }

    /** 從目前篩選範圍內挑出符合條件的紀錄，算成排行後開對話框 */
    fun drillInto(title: String, predicate: (InteractionRecord) -> Boolean) {
        val rs = viewModel.getFilteredRecords(records, filter).filter(predicate)
        drillCalls = viewModel.groupCallsByPerson(rs, aliases)
        drill = title to viewModel.getDrillLeaderboard(rs, categoriesMap, aliases, availableCats)
    }

    // 十幾項統計一次算完並丟到背景執行緒；同步做會直接凍住畫面
    val b by produceState(
        viewModel.cachedInsights,
        records, filter, weekStartDay, categoriesMap, aliases, availableCats
    ) {
        delay(300)
        // ⚠️ 不要在這裡把 value 標成 ready = false。
        //    那會讓畫面上的內容整個消失換成轉圈圈，捲動位置跟著歸零 ——
        //    每來一則通知、每切一次日期都跳回最上面，就是這一行造成的。
        //    舊資料先留著，算完再換掉；只有「從來沒算過」時才會是 ready = false。
        val next = withContext(Dispatchers.Default) {
            runCatching {
                viewModel.buildInsights(records, filter, weekStartDay, categoriesMap, aliases, availableCats)
            }
        }
        next.getOrNull()?.let { value = it }
            ?: next.exceptionOrNull()?.let { viewModel.recordError("buildInsights", it) }
    }

    drill?.let { (title, stats) ->
        OverviewDetailDialog(title = title, stats = stats, callsByPerson = drillCalls) { drill = null }
    }

    if (showSectionEditor) {
        SectionOrderDialog(
            sections = orderedMeta,
            hidden = secHidden,
            onMove = { id, delta ->
                val cur = orderedMeta.map { it.first }.toMutableList()
                val i = cur.indexOf(id)
                val j = i + delta
                if (i >= 0 && j in cur.indices) {
                    cur[i] = cur[j].also { cur[j] = cur[i] }
                    viewModel.setSectionOrder(cur)
                }
            },
            onToggle = { viewModel.toggleSectionHidden(it) },
            onReset = { viewModel.resetSections() },
            onDismiss = { showSectionEditor = false }
        )
    }

    tagTarget?.let { t ->
        QuickTagDialog(
            name = t,
            categories = availableCats,
            currentId = categoriesMap[t],
            onPick = { catId -> viewModel.setCategory(t, catId); tagTarget = null },
            onDismiss = { tagTarget = null }
        )
    }

    Box(modifier = Modifier.fillMaxSize()
        // 左右滑動換上一期／下一期，跟日期列上的 ‹ › 同一件事
        .dateSwipe(filter, viewModel::setTimeFilter)) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(D.Gutter),
            verticalArrangement = Arrangement.spacedBy(D.Gap)
        ) {
            item { ServiceAlertBanner() }
            // 排序入口以前埋在整頁最下面（要滑到底才看得到），
            // 後來拉上來自己站一列，但整列只有右邊一顆按鈕，白白吃掉一個列高。
            // 現在掛在日期列右邊，不佔任何額外垂直空間。
            stickyHeader {
                StickyDateBar(filter, viewModel::setTimeFilter, weekStartDay) {
                    Row(
                        modifier = Modifier.fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AppColors.Surface)
                            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(10.dp))
                            .clickable { showSectionEditor = true }
                            .padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("☰", fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(L.t("排序", "Arrange"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                            color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                    }
                }
            }

            // ⚠️ 只有「這輩子第一次算」才整頁轉圈。
            //    重算期間照樣顯示上一份結果，使用者才不會每切一次日期就看到空白頁。
            if (!b.ready) {
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp, color = AppColors.ActiveBlue)
                    }
                }
                return@LazyColumn
            }

            if (records.isEmpty()) {
                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(L.t("還沒有資料可以分析", "Nothing to analyse yet"), fontSize = T.Title, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(L.t("開始記錄後，這裡會出現趨勢、集中度、活躍度等分析", "Once recording starts, trends, concentration and activity show up here"), fontSize = T.Label, color = AppColors.TextSecondary,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(top = 6.dp))
                    }
                }
                return@LazyColumn
            }

            // ⚠️ 這些區塊不是直接 item{} 出去，而是先收集成清單，
            //    再依使用者存的順序輸出，並跳過被隱藏的。
            //    收集與輸出都在同一個 content lambda 裡，收集在前、輸出在後，
            //    所以順序是對的；容器宣告在 lambda 內，每次重組都是新的，不會累加。
            val sections = ArrayList<Sec>()

            // ── 1. 與上期比較 ──
            b.deltas?.let { (dur, msg, ppl) ->
                sections.add(Sec("delta", L.t("與上期比較", "vs last period")) {
                    Panel {
                        SectionHead(L.t("與上期比較", "vs last period")) {
                            Text(L.t("同長度的前一區間", "the previous period of equal length"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                Triple(L.t("訊息", "Messages"), L.t("${msg.current} 則", "${msg.current} msgs"), msg.deltaPct),
                                Triple(L.t("停留時間", "Time in chat"), formatDuration(dur.current), dur.deltaPct),
                                Triple(L.t("互動對象", "People"), L.t("${ppl.current} 位", "${ppl.current} people"), ppl.deltaPct)
                            ).forEach { (l, v, d) ->
                                Column(modifier = Modifier.weight(1f).background(AppColors.SurfaceAlt, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 7.dp)) {
                                    Text(l, fontSize = T.Micro, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    FitText(v, T.KpiSm, AppColors.TextPrimary, fontWeight = FontWeight.Black)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    DeltaBadge(d)
                                }
                            }
                        }
                    }
                })
            }

            // ── 2. 逐日趨勢 ──
            // ⚠️ 只有一天的時候不要畫。一根長條會撐滿整張圖（寬度平分、高度必然是 100%），
            //    看起來就是一大塊色塊，而且「趨勢」本來就需要至少兩個點才成立。
            //    單日想看細節，下面的「幾點在聊」與「時段分佈」才是對的圖。
            if (b.trend.size >= 2) {
                sections.add(Sec("trend", L.t("逐日趨勢", "Daily trend")) {
                    val (mode, setMode) = remember { mutableStateOf("M") }
                    Panel {
                        SectionHead(L.t("逐日趨勢", "Daily trend")) {
                            SegBar(listOf("M" to L.t("訊息", "Messages"), "D" to L.t("時長", "Duration")), mode, setMode)
                        }
                        TrendChart(b.trend, mode == "D")
                    }
                })
            }

            // ── 3. 平均與極值 ──
            sections.add(Sec("avg", L.t("每日平均", "Daily average")) {
                Panel {
                    SectionHead(L.t("每日平均", "Daily average"))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatPair(L.t("平均每日訊息", "Avg messages per day"), L.t("${b.extras.avgMsgPerActiveDay} 則", "${b.extras.avgMsgPerActiveDay} msgs"), L.t("以有活動的日子計", "counting only active days"), Modifier.weight(1f))
                        StatPair(L.t("平均每日停留", "Avg time per day"), formatDuration(b.extras.avgDurPerActiveDay), null, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatPair(L.t("最忙的一天", "Busiest day"), b.extras.busiestDayLabel, L.t("${b.extras.busiestDayCount} 則", "${b.extras.busiestDayCount} msgs"), Modifier.weight(1f)) {
                            val day = b.extras.busiestDayStart
                            drillInto(L.t("${b.extras.busiestDayLabel} 的互動對象", "People on ${b.extras.busiestDayLabel}")) { r ->
                                startOfDayMs(r.timestamp) == day
                            }
                        }
                        StatPair(L.t("最長單次停留", "Longest single stay"), formatDuration(b.extras.longestSessionSec), null, Modifier.weight(1f))
                    }
                }
            })

            // ── 4. 哪幾天在聊（日曆格子圖）──
            sections.add(Sec("contrib", L.t("哪幾天在聊", "Days you chat")) {
                Panel {
                    SectionHead(L.t("哪幾天在聊", "Days you chat")) {
                        InfoDot(
                            L.t("哪幾天在聊", "Days you chat"),
                            L.t("一格＝一天。橫向由左到右**一欄就是一週**，縱向由上到下是星期幾。\n", "One cell is one day. Each column left to right is a week; rows top to bottom are the days of the week.\n") +
                                L.t("顏色越深表示那天互動越多，點任一格會顯示當天的實際次數與聊天人數。\n\n", "Darker means more activity that day. Tap any cell for the actual count and how many people.\n\n") +
                                L.t("跟「幾點在聊」的差別：\n", "How this differs from Hours you chat:\n") +
                                L.t("這張看的是**日曆** —— 最近幾個月裡，哪幾天熱、哪幾天整片空白。\n", "This one is a calendar: over the last few months, which days were busy and which were empty.\n") +
                                L.t("那張看的是**時鐘** —— 一天二十四小時裡，哪幾個鐘頭熱。\n\n", "That one is a clock: which hours of the day are busy.\n\n") +
                                L.t("整片偏白代表那段時間幾乎沒在用通訊軟體，或服務被關掉沒記錄到。", "A mostly blank area means you barely used chat apps then, or the service was off and nothing was recorded.")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L.t("近 17 週", "Last 17 weeks"), fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                    }
                    ContributionGrid(b.contrib, weekStartDay)
                }
            })

            // ── 5. 活躍天數 ──
            sections.add(Sec("timeofday", L.t("時段分佈", "Time of day")) {
                TimeOfDayCard(b.timeStats) { title, pred -> drillInto(title, pred) }
            })

            sections.add(Sec("heatmap", L.t("幾點在聊", "Hours you chat")) {
                WeekHourHeatmapCard(b.heatmap, weekStartDay)
            })

            sections.add(Sec("words", L.t("常用詞", "Common words")) {
                TopWordsCard(wordScope, wordSenders)
            })

            // 「活躍天數」區塊已拿掉（v3.24）：多數人天天都在聊，
            // 覆蓋率幾乎永遠接近 100%，看不出任何東西。

            // ── 6. 社交集中度 ──
            sections.add(Sec("conc", L.t("社交集中度", "Social concentration")) {
                Panel {
                    SectionHead(L.t("社交集中度", "Social concentration")) {
                        InfoDot(
                            L.t("社交集中度怎麼看", "Reading social concentration"),
                            L.t("集中指數用的是吉尼係數（Gini），衡量你的互動「有多不平均」。\n\n", "The concentration score is a Gini coefficient: how unevenly your attention is spread.\n\n") +
                                L.t("0 = 每個人分到的注意力完全一樣；100 = 全部集中在一個人身上。\n\n", "0 means everyone gets exactly the same attention; 100 means it all goes to one person.\n\n") +
                                L.t("一般人大約落在 50-70：有幾個很常聯絡的人，其餘偶爾往來。\n", "Most people land between 50 and 70: a few you talk to constantly, the rest now and then.\n") +
                                L.t("數字偏高不代表不好，只代表你的社交圈很集中。\n\n", "A high number isn't bad — it just means your circle is concentrated.\n\n") +
                                L.t("第一名／前三名佔比則是直接看他們吃掉多少比例。", "The top 1 and top 3 shares simply show how much of the total they take.")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatPair(L.t("互動對象", "People"), L.t("${b.conc.activeContacts} 位", "${b.conc.activeContacts} people"), null, Modifier.weight(1f))
                        StatPair(L.t("集中指數", "Concentration"), "${b.conc.gini}", L.t("0 平均 · 100 極度集中", "0 even · 100 highly concentrated"), Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatPair(L.t("第一名佔比", "Top 1 share"), "${b.conc.top1Pct}%", null, Modifier.weight(1f))
                        StatPair(L.t("前三名佔比", "Top 3 share"), "${b.conc.top3Pct}%", null, Modifier.weight(1f))
                    }
                }
            })

            // ── 7. 訊息 vs 停留（一體兩面） ──

            // ── 8. 平日 vs 週末 ──
            sections.add(Sec("weekday", L.t("平日 vs 週末", "Weekday vs weekend")) {
                Panel {
                    SectionHead(L.t("平日 vs 週末", "Weekday vs weekend"))
                    SplitBar(
                        L.t("平日", "Weekdays"), b.extras.weekdayMsgs.toLong(), L.t("週末", "Weekend"), b.extras.weekendMsgs.toLong(),
                        AppColors.ActiveBlue, AppColors.WorkText,
                        onLeftClick = { drillInto(L.t("平日的互動對象", "Weekday contacts")) { r -> !isWeekend(r.timestamp) } },
                        onRightClick = { drillInto(L.t("週末的互動對象", "Weekend contacts")) { r -> isWeekend(r.timestamp) } }
                    ) { L.t("$it 則", "$it msgs") }
                }
            })

            // ── 9. 群組 vs 個人 ──

            // ── 10. 深夜社交 ──
            sections.add(Sec("night", L.t("深夜社交", "Late-night chats")) {
                Panel {
                    SectionHead(L.t("深夜社交指數", "Late-night index")) {
                        InfoDot(
                            L.t("深夜社交指數怎麼看", "Reading the late-night index"),
                            L.t("統計 23:00-05:00 之間的互動佔全部的比例。\n\n", "The share of all your activity that happens between 11 PM and 5 AM.\n\n") +
                                L.t("比例高代表你的社交重心在深夜；這通常也跟睡眠時間有關。\n", "A high share means your social life sits late at night, which usually says something about your sleep too.\n") +
                                L.t("這個數字沒有好壞，只是讓你看見自己的作息樣貌。", "There is no good or bad score here — it just shows you your own rhythm.")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("22:00 – 04:59", fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${b.nightPct}%", fontSize = T.Kpi, fontWeight = FontWeight.Black, color = AppColors.TextPrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            when {
                                b.nightPct >= 40 -> L.t("深夜是你的主場，注意作息", "Late nights are your prime time — watch your sleep")
                                b.nightPct >= 20 -> L.t("有一定比例的深夜互動", "a fair share of late-night activity")
                                else -> L.t("作息規律，深夜互動不多", "Regular hours, little late-night chatting")
                            },
                            fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            })

            // ── 11. 通話統計 ──
            if (b.calls.total > 0) {
            }

            // ── 12. 訊息長度分佈 ──
            if (b.lengths.isNotEmpty()) {
            }

            // ── 13. 連續互動排行 ──
            if (b.streaks.isNotEmpty()) {
                sections.add(Sec("streaks", L.t("連續互動排行", "Longest streaks")) {
                    Panel {
                        SectionHead(L.t("連續互動天數", "Streak")) {
                            // 連續天數本質上是長期指標，切到單日看「這天的連續天數」沒有意義
                            ScopeTag(L.t("全期間 · 到今天為止", "All time · up to today"))
                        }
                        val maxS = b.streaks.first().second.toFloat().coerceAtLeast(1f)
                        b.streaks.forEach { (name, days) ->
                            DataRow(name = name, dotColor = AppColors.Positive, progress = days / maxS, primary = L.t("$days 天", "$days days"))
                        }
                    }
                })
            }

            // ── 14. 跨平台聯絡 ──
            if (b.cross.isNotEmpty()) {
                sections.add(Sec("cross", L.t("跨平台聯絡", "Cross-app contacts")) {
                    Panel {
                        SectionHead(L.t("跨平台聯絡", "Cross-app contacts")) {
                            Text(L.t("同時用多個 App", "uses several apps"), fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                        }
                        b.cross.forEach { (name, n) ->
                            DataRow(name = name, dotColor = AppColors.FamilyText, progress = n / 4f, primary = L.t("$n 個平台", "$n apps"))
                        }
                    }
                })
            }

            // ── 15. 社交人格 ──
            sections.add(Sec("persona", L.t("社交人格", "Your social type")) {
                val persona = b.persona
                var showAllPersona by remember { mutableStateOf(false) }
                if (showAllPersona) {
                    PersonaListDialog(current = persona) { showAllPersona = false }
                }
                Panel {
                    SectionHead(L.t("社交人格", "Your social type")) {
                        InfoDot(
                            L.t("社交人格怎麼判定", "How your type is decided"),
                            L.t("依據本期的四個比例算出來：訊息量、停留時間、平均訊息長度、對象集中程度。\n\n", "Worked out from four ratios in this period: message volume, time in chat, average message length, and how concentrated your contacts are.\n\n") +
                                L.t("換一個日期範圍就可能換一個人格 —— 它描述的是「你在這段期間的樣子」，不是固定標籤。", "A different date range can give a different type — it describes how you were in that period, not a permanent label.")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .clickable { showAllPersona = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(persona.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(persona.title, fontSize = T.Title, fontWeight = FontWeight.Black, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(persona.description.substringBefore("\n"), fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 17.sp)
                        }
                        Text("›", fontSize = 17.sp, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                    }
                }
            })

            // ── 16. 關係變化 ──
            if (b.churn.newcomers.isNotEmpty()) {
                sections.add(Sec("churn", L.t("新出現的人", "New people")) {
                    var showAllNew by remember { mutableStateOf(false) }
                    Panel {
                        // 「已沉寂」拿掉了：那份名單動輒數十人、只是提醒你很久沒聯絡誰，
                        // 對「這段期間發生什麼」沒有幫助，反而把卡片撐得又長又亂。
                        SectionHead(L.t("新出現的人", "New people")) {
                            Text(L.t("${b.churn.newcomers.size} 位", "${b.churn.newcomers.size} people"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                            Spacer(modifier = Modifier.width(4.dp))
                            InfoDot(
                                L.t("怎麼算「新出現」", "What counts as new"),
                                L.t("本期第一次出現在紀錄裡的人。\n\n", "People who appear in your records for the first time this period.\n\n") +
                                    L.t("判斷「新不新」必須回頭看完整歷史 —— 一個人是不是本期才第一次出現，", "Deciding what is new means looking at the whole history — whether someone really appears for the first time this period ") +
                                    L.t("只有看過去所有紀錄才知道；但列出來的範圍跟著上方的日期走。", "— so all past records are checked. The list itself follows the date range above.")
                            )
                        }
                        // 新出現的人最常要做的動作就是「分個標籤」——
                        // 以前點下去只能看互動明細，還得記住名字再切到聯絡人頁去找，
                        // 所以現在膠囊上直接標出目前的標籤，點一下改標籤，長按才看明細。
                        (if (showAllNew) b.churn.newcomers else b.churn.newcomers.take(12)).chunked(2).forEach { pairRow ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                pairRow.forEach { nm ->
                                    val catId = categoriesMap[nm] ?: ContactCategory.OTHER.id
                                    val cat = availableCats.find { it.id == catId } ?: ContactCategory.OTHER
                                    Row(
                                        modifier = Modifier.weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AppColors.ActiveBlue.copy(alpha = 0.07f))
                                            .combinedClickable(
                                                onClick = { tagTarget = nm },
                                                onLongClick = {
                                                    drillInto(L.t("$nm 的互動", "Activity with $nm")) { r -> (aliases[r.rawSenderName] ?: r.rawSenderName) == nm }
                                                }
                                            )
                                            .padding(start = 10.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(nm, fontSize = T.Label, fontWeight = FontWeight.Medium,
                                            color = AppColors.TextPrimary, maxLines = 1,
                                            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(ContactCategory.displayLabel(cat), fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                            color = cat.color, maxLines = 1, softWrap = false,
                                            modifier = Modifier.tagChip(cat, 5.dp)
                                                .padding(horizontal = 5.dp, vertical = 1.dp))
                                    }
                                }
                                repeat(2 - pairRow.size) { Spacer(modifier = Modifier.weight(1f)) }
                            }
                        }
                        Text(L.t("點膠囊改標籤　·　長按看互動明細", "Tap a chip to retag　·　long-press for details"), fontSize = T.Micro,
                            color = AppColors.TextTertiary, modifier = Modifier.padding(top = 6.dp))
                        if (b.churn.newcomers.size > 12) {
                            Text(
                                if (showAllNew) L.t("收合", "Collapse") else L.t("＋其他 ${b.churn.newcomers.size - 12} 位", "＋${b.churn.newcomers.size - 12} more"),
                                fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                                maxLines = 1, softWrap = false,
                                modifier = Modifier.padding(top = 4.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showAllNew = !showAllNew }
                                    .padding(horizontal = 4.dp, vertical = 5.dp)
                            )
                        }
                    }
                })
            }

            // 依存檔順序排；沒排到的（新版新增的區塊）接在後面
            val byId = sections.associateBy { it.id }
            val ordered = (secOrder.mapNotNull { byId[it] } + sections.filter { it.id !in secOrder })
            ordered.filter { it.id !in secHidden }.forEach { sc -> item(key = sc.id) { sc.body() } }


        }
        ScrollTopButton(listState)
    }
}

// ══════════════════════════════════════════
//  總覽（儀錶板）
// ══════════════════════════════════════════

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun OverviewView(viewModel: RelateViewModel) {
    val records by viewModel.interactions.collectAsState()
    val categoriesMap by viewModel.categories.collectAsState()
    val aliases by viewModel.aliases.collectAsState()
    val availableCats by viewModel.availableCategories.collectAsState()
    val filter by viewModel.timeFilter.collectAsState()
    val weekStartDay by viewModel.weekStartDay.collectAsState()
    val context = LocalContext.current
    val secOrder by viewModel.sectionOrder.collectAsState()
    val secHidden by viewModel.hiddenSections.collectAsState()
    var showSectionEditor by remember { mutableStateOf(false) }
    // 依存檔順序排好的完整區塊清單；沒排到的接在後面
    val ovMeta = remember(secOrder) {
        val byId = OVERVIEW_SECTIONS.associateBy { it.first }
        val order = withNewOverviewSections(secOrder)
        order.mapNotNull { byId[it] } + OVERVIEW_SECTIONS.filter { it.first !in order }
    }

    if (showSectionEditor) {
        SectionOrderDialog(
            sections = ovMeta,
            hidden = secHidden,
            onMove = { id, delta ->
                val cur = ovMeta.map { it.first }.toMutableList()
                val i = cur.indexOf(id)
                val j = i + delta
                if (i >= 0 && j in cur.indices) {
                    cur[i] = cur[j].also { cur[j] = cur[i] }
                    viewModel.setSectionOrder(cur)
                }
            },
            onToggle = { viewModel.toggleSectionHidden(it) },
            onReset = { viewModel.resetSections() },
            onDismiss = { showSectionEditor = false }
        )
    }

    // 全部統計一次算完並丟到背景執行緒。
    // 舊版在 composition 期間同步跑多次全表掃描，資料量大時會直接凍住畫面。
    val bundle by produceState(
        viewModel.cachedOverview,
        // L.isEn：社交人格的名稱是算的時候就翻好的，切語言要重算，不然會留著上一個語言
        records, filter, weekStartDay, categoriesMap, aliases, availableCats, L.isEn
    ) {
        // 先等一下再算：新訊息會讓 records 一直換新實例，
        // 不做合併的話每則訊息都會觸發一次全表重算，直接把 CPU 吃滿。
        delay(300)
        // ⚠️ 不要在這裡把 value 標成 ready = false。
        //    那會讓畫面上的內容整個消失換成轉圈圈，捲動位置跟著歸零 ——
        //    每來一則通知、每切一次日期都跳回最上面，就是這一行造成的。
        //    舊資料先留著，算完再換掉；只有「從來沒算過」時才會是 ready = false。
        // ⚠️ 統計丟例外不能讓整個 App 掛掉。接住、記下堆疊、保留上一份資料，
        //    使用者才有機會把原因回報出來（設定頁最上方會出現紅色區塊）。
        val next = withContext(Dispatchers.Default) {
            runCatching {
                viewModel.buildOverview(records, filter, weekStartDay, categoriesMap, aliases, availableCats)
            }
        }
        next.getOrNull()?.let { value = it }
            ?: next.exceptionOrNull()?.let { viewModel.recordError("buildOverview", it) }
    }
    val filteredRecords = bundle.scoped
    val appStats = bundle.appStats
    val timeStats = bundle.timeStats
    val persona = bundle.persona
    val leaderboard = bundle.leaderboard
    val catStats = bundle.catStats
    val heatmap = bundle.heatmap
    val wordFreq by viewModel.wordFreq.collectAsState()

    val totalTimeSec = appStats.sumOf { it.totalDurationSeconds }
    val totalNotifs = appStats.sumOf { it.incomingCount }
    val allRangeStart = remember(records) { records.minOfOrNull { it.timestamp } ?: 0L }
    val deviceTotalSecs = remember(filter, weekStartDay, allRangeStart) {
        getDeviceUsageTimeSec(context, filter, weekStartDay, allRangeStart)
    }
    val screenPct = if (deviceTotalSecs > 0L && totalTimeSec > 0L)
        ((totalTimeSec.toFloat() / deviceTotalSecs.toFloat()) * 100).toInt().coerceIn(0, 100) else 0

    val (showPersonaInfo, setShowPersonaInfo) = remember { mutableStateOf(false) }
    val (activeDetailDialog, setActiveDetailDialog) = remember { mutableStateOf<Pair<String, List<SenderStat>>?>(null) }
    // 下鑽結果裡每個人的通話紀錄，給對話框列出「每一通多久」
    var drillCalls by remember { mutableStateOf<Map<String, List<InteractionRecord>>>(emptyMap()) }

    // 構成卡片共用的下鑽：挑出符合條件的紀錄，算成排行後開對話框
    val overviewDrill: (String, (InteractionRecord) -> Boolean) -> Unit = { title, pred ->
        val rs = filteredRecords.filter(pred)
        drillCalls = viewModel.groupCallsByPerson(rs, aliases)
        setActiveDetailDialog(title to viewModel.getDrillLeaderboard(rs, categoriesMap, aliases, availableCats))
    }
    val (showDemoUI, setShowDemoUI) = remember { mutableStateOf(false) }
    var quickTagTarget by remember { mutableStateOf<String?>(null) }
    var overviewDetailTarget by remember { mutableStateOf<SenderStat?>(null) }
    var showQuickClassify by remember { mutableStateOf(false) }
    var classifyDismissed by remember { mutableStateOf(false) }
    // 從「還沒分類」的通知點進來：直接開分類流程，不要只是把 App 叫到前景
    val pendingClassify by viewModel.pendingClassify.collectAsState()
    val splashDone by DataRepository.splashDone.collectAsState()
    LaunchedEffect(pendingClassify, splashDone) {
        if (pendingClassify && splashDone) {
            classifyDismissed = false
            showQuickClassify = true
            viewModel.pendingClassify.value = false
        }
    }
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    if (showDemoUI) {
        Dialog(onDismissRequest = { setShowDemoUI(false) }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            DemoDashboardScreen(onClose = { setShowDemoUI(false) })
        }
        return
    }

    val isEmpty = bundle.ready && appStats.isEmpty() && leaderboard.isEmpty()

    Box(modifier = Modifier.fillMaxSize()
        // 左右滑動換上一期／下一期，跟日期列上的 ‹ › 同一件事
        .dateSwipe(filter, viewModel::setTimeFilter)) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(D.Gutter),
        verticalArrangement = Arrangement.spacedBy(D.Gap)
    ) {
        item { ServiceAlertBanner() }
        // ⚠️ 排序入口掛在日期列右邊，不要自己站一列 ——
        //    整列只有右邊一顆按鈕的話，白白吃掉一個列高。做法與分析頁一致。
        stickyHeader {
            StickyDateBar(filter, viewModel::setTimeFilter, weekStartDay) {
                Row(
                    modifier = Modifier.fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Surface)
                        .border(1.dp, AppColors.BorderLight, RoundedCornerShape(10.dp))
                        .clickable { showSectionEditor = true }
                        .padding(horizontal = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\u2630", fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(L.t("排序", "Arrange"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                        color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                }
            }
        }
        // 兩頁的分工要寫出來：使用者問過「洞察跟總覽的用意差在哪」
        item {

        }

        if (!bundle.ready) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp, color = AppColors.ActiveBlue)
                }
            }
            return@LazyColumn
        }

        if (isEmpty) {
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.DateRange, contentDescription = null, modifier = Modifier.size(48.dp), tint = AppColors.BorderStrong)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(L.t("這段期間沒有社交紀錄", "No social activity in this period"), fontSize = T.Title, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                    Text(
                        if (records.isEmpty()) L.t("開始記錄後，收到的訊息會出現在這裡", "Once recording starts, new messages show up here") else L.t("換個區間看看，或確認權限是否開啟", "Try another range, or check the permissions are on"),
                        fontSize = T.Label, color = AppColors.TextSecondary,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (records.isNotEmpty()) {
                            Button(
                                onClick = { viewModel.setTimeFilter(DateFilter(FilterType.ALL, System.currentTimeMillis())) },
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary), shape = RoundedCornerShape(10.dp)
                            ) { Text(L.t("看全部 ${records.size} 筆", "See all ${records.size} records"), fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
                        }
                        OutlinedButton(onClick = { setShowDemoUI(true) }, shape = RoundedCornerShape(10.dp)) {
                            Text(L.t("版面範例", "Layout preview"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
            return@LazyColumn
        }

        // ── 未分類提示：主動邀請分類，而不是等使用者自己去聯絡人頁 ──
        run {
            val pending = leaderboard.filter { it.category.id == ContactCategory.OTHER.id && it.msgCount >= 3 }
            if (pending.isNotEmpty() && !classifyDismissed) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(AppColors.FamilyBg, RoundedCornerShape(D.Radius))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(L.t("有 ${pending.size} 位還沒分類", "${pending.size} still unsorted"), fontSize = T.Body, fontWeight = FontWeight.Bold,
                                color = AppColors.FamilyText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(L.t("分好類之後，標籤分佈才看得出你的時間花在哪種關係上", "Once they're tagged, the tag breakdown shows where your time really goes"),
                                fontSize = T.Micro, color = AppColors.FamilyText.copy(alpha = 0.8f), lineHeight = 14.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { showQuickClassify = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.FamilyText),
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) { Text(L.t("開始分類", "Start sorting"), fontSize = T.Label, maxLines = 1, softWrap = false) }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.Close, contentDescription = L.t("先不要", "Not now"),
                            tint = AppColors.FamilyText.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp).clickable { classifyDismissed = true }
                        )
                    }
                }
            }
        }

        /**
         * ⚠️ 下面這些區塊不直接 item{} 出去，而是先收集成清單，
         *    再依使用者存的順序輸出、跳過被隱藏的 —— 跟分析頁同一套。
         *    收集在前、輸出在後，都在同一個 content lambda 裡，所以順序是對的；
         *    容器宣告在 lambda 內，每次重組都是新的，不會累加。
         * ⚠️ 服務提醒、日期列、未分類提示**不列入**可隱藏的區塊：
         *    前兩個是導覽，第三個是待辦。把待辦藏起來等於讓人忘記做。
         */
        val sections = ArrayList<Sec>()

        // ── KPI 兩列四格 ──
        sections.add(Sec("ov_kpi", L.t("重點數字", "Key numbers")) {
            Column(verticalArrangement = Arrangement.spacedBy(D.Gap)) {
                // IntrinsicSize.Min：先量兩格各自需要的高度，取較高者當整列高度。
                // 這樣字體放大時整列一起長高，既不裁字也不會兩格高低不齊。
                Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(D.Gap)) {
                    KpiTile(L.t("接收訊息", "Messages in"), L.t("$totalNotifs 則", "$totalNotifs msgs"), L.t("來自 ${leaderboard.size} 位對象", "from ${leaderboard.size} people"), AppColors.Positive, Modifier.weight(1f)) {
                        setActiveDetailDialog(L.t("依訊息數排序", "By message count") to leaderboard.sortedByDescending { it.msgCount })
                    }
                    KpiTile(L.t("停留時間", "Time in chat"), formatDuration(totalTimeSec), if (screenPct > 0) L.t("佔手機用量 $screenPct%", "$screenPct% of screen time") else L.t("開啟聊天室的時間", "time with chats open"), AppColors.ActiveBlue, Modifier.weight(1f)) {
                        setActiveDetailDialog(L.t("依停留時間排序", "By time in chat") to leaderboard.sortedByDescending { it.totalDurationSeconds })
                    }
                }
                Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(D.Gap)) {
                    val topByMsg = leaderboard.maxByOrNull { it.msgCount }
                    KpiTile(L.t("訊息最多", "Most messages"), topByMsg?.unifiedName ?: "—", topByMsg?.let { L.t("${it.msgCount} 則", "${it.msgCount} msgs") } ?: L.t("尚無資料", "No data yet"),
                        AppColors.FamilyText, Modifier.weight(1f)) {
                        topByMsg?.let { overviewDetailTarget = it }
                    }
                    val topByTime = leaderboard.maxByOrNull { it.totalDurationSeconds }
                    KpiTile(L.t("停留最久", "Most time"), topByTime?.unifiedName ?: "—", topByTime?.let { formatDuration(it.totalDurationSeconds) } ?: L.t("尚無資料", "No data yet"),
                        AppColors.WorkText, Modifier.weight(1f)) {
                        topByTime?.let { overviewDetailTarget = it }
                    }
                }
            }
        })

        // ── 分享圖入口：有分類過的人才有東西可以分享（見 ShareCard.kt） ──
        buildShareCardData(bundle, filter, weekStartDay)?.let { shareData ->
            sections.add(Sec("ov_share", L.t("分享圖", "Share image")) { ShareEntryCard(shareData) })
        }

        // ── 平台分佈（表格） ──
        if (appStats.isNotEmpty()) {
            sections.add(Sec("ov_apps", L.t("平台分佈", "By app")) {
                // 預設看訊息數：進到聊天室閱讀時不會有通知，兩個指標是互補的，
                // 但訊息數涵蓋面較廣（不需要開啟無障礙服務），當預設值比較不會是空的。
                val (mode, setMode) = remember { mutableStateOf("NOTIF") }
                var pie by rememberSaveable { mutableStateOf(true) }
                Panel {
                    SectionHead(L.t("平台分佈", "By app")) {
                        SegBar(listOf("NOTIF" to L.t("訊息", "Messages"), "TIME" to L.t("時長", "Duration")), mode, setMode)
                        Spacer(modifier = Modifier.width(4.dp))
                        SegBar(listOf("P" to L.t("圓餅", "Pie"), "L" to L.t("清單", "List")), if (pie) "P" else "L") { pie = (it == "P") }
                    }
                    if (pie) {
                        // ⚠️ 平台圓餅改吃 ChartPalette 而不是各家品牌色。
                        //    品牌色（LINE 綠、IG 粉）彼此明度差很大，湊成一張圖本來就不成套；
                        //    而且使用者要挑的就是這張圖的顏色。平台名稱寫在圖例上，不靠顏色辨認。
                        val slices = appStats
                            .map { st ->
                                st.appName to (if (mode == "TIME") st.totalDurationSeconds else st.incomingCount.toLong())
                            }
                            .filter { it.second > 0 }.sortedByDescending { it.second }
                            .mapIndexed { i, (name, v) -> Triple(name, v, AppColors.Chart.at(i)) }
                        if (slices.isNotEmpty()) {
                            DonutChart(
                                slices = slices,
                                centerLabel = if (mode == "TIME") L.t("總停留", "Total time") else L.t("總訊息", "Total messages"),
                                centerValue = if (mode == "TIME") formatDuration(totalTimeSec) else "$totalNotifs",
                                onSliceClick = { appName ->
                                    val rs = filteredRecords.filter { it.appName == appName }
                                    setActiveDetailDialog(L.t("$appName 互動對象", "People on ${appLabel(appName)}") to viewModel.getDynamicLeaderboard(rs, categoriesMap, aliases, availableCats))
                                }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                    val total = if (mode == "TIME") totalTimeSec.toFloat() else totalNotifs.toFloat()
                    if (!pie) appStats.forEachIndexed { i, stat ->
                        val v = if (mode == "TIME") stat.totalDurationSeconds.toFloat() else stat.incomingCount.toFloat()
                        DataRow(
                            name = appLabel(stat.appName),
                            dotColor = AppColors.Chart.at(i),
                            progress = if (total > 0f) v / total else 0f,
                            primary = if (mode == "TIME") formatDuration(stat.totalDurationSeconds) else L.t("${stat.incomingCount} 則", "${stat.incomingCount} msgs"),
                            secondary = if (mode == "TIME") L.t("${stat.incomingCount} 則", "${stat.incomingCount} msgs") else formatDuration(stat.totalDurationSeconds),
                            onClick = {
                                val rs = filteredRecords.filter { it.appName == stat.appName }
                                setActiveDetailDialog(L.t("${stat.appName} 互動對象", "People on ${appLabel(stat.appName)}") to viewModel.getDynamicLeaderboard(rs, categoriesMap, aliases, availableCats))
                            }
                        )
                    }
                }
            })
        }

        // ── 標籤分佈（表格，取代原本的橫向卡片） ──
        if (catStats.isNotEmpty()) {
            sections.add(Sec("ov_cats", L.t("標籤分佈", "By tag")) {
                // ⚠️ 三個模式共用一個字串，不要用 boolean —— 加第三個選項時 boolean 會整段要重寫。
                var catMode by rememberSaveable { mutableStateOf("M") }
                var catPie by rememberSaveable { mutableStateOf(true) }
                Panel {
                    SectionHead(L.t("標籤分佈", "By tag")) {
                        SegBar(listOf("M" to L.t("訊息", "Messages"), "T" to L.t("時長", "Duration"), "P" to L.t("人數", "People")), catMode) { catMode = it }
                        Spacer(modifier = Modifier.width(4.dp))
                        SegBar(listOf("P" to L.t("圓餅", "Pie"), "L" to L.t("清單", "List")), if (catPie) "P" else "L") { catPie = (it == "P") }
                    }
                    val showTime = catMode == "T"
                    val showPeople = catMode == "P"
                    fun valueOf(st: CategoryStat): Long = when {
                        showTime -> st.totalDurationSeconds
                        showPeople -> st.peopleCount.toLong()
                        else -> st.incomingCount.toLong()
                    }
                    fun textOf(v: Long): String = when {
                        showTime -> formatDuration(v)
                        showPeople -> L.t("$v 位", "$v people")
                        else -> L.t("$v 則", "$v msgs")
                    }
                    val maxV = catStats.maxOfOrNull { valueOf(it).toFloat() }?.coerceAtLeast(1f) ?: 1f
                    val sorted = catStats.sortedByDescending { valueOf(it) }
                    if (catPie) {
                        val slices = sorted.map { st ->
                            Triple(ContactCategory.displayLabel(st.category), valueOf(st), st.category.color)
                        }.filter { it.second > 0 }
                        if (slices.isNotEmpty()) {
                            DonutChart(
                                slices = slices,
                                centerLabel = when {
                                    showTime -> L.t("總停留", "Total time")
                                    showPeople -> L.t("總人數", "People")
                                    else -> L.t("總訊息", "Total messages")
                                },
                                centerValue = if (showTime) formatDuration(slices.sumOf { it.second })
                                else slices.sumOf { it.second }.toString(),
                                onSliceClick = { label ->
                                    val cat = sorted.firstOrNull { ContactCategory.displayLabel(it.category) == label }?.category
                                    if (cat != null) {
                                        val rs = filteredRecords.filter { r ->
                                            val u = aliases[r.rawSenderName] ?: r.rawSenderName
                                            (categoriesMap[u] ?: ContactCategory.OTHER.id) == cat.id
                                        }
                                        setActiveDetailDialog(L.t("${ContactCategory.displayLabel(cat)} 標籤內排行", "Ranking in ${ContactCategory.displayLabel(cat)}") to viewModel.getDynamicLeaderboard(rs, categoriesMap, aliases, availableCats))
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                    if (!catPie) sorted.forEach { stat ->
                        DataRow(
                            name = ContactCategory.displayLabel(stat.category),
                            dotColor = stat.category.color,
                            progress = valueOf(stat).toFloat() / maxV,
                            primary = textOf(valueOf(stat)),
                            // 次要欄位固定顯示人數 —— 就算主指標在看訊息數，
                            // 「這個標籤有幾個人」也是一直想知道的事
                            secondary = if (showPeople) L.t("${stat.incomingCount} 則", "${stat.incomingCount} msgs") else L.t("${stat.peopleCount} 位", "${stat.peopleCount} people"),
                            onClick = {
                                val rs = filteredRecords.filter { r ->
                                    val u = aliases[r.rawSenderName] ?: r.rawSenderName
                                    (categoriesMap[u] ?: ContactCategory.OTHER.id) == stat.category.id
                                }
                                setActiveDetailDialog(L.t("${ContactCategory.displayLabel(stat.category)} 標籤內排行", "Ranking in ${ContactCategory.displayLabel(stat.category)}") to viewModel.getDynamicLeaderboard(rs, categoriesMap, aliases, availableCats))
                            }
                        )
                    }
                }
            })
        }


        // ── 互動對象 Top 5（直接放總覽，不用切到排行） ──
        if (leaderboard.isNotEmpty()) {
            sections.add(Sec("ov_top", L.t("互動對象 Top 5", "Top 5 contacts")) {
                Panel {
                    SectionHead(L.t("互動對象 Top 5", "Top 5 contacts")) {
                        Text(L.t("點名字看完整分析", "Tap a name for the full view"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                    }
                    val byMsg = leaderboard.sortedByDescending { it.msgCount }
                    val maxD = byMsg.maxOfOrNull { it.msgCount }?.toFloat()?.coerceAtLeast(1f) ?: 1f
                    byMsg.take(5).forEachIndexed { i, stat ->
                        DataRow(
                            name = stat.unifiedName,
                            dotColor = if (stat.isGroup) AppColors.GroupText else stat.category.color,
                            progress = stat.msgCount / maxD,
                            primary = L.t("${stat.msgCount} 則", "${stat.msgCount} msgs"),
                            secondary = formatDuration(stat.totalDurationSeconds),
                            badge = {
                                Text("${i + 1}", fontSize = T.Micro, fontWeight = FontWeight.Black, color = AppColors.TextTertiary,
                                    modifier = Modifier.widthIn(min = 12.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                            },
                            // 點名字進詳情頁（設定標籤的入口移到詳情裡），
                            // 使用者要的是「點進去看到更多」，不是直接跳分類選單
                            onClick = { overviewDetailTarget = stat }
                        )
                    }
                }
            })
        }

        // ── 構成：這段期間裡誰／什麼佔多少 ──
        sections.add(Sec("ov_msgtime", L.t("訊息 vs 停留", "Messages vs time")) { MsgVsTimeCard(bundle.extras.weekdayMsgs + bundle.extras.weekendMsgs, bundle.extras.openedChats, overviewDrill) })
        sections.add(Sec("ov_group", L.t("個人 vs 群組", "1-on-1 vs group")) { GroupSplitCard(bundle.split, overviewDrill) })
        if (bundle.lengths.isNotEmpty()) {
            sections.add(Sec("ov_lengths", L.t("訊息長度分佈", "Message length")) { LengthsCard(bundle.lengths, bundle.extras.avgWordsPerMsg, overviewDrill) })
        }
        if (bundle.calls.total > 0) {
            sections.add(Sec("ov_calls", L.t("通話統計", "Calls")) { CallsCard(bundle.calls, overviewDrill) })
        }

        // 依存檔順序排；沒排到的（新版新增的區塊）接在後面
        val ovById = sections.associateBy { it.id }
        val order = withNewOverviewSections(secOrder)
        val ovOrdered = order.mapNotNull { ovById[it] } + sections.filter { it.id !in order }
        ovOrdered.filter { it.id !in secHidden }.forEach { sc -> item(key = sc.id) { sc.body() } }


    }
        ScrollTopButton(listState)
    }

    if (showQuickClassify) {
        // 清單必須凍結：每分類一位就會從 leaderboard 消失，
        // 清單即時縮短會讓 index 指到下一位，等於跳過人。
        val frozenPending = remember(showQuickClassify) {
            leaderboard.filter { it.category.id == ContactCategory.OTHER.id && it.msgCount >= 3 }
                .sortedByDescending { it.msgCount }
        }
        QuickClassifyDialog(
            pending = frozenPending,
            categories = availableCats,
            onAssign = { name, catId -> viewModel.setCategory(name, catId) },
            onDismiss = { showQuickClassify = false }
        )
    }

    overviewDetailTarget?.let { st ->
        val insight by produceState(RelateViewModel.ContactInsight(), records, aliases, st.unifiedName, filter) {
            value = withContext(Dispatchers.Default) {
                viewModel.buildContactInsight(records, aliases, st.unifiedName, filter)
            }
        }
        ContactDetailDialog(
            stat = st,
            insight = insight,
            onDismiss = { overviewDetailTarget = null },
            onSetTag = { quickTagTarget = st.unifiedName; overviewDetailTarget = null }
        )
    }

    quickTagTarget?.let { target ->
        QuickTagDialog(
            name = target,
            categories = availableCats,
            onPick = { catId -> viewModel.setCategory(target, catId); quickTagTarget = null },
            onDismiss = { quickTagTarget = null }
        )
    }

    if (showPersonaInfo) {
        AlertDialog(
            containerColor = AppColors.Surface, onDismissRequest = { setShowPersonaInfo(false) },
            title = { Text(L.t("社交人格全圖鑑", "All social types"), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.TextPrimary) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(SocialPersona.ALL_TYPES) { type ->
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(type.emoji, fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                                Text(type.title, fontWeight = FontWeight.Bold, fontSize = T.Body, color = AppColors.TextPrimary)
                            }
                            Text(type.description, fontSize = T.Label, color = AppColors.TextSecondary, modifier = Modifier.padding(top = 2.dp), lineHeight = 16.sp)
                        }
                    }
                }
            },
            confirmButton = { Button(onClick = { setShowPersonaInfo(false) }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.ActiveBlue)) { Text(L.t("關閉", "Close")) } }
        )
    }

    if (activeDetailDialog != null) {
        OverviewDetailDialog(
            title = activeDetailDialog!!.first,
            stats = activeDetailDialog!!.second,
            callsByPerson = drillCalls,
            onDismiss = { setActiveDetailDialog(null) }
        )
    }
}

@Composable
fun WeekHourHeatmapCard(grid: Array<IntArray>, weekStartDay: Int = Calendar.MONDAY) {
    val max = (grid.maxOfOrNull { row -> row.maxOrNull() ?: 0 } ?: 0).coerceAtLeast(1)
    // grid 的索引固定是 0=週日（資料層），顯示時才依設定旋轉
    val days = remember(weekStartDay) { rotatedWeekLabels(weekStartDay) }
    val rowOrder = remember(weekStartDay) { (0..6).map { (it + (weekStartDay - Calendar.SUNDAY)) % 7 } }
    val total = grid.sumOf { row -> row.sum() }
    val cellColor = AppColors.Chart.primary
    val emptyColor = AppColors.BorderLight.copy(alpha = 0.5f)
    val markColor = AppColors.BrandPrimary

    // 尖峰時段：這張圖最想回答的就是「我都幾點在聊」，
    // 沒選格子時就把答案直接寫出來，不用等使用者自己找最深的那一格。
    val peak = remember(grid) {
        var bd = -1; var bh = -1; var bv = 0
        for (d in 0..6) for (h in 0..23) if (grid[d][h] > bv) { bv = grid[d][h]; bd = d; bh = h }
        if (bd < 0) null else Triple(bd, bh, bv)
    }

    Panel {
        SectionHead(L.t("幾點在聊", "Hours you chat")) {
            InfoDot(
                L.t("幾點在聊", "Hours you chat"),
                L.t("一格＝某個星期幾的某一個小時。橫向是一天二十四小時（最左 0 點、最右 23 點），", "One cell is one hour on one weekday. Columns run across the 24 hours of a day (0 at the left, 23 at the right), ") +
                    L.t("縱向是星期幾，顏色越深表示那個時段互動越多。\n", "Rows are weekdays; darker means more activity in that hour.\n") +
                    L.t("點任一格會顯示該時段的實際次數。\n\n", "Tap any cell to see the actual count for that hour.\n\n") +
                    L.t("跟「哪幾天在聊」的差別：\n", "How this differs from Days you chat:\n") +
                    L.t("那張看的是**日曆** —— 最近幾個月裡哪幾天熱。\n", "That one is a calendar: which days in the last few months were busy.\n") +
                    L.t("這張看的是**時鐘** —— 不管哪一天，一天當中哪幾個鐘頭熱。", "This one is a clock: which hours are busy, whatever the day.")
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(L.t("共 $total 次", "$total total"), fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
        }
        run {
            if (total == 0) {
                Text(L.t("這段期間沒有互動紀錄", "No activity in this period"), fontSize = T.Label, color = AppColors.TextSecondary)
                return@Panel
            }
            // 選中的格子（資料列索引, 小時）
            var picked by remember { mutableStateOf<Pair<Int, Int>?>(null) }
            Box(modifier = Modifier.fillMaxWidth().heightIn(min = 24.dp), contentAlignment = Alignment.CenterStart) {
                val p = picked
                if (p != null) {
                    val displayIdx = rowOrder.indexOf(p.first).coerceAtLeast(0)
                    Text(
                        days[displayIdx] + " " + String.format(Locale.US, "%02d:00", p.second) +
                            " · " + grid[p.first][p.second] + L.t(" 次", " times"),
                        fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.Chart.primary, maxLines = 1, softWrap = false
                    )
                } else if (peak != null) {
                    val (pd, ph, pv) = peak
                    val displayIdx = rowOrder.indexOf(pd).coerceAtLeast(0)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(L.t("最常互動", "Most active"), fontSize = T.Micro, color = AppColors.TextTertiary,
                            maxLines = 1, softWrap = false)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            days[displayIdx] + " " + String.format(Locale.US, "%02d:00", ph) + L.t(" · $pv 次", " · $pv times"),
                            fontSize = T.Label, fontWeight = FontWeight.Bold,
                            color = AppColors.Chart.primary, maxLines = 1, softWrap = false
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))

            // ⚠️ 星期標籤與「小時」都是 sp 的字，裝在寫死 dp 的框裡 ——
            //    使用者把系統字體放大之後字比框大，兩邊都被切掉。
            //    格高同時也是 Canvas 的列高，所以兩者必須用同一個數字，
            //    直接讓它跟著 fontScale 長大。
            val fs = LocalDensity.current.fontScale.coerceIn(1f, 2f)
            val labelW = (23 * fs).dp
            val rowH = (15 * fs).dp
            val measurer = rememberTextMeasurer()
            val labelStyle = TextStyle(fontSize = T.Micro, color = AppColors.TextTertiary)
            // ⚠️ 星期標籤直接畫在同一張 Canvas 裡，不要再拆成「左邊一欄 Box ＋ 右邊一張 Canvas」。
            //    兩邊各自把 dp 換成 px 再四捨五入，七列累積下來就差好幾個像素，
            //    字體放大後更明顯 —— 看起來就是星期幾對不齊格子。
            //    畫在同一張 Canvas 裡，標籤和格子共用同一個列高 ch，不可能對不齊。
            // ⚠️ 這裡以前是 7×24＝168 個各自帶 clickable 的 Box（近千個 modifier 節點，捲動會卡），
            //    所以格子一直是一張 Canvas ＋ 一個 pointerInput 做命中測試。
            Canvas(
                modifier = Modifier.fillMaxWidth().height(rowH * 7)
                    .pointerInput(rowOrder, labelW) {
                        fun cellAt(offset: Offset): Pair<Int, Int>? {
                            val lw = labelW.toPx()
                            if (offset.x < lw) return null
                            val cw = (size.width - lw) / 24f
                            val ch = size.height / 7f
                            val h = ((offset.x - lw) / cw).toInt().coerceIn(0, 23)
                            val rowIdx = (offset.y / ch).toInt().coerceIn(0, 6)
                            return rowOrder[rowIdx] to h
                        }
                        // 長按與點擊同效果；長按時直接選取，不做「再按一次取消」
                        detectTapGestures(
                            onLongPress = { o -> cellAt(o)?.let { picked = it } },
                            onTap = { o -> cellAt(o)?.let { c -> picked = if (picked == c) null else c } }
                        )
                    }
            ) {
                val lw = labelW.toPx()
                val cw = (size.width - lw) / 24f
                val ch = size.height / 7f
                val pad = 1f
                days.forEachIndexed { rowIdx, label ->
                    val layout = measurer.measure(label, labelStyle)
                    drawText(layout, topLeft = Offset(0f, rowIdx * ch + (ch - layout.size.height) / 2f))
                }
                rowOrder.forEachIndexed { rowIdx, d ->
                    for (h in 0..23) {
                        val v = grid[d][h]
                        val color = if (v == 0) emptyColor
                        else cellColor.copy(alpha = 0.2f + 0.8f * (v.toFloat() / max))
                        val tl = Offset(lw + h * cw + pad, rowIdx * ch + pad)
                        val sz = Size(cw - pad * 2, ch - pad * 2)
                        drawRoundRect(color = color, topLeft = tl, size = sz, cornerRadius = CornerRadius(3f, 3f))
                        if (picked?.first == d && picked?.second == h) {
                            drawRoundRect(color = markColor, topLeft = tl, size = sz,
                                cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 3f))
                        }
                    }
                }
            }
            // 橫軸只寫 0 6 12 18 23 五個數字，第一次看不出那是小時 ——
            // 左邊的星期標籤欄本來就是空的，把「小時」兩個字放進去。
            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.width(labelW)) {
                    Text(L.t("時", "h"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                }
                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("0", "6", "12", "18", "23").forEach {
                        Text(it, fontSize = T.Micro, color = AppColors.TextTertiary)
                    }
                }
            }
            // 色階圖例：跟「哪幾天在聊」那張同一個寫法，兩張圖才讀得起來像同一套
            Spacer(modifier = Modifier.height(6.dp))
            /**
             * ⚠️ 軸說明與色階圖例分兩行，不要並排。
             *    以前是 SpaceBetween 的一列，兩邊都 maxLines=1 + softWrap=false；
             *    中文剛好塞得下，英文長了一截就直接疊在一起 ——
             *    畫面上會看到「0–23hlow ████ high (p」這種黏成一團的字。
             *    分兩行在兩種語言下都安全，也不用為了排版去縮寫英文。
             */
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(L.t("左邊是星期　·　橫向是 0–23 時", "Rows are weekdays　·　columns are hours 0–23"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(L.t("少", "low"), fontSize = T.Micro, color = AppColors.TextTertiary)
                    Spacer(modifier = Modifier.width(4.dp))
                    listOf(0f, 0.3f, 0.55f, 0.8f, 1f).forEach { a ->
                        Box(modifier = Modifier.size(9.dp).background(
                            if (a == 0f) emptyColor else cellColor.copy(alpha = 0.2f + 0.8f * a),
                            RoundedCornerShape(2.dp)
                        ))
                        Spacer(modifier = Modifier.width(2.dp))
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(L.t("多（最高 $max）", "high (peak $max)"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

/**
 * 一個區間的常用詞。
 *
 * @param words  這個區間加總後的詞頻
 * @param label  畫面上那顆小標籤要寫什麼（「全期間」「本週」…）
 * @param note   資料不完整時要講的話；null 表示這個區間的資料是完整的
 */
/**
 * ⚠️ `allTime` 是旗標，不要拿 `label == "全期間"` 來判斷。
 *    理由同 Seg：改文案或翻譯的時候，那段「發話者是全期間累計」的提醒
 *    會靜悄悄消失，而且編譯不會報錯。
 */
class WordScope(
    val words: Map<String, Int>,
    val label: String,
    val note: String?,
    val allTime: Boolean = false
)

/**
 * 把逐日詞頻在選取區間內加總。
 *
 * ⚠️ 「全部」直接回傳全期間累計表 —— 它涵蓋逐日資料保留期以前的歷史，
 *    逐日那份只留最近 90 天，拿它加總會比實際少掉一大塊。
 * ⚠️ 區間比「開始逐日累積的那天」還早時，一定要回一句 note。
 *    這個功能是 1.0.14 才加的，在那之前的日期一個詞都沒有；
 *    不講的話使用者會看到空白然後以為是壞的。
 */
fun scopeWords(
    all: Map<String, Int>,
    days: Map<Int, Map<String, Int>>,
    since: Int,
    range: Pair<Long, Long>?,
    rangeLabel: String
): WordScope {
    if (range == null) return WordScope(all, L.t("全期間", "All time"), null, allTime = true)
    val from = DataRepository.epochDayOf(range.first)
    val to = DataRepository.epochDayOf(range.second)
    val sum = HashMap<String, Int>()
    for (d in from..to) {
        days[d]?.forEach { (w, c) -> sum[w] = (sum[w] ?: 0) + c }
    }
    val note = when {
        since == 0 -> L.t("常用詞從這一版才開始分日累積，之後才會有資料。現在先看「全部」。", "Daily word counts only started with this version, so there's no data for this range yet. Use \"All\" for now.")
        from < since -> L.t("只統計 ${dayLabel(since)} 之後的訊息（常用詞從那天才開始分日累積）。", "Only counts messages after ${dayLabel(since)}, when daily word counts began.")
        else -> null
    }
    return WordScope(sum, rangeLabel, note)
}

/** epoch day 轉成「10/7」這種標籤 */
fun dayLabel(epochDay: Int): String {
    val cal = Calendar.getInstance().apply { timeInMillis = epochDay * 86_400_000L + 43_200_000L }
    return "${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.DAY_OF_MONTH)}"
}

/**
 * 全 App 共用的 AppUpdateManager。
 *
 * ⚠️ **不能每個地方各自 new 一個。**「下載完成」是註冊在某一個實例上的
 *    回呼。手動按的那顆「檢查更新」如果自己建一個 manager 去啟動下載，
 *    下載完根本沒人收到事件，使用者永遠等不到「重新啟動」那張提示 ——
 *    看起來就是「按了更新，然後什麼都沒發生」。
 * ⚠️ 拿 applicationContext：這個物件活得比任何 Activity 久，
 *    抓著 Activity 會漏掉整個畫面。
 */
object PlayUpdate {
    @Volatile
    private var instance: com.google.android.play.core.appupdate.AppUpdateManager? = null

    fun of(context: Context): com.google.android.play.core.appupdate.AppUpdateManager? {
        instance?.let { return it }
        val made = runCatching { AppUpdateManagerFactory.create(context.applicationContext) }.getOrNull()
        if (made != null) instance = made
        return made
    }
}

/**
 * Play 的「應用程式內更新」。
 *
 * ⚠️ 這**不會讓 App 自己連網**。它是透過 IPC 去問手機上已安裝的 Play 商店 App，
 *    查詢與下載都由 Play 商店做。實測合併後的 manifest 只多一個自家的
 *    `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（signature 層級，不對外），
 *    **沒有 INTERNET**。每次升級 app-update 套件都要重新確認這件事：
 *    指令是 `gradlew processDebugMainManifest`，再 grep 合併後的 manifest。
 * ⚠️ 只有「從 Play 安裝的正式版」才會有反應。開發版（.debug）與手動安裝的 APK
 *    一律回 ERROR_APP_NOT_OWNED／INSTALL_NOT_ALLOWED，所以整段包在 runCatching 裡
 *    靜靜失敗 —— 更新檢查失敗絕對不能影響 App 本身能不能用。
 * ⚠️ 用 FLEXIBLE 不用 IMMEDIATE：IMMEDIATE 會蓋一張全螢幕強制更新頁，
 *    在背景下載期間 App 不能用。這是一個看統計的 App，沒有任何
 *    「舊版會壞掉」的理由值得把人擋在門外。
 */
@Composable
fun InAppUpdateWatcher() {
    val context = LocalContext.current
    val activity = context as? android.app.Activity ?: return
    var downloaded by remember { mutableStateOf(false) }
    // 使用者在 Play 的更新畫面按了什麼，這裡不需要處理：
    // 同意就會開始背景下載，取消就什麼都不會發生，下次再問。
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { }
    val manager = remember { PlayUpdate.of(activity) }

    DisposableEffect(manager) {
        val m = manager
        val listener = InstallStateUpdatedListener { state ->
            if (state.installStatus() == InstallStatus.DOWNLOADED) downloaded = true
        }
        runCatching { m?.registerListener(listener) }
        onDispose { runCatching { m?.unregisterListener(listener) } }
    }

    LaunchedEffect(manager) {
        val m = manager ?: return@LaunchedEffect
        runCatching {
            m.appUpdateInfo.addOnSuccessListener { info ->
                // 已經下載完還沒重啟：直接提示安裝，不要再問一次 Play
                if (info.installStatus() == InstallStatus.DOWNLOADED) {
                    downloaded = true
                    return@addOnSuccessListener
                }
                /**
                 * ⚠️ 查詢結果**不管要不要打斷人都要記下來**。
                 *    這一行以前擺在節流與各種 return 的後面，所以安靜的那些版本
                 *    App 自己其實知道有新版，卻沒有任何地方講出來 ——
                 *    使用者只能靠運氣發現。現在記進 storeVersionCode，
                 *    設定頁的「版本」那一列會安靜地掛一句提醒。
                 */
                DataRepository.setStoreVersion(
                    if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE)
                        info.availableVersionCode() else 0
                )
                if (!DataRepository.updateCheckDue()) return@addOnSuccessListener
                if (info.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE) return@addOnSuccessListener
                if (!info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) return@addOnSuccessListener
                /**
                 * ⚠️ **不是每一版都跳**。每次更新都彈一次，使用者三次之後
                 *    就只會閉著眼睛按掉，真正重要的那次也一起被按掉。
                 *    只有兩種情況才打斷人：
                 *      1. 你在發版時把 inAppUpdatePriority 設成 4 以上
                 *      2. 他手上這版已經舊到超過 UPDATE_STALE_DAYS 天
                 *    其他時候完全安靜，想更新的人自己走「設定 → 關於 → 前往商店更新」。
                 */
                val stale = info.clientVersionStalenessDays() ?: 0
                val worthInterrupting =
                    info.updatePriority() >= UPDATE_PRIORITY_MIN || stale >= UPDATE_STALE_DAYS
                if (!worthInterrupting) return@addOnSuccessListener
                // 同一個新版只提醒一次
                if (DataRepository.updatePromptDone(info.availableVersionCode())) return@addOnSuccessListener

                DataRepository.markUpdateChecked()
                DataRepository.markUpdatePrompted(info.availableVersionCode())
                runCatching {
                    m.startUpdateFlowForResult(
                        info, launcher,
                        AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                    )
                }
            }
        }
    }

    if (downloaded) {
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { downloaded = false },
            title = { Text(L.t("新版已經下載好了", "The new version is ready"), fontWeight = FontWeight.Black, fontSize = 17.sp, color = AppColors.TextPrimary) },
            text = {
                Text(
                    L.t("重新啟動就會換成新版。你的紀錄、標籤與合併設定都留著，不會因為更新不見。", "Restarting switches to the new version. Your records, tags and merges are all kept — an update never loses them."),
                    fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { runCatching { manager?.completeUpdate() } },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) { Text(L.t("立即重啟", "Restart now")) }
            },
            dismissButton = {
                TextButton(onClick = { downloaded = false }) { Text(L.t("稍後", "Later"), color = AppColors.TextSecondary) }
            }
        )
    }
}

/**
 * 「檢查更新」。按下去真的去問 Play，然後把答案講出來。
 *
 * ⚠️ 以前這顆叫「前往商店更新」，只是開商店頁面 —— 當時的註解寫
 *    「App 沒有網路權限，查不到有沒有新版」，**那是寫錯的**。
 *    AppUpdateManager 是透過 IPC 問手機上的 Play 商店 App，
 *    查詢與下載都由 Play 商店做，所以查得到版本號，
 *    而且**不需要 INTERNET 權限**（InAppUpdateWatcher 一直都是這樣用的）。
 * ⚠️ 有新版時直接走 FLEXIBLE 流程在 App 內下載，不要把人丟去商店 ——
 *    丟去商店等於要他自己找按鈕，而且回來時 App 已經被殺掉。
 * ⚠️ 問不到就退回開商店頁面。開發版、手動安裝的 APK、沒有 Play 服務的
 *    機器一律問不到，這時候「開商店」才是唯一還能走的路。
 */
@Composable
fun UpdateCheckAction() {
    val context = LocalContext.current
    // 0 閒置　1 查詢中　2 有新版　3 已是最新　4 問不到
    var phase by remember { mutableStateOf(0) }
    var storeCode by remember { mutableStateOf(0) }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { }

    fun check() {
        val m = PlayUpdate.of(context)
        if (m == null) { phase = 4; return }
        phase = 1
        runCatching {
            m.appUpdateInfo
                .addOnSuccessListener { info ->
                    val has = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    DataRepository.setStoreVersion(if (has) info.availableVersionCode() else 0)
                    DataRepository.markUpdateChecked()
                    storeCode = info.availableVersionCode()
                    phase = if (has) 2 else 3
                }
                // 開發版會回 ERROR_APP_NOT_OWNED，這不是錯誤，是「這支不是從 Play 裝的」
                .addOnFailureListener { phase = 4 }
        }.onFailure { phase = 4 }
    }

    fun startUpdate() {
        val m = PlayUpdate.of(context)
        val activity = context as? android.app.Activity
        if (m == null || activity == null) { openPlayStore(context); return }
        runCatching {
            m.appUpdateInfo.addOnSuccessListener { info ->
                val ok = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                if (!ok) { openPlayStore(context); return@addOnSuccessListener }
                runCatching {
                    m.startUpdateFlowForResult(
                        info, launcher,
                        AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                    )
                }.onFailure { openPlayStore(context) }
            }.addOnFailureListener { openPlayStore(context) }
        }.onFailure { openPlayStore(context) }
    }

    val label = when (phase) {
        1 -> L.t("查詢中…", "Checking…")
        2 -> L.t("立即更新", "Update now")
        3 -> L.t("已是最新版", "You're up to date")
        4 -> L.t("前往商店", "Open Play Store")
        else -> L.t("檢查更新", "Check for updates")
    }
    // 已是最新時不該長得像一顆等著被按的主要按鈕
    val filled = phase != 3
    Text(
        label, fontSize = T.Label, fontWeight = FontWeight.Bold,
        color = if (filled) AppColors.OnAccent else AppColors.TextSecondary,
        maxLines = 1, softWrap = false,
        modifier = Modifier.clip(RoundedCornerShape(8.dp))
            .then(
                if (filled) Modifier.background(if (phase == 2) AppColors.BrandPrimary else AppColors.ActiveBlue)
                else Modifier.border(1.dp, AppColors.BorderLight, RoundedCornerShape(8.dp))
            )
            .clickable(enabled = phase != 1) {
                when (phase) {
                    2 -> startUpdate()
                    3 -> phase = 0          // 再按一次重新查
                    4 -> openPlayStore(context)
                    else -> check()
                }
            }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

/**
 * 更新之後第一次打開，跳出「這一版改了什麼」。
 *
 * ⚠️ 這條路**完全離線**，跟 Play 無關，所以開發版也會動。
 *    它跟 InAppUpdateWatcher 是兩件事：那個是「有新版，要不要更新」，
 *    這個是「已經更新了，改了什麼」。
 * ⚠️ 第一次安裝不顯示（見 consumeVersionBump）。
 */
@Composable
fun WhatsNewGate() {
    // ⚠️ remember 不帶 key：一次啟動只判定一次。
    //    consumeVersionBump() 有副作用，重組時再跑一次會永遠回 null。
    val from = remember { DataRepository.consumeVersionBump() }
    // ⚠️ 版本號還是要吃掉（consumeVersionBump 有副作用，一定要跑），
    //    但只有標成重要的版本才真的跳出來。其他版本安靜更新，
    //    想看改了什麼的人自己去「設定 → 關於 → 更新紀錄」。
    var show by remember { mutableStateOf(from != null && WHATS_NEW_IMPORTANT) }
    if (!show) return
    val notes = remember { releaseNotes.firstOrNull { it.first == BuildConfig.VERSION_NAME } }
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = { show = false },
        title = {
            Column {
                Text(L.t("已更新到 v", "Updated to v") + BuildConfig.VERSION_NAME, fontWeight = FontWeight.Black,
                    fontSize = 17.sp, color = AppColors.TextPrimary)
                Text(L.t("這一版改了什麼", "What's new"), fontSize = 12.sp, color = AppColors.TextSecondary)
            }
        },
        text = {
            Column {
                val lines = notes?.second.orEmpty()
                if (lines.isEmpty()) {
                    Text(L.t("這一版沒有列出說明，完整紀錄在「設定 → 關於 → 更新紀錄」。", "No notes for this version. The full history is in Settings → About → Version & updates."),
                        fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 19.sp)
                } else {
                    lines.forEach { line ->
                        Row(modifier = Modifier.padding(bottom = 6.dp)) {
                            Text("·", fontSize = T.Body, color = AppColors.TextTertiary,
                                modifier = Modifier.padding(end = 6.dp))
                            Text(line, fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 19.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { show = false },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)
            ) { Text(L.t("知道了", "Got it")) }
        }
    )
}

/** 常用詞（只累計詞頻，不保留訊息原文） */
@Composable
fun TopWordsCard(scope: WordScope, wordSenders: Map<String, Map<String, Int>> = emptyMap()) {
    val wordFreq = scope.words
    // 預設看 3 字：2 字組合太容易切出「送了」「了貼」這種跨詞邊界的碎片
    var mode by remember { mutableStateOf("3") }
    var picked by remember { mutableStateOf<Pair<String, Int>?>(null) }
    val top = remember(wordFreq, mode) {
        wordFreq.entries.asSequence()
            .filter { e ->
                val w = e.key
                // 顯示前再擋一層：舊資料就算漏掉也不會出現在畫面上
                if (isJunkWord(w)) return@filter false
                val isCjk = w.all { it.code in 0x4e00..0x9fa5 }
                when (mode) {
                    "EN" -> !isCjk
                    else -> isCjk && w.length == mode.toInt()
                }
            }
            .sortedByDescending { it.value }
            .take(12).map { it.key to it.value }.toList()
    }

    Panel {
        SectionHead(L.t("常用詞", "Common words")) {
            // ⚠️ 標籤一定要寫目前算的是哪個區間 ——
            //    這張卡以前永遠是全期間，使用者切日期看到數字沒變會以為壞了。
            ScopeTag(scope.label)
            Spacer(modifier = Modifier.width(4.dp))
            SegBar(listOf("2" to L.t("2字", "2-char"), "3" to L.t("3字", "3-char"), "4" to L.t("4字", "4-char"), "EN" to L.t("英文", "English")), mode) { mode = it }
        }
        // 資料不完整時先把話講清楚，再給數字
        scope.note?.let { n ->
            Text(n, fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp,
                modifier = Modifier.padding(bottom = 6.dp))
        }
        run {
            if (top.isEmpty()) {
                Text(
                    if (wordFreq.isEmpty()) L.t("這段期間沒有累積到常用詞（只統計詞頻，不保留訊息內容）", "No words counted in this period (only counts are kept, never message text)")
                    else L.t("這個字數還沒有累積到資料，換一個看看", "Nothing counted at this length yet — try another"),
                    fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 16.sp
                )
                return@Panel
            }
            val maxCount = top.first().second.coerceAtLeast(1)
            picked?.let { (w, c) ->
                val share = (c * 100f / top.sumOf { it.second }.coerceAtLeast(1)).let { "%.1f".format(it) }
                val senders = wordSenders[w].orEmpty().entries.sortedByDescending { it.value }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                        .background(AppColors.SurfaceAlt, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(L.t("「$w」", "\"$w\""), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                        Text(L.t("$c 次 · 佔榜上 $share%", "$c times · $share% of the board"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.Chart.primary, maxLines = 1, softWrap = false)
                    }
                    // 誰傳的。⚠️ 只有 v3.20 之後收到的訊息才有這份資料 ——
                    //    過去的訊息沒有留內容，發話者回推不出來，所以舊詞會是空的。
                    // ⚠️ 發話者是**全期間**累計，沒有分日。上面那個次數跟著區間走、
                    //    這一段不會，兩邊對不起來是正常的 —— 所以要標出來，不要讓使用者自己猜。
                    if (senders.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        if (!scope.allTime) {
                            Text(L.t("以下發話者是全期間累計，不跟著上面的日期篩選", "The senders below are all-time totals and ignore the date filter"),
                                fontSize = T.Micro, color = AppColors.TextTertiary,
                                modifier = Modifier.padding(bottom = 3.dp))
                        }
                        senders.forEach { (name, cnt) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(name, fontSize = T.Label, color = AppColors.TextPrimary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(L.t("$cnt 則", "$cnt msgs"), fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                    color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(L.t("這個詞還沒有發話者紀錄（只記錄 v3.20 之後收到的訊息）", "No sender data for this word yet (only messages received since v3.20 are tracked)"),
                            fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                    }
                }
            }
            top.chunked(3).forEach { rowWords ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowWords.forEach { (word, count) ->
                        val ratio = count.toFloat() / maxCount
                        val rank = top.indexOfFirst { it.first == word } + 1
                        Column(
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(AppColors.Chart.primary.copy(alpha = 0.08f + 0.22f * ratio))
                                .clickable { picked = if (picked?.first == word) null else (word to count) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(word, fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(L.t("$count 次 · 第 $rank", "$count times · #$rank"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                        }
                    }
                    repeat(3 - rowWords.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** 詳情頁的小標 */
@Composable
private fun DetailHead(text: String) {
    // ⚠️ 這個彈窗有五、六個小標與十幾列，每列多 2dp 就是整整多一段。
    //    間距一律走小數值，密度靠字重與顏色撐，不要靠留白。
    Text(text, fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextSecondary,
        modifier = Modifier.padding(top = 10.dp, bottom = 3.dp), maxLines = 1, softWrap = false)
}

/** 詳情頁的一列「標題 — 值」 */
@Composable
private fun DetailLine(label: String, value: String, accent: Color = AppColors.TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = T.Body, color = AppColors.TextSecondary, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Text(value, fontSize = T.Body, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, softWrap = false)
    }
}

@Composable
fun ContactDetailDialog(
    stat: SenderStat,
    insight: RelateViewModel.ContactInsight,
    onDismiss: () -> Unit,
    onSetTag: (() -> Unit)? = null
) {
    val (selectedHour, setSelectedHour) = remember { mutableStateOf<Int?>(null) }
    val hourly = insight.hourly
    val maxAct = (hourly.maxOfOrNull { it.score } ?: 0L).coerceAtLeast(1L)
    val avgAct = hourly.sumOf { it.score }.toFloat() / 24f
    val dateFmt = remember { SimpleDateFormat("yyyy/MM/dd", Locale.US) }
    val weekNames = listOf(L.t("週日", "Sun"), L.t("週一", "Mon"), L.t("週二", "Tue"), L.t("週三", "Wed"), L.t("週四", "Thu"), L.t("週五", "Fri"), L.t("週六", "Sat"))

    AlertDialog(
        containerColor = AppColors.Surface, onDismissRequest = onDismiss,
        title = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.tagChip(stat.category, 6.dp).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text(ContactCategory.displayLabel(stat.category), color = stat.category.color, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                    if (stat.isGroup) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(modifier = Modifier.background(AppColors.GroupBg, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 3.dp)) {
                            Text(L.t("群組", "Group"), color = AppColors.GroupText, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(stat.unifiedName, fontWeight = FontWeight.Black, fontSize = 18.sp, lineHeight = 22.sp,
                    color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (insight.ready && insight.rank > 0) {
                    Text(
                        L.t("本期第 ", "#") + insight.rank + L.t(" 名／共 ", " of ") + insight.totalContacts + L.t(" 位 · 佔你全部訊息 ", " people · ") + insight.sharePct + "%",
                        fontSize = T.Label, color = AppColors.ActiveBlue, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                if (!insight.ready) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = AppColors.ActiveBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(L.t("計算中…", "Calculating…"), fontSize = T.Body, color = AppColors.TextSecondary)
                    }
                    return@Column
                }

                if (insight.missedCalls > 0) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).background(AppColors.WorkBg, RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = AppColors.WorkText, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(L.t("本期有 ", "This period: ") + insight.missedCalls + L.t(" 通未接來電", " missed calls"), color = AppColors.WorkText, fontSize = T.Label, fontWeight = FontWeight.Bold)
                    }
                }

                // ── 本期總覽 ──
                Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatPair(L.t("收到訊息", "Messages received"), insight.msgCount.toString() + L.t(" 則", " msgs"), insight.words.toString() + L.t(" 字", " chars"), Modifier.weight(1f))
                    StatPair(L.t("停留時間", "Time in chat"), formatDuration(insight.staySeconds), L.t("開啟聊天室", "chats you opened"), Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatPair(L.t("平均每則", "Avg per message"), insight.avgWords.toString() + L.t(" 字", " chars"), L.t("訊息長度", "Message length"), Modifier.weight(1f))
                    StatPair(L.t("通話", "Calls"), insight.callCount.toString() + L.t(" 通", " calls"),
                        if (insight.callSeconds > 0) formatDuration(insight.callSeconds) else null, Modifier.weight(1f))
                }

                // ── 關係節奏 ──
                DetailHead(L.t("關係節奏", "Rhythm"))
                DetailLine(L.t("第一次互動", "First contact"), dateFmt.format(Date(insight.firstSeen)))
                DetailLine(L.t("最近一次互動", "Last contact"),
                    dateFmt.format(Date(insight.lastSeen)) +
                        (if (insight.daysSinceLast == 0) L.t("（今天）", " (today)") else L.t("（${insight.daysSinceLast} 天前）", " (${insight.daysSinceLast} days ago)")),
                    if (insight.daysSinceLast > 30) AppColors.WorkText else AppColors.TextPrimary)
                DetailLine(L.t("認識長度", "Known for"), insight.spanDays.toString() + L.t(" 天", " days"))
                DetailLine(L.t("本期有互動的天數", "Active days this period"), insight.activeDays.toString() + L.t(" 天", " days"))
                DetailLine(L.t("最長連續互動", "Longest streak"), insight.longestStreak.toString() + L.t(" 天", " days"),
                    if (insight.longestStreak >= 7) AppColors.Positive else AppColors.TextPrimary)
                if (insight.topHour >= 0) {
                    DetailLine(L.t("最常聯絡時段", "Busiest hour"), String.format(Locale.US, "%02d:00 - %02d:59", insight.topHour, insight.topHour))
                }
                if (insight.topWeekday in 0..6) DetailLine(L.t("最常聯絡星期", "Busiest weekday"), weekNames[insight.topWeekday])

                // ── 平台分佈 ──
                if (insight.platforms.isNotEmpty()) {
                    DetailHead(L.t("從哪裡來", "Which apps"))
                    val maxP = insight.platforms.maxOf { it.second }.toFloat().coerceAtLeast(1f)
                    insight.platforms.forEach { (app, n) ->
                        DataRow(
                            name = appLabel(app),
                            dotColor = AppColors.AppBrands[app] ?: AppColors.TextSecondary,
                            progress = n / maxP,
                            primary = n.toString() + L.t(" 筆", " records")
                        )
                    }
                }

                // ── 近 8 週趨勢 ──
                if (insight.weekly.any { it.second > 0 }) {
                    DetailHead(L.t("近 8 週訊息數", "Messages, last 8 weeks"))
                    val maxW = insight.weekly.maxOf { it.second }.coerceAtLeast(1)
                    // 跟其他圖表一致：點下去看得到那一週的實際數字
                    var pickedWeek by remember { mutableStateOf<Int?>(null) }
                    Box(modifier = Modifier.fillMaxWidth().heightIn(min = 20.dp), contentAlignment = Alignment.CenterStart) {
                        val pw = pickedWeek
                        if (pw != null && pw in insight.weekly.indices) {
                            val (lbl, n) = insight.weekly[pw]
                            Text(L.t("$lbl · $n 則", "$lbl · $n msgs"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().height(72.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        insight.weekly.forEachIndexed { wi, pair ->
                            val n = pair.second
                            val on = pickedWeek == wi
                            // 整根欄位可點，矮的那幾週才點得到
                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight()
                                    .clickable { pickedWeek = if (on) null else wi },
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().fillMaxHeight((n.toFloat() / maxW).coerceIn(0.03f, 1f))
                                    .background(
                                        if (on) AppColors.BrandPrimary else if (n > 0) AppColors.ActiveBlue else AppColors.BorderLight,
                                        RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                                    ))
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 3.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        insight.weekly.forEach { (label, _) ->
                            Text(label, fontSize = T.Micro, color = AppColors.TextTertiary,
                                modifier = Modifier.weight(1f), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
                        }
                    }
                    Text(L.t("最高 ", "peak ") + maxW + L.t(" 則／週", " msgs/week"), fontSize = T.Micro, color = AppColors.TextTertiary, modifier = Modifier.padding(top = 4.dp))
                }

                // ── 24 小時活躍 ──
                DetailHead(L.t("24 小時活躍", "Active around the clock"))
                Box(modifier = Modifier.fillMaxWidth().heightIn(min = 60.dp).background(AppColors.Background, RoundedCornerShape(8.dp)).padding(10.dp)) {
                    val h = selectedHour
                    if (h != null) {
                        val hs = hourly[h]
                        Column {
                            Text(String.format(Locale.US, "%02d:00 - %02d:59", hs.hour, hs.hour) + L.t(" · 活躍指數 ", " · activity ") + hs.score,
                                color = AppColors.ActiveBlue, fontWeight = FontWeight.Bold, fontSize = T.Body)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(hs.msgCount.toString() + L.t(" 則訊息 · 停留 ", " messages · ") + formatDuration(hs.durationSeconds) +
                                (if (hs.missedCalls > 0) " · " + hs.missedCalls + L.t(" 通未接", " missed") else ""),
                                color = AppColors.TextSecondary, fontSize = T.Label)
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth().height(100.dp).padding(top = 10.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val yPos = size.height - (avgAct / maxAct.toFloat()) * size.height
                        drawLine(
                            color = Color.Red.copy(alpha = 0.45f), start = Offset(0f, yPos), end = Offset(size.width, yPos),
                            strokeWidth = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                        )
                    }
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(1.dp), verticalAlignment = Alignment.Bottom) {
                        for (hour in 0..23) {
                            val value = hourly[hour].score
                            val pct = (value.toFloat() / maxAct.toFloat()).coerceIn(0.02f, 1f)
                            val barColor = when {
                                selectedHour == hour -> AppColors.BrandPrimary
                                value > 0 -> AppColors.ActiveBlue
                                else -> AppColors.BorderLight
                            }
                            Column(modifier = Modifier.weight(1f).fillMaxHeight().clickable { setSelectedHour(if (selectedHour == hour) null else hour) },
                                verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(modifier = Modifier.fillMaxWidth(0.85f).fillMaxHeight(pct)
                                    .background(barColor, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)))
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf(0, 6, 12, 18, 23).forEach {
                        Text(String.format(Locale.US, "%02d", it), fontSize = T.Micro, color = AppColors.TextTertiary)
                    }
                }
                Text(L.t("紅色虛線是這位聯絡人的平均值；活躍指數 = 訊息數 + 停留分鐘數", "The red dashed line is this contact's average; activity = messages + minutes spent"),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp, modifier = Modifier.padding(top = 6.dp))

                // ── 群組成員 ──
                if (stat.isGroup && stat.subSenders.isNotEmpty()) {
                    DetailHead(L.t("群組成員發言排行", "Who talks most in this group"))
                    val maxSub = stat.subSenders.values.maxOrNull()?.toFloat()?.coerceAtLeast(1f) ?: 1f
                    stat.subSenders.toList().sortedByDescending { it.second }.take(15).forEach { (name, count) ->
                        DataRow(name = name, dotColor = AppColors.GroupText, progress = count / maxSub, primary = count.toString() + L.t(" 則", " msgs"))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) { Text(L.t("關閉", "Close")) }
        },
        dismissButton = if (onSetTag != null) {
            { OutlinedButton(onClick = onSetTag) { Text(L.t("設定標籤", "Set tag"), color = AppColors.TextPrimary) } }
        } else null
    )
}

/** 排行列：名次 + 名稱 + 標籤 + 迷你長條 + 雙欄數值。高度約為舊版卡片的三分之一。 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
fun RankRow(
    rank: Int,
    stat: SenderStat,
    maxScore: Float,
    sortType: SortType,
    onLongClick: () -> Unit = {},
    onClick: () -> Unit
) {
    val score = if (sortType == SortType.TIME) stat.totalDurationSeconds.toFloat() else (stat.msgCount + stat.callCount).toFloat()
    val progress = if (maxScore > 0f) (score / maxScore).coerceIn(0f, 1f) else 0f
    val accent = if (stat.isGroup) AppColors.GroupText else stat.category.color

    Row(
        // ⚠️ 長按要寫在這裡，不能包在外面。
        //    這一列自己就吃掉點擊事件了，外層再包 combinedClickable 收不到手勢。
        modifier = Modifier.fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("$rank", fontSize = T.Label, fontWeight = FontWeight.Black,
            color = if (rank <= 3) AppColors.ActiveBlue else AppColors.TextTertiary,
            // widthIn 而非 width：名次會到三位數，字體再放大就會被切掉
            modifier = Modifier.widthIn(min = 18.dp), textAlign = TextAlign.Center, maxLines = 1, softWrap = false)

        Column(modifier = Modifier.weight(1f).padding(start = 4.dp, end = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // 標籤才是使用者要看的資訊；群組只用一個小記號附註，不再蓋掉標籤
                Box(modifier = Modifier.tagChip(stat.category, 4.dp)
                    .padding(horizontal = 5.dp, vertical = 1.dp)) {
                    Text(ContactCategory.displayLabel(stat.category), color = stat.category.color, fontSize = T.Micro,
                        fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                if (stat.isGroup) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(modifier = Modifier.background(AppColors.GroupBg, RoundedCornerShape(3.dp))
                        .padding(horizontal = 3.dp, vertical = 1.dp)) {
                        Text(L.t("群", "groups"), color = AppColors.GroupText, fontSize = T.Micro, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(stat.unifiedName, fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(AppColors.Background)) {
                Box(modifier = Modifier.fillMaxWidth(progress).fillMaxHeight().background(accent))
            }
        }

        Column(horizontalAlignment = Alignment.End, modifier = Modifier.widthIn(min = 58.dp)) {
            Text(L.t("${stat.msgCount} 則", "${stat.msgCount} msgs"), fontSize = T.Body, fontWeight = FontWeight.Black,
                color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
            Text(
                buildString {
                    append(formatDuration(stat.totalDurationSeconds))
                    if (stat.callCount > 0) append(L.t(" · ${stat.callCount} 通", " · ${stat.callCount} calls"))
                },
                fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false
            )
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
fun LeaderboardView(viewModel: RelateViewModel) {
    val records by viewModel.interactions.collectAsState()
    val categoriesMap by viewModel.categories.collectAsState()
    val aliases by viewModel.aliases.collectAsState()
    val availableCats by viewModel.availableCategories.collectAsState()
    val filter by viewModel.timeFilter.collectAsState()
    val sort by viewModel.sortType.collectAsState()
    val catFilter by viewModel.categoryFilter.collectAsState()
    val appFilter by viewModel.appFilter.collectAsState()
    val groupFilter by viewModel.groupFilter.collectAsState()
    val weekStartDay by viewModel.weekStartDay.collectAsState()

    val (selectedContact, setSelectedContact) = remember { mutableStateOf<SenderStat?>(null) }
    var tagTarget by remember { mutableStateOf<String?>(null) }
    var showFilters by remember { mutableStateOf(false) }
    var selectionMode by remember { mutableStateOf(false) }
    val picked = remember { mutableStateListOf<String>() }
    // rememberSaveable：Activity 被系統回收再回來時，捲動位置要還在，
    // 不然每次切出去再切回來都被彈回最上面。
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    fun exitSelection() { selectionMode = false; picked.clear() }

    // 多選中按返回＝取消多選，而不是離開這一頁。
    BackHandler(enabled = selectionMode) { exitSelection() }

    // ⚠️ 千萬不要在 remember{} 裡直接算排行。
    //    getLeaderboard 會掃過全部紀錄（可以到數萬筆），remember 是同步的，
    //    等於在主執行緒做全表運算；而 key 包含 records，
    //    每收到一則通知就重算一次，畫面直接凍住 → ANR。
    val lb by produceState(
        viewModel.cachedLeader,
        records, categoriesMap, aliases, availableCats, filter, sort, catFilter, appFilter, groupFilter
    ) {
        delay(300)
        // ⚠️ 不要在這裡把 value 標成 ready = false。
        //    那會讓畫面上的內容整個消失換成轉圈圈，捲動位置跟著歸零 ——
        //    每來一則通知、每切一次日期都跳回最上面，就是這一行造成的。
        //    舊資料先留著，算完再換掉；只有「從來沒算過」時才會是 ready = false。
        val next = withContext(Dispatchers.Default) {
            runCatching {
                viewModel.buildLeaderboard(records, categoriesMap, aliases, availableCats, filter, sort, catFilter, appFilter, groupFilter)
            }
        }
        next.getOrNull()?.let { value = it }
            ?: next.exceptionOrNull()?.let { viewModel.recordError("buildLeaderboard", it) }
    }
    val leaderboard = lb.list
    val availableApps = lb.apps
    val maxScore = if (sort == SortType.TIME) {
        leaderboard.maxOfOrNull { it.totalDurationSeconds }?.toFloat()?.coerceAtLeast(1f) ?: 1f
    } else {
        leaderboard.maxOfOrNull { it.msgCount + it.callCount }?.toFloat()?.coerceAtLeast(1f) ?: 1f
    }
    val activeFilterCount = listOfNotNull(appFilter, catFilter?.label).size + (if (groupFilter != GroupFilter.ALL) 1 else 0)

    // 排行列彼此相連成一張表，間距由各 item 自行控制
    Box(modifier = Modifier.fillMaxSize()
        // 左右滑動換上一期／下一期，跟日期列上的 ‹ › 同一件事
        .dateSwipe(filter, viewModel::setTimeFilter)) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = D.Gutter, end = D.Gutter, top = D.Gutter, bottom = if (selectionMode) 76.dp else D.Gutter),
        modifier = Modifier.fillMaxSize()
    ) {
        stickyHeader {
            Column(modifier = Modifier.background(AppColors.Background)) {
                StickyDateBar(filter, viewModel::setTimeFilter, weekStartDay)
                if (!lb.ready) {
                    Spacer(modifier = Modifier.height(D.Gap))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.ActiveBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(L.t("計算中…", "Calculating…"), fontSize = T.Label, color = AppColors.TextSecondary)
                    }
                }
                Spacer(modifier = Modifier.height(D.Gap))
            }
        }

        // ── 標籤篩選：直接露出來。藏在「篩選」面板裡使用者找不到。
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = D.Gap),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val allOn = catFilter == null
                Box(modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (allOn) AppColors.BrandPrimary else AppColors.Surface)
                    .border(1.dp, if (allOn) AppColors.BrandPrimary else AppColors.BorderLight, RoundedCornerShape(14.dp))
                    .clickable { viewModel.setCategoryFilter(null) }
                    .padding(horizontal = 12.dp, vertical = 5.dp)) {
                    Text(L.t("全部標籤", "All tags"), color = if (allOn) AppColors.OnBrand else AppColors.TextSecondary,
                        fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                availableCats.forEach { cat ->
                    val on = catFilter?.id == cat.id
                    Box(modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .then(if (on) Modifier.background(cat.color) else Modifier.tagChip(cat, 14.dp))
                        .border(1.dp, if (on) cat.color else AppColors.BorderLight, RoundedCornerShape(14.dp))
                        .clickable { viewModel.setCategoryFilter(cat) }
                        .padding(horizontal = 12.dp, vertical = 5.dp)) {
                        Text(ContactCategory.displayLabel(cat), color = if (on) Color.White else cat.color,
                            fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        // ── 控制列：排序 + 篩選收合，只佔一行 ──
        item {
            // 字體放大時右邊那組會換到下一行，「篩選」才不會被擠出畫面
            FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SegBar(
                    listOf(SortType.MESSAGES.name to L.t("訊息", "Messages"), SortType.TIME.name to L.t("時長", "Duration")),
                    sort.name
                ) { viewModel.setSortType(SortType.valueOf(it)) }

                Row(modifier = Modifier.align(Alignment.CenterVertically), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(L.t("${leaderboard.size} 位", "${leaderboard.size} people"), fontSize = T.Label, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)

                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(if (selectionMode) AppColors.BrandPrimary else AppColors.Surface)
                        .border(1.dp, if (selectionMode) AppColors.BrandPrimary else AppColors.BorderLight, RoundedCornerShape(8.dp))
                        .clickable { if (selectionMode) exitSelection() else selectionMode = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(if (selectionMode) L.t("完成", "Done") else L.t("選取", "Select"), fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                        color = if (selectionMode) AppColors.OnBrand else AppColors.TextPrimary)
                }

                Box(
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        .background(if (activeFilterCount > 0) AppColors.ActiveBlue else AppColors.Surface)
                        .border(1.dp, if (activeFilterCount > 0) AppColors.ActiveBlue else AppColors.BorderLight, RoundedCornerShape(8.dp))
                        .clickable { showFilters = !showFilters }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        if (activeFilterCount > 0) L.t("篩選 $activeFilterCount", "Filters $activeFilterCount") else L.t("篩選", "Filter"),
                        fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                        color = if (activeFilterCount > 0) AppColors.OnAccent else AppColors.TextPrimary
                    )
                }
                }
            }
            Spacer(modifier = Modifier.height(D.Gap))
        }

        // ── 篩選面板（預設收合，不再佔滿三行） ──
        if (showFilters) {
            item {
                Column {
                Panel {
                    Text(L.t("類型", "Type"), fontSize = T.Micro, color = AppColors.TextSecondary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GroupFilter.entries.forEach { g ->
                            val on = groupFilter == g
                            Box(modifier = Modifier
                                .background(if (on) AppColors.BrandPrimary else AppColors.Background, RoundedCornerShape(14.dp))
                                .clickable { viewModel.setGroupFilter(g) }
                                .padding(horizontal = 12.dp, vertical = 5.dp)) {
                                Text(g.label, color = if (on) AppColors.OnBrand else AppColors.TextSecondary, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(L.t("平台", "App"), fontSize = T.Micro, color = AppColors.TextSecondary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val allOn = appFilter == null
                        Box(modifier = Modifier
                            .background(if (allOn) AppColors.BrandPrimary else AppColors.Background, RoundedCornerShape(14.dp))
                            .clickable { viewModel.setAppFilter(null) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)) {
                            Text(L.t("全平台", "All apps"), color = if (allOn) AppColors.OnBrand else AppColors.TextSecondary, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                        availableApps.forEach { app ->
                            val on = appFilter == app
                            val brand = AppColors.AppBrands[app] ?: AppColors.BrandPrimary
                            Box(modifier = Modifier
                                .background(if (on) brand else AppColors.Background, RoundedCornerShape(14.dp))
                                .clickable { viewModel.setAppFilter(app) }
                                .padding(horizontal = 12.dp, vertical = 5.dp)) {
                                Text(appLabel(app), color = if (on) Color.White else AppColors.TextSecondary, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(L.t("標籤", "Tag"), fontSize = T.Micro, color = AppColors.TextSecondary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val allOn = catFilter == null
                        Box(modifier = Modifier
                            .background(if (allOn) AppColors.BrandPrimary else AppColors.Background, RoundedCornerShape(14.dp))
                            .clickable { viewModel.setCategoryFilter(null) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)) {
                            Text(L.t("全標籤", "All tags"), color = if (allOn) AppColors.OnBrand else AppColors.TextSecondary, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                        availableCats.forEach { cat ->
                            val on = catFilter?.id == cat.id
                            Box(modifier = Modifier
                                .background(if (on) cat.color else AppColors.Background, RoundedCornerShape(14.dp))
                                .clickable { viewModel.setCategoryFilter(cat) }
                                .padding(horizontal = 12.dp, vertical = 5.dp)) {
                                Text(ContactCategory.displayLabel(cat), color = if (on) Color.White else cat.color, fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(D.Gap))
                }
            }
        }

        if (leaderboard.isEmpty() && lb.ready) {
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.DateRange, contentDescription = null, modifier = Modifier.size(40.dp), tint = AppColors.BorderStrong)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(L.t("沒有符合條件的資料", "Nothing matches"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
                }
            }
        } else {
            // 逐列 item，維持惰性渲染。聯絡人可能有數百位，
            // 全部塞進單一 item 會一次組完所有節點，捲動直接卡死。
            itemsIndexed(leaderboard, key = { _, s -> s.unifiedName }) { i, stat ->
                val first = i == 0
                val last = i == leaderboard.size - 1
                val shape = RoundedCornerShape(
                    topStart = if (first) D.Radius else 0.dp, topEnd = if (first) D.Radius else 0.dp,
                    bottomStart = if (last) D.Radius else 0.dp, bottomEnd = if (last) D.Radius else 0.dp
                )
                val isSel = picked.contains(stat.unifiedName)
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(if (isSel) AppColors.ActiveBlue.copy(alpha = 0.07f) else AppColors.Surface, shape)
                        .border(1.dp, if (isSel) AppColors.ActiveBlue else AppColors.BorderLight, shape)
                        .padding(horizontal = D.CardPad)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selectionMode) {
                            Checkbox(
                                checked = isSel,
                                onCheckedChange = { if (isSel) picked.remove(stat.unifiedName) else picked.add(stat.unifiedName) },
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            RankRow(
                                i + 1, stat, maxScore, sort,
                                // 長按直接進多選並勾起這一位 —— 跟聯絡人頁同一個手勢。
                                // 先按上面的「選取」再一個個勾，多了一步而且不直覺。
                                onLongClick = {
                                    if (!selectionMode) selectionMode = true
                                    if (!picked.contains(stat.unifiedName)) picked.add(stat.unifiedName)
                                }
                            ) {
                                if (selectionMode) {
                                    if (isSel) picked.remove(stat.unifiedName) else picked.add(stat.unifiedName)
                                } else setSelectedContact(stat)
                            }
                        }
                    }
                    if (!last) HorizontalDivider(color = AppColors.BorderLight.copy(alpha = 0.6f))
                }
            }
        }
    }

        ListScrollbar(listState)
        ScrollTopButton(listState)

        if (selectionMode) {
            BatchTagBar(
                selectedCount = picked.size,
                totalCount = leaderboard.size,
                categories = availableCats,
                onSelectAll = {
                    if (picked.size == leaderboard.size) picked.clear()
                    else { picked.clear(); picked.addAll(leaderboard.map { it.unifiedName }) }
                },
                onApply = { catId -> viewModel.setCategories(picked.toList(), catId); exitSelection() },
                onExit = { exitSelection() }
            )
        }
    }

    tagTarget?.let { t ->
        QuickTagDialog(
            name = t,
            categories = availableCats,
            onPick = { catId -> viewModel.setCategory(t, catId); tagTarget = null },
            onDismiss = { tagTarget = null }
        )
    }

    if (selectedContact != null) {
        val target = selectedContact!!.unifiedName
        // 同樣不能在主執行緒掃全表：點一位聯絡人就卡一次。
        val insight by produceState(RelateViewModel.ContactInsight(), records, aliases, target, filter) {
            value = withContext(Dispatchers.Default) {
                viewModel.buildContactInsight(records, aliases, target, filter)
            }
        }
        ContactDetailDialog(
            stat = selectedContact!!,
            insight = insight,
            onDismiss = { setSelectedContact(null) },
            onSetTag = { tagTarget = target }
        )
    }
}

/**
 * 常用詞雜訊清理：逐個勾選。
 *
 * ⚠️ 不要做成「全部清掉」的一鍵動作。判定是靠規則與人名比對，一定會有誤判，
 *    而且清掉之後累積的次數就回不來了。預設全勾，使用者只要取消想留的那幾個。
 */
@Composable
fun WordPurgeDialog(
    words: List<Pair<String, Int>>,
    onConfirm: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val unchecked = remember { mutableStateListOf<String>() }
    var query by remember { mutableStateOf("") }
    val shown = remember(words, query) {
        if (query.isBlank()) words else words.filter { it.first.contains(query, true) }
    }
    val picked = words.map { it.first }.filter { it !in unchecked }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("清掉常用詞裡的雜訊", "Clean up common words"), fontWeight = FontWeight.Black, fontSize = 18.sp,
                    letterSpacing = (-0.3).sp, color = AppColors.TextPrimary)
                Text(L.t("系統自動產生的字，以及被切碎的人名。取消勾選的會保留。", "Auto-generated phrases and fragments of people's names. Unticked ones are kept."),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp)
            }
        },
        text = {
            Column {
                if (words.isEmpty()) {
                    Text(L.t("目前沒有偵測到需要清掉的詞。", "Nothing to clean up right now."), fontSize = T.Body, color = AppColors.TextSecondary)
                    return@Column
                }
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text(L.t("搜尋詞…", "Search words…"), fontSize = T.Label) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = T.Body),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.BrandPrimary,
                        unfocusedBorderColor = AppColors.BorderLight
                    )
                )
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(L.t("已勾選 ${picked.size} / ${words.size}", "${picked.size} / ${words.size} selected"), fontSize = T.Label,
                        fontWeight = FontWeight.Bold, color = AppColors.TextSecondary,
                        modifier = Modifier.weight(1f), maxLines = 1, softWrap = false)
                    Text(if (unchecked.isEmpty()) L.t("全部不選", "Deselect all") else L.t("全選", "Select all"),
                        fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (unchecked.isEmpty()) { unchecked.clear(); unchecked.addAll(words.map { it.first }) }
                                else unchecked.clear()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp))
                }
                if (shown.isEmpty()) {
                    Text(L.t("找不到「$query」", "No results for \"$query\""), fontSize = T.Body, color = AppColors.TextSecondary,
                        modifier = Modifier.padding(vertical = 16.dp))
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(shown, key = { it.first }) { (w, n) ->
                            val on = w !in unchecked
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable { if (on) unchecked.add(w) else unchecked.remove(w) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = on, onCheckedChange = {
                                    if (on) unchecked.add(w) else unchecked.remove(w)
                                })
                                Text(w, fontSize = T.Body, fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(L.t("$n 次", "$n times"), fontSize = T.Micro, color = AppColors.TextTertiary,
                                    maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
                Text(L.t("勾選的會從常用詞統計中移除，其他詞的累積不受影響。此操作無法復原。", "Ticked words are removed from the word counts; the rest are untouched. This can't be undone."),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(picked.toSet()) },
                enabled = picked.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)
            ) { Text(L.t("清掉 ${picked.size} 個", "Remove ${picked.size}"), fontSize = T.Label, maxLines = 1, softWrap = false) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) }
        }
    )
}

/** 逐筆確認畫面上的一列 */
data class JunkEntry(
    val name: String,
    val count: Int,
    val lastTs: Long,
    val apps: Set<String>,
    val rawNames: List<String>,
    val reason: String
)

/**
 * 非真人來源逐筆確認。
 *
 * ⚠️ 為什麼一定要有這一頁：橫幅只寫「202 個非真人來源」，
 *    使用者無從判斷裡面有沒有誤判的真人，只能整批賭下去。
 *    規則會誤判（群組名稱撞到關鍵字就會中），所以要能一列一列看、一列一列取消勾選。
 *
 * ⚠️ 本 App 不保存訊息原文，所以這裡能給的「是哪則通知」就是**通知標題本身**
 *    （也就是聯絡人名稱）、平台、筆數、最近時間，以及命中的規則。
 *    不要為了做這頁去存訊息內容 —— 那會直接破壞「不讀取訊息內容」這個前提。
 */
@Composable
fun JunkReviewDialog(
    names: List<String>,
    records: List<InteractionRecord>,
    aliases: Map<String, String>,
    onApply: (List<String>) -> Unit,
    onDelete: (List<String>) -> Unit,
    /** 記住這些其實是真人，之後不再列入提醒 */
    onKeep: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("M/d HH:mm", Locale.US) }
    // 預設全勾：多數情況判定是對的，使用者只要取消少數誤判。
    val unchecked = remember { mutableStateListOf<String>() }

    // ⚠️ 全表掃描，不能放在 remember{} 直接算 —— 那是主執行緒。
    val entries by produceState(emptyList<JunkEntry>(), names, records, aliases) {
        value = withContext(Dispatchers.Default) {
            val wanted = names.toHashSet()
            val counts = HashMap<String, Int>()
            val last = HashMap<String, Long>()
            val apps = HashMap<String, MutableSet<String>>()
            val raws = HashMap<String, LinkedHashSet<String>>()
            records.forEach { r ->
                val u = aliases[r.rawSenderName] ?: r.rawSenderName
                if (u in wanted) {
                    counts[u] = (counts[u] ?: 0) + 1
                    if (r.timestamp > (last[u] ?: 0L)) last[u] = r.timestamp
                    apps.getOrPut(u) { HashSet() }.add(r.appName)
                    raws.getOrPut(u) { LinkedHashSet() }.add(r.rawSenderName)
                }
            }
            names.map { n ->
                JunkEntry(
                    n, counts[n] ?: 0, last[n] ?: 0L,
                    apps[n] ?: emptySet(),
                    (raws[n] ?: LinkedHashSet()).toList().ifEmpty { listOf(n) },
                    junkReason(n)
                )
            }.sortedByDescending { it.count }
        }
    }
    val picked = names.filter { it !in unchecked }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("確認非真人來源", "Confirm non-human sources"), fontWeight = FontWeight.Black, fontSize = 18.sp,
                    letterSpacing = (-0.3).sp, color = AppColors.TextPrimary)
                Text(L.t("下面是通知上顯示的名稱。取消勾選代表它其實是真人。", "These are the names shown in notifications. Untick any that is actually a person."),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp)
            }
        },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L.t("已勾選 ${picked.size} / ${names.size}", "${picked.size} / ${names.size} selected"), fontSize = T.Label,
                        fontWeight = FontWeight.Bold, color = AppColors.TextSecondary,
                        modifier = Modifier.weight(1f), maxLines = 1, softWrap = false)
                    Text(if (unchecked.isEmpty()) L.t("全部不選", "Deselect all") else L.t("全選", "Select all"),
                        fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (unchecked.isEmpty()) { unchecked.clear(); unchecked.addAll(names) }
                                else unchecked.clear()
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp))
                }
                if (entries.isEmpty()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp,
                            color = AppColors.ActiveBlue)
                    }
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                        itemsIndexed(entries, key = { _, e -> e.name }) { idx, e ->
                            val on = e.name !in unchecked
                            if (idx > 0) HorizontalDivider(color = AppColors.BorderLight.copy(alpha = 0.6f))
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable {
                                        if (on) unchecked.add(e.name) else unchecked.remove(e.name)
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = on, onCheckedChange = {
                                    if (on) unchecked.add(e.name) else unchecked.remove(e.name)
                                })
                                Column(modifier = Modifier.weight(1f).padding(start = 2.dp)) {
                                    Text(e.name, fontSize = T.Body, fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary, maxLines = 2,
                                        overflow = TextOverflow.Ellipsis)
                                    Text(
                                        buildString {
                                            if (e.apps.isNotEmpty()) {
                                                append(e.apps.joinToString(" · ") { shortAppName(it) })
                                                append("　")
                                            }
                                            append(L.t("${e.count} 則", "${e.count} msgs"))
                                            if (e.lastTs > 0L) append(L.t("　·　最近 ", "　·　latest ") + dateFmt.format(Date(e.lastTs)))
                                        },
                                        fontSize = T.Micro, color = AppColors.TextTertiary,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    Text(e.reason, fontSize = T.Micro, color = AppColors.WorkText,
                                        lineHeight = 14.sp, modifier = Modifier.padding(top = 2.dp))
                                    // 合併過的人，通知上的原名跟顯示名稱會不一樣，要一起攤開
                                    if (e.rawNames.size > 1 || e.rawNames.firstOrNull() != e.name) {
                                        Text(L.t("通知原名：", "From notifications: ") + "${e.rawNames.joinToString("、")}",
                                            fontSize = T.Micro, color = AppColors.TextTertiary,
                                            lineHeight = 14.sp, maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 2.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    L.t("標為系統通知：紀錄留著但統計不算，也不會再出現在清單上。\n", "Mark as system notice: the records stay but leave the statistics, and they drop off this list.\n") +
                        L.t("直接刪除：對方下次推播還是會重建。\n", "Just deleting them won't help — the next push recreates them.\n") +
                        L.t("取消勾選的會被記成真人，之後不再列入提醒。", "Unticked ones are treated as people and won't be flagged again."),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
                // ⚠️ 一定要有「什麼都不做」這個出口。
                //    不標成系統通知、也不刪，橫幅就會每次開 App 都跳出來，
                //    使用者等於被逼著在兩個不想要的選項裡挑一個。
                Text(L.t("這些都是真人，全部保留不再提醒", "These are all real people — keep them and stop asking"),
                    fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                    modifier = Modifier.padding(top = 8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onKeep(names) }
                        .padding(vertical = 4.dp))
            }
        },
        confirmButton = {
            Button(
                // 取消勾選的＝使用者判定為真人，順手記起來，下次不要再問
                onClick = { if (unchecked.isNotEmpty()) onKeep(unchecked.toList()); onApply(picked) },
                enabled = picked.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)
            ) { Text(L.t("標為系統通知 (${picked.size})", "Mark as system notice (${picked.size})"), fontSize = T.Label, maxLines = 1, softWrap = false) }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = { if (unchecked.isNotEmpty()) onKeep(unchecked.toList()); onDelete(picked) },
                    enabled = picked.isNotEmpty()
                ) {
                    Text(L.t("刪除", "Delete"), color = AppColors.WorkText, fontSize = T.Label, maxLines = 1, softWrap = false)
                }
                TextButton(onClick = onDismiss) {
                    Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary, fontSize = T.Label, maxLines = 1, softWrap = false)
                }
            }
        }
    )
}

@Composable
@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
fun ContactsCategoryView(viewModel: RelateViewModel) {
    val context = LocalContext.current
    val records by viewModel.interactions.collectAsState()
    val categoriesMap by viewModel.categories.collectAsState()
    val aliases by viewModel.aliases.collectAsState()
    val availableCats by viewModel.availableCategories.collectAsState()

    val searchQuery by viewModel.contactsSearchQuery.collectAsState()
    val sortType by viewModel.contactsSortType.collectAsState()
    val catFilter by viewModel.contactsCatFilter.collectAsState()
    val appFilter by viewModel.contactsAppFilter.collectAsState()

    // ⚠️ 這裡本來有五次各自獨立的全表掃描（去重、計數、App 對應、
    //    垃圾聯絡人、相似分組）全部寫在 remember{}，也就是全部跑在主執行緒。
    //    findSimilarGroups 更是 O(n²)，800 位聯絡人就是 60 萬次比對。合併並丟到背景。
    // ⚠️ key 一定要含 categoriesMap：垃圾來源清單、分類篩選都吃標籤，
    //    少了它，標籤改完畫面不會更新（按「標為系統通知」像沒反應）。
    val cb by produceState(viewModel.cachedContacts, records, aliases, categoriesMap) {
        delay(300)
        // ⚠️ 不要在這裡把 value 標成 ready = false。
        //    那會讓畫面上的內容整個消失換成轉圈圈，捲動位置跟著歸零 ——
        //    每來一則通知、每切一次日期都跳回最上面，就是這一行造成的。
        //    舊資料先留著，算完再換掉；只有「從來沒算過」時才會是 ready = false。
        val next = withContext(Dispatchers.Default) { runCatching { viewModel.buildContacts(records, aliases, categoriesMap) } }
        next.getOrNull()?.let { value = it }
            ?: next.exceptionOrNull()?.let { viewModel.recordError("buildContacts", it) }
    }
    val unifiedNamesList = cb.unifiedNames
    val interactionCounts = cb.counts
    val contactApps = cb.contactApps
    val availableApps = cb.apps

    val activeCatFilterId = catFilter?.id
    // 每個標籤底下有幾位 —— 以前只能一個個切篩選自己數
    val tagCounts = remember(unifiedNamesList, categoriesMap) {
        unifiedNamesList.groupingBy { categoriesMap[it] ?: ContactCategory.OTHER.id }.eachCount()
    }
    val filteredContacts = remember(unifiedNamesList, interactionCounts, searchQuery, activeCatFilterId, appFilter, contactApps, categoriesMap, sortType) {
        unifiedNamesList.filter { name ->
            val matchSearch = searchQuery.isBlank() || name.contains(searchQuery, ignoreCase = true)
            val catId = categoriesMap[name] ?: ContactCategory.OTHER.id
            // 預設不顯示「系統通知」—— 跟排行頁的規則一致。
            // 標為系統通知就是為了讓它們消失，留在清單上等於沒處理。
            // 想看的話把標籤篩選切到「系統通知」即可。
            val matchCat = if (activeCatFilterId == null) catId != ContactCategory.SYSTEM.id
                           else catId == activeCatFilterId
            val matchApp = appFilter == null || contactApps[name]?.contains(appFilter) == true
            matchSearch && matchCat && matchApp
        }.let { list ->
            if (sortType == ContactSortType.NAME) list.sortedBy { it }
            else list.sortedByDescending { interactionCounts[it] ?: 0 }
        }
    }

    val (showAddCategoryDialog, setShowAddCategoryDialog) = remember { mutableStateOf(false) }
    val (newCategoryName, setNewCategoryName) = remember { mutableStateOf("") }
    val (pendingAssignName, setPendingAssignName) = remember { mutableStateOf<String?>(null) }
    var mergeSource by remember { mutableStateOf<String?>(null) }
    // 「帳號與名稱」對話框開給誰
    var accountsTarget by remember { mutableStateOf<String?>(null) }
    var longPressTarget by remember { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<String?>(null) }
    var quickTagTarget by remember { mutableStateOf<String?>(null) }
    // 刪過的人又冒出來：不自動處理，問過使用者再決定
    var resurrected by remember { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }
    LaunchedEffect(cb.ready, records.size) {
        if (cb.ready) resurrected = viewModel.resurrectedNames()
    }
    var showAutoMerge by remember { mutableStateOf(false) }
    // 收起來就不再提醒，直到重開 App
    var junkDismissed by remember { mutableStateOf(false) }
    var showJunkReview by remember { mutableStateOf(false) }
    // 「刪除並封鎖」會刪紀錄又永久擋掉，不能一按就執行
    var pendingBlock by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var pendingBlockMany by remember { mutableStateOf<List<String>?>(null) }
    // 預設全勾：這張卡多數情況是整批想做同一件事
    val resurrectPicked = remember { mutableStateListOf<String>() }
    LaunchedEffect(resurrected) {
        resurrectPicked.clear()
        resurrectPicked.addAll(resurrected.map { it.first })
    }
    val similarGroups = cb.similar

    var selectionMode by remember { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<String>() }
    var showBatchCat by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Set<String>?>(null) }
    var pendingMerge by remember { mutableStateOf<List<String>?>(null) }
    val junkContacts = cb.junk

    fun toggleSelect(name: String) {
        if (selected.contains(name)) selected.remove(name) else selected.add(name)
    }
    fun exitSelection() { selectionMode = false; selected.clear() }

    // 多選中按返回＝取消多選，而不是離開這一頁。
    BackHandler(enabled = selectionMode) { exitSelection() }

    // 聯絡人可能有幾百位，沒有 listState 就沒辦法做捲動條與回頂鈕。
    // rememberSaveable：切出去再切回來不要彈回最上面。
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = if (selectionMode) 92.dp else 14.dp),
            // 0dp：聯絡人列彼此相連成一張卡，間距由各列自己的分隔線負責
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            if (resurrected.isNotEmpty()) {
                item {
                    NoticeCard(
                        title = L.t("刪除過的對象又有新紀錄", "Deleted contacts with new records"),
                        subtitle = L.t("你刪掉他們之後對方又傳了訊息，紀錄被重新建立。", "You deleted them, they messaged again, and the records came back."),
                        onDismiss = { resurrected = emptyList() }
                    ) {
                        // ⚠️ 這張卡可能列出十幾個人，一個一個按兩下太慢。
                        //    勾選 + 批次處理，而且預設全勾 —— 多數情況是整批想做同一件事。
                        val allNames = resurrected.map { it.first }
                        val allOn = resurrectPicked.size == allNames.size && allNames.isNotEmpty()
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(L.t("已選 ${resurrectPicked.size} / ${allNames.size}", "${resurrectPicked.size} / ${allNames.size} selected"), fontSize = T.Micro,
                                color = AppColors.TextTertiary, modifier = Modifier.weight(1f))
                            Text(if (allOn) L.t("取消全選", "Deselect all") else L.t("全選", "Select all"),
                                fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                                maxLines = 1, softWrap = false,
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        if (allOn) resurrectPicked.clear()
                                        else { resurrectPicked.clear(); resurrectPicked.addAll(allNames) }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        resurrected.forEach { (name, count) ->
                            val on = resurrectPicked.contains(name)
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { if (on) resurrectPicked.remove(name) else resurrectPicked.add(name) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = on, onCheckedChange = {
                                    if (on) resurrectPicked.remove(name) else resurrectPicked.add(name)
                                })
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(name, fontSize = T.Label, fontWeight = FontWeight.Bold,
                                        color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(L.t("新增 $count 筆", "$count added"), fontSize = T.Micro, color = AppColors.TextTertiary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            NoticeAction(L.t("保留 (${resurrectPicked.size})", "Keep (${resurrectPicked.size})"), AppColors.TextSecondary) {
                                if (resurrectPicked.isNotEmpty()) {
                                    resurrectPicked.forEach { viewModel.forgetDeleted(it) }
                                    resurrectPicked.clear()
                                    resurrected = viewModel.resurrectedNames()
                                }
                            }
                            // ⚠️ 這一顆會刪紀錄又封鎖，是不可逆的，一定要二次確認
                            NoticeAction(L.t("刪除並封鎖 (${resurrectPicked.size})", "Delete and block (${resurrectPicked.size})"), AppColors.WorkText) {
                                if (resurrectPicked.isNotEmpty()) pendingBlockMany = resurrectPicked.toList()
                            }
                        }
                    }
                }
            }

            // ⚠️ 垃圾聯絡人大多是系統通知，「刪除」沒有用 —— 對方下次再推播就會重建，
            //    使用者等於每隔幾天就要清一次。所以主要動作改成**標為系統通知**：
            //    紀錄留著、但排行與統計都不算它，而且不會再冒出來。
            //    刪除降為次要選項，整張卡也可以直接收起來不看。
            if (junkContacts.isNotEmpty() && !selectionMode && !junkDismissed) {
                item {
                    NoticeCard(
                        title = L.t("${junkContacts.size} 個非真人來源", "${junkContacts.size} non-human sources"),
                        subtitle = L.t("讚、追蹤、推播這類來源。點開可逐筆確認，取消誤判的。", "Likes, follows and pushes. Open to confirm them one by one and undo any mistakes."),
                        onOpen = { showJunkReview = true },
                        onDismiss = { junkDismissed = true }
                    ) {
                        // ⚠️ 這裡不能用 FlowRow：NoticeCard 的高度是先問「最少要多高」，
                        //    FlowRow 換到第二行的那顆會整顆不見。字體放大時直接改成上下排。
                        val actions: @Composable () -> Unit = {
                            NoticeAction(L.t("逐筆確認", "Review one by one"), AppColors.BrandPrimary, filled = true) { showJunkReview = true }
                            NoticeAction(L.t("標為系統通知", "Mark as system notice"), AppColors.TextSecondary) {
                                viewModel.setCategories(junkContacts, ContactCategory.SYSTEM.id)
                                Toast.makeText(context, L.t("已標為系統通知，統計不再算入", "Marked as system notices and excluded from stats"), Toast.LENGTH_SHORT).show()
                            }
                        }
                        if (LocalDensity.current.fontScale > 1.15f) Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { actions() }
                        else Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { actions() }
                        // 「直接刪除」刻意收進逐筆確認裡：刪了對方再推播就會重建，
                        // 放在最外層等於鼓勵使用者選錯的那一個。
                        Text(L.t("刪除沒有用，對方下次推播還是會重建", "Deleting won't help — the next push rebuilds it"), fontSize = T.Micro,
                            color = AppColors.TextTertiary, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }

            item {
                // ⚠️ LazyColumn 的 spacedBy 已改成 0（讓聯絡人列黏成一張卡），
                //    所以頭部這幾張卡要自己帶下方留白。
                Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    .background(AppColors.Surface, RoundedCornerShape(12.dp))
                    .border(1.dp, AppColors.BorderLight, RoundedCornerShape(12.dp)).padding(12.dp)) {
                    OutlinedTextField(
                        value = searchQuery, onValueChange = viewModel::setContactsSearch,
                        placeholder = { Text(L.t("搜尋名字...", "Search names..."), fontSize = 14.sp) }, singleLine = true,
                        textStyle = TextStyle(fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.BrandPrimary, unfocusedBorderColor = AppColors.BorderLight)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val allOn = appFilter == null
                        Box(modifier = Modifier
                            .background(if (allOn) AppColors.BrandPrimary else AppColors.Background, RoundedCornerShape(16.dp))
                            .clickable { viewModel.setContactsAppFilter(null) }
                            .padding(horizontal = 12.dp, vertical = 5.dp)) {
                            Text(L.t("全平台", "All apps"), color = if (allOn) AppColors.OnBrand else AppColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                        availableApps.forEach { app ->
                            val on = appFilter == app
                            val brand = AppColors.AppBrands[app] ?: AppColors.BrandPrimary
                            Box(modifier = Modifier
                                .background(if (on) brand else AppColors.Background, RoundedCornerShape(16.dp))
                                .clickable { viewModel.setContactsAppFilter(app) }
                                .padding(horizontal = 12.dp, vertical = 5.dp)) {
                                Text(appLabel(app), color = if (on) Color.White else AppColors.TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(modifier = Modifier.background(AppColors.BorderLight, RoundedCornerShape(8.dp)).padding(2.dp)) {
                            ContactSortType.entries.forEach { type ->
                                Box(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(if(sortType==type) AppColors.Surface else Color.Transparent).clickable{viewModel.setContactsSort(type)}.padding(horizontal=10.dp, vertical=4.dp)){ Text(type.label, fontSize=11.sp, fontWeight=if(sortType==type) FontWeight.Bold else FontWeight.Normal) }
                            }
                        }
                    }
                    // ⚠️ 標籤篩選從下拉選單改成一排膠囊，每顆直接寫人數。
                    //    下拉選單看不到數量，要知道「家人有幾位」得一個個切。
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val allOn = catFilter == null
                        // 「全部」不含系統通知，跟清單預設的顯示規則一致
                        val allCount = unifiedNamesList.size - (tagCounts[ContactCategory.SYSTEM.id] ?: 0)
                        Row(
                            modifier = Modifier.clip(RoundedCornerShape(14.dp))
                                .background(if (allOn) AppColors.BrandPrimary else AppColors.Surface)
                                .border(1.dp, if (allOn) AppColors.BrandPrimary else AppColors.BorderLight, RoundedCornerShape(14.dp))
                                .clickable { viewModel.setContactsCatFilter(null) }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(L.t("全部", "All"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                color = if (allOn) AppColors.OnBrand else AppColors.TextSecondary, maxLines = 1, softWrap = false)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$allCount", fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                color = if (allOn) AppColors.OnBrand.copy(alpha = 0.85f) else AppColors.TextTertiary, maxLines = 1, softWrap = false)
                        }
                        availableCats.forEach { cat ->
                            val on = catFilter?.id == cat.id
                            val n = tagCounts[cat.id] ?: 0
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(14.dp))
                                    .then(if (on) Modifier.background(cat.color) else Modifier.tagChip(cat, 14.dp))
                                    .clickable { viewModel.setContactsCatFilter(cat) }
                                    .padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ContactCategory.displayLabel(cat), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                    color = if (on) Color.White else cat.color, maxLines = 1, softWrap = false)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("$n", fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                    color = if (on) Color.White.copy(alpha = 0.85f) else cat.color.copy(alpha = 0.7f),
                                    maxLines = 1, softWrap = false)
                            }
                        }
                        Text(L.t("⚙ 管理", "⚙ Manage"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary,
                            maxLines = 1, softWrap = false,
                            modifier = Modifier.clip(RoundedCornerShape(14.dp))
                                .border(1.dp, AppColors.BorderLight, RoundedCornerShape(14.dp))
                                .clickable { showCategoryManager = true }
                                .padding(horizontal = 11.dp, vertical = 5.dp))
                    }
                }
            }

            if (filteredContacts.isEmpty() && cb.ready) {
                item { Text(L.t("沒有符合的聯絡人", "No matching contacts"), color = AppColors.TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 20.dp)) }
            }

            // ⚠️ 舊版每位聯絡人是一張獨立的圓角外框卡，幾百張堆起來全是框線；
            //    平台又用四個彩色膠囊呈現，使用者把系統字體放大後（實測約 1.8 倍）
            //    9sp 變成 16sp，四顆膠囊直接撐爆父容器，Row 不裁切所以溢出被切掉。
            //
            //    改成銀行 App 那種做法：整份清單是一張白卡，列與列之間用細分隔線，
            //    平台改成一行灰字（LINE · IG · Messenger），顏色只留給標籤。
            //    密度高、框線少、放大字體也不會爆。
            itemsIndexed(filteredContacts, key = { _, it -> it }) { idx, unifiedName ->
                val catId = categoriesMap[unifiedName] ?: ContactCategory.OTHER.id
                val currentCategory = availableCats.find { it.id == catId } ?: ContactCategory.OTHER
                val isSel = selected.contains(unifiedName)
                val rawNamesForThis = cb.rawByUnified[unifiedName] ?: listOf(unifiedName)
                val isFirst = idx == 0
                val isLast = idx == filteredContacts.lastIndex
                val shape = RoundedCornerShape(
                    topStart = if (isFirst) 12.dp else 0.dp, topEnd = if (isFirst) 12.dp else 0.dp,
                    bottomStart = if (isLast) 12.dp else 0.dp, bottomEnd = if (isLast) 12.dp else 0.dp
                )

                Column(
                    modifier = Modifier.fillMaxWidth()
                        .clip(shape)
                        .background(if (isSel) AppColors.ActiveBlue.copy(alpha = 0.06f) else AppColors.Surface)
                        // 手勢與排行頁一致：長按 = 進多選，點一下 = 開這個人的操作選單。
                        // ⚠️ 以前長按開選單、點一下什麼都不做，
                        //    結果捲到一半想批次分類時，唯一的入口（上方「選取」鈕）早就滑掉了。
                        .combinedClickable(
                            onClick = {
                                if (selectionMode) toggleSelect(unifiedName)
                                else longPressTarget = unifiedName
                            },
                            onLongClick = {
                                if (!selectionMode) selectionMode = true
                                if (!selected.contains(unifiedName)) selected.add(unifiedName)
                            }
                        )
                ) {
                    if (!isFirst) HorizontalDivider(color = AppColors.BorderLight, modifier = Modifier.padding(start = 14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectionMode) {
                            Checkbox(checked = isSel, onCheckedChange = { toggleSelect(unifiedName) })
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(unifiedName, fontWeight = FontWeight.Bold, fontSize = T.Body,
                                color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            // 平台與合併來源合成一行灰字，字體再大也只是換行不會爆版
                            val apps = contactApps[unifiedName].orEmpty()
                            val merged = rawNamesForThis.size > 1
                            if (apps.isNotEmpty() || merged) {
                                Text(
                                    buildString {
                                        append(apps.joinToString(" · ") { shortAppName(it) })
                                        if (merged) {
                                            if (isNotEmpty()) append("　")
                                            append(L.t("已合併 ${rawNamesForThis.size} 個帳號 ›", "Merged ${rawNamesForThis.size} accounts ›"))
                                        }
                                    },
                                    fontSize = T.Micro, color = if (merged) AppColors.ActiveBlue else AppColors.TextTertiary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    // 合併過的：點這行直接看綁了哪些帳號、可以拆
                                    modifier = Modifier.padding(top = 2.dp)
                                        .then(if (merged) Modifier.clickable { accountsTarget = unifiedName } else Modifier)
                                )
                            }
                        }
                        if (selectionMode) {
                            Text(ContactCategory.displayLabel(currentCategory), color = currentCategory.color, fontWeight = FontWeight.Bold,
                                fontSize = T.Micro, maxLines = 1, softWrap = false,
                                modifier = Modifier.tagChip(currentCategory, 6.dp)
                                    .padding(horizontal = 8.dp, vertical = 4.dp))
                        } else {
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .tagChip(currentCategory, 6.dp)
                                    .clickable { quickTagTarget = unifiedName }
                                    .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ContactCategory.displayLabel(currentCategory), color = currentCategory.color, fontWeight = FontWeight.Bold,
                                    fontSize = T.Micro, maxLines = 1, softWrap = false)
                                Icon(Icons.Rounded.ArrowDropDown, contentDescription = L.t("更換標籤", "Change tag"),
                                    tint = currentCategory.color, modifier = Modifier.size(14.dp))
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("›", fontSize = 17.sp, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        ListScrollbar(listState)
        ScrollTopButton(listState)

        // 多選模式的底部操作列
        if (selectionMode) {
            Surface(
                color = AppColors.Surface,
                shadowElevation = 12.dp,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (selected.isEmpty()) L.t("點卡片選取", "Tap a card to select") else L.t("已選 ${selected.size} 位", "${selected.size} selected"),
                            fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        // ⚠️ 以前是一行 12sp 的藍字，跟旁邊的說明文字看起來一樣，使用者根本沒發現那是按鈕。
                        //    做成有框、有圖示的按鈕。
                        val allOn = selected.size == filteredContacts.size && filteredContacts.isNotEmpty()
                        Row(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .background(if (allOn) AppColors.ActiveBlue else AppColors.Surface)
                                .border(1.dp, if (allOn) AppColors.ActiveBlue else AppColors.BorderStrong, RoundedCornerShape(8.dp))
                                .clickable {
                                    if (allOn) selected.clear()
                                    else { selected.clear(); selected.addAll(filteredContacts) }
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Check, contentDescription = null,
                                tint = if (allOn) AppColors.OnAccent else AppColors.TextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (allOn) L.t("取消全選", "Deselect all") else L.t("全選 ${filteredContacts.size}", "Select all ${filteredContacts.size}"),
                                fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                                color = if (allOn) AppColors.OnAccent else AppColors.TextPrimary
                            )
                        }
                        /**
                         * 離開勾選模式。
                         *
                         * ⚠️ 這一頁的多選是長按進來的，以前只有返回鍵能出去，
                         *    勾選框就一直掛在每張卡片左邊，會被當成壞掉。
                         *    排行頁的操作列本來就有「完成」，這裡缺一顆。
                         * ⚠️ 用 ✕ 不要用打勾圖示：旁邊的「全選」已經是打勾了，
                         *    兩顆都打勾會分不出哪顆是離開。
                         */
                        Row(
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .border(1.dp, AppColors.BorderStrong, RoundedCornerShape(8.dp))
                                .clickable { exitSelection() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Close, contentDescription = null,
                                tint = AppColors.TextSecondary, modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(L.t("完成", "Done"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            Button(
                                onClick = { showBatchCat = true },
                                enabled = selected.isNotEmpty(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text(L.t("設定標籤", "Set tag"), fontSize = 13.sp, maxLines = 1, softWrap = false) }
                            DropdownMenu(expanded = showBatchCat, onDismissRequest = { showBatchCat = false }, modifier = Modifier.background(AppColors.Surface)) {
                                availableCats.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(ContactCategory.displayLabel(category), color = category.color, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            viewModel.setCategories(selected.toList(), category.id)
                                            showBatchCat = false
                                            exitSelection()
                                        }
                                    )
                                }
                                HorizontalDivider(color = AppColors.BorderLight)
                                DropdownMenuItem(
                                    text = { Text(L.t("+ 新增自訂分類", "+ New custom tag"), color = AppColors.ActiveBlue, fontWeight = FontWeight.Bold) },
                                    onClick = { showBatchCat = false; setPendingAssignName(null); setShowAddCategoryDialog(true) }
                                )
                            }
                        }
                        // ⚠️ 合併要兩個人以上才有意義，只勾一個時停用，
                        //    不要讓使用者按了才發現沒事發生。
                        OutlinedButton(
                            onClick = { pendingMerge = selected.toList() },
                            enabled = selected.size > 1,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) { Text(L.t("合併", "Merge"), fontSize = 13.sp, color = AppColors.TextPrimary, maxLines = 1, softWrap = false) }
                        Button(
                            onClick = { pendingDelete = selected.toSet() },
                            enabled = selected.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.WorkText),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) { Text(L.t("刪除", "Delete"), fontSize = 13.sp, maxLines = 1, softWrap = false) }
                    }
                }
            }
        }
    }

    pendingMerge?.let { names ->
        BatchMergeDialog(
            names = names,
            onPick = { keep ->
                viewModel.mergeContacts(names, keep)
                Toast.makeText(context, L.t("已把 ${names.size - 1} 個帳號併進「$keep」", "${names.size - 1} accounts merged into \"$keep\""), Toast.LENGTH_LONG).show()
                pendingMerge = null
                exitSelection()
            },
            onDismiss = { pendingMerge = null }
        )
    }

    pendingDelete?.let { targets ->
        // ⚠️ 刪除本身擋不住對方再傳訊息 —— 紀錄會被重新建立，使用者以為沒刪掉。
        //    所以「永不記錄」要在刪除的當下就能勾，不要等它復活了才在提醒卡上補救。
        //    預設不勾：多數刪除是整理資料，不是要封鎖一個人。
        var alsoBlock by remember(targets) { mutableStateOf(false) }
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { pendingDelete = null },
            title = { Text(L.t("刪除 ${targets.size} 位聯絡人？", "Delete ${targets.size} contacts?"), fontWeight = FontWeight.Bold, fontSize = T.Title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            text = {
                Column {
                    Text(L.t("將一併刪除這些聯絡人的所有互動紀錄、標籤與合併設定。", "This also deletes all their records, tags and merge settings."),
                        fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 18.sp)
                    Text(L.t("紀錄會先進「最近刪除」保留 7 天，期間可以還原。", "Records go to \"Recently deleted\" for 7 days and can be restored."),
                        fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 2.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 160.dp)) {
                        items(targets.toList().take(50), key = { it }) {
                            Text("• $it", fontSize = T.Label, color = AppColors.TextPrimary, maxLines = 1,
                                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 1.dp))
                        }
                        if (targets.size > 50) {
                            item { Text(L.t("＋其他 ${targets.size - 50} 位", "＋${targets.size - 50} more"), fontSize = T.Micro, color = AppColors.TextTertiary) }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.SurfaceAlt)
                            .clickable { alsoBlock = !alsoBlock }
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = alsoBlock, onCheckedChange = { alsoBlock = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(L.t("同時加入永不記錄名單", "Also add to the never-record list"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary)
                            Text(L.t("之後對方再傳訊息也不會被記下來，可在設定裡解除", "Future messages from them won't be recorded; you can undo this in Settings"),
                                fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val removed = viewModel.deleteContacts(targets)
                    if (alsoBlock) targets.forEach { viewModel.blockName(it) }
                    Toast.makeText(
                        context,
                        L.t("已刪除 ${targets.size} 位（$removed 筆紀錄）", "${targets.size} deleted ($removed records)") + if (alsoBlock) L.t("並加入永不記錄", "and add to the never-record list") else "",
                        Toast.LENGTH_SHORT
                    ).show()
                    pendingDelete = null
                    exitSelection()
                }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.WorkText)) { Text(L.t("確認刪除", "Confirm delete"), maxLines = 1) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    }

    accountsTarget?.let { t ->
        // cb.rawByUnified 是背景算的，剛合併完還沒更新；補上 aliases 才看得到剛綁進來的帳號
        val raws = ((cb.rawByUnified[t] ?: emptyList()) + aliases.filterValues { it == t }.keys + t).distinct()
        ContactAccountsDialog(
            unifiedName = t,
            rawNames = raws,
            onUseName = { raw ->
                viewModel.renameContact(t, raw)
                Toast.makeText(context, L.t("顯示名稱改成「$raw」", "Display name changed to \"$raw\""), Toast.LENGTH_SHORT).show()
                accountsTarget = raw
            },
            onCustomName = { renameTarget = t; accountsTarget = null },
            onUnmerge = { raw ->
                viewModel.unmergeAccount(raw)
                Toast.makeText(context, L.t("已取消綁定「$raw」，它變回獨立的聯絡人", "\"$raw\" unlinked — it's a separate contact again"), Toast.LENGTH_SHORT).show()
            },
            onAddMerge = { mergeSource = t; accountsTarget = null },
            onDismiss = { accountsTarget = null }
        )
    }

    mergeSource?.let { source ->
        MergeTargetDialog(
            source = source,
            candidates = unifiedNamesList.filter { it != source && (aliases[it] ?: it) != source },
            // ⚠️ 方向是「把勾選的帳號併進 source」，所以 source 的名字會留下來 ——
            //    這才符合按鈕寫的「綁定其他帳號到這個人」。
            //    合併完留在「帳號與名稱」，讓使用者當場確認綁了哪些。
            onPick = { targets ->
                targets.forEach { viewModel.mergeContact(it, source) }
                mergeSource = null
                accountsTarget = source
            },
            onDismiss = { mergeSource = null }
        )
    }

    if (showCategoryManager) {
        CategoryManagerDialog(viewModel, availableCats) { showCategoryManager = false }
    }

    quickTagTarget?.let { target ->
        QuickTagDialog(
            name = target,
            categories = availableCats,
            currentId = categoriesMap[target] ?: ContactCategory.OTHER.id,
            onPick = { catId -> viewModel.setCategory(target, catId); quickTagTarget = null },
            onDismiss = { quickTagTarget = null },
            onAddNew = {
                setPendingAssignName(target)
                quickTagTarget = null
                setShowAddCategoryDialog(true)
            }
        )
    }

    pendingBlockMany?.let { names ->
        // 名字裡的數字是通配，所以要先算出「只差數字」的那些並攤在框上
        val sameKindMany = remember(names) { viewModel.sameKindNames(names) }
        ConfirmDialog(
            title = L.t("刪除並封鎖 ${names.size} 位", "Delete and block ${names.size}"),
            message = L.t("會刪除這些對象目前的新紀錄，並把名字加入永不記錄名單 —— ", "This deletes their current records and adds the names to the never-record list — ") +
                L.t("之後對方再傳訊息也不會被記下來。\n\n刪掉的紀錄會進「最近刪除」保留 7 天；", "Future messages from them won't be recorded either.\n\nDeleted records sit in Recently deleted for 7 days; ") +
                L.t("封鎖可在「設定 → 永不記錄名單」解除。", "You can unblock them under Settings → Exceptions.") +
                if (sameKindMany.isEmpty()) "" else L.t(
                    "\n\n名字裡的數字每次都不一樣，所以數字以外完全相同的還有 ${sameKindMany.size} 個，也一起刪：",
                    "\n\nDigits in these names change every time, so ${sameKindMany.size} more with the same shape will be deleted too:"),
            details = names + sameKindMany,
            confirmLabel = L.t("刪除並封鎖", "Delete and block"),
            onConfirm = {
                viewModel.deleteContacts((names + sameKindMany).toSet())
                names.forEach { viewModel.blockName(it) }
                resurrected = viewModel.resurrectedNames()
                Toast.makeText(context, L.t("已刪除並封鎖 ${names.size} 位", "${names.size} deleted and blocked"), Toast.LENGTH_SHORT).show()
                pendingBlockMany = null
            },
            onDismiss = { pendingBlockMany = null }
        )
    }

    pendingBlock?.let { (name, count) ->
        val sameKind = remember(name) { viewModel.sameKindNames(listOf(name)) }
        ConfirmDialog(
            title = L.t("刪除並封鎖", "Delete and block"),
            message = L.t("會刪除「$name」目前的 $count 筆新紀錄，並把這個名字加入永不記錄名單 —— ", "This deletes the $count current records for \"$name\" and adds the name to the never-record list — ") +
                L.t("之後對方再傳訊息也不會被記下來。\n\n刪掉的紀錄會進「最近刪除」保留 7 天；", "Future messages from them won't be recorded either.\n\nDeleted records sit in Recently deleted for 7 days; ") +
                L.t("封鎖可在「設定 → 永不記錄名單」解除。", "You can unblock them under Settings → Exceptions.") +
                if (sameKind.isEmpty()) "" else L.t(
                    "\n\n名字裡的數字每次都不一樣，所以數字以外完全相同的還有 ${sameKind.size} 個，也一起刪：",
                    "\n\nDigits in this name change every time, so ${sameKind.size} more with the same shape will be deleted too:"),
            details = sameKind,
            confirmLabel = L.t("刪除並封鎖", "Delete and block"),
            onConfirm = {
                viewModel.deleteContacts(setOf(name) + sameKind)
                viewModel.blockName(name)
                resurrected = viewModel.resurrectedNames()
                Toast.makeText(context, L.t("已刪除並封鎖「$name」", "\"$name\" deleted and blocked"), Toast.LENGTH_SHORT).show()
                pendingBlock = null
            },
            onDismiss = { pendingBlock = null }
        )
    }

    if (showJunkReview) {
        JunkReviewDialog(
            names = junkContacts,
            records = records,
            aliases = aliases,
            onApply = { list ->
                viewModel.setCategories(list, ContactCategory.SYSTEM.id)
                Toast.makeText(context, L.t("已標記 ${list.size} 個，統計不再算入", "${list.size} marked — excluded from stats"), Toast.LENGTH_SHORT).show()
                showJunkReview = false
            },
            onDelete = { list ->
                pendingDelete = list.toSet()
                showJunkReview = false
            },
            onKeep = { list ->
                viewModel.ignoreJunk(list)
                Toast.makeText(context, L.t("已保留 ${list.size} 個，不再列入提醒", "${list.size} kept — they won't be flagged again"), Toast.LENGTH_SHORT).show()
                showJunkReview = false
            },
            onDismiss = { showJunkReview = false }
        )
    }

    longPressTarget?.let { target ->
        val isGrp = remember(target) { viewModel.isGroupName(target) }
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { longPressTarget = null },
            title = {
                Text(target, fontWeight = FontWeight.Bold, fontSize = T.Title,
                    color = AppColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            },
            text = {
                Column {
                    listOf(
                        // 改名、合併、看綁了哪些、取消綁定 —— 全部在「帳號與名稱」裡
                        L.t("\ud83d\udc65 帳號與名稱（改名、合併、取消綁定）", "\ud83d\udc65 Accounts & names (rename, merge, unlink)") to "accounts",
                        L.t("\ud83c\udff7\ufe0f 設定標籤", "\ud83c\udff7\ufe0f Set a tag") to "tag",
                        // 自動判斷難免出錯（LINE 群組常被當成個人），一定要能手動改
                        (if (isGrp) L.t("\ud83d\udc64 改成個人（不是群組）", "\ud83d\udc64 Change to a person (not a group)") else L.t("\ud83d\udcac 改成群組聊天室", "\ud83d\udcac Change to group chat")) to "group",
                        L.t("\ud83d\uddd1\ufe0f 刪除這位聯絡人與其紀錄", "\ud83d\uddd1\ufe0f Delete this contact and their records") to "delete"
                    ).forEach { (label, action) ->
                        Text(
                            label,
                            fontSize = T.Body,
                            color = if (action == "delete") AppColors.WorkText else AppColors.TextPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    when (action) {
                                        "rename" -> renameTarget = target
                                        "merge" -> mergeSource = target
                                        "accounts" -> accountsTarget = target
                                        // ⚠️ 以前接到 pendingAssignName，但那個狀態只是
                                        //    「新增自訂分類」時用來記住要套用給誰，
                                        //    本身不會開任何對話框 —— 所以按了完全沒反應。
                                        "tag" -> quickTagTarget = target
                                        "group" -> {
                                            viewModel.setGroupOverride(target, !isGrp)
                                            Toast.makeText(context,
                                                if (isGrp) L.t("「$target」已改成個人", "\"$target\" is now a 1-on-1 chat") else L.t("「$target」已改成群組", "\"$target\" is now a group chat"),
                                                Toast.LENGTH_SHORT).show()
                                        }
                                        "delete" -> pendingDelete = setOf(target)
                                    }
                                    longPressTarget = null
                                }
                                .padding(vertical = 12.dp, horizontal = 6.dp)
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { longPressTarget = null }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    }

    renameTarget?.let { target ->
        var newName by remember(target) { mutableStateOf(target) }
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { renameTarget = null },
            title = { Text(L.t("修改顯示名稱", "Edit display name"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary) },
            text = {
                Column {
                    Text(
                        L.t("只改這個 App 裡的顯示名稱，不會動到 LINE / IG 上的名稱。\n", "This only changes the display name inside this app — never the name on LINE or Instagram.\n") +
                            L.t("原本的所有紀錄會一起掛到新名稱底下。", "All existing records move under the new name."),
                        fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nn = newName.trim()
                        if (nn.isNotEmpty() && nn != target) viewModel.renameContact(target, nn)
                        renameTarget = null
                    },
                    enabled = newName.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)
                ) { Text(L.t("儲存", "Save")) }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    }

    if (showAutoMerge) {
        AutoMergeDialog(
            groups = similarGroups,
            counts = interactionCounts,
            onConfirm = { picks ->
                picks.forEach { (target, others) -> others.forEach { viewModel.mergeContact(it, target) } }
                showAutoMerge = false
            },
            onDismiss = { showAutoMerge = false }
        )
    }

    if (showAddCategoryDialog) {
        AlertDialog(
            containerColor = AppColors.Surface, onDismissRequest = { setShowAddCategoryDialog(false); setNewCategoryName("") },
            title = { Text(L.t("建立專屬分類標籤", "Create your own tags"), fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column {
                    Text(L.t("請輸入新分類名稱：", "Name the new tag:"), fontSize = 12.sp, color = AppColors.TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(value = newCategoryName, onValueChange = { setNewCategoryName(it) }, singleLine = true, placeholder = { Text(L.t("例: 健身房...", "e.g. Gym..."), fontSize = 14.sp) }, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.BrandPrimary, unfocusedBorderColor = AppColors.BorderLight), shape = RoundedCornerShape(12.dp))
                }
            },
            confirmButton = { Button(onClick = { if (newCategoryName.isNotBlank()) { viewModel.addNewCategory(newCategoryName.trim(), pendingAssignName); setShowAddCategoryDialog(false); setNewCategoryName("") } }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) { Text(L.t("建立並套用", "Create and apply")) } },
            dismissButton = { TextButton(onClick = { setShowAddCategoryDialog(false); setNewCategoryName("") }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    }
}

/**
 * 帳號與名稱：一個人底下綁了哪些帳號、要叫什麼名字、綁錯了怎麼拆。
 *
 * ⚠️ 以前這三件事分散在長按選單的兩個項目裡，而且：
 *    · 看不到「到底合併了哪幾個帳號」（卡片上只寫「已合併 5 個帳號」）
 *    · 綁錯了沒有任何方法拆回來
 *    · 合併後顯示名稱固定是主帳號，不能挑
 *    全部收進這一個地方。
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactAccountsDialog(
    unifiedName: String,
    rawNames: List<String>,
    onUseName: (String) -> Unit,
    onCustomName: () -> Unit,
    onUnmerge: (String) -> Unit,
    onAddMerge: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("帳號與名稱", "Accounts & names"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = AppColors.TextPrimary)
                Text(unifiedName, fontSize = T.Label, color = AppColors.TextSecondary,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column {
                Text(L.t("顯示名稱", "Display name"), fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextSecondary)
                var nameExpanded by remember { mutableStateOf(false) }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(unifiedName, fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                        maxLines = if (nameExpanded) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp))
                            .combinedClickable(onClick = { nameExpanded = !nameExpanded }, onLongClick = { nameExpanded = !nameExpanded }))
                    // ⚠️ 以前只是一行藍字，跟旁邊的名字混在一起看不出是按鈕 —— 改成實心膠囊＋筆的圖示。
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(AppColors.BrandPrimary)
                            .clickable { onCustomName() }.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = AppColors.OnBrand, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L.t("自訂暱稱", "Custom name"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.OnBrand,
                            maxLines = 1, softWrap = false)
                    }
                }

                Text(L.t("已綁定的帳號（${rawNames.size}）", "Linked accounts (${rawNames.size})"), fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextSecondary)
                Text(L.t("名字太長被切掉時，長按名字看全名。點「用這個名字」把它設成顯示名稱；綁錯了按「取消綁定」，它會變回獨立的聯絡人，紀錄跟著它走。", "If a name is cut off, long-press it to see the whole thing. \"Use this name\" makes it the display name; \"Unlink\" turns it back into a separate contact and its records go with it."),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    items(rawNames, key = { it }) { raw ->
                        val isCurrent = raw == unifiedName
                        // ⚠️ 群組帳號常常開頭都一樣（「(lavender_0806) …」），截斷後八個看起來一模一樣，
                        //    長按（或點一下）名字就展開全名，再按一次收回。
                        var expanded by remember(raw) { mutableStateOf(false) }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(raw, fontSize = T.Body, color = AppColors.TextPrimary,
                                maxLines = if (expanded) Int.MAX_VALUE else 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 6.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .combinedClickable(onClick = { expanded = !expanded }, onLongClick = { expanded = !expanded }))
                            if (isCurrent) {
                                Text(L.t("目前顯示", "Showing"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.TextTertiary,
                                    maxLines = 1, softWrap = false)
                            } else {
                                Text(L.t("用這個名字", "Use this name"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                                    maxLines = 1, softWrap = false,
                                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { onUseName(raw) }
                                        .padding(horizontal = 6.dp, vertical = 5.dp))
                                if (rawNames.size > 1) {
                                    Text(L.t("取消綁定", "Unlink"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.WorkText,
                                        maxLines = 1, softWrap = false,
                                        modifier = Modifier.clip(RoundedCornerShape(6.dp)).clickable { onUnmerge(raw) }
                                            .padding(horizontal = 6.dp, vertical = 5.dp))
                                }
                            }
                        }
                        HorizontalDivider(color = AppColors.BorderLight.copy(alpha = 0.6f))
                    }
                }
                Text(L.t("＋ 綁定其他帳號到這個人", "＋ Link another account to this person"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                    modifier = Modifier.padding(top = 10.dp).clip(RoundedCornerShape(8.dp))
                        .clickable { onAddMerge() }.padding(vertical = 6.dp, horizontal = 2.dp))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("完成", "Done"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 更新紀錄。
 * ⚠️ 目前這一版標出來，使用者才知道自己停在哪裡 ——
 *    不然一長串版本號看起來都一樣。
 */
@Composable
fun ReleaseNotesDialog(onDismiss: () -> Unit) {
    val current = BuildConfig.VERSION_NAME
    val context = LocalContext.current
    val storeCode by DataRepository.storeVersionCode.collectAsState()
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("版本與更新", "Version & updates"), fontWeight = FontWeight.Black, fontSize = 17.sp, color = AppColors.TextPrimary)
                Text(L.t("目前是 v$APP_VERSION", "You're on v$APP_VERSION"), fontSize = 12.sp, color = AppColors.TextSecondary)
                /**
                 * ⚠️ 這兩個動作本來各是設定頁的一列。
                 *    它們跟版本號講的是同一件事，收進來少兩列。
                 */
                if (storeCode > 0) {
                    Text(L.t("商店上已經有新版 ($storeCode)", "A newer build ($storeCode) is live on the Play Store"),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.BrandPrimary,
                        modifier = Modifier.padding(top = 2.dp))
                }
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UpdateCheckAction()
                    Text(L.t("複製裝置資訊", "Copy device info"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                        color = AppColors.ActiveBlue, maxLines = 1, softWrap = false,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp))
                            .border(1.dp, AppColors.ActiveBlue, RoundedCornerShape(8.dp))
                            .clickable {
                                // 回報問題時最常漏掉的就是版本、機型、Android 版本
                                val info = "RelateStats v$APP_VERSION\n" +
                                    Build.MANUFACTURER + " " + Build.MODEL + "\n" +
                                    "Android " + Build.VERSION.RELEASE + L.t("（SDK ", " (SDK ") + Build.VERSION.SDK_INT + L.t("）", ")")
                                (context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager)
                                    ?.setPrimaryClip(android.content.ClipData.newPlainText(L.t("RelateStats 版本", "RelateStats version"), info))
                                Toast.makeText(context, L.t("已複製版本與裝置資訊", "Version and device info copied"), Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                items(releaseNotes, key = { it.first }) { (version, lines) ->
                    val isCurrent = version == current
                    Row(modifier = Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("v$version", fontSize = T.Body, fontWeight = FontWeight.Black,
                            color = if (isCurrent) AppColors.ActiveBlue else AppColors.TextPrimary,
                            maxLines = 1, softWrap = false)
                        if (isCurrent) {
                            Text(L.t("使用中", "In use"), fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                color = AppColors.ActiveBlue, maxLines = 1, softWrap = false,
                                modifier = Modifier.padding(start = 6.dp)
                                    .background(AppColors.ActiveBlue.copy(alpha = 0.10f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                    lines.forEach { line ->
                        Row(modifier = Modifier.padding(top = 4.dp)) {
                            Text("·", fontSize = T.Body, color = AppColors.TextTertiary,
                                modifier = Modifier.padding(end = 6.dp))
                            Text(line, fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 18.sp)
                        }
                    }
                    HorizontalDivider(color = AppColors.BorderLight, modifier = Modifier.padding(top = 10.dp))
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.ActiveBlue) } }
    )
}

/**
 * 批次合併：從勾選的聯絡人裡挑一個名字留下來，其餘全部併進去。
 *
 * ⚠️ 一定要讓使用者自己挑留哪個名字。自動挑（例如互動最多的那個）
 *    看起來聰明，但挑錯就是幾十個人掛在一個莫名其妙的名字底下。
 * ⚠️ 併進去的是「帳號」不是「刪除」—— 紀錄跟著走，
 *    在「帳號與名稱」可以逐一取消綁定。這句要寫在畫面上，
 *    不然使用者不敢按。
 */
@Composable
fun BatchMergeDialog(names: List<String>, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    var keep by remember { mutableStateOf(names.firstOrNull() ?: "") }
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("合併 ${names.size} 位聯絡人", "Merge ${names.size} contacts"), fontWeight = FontWeight.Black, fontSize = 17.sp, color = AppColors.TextPrimary)
                Text(L.t("挑一個名字留下來，其餘併進去", "Pick the name to keep; the rest merge into it"), fontSize = 12.sp, color = AppColors.TextSecondary)
            }
        },
        text = {
            Column {
                Text(
                    L.t("合併不是刪除：其他名字會變成這個人底下的帳號，紀錄跟著走。", "Merging is not deleting: the other names become accounts under this person, and their records follow. ") +
                        L.t("綁錯了到「帳號與名稱」可以逐一取消綁定，設定頁也有「復原」。", "Linked the wrong one? Unlink them one by one in Accounts & names, or use Undo in Settings."),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 16.sp,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(names, key = { it }) { name ->
                        val on = name == keep
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { keep = name }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = on, onClick = { keep = name })
                            Text(
                                name, fontSize = 14.sp,
                                fontWeight = if (on) FontWeight.Black else FontWeight.Medium,
                                color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = AppColors.BorderLight)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPick(keep) }, enabled = keep.isNotBlank() && names.size > 1,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)
            ) { Text(L.t("全部併進「", "Merge all into \"") + keep.take(8) + L.t("」", "\""), maxLines = 1, softWrap = false) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 綁定帳號：可搜尋、可複選。
 *
 * ⚠️ 方向是「把勾選的帳號併進 target」，不是反過來。
 *    以前是單選而且方向相反（把 target 併進你挑的那個），
 *    所以按了「綁定其他帳號到這個人」之後，顯示名稱會變成對方的名字。
 * ⚠️ 一次只能綁一個是這個畫面最大的痛點：同一個人常常有五、六個帳號
 *    （LINE、IG、Messenger…），一次一個要重複開五次對話框。
 */
@Composable
fun MergeTargetDialog(source: String, candidates: List<String>, onPick: (List<String>) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val picked = remember { mutableStateListOf<String>() }
    val filtered = remember(query, candidates) {
        if (query.isBlank()) candidates else candidates.filter { it.contains(query, ignoreCase = true) }
    }
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("綁定帳號到「$source」", "Link accounts to \"$source\""), fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(L.t("勾選要併進來的帳號，可以搜尋後全選", "Tick the accounts to merge in; search then select all"), fontSize = 12.sp, color = AppColors.TextSecondary)
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    placeholder = { Text(L.t("搜尋名字...", "Search names..."), fontSize = 13.sp) },
                    textStyle = TextStyle(fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.BrandPrimary, unfocusedBorderColor = AppColors.BorderLight)
                )
                Spacer(modifier = Modifier.height(8.dp))
                /**
                 * 全選。
                 *
                 * ⚠️ 範圍是**搜尋後**的清單，不是全部候選人。
                 *    同一個人的帳號通常名字相近（「小明」「小明 IG」「Ming」），
                 *    使用者的實際動作是「搜尋 → 全選 → 綁定」，
                 *    這時候全選幾百個無關的人反而是災難。
                 *    所以按鈕上直接寫數字，讓使用者看得到自己要選幾個。
                 * ⚠️ allOn 用「filtered 全都在 picked 裡」判定，不能用
                 *    size 相等 —— 搜尋過再清掉關鍵字時 picked 會比 filtered 多。
                 */
                val allOn = filtered.isNotEmpty() && filtered.all { it in picked }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        if (picked.isEmpty()) L.t("點名字勾選", "Tap a name to tick it") else L.t("已選 ${picked.size} 個", "${picked.size} selected"),
                        fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                        maxLines = 1, softWrap = false
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(8.dp))
                            .background(if (allOn) AppColors.ActiveBlue else AppColors.Surface)
                            .border(1.dp, if (allOn) AppColors.ActiveBlue else AppColors.BorderStrong, RoundedCornerShape(8.dp))
                            .clickable {
                                if (allOn) picked.removeAll(filtered)
                                else filtered.forEach { if (it !in picked) picked.add(it) }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Check, contentDescription = null,
                            tint = if (allOn) AppColors.OnAccent else AppColors.TextPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (allOn) L.t("取消全選", "Deselect all") else L.t("全選 ${filtered.size}", "Select all ${filtered.size}"),
                            fontSize = T.Label, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                            color = if (allOn) AppColors.OnAccent else AppColors.TextPrimary
                        )
                    }
                }
                if (filtered.isEmpty()) {
                    Text(L.t("找不到符合的名字", "No matching name"), fontSize = 13.sp, color = AppColors.TextSecondary, modifier = Modifier.padding(12.dp))
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(filtered, key = { it }) { name ->
                            val on = name in picked
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clickable { if (on) picked.remove(name) else picked.add(name) }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = on, onCheckedChange = { if (on) picked.remove(name) else picked.add(name) })
                                Text(name, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = AppColors.TextPrimary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = AppColors.BorderLight)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPick(picked.toList()) }, enabled = picked.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)
            ) { Text(if (picked.isEmpty()) L.t("綁定", "Link") else L.t("綁定 ${picked.size} 個", "Link ${picked.size}"), maxLines = 1, softWrap = false) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/** 自動合併相似帳號：列出建議群組讓使用者勾選確認 */
@Composable
fun AutoMergeDialog(
    groups: List<List<String>>,
    counts: Map<String, Int>,
    onConfirm: (List<Pair<String, List<String>>>) -> Unit,
    onDismiss: () -> Unit
) {
    val selected = remember { mutableStateMapOf<Int, Boolean>() }
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("自動合併相似帳號", "Auto-merge similar accounts"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(L.t("忽略 emoji、空白與標點後判定為同一人", "Matched after ignoring emoji, spaces and punctuation"), fontSize = 12.sp, color = AppColors.TextSecondary)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(groups) { idx, group ->
                    val target = group.maxByOrNull { counts[it] ?: 0 } ?: group.first()
                    val on = selected[idx] ?: true
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(if (on) AppColors.ActiveBlue.copy(alpha = 0.06f) else AppColors.Background, RoundedCornerShape(8.dp))
                            .clickable { selected[idx] = !on }.padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // 不要用 size() 壓縮 Checkbox：會讓觸控目標小於系統最小值，很難點中。
                        // 整列已經可以按，這裡只當狀態指示。
                        Checkbox(checked = on, onCheckedChange = { selected[idx] = it })
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("→ $target", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            group.filter { it != target }.forEach {
                                Text(it, fontSize = 11.sp, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val picks = groups.mapIndexedNotNull { idx, group ->
                    if (selected[idx] ?: true) {
                        val target = group.maxByOrNull { counts[it] ?: 0 } ?: group.first()
                        target to group.filter { it != target }
                    } else null
                }
                onConfirm(picks)
            }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) { Text(L.t("合併", "Merge")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 停留時間偵測診斷。
 * 顯示無障礙服務對每個畫面的判定結果，用來釐清某個 App 抓不到時長的原因：
 * 是服務沒開、抓不到標題、還是標題被判定為非聊天室。
 */
@Composable
fun DetectionDiagnosticsDialog(viewModel: RelateViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val log by viewModel.debugLog.collectAsState()
    val beat by viewModel.lastServiceBeat.collectAsState()
    val accOn = remember { isAccessibilityServiceEnabled(context, ChatTrackerService::class.java) }
    val crash = remember { viewModel.readLastCrash() }
    val beatFmt = remember { SimpleDateFormat("MM/dd HH:mm:ss", Locale.US) }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("停留時間偵測診斷", "Chat-time detection log"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(
                    if (accOn) L.t("無障礙服務執行中", "Accessibility service running") else L.t("無障礙服務已關閉，不會有任何紀錄", "The accessibility service is off — nothing is being recorded"),
                    fontSize = T.Label, color = if (accOn) AppColors.Positive else AppColors.WorkText, fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column {
                if (crash != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(AppColors.WorkBg, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(L.t("上次閃退紀錄", "Last crash log"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.WorkText)
                            Text(L.t("清除", "Erase"), fontSize = T.Label, color = AppColors.WorkText, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { viewModel.clearLastCrash() }.padding(4.dp))
                        }
                        Text(crash.lineSequence().take(8).joinToString("\n"),
                            fontSize = T.Micro, color = AppColors.WorkText.copy(alpha = 0.9f), lineHeight = 14.sp)
                        Text(L.t("按下方「複製紀錄」會一併複製完整堆疊", "\"Copy log\" below also copies the full stack trace"),
                            fontSize = T.Micro, color = AppColors.WorkText.copy(alpha = 0.7f), modifier = Modifier.padding(top = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    L.t("服務最後回報：", "Service last reported: ") + (if (beat > 0) beatFmt.format(Date(beat)) else L.t("本次啟動後尚未回報", "Nothing reported since launch")),
                    fontSize = T.Label, fontWeight = FontWeight.Bold,
                    color = if (beat > 0) AppColors.Positive else AppColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                // ⚠️ 這一頁最常見的問題是「我不知道它要幹嘛」。
                //    先寫清楚它回答的是哪個問題，再給操作步驟。
                Text(
                    L.t("這一頁只回答一件事：停留時間為什麼沒有累積。", "This page answers one question: why is time in chat not adding up."),
                    fontSize = T.Label, fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary, lineHeight = 18.sp
                )
                Text(
                    L.t("停留時間靠無障礙服務判斷「你正開著哪個聊天室」，中間有三個可能卡住的環節：", "Time in chat relies on the accessibility service knowing which chat is open, and there are three places it can get stuck: ") +
                    L.t("服務沒開、抓不到聊天室標題、或標題被判定成不是聊天室。", "The service is off, the chat title can't be read, or the title was judged not to be a chat. ") +
                    L.t("下方紀錄會逐筆寫出每個畫面的判定結果，看得出卡在哪一步。", "The log below records the verdict for each screen, so you can see where it stops."),
                    fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    L.t("測法：開著這個 App，切到 LINE / Instagram 打開一個聊天室停留幾秒，再回來看下方紀錄。", "To test: leave this app open, switch to LINE or Instagram, sit in a chat for a few seconds, then come back and read the log below. ") +
                    L.t("看不懂也沒關係 —— 按「複製紀錄」整包貼給開發者即可。", "It doesn't matter if it means nothing to you — tap Copy log and send the lot to the developer."),
                    fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (log.isEmpty()) {
                    Text(L.t("尚無偵測紀錄", "No detection log yet"), fontSize = T.Label, color = AppColors.TextTertiary, modifier = Modifier.padding(vertical = 12.dp))
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(log.reversed()) { line ->
                            Text(
                                // 畫面上是使用者自己的資料，顯示真名；複製出去才換代號
                                DataRepository.dbgStrip(line), fontSize = T.Micro, color = AppColors.TextPrimary, lineHeight = 15.sp,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val text = buildString {
                        viewModel.readLastCrash()?.let { append("=== 上次閃退 ===\n").append(it).append("\n\n") }
                        append("=== 偵測紀錄 ===\n")
                        append(viewModel.debugLog.value.joinToString("\n"))
                        // ⚠️ 整包換代號再出去 —— 偵測紀錄裡的聊天室名字不能跟著貼給開發者。
                        //    dbgMask 只動被標記包住的名字，堆疊與技術欄位不受影響。
                    }.let { DataRepository.dbgMask(it) }
                    runCatching {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText(L.t("RelateStats 診斷", "RelateStats diagnostics"), text))
                        Toast.makeText(context, L.t("已複製 ${viewModel.debugLog.value.size} 行", "${viewModel.debugLog.value.size} lines copied"), Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)
            ) { Text(L.t("複製紀錄", "Copy log"), maxLines = 1, softWrap = false) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { viewModel.clearDetectLog() }) { Text(L.t("清空", "Clear"), color = AppColors.TextSecondary) }
                TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) }
            }
        }
    )
}

/** 逐筆檢視與勾選刪除互動紀錄 */
@Composable
fun RecordManagerDialog(viewModel: RelateViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val records by viewModel.interactions.collectAsState()
    val aliases by viewModel.aliases.collectAsState()
    var query by remember { mutableStateOf("") }
    val selected = remember { mutableStateListOf<String>() }
    val fmt = remember { SimpleDateFormat("MM/dd HH:mm", Locale.US) }
    // ⚠️ 沒有這個的話「刪除選取」是按下去立刻生效的 ——
    //    全 App 只剩這一個破壞性動作沒有二次確認。
    var confirmDelete by remember { mutableStateOf(false) }

    // 資料量可能上萬筆，只呈現最新的 400 筆並提供搜尋
    // 反轉 + 過濾上萬筆也不能在主執行緒做，打字搜尋時每按一鍵就卡一次
    val shown by produceState(emptyList<InteractionRecord>(), records, query, aliases) {
        delay(200)
        value = withContext(Dispatchers.Default) {
        val base = records.asReversed()
        val filtered = if (query.isBlank()) base else base.filter {
            val name = aliases[it.rawSenderName] ?: it.rawSenderName
            name.contains(query, ignoreCase = true) || it.appName.contains(query, ignoreCase = true)
        }
        filtered.take(400)
        }
    }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("紀錄管理", "Manage records"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(L.t("共 ${records.size} 筆，顯示最新 ${shown.size} 筆", "${records.size} records — showing the latest ${shown.size}"), fontSize = 11.sp, color = AppColors.TextSecondary)
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    placeholder = { Text(L.t("搜尋對象或平台…", "Search people or apps…"), fontSize = 13.sp) },
                    textStyle = TextStyle(fontSize = 13.sp),
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.BrandPrimary, unfocusedBorderColor = AppColors.BorderLight)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(L.t("已選 ${selected.size} 筆", "${selected.size} selected"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                    Text(
                        if (selected.size == shown.size && shown.isNotEmpty()) L.t("取消全選", "Deselect all") else L.t("全選顯示中", "Select all shown"),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue, maxLines = 1, softWrap = false,
                        modifier = Modifier.clickable {
                            if (selected.size == shown.size) selected.clear()
                            else { selected.clear(); selected.addAll(shown.map { it.id }) }
                        }.padding(4.dp)
                    )
                }
                HorizontalDivider(color = AppColors.BorderLight)
                LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                    items(shown, key = { it.id }) { rec ->
                        val name = aliases[rec.rawSenderName] ?: rec.rawSenderName
                        val isSel = selected.contains(rec.id)
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { if (isSel) selected.remove(rec.id) else selected.add(rec.id) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = isSel, onCheckedChange = { if (isSel) selected.remove(rec.id) else selected.add(rec.id) }, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    buildString {
                                        append(appLabel(rec.appName))
                                        append(" · ")
                                        append(fmt.format(Date(rec.timestamp)))
                                        if (rec.durationSeconds > 0) append(L.t(" · 停留 ${formatDuration(rec.durationSeconds)}", " · ${formatDuration(rec.durationSeconds)}"))
                                        if (rec.wordCount > 0) append(L.t(" · ${rec.wordCount} 字", " · ${rec.wordCount} chars"))
                                        if (rec.isMissedCall) append(L.t(" · 未接來電", " · Missed call"))
                                        else if (rec.isCall) append(" · " + callDirectionLabel(rec))
                                        rec.subSender?.let { append(" · $it") }
                                    },
                                    fontSize = 10.sp, color = AppColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        HorizontalDivider(color = AppColors.BorderLight.copy(alpha = 0.5f))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { confirmDelete = true },
                enabled = selected.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.WorkText)
            ) { Text(L.t("刪除選取 (${selected.size})", "Delete selected (${selected.size})"), maxLines = 1, softWrap = false) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
    )

    if (confirmDelete) {
        // 按對象分組列出來，比列一堆時間戳看得懂
        val byName = remember(selected.size) {
            val ids = selected.toHashSet()
            records.filter { it.id in ids }
                .groupBy { aliases[it.rawSenderName] ?: it.rawSenderName }
                .map { (n, list) -> "$n　" + L.t("${list.size} 筆", "${list.size} records") }
                .sortedByDescending { it.length }
        }
        ConfirmDialog(
            title = L.t("刪除 ${selected.size} 筆紀錄？", "Delete ${selected.size} records?"),
            message = L.t("這些紀錄會從統計中移除。", "These records will be removed from the statistics.") +
                L.t("\n刪掉之後可以到「設定 → 最近刪除」復原。", "\nAfter deleting you can restore them under Settings → Recently deleted."),
            details = byName,
            confirmLabel = L.t("刪除 ${selected.size} 筆", "Delete ${selected.size}"),
            onConfirm = {
                val n = viewModel.deleteRecordsByIds(selected.toSet())
                Toast.makeText(context, L.t("已刪除 $n 筆（可在設定頁復原）", "$n deleted (undo in Settings)"), Toast.LENGTH_SHORT).show()
                selected.clear()
                confirmDelete = false
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

/** 標籤管理：改名、換色、排序、刪除 */
@Composable
fun CategoryManagerDialog(viewModel: RelateViewModel, categories: List<ContactCategory>, onDismiss: () -> Unit) {
    var editTarget by remember { mutableStateOf<ContactCategory?>(null) }
    var creating by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ContactCategory?>(null) }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("標籤管理", "Manage tags"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(L.t("可改名、換色、調整順序；刪除後成員退回未分類", "Rename, recolour, reorder; deleting a tag returns its members to Unsorted"), fontSize = 11.sp, color = AppColors.TextSecondary, lineHeight = 15.sp)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(categories, key = { _, c -> c.id }) { idx, cat ->
                    val locked = cat.id in ContactCategory.PROTECTED_IDS
                    Row(
                        modifier = Modifier.fillMaxWidth().background(AppColors.Background, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.tagChip(cat, 6.dp).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(ContactCategory.displayLabel(cat), color = cat.color, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = L.t("上移", "Up"),
                            tint = if (idx > 0) AppColors.TextPrimary else AppColors.BorderLight,
                            modifier = Modifier.size(22.dp).clickable(enabled = idx > 0) { viewModel.moveCategory(cat.id, -1) })
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = L.t("下移", "Down"),
                            tint = if (idx < categories.size - 1) AppColors.TextPrimary else AppColors.BorderLight,
                            modifier = Modifier.size(22.dp).clickable(enabled = idx < categories.size - 1) { viewModel.moveCategory(cat.id, 1) })
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Rounded.Edit, contentDescription = L.t("編輯", "Edit"), tint = AppColors.ActiveBlue,
                            modifier = Modifier.size(18.dp).clickable { editTarget = cat })
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(Icons.Rounded.Delete, contentDescription = L.t("刪除", "Delete"),
                            tint = if (locked) AppColors.BorderLight else AppColors.WorkText,
                            modifier = Modifier.size(18.dp).clickable(enabled = !locked) { pendingDelete = cat })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { creating = true }, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) {
                Text(L.t("新增標籤", "New tag"), maxLines = 1, softWrap = false)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
    )

    if (creating || editTarget != null) {
        CategoryEditDialog(
            initial = editTarget,
            onConfirm = { label, textColor, bgColor ->
                val target = editTarget
                if (target == null) viewModel.addCategory(label, textColor, bgColor)
                else viewModel.updateCategoryMeta(target.id, label, textColor, bgColor)
                creating = false; editTarget = null
            },
            onDismiss = { creating = false; editTarget = null }
        )
    }

    pendingDelete?.let { cat ->
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { pendingDelete = null },
            title = { Text(L.t("刪除標籤「${ContactCategory.displayLabel(cat)}」？", "Delete the tag \"${ContactCategory.displayLabel(cat)}\"?"), fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            text = { Text(L.t("原本使用這個標籤的聯絡人會退回「未分類」，互動紀錄不受影響。", "Contacts with this tag return to \"Unsorted\". Their records are untouched."), fontSize = 13.sp, color = AppColors.TextSecondary, lineHeight = 18.sp) },
            confirmButton = {
                Button(onClick = { viewModel.deleteCategory(cat.id); pendingDelete = null },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.WorkText)) { Text(L.t("刪除", "Delete"), maxLines = 1) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    }
}

/** 標籤的新增／編輯：名稱 + 配色 */
@Composable
fun CategoryEditDialog(initial: ContactCategory?, onConfirm: (String, Int, Int) -> Unit, onDismiss: () -> Unit) {
    // ⚠️ 不要 remember 住色票：換配色之後這裡要跟著變。
    val palette = AppColors.CategoryPalette
    var label by remember { mutableStateOf(initial?.label ?: "") }
    // 存的是「配色的第幾個顏色」而不是色值，所以換配色時標籤會一起換
    var pick by remember { mutableStateOf(initial?.colorInt?.takeIf { it in palette.indices } ?: 0) }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) L.t("新增標籤", "New tag") else L.t("編輯標籤", "Edit tag"), fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column {
                OutlinedTextField(
                    value = label, onValueChange = { label = it }, singleLine = true,
                    placeholder = { Text(L.t("例：另一半、健身房…", "e.g. Partner, Gym…"), fontSize = 13.sp) },
                    textStyle = TextStyle(fontSize = 14.sp),
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.BrandPrimary, unfocusedBorderColor = AppColors.BorderLight)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(L.t("顏色", "Colour"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                palette.chunked(4).forEachIndexed { rowIdx, row ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEachIndexed { colIdx, pair ->
                            val gi = rowIdx * 4 + colIdx
                            val on = gi == pick
                            Box(
                                modifier = Modifier.weight(1f).aspectRatio(1f)
                                    .background(pair.second, RoundedCornerShape(8.dp))
                                    .border(if (on) 2.dp else 1.dp, if (on) pair.first else AppColors.BorderLight, RoundedCornerShape(8.dp))
                                    .clickable { pick = gi },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("A", color = pair.first, fontSize = 13.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        repeat(4 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(label, pick, pick) },
                enabled = label.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)
            ) { Text(L.t("儲存", "Save"), maxLines = 1) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 刪除前的逐項確認。
 *
 * 直接「確定 → 全刪」太危險：使用者常常只是想清掉某幾個對象，
 * 卻連想留的一起沒了，而且刪完才發現。這裡先把範圍內每位對象與筆數列出來，
 * 預設全勾（＝全刪），取消勾選的那幾位會被保留。
 */
@Composable
fun ClearPreviewDialog(
    title: String,
    rows: List<Pair<String, Int>>,
    onConfirm: (keep: Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    // 這裡存的是「要保留的人」，取消勾選就加進來
    val keep = remember { mutableStateListOf<String>() }
    val total = rows.sumOf { it.second }
    val willDelete = rows.filter { it.first !in keep }.sumOf { it.second }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(L.t("將刪除 $willDelete 筆／共 $total 筆　·　取消勾選就保留", "Will delete $willDelete of $total　·　untick to keep"),
                    fontSize = T.Label, color = if (willDelete > 0) AppColors.WorkText else AppColors.TextSecondary,
                    fontWeight = FontWeight.Bold)
            }
        },
        text = {
            if (rows.isEmpty()) {
                Text(L.t("這個範圍內沒有任何紀錄。", "No records in this range."), fontSize = T.Body, color = AppColors.TextSecondary)
            } else {
                Column {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(L.t("全部勾選", "Select all") to true, L.t("全部取消", "Deselect all") to false).forEach { (lbl, checkAll) ->
                            Box(
                                modifier = Modifier.weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AppColors.Background)
                                    .clickable {
                                        keep.clear()
                                        if (!checkAll) keep.addAll(rows.map { it.first })
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(lbl, fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                        items(rows, key = { it.first }) { (name, count) ->
                            val checked = name !in keep
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { if (checked) keep.add(name) else keep.remove(name) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = { on -> if (on) keep.remove(name) else keep.add(name) })
                                Text(name, fontSize = T.Body, color = if (checked) AppColors.TextPrimary else AppColors.TextTertiary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Text(L.t("$count 筆", "$count records"), fontSize = T.Label,
                                    color = if (checked) AppColors.WorkText else AppColors.TextTertiary,
                                    fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(keep.toSet()) },
                enabled = willDelete > 0,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.WorkText)
            ) { Text(L.t("刪除 $willDelete 筆", "Delete $willDelete records"), maxLines = 1) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 封鎖名單。
 * 「刪除並封鎖」是單向門，一定要有地方看得到封鎖了誰、能解除，
 * 否則封錯人就永遠救不回來。
 */
@Composable
fun BlockedNamesDialog(viewModel: RelateViewModel, onDismiss: () -> Unit) {
    val blocked by viewModel.blockedNames.collectAsState()
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("永不記錄名單", "Never-record list"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(L.t("通知、通話、停留時間都不會記。名字裡的數字當通配",
                    "Notifications, calls and time in chat are all ignored. Digits in a name are wildcards"),
                    fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 16.sp)
            }
        },
        text = {
            if (blocked.isEmpty()) {
                Text(L.t("目前沒有封鎖任何對象。", "Nobody is blocked."), fontSize = T.Body, color = AppColors.TextSecondary)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(blocked.toList().sorted(), key = { it }) { name ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 封鎖是模式比對，不是整串字 ——
                            // 擋到的範圍一定要看得到，封錯了才有得救
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, fontSize = T.Body, color = AppColors.TextPrimary,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                DataRepository.blockPattern(name)?.let { pat ->
                                    Text(L.t("數字不同的也擋：$pat", "Any digits also blocked: $pat"),
                                        fontSize = T.Micro, color = AppColors.TextTertiary,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                    .background(AppColors.Background)
                                    .border(1.dp, AppColors.BorderLight, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.unblockName(name) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(L.t("解除", "Unlink"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                    color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 配色選擇。
 *
 * ⚠️ 做成彈窗而不是設定頁裡的一列，是因為**要看得到實際套用的樣子**。
 *    設定頁上只有一條色帶，使用者根本不知道套下去的圓餅圖與標籤長什麼樣。
 *    這裡每一組都直接畫出「圖表會用的顏色」與「標籤會長的樣子」。
 * ⚠️ 點下去立刻套用（不做「確定」按鈕）——
 *    整個 App 會即時跟著變，關掉彈窗就能看到真正的圖表。
 *    後悔就再點另一組，沒有破壞性，不需要二次確認。
 */
@Composable
fun PaletteDialog(currentId: String, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    // ⚠️ 預覽要排滿七個，順序跟 ChartPalette.tags 一致。
    //    只放幾個的話看不出「標籤彼此分不分得開」，而那正是挑配色最想知道的事。
    val sampleTags = listOf(L.t("伴侶", "Partner"), L.t("家人", "Family"), L.t("朋友", "Friend"), L.t("工作", "Work"), L.t("其他", "Other"), L.t("系統通知", "System notice"), L.t("未分類", "Unsorted"))
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("圖表與標籤配色", "Chart & tag colours"), fontWeight = FontWeight.Black, fontSize = 18.sp,
                    letterSpacing = (-0.3).sp, color = AppColors.TextPrimary)
                Text(L.t("圖表、標籤、按鈕與連結都會跟著換；背景與文字維持原本的灰白", "Charts, tags, buttons and links follow this; the background and text stay neutral"),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 460.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CHART_PALETTES, key = { it.id }) { p ->
                    val on = p.id == currentId
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (on) AppColors.SurfaceAlt else Color.Transparent)
                            .border(
                                if (on) 2.dp else 1.dp,
                                if (on) AppColors.BrandPrimary else AppColors.BorderLight,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onPick(p.id) }
                            .padding(10.dp)
                    ) {
                        // 圖表會長的樣子：一條由六個顏色組成的色帶
                        Row(modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(4.dp))) {
                            p.colors.forEach { c ->
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(c))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // 標籤會長的樣子：直接畫成標籤
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            sampleTags.forEachIndexed { i, label ->
                                Text(
                                    label, fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                    color = p.tagStyle(i).text, maxLines = 1, softWrap = false,
                                    modifier = Modifier
                                        .then(
                                            // 未分類：透明底＋虛線框，預覽裡也要看得到
                                            p.tagStyle(i).let { st ->
                                                if (st.dashed) Modifier.drawBehind {
                                                    val r = 5.dp.toPx()
                                                    drawRoundRect(
                                                        color = st.text.copy(alpha = 0.55f),
                                                        cornerRadius = CornerRadius(r, r),
                                                        style = Stroke(
                                                            width = 1.dp.toPx(),
                                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
                                                        )
                                                    )
                                                } else Modifier.background(st.bg, RoundedCornerShape(5.dp))
                                            }
                                        )
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        // 介面會長的樣子：這組配色的按鈕與連結
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(L.t("按鈕", "button"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = Color.White,
                                maxLines = 1, softWrap = false,
                                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(p.brand)
                                    .padding(horizontal = 10.dp, vertical = 4.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(L.t("連結文字", "Link text"), fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                color = p.accent, maxLines = 1, softWrap = false)
                            Spacer(modifier = Modifier.weight(1f))
                            if (on) {
                                Text("✓", fontSize = T.Title, fontWeight = FontWeight.Black,
                                    color = p.brand, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("完成", "Done"), color = AppColors.TextSecondary) } }
    )
}

/** 已保留的非真人來源。
 *
 * ⚠️ 「保留不處理」是永久的，所以必須有地方看得到並且改得回來 ——
 *    按錯了卻沒有出口，那個來源就永遠不會再被提醒。
 */
@Composable
fun KeptSourcesDialog(viewModel: RelateViewModel, onDismiss: () -> Unit) {
    val kept by viewModel.junkIgnored.collectAsState()
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("已保留的來源", "Kept sources"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(L.t("規則把這些當成非真人，但你確認過它們是真人，所以不再提醒", "The rules flagged these as non-human, but you confirmed they are people, so they won't be flagged again"),
                    fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 16.sp)
            }
        },
        text = {
            if (kept.isEmpty()) {
                Text(L.t("目前沒有保留任何來源。", "No kept sources yet."), fontSize = T.Body, color = AppColors.TextSecondary)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(kept.toList().sorted(), key = { it }) { name ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name, fontSize = T.Body, color = AppColors.TextPrimary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                    .background(AppColors.Background)
                                    .border(1.dp, AppColors.BorderLight, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.unignoreJunk(name) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(L.t("取消保留", "Unkeep"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                    color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 洞察區塊的排序 / 隱藏。
 *
 * 用上下箭頭而不是拖曳：拖曳在對話框裡跟外層的捲動會互搶手勢，
 * 而且要多帶一個排序函式庫；箭頭一次移一格，行為明確也按得準。
 */
@Composable
fun SectionOrderDialog(
    sections: List<Pair<String, String>>,
    hidden: Set<String>,
    onMove: (String, Int) -> Unit,
    onToggle: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("區塊順序", "Section order"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(L.t("用箭頭上下移動；點眼睛可以隱藏不想看的區塊", "Use the arrows to reorder; tap the eye to hide a section"),
                    fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 16.sp)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                itemsIndexed(sections, key = { _, it -> it.first }) { idx, (id, label) ->
                    val isHidden = id in hidden
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            sectionLabel(id, label),
                            fontSize = T.Body,
                            fontWeight = FontWeight.Medium,
                            color = if (isHidden) AppColors.TextTertiary else AppColors.TextPrimary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            if (isHidden) L.t("隱藏中", "Hidden") else L.t("顯示", "Show"),
                            fontSize = T.Micro,
                            color = if (isHidden) AppColors.TextTertiary else AppColors.Positive,
                            fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                .clickable { onToggle(id) }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )
                        Text(
                            "↑", fontSize = 17.sp, textAlign = TextAlign.Center,
                            color = if (idx > 0) AppColors.ActiveBlue else AppColors.BorderStrong,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = idx > 0) { onMove(id, -1) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        Text(
                            "↓", fontSize = 17.sp, textAlign = TextAlign.Center,
                            color = if (idx < sections.size - 1) AppColors.ActiveBlue else AppColors.BorderStrong,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = idx < sections.size - 1) { onMove(id, 1) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary)) {
                Text(L.t("完成", "Done"))
            }
        },
        dismissButton = { TextButton(onClick = onReset) { Text(L.t("回到預設", "Reset"), color = AppColors.TextSecondary) } }
    )
}

/**
 * 「構成」類的卡片：講的是「這段期間裡誰／什麼佔多少」。
 *
 * ⚠️ 這四張以前只長在洞察頁，但它們跟總覽的平台分佈／標籤分佈是同一種東西
 *    （都是本期構成），分在兩頁才會讓人分不清兩頁的差別。
 *    抽出來讓總覽用，洞察頁只留「模式與變化」。
 *
 * drill 統一由呼叫端提供：兩頁各自有自己的下鑽對話框。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CallsCard(calls: CallSummary, drill: (String, (InteractionRecord) -> Boolean) -> Unit) {
    // 舊資料沒有 isCall 欄位，靠 appName 補判斷（跟 getCallSummary 的條件一致）
    fun isCallRec(r: InteractionRecord) = r.isCall || r.isMissedCall || r.appName == "電話"
    val pal = AppColors.Chart

    /**
     * ⚠️ 四段必須互斥、加總等於總通話，比例條才畫得對：
     *    對方打來（接通）＋我打出去＋未接＋分不出方向。
     *    以前是六格數字卡（總通話／接通／對方打來／我打出去／未接／平均），
     *    「接通」只是總數扣掉未接，「對方打來」又包含未接 —— 同一件事講三遍、佔掉半個螢幕，
     *    使用者還會以為「接通＝對方打來」。
     */
    /**
     * ⚠️ `isMissed` 是旗標，不要拿 `label == "未接"` 來判斷。
     *    顯示字串隨時會被改文案或翻譯，一改那個百分比就靜悄悄不見了，
     *    而且不會有任何編譯錯誤。
     */
    data class Seg(
        val label: String, val n: Int, val color: Color, val title: String,
        val isMissed: Boolean = false,
        val pred: (InteractionRecord) -> Boolean
    )
    val segs = listOf(
        // ⚠️ coerceAtLeast(0)：incoming 已經含未接，相減理論上不會是負的，
        //    但只要有一筆未接被標成「我打出去」就會變負數，四段加總就對不上比例條。
        Seg(L.t("對方打來", "Incoming"), (calls.incoming - calls.missed).coerceAtLeast(0), pal.at(0), L.t("打電話給我的人", "Who called me")) { r ->
            isCallRec(r) && !r.isMissedCall && r.callDirection == 1
        },
        Seg(L.t("我打出去", "Outgoing"), calls.outgoing, pal.at(1), L.t("我打電話給誰", "Who I called")) { r -> isCallRec(r) && r.callDirection == 2 },
        Seg(L.t("未接", "Missed"), calls.missed, AppColors.WorkText, L.t("未接來電是誰打的", "Who the missed calls were from"), isMissed = true) { r -> r.isMissedCall },
        Seg(L.t("分不出方向", "Direction unknown"), calls.unknownDir, AppColors.BorderStrong, L.t("分不出方向的通話", "Calls with no direction")) { r ->
            isCallRec(r) && !r.isMissedCall && r.callDirection == 0
        }
    ).filter { it.n > 0 }

    Panel {
        SectionHead(L.t("通話統計", "Calls")) {
            if (calls.hasDuration) {
                Text(L.t("平均 ", "avg ") + formatDuration(calls.avgSeconds), fontSize = T.Micro, color = AppColors.TextTertiary,
                    maxLines = 1, softWrap = false)
            }
        }
        // 總數：點下去看全部通話對象
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                .clickable { drill(L.t("通話對象", "Call contacts")) { r -> isCallRec(r) } },
            verticalAlignment = Alignment.Bottom
        ) {
            Text("${calls.total}", fontSize = 28.sp, fontWeight = FontWeight.Black, color = AppColors.TextPrimary,
                maxLines = 1, softWrap = false)
            Text(L.t(" 通", " calls"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary,
                modifier = Modifier.padding(bottom = 4.dp))
            // 總時長擺在通數旁邊：平均沒有總量有感，「這週講掉三小時」才是重點
            if (calls.hasDuration) {
                Text(L.t("　共 ", "　total ") + formatDuration(calls.totalSeconds), fontSize = T.Body,
                    fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                    maxLines = 1, softWrap = false, modifier = Modifier.padding(bottom = 4.dp))
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(L.t("點看是誰 ›", "See who ›"), fontSize = T.Micro, color = AppColors.ActiveBlue, maxLines = 1, softWrap = false,
                modifier = Modifier.padding(bottom = 6.dp))
        }
        // 比例條
        if (calls.total > 0 && segs.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(10.dp).clip(RoundedCornerShape(5.dp)),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                segs.forEach { sg ->
                    Box(modifier = Modifier.weight(sg.n.toFloat()).fillMaxHeight().background(sg.color))
                }
            }
        }
        /**
         * 方向分類：固定三欄等寬，每欄一張小卡。
         *
         * ⚠️ 以前是 FlowRow 排膠囊。膠囊寬度跟著字長走，
         *    「對方打來 15」「我打出去 2」「未接 20（54%）」三個長度差很多，
         *    第一行塞得下兩個、第三個被擠到下一行，右邊留一大片空白 ——
         *    看起來像畫面壞掉，而不是刻意的排版。
         * ⚠️ 不足三欄時用 Spacer 補位，寬度才會跟有三欄時一致。
         *    直接讓兩張卡各佔一半，下一期變成三張時整個卡片的節奏會跳掉。
         */
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            segs.chunked(3).forEach { rowSegs ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowSegs.forEach { sg ->
                        Column(
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(10.dp)).background(AppColors.Background)
                                .clickable { drill(sg.title, sg.pred) }
                                .padding(horizontal = 9.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(sg.color))
                                Spacer(modifier = Modifier.width(5.dp))
                                FitText(sg.label, T.Micro, AppColors.TextSecondary)
                            }
                            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 2.dp)) {
                                Text(sg.n.toString(), fontSize = T.KpiSm, fontWeight = FontWeight.Black,
                                    color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                                if (sg.isMissed && calls.total > 0) {
                                    Text(" " + calls.missRate + "%", fontSize = T.Micro,
                                        color = AppColors.TextTertiary, maxLines = 1, softWrap = false,
                                        modifier = Modifier.padding(bottom = 2.dp))
                                }
                            }
                        }
                    }
                    repeat(3 - rowSegs.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
        // ⚠️ 總時長只加得到「抓得到秒數」的通話。沒講的話使用者會拿總時長去對
        //    「22 通 × 平均」，發現對不起來。差多少直接寫出來。
        if (calls.hasDuration && calls.timed < calls.answered) {
            Text(L.t("有 ${calls.answered - calls.timed} 通接通了但抓不到秒數，沒算進總時長與平均。", "${calls.answered - calls.timed} calls connected but had no duration, so they're left out of the total and average."),
                fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp,
                modifier = Modifier.padding(top = 8.dp))
        }
        if (calls.unknownDir > 0) {
            // ⚠️ 不要寫版本號。更新紀錄最早只列到 1.0.3，使用者查不到 v3.31 是什麼。
            Text(L.t("「分不出方向」是更早以前、還不會分方向的舊紀錄，或通話發生時通知服務剛好在重啟，沒看到是誰先響的。",
                "\"Direction unknown\" means an old record from before the app could tell, or the notification service happened to be restarting when the call came in."),
                fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp,
                modifier = Modifier.padding(top = 8.dp))
        }
    }
}

@Composable
fun LengthsCard(
    lengths: List<Triple<String, Int, Float>>,
    avgWords: Int,
    drill: (String, (InteractionRecord) -> Boolean) -> Unit
) {
    Panel {
        SectionHead(L.t("訊息長度分佈", "Message length")) {
            Text(L.t("平均 $avgWords 字／則", "avg $avgWords chars/msg"), fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
        }
        lengths.forEachIndexed { i, triple ->
            val (rawLabel, count, pct) = triple
            val label = lengthLabel(rawLabel)
            // 五個級距對應的字數區間，點下去看是誰在傳這種長度的訊息
            val range = when (i) {
                0 -> 1..5
                1 -> 6..15
                2 -> 16..40
                3 -> 41..100
                else -> 101..Int.MAX_VALUE
            }
            DataRow(
                name = label,
                dotColor = AppColors.Chart.at(i),
                progress = pct,
                primary = L.t("$count 則", "$count msgs"),
                secondary = "${(pct * 100).toInt()}%",
                onClick = {
                    drill(L.t("$label 的訊息來自", "$label messages came from")) { r -> r.isIncoming && !r.isCall && r.wordCount in range }
                }
            )
        }
    }
}

@Composable
fun GroupSplitCard(split: GroupSplit, drill: (String, (InteractionRecord) -> Boolean) -> Unit) {
    Panel {
        SectionHead(L.t("群組 vs 個人", "Group vs 1-on-1"))
        SplitBar(
            L.t("群組", "Group"), split.groupMsgs.toLong(), L.t("個人", "1-on-1"), split.personMsgs.toLong(),
            AppColors.Chart.at(0), AppColors.Chart.at(2),
            onLeftClick = { drill(L.t("群組", "Group")) { r -> r.isGroup } },
            onRightClick = { drill(L.t("個人", "1-on-1")) { r -> !r.isGroup } }
        ) { L.t("$it 則", "$it msgs") }
        Spacer(modifier = Modifier.height(10.dp))
        SplitBar(
            L.t("群組停留", "Group time"), split.groupDuration, L.t("個人停留", "1-on-1 time"), split.personDuration,
            AppColors.Chart.at(0).copy(alpha = 0.7f), AppColors.Chart.at(2).copy(alpha = 0.7f),
            onLeftClick = { drill(L.t("群組停留", "Group time")) { r -> r.isGroup && r.durationSeconds > 0 } },
            onRightClick = { drill(L.t("個人停留", "1-on-1 time")) { r -> !r.isGroup && r.durationSeconds > 0 } }
        ) { formatDuration(it) }
    }
}

@Composable
fun MsgVsTimeCard(msgs: Int, opened: Int, drill: (String, (InteractionRecord) -> Boolean) -> Unit) {
    Panel {
        // 長段說明一律收進 i，卡片上只留數字
        SectionHead(L.t("訊息 vs 停留", "Messages vs time")) {
            InfoDot(
                L.t("訊息 vs 停留", "Messages vs time"),
                L.t("兩者是互補的：訊息只有在你「沒開著聊天室」時才會跳通知，", "The two complement each other: messages are only notified while the chat is closed, ") +
                    L.t("而停留時間只有在你「主動打開聊天室」時才會累積。\n\n加起來才是完整的注意力。", "while time in chat only grows when you open a chat yourself.\n\nAdd them together for the whole picture.")
            )
        }
        Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatPair(L.t("被動接收", "Received"), L.t("$msgs 則", "$msgs msgs"), L.t("通知攔截", "from notifications"), Modifier.weight(1f)) {
                drill(L.t("被動接收（通知攔截）", "Received (from notifications)")) { r -> r.isIncoming && !r.isCall }
            }
            StatPair(L.t("主動開啟", "Opened by you"), L.t("$opened 次", "$opened times"), L.t("進入聊天室", "opening chats"), Modifier.weight(1f)) {
                drill(L.t("主動開啟（進入聊天室）", "Opened by you (entering a chat)")) { r -> r.durationSeconds > 0 }
            }
        }
    }
}

/**
 * 時段分佈（早晨 / 下午 / 夜晚）。
 * 這是「時間模式」，跟平台分佈那種「構成」不同類，所以放在洞察頁。
 */
@Composable
@OptIn(ExperimentalFoundationApi::class)
fun TimeOfDayCard(timeStats: List<TimeOfDayStat>, drill: (String, (InteractionRecord) -> Boolean) -> Unit) {
    Panel {
        SectionHead(L.t("時段分佈", "Time of day"))
        // 顏色走 ChartPalette，跟其他圖表同一套；st.color 是舊的寫死色，不再使用
        Row(modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))) {
            timeStats.forEachIndexed { i, st ->
                val name = st.period.split(" ")[0]
                Box(
                    modifier = Modifier.weight(st.percentage.coerceAtLeast(0.02f)).fillMaxHeight()
                        .background(AppColors.Chart.at(i))
                        .combinedClickable(
                            onClick = { drill(periodLabel(name) + L.t(" 活躍對象", " contacts"), periodPredicate(name)) },
                            onLongClick = { drill(periodLabel(name) + L.t(" 活躍對象", " contacts"), periodPredicate(name)) }
                        )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            timeStats.forEachIndexed { i, st ->
                val name = st.period.split(" ")[0]
                Column(
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppColors.SurfaceAlt)
                        .clickable { drill(periodLabel(name) + L.t(" 活躍對象", " contacts"), periodPredicate(name)) }
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(AppColors.Chart.at(i)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(periodLabel(name), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                    }
                    Text("${(st.percentage * 100).toInt()}%", fontSize = T.KpiSm, fontWeight = FontWeight.Black,
                        color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                    Text(st.explicitTimeRange, fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

/**
 * 依「一週起始日」設定旋轉星期標籤。
 * 資料層一律以週日為索引 0，只有顯示時旋轉，這樣改設定不用重算任何統計。
 */
fun rotatedWeekLabels(weekStartDay: Int): List<String> {
    // ⚠️ 基底維持中文，只有最後輸出時才換成顯示用的字 ——
    //    旋轉用的是索引，翻了基底不影響邏輯，但保持中文比較好對照資料層。
    val base = listOf("日", "一", "二", "三", "四", "五", "六")
    val offset = (weekStartDay - Calendar.SUNDAY + 7) % 7
    return (0..6).map { weekdayLabel(base[(it + offset) % 7]) }
}

/** 平台名縮寫：清單列的空間有限，Instagram/Messenger 全名會把名字擠掉 */
fun shortAppName(name: String): String = when (name) {
    "Instagram" -> "IG"
    "電話" -> appLabel(name)
    "Messenger" -> "Messenger"
    "Facebook" -> "FB"
    "WhatsApp" -> "WA"
    "Telegram" -> "TG"
    else -> name
}

/** 早晨 05-11 / 下午 12-17 / 夜晚 18-04 */
fun periodPredicate(name: String): (InteractionRecord) -> Boolean = { r ->
    val c = dowCal.get()!!
    c.timeInMillis = r.timestamp
    val h = c.get(Calendar.HOUR_OF_DAY)
    when (name) {
        "早晨" -> h in 5..11
        "下午" -> h in 12..17
        else -> h !in 5..17
    }
}

/**
 * 標明這張卡的時間範圍不跟隨上方的日期篩選。
 * 使用者問過「洞察裡有很多非本週的東西也被算進去」——
 * 有些指標確實刻意看全期間，但一定要在卡片上講清楚，不能讓人猜。
 */
@Composable
fun ScopeTag(text: String) {
    Box(
        modifier = Modifier.background(AppColors.Background, RoundedCornerShape(5.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text, fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
    }
}

/**
 * 設定頁的區段標題。
 * 卡片一張接一張沒有層次時，使用者只能一路往下掃；
 * 分成幾個區段之後才看得出「這一塊是什麼」。
 */
@Composable
fun SettingsSection(title: String) {
    /**
     * ⚠️ 區段標題要「看得出來是新的一段」。
     *    以前是 9sp 的淺灰字、上下只留 8dp／2dp，
     *    整頁捲下來就是一條沒有停頓的灰白帶 —— 眼睛找不到落點。
     *    放大一級、加粗、上方留 22dp，並在左邊加一小段色塊當錨點。
     * ⚠️ 上方留白要比下方大得多（22 vs 6）。
     *    標題要跟**下面那張卡**是一組，離上一張卡遠一點，
     *    距離相等的話會讀成「標題屬於上一張」。
     */
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier.size(width = 3.dp, height = 11.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(AppColors.BrandPrimary.copy(alpha = 0.55f))
        )
        Text(
            title,
            fontSize = T.Label,
            fontWeight = FontWeight.Black,
            color = AppColors.TextSecondary,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 7.dp),
            maxLines = 1, softWrap = false
        )
    }
}

/**
 * 設定頁唯一的容器。
 *
 * 整頁只用這一種卡：Surface 底、1dp 邊框、14dp 圓角、無陰影、內容自己控制內距。
 * 以前每張卡各自寫 `Card(colors=…, border=…, shape=…)`，圓角 14/16 混用、
 * 內距 14/16 混用，看起來就是拼湊出來的。
 */
@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.BorderLight, RoundedCornerShape(14.dp)),
        content = content
    )
}

/** 「選一個」對話框裡的一個選項 */
class SettingsChoice(
    val title: String,
    val desc: String? = null,
    val danger: Boolean = false,
    val onPick: () -> Unit
)

/**
 * 把幾個同類的動作收進一個對話框。
 *
 * ⚠️ 設定頁上同一主題拆成三、四列，只是把頁面撐長、害人找不到東西。
 *    收成一列、點進去再選，列數少一半，而且選項之間的關係變清楚。
 * ⚠️ 每個選項**都要有一句說明**。這裡跟設定頁相反 ——
 *    設定頁是掃的，對話框是讀的；使用者已經點進來了，
 *    這時候不講清楚差別，他只會退出去。
 * ⚠️ 危險的選項用紅字，而且不要放在第一個。
 */
@Composable
fun ChoiceDialog(
    title: String,
    subtitle: String? = null,
    items: List<SettingsChoice>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(title, fontWeight = FontWeight.Black, fontSize = 17.sp, color = AppColors.TextPrimary)
                if (subtitle != null) {
                    Text(subtitle, fontSize = 12.sp, color = AppColors.TextSecondary, lineHeight = 16.sp)
                }
            }
        },
        text = {
            Column {
                items.forEachIndexed { i, it ->
                    if (i > 0) HorizontalDivider(color = AppColors.BorderLight)
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDismiss(); it.onPick() }
                            .padding(vertical = 10.dp, horizontal = 2.dp)
                    ) {
                        Text(it.title, fontSize = T.Body, fontWeight = FontWeight.Bold,
                            color = if (it.danger) AppColors.WorkText else AppColors.TextPrimary)
                        if (it.desc != null) {
                            Text(it.desc, fontSize = T.Micro, color = AppColors.TextTertiary,
                                lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
    )
}

/** 卡片內兩列之間的分隔線；縮排讓它從文字起點開始，不要貼滿整張卡 */
@Composable
fun SettingsDivider() {
    HorizontalDivider(color = AppColors.BorderLight, modifier = Modifier.padding(start = 14.dp))
}

/**
 * 設定頁的標準一列：標題 + 右側箭號，說明是選填的。
 *
 * ⚠️ 說明只寫在「光看名字猜不出會發生什麼」的項目上，
 *    例如「整理系統通知」。每一列都掛一句灰字，整頁會變成一面文字牆，
 *    反而更難掃 —— 「關於」那一區就是因為每列都有副標而顯得很吵。
 */
@Composable
fun SettingsRow(
    title: String,
    subtitle: String? = null,
    danger: Boolean = false,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    val tint = when {
        danger -> AppColors.WorkText
        accent -> AppColors.ActiveBlue
        else -> AppColors.TextPrimary
    }
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontSize = T.Body, fontWeight = FontWeight.Bold, color = tint,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            // 副標只寫在「光看名字猜不出會發生什麼」的項目上。
            // 每一列都掛一句說明，整頁會變成一面文字牆，反而更難掃。
            if (subtitle != null) {
                Text(subtitle, fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
            }
        }
        Text("›", fontSize = 17.sp, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
    }
}
/** 使用說明的一個章節 */
class GuideSection(val no: String, val title: String, val paragraphs: List<String>)

/**
 * 使用說明。
 *
 * 寫成正式的說明文件而不是幾句提示：這個 App 的數字有不少「為什麼是這樣」
 * 需要交代（訊息數與停留時間為何互補、哪些指標跟隨日期篩選、常用詞為何只能全期間），
 * 使用者看不到解釋就會以為是算錯。
 * 章節資料與畫面分開，之後要加一節只要往清單裡加一筆。
 */
val USER_GUIDE = listOf(
    GuideSection(
        "1", "資料從哪裡來",
        listOf(
            "本 App 不讀取任何訊息內容，也不會連上伺服器。所有統計都由三項系統權限產生，缺一項就少一類資料。",
            "通知存取：對方傳訊息跳出通知時，在背景取得發話者與字數。這是訊息數與字數的唯一來源。",
            "無障礙服務：偵測你何時開啟、何時離開某個聊天室，據此計算停留時間。單次上限 30 分鐘，超過視為背景掛機不計入。",
            "使用紀錄存取：取得手機總使用時間，用來換算「聊天佔手機用量的百分比」。",
            "三項權限都在系統設定裡，路徑各家機型不太一樣。點「設定 → 服務」裡任何一項，App 會先列出該按哪些按鈕，再帶你過去；跳過去的同時也會用提示訊息再講一次要找哪一個項目。",
            "無障礙服務最容易卡住：進到系統的無障礙頁（三星叫「協助工具」）之後，要先點「已安裝的應用程式」（有些機型叫「已下載的應用程式」或「已安裝的服務」）才看得到「RelateStats 停留時間監測」。",
            "通知存取與無障礙服務是 Android 的特殊權限，規定只能在系統設定裡親手打開，App 沒辦法用彈窗代替。App 能做的是把你送到正確那一頁並說明要按什麼。",
            "只開「通知存取」就能開始用，訊息數、排行和聊天時段都會記錄。無障礙服務會在第一次開 App 時先說明收集什麼、用在哪裡，由你按「同意」或「不同意」；不同意也能照常使用。其餘的首頁會一項一項問，按「先不用」就會收成一行小字。",
            "三項都不開 App 也能用，只是沒有新資料進來；已經記下來的統計、備份與還原都照常。"
        )
    ),
    GuideSection(
        "2", "訊息數與停留時間為什麼是兩回事",
        listOf(
            "訊息數只有在你「沒開著聊天室」時才會累積——你人在聊天室裡，系統就不會跳通知。它代表被動接收的量。",
            "停留時間只有在你「主動打開聊天室」時才會累積。它代表主動投入的注意力。兩者相加才是完整的注意力。"
        )
    ),
    GuideSection(
        "3", "日期範圍",
        listOf(
            "頁面頂端的日期列決定統計範圍，可選單日、單週、自訂區間或全部。左右滑動畫面也能換到上一天／上一週。",
            "翻到別的日期後，日期列會出現「今天」或「本週」按鈕，一鍵回到現在；月曆上的今天會有外框。",
            "點日期打開月曆後，在月曆上左右滑動可以換月份，不用一直點箭頭。有紀錄的日期會加粗並帶一顆小圓點，沒紀錄的變淡（仍然點得進去）。",
            "常用詞會跟著日期篩選走；「哪幾天在聊」固定看最近數月。"
        )
    ),
    GuideSection(
        "4", "聯絡人、合併與名稱",
        listOf(
            "同一個人在不同平台會被當成不同帳號。點聯絡人 →「帳號與名稱」可以把其他帳號綁到這個人身上，之後統計會合併計算。",
            "在「帳號與名稱」裡看得到這個人綁了哪些帳號，可以挑其中一個按「用這個名字」，或按顯示名稱旁的藍色「✎ 自訂暱稱」自己打。改名只影響本 App，不會動到 LINE 或 IG。",
            "帳號名稱太長被切掉時，長按（或點一下）名字就會展開全名，再按一次收回。",
            "按「＋ 綁定其他帳號到這個人」可以一次勾選多個帳號，按鈕會顯示「綁定 N 個」。上面有「全選」，範圍是搜尋後的清單 —— 先打幾個字把同一個人的帳號篩出來再全選，比一個個點快很多。綁進來之後，你目前看的這個人的名字會留著。",
            "綁錯了按「取消綁定」，那個帳號會變回獨立的聯絡人，紀錄跟著它走，不會遺失。",
            "卡片上寫「已合併 N 個帳號 ›」的那一行也可以直接點開。長按聯絡人可以多選，批次設定標籤、合併或刪除。",
            "勾選框是長按聯絡人卡片叫出來的，下方操作列右邊的「完成」可以收掉它（按返回鍵也可以）。",
            "多選之後按「合併」，會問你要留哪一個名字，其餘全部併進去。合併不是刪除 —— 其他名字會變成那個人底下的帳號，紀錄跟著走；綁錯了到「帳號與名稱」逐一取消綁定，設定頁也有「復原」可以整批還原。"
        )
    ),
    GuideSection(
        "5", "標籤與系統通知",
        listOf(
            "聯絡人頁的標籤列會直接顯示每個標籤有幾位，點一下就只看那個標籤。「全部」不含系統通知。",
            "讚、追蹤者、推播這類非真人來源會被歸到「系統通知」，不列入排行與統計。Threads 與 IG 貼文下方的計數按鈕（「讚 92」「轉發 1.2萬」）也算在內。聯絡人頁的提醒卡可以逐筆確認：標為系統通知、刪除，或確認是真人後保留不再提醒。也可以到「設定 → 資料 → 整理雜訊」一次處理。",
            "LINE 的搜尋頁不會再被當成聊天室。那一頁最上面就是輸入框，你打的字以前會被當成最上方的標題抓走，變成一個叫「tw」之類的聯絡人。現在輸入框裡的字一律不當標題。",
            "IG 的限時動態介面（限時動態典藏、縮圖、發佈日期、已儲存截圖）與「[帳號] N 個新的讚」也不再被收成聯絡人。",
            "看某個人的個人主頁（LINE 的個人主頁、IG 的 profile）不會被記成聊天室。那一頁有「聊天⼏通話⼏加好友⼏封鎖」這些按鈕，App 看到就知道你是在看人，不是在聊天。",
            "通話畫面也不會被記成聊天室。通話的秒數是從「通話中」那則通知拿的，已經是一筆完整的通話紀錄；再把通話畫面當成聊天室記一次停留時間，同一通會被算兩次。",
            "點進一則 Threads 或 IG 串文來看，不會被記成聊天室。那一頁有讚、留言、轉發整排按鈕，App 看到就知道這不是聊天室。私訊不受影響。",
            "滑動態牆時不會再把貼文內文記成聊天室：畫面上同時出現讚、留言、轉發那排按鈕時，App 就知道這是動態牆而不是聊天室，私訊不受影響。另外名字讀起來像一整句話（很長、有句號、整句都是口語）也會被歸到「系統通知」，判錯的話在提醒卡選「確認是真人」就會放它一馬。",
            "刪除這類來源沒有用——對方下次推播就會重建。刪除聯絡人時可以勾「同時加入永不記錄名單」，之後就不會再記下來。",
            "永不記錄是比對「名字長相」，不是比整串字：名字裡的數字當通配。封掉「收回讚 34」就連「收回讚 35」一起封，不用同一種東西封幾十次。數字以外必須完全相同，所以「笨・12:03」不會擋到「笨」；純數字的電話號碼也不做通配。",
            "「未分類」是虛線框，代表還沒分；分好類之後圖表才看得出你的時間花在哪種關係上。"
        )
    ),
    GuideSection(
        "6", "通話",
        listOf(
            "未接來電由通知取得。",
            "LINE、Messenger 等 App 的通話：從「通話中」通知出現到消失的時間會記成通話長度。部分 App 或機型不會掛這則通知，就無法取得秒數。",
            "未接來電會記下是誰打來的；通知上沒寫來電者時，名單裡會顯示「未顯示來電者」。",
            "手機原生電話：接通後系統會掛一則通話中的常駐通知，從它出現到消失的時間就是秒數。撥號等待的那段不算，但掛斷後通知晚幾秒才消失時會多算幾秒。",
            "「通話統計」上方是總通數，比例條分成對方打來、我打出去、未接、分不出方向；點總數或下面任一個標籤，都會列出是跟誰通的。",
            "「逐筆檢視紀錄」裡，通話那一列會寫「對方打來」或「我打出去」：對方打來時會先跳來電通知，我方撥出則不會，靠這個分辨。分辨不出來時只寫「通話」。"
        )
    ),
    GuideSection(
        "7", "圖表與配色",
        listOf(
            "圖表上的長條、格子、圓餅扇形，點一下或長按都會顯示那一格的數字；圓餅長按可以看是哪些人。",
            "「設定 → 偏好 → 外觀」可以選跟隨系統、淺色或深色；深色只改底色與文字，圖表配色不受影響。",
            "概況頁日期列右邊的「☰ 排序」可以調整每個區塊的上下順序，也可以把用不到的藏起來。分析頁也有一個，兩頁各自獨立。藏起來的只是不顯示，資料都還在，按「回到預設」可以全部還原。",
            "設定頁最下面的品牌區，「壽星日 · Bandary · RelateStats」三個都可以點，會用瀏覽器打開各自的頁面（壽星日是網站，另外兩個是 Play 商店）。",
            "設定頁最下面的「關於」有三列：「版本」點進去是更新紀錄，裡面還有「檢查更新」（去問 Play 商店有沒有新版，有的話直接在 App 裡背景下載）與「複製裝置資訊」（回報問題時直接貼上就好）；另外兩列是「聯絡我們」開郵件 App、「請我喝杯咖啡」開贊助頁。商店上有新版時，「版本」那一列自己會掛一句提醒。",
            "平常有新版不會打擾你。只有重要更新、或你手上這版已經舊超過一個月，才會跳出 Google Play 的更新提示；同一個新版只提醒一次，按了「稍後」就不會再問。商店上有新版時，「設定 → 關於 → 版本」那一列會自己掛一句提醒，不會彈窗打斷你。想自己確認就點進去按「檢查更新」——按下去會真的去問 Play 商店，然後告訴你是「已是最新版」還是「有 vX 可以更新」；按更新是在 App 裡背景下載，下載完才問你要不要重啟。",
            "跳出提示後是背景下載，下載期間 App 照常可以用，載完才問你要不要重啟安裝。⚠️ 這是問手機上的 Play 商店 App，不是 RelateStats 自己連網 —— 它沒有網路權限。只有從 Play 商店安裝的版本才會有這個提示。",
            "更新完也不會每次都跳說明，只有改動比較大的版本才會。每一版改了什麼都在「設定 → 關於 → 更新紀錄」。",
            "「關於 → 請我喝杯咖啡」會開贊助頁，那杯咖啡是贊助作者。這個 App 不收費，也沒有任何付費功能，請不請都一樣好用。",
            "「設定 → 分享給朋友」會用系統分享把介紹文字和 Play 商店連結傳出去。想分享自己的結果，按概況的「做成分享圖」，會把各種關係的比例、幾點在聊、最常用的 App 這些重點放進一張圖。有泡泡、色塊、時鐘、收據四種模板，可以選 16:9 或 4:3、直式或橫式，也可以自己勾要放哪些內容。聯絡人都還沒分類時不會出現；不想看到這張卡片，可以從「☰ 排序」藏起來。",
            "概況頁的「通話統計」會顯示總通數與總時長。點「點看是誰」或任何一個方向標籤，名單裡每個人各自有「每一通的時長」可以展開，列出每通的時間、方向與秒數（只列最近 30 通）。未接沒有秒數；接通但抓不到秒數的會寫明，不會顯示成 0 秒。",
            "「設定 → 功能許願」會用瀏覽器開一張 Google 表單，想要什麼功能寫在那裡，送出就直接進到開發者的清單。",
            "「設定 → 看大家的願望」打開公開的許願板，上面是大家送出的願望。⚠️ 送出之後就會直接出現在上面，所以不要把任何人的真實姓名或聯絡方式寫進願望裡。",
            "設定頁捲到最下面是小數據所的品牌區：同一個人做的三個工具（壽星日、Bandary、RelateStats）、封閉測試報名連結、聯絡信箱與版本號。連結是交給瀏覽器開的，App 本身沒有網路權限。點信箱可以直接開郵件 App；沒有郵件 App 時會把信箱複製起來。",
            "常聊的人累積到 20 位還沒分類時，App 會發一則提醒帶你去分（最多一天一次，可在「設定 → 偏好 → 未分類提醒」關掉）。分類不是為了整齊，是為了「關係分布」那張圖有意義 —— 全部掛在未分類的話，那張圖只會說你的時間都花在未分類身上。",
            "「設定 → 偏好 → 每晚回顧通知」打開後，下面會多一列「通知時間」可以自己挑（預設 21:00，分鐘只給 00/15/30/45）。實際發送會落在設定時間之後的一小時內 —— 系統挑省電的時機發，不會分秒不差。",
            "「設定 → 圖表與標籤配色」有五組色盤，會一起換掉圖表、標籤、按鈕與連結的顏色；背景、文字與 App 圖示維持原樣。",
            "社交人格點進去可以看到全部類型與判定方式。"
        )
    ),
    GuideSection(
        "8", "常用詞",
        listOf(
            "只統計詞頻，不保留任何訊息原文。系統自動產生的文字（傳送了貼圖、回覆了限時動態等）與聯絡人名稱都會排除。",
            "點一個詞可以看到是誰傳的。這份資料是 v3.20 之後才開始記錄，之前累積的詞看不到發話者。",
            "常用詞會跟著上面的日期篩選走：選「這一週」看到的就是這一週的詞，卡片上那顆小標籤會寫目前算的是哪個區間。",
            "逐日累積是從 1.0.14 才開始的，而且只保留最近 90 天。選到更早的區間時，卡片上會寫明只統計到哪一天；想看全部累積的就把日期篩選切到「全部」。",
            "發話者那一段是全期間累計、不跟日期篩選走，所以它的次數跟上面對不起來是正常的，卡片上也會標出來。"
        )
    ),
    GuideSection(
        "9", "每晚回顧",
        listOf(
            "每天到你設定的時間（預設 21:00，可在「設定 → 偏好 → 每晚回顧通知 → 通知時間」改）會發一則通知。點開後先看概要：一句今天跟昨天比的總結，接著是今天聊最多的五個人（頭像顏色跟著他的關係標籤走），然後是聊天對象的標籤分布、今天幾點聊最多的節奏圖，最後才是訊息／對象／停留三張數字卡（▲▼ 標出比昨天多或少）。",
            "第一名下面有時候會多一行小字，講今天跟平常哪裡不一樣：某個人佔掉大半、有人是這週第一次聊到、連續幾天都跟同一個人聊、互動集中在晚上、聊到的人比平常多或少。一天只講一句，挑最反常的那件事；今天沒有特別的事就不會出現 —— 寧可空著，也不要每天講一樣的廢話。",
            "關掉概要（✕ 或「看完整報告」）會直接帶你到分析頁的那一天。今天沒有互動就不會發通知；可以在「設定 → 偏好」關掉。",
            "不必等通知：畫面上方的「每日報告」隨時打開今天的報告，用日期旁的 ‹ › 翻看過去每一天，「回今天」一鍵回來。",
            "如果停留時間偵測（無障礙服務）被系統關掉，也會另外發通知提醒你重新開啟。"
        )
    ),
    GuideSection(
        "10", "刪除、還原與備份",
        listOf(
            "「設定 → 清除資料」只會刪互動紀錄（訊息、停留、通話），標籤、合併的帳號、改過的名稱、常用詞都不會動。刪之前會列出清單讓你逐人取消。",
            "刪掉的紀錄會進「最近刪除」保留 7 天，可以搜尋、整批還原，或只還原其中一個人。",
            "互動紀錄只存在這支手機。到「設定 → 備份 → 備份與還原」點進去，按「☁ 綁定 Google 雲端硬碟」，在儲存位置選雲端硬碟（手機有多個 Google 帳號時，左側每一個「雲端硬碟」下面寫著帳號）。綁定後可以看到備份存在哪裡、哪個帳號（抓不到時可以按「標註帳號」自己填）、上次備份時間，按「開啟備份檔」會直接用雲端硬碟打開，並把自動備份調成每天、每 3 天、每週或不自動；隨時也可以按「立即備份」。",
            "換機時，在新手機裝好 App 後按「從檔案還原」，到雲端硬碟選那份備份檔即可。沒綁定的話，換機前請手動「存成檔案」。雲端備份連續兩次沒成功會發通知，備份頁也會寫從哪一天開始；按「更換位置」重新選一次就會恢復。",
            "另外有一層你沒按過的備份：Android 系統本身會把這支 App 的設定、關係標籤、合併的帳號、永不記錄名單與常用詞，同步到你自己的 Google 帳號，換機或重裝時這些會自己回來。互動紀錄不在裡面——那要靠上面那份備份檔。不想要的話，到手機的「設定 → Google → 備份」關掉；那是系統層級的開關，會連其他 App 的備份一起關。",
            "還原會跟目前的紀錄合併：備份裡的紀錄加回來，這支手機上備份之後才記到的新紀錄也會保留，重複的只算一次。",
            "開啟通知存取、無障礙服務、使用紀錄存取之前，App 會先說明讀取哪些資料。完整內容見「設定 → 隱私權政策」。",
            "不想開某個權限也沒關係，App 照樣能用，只是少了那部分數據。在說明畫面按兩次以上「不同意」，提醒就會收成一行小字。"
        )
    )
)

/**
 * 英文版使用說明。
 *
 * %s 跟 USER_GUIDE **一一對應**，章節編號與標題順序必須一致 ——
 *    畫面上的目錄是用 no 當 key 的，少一節或順序不同會對不上。
 * %s 改中文版的時候這裡要一起改。不是逐字翻，但「講的是同一件事」
 *    這點不能跑掉，尤其是權限、隱私、刪除這三類。
 */
val USER_GUIDE_EN = listOf(
    GuideSection(
        "1", "Where the data comes from",
        listOf(
            "This app never reads the content of your messages and never contacts a server. Every statistic comes from three system permissions; turn one off and you lose that kind of data.",
            "Notification access: when someone messages you, the notification tells the app who sent it and how long it was. This is the only source of message and character counts.",
            "Accessibility service: detects when you open and leave a chat, which is how time-in-chat is measured. A single stay is capped at 30 minutes — anything longer is treated as the app being left open and is ignored.",
            "Usage access: reads your total screen time so the app can work out what share of your phone use is chatting.",
            "All three live in system settings, and the path differs by phone. Tap any of them under Settings → Services and the app first lists the exact buttons to press, then takes you there; a hint also repeats what to look for once you arrive.",
            "The accessibility service is the one people get stuck on: inside the system's accessibility page (Samsung calls it Accessibility), tap Installed apps (some phones say Downloaded apps or Installed services) before you can see RelateStats chat-time monitor.",
            "Notification access and the accessibility service are special Android permissions that can only be switched on by hand in system settings — no app is allowed to do it with a popup. All this app can do is send you to the right page and tell you what to tap.",
            "Notification access alone is enough to start: message counts, the ranking and when you chat are all recorded. The first time you open the app, a page explains what the Accessibility service collects and why, and you choose Agree or Decline; the app works either way. The home screen asks about the rest one at a time. Tap Not now and the reminder shrinks to one line of small text.",
            "The app still works with none of them on; it just stops collecting new data. Existing statistics, backup and restore all carry on as normal."
        )
    ),
    GuideSection(
        "2", "Why messages and time are two different things",
        listOf(
            "Message counts only grow while the chat is closed — if you are sitting in the chat, the system never posts a notification. It measures what arrives at you.",
            "Time in chat only grows while you have the chat open. It measures attention you chose to give. Add the two together and you get the whole picture."
        )
    ),
    GuideSection(
        "3", "Date range",
        listOf(
            "The date bar at the top of each page sets the range: a day, a week, a custom range, or everything. Swiping left and right also moves to the previous day or week.",
            "Once you move away from now, a Today or This week button appears to jump back; today is outlined in the calendar.",
            "Tap the date to open the calendar, then swipe sideways to change month instead of tapping the arrows. Days with records are bold with a dot; empty days are faded but still tappable.",
            "Common words follow the date filter. Days you chat always shows the last few months."
        )
    ),
    GuideSection(
        "4", "Contacts, merging and names",
        listOf(
            "The same person on two apps starts out as two separate contacts. Open a contact → Accounts & names to link the other accounts to this person, and the statistics are counted together from then on.",
            "Accounts & names shows every account linked to this person. Pick one and tap Use this name, or tap the blue ✎ Custom name next to the display name and type your own. Renaming only affects this app — it never touches LINE or Instagram.",
            "If an account name is cut off, long-press (or tap) it to see the whole thing, and again to collapse it.",
            "＋ Link another account to this person lets you tick several at once; the button then reads Link N. There is a Select all above it, scoped to the search results — type a few characters to narrow it down first, then select all. After linking, the name of the person you are looking at is the one that stays.",
            "Linked the wrong one? Unlink turns it back into a separate contact and its records go with it. Nothing is lost.",
            "The line on the card that reads Merged N accounts › opens the same screen. Long-press a contact to select several and tag, merge or delete them in one go.",
            "The tick boxes appear when you long-press a contact card; Done on the right of the action bar puts them away (so does the back button).",
            "After selecting several, Merge asks which name to keep and merges the rest into it. Merging is not deleting — the other names become accounts under that person and their records follow. If you get it wrong, unlink them one by one in Accounts & names, or use Undo in Settings to roll the whole batch back."
        )
    ),
    GuideSection(
        "5", "Tags and system notices",
        listOf(
            "The tag row on the Contacts page shows how many people are in each tag; tap one to see only those. All excludes system notices.",
            "Likes, followers and pushes are not people, so they are filed under System notice and left out of the rankings and statistics. The counters under Threads and Instagram posts (Like 92, Repost 1.2K) count as well. The notice card on the Contacts page lets you confirm them one by one: mark as system notice, delete, or confirm it really is a person and stop being asked. Settings → Data → Clean up noise handles them in bulk.",
            "LINE's search page is no longer mistaken for a chat. The top of that page is the search box, and whatever you typed used to be picked up as the title, turning into a contact called something like \"tw\". Text inside an input box is now never treated as a title.",
            "Instagram's story interface (archive, thumbnails, posting date, screenshot saved) and \"[account] N new likes\" are no longer collected as contacts either.",
            "Opening a Threads or Instagram post to read it is not recorded as a chat. That screen has a row of like, comment and repost buttons, which is how the app knows. Direct messages are unaffected.",
            "Scrolling a feed no longer turns post text into a contact: when like, comment and repost buttons appear together, the app knows it is a feed rather than a chat. Separately, a name that reads like a whole sentence (long, with full stops, entirely conversational) is filed under System notice; if that is wrong, choose Confirm it's a person on the notice card and it is left alone.",
            "Deleting these sources does not help — the next push recreates them. When deleting a contact you can tick Also add to the never-record list, and they will not be recorded again.",
            "The never-record list matches the shape of a name, not the exact string: digits are wildcards. Block \"34 likes\" and \"35 likes\" goes with it, so you never have to block the same thing twice. Everything other than the digits must match exactly, so \"Sam · 12:03\" will not catch \"Sam\" — and a phone number, being all digits, is matched exactly.",
            "Unsorted is the dashed outline: not filed yet. Only once contacts are tagged does the chart show which kind of relationship your time goes to."
        )
    ),
    GuideSection(
        "6", "Calls",
        listOf(
            "Missed calls come from notifications.",
            "Calls in LINE, Messenger and similar apps: the time from the ongoing-call notification appearing to disappearing is recorded as the call length. Some apps and phones never post that notification, in which case there is no duration.",
            "Missed calls record who called. When the notification does not say, the list shows Caller not shown.",
            "The phone's own dialler: once connected, the system posts a persistent in-call notification, and the time from its appearance to its disappearance is the duration. The ringing before it is not counted, though a notification that lingers a few seconds after hanging up will add a few seconds.",
            "Calls shows the total count at the top, with a bar split into incoming, outgoing, missed and direction unknown. Tap the total or any of the labels to see who the calls were with.",
            "In Browse records, a call row says Incoming or Outgoing: an incoming call rings first and an outgoing one does not, which is how they are told apart. When it cannot be determined, the row just says Call."
        )
    ),
    GuideSection(
        "7", "Charts and colours",
        listOf(
            "Tap or long-press any bar, cell or pie slice to see the number behind it; long-pressing a pie slice shows which people are in it.",
            "Settings → Appearance lets you follow the system, or force light or dark. Dark mode only changes the background and text — chart colours are unaffected.",
            "☰ Arrange, to the right of the date bar on the Overview page, reorders the sections and hides the ones you never look at. The Insights page has its own. Hidden sections are only hidden — the data is still there, and Reset brings them all back.",
            "In the brand block at the bottom of Settings, 壽星日 · Bandary · RelateStats are all tappable and open in your browser (the first is a website, the other two are Play Store pages).",
            "About, at the very bottom of Settings, has three rows. Version opens the release notes, which also hold Check for updates (it asks the Play Store, and downloads in the background inside the app if there is one) and Copy device info (paste it straight into a bug report). The other two are Contact us, which opens your mail app, and Buy me a coffee. When a newer version is live, the Version row says so on its own.",
            "A new version will not normally interrupt you. The Google Play update prompt only appears for important updates, or when the version you have is more than a month old; each new version is only offered once, and tapping Later ends it. When one is live, the Settings → About → Version row quietly says so — no dialog. Tap it and Check for updates asks the Play Store and tells you either that you are up to date or that vX is available; updating downloads in the background and only then asks whether to restart.",
            "After the prompt the download happens in the background, the app keeps working, and you are only asked about restarting once it is ready. ⚠️  That asks the Play Store app on your phone — RelateStats is not going online, it has no internet permission. Only copies installed from the Play Store see this prompt.",
            "Nor does every update pop up a summary; only the larger ones do. What changed in each version is always in Settings → About → Version & updates.",
            "About → Buy me a coffee opens a sponsorship page; the coffee supports the author. This app is free and has no paid features — it works exactly the same whether you buy one or not.",
            "Settings → Share with a friend uses the system share sheet to send a short introduction and the Play Store link. To share your own result, tap Make a share image on Overview: it puts the share of each relationship, the hours you chat, your top app and other highlights into one picture. There are four templates (Bubbles, Blocks, Clock and Receipt), in 16:9 or 4:3, portrait or landscape, and you choose what goes on it. It appears once some contacts are tagged, and you can hide the card from the same list you use to reorder sections.",
            "Calls on the Overview page shows the total number and total duration. Tap See who or any direction label, and each person in the list has a Length of each call section you can expand, listing the time, direction and seconds of every call (the last 30 only). Missed calls have no duration; connected calls with no duration say so rather than showing 0s.",
            "Settings → Request a feature opens a Google Form in your browser; whatever you send goes straight onto the developer's list.",
            "Settings → See everyone's wishes opens the public wish board. ⚠️  What you send appears there immediately, so never put anyone's real name or contact details in a wish.",
            "Scroll to the bottom of Settings for the 小數據所 brand block: three tools by the same person (壽星日, Bandary, RelateStats), the contact address and the version number. The links are handed to your browser; the app itself has no internet permission. Tapping the address opens your mail app, or copies it if you have none.",
            "Once 20 regular contacts are still unsorted, the app sends one reminder to go and sort them (at most once a day; turn it off under Settings → Notifications → Unsorted reminder). Sorting is not about tidiness — it is what makes the relationship chart mean anything. Leave everyone unsorted and the chart only tells you your time goes to Unsorted.",
            "Turn on Settings → Notifications → Nightly recap and a Notification time row appears below it (9:00 PM by default; minutes are limited to 00/15/30/45). It actually arrives within the hour after that time — the system picks a power-efficient moment rather than firing on the dot.",
            "Settings → Chart & tag colours offers five palettes, which change charts, tags, buttons and links together; the background, text and app icon stay as they are.",
            "Tap your social type to see every type and how it is decided."
        )
    ),
    GuideSection(
        "8", "Common words",
        listOf(
            "Only word counts are kept — never the text of a message. Auto-generated phrases (sent a sticker, replied to a story and so on) and contact names are excluded.",
            "Tap a word to see who sent it. That data only started being recorded in v3.20, so older words have no senders.",
            "Common words follow the date filter above: choose this week and you see this week's words. The small tag on the card says which range is being counted.",
            "Day-by-day counting only started in 1.0.14 and keeps the last 90 days. Pick an earlier range and the card tells you the date it actually starts from; switch the filter to All to see everything ever counted.",
            "The sender section is an all-time total and ignores the date filter, so its numbers will not match the ones above. That is expected, and the card says so."
        )
    ),
    GuideSection(
        "9", "Nightly recap",
        listOf(
            "A notification arrives at the time you set (9:00 PM by default, changed under Settings → Notifications → Nightly recap → Notification time). Opening it shows a summary first: one line comparing today with yesterday, then the five people you chatted with most (each avatar takes the colour of their relationship tag), then the tag breakdown of who you talked to, the rhythm chart of when you chatted most, and last the three number cards for messages, people and time (with ▲▼ against yesterday).",
            "Under the first name there is sometimes one small line telling you what was different about today: one person took most of it, someone you had not talked to all week, several days in a row with the same person, everything happening after 6 PM, more or fewer people than usual. Only one line a day, whichever is furthest from normal — and nothing at all on an ordinary day, because a line you see every day stops meaning anything.",
            "Closing the summary (✕ or See the full report) takes you to that day on the Insights page. Nothing is sent on a day with no activity, and you can turn it off under Settings → Notifications.",
            "You do not have to wait for it: Daily report at the top of the screen opens today's report any time, the ‹ › arrows beside the date walk back through previous days, and Today jumps back.",
            "If the system switches off the accessibility service, a separate notification tells you to turn it back on."
        )
    ),
    GuideSection(
        "10", "Deleting, restoring and backup",
        listOf(
            "Settings → Erase data only removes records (messages, time, calls). Tags, merged accounts, renamed contacts and common words are untouched. Before anything is deleted you get a list and can untick people one by one.",
            "Deleted records go to Recently deleted for 7 days, where you can search them, restore everything, or restore just one person.",
            "Records live on this phone only. Go to Settings → Data → Backup & restore, tap ☁ Link Google Drive and choose Drive as the location (with several Google accounts on the phone, each Drive entry on the left shows its account underneath). Once linked you can see where the backup is, which account holds it (tap Set account to note it yourself if it cannot be detected), and when it last ran; Open backup file opens it in Drive, and the schedule can be daily, every 3 days, weekly or off. Back up now works at any time.",
            "Moving to a new phone: install the app, tap Restore from file and pick that backup from Drive. If you never linked Drive, use Save to file before you switch. If the cloud backup fails twice in a row you get a notification, and the backup page shows since when; tap Change location and choose it again to get it going.",
            "There is one more layer you never switched on: Android itself syncs this app's settings, relationship tags, merged accounts, never-record list and common words to your own Google account, so they come back on their own after a new phone or a reinstall. Records are not included — those travel in the backup file above. To stop it, turn off Settings → Google → Backup on your phone; it is a system-wide switch, so your other apps go with it.",
            "Restoring merges with what is already here: records from the backup come back, anything recorded on this phone since the backup is kept, and duplicates are only counted once.",
            "Before notification access, the accessibility service or usage access is turned on, the app explains what it reads. The full text is under Settings → Privacy policy.",
            "You do not have to grant any of them — the app still works, you just lose that data. Decline twice on the explanation screen and the reminder shrinks to one line of small text."
        )
    )
)

/**
 * 常見問題。跟 USER_GUIDE 分開放：說明是「這個 App 怎麼運作」，
 * 常見問題是「東西不對的時候怎麼辦」，兩者的查閱時機完全不同。
 */
val USER_FAQ = listOf(
    "無障礙服務要怎麼開？進去找不到開關。" to
        "系統的無障礙頁（三星叫「協助工具」）不會直接列出 App，要先往下點「已安裝的應用程式」（有些機型叫「已下載的應用程式」或「已安裝的服務」），" +
        "在裡面找到「RelateStats 停留時間監測」點進去，把最上面的開關打開，再按系統跳出來的「允許」。" +
        "從「設定 → 服務」點進去時 App 會先把這幾步列出來，跳過去的時候也會再提示一次。",
    "無障礙清單裡有兩個「RelateStats 停留時間監測」，要開哪一個？" to
        "帶「（開發版）」的那個是開發測試用的版本，正式版沒有括號 —— 要開的是沒有括號的那個。" +
        "兩個都裝著的時候如果開錯，正式版就不會記錄任何停留時間。不需要開發版的話把它解除安裝就不會再看到。",
    "一直跳「還沒分類」的提醒，很煩。" to
        "到「設定 → 偏好 → 未分類提醒」關掉就不會再出現。它本來就有節制：要累積到 20 位常聊的人沒分類才會發，" +
        "而且最多一天一次；分掉幾個人讓數量低於 20，它自己就不會再來。分類只影響「關係分布」那類依標籤拆開的統計，不分也不會少記任何資料。",
    "許願區的願望會自動傳出去嗎？" to
        "不會。App 沒有網路權限，不可能自己把任何東西傳出去。要送出有兩條路，都得你自己動手：" +
        "按「寄出」是把內容寫進你自己郵件 App 的草稿，看得到、要不要寄由你決定；或是用瀏覽器打開公開的許願板自己填。" +
        "願望清單本身只留在這支手機，和你自己帳號裡的系統備份。",
    "可以在 App 裡按一下就同意權限嗎？" to
        "不行。通知存取與無障礙服務是 Android 的特殊權限，規定只能在系統設定裡由你親手打開，" +
        "沒有任何方式可以讓 App 自己要到。App 能做的是把你送到正確的那一頁，並把要按的步驟列出來。",
    "一定要三項權限都開嗎？" to
        "不用。只開「通知存取」就有訊息數、排行和聊天時段。" +
        "想看在哪個聊天室待多久，再開「無障礙服務」；想看聊天佔手機使用時間多少，再開「使用紀錄存取」。隨時可以到「設定 → 服務」開。",
    "停留時間都是 0，怎麼辦？" to
        "多半是無障礙服務被關掉了。Android 每次重新安裝 App 都會自動停用它，需要手動重開。" +
        "到「設定 → 服務」把「停留時間偵測」打開；服務被關掉時 App 也會發通知提醒。",
    "LINE 通話的時間有算嗎？" to
        "有。LINE、Messenger 等 App 通話時會掛一則「通話中」通知，從它出現到消失的時間就記成通話長度。" +
        "有。手機原生電話也一樣，接通後的通話中通知消失時就算出秒數。少數 App 或機型不會掛這則通知，那就拿不到秒數。",
    "合併錯人了，怎麼拆開？" to
        "點那位聯絡人 →「帳號與名稱」，在綁錯的帳號旁按「取消綁定」。它會變回獨立的聯絡人，紀錄跟著它走，不會遺失。",
    "合併後想用另一個名字？" to
        "同樣在「帳號與名稱」裡，挑一個帳號按「用這個名字」，或按顯示名稱旁的藍色「✎ 自訂暱稱」自己打。" +
        "帳號名稱被切掉分不出來時，長按名字可以看全名。",
    "為什麼有一堆不是人的「聯絡人」？" to
        "讚、追蹤者、推播這類通知也會被系統送出來，名稱還會把數字寫進去，所以同一種通知會被拆成很多筆。" +
        "聯絡人頁的提醒卡點開可以逐筆確認。不要用刪除的 —— 對方下次推播就會重建。",
    "清除資料會不會把標籤跟合併也刪掉？" to
        "不會。清除資料只刪互動紀錄，標籤、合併的帳號、改過的名稱、常用詞都保留。刪掉的紀錄會進「最近刪除」保留 7 天。",
    "刪錯了可以救回來嗎？" to
        "可以。到「設定 → 最近刪除」，保留 7 天，可以整批還原，也可以只還原其中一個人。",
    "換手機資料會跟著走嗎？" to
        "先綁定雲端備份：「設定 → 備份 → 備份與還原 → ☁ 綁定 Google 雲端硬碟」，之後依你設定的週期自動更新（預設每天）。" +
        "新手機裝好 App 後按「從檔案還原」，到雲端硬碟選那份備份檔。沒綁定的話，換機前請手動「存成檔案」。",
    "App 會把我的資料傳出去嗎？" to
        "不會。App 沒有網路權限，無法把任何資料傳出手機，開發者也看不到。" +
        "會離開手機的只有兩種備份，而且都是送到你自己的 Google 帳號：一個是你自己綁定的雲端備份，備份檔由 Google 雲端硬碟 App 上傳；" +
        "另一個是 Android 系統自己做的備份，會同步設定、關係標籤、合併的帳號與常用詞，互動紀錄不在裡面，可以在手機的「設定 → Google → 備份」關掉。",
    "常用詞為什麼看不到是誰傳的？" to
        "發話者是 v3.20 之後才開始記錄的。之前累積的詞沒有這份資料，新收到的訊息才會有。",
    "怎麼知道是誰打給我的？" to
        "到總覽的「通話統計」，點「對方打來」或「未接」，會列出這段期間打給你的人與通數；" +
        "點「我打出去」則是你主動打給誰。要看每一通的時間，到「設定 → 逐筆檢視紀錄」。",
    "為什麼只看得到別人打給我的電話？" to
        "很舊的版本只認得未接來電的通知，所以自己打出去的不會被記錄。現在只要通話中會掛常駐通知（LINE、Messenger 與手機原生電話都會），" +
        "打出去的也會記下來，通話統計裡可以看到「對方打來」與「我打出去」各幾通。判斷方式是：對方打來一定先跳一則鈴響通知，我自己撥出去只有「通話中」。" +
        "舊紀錄補不回來，會算在「分不出方向」；另外通話當下如果通知服務剛好在重啟，沒看到誰先響，那一通也會算在那裡。",
    "LINE 群組被當成個人了？" to
        "LINE 的群組通知常常沒有帶群組標記，App 會用「對話名稱跟發言人不同」「名稱後面有人數」來判斷，還是可能漏掉。" +
        "長按那個聯絡人 →「改成群組聊天室」即可，之後這個名稱的所有紀錄都算群組；判斷錯成群組的也能用同一處改回個人。",
    "想截圖分享，但不想露出朋友的名字？" to
        "到「設定 → 偏好」打開「截圖模式」，所有聯絡人名字會換成假名字，數字與圖表不變。" +
        "只改畫面、不改資料；開啟期間暫停編輯聯絡人，重開 App 會自動關閉。" +
        "只想分享比例的話，用概況的「做成分享圖」更快，圖上本來就沒有名字。",
    "想回報問題或給建議？" to
        "到「設定 → 意見回饋」，選類型、寫幾句話，App 會把手機型號、Android 版本與 App 版本一起帶進郵件草稿，" +
        "用你自己的郵件 App 寄給開發者。不會附上你的聊天紀錄或任何統計資料。",
    "每次打開都要先看那個開場畫面嗎？" to
        "點畫面任何一個地方就跳過。它只有大約一秒，而且一次啟動只播一次 —— 轉螢幕、切深淺色、從設定頁回來都不會再播。" +
        "如果你在手機的開發者選項把動畫比例關成 0，或開了無障礙的「移除動畫」，它完全不會出現。",
    "晚上沒收到回顧通知？" to
        "今天沒有跟真人的互動就不會發。另外請確認通知權限有開，並把本 App 從省電限制中排除，否則系統可能延後或擋掉。"
)

/**
 * 英文版常見問題。
 * ⚠️ 跟 USER_FAQ 的題數與順序要一致，改中文版時一起改。
 */
val USER_FAQ_EN = listOf(
    "How do I turn on the accessibility service? I can't find the switch." to
        "The system's accessibility page (Samsung calls it Accessibility) doesn't list apps directly. Scroll down and tap Installed apps " +
        "(some phones say Downloaded apps or Installed services), find RelateStats chat-time monitor, open it, turn on the switch at the top, " +
        "then tap Allow in the system dialog. Going in via Settings → Services lists these steps first and reminds you again once you arrive.",
    "There are two \"RelateStats chat-time monitor\" entries. Which one?" to
        "The one marked (Dev) is a development build; the real one has no suffix — turn on the one without brackets. " +
        "With both installed, turning on the wrong one means the real app records no chat time at all. Uninstall the dev build and it disappears.",
    "The \"still unsorted\" reminder keeps bugging me." to
        "Turn it off under Settings → Notifications → Unsorted reminder. It is already restrained: it only fires once 20 regular contacts are unsorted, " +
        "and at most once a day. Sort a few so the count drops below 20 and it stops on its own. Sorting only affects tag-based breakdowns — " +
        "nothing is recorded any less if you never sort.",
    "Does the app send my wishes automatically?" to
        "No. The app has no internet permission, so it cannot send anything on its own. There are two ways to send one, and both are yours to take: " +
        "Send writes the text into a draft in your own mail app, where you can read it and decide; or the public wish board opens in your browser and you fill it in there. " +
        "The wish list itself stays on this phone and in your own account's system backup.",
    "Can I grant the permissions from inside the app?" to
        "No. Notification access and the accessibility service are special Android permissions that, by design, can only be switched on by you in system settings. " +
        "No app can request them for you. All this app can do is take you to the right page and list the steps.",
    "Do I have to turn on all three permissions?" to
        "No. Notification access alone gives you message counts, the ranking and when you chat. " +
        "Add the Accessibility service to see how long you spend in each chat, and Usage access to see how much of your screen time is chatting. You can turn them on any time under Settings → Services.",
    "Time in chat is always 0. What now?" to
        "Usually the accessibility service has been switched off. Android disables it every time the app is reinstalled, and it has to be turned back on by hand. " +
        "Go to Settings → Services and turn on chat-time detection; the app also sends a notification when the service is switched off.",
    "Are LINE calls counted?" to
        "Yes. LINE, Messenger and similar apps post an ongoing-call notification, and the time from its appearance to its disappearance is the call length. " +
        "The phone's own dialler works the same way. A few apps and phones never post that notification, and then there is no duration.",
    "I merged the wrong person. How do I undo it?" to
        "Open that contact → Accounts & names and tap Unlink next to the wrong account. It becomes a separate contact again and its records go with it.",
    "I want a different name after merging." to
        "Same screen: pick an account and tap Use this name, or tap the blue ✎ Custom name next to the display name and type your own. " +
        "If an account name is cut off, long-press it to see the whole thing.",
    "Why are there so many \"contacts\" that aren't people?" to
        "Likes, followers and pushes arrive as notifications too, and their names often contain numbers, so one kind of notice splits into many entries. " +
        "The notice card on the Contacts page lets you confirm them one by one. Don't just delete them — the next push recreates them.",
    "Does erasing data also remove my tags and merges?" to
        "No. Erasing only removes records. Tags, merged accounts, renamed contacts and common words are all kept. Deleted records sit in Recently deleted for 7 days.",
    "I deleted something by mistake. Can I get it back?" to
        "Yes. Settings → Recently deleted keeps them for 7 days; restore everything or just one person.",
    "Will my data follow me to a new phone?" to
        "Link a cloud backup first: Settings → Data → Backup & restore → ☁ Link Google Drive. After that it updates on the schedule you set (daily by default). " +
        "On the new phone, install the app and tap Restore from file, then pick that backup in Drive. Without a link, use Save to file before you switch.",
    "Does the app send my data anywhere?" to
        "No. It has no internet permission, so nothing can leave the phone and the developer cannot see any of it. " +
        "Only backups leave, and both go to your own Google account: the cloud backup you link yourself, which the Google Drive app uploads, " +
        "and Android's own system backup, which syncs settings, relationship tags, merged accounts and common words — not your records. Turn that one off under Settings → Google → Backup.",
    "Why can't I see who sent a common word?" to
        "Senders have only been recorded since v3.20. Words counted before that have no sender data; newly received messages do.",
    "How do I see who called me?" to
        "On the Overview page, open Calls and tap Incoming or Missed to list who called you and how often; " +
        "Outgoing shows who you called. For the time of each individual call, use Settings → Browse records.",
    "Why do I only see calls other people made to me?" to
        "Much older versions only recognised missed-call notifications, so outgoing calls were never recorded. Now any call that posts an ongoing notification " +
        "(LINE, Messenger and the phone's own dialler all do) is recorded in both directions, and Calls shows how many were incoming and how many outgoing. " +
        "The tell is that an incoming call always posts a ringing notification first, while a call you place only ever shows \"on a call\". " +
        "Old records cannot be recovered and count as direction unknown, as does any call that happened while the notification service was restarting.",
    "A LINE group is being treated as one person." to
        "LINE group notifications often carry no group marker, so the app guesses from \"the conversation name differs from the speaker\" and \"the name has a member count after it\" — " +
        "which can still miss. Long-press that contact → Change to group chat, and every record under that name counts as a group from then on. The same place changes it back.",
    "I want to share a screenshot without showing my friends' names." to
        "Turn on Screenshot mode under Settings → Preferences. Every contact name is replaced with a fake one; the numbers and charts stay real. " +
        "It only changes the display, never the data; editing contacts is paused while it is on, and restarting the app turns it off. " +
        "If you only want to share percentages, Make a share image on Overview is quicker: it never has names on it.",
    "How do I report a problem or suggest something?" to
        "Settings → Feedback & wishes → Report a problem. Pick a type, write a few lines, and the app adds your phone model, Android version and app version " +
        "to a draft in your own mail app. Your chats and statistics are never attached.",
    "Do I have to sit through the opening screen every time?" to
        "Tap anywhere to skip it. It lasts about a second and plays once per launch — rotating the screen, switching light and dark, or coming back from Settings will not replay it. " +
        "If you set the animation scale to 0 in developer options, or turned on Remove animations in accessibility, it never appears at all.",
    "No recap notification in the evening?" to
        "Nothing is sent on a day with no activity with real people. Otherwise, check that notifications are allowed and exclude the app from battery optimisation, " +
        "or the system may delay or block it."
)

/**
 * 說明與常見問題照語言切換。
 * ⚠️ 用 get() 不要用 val：L.lang 是 Compose 的 state，
 *    存成 val 會在第一次讀取時定住，切語言不會變。
 */
val guideSections: List<GuideSection> get() = if (L.isEn) USER_GUIDE_EN else USER_GUIDE
val faqItems: List<Pair<String, String>> get() = if (L.isEn) USER_FAQ_EN else USER_FAQ

/** 說明頁裡可展開的一段 */
@Composable
private fun GuideExpandable(no: String, title: String, body: @Composable ColumnScope.() -> Unit) {
    var open by rememberSaveable(no + title) { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                .clickable { open = !open }
                .padding(vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (no.isNotBlank()) {
                Text(no, fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextTertiary,
                    maxLines = 1, softWrap = false, modifier = Modifier.widthIn(min = 20.dp))
            }
            Text(title, fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                lineHeight = 20.sp, modifier = Modifier.weight(1f).padding(end = 8.dp))
            Text(if (open) "\u2013" else "+", fontSize = T.Title, fontWeight = FontWeight.Bold,
                color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
        }
        if (open) {
            Column(modifier = Modifier.fillMaxWidth().padding(start = if (no.isBlank()) 0.dp else 20.dp, bottom = 10.dp)) { body() }
        }
    }
}

/**
 * 使用說明（整頁）。
 *
 * ⚠️ 這裡以前是 AlertDialog。八個章節塞進一個彈窗，內容被壓在 460dp 的框裡，
 *    大字體下一次只看得到一段，而且看不到「總共有哪些主題」。
 *    改成整頁 + 每段預設收合：一眼掃完所有標題，要看哪段再展開。
 * ⚠️ 展開狀態用 rememberSaveable：翻到一半轉螢幕或被系統回收，不該全部收回去。
 */
@Composable
fun UserGuideScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
        Row(
            modifier = Modifier.fillMaxWidth().background(AppColors.Surface)
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("\u2039", fontSize = 24.sp, color = AppColors.TextPrimary, maxLines = 1, softWrap = false,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onBack() }
                    .padding(horizontal = 12.dp, vertical = 2.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(L.t("使用說明", "User guide"), fontWeight = FontWeight.Black, fontSize = 18.sp,
                    letterSpacing = (-0.3).sp, color = AppColors.TextPrimary)
                Text("RelateStats v$APP_VERSION", fontSize = T.Micro, color = AppColors.TextTertiary)
            }
        }
        HorizontalDivider(color = AppColors.BorderLight)

        LazyColumn(
            contentPadding = PaddingValues(D.Gutter),
            verticalArrangement = Arrangement.spacedBy(D.Gap)
        ) {
            item {
                Text(L.t("常見問題", "FAQ"), fontSize = T.Title, fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary, modifier = Modifier.padding(top = 2.dp, bottom = 2.dp))
            }
            item {
                SettingsCard {
                    faqItems.forEachIndexed { i, (q, a) ->
                        if (i > 0) SettingsDivider()
                        Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                            GuideExpandable("", q) {
                                Text(a, fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 19.sp)
                            }
                        }
                    }
                }
            }
            item {
                Text(L.t("運作原理", "How it works"), fontSize = T.Title, fontWeight = FontWeight.Bold,
                    color = AppColors.TextPrimary, modifier = Modifier.padding(top = 10.dp, bottom = 2.dp))
            }
            item {
                SettingsCard {
                    guideSections.forEachIndexed { i, sec ->
                        if (i > 0) SettingsDivider()
                        Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                            GuideExpandable(sec.no, sec.title) {
                                sec.paragraphs.forEach { p ->
                                    Text(p, fontSize = T.Label, color = AppColors.TextSecondary,
                                        lineHeight = 19.sp, modifier = Modifier.padding(bottom = 6.dp))
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun UserGuideDialog(onDismiss: () -> Unit) {
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("使用說明", "User guide"), fontWeight = FontWeight.Black, fontSize = 18.sp,
                    letterSpacing = (-0.3).sp, color = AppColors.TextPrimary)
                Text("RelateStats v$APP_VERSION",
                    fontSize = T.Micro, color = AppColors.TextTertiary)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 460.dp)) {
                itemsIndexed(guideSections, key = { _, sec -> sec.no }) { idx, sec ->
                    if (idx > 0) {
                        HorizontalDivider(color = AppColors.BorderLight,
                            modifier = Modifier.padding(vertical = 14.dp))
                    }
                    Row(verticalAlignment = Alignment.Top) {
                        Text(sec.no, fontSize = T.Label, fontWeight = FontWeight.Black,
                            color = AppColors.TextTertiary, maxLines = 1, softWrap = false,
                            modifier = Modifier.widthIn(min = 18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sec.title, fontSize = T.Body, fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary, lineHeight = 20.sp)
                            sec.paragraphs.forEach { p ->
                                Text(p, fontSize = T.Label, color = AppColors.TextSecondary,
                                    lineHeight = 19.sp, modifier = Modifier.padding(top = 6.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)) { Text(L.t("關閉", "Close")) }
        }
    )
}

/** 最近刪除：保留 7 天，可個別還原或立刻永久刪除 */
@Composable
fun TrashDialog(viewModel: RelateViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var batches by remember { mutableStateOf(viewModel.listTrash()) }
    val undoAvailable by viewModel.undoAvailable.collectAsState()
    val undoLabel by viewModel.undoLabel.collectAsState()
    LaunchedEffect(Unit) { viewModel.refreshUndoState() }
    val fmt = remember { SimpleDateFormat("M/d HH:mm", Locale.US) }
    val now = System.currentTimeMillis()
    var query by remember { mutableStateOf("") }
    // ⚠️ 搜尋時才把每一批的內容讀進來。垃圾桶最多只留 7 天，批次數量有限，
    //    但一批可能上千筆，沒在搜尋就不要讀。
    val searching = query.isNotBlank()
    var pendingPurge by remember { mutableStateOf<DataRepository.TrashBatch?>(null) }
    val allDetail = remember(batches, searching) {
        if (searching) batches.associate { it.file to viewModel.peekTrash(it.file) } else emptyMap()
    }

    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(L.t("最近刪除", "Recently deleted"), fontWeight = FontWeight.Bold, fontSize = T.Title, color = AppColors.TextPrimary)
                Text(L.t("保留 7 天後自動永久移除　·　可整批或單獨還原某個人", "Kept 7 days, then removed for good　·　restore all or one person"),
                    fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 16.sp)
            }
        },
        text = {
            Column {
            // 「復原上一次刪除」跟垃圾桶是同一件事的兩種粒度（整批快照 vs 逐批檔案），
            // 分散在兩個地方使用者根本找不到。跟 Windows 一樣統一收在這裡。
            if (undoAvailable) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                        .background(AppColors.FamilyBg, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("復原上一次操作", "Undo last action"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.FamilyText,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(undoLabel.ifBlank { L.t("回到最近一次刪除之前", "Back to before the last delete") }, fontSize = T.Micro,
                            color = AppColors.FamilyText.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(L.t("復原", "Undo"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.OnTint,
                        maxLines = 1, softWrap = false,
                        modifier = Modifier.clip(RoundedCornerShape(6.dp))
                            .background(AppColors.FamilyText)
                            .clickable {
                                val ok = viewModel.undoLastDestructive()
                                Toast.makeText(context, if (ok) L.t("已復原", "Restored") else L.t("復原失敗，快照可能已失效", "Undo failed — the snapshot may be gone"), Toast.LENGTH_SHORT).show()
                                batches = viewModel.listTrash()
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
            if (batches.isEmpty()) {
                Text(L.t("目前沒有可還原的紀錄。", "Nothing to restore."), fontSize = T.Body, color = AppColors.TextSecondary)
            } else {
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    placeholder = { Text(L.t("搜尋刪掉的對象…", "Search deleted contacts…"), fontSize = T.Label) },
                    singleLine = true,
                    textStyle = TextStyle(fontSize = T.Body),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.BrandPrimary,
                        unfocusedBorderColor = AppColors.BorderLight
                    )
                )
                // 搜尋時只留下「批次名稱命中」或「裡面有人命中」的批次
                val shown = if (!searching) batches else batches.filter { b ->
                    b.label.contains(query, true) ||
                        allDetail[b.file].orEmpty().any { it.first.contains(query, true) }
                }
                if (shown.isEmpty()) {
                    Text(L.t("找不到「$query」", "No results for \"$query\""), fontSize = T.Body, color = AppColors.TextSecondary,
                        modifier = Modifier.padding(vertical = 16.dp))
                }
                LazyColumn(modifier = Modifier.heightIn(max = 380.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(shown, key = { it.file }) { b ->
                        val daysLeft = (7 - ((now - b.deletedAt) / 86_400_000L)).coerceAtLeast(0L)
                        // 展開才去讀檔：一批可能上千筆，全部先讀會拖慢開啟
                        var expanded by remember(b.file) { mutableStateOf(false) }
                        // 搜尋中一律展開，並且只顯示命中的對象 —— 不然搜到了還要自己點開找
                        val open = expanded || searching
                        val detail = remember(b.file, open, query, batches) {
                            when {
                                searching -> allDetail[b.file].orEmpty().filter { it.first.contains(query, true) }
                                expanded -> viewModel.peekTrash(b.file)
                                else -> emptyList()
                            }
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .background(AppColors.Background, RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                                    .clickable { expanded = !expanded },
                                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(b.label, fontSize = T.Body, fontWeight = FontWeight.Bold,
                                    color = AppColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f))
                                Text(L.t("${b.count} 筆", "${b.count} records"), fontSize = T.Label, fontWeight = FontWeight.Bold,
                                    color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (open) "▲" else "▼", fontSize = T.Micro, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                            }
                            Text(fmt.format(Date(b.deletedAt)) + L.t(" 刪除　·　剩 $daysLeft 天", " deleted　·　$daysLeft days left"),
                                fontSize = T.Micro, color = AppColors.TextTertiary)
                            if (open) {
                                Spacer(modifier = Modifier.height(6.dp))
                                if (detail.isEmpty()) {
                                    Text(if (searching) L.t("這一批裡沒有符合的對象", "Nothing matches in this batch") else L.t("讀不到這一批的內容（檔案可能已損毀）", "Can't read this batch — the file may be damaged"),
                                        fontSize = T.Micro, color = AppColors.TextTertiary)
                                } else {
                                    detail.take(30).forEach { (name, cnt, span) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                                Text(name, fontSize = T.Label, color = AppColors.TextPrimary,
                                                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(L.t("$span　·　$cnt 筆", "$span　·　$cnt records"), fontSize = T.Micro,
                                                    color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                                            }
                                            // 單獨還原這個人：整批還原常常會把不想要的一起帶回來
                                            Text(L.t("還原", "Restore"), fontSize = T.Micro, fontWeight = FontWeight.Bold,
                                                color = AppColors.ActiveBlue, maxLines = 1, softWrap = false,
                                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                                    .background(AppColors.ActiveBlue.copy(alpha = 0.12f))
                                                    .clickable {
                                                        val n = viewModel.restoreTrashNames(b.file, setOf(name))
                                                        batches = viewModel.listTrash()
                                                        Toast.makeText(context, L.t("已還原「$name」$n 筆", "\"$name\" restored — $n records"), Toast.LENGTH_SHORT).show()
                                                    }
                                                    .padding(horizontal = 9.dp, vertical = 5.dp))
                                        }
                                    }
                                    if (detail.size > 30) {
                                        Text(L.t("＋其他 ${detail.size - 30} 位", "＋${detail.size - 30} more"), fontSize = T.Micro, color = AppColors.TextTertiary)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier.weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AppColors.ActiveBlue.copy(alpha = 0.12f))
                                        .clickable {
                                            val n = viewModel.restoreTrash(b.file)
                                            batches = viewModel.listTrash()
                                            Toast.makeText(context, L.t("已還原 $n 筆", "$n records restored"), Toast.LENGTH_SHORT).show()
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(L.t("整批還原", "Restore all"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue, maxLines = 1, softWrap = false)
                                }
                                Box(
                                    modifier = Modifier.weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AppColors.Background)
                                        .border(1.dp, AppColors.BorderLight, RoundedCornerShape(8.dp))
                                        // ⚠️ 這一顆是真的救不回來了，必須二次確認並寫明刪的是什麼
                                        .clickable { pendingPurge = b }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(L.t("永久刪除", "Delete forever"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.TextSecondary, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
    )

    pendingPurge?.let { b ->
        ConfirmDialog(
            title = L.t("永久刪除這一批", "Delete this batch forever"),
            message = L.t("「${b.label}」共 ${b.count} 筆會被永久移除，之後無法還原。", "All ${b.count} records under \"${b.label}\" will be removed for good and cannot be restored."),
            // ⚠️ remember 住：peekTrash 會讀檔，一批可能上千筆，不能每次重組都跑一遍
            details = remember(b.file) { viewModel.peekTrash(b.file).take(30).map { L.t("${it.first}　${it.third}　${it.second} 筆", "${it.first}　${it.third}　${it.second}") } },
            confirmLabel = L.t("永久刪除", "Delete forever"),
            onConfirm = {
                viewModel.purgeTrash(b.file)
                batches = viewModel.listTrash()
                pendingPurge = null
            },
            onDismiss = { pendingPurge = null }
        )
    }
}

@Composable
fun AdvancedDataManagerDialog(viewModel: RelateViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val weekStartDay by viewModel.weekStartDay.collectAsState()
    var pendingClearScope by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    // 選好範圍後先給預覽：標題、起、迄
    var previewRange by remember { mutableStateOf<Triple<String, Long, Long>?>(null) }

    fun scopeRange(scope: String, day: Long = System.currentTimeMillis()): Triple<String, Long, Long> = when (scope) {
        "TODAY" -> Triple(L.t("清除今日資料", "Clear today's data"), startOfDayMs(day), startOfDayMs(day) + 86_399_999L)
        "WEEK" -> Triple(
            L.t("清除本週資料", "Clear this week's data"),
            getStartOfWeekTimestamp(day, weekStartDay),
            getEndOfWeekTimestamp(day, weekStartDay)
        )
        "DAY" -> Triple(L.t("清除該日資料", "Clear that day's data"), startOfDayMs(day), startOfDayMs(day) + 86_399_999L)
        else -> Triple(L.t("清除全部的互動紀錄", "Clear all activity records"), 0L, Long.MAX_VALUE)
    }

    if (showDatePicker) {
        AlertDialog(
            containerColor = AppColors.Surface, onDismissRequest = { showDatePicker = false },
            title = { Text(L.t("請選擇要清除的日期", "Pick the dates to erase"), fontWeight = FontWeight.Bold) },
            text = {
                Box(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    // ⚠️ 以前點下去就直接刪，沒有任何確認。改成先進預覽。
                    MinimalCalendar(weekStartDay = weekStartDay, selectedTime = System.currentTimeMillis(), onDateSelected = { timestamp ->
                        previewRange = scopeRange("DAY", timestamp)
                        showDatePicker = false
                    })
                }
            },
            confirmButton = { TextButton(onClick = { showDatePicker = false }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    } else if (previewRange != null) {
        val (title, start, end) = previewRange!!
        val rows = remember(start, end) { viewModel.previewRange(start, end) }
        ClearPreviewDialog(
            title = title,
            rows = rows,
            onConfirm = { keep ->
                val n = viewModel.clearInteractionsInRange(start, end, keep)
                Toast.makeText(context, L.t("已刪除 $n 筆（可在設定頁復原）", "$n deleted (undo in Settings)"), Toast.LENGTH_SHORT).show()
                previewRange = null
                onDismiss()
            },
            onDismiss = { previewRange = null }
        )
    } else if (pendingClearScope != null) {
        LaunchedEffect(pendingClearScope) {
            previewRange = scopeRange(pendingClearScope!!)
            pendingClearScope = null
        }
    } else {
        AlertDialog(
            containerColor = AppColors.Surface, onDismissRequest = onDismiss,
            // ⚠️ 使用者不敢點的原因是「不知道會刪到什麼」。
            //    舊版寫「淨化」「徹底重置所有標籤與連線資料」—— 聽起來像會把標籤跟合併全部清掉，
            //    但實際上只刪互動紀錄，而且會先預覽、會進最近刪除。事實比文案安全得多，要照實寫。
            title = {
                Column {
                    Text(L.t("清除互動紀錄", "Erase records"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = AppColors.TextPrimary)
                    Text(L.t("先選範圍，下一步會列出清單讓你確認，還不會刪", "Pick a range first — the next step lists what would go, nothing is deleted yet"),
                        fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(AppColors.SurfaceAlt, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(L.t("會刪掉：範圍內的訊息數、停留時間、通話紀錄", "Will delete: message counts, chat time and calls in range"), fontSize = T.Label,
                            fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, lineHeight = 17.sp)
                        Text(L.t("不會動：標籤、合併的帳號、改過的名稱、常用詞", "Untouched: tags, merged accounts, renamed contacts, common words"), fontSize = T.Label,
                            color = AppColors.TextSecondary, lineHeight = 17.sp, modifier = Modifier.padding(top = 2.dp))
                        Text(L.t("刪掉的會進「最近刪除」保留 7 天，期間可整批或單人還原。", "Deleted items go to \"Recently deleted\" for 7 days; restore all or one person."), fontSize = T.Micro,
                            color = AppColors.TextTertiary, lineHeight = 14.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    ClearScopeOption(L.t("今天", "Today"), L.t("今天 0:00 到現在的紀錄", "From midnight today until now")) { pendingClearScope = "TODAY" }
                    ClearScopeOption(L.t("本週", "This week"), L.t("這一週的紀錄（依你設定的一週起始日）", "This week's records (using the week start you chose)")) { pendingClearScope = "WEEK" }
                    ClearScopeOption(L.t("指定某一天", "Pick a day"), L.t("從月曆挑一天", "Pick from the calendar")) { showDatePicker = true }
                    ClearScopeOption(L.t("全部的紀錄", "Every record"), L.t("所有日期的互動紀錄；標籤與合併仍然保留", "Records from every date; tags and merges are kept"), danger = true) { pendingClearScope = "ALL" }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text(L.t("關閉", "Close"), color = AppColors.TextSecondary) } }
        )
    }
}

/** 清除資料的一個範圍選項：標題＋一句說明範圍，右邊 › 表示還有下一步 */
@Composable
private fun ClearScopeOption(title: String, sub: String, danger: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, if (danger) AppColors.WorkText.copy(alpha = 0.35f) else AppColors.BorderLight, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontSize = T.Body, fontWeight = FontWeight.Bold,
                color = if (danger) AppColors.WorkText else AppColors.TextPrimary)
            Text(sub, fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
        }
        Text("›", fontSize = 17.sp, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
    }
}

@Composable
fun SettingsView(viewModel: RelateViewModel) {
    val context = LocalContext.current
    val (hasNotif, setHasNotif) = remember { mutableStateOf(isNotificationServiceEnabled(context)) }
    val (hasAccel, setHasAccel) = remember { mutableStateOf(isAccessibilityServiceEnabled(context, ChatTrackerService::class.java)) }
    val (hasUsageStats, setHasUsageStats) = remember { mutableStateOf(hasUsageStatsPermission(context)) }

    // 開權限一律先經過明確揭露（見 PermissionDisclosureDialog）
    var disclosureKind by remember { mutableStateOf<String?>(null) }
    disclosureKind?.let { k ->
        PermissionDisclosureDialog(k, onAgree = { disclosureKind = null; openPermissionSettings(context, k) },
            onDismiss = { disclosureKind = null })
    }
    var showFeedback by remember { mutableStateOf(false) }
    if (showFeedback) FeedbackDialog { showFeedback = false }
    var showReleaseNotes by remember { mutableStateOf(false) }
    // Play 回報的商店版本號。有新版時「版本」那一列會自己長出一句提醒
    val storeVer by DataRepository.storeVersionCode.collectAsState()
    // 四個「收起來的主題」：點一列進去再選要做什麼
    var hubFeedback by remember { mutableStateOf(false) }
    var hubTidy by remember { mutableStateOf(false) }
    var hubClear by remember { mutableStateOf(false) }
    var hubException by remember { mutableStateOf(false) }
    if (showReleaseNotes) ReleaseNotesDialog { showReleaseNotes = false }
    val cloudUri by viewModel.cloudBackupUri.collectAsState()
    val cloudLast by viewModel.cloudBackupLast.collectAsState()
    val cloudInterval by viewModel.cloudBackupInterval.collectAsState()
    val cloudLocation by viewModel.cloudBackupLocation.collectAsState()
    val cloudAccount by viewModel.cloudBackupAccount.collectAsState()
    val cloudFails by DataRepository.cloudBackupFails.collectAsState()
    // 備份從哪天開始沒成功；null 表示正常
    val cloudBadSince = remember(cloudUri, cloudLast, cloudInterval, cloudFails) { DataRepository.cloudBackupProblemSince() }
    var showBackup by remember { mutableStateOf(false) }
    val pendingBackup by DataRepository.pendingBackup.collectAsState()
    LaunchedEffect(pendingBackup) { if (pendingBackup) { showBackup = true; DataRepository.pendingBackup.value = false } }
    var editCloudAccount by remember { mutableStateOf(false) }
    if (editCloudAccount) {
        var input by remember { mutableStateOf(cloudAccount.orEmpty()) }
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { editCloudAccount = false },
            title = { Text(L.t("備份存在哪個帳號？", "Which account holds the backup?"), fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column {
                    Text(L.t("手機上有好幾個 Google 帳號時，App 分辨不出你剛剛選的是哪一個。填上帳號，之後一看就知道去哪裡找備份。", "With several Google accounts on the phone, the app can't tell which one you picked. Note it here so you know where to look later."),
                        fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 18.sp)
                    OutlinedTextField(
                        value = input, onValueChange = { input = it }, singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        placeholder = { Text(L.t("例：name@gmail.com", "e.g. name@gmail.com"), fontSize = T.Body, color = AppColors.TextTertiary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.BrandPrimary, unfocusedBorderColor = AppColors.BorderLight),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text(L.t("不確定的話，按「開啟備份檔」，雲端硬碟會顯示這份檔案在哪個帳號。", "Not sure? Tap \"Open backup file\" — Drive will show which account holds it."),
                        fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 8.dp))
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.setCloudBackupAccount(input); editCloudAccount = false }) {
                    Text(L.t("儲存", "Save"), color = AppColors.ActiveBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { editCloudAccount = false }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    }
    var confirmUnbindCloud by remember { mutableStateOf(false) }
    if (confirmUnbindCloud) {
        AlertDialog(
            containerColor = AppColors.Surface,
            onDismissRequest = { confirmUnbindCloud = false },
            title = { Text(L.t("解除雲端備份？", "Unlink cloud backup?"), fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Text(L.t("之後不會再自動更新雲端上的備份檔。已經在雲端硬碟裡的檔案不會被刪除，之後仍然可以用來還原。", "The cloud backup will stop updating. The file already in Drive is not deleted and can still be used to restore."),
                    fontSize = T.Body, color = AppColors.TextSecondary, lineHeight = 20.sp)
            },
            confirmButton = {
                TextButton(onClick = { viewModel.unbindCloudBackup(context); confirmUnbindCloud = false }) {
                    Text(L.t("解除綁定", "Unlink"), color = AppColors.WorkText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { confirmUnbindCloud = false }) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
        )
    }

    val (showDataManager, setShowDataManager) = remember { mutableStateOf(false) }
    val (showGuideDialog, setShowGuideDialog) = remember { mutableStateOf(false) }

    val weekStartDay by viewModel.weekStartDay.collectAsState()
    val chartPaletteId by viewModel.chartPaletteId.collectAsState()

    val records by viewModel.interactions.collectAsState()
    val availableCats by viewModel.availableCategories.collectAsState()
    var showCategoryManager by remember { mutableStateOf(false) }
    var showRecordManager by remember { mutableStateOf(false) }
    var confirmAction by remember { mutableStateOf<String?>(null) }
    var showDiagnostics by remember { mutableStateOf(false) }
    var showTrash by remember { mutableStateOf(false) }
    var showBlocked by remember { mutableStateOf(false) }
    var showKept by remember { mutableStateOf(false) }
    var showPalette by remember { mutableStateOf(false) }
    val recapEnabled by viewModel.recapEnabled.collectAsState()
    val unclassifiedAlert by viewModel.unclassifiedAlertEnabled.collectAsState()
    val recapHour by viewModel.recapHour.collectAsState()
    val recapMinute by viewModel.recapMinute.collectAsState()
    var showRecapTime by remember { mutableStateOf(false) }
    val shotMode by viewModel.screenshotMode.collectAsState()
    val permDeclines by DataRepository.permDeclines.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val uiLanguage by viewModel.language.collectAsState()
    val keptNow by viewModel.junkIgnored.collectAsState()
    // 每次進設定頁重讀一次；統計出錯時 lastErrorTag 會變動，跟著重讀
    val errTag by viewModel.lastErrorTag.collectAsState()
    var crashReport by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(errTag) { crashReport = viewModel.readLastCrash() }
    val blockedNow by viewModel.blockedNames.collectAsState()
    val wordFreqNow by viewModel.wordFreq.collectAsState()
    val undoAvailable by viewModel.undoAvailable.collectAsState()
    val undoLabel by viewModel.undoLabel.collectAsState()
    LaunchedEffect(Unit) { viewModel.refreshUndoState() }
    val autoCleanedCount by viewModel.lastCleanupRemoved.collectAsState()
    var abnormalCount by remember { mutableStateOf(0) }
    LaunchedEffect(records) { abnormalCount = viewModel.countAbnormalRecords() }

    // 回到前景時重新檢查，否則開完權限回來仍顯示「去設定」
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                setHasNotif(isNotificationServiceEnabled(context))
                setHasAccel(isAccessibilityServiceEnabled(context, ChatTrackerService::class.java))
                setHasUsageStats(hasUsageStatsPermission(context))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val ioScope = rememberCoroutineScope()

    // 檔案讀寫需在 IO 執行緒，否則資料量大會 ANR
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            ioScope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        val payload = viewModel.exportBackup().toByteArray()
                        context.contentResolver.openOutputStream(uri)?.use { it.write(payload) } ?: return@runCatching false
                        true
                    }.getOrDefault(false)
                }
                Toast.makeText(context, if (ok) L.t("已成功匯出備份檔案！", "Backup file saved.") else L.t("匯出失敗，請換個儲存位置再試", "Export failed — try another location"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            ioScope.launch {
                val content = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } }.getOrNull()
                }
                val ok = content != null && viewModel.importBackup(content)
                Toast.makeText(context,
                    if (ok) L.t("還原完成，共 ${DataRepository.interactions.value.size} 筆紀錄（保留這支手機上的新紀錄 ${DataRepository.lastRestoreKept} 筆）", "Restore complete — ${DataRepository.interactions.value.size} records in total (${DataRepository.lastRestoreKept} newer records from this phone were kept)")
                    else L.t("檔案無效或格式錯誤", "Invalid file or wrong format"),
                    Toast.LENGTH_LONG).show()
            }
        }
    }

    // 綁定雲端備份：在選擇器的儲存位置挑「雲端硬碟」建立檔案
    val cloudBindLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            ioScope.launch {
                val r = withContext(Dispatchers.IO) { viewModel.bindCloudBackup(context, uri) }
                Toast.makeText(context, when (r) {
                    0 -> L.t("已綁定，預設每天自動備份，可以在設定頁調整週期", "Linked — backs up daily by default; change the schedule in Settings")
                    1 -> L.t("已備份這一次，但這個位置不允許自動更新，請改選 Google 雲端硬碟", "Backed up once, but this location doesn't allow automatic updates — pick Google Drive instead")
                    else -> L.t("備份失敗，請換個位置再試", "Backup failed — try another location")
                }, Toast.LENGTH_LONG).show()
            }
        }
    }

    // 版面規則（整頁一致，不要再各寫各的）：
    //   · 容器一律 SettingsCard —— Surface 底、1dp 邊框、14dp 圓角、無陰影
    //   · 群組之間用 SettingsSection 的小標分隔，不靠留白硬撐
    //   · 每一列 = 標題(14sp) + 說明(11sp) + 右側狀態或 ›
    //   · 破壞性動作一律紅字並排在該區最後
    // ⚠️ 使用說明是整頁不是彈窗，但**不要**用「早退」的寫法把設定頁換掉 ——
    //    早退等於整棵子樹被丟掉，回來時設定頁的捲動位置與所有本地狀態都會重置。
    //    改成蓋在上面：說明頁自己有不透明底色，設定頁還在下面原封不動。
    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            // ⚠️ 標題與第一個小標之間本來疊了三層留白：
            //    標題 bottom 6 + LazyColumn spacedBy 8 + SettingsSection top 12 = 26dp。
            //    標題自己不再帶下留白，小標的上留白也收到 8。
            Text(L.t("設定", "Settings"), fontWeight = FontWeight.Black, fontSize = 24.sp, letterSpacing = (-0.6).sp,
                color = AppColors.TextPrimary, modifier = Modifier.padding(top = 4.dp))
        }

        // ── 服務狀態：這是全 App 最重要的一張卡，關掉就什麼都不會記錄 ──
        item { SettingsSection(L.t("服務", "Services")) }
        item {
            SettingsCard {
                PermissionRow(L.t("通知存取", "Notification access"), L.t("計算訊息數與常用詞", "Counts messages and common words"), hasNotif, declined = (permDeclines["notif"] ?: 0) >= 2) { disclosureKind = "notif" }
                SettingsDivider()
                PermissionRow(L.t("無障礙服務", "Accessibility service"), L.t("計算聊天室停留時間", "Measures time spent in chats"), hasAccel, declined = (permDeclines["access"] ?: 0) >= 2) { disclosureKind = "access" }
                SettingsDivider()
                PermissionRow(L.t("使用紀錄存取", "Usage access"), L.t("計算手機總用量佔比", "Shows your share of total screen time"), hasUsageStats, declined = (permDeclines["usage"] ?: 0) >= 2) { disclosureKind = "usage" }
                if (!hasUsageStats) {
                    Text(
                        L.t("找不到本 App 的話，到系統「應用程式」裡點右上角「允許受限制的設定」", "If the app isn't listed, open it under system Apps and tap Allow restricted settings in the top-right menu"),
                        fontSize = T.Micro, color = AppColors.WorkText, lineHeight = 14.sp,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                    )
                }
                SettingsDivider()
                SettingsRow(L.t("使用說明", "User guide"), L.t("常見問題與運作原理", "FAQ and how it works")) { setShowGuideDialog(true) }
                SettingsDivider()
                SettingsRow(L.t("隱私權政策", "Privacy policy"), L.t("讀取哪些資料、存在哪裡", "What is read, and where it is kept")) {
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))) }
                }
                SettingsDivider()
                /**
                 * ⚠️ 回報問題、許願、看許願板原本是三列。
                 *    對使用者來說它們是同一件事（跟開發者說話），
                 *    拆三列只是把設定頁撐長。收成一列，點進去再選。
                 * ⚠️ 三條路的機制不同：回報走 Email、許願走表單、
                 *    許願板是網頁。差別寫在對話框裡的說明，不要只給三個名字。
                 */
                SettingsRow(L.t("意見與許願", "Feedback & wishes")) { hubFeedback = true }
                SettingsDivider()
                SettingsRow(
                    L.t("分享給朋友", "Share with a friend"),
                    if (IN_CLOSED_BETA) L.t("封測期間分享的是報名表", "During closed testing this shares a sign-up form") else L.t("把 RelateStats 傳給朋友", "Send RelateStats to a friend")
                ) {
                    // ⚠️ 封測期間分享報名表，不是 Play 連結（見 IN_CLOSED_BETA）
                    val text = if (IN_CLOSED_BETA)
                        "RelateStats：$PRODUCT_TAGLINE。\n" +
                            "訊息、停留時間、每日報告一次看完，資料只存在自己的手機 —— " +
                            "這個 App 沒有網路權限，傳不出去。\n\n" +
                            "現在還在上架前的封閉測試，這是報名表：\n" + RELATESTATS_BETA_URL
                    else
                        L.t("RelateStats：$PRODUCT_TAGLINE。\n", "RelateStats: See who your time actually goes to.\n") +
                            L.t("訊息、停留時間、每日報告一次看完，資料只存在自己的手機。\n",
                                "Messages, time in chat and a daily report in one place, and your data stays on your own phone.\n") + RELATESTATS_SHARE_URL
                    runCatching {
                        context.startActivity(Intent.createChooser(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "RelateStats")
                                putExtra(Intent.EXTRA_TEXT, text)
                            }, L.t("分享給朋友", "Share with a friend")))
                    }
                }
            }
        }

        // ── 偏好 ──
        /**
         * ⚠️ 「外觀」（深淺模式）與「圖表與標籤配色」本來隔著四列，
         *    中間夾著兩個通知開關。兩個講的是同一件事，放在一起才找得到。
         *    順序是先深淺、後配色：深淺影響整個 App，配色只影響圖表。
         */
        item { SettingsSection(L.t("外觀", "Appearance")) }
        item {
            SettingsCard {
                /**
                 * 介面語言。
                 * ⚠️ 只翻介面，長說明與 FAQ 這一版還是中文 ——
                 *    副標要講明白，不然英文使用者點進說明看到整片中文會以為壞了。
                 * ⚠️ 偵測規則（哪些名字不是真人）中英兩套永遠同時生效，
                 *    不跟著這個設定走。很多人手機介面英文、LINE 卻是中文。
                 */
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("語言", "Language"), fontSize = T.Body, fontWeight = FontWeight.Bold,
                            color = AppColors.TextPrimary)
                        Text(
                            L.t("介面、使用說明與常見問題都會跟著換", "Changes the interface, guide and FAQ"),
                            fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp
                        )
                    }
                    Row(modifier = Modifier.background(AppColors.Background, RoundedCornerShape(8.dp)).padding(2.dp)) {
                        listOf("system" to L.t("系統", "Auto"), "zh" to L.t("中文", "中文"), "en" to "EN").forEach { (id, label) ->
                            val on = uiLanguage == id
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .background(if (on) AppColors.BrandPrimary else Color.Transparent)
                                    .clickable { viewModel.setLanguage(id) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(label, fontSize = T.Label,
                                    color = if (on) AppColors.OnBrand else AppColors.TextSecondary,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
                SettingsDivider()
                // 外觀：跟隨系統／淺色／深色
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("外觀", "Appearance"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(L.t("底色與文字；圖表配色不受影響", "Background and text; chart colours are separate"), fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                    }
                    Row(modifier = Modifier.background(AppColors.Background, RoundedCornerShape(8.dp)).padding(2.dp)) {
                        listOf("system" to L.t("系統", "Auto"), "light" to L.t("淺色", "Light"), "dark" to L.t("深色", "Dark")).forEach { (id, label) ->
                            val on = themeMode == id
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .background(if (on) AppColors.BrandPrimary else Color.Transparent)
                                    .clickable { viewModel.setThemeMode(id) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(label, fontSize = T.Label, maxLines = 1, softWrap = false,
                                    color = if (on) AppColors.OnBrand else AppColors.TextSecondary,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
                SettingsDivider()
                // 設定頁上只放一列「現在是哪組」，挑色在彈窗裡做 —— 那裡才看得到實際套用的樣子
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { showPalette = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(L.t("圖表與標籤配色", "Chart & tag colours"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(L.t("App 介面維持原本的配色", "The app's own colours don't change"), fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                    }
                    Row(modifier = Modifier.width(64.dp).height(18.dp).clip(RoundedCornerShape(4.dp))) {
                        AppColors.Chart.colors.forEach { c ->
                            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(c))
                        }
                    }
                    Text("›", fontSize = 17.sp, color = AppColors.TextTertiary,
                        maxLines = 1, softWrap = false, modifier = Modifier.padding(start = 6.dp))
                }
            }
        }

        /**
         * ⚠️ 兩個通知開關收成一張卡。以前「每晚回顧通知」在上面、
         *    「未分類提醒」在下面，中間還各自夾著別的設定，
         *    使用者要關通知得在整頁裡找兩次。
         */
        item { SettingsSection(L.t("通知", "Notifications")) }
        item {
            SettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { viewModel.setRecapEnabled(!recapEnabled) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("每晚回顧通知", "Nightly recap"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(L.t("整理今天的互動；今天沒互動就不發", "Sums up today; nothing is sent on quiet days"),
                            fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                    }
                    Switch(checked = recapEnabled, onCheckedChange = { viewModel.setRecapEnabled(it) })
                }
                // ⚠️ 關著的時候不顯示時間列：關了還讓人挑時間只會讓人以為沒生效
                if (recapEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clickable { showRecapTime = true }
                            .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(L.t("通知時間", "Notification time"), fontSize = T.Label, color = AppColors.TextSecondary,
                            modifier = Modifier.weight(1f))
                        Text(
                            String.format(Locale.US, "%02d:%02d", recapHour, recapMinute),
                            fontSize = T.Body, fontWeight = FontWeight.Black, color = AppColors.ActiveBlue,
                            maxLines = 1, softWrap = false
                        )
                        Text("›", fontSize = 17.sp, color = AppColors.TextTertiary,
                            maxLines = 1, softWrap = false, modifier = Modifier.padding(start = 6.dp))
                    }
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { viewModel.setUnclassifiedAlert(!unclassifiedAlert) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("未分類提醒", "Unsorted reminder"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(L.t("常聊的人累積到 ${DataRepository.UNCLASSIFIED_MIN} 位還沒分類時提醒你，最多 ${DataRepository.UNCLASSIFIED_COOLDOWN_DAYS} 天一次", "Reminds you once ${DataRepository.UNCLASSIFIED_MIN} regular contacts are still unsorted, at most once every ${DataRepository.UNCLASSIFIED_COOLDOWN_DAYS} days"),
                            fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                    }
                    Switch(checked = unclassifiedAlert, onCheckedChange = { viewModel.setUnclassifiedAlert(it) })
                }
            }
        }

        item { SettingsSection(L.t("偏好", "Preferences")) }
        item {
            SettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable { viewModel.setScreenshotMode(!shotMode) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("截圖模式", "Screenshot mode"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(
                            if (shotMode) L.t("開啟中：名字都是假的，暫停編輯聯絡人；重開 App 會自動關閉", "On: all names are fake and editing contacts is paused; restarting the app turns it off")
                            else L.t("把所有聯絡人名字換成假名字，方便截圖或錄影分享", "Replaces every contact name with a fake one, for screenshots and screen recordings"),
                            fontSize = T.Micro, lineHeight = 14.sp,
                            color = if (shotMode) AppColors.WorkText else AppColors.TextTertiary
                        )
                    }
                    Switch(checked = shotMode, onCheckedChange = { viewModel.setScreenshotMode(it) })
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("一週起始日", "Week starts on"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(L.t("影響單週範圍、「哪幾天在聊」與「幾點在聊」", "Affects the weekly range, \"Days you chat\" and \"Hours you chat\""), fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                    }
                    Row(modifier = Modifier.background(AppColors.Background, RoundedCornerShape(8.dp)).padding(2.dp)) {
                        listOf(Calendar.MONDAY to L.t("週一", "Mon"), Calendar.SUNDAY to L.t("週日", "Sun")).forEach { (day, label) ->
                            val on = weekStartDay == day
                            Box(
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .background(if (on) AppColors.BrandPrimary else Color.Transparent)
                                    .clickable { viewModel.setWeekStartDay(day) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(label, fontSize = T.Label,
                                    color = if (on) AppColors.OnBrand else AppColors.TextSecondary,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
                SettingsDivider()
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { showCategoryManager = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(L.t("標籤管理", "Manage tags"), fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                        Text(L.t("改名、換色、調整順序、新增或刪除", "Rename, recolour, reorder, add or delete"), fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        availableCats.take(4).forEach { cat ->
                            Box(modifier = Modifier.size(12.dp).background(cat.bgColor, CircleShape).border(1.dp, cat.color, CircleShape))
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("›", fontSize = 18.sp, color = AppColors.TextTertiary, maxLines = 1, softWrap = false)
                }
            }
        }

        // ── 備份 ──
        /**
         * ⚠️ 「備份」本來自己佔一個區段標題，底下只有一列。
         *    併進「資料」區，少一個標題。備份本來就是資料的一部分，
         *    而且它排在這一區的第一張卡、沒綁定時還是 accent 色，
         *    不會因為少了標題就變得不顯眼。
         */
        item { SettingsSection(L.t("資料", "Data")) }
        item {
            SettingsCard {
                /**
                 * ⚠️ 備份的細節收進對話框，不要在設定頁整個攤開。
                 *    那一整塊（狀態、位置、帳號、週期、四顆按鈕、兩段說明）
                 *    有一百多行，把設定頁撐成一條捲不完的長帶，
                 *    下面的「資料」「關於」全被推到看不到的地方。
                 *    這裡只留一行狀態，點進去才看細節。
                 * ⚠️ 沒綁定時用 accent 色：這是整個 App 唯一能防止換機資料全失的東西，
                 *    縮成一行之後更要讓它看起來需要被處理。
                 */
                SettingsRow(
                    L.t("備份與還原", "Backup & restore"),
                    if (cloudUri == null) L.t("尚未綁定雲端，換機會整包不見", "No cloud backup — everything is lost when you switch phones")
                    else (if (cloudBadSince != null) L.t("備份沒有成功 · ", "Backup isn't working · ") else L.t("雲端已綁定 · ", "Cloud linked · ")) + (
                        if (cloudLast > 0) L.t("上次 ", "last ") + SimpleDateFormat("M/d HH:mm", Locale.TAIWAN).format(Date(cloudLast))
                        else L.t("尚未備份", "Never backed up")
                        ),
                    accent = cloudUri == null || cloudBadSince != null
                ) { showBackup = true }
            }
        }

        // 「上次發生錯誤」卡片已拿掉（v3.24）：一般使用者看不懂堆疊，
        // 那張紅卡只會讓人以為 App 壞了。錯誤仍然會記在內部，需要時再開回來。
        if (autoCleanedCount > 0 || abnormalCount > 0) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .background(if (abnormalCount > 0) AppColors.WorkBg else AppColors.FriendBg, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    if (abnormalCount > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(L.t("$abnormalCount 筆異常紀錄", "$abnormalCount bad records"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.WorkText)
                                Text(L.t("單筆停留超過 30 分鐘上限", "a single stay over the 30-minute cap"), fontSize = T.Micro,
                                    color = AppColors.WorkText.copy(alpha = 0.8f), lineHeight = 14.sp)
                            }
                            Text(L.t("清理", "Clean up"), fontSize = T.Micro, fontWeight = FontWeight.Bold, color = AppColors.OnTint,
                                maxLines = 1, softWrap = false,
                                modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                    .background(AppColors.WorkText)
                                    .clickable { confirmAction = "abnormal" }
                                    .padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    } else {
                        Text(L.t("已自動清理 $autoCleanedCount 筆舊版計時錯誤的異常紀錄", "$autoCleanedCount bad records from an old timing bug were cleaned up"),
                            fontSize = T.Micro, color = AppColors.FriendText, lineHeight = 15.sp)
                    }
                }
            }
        }

        item {
            SettingsCard {
                // ⚠️ 「紀錄總數 N 筆」原本自己佔一列，但它只是一個數字、
                //    點了也沒事。收成「逐筆檢視紀錄」的副標，少一列也少一張卡。
                // 兩個都是「掃雜訊」，收成一列；動到的資料不同，所以進去還是分開選
                SettingsRow(L.t("整理雜訊", "Clean up noise")) { hubTidy = true }
                SettingsDivider()
                SettingsRow(
                    L.t("最近刪除", "Recently deleted"),
                    if (undoAvailable) L.t("保留 7 天　·　有可復原的操作", "Kept 7 days　·　something can be undone") else L.t("保留 7 天，可還原", "Kept 7 days, restorable")
                ) { showTrash = true }
                SettingsDivider()
                SettingsRow(L.t("逐筆檢視紀錄", "Browse records"), "${records.size}" + L.t(" 筆", " records")) { showRecordManager = true }
                /**
                 * ⚠️ 這一列固定出現，不要只在名單非空時才顯示。
                 *    以前兩個名單各自「有東西才出現」，設定頁的列數會跳來跳去 ——
                 *    使用者記得「上次在這附近看過」卻找不到，比多一列還糟。
                 */
                SettingsDivider()
                SettingsRow(
                    L.t("例外名單", "Exceptions"),
                    if (L.isEn) "${blockedNow.size} never recorded　·　${keptNow.size} kept"
                    else L.t("${blockedNow.size} 位永不記錄　·　${keptNow.size} 個已保留", "${blockedNow.size} never recorded　·　${keptNow.size} kept")
                ) { hubException = true }
                SettingsDivider()
                // ⚠️ 兩個不可復原的刪除收成一個入口。危險操作集中在一處，
                //    比散在設定頁兩個地方各掛一行紅字安全。
                SettingsRow(L.t("清除資料", "Erase data"), danger = true) { hubClear = true }
            }
        }

        // ── 關於 ──
        item { SettingsSection(L.t("關於", "About")) }
        item {
            SettingsCard {
                /**
                 * ⚠️ 版本、更新紀錄、前往商店更新本來是三列，講的是同一件事。
                 *    合成一列「版本 vX (Y)」，點進去的對話框裡才放
                 *    「前往商店更新」與「複製裝置資訊」兩個動作。
                 *    設定頁的列數愈少愈好找，同一主題拆三列只是把頁面撐長。
                 */
                /**
                 * ⚠️ 有新版**不彈對話框**，只在這一列掛一句副標。
                 *    每次有新版都彈一次，三次之後使用者就是閉著眼睛按掉，
                 *    真正重要的那次也一起被按掉。安靜但看得到才是對的。
                 */
                SettingsRow(
                    L.t("版本", "Version") + " v" + APP_VERSION,
                    if (storeVer > 0) L.t("商店上有新版 ($storeVer)，點進去可以更新", "A newer build ($storeVer) is available — tap to update")
                    else null,
                    accent = storeVer > 0
                ) { showReleaseNotes = true }
                SettingsDivider()
                SettingsRow(L.t("聯絡我們", "Contact us")) { contactDeveloper(context) }
                SettingsDivider()
                /**
                 * ⚠️ **這一列的副標不能拿掉。**
                 *    它要講清楚「付了也不會多拿到什麼」：不講的話使用者會以為
                 *    付了錢有東西拿，那既是誤導，也會讓 Play 把這一列讀成
                 *    「繞過帳務的付費功能」而下架。
                 *    這是整個「關於」區唯一留著副標的一列，不是漏改的。
                 */
                SettingsRow(L.t("請我喝杯咖啡", "Buy me a coffee"),
                    L.t("這個 App 不收費，咖啡是贊助作者", "This app is free. A coffee just supports the author.")) {
                    openUrl(context, BUYMEACOFFEE_URL)
                }
                SettingsDivider()
            }
        }

        item {
            /**
             * 設定頁最下方的品牌與著作權區。
             *
             * ⚠️ 這裡是「品牌化」唯一該動的地方。
             *    識別記號、配色、啟動畫面、通知圖示、首次啟動引導頁都**不在**範圍內 ——
             *    要動那些一律先問過再動。
             * ⚠️ 作者歸屬掛的是**品牌**「小數據所」，不是 App 名稱。
             *    RelateStats 是產品，小數據所才是做這個產品的人／單位。
             * ⚠️ 信箱用 FEEDBACK_EMAIL 同一個常數，跟商店的開發人員聯絡資訊保持一致；
             *    改信箱時記得 docs/play/SUBMISSION.md 與 docs/privacy-policy.html
             *    也要一起改。
             */
            /**
             * 品牌區，排版跟 Bandary 與壽星日的頁尾完全一致：
             *
             *   App 名稱 + 版本
             *   聯絡信箱
             *   ────────────
             *   點陣記號  小數據所 / 日子有數
             *   定位句
             *   ────────────
             *   壽星日 · Bandary · RelateStats
             *   © 年份 小數據所 · Celine Fu
             *
             * ⚠️ 三個 App 的頁尾要長得一模一樣，這是「同一個人做的三個工具」
             *    唯一會被看見的地方。改這裡就要三個 App 一起改。
             * ⚠️ 全部靠左，不要置中 —— 置中會跟上面的設定列對不齊。
             * ⚠️ 版本號排在最上面而且帶 build 號：使用者回報問題時截的就是這一行，
             *    擺在最下面他們要捲到底才看得到。
             */
            Column(
                modifier = Modifier.fillMaxWidth()
                    .padding(top = 18.dp, bottom = 10.dp, start = D.Gutter + 4.dp, end = D.Gutter + 4.dp)
            ) {
                Text("RelateStats v$APP_VERSION", fontSize = T.Label, fontWeight = FontWeight.Black,
                    color = AppColors.TextPrimary)
                // 點一下直接開郵件 App；沒有郵件 App 就把信箱複製起來，
                // 跟意見回饋同一套退路（App 沒有網路權限，不可能自己送出）
                Text(
                    FEEDBACK_EMAIL, fontSize = T.Micro, fontWeight = FontWeight.Medium,
                    color = AppColors.TextSecondary, maxLines = 1, softWrap = false,
                    modifier = Modifier.padding(top = 3.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { contactDeveloper(context) }
                )

                HorizontalDivider(color = AppColors.BorderLight, modifier = Modifier.padding(top = 12.dp))

                Row(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HouseMark(markSize = 26.dp)
                    Column(modifier = Modifier.padding(start = 10.dp)) {
                        Text(BRAND_HOUSE, fontSize = T.Body, fontWeight = FontWeight.Black,
                            color = AppColors.TextPrimary, letterSpacing = 4.sp)
                        Text(BRAND_HOUSE_TAGLINE, fontSize = T.Micro, fontWeight = FontWeight.Bold,
                            color = Color(0xFFF2A73B), letterSpacing = 3.sp,
                            modifier = Modifier.padding(top = 1.dp))
                    }
                }
                Text(BRAND_POSITIONING, fontSize = T.Micro, color = AppColors.TextSecondary,
                    lineHeight = 15.sp, modifier = Modifier.padding(top = 10.dp))

                HorizontalDivider(color = AppColors.BorderLight, modifier = Modifier.padding(top = 12.dp))

                /**
                 * 三個產品並列，**三個都可點**。
                 *
                 * ⚠️ 三個一起加。只有兩個可點、一個不能點，看起來像壞掉 ——
                 *    所以 RelateStats 連自己的商店頁（評分、分享都用得到）。
                 * ⚠️ 顏色沿用署名層的灰字，不要改成藍色連結色；
                 *    用淺色底的小膠囊給「可以按」的提示就夠了。
                 *    這一排是署名，不是導覽列。
                 * ⚠️ 網址一律走帶 UTM 的常數，不要在這裡手寫 ——
                 *    轉換是在目的地量的，少帶 UTM 那一次點擊就完全看不到。
                 */
                Row(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    @Composable
                    fun product(name: String, url: String, current: Boolean) {
                        Text(
                            name, fontSize = T.Label,
                            fontWeight = if (current) FontWeight.Black else FontWeight.Medium,
                            color = if (current) AppColors.TextPrimary else AppColors.TextSecondary,
                            maxLines = 1, softWrap = false,
                            modifier = Modifier.clip(RoundedCornerShape(7.dp))
                                .background(AppColors.Background)
                                .clickable { openUrl(context, url) }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                    product("壽星日", SHOUXINGRI_URL, false)
                    Spacer(modifier = Modifier.width(6.dp))
                    product("Bandary", BANDARY_STORE_URL, false)
                    Spacer(modifier = Modifier.width(6.dp))
                    product("RelateStats", RELATESTATS_STORE_URL, true)
                }

                Text("© ${Calendar.getInstance().get(Calendar.YEAR)} $BRAND_AUTHOR",
                    fontSize = T.Micro, color = AppColors.TextTertiary, letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
        }
    }

    /**
     * 備份與還原。
     * ⚠️ 內容跟以前一樣，只是從設定頁搬進對話框 ——
     *    所有 launcher 與狀態都在 SettingsView 的作用域裡，
     *    所以直接寫在這裡，不另外拉成獨立 Composable 傳十個參數。
     */
    if (hubFeedback) {
        ChoiceDialog(
            L.t("意見與許願", "Feedback & wishes"), L.t("三條路的去處不一樣，挑一個", "Three different destinations — pick one"),
            listOf(
                SettingsChoice(L.t("回報問題", "Report a problem"), L.t("數字不對、記錯人、App 怪怪的。用你自己的郵件 App 寄給開發者。", "Wrong numbers, wrong person, something odd. Sent from your own mail app.")) { showFeedback = true },
                SettingsChoice(L.t("許願新功能", "Request a feature"), L.t("開一張表單，填完送出就直接進開發者的清單。", "Opens a form; what you send goes straight to the developer's list.")) {
                    openUrl(context, WISHLIST_FORM_URL)
                },
                SettingsChoice(L.t("看大家的願望", "See everyone's wishes"), L.t("公開的許願板，看別人許了什麼。", "The public wish board — see what others asked for.")) {
                    openUrl(context, WISHLIST_BOARD_URL)
                }
            ).filter {
                // 網址空著的那條路不要出現，不然點了沒反應
                when (it.title) {
                    L.t("許願新功能", "Request a feature") -> WISHLIST_FORM_URL.isNotBlank()
                    L.t("看大家的願望", "See everyone's wishes") -> WISHLIST_BOARD_URL.isNotBlank()
                    else -> true
                }
            }
        ) { hubFeedback = false }
    }

    if (hubTidy) {
        ChoiceDialog(
            L.t("整理雜訊", "Clean up noise"), L.t("兩個動的是不同資料，分開做", "They touch different data, so they're done separately"),
            listOf(
                SettingsChoice(L.t("整理系統通知", "Sort system notices"), L.t("把讚、追蹤、推播這類非真人來源歸到「系統通知」標籤。紀錄留著，只是不列入統計。", "Moves likes, follows and pushes to the \"System notice\" tag. The records stay — they just leave the stats.")) {
                    confirmAction = "retag"
                },
                SettingsChoice(L.t("清掉常用詞裡的雜訊", "Clean up common words"), L.t("從詞頻統計裡移除系統通知的片語與人名碎片。可以先看清單再決定。", "Removes system-notice phrases and name fragments from the word counts. You can review the list first.")) {
                    confirmAction = "purgeWords"
                }
            )
        ) { hubTidy = false }
    }

    if (hubException) {
        ChoiceDialog(
            L.t("例外名單", "Exceptions"), L.t("你對某些名字做過的決定", "Decisions you made about certain names"),
            listOf(
                SettingsChoice(L.t("永不記錄名單", "Never-record list"), L.t("${blockedNow.size} 位。這些名字之後不會再被記錄。", "${blockedNow.size} people. These names will never be recorded again.")) { showBlocked = true },
                SettingsChoice(L.t("已保留的來源", "Kept sources"), L.t("${keptNow.size} 個。規則判定是非真人，但你確認過是真人，所以不再提醒。", "${keptNow.size} sources. The rules flagged them as non-human, but you confirmed otherwise, so they're left alone.")) { showKept = true }
            )
        ) { hubException = false }
    }

    if (hubClear) {
        ChoiceDialog(
            L.t("清除資料", "Erase data"), L.t("兩個都無法復原", "Neither can be undone"),
            listOf(
                SettingsChoice(L.t("互動紀錄", "Records"), L.t("可以只清今日／本週／指定日期，或全部。標籤、合併的帳號、改過的名稱都不會動。", "Erase today, this week, specific dates, or everything. Tags, merged accounts and renamed contacts are untouched."), danger = true) {
                    setShowDataManager(true)
                },
                SettingsChoice(L.t("常用詞統計", "Common words"), L.t("${wordFreqNow.size} 個詞全部歸零，重新開始累積。互動紀錄與訊息數不受影響。", "All ${wordFreqNow.size} words reset to zero and start again. Records and message counts are untouched."), danger = true) {
                    confirmAction = "words"
                }
            )
        ) { hubClear = false }
    }

    if (showBackup) {
        BackHandler { showBackup = false }
        // ⚠️ 跟使用說明一樣蓋在設定頁上面，不要用滿版 Dialog：有些手機上它會從狀態列下面開始、
        //    整頁往下偏，最底下的內容會被導覽列蓋住。Surface 會擋住點擊，不會按到底下的設定。
        Surface(modifier = Modifier.fillMaxSize(), color = AppColors.Background) {
            /**
             * ⚠️ 這是**整頁**，不是置中的小卡。
             *    備份頁有狀態、位置、帳號、週期、四顆按鈕、兩段說明，
             *    塞進一張浮在半透明背景上的卡片裡會變成「小視窗裡再捲一次」，
             *    每一塊都被壓扁。改成滿版、左上角一個返回箭頭，
             *    讀起來就是一個頁面。
             * ⚠️ 底色用 Background 不是 Surface：滿版之後要跟設定頁同一個底，
             *    內容再用卡片浮在上面，才有層次。
             */
            Box(modifier = Modifier.fillMaxSize().background(AppColors.Background)) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(AppColors.Chart.brand, AppColors.Chart.accent)))
                            .padding(start = 4.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showBackup = false }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = L.t("返回", "Back"), tint = Color.White)
                        }
                        Column(modifier = Modifier.padding(start = 2.dp)) {
                            Text(L.t("備份與還原", "Backup & restore"), fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                                Box(modifier = Modifier.size(7.dp).clip(CircleShape)
                                    .background(Color.White.copy(alpha = if (cloudUri != null) 0.95f else 0.45f)))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (cloudBadSince != null) L.t("備份沒有成功", "Backup isn't working") else if (cloudUri != null) L.t("雲端備份已綁定", "Cloud backup linked") else L.t("尚未綁定雲端", "No cloud backup"),
                                    fontSize = T.Label, fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.9f), maxLines = 1, softWrap = false
                                )
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = D.Gutter, vertical = 14.dp)
                    ) {
                    if (cloudUri != null) {
                        // 綁在哪裡：使用者要能確認自己真的綁到雲端，而不是手機裡的某個資料夾
                        val cloudAuth = remember(cloudUri) { runCatching { Uri.parse(cloudUri).authority.orEmpty() }.getOrDefault("") }
                        val isOnPhone = cloudAuth.startsWith("com.android.externalstorage") ||
                            cloudAuth.startsWith("com.android.providers.downloads") ||
                            cloudAuth.startsWith("com.android.providers.media")
                        Column(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                .background(AppColors.Background).padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(L.t("備份位置", "Backup location"), fontSize = T.Micro, color = AppColors.TextTertiary)
                            Text(cloudLocation ?: L.t("已選擇的位置", "Selected location"), fontSize = T.Body, fontWeight = FontWeight.Bold,
                                color = AppColors.TextPrimary, lineHeight = 20.sp)
                            // 哪個 Google 帳號：抓得到就顯示，抓不到讓使用者自己標
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Text(
                                    if (cloudAccount != null) L.t("帳號：$cloudAccount", "Account: $cloudAccount") else L.t("帳號：未標註", "Account: not set"),
                                    fontSize = T.Label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    color = if (cloudAccount != null) AppColors.TextSecondary else AppColors.WorkText,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Text(if (cloudAccount != null) L.t("修改", "Edit") else L.t("標註帳號", "Set account"),
                                    fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                                    maxLines = 1, softWrap = false,
                                    modifier = Modifier.padding(start = 6.dp).clip(RoundedCornerShape(6.dp))
                                        .clickable { editCloudAccount = true }.padding(horizontal = 6.dp, vertical = 4.dp))
                                Text(L.t("開啟備份檔", "Open backup file"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.ActiveBlue,
                                    maxLines = 1, softWrap = false,
                                    modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            val u = cloudUri ?: return@clickable
                                            val ok = runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(Uri.parse(u), "text/plain")
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                })
                                            }.isSuccess
                                            if (!ok) Toast.makeText(context,
                                                L.t("這個位置無法直接開啟，請到雲端硬碟 App 搜尋「RelateStats_雲端備份」", "This location can't be opened directly — search for \"RelateStats_CloudBackup\" in the Drive app"),
                                                Toast.LENGTH_LONG).show()
                                        }.padding(horizontal = 6.dp, vertical = 4.dp))
                            }
                            Text(
                                if (cloudLast > 0) L.t("上次備份 ", "Last backup ") + SimpleDateFormat("yyyy/M/d HH:mm", Locale.TAIWAN).format(Date(cloudLast))
                                else L.t("尚未備份", "Never backed up"),
                                fontSize = T.Micro, color = AppColors.TextTertiary, modifier = Modifier.padding(top = 2.dp)
                            )
                            cloudBadSince?.let { since ->
                                val day = SimpleDateFormat("M/d", Locale.TAIWAN).format(Date(since))
                                Text(L.t("$day 起沒有備份成功，請按「更換位置」重新選一次", "No successful backup since $day. Tap Change location to choose it again."),
                                    fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.WorkText, lineHeight = 17.sp,
                                    modifier = Modifier.padding(top = 6.dp))
                            }
                            if (isOnPhone) {
                                Text(L.t("⚠ 這個位置在手機裡，換機或重灌時不會跟著走。建議按「更換位置」改選雲端硬碟。", "⚠ This location is on the phone, so it won't survive a new device or reinstall. Use \"Change location\" and pick Drive."),
                                    fontSize = T.Micro, color = AppColors.WorkText, lineHeight = 15.sp,
                                    modifier = Modifier.padding(top = 6.dp))
                            }
                        }

                        // 自動備份週期
                        Text(L.t("自動備份", "Auto backup"), fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextSecondary,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().background(AppColors.Background, RoundedCornerShape(8.dp)).padding(2.dp)
                        ) {
                            listOf(1 to L.t("每天", "Daily"), 3 to L.t("每 3 天", "Every 3 days"), 7 to L.t("每週", "Weekly"), 0 to L.t("不自動", "Off")).forEach { (days, label) ->
                                val on = cloudInterval == days
                                Box(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp))
                                        .background(if (on) AppColors.BrandPrimary else Color.Transparent)
                                        .clickable { viewModel.setCloudBackupInterval(days) }
                                        .padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FitText(label, T.Label, if (on) AppColors.OnBrand else AppColors.TextSecondary,
                                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                        Text(
                            if (cloudInterval == 0) L.t("不會自動更新，只在你按「立即備份」時更新。", "No automatic updates — only when you tap Back up now.")
                            else L.t("每晚 9 點左右檢查，距離上次備份滿 ", "Checks nightly around 9 PM and updates once it has been ") +
                                (if (cloudInterval == 1) L.t("1 天", "1 day")
                                else if (cloudInterval == 7) L.t("7 天", "7 days")
                                else "$cloudInterval " + L.t("天", "days")) +
                                L.t("就自動更新。", " since the last backup."),
                            fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    ioScope.launch {
                                        val ok = withContext(Dispatchers.IO) { viewModel.backupToCloudNow(context) }
                                        Toast.makeText(context,
                                            if (ok) L.t("已更新雲端備份", "Cloud backup updated") else DataRepository.cloudBackupFailText(),
                                            Toast.LENGTH_LONG).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                                shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(vertical = 10.dp)
                            ) { Text(L.t("立即備份", "Back up now"), fontSize = T.Label, maxLines = 1, softWrap = false) }
                            OutlinedButton(
                                onClick = { cloudBindLauncher.launch(L.t("RelateStats_雲端備份.txt", "RelateStats_CloudBackup.txt")) },
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 10.dp)
                            ) { Text(L.t("更換位置", "Change location"), fontSize = T.Label, color = AppColors.TextPrimary, maxLines = 1, softWrap = false) }
                        }
                        Text(L.t("解除綁定", "Unlink"), fontSize = T.Label, fontWeight = FontWeight.Bold, color = AppColors.WorkText,
                            maxLines = 1, softWrap = false,
                            modifier = Modifier.padding(top = 6.dp).clip(RoundedCornerShape(6.dp))
                                .clickable { confirmUnbindCloud = true }.padding(horizontal = 4.dp, vertical = 6.dp))
                    } else {
                        Text(L.t("互動紀錄只存在這支手機。綁定 Google 雲端硬碟後會定期自動把備份更新到雲端（週期可調），換機或重灌都不怕。", "Your records live on this phone only. Link Google Drive and a backup is pushed there on a schedule you choose, so a new phone or a reinstall costs you nothing."),
                            fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 17.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { cloudBindLauncher.launch(L.t("RelateStats_雲端備份.txt", "RelateStats_CloudBackup.txt")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) { Text(L.t("☁  綁定 Google 雲端硬碟", "☁  Link Google Drive"), fontSize = T.Body, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
                        Text(L.t("按下後，在左側選「雲端硬碟」並留意下方的帳號，再按儲存。手機有多個 Google 帳號時，存好後可以標註是哪一個。", "Pick \"Drive\" on the left, check the account shown at the bottom, then save. With several Google accounts you can note which one afterwards."),
                            fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp,
                            modifier = Modifier.padding(top = 6.dp))
                    }

                    HorizontalDivider(color = AppColors.BorderLight, modifier = Modifier.padding(vertical = 12.dp))
                    Text(L.t("手動備份", "Manual backup"), fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("RelateStats_Backup.txt") },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) { Text(L.t("存成檔案", "Save to file"), fontSize = T.Label, color = AppColors.TextPrimary, maxLines = 1, softWrap = false) }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("text/plain")) },
                            modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) { Text(L.t("從檔案還原", "Restore from file"), fontSize = T.Label, color = AppColors.ActiveBlue, maxLines = 1, softWrap = false) }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    // ⚠️ 這裡要講清楚「App 自己沒有網路」，否則使用者會以為綁了雲端就代表 App 會上網。
                    }
                }
            }
        }
    }

    if (showCategoryManager) {
        CategoryManagerDialog(viewModel, availableCats) { showCategoryManager = false }
    }

    // ⚠️ 以前只有 setShowDataManager(true)，卻沒有任何地方讀這個旗標 ——
    //    「清除資料」按了完全沒反應。
    if (showDataManager) {
        AdvancedDataManagerDialog(viewModel) { setShowDataManager(false) }
    }

    if (showTrash) {
        TrashDialog(viewModel) { showTrash = false }
    }

    if (showRecapTime) {
        RecapTimeDialog(recapHour, recapMinute,
            onPick = { h, m -> viewModel.setRecapTime(h, m) },
            onDismiss = { showRecapTime = false })
    }

    if (showPalette) {
        PaletteDialog(
            currentId = chartPaletteId,
            onPick = { viewModel.setChartPalette(it) },
            onDismiss = { showPalette = false }
        )
    }

    if (showKept) {
        KeptSourcesDialog(viewModel) { showKept = false }
    }

    if (showBlocked) {
        BlockedNamesDialog(viewModel) { showBlocked = false }
    }

    if (showRecordManager) {
        RecordManagerDialog(viewModel) { showRecordManager = false }
    }


    when (confirmAction) {
        "retag" -> {
            val targets = remember { viewModel.previewRetagTargets() }
            ConfirmDialog(
                title = L.t("整理系統通知", "Sort system notices"),
                message = if (targets.isEmpty()) L.t("目前沒有需要歸類的項目。", "Nothing needs sorting right now.")
                else L.t("以下 ${targets.size} 個聯絡人會被歸類到「系統通知」標籤，排行榜將不再顯示。\n互動紀錄不會刪除，之後仍可自行改回其他標籤。", "These ${targets.size} contacts will be filed under the System notice tag and will no longer appear in the rankings.\nTheir records are not deleted, and you can retag them at any time."),
                details = targets,
                confirmLabel = if (targets.isEmpty()) L.t("知道了", "Got it") else L.t("歸類 ${targets.size} 個", "Sort ${targets.size}"),
                onConfirm = {
                    val n = viewModel.retagSystemContacts()
                    Toast.makeText(context, if (n > 0) L.t("已歸類 $n 個系統通知", "$n sorted as system notices") else L.t("沒有需要歸類的項目", "Nothing to sort"), Toast.LENGTH_SHORT).show()
                    confirmAction = null
                },
                onDismiss = { confirmAction = null }
            )
        }
        "purgeWords" -> {
            // ⚠️ remember 住，不然對話框每次重組都重掃一次詞頻表
            val preview = remember { viewModel.previewJunkWords() }
            WordPurgeDialog(
                words = preview,
                onConfirm = { picked ->
                    val n = viewModel.purgeWords(picked)
                    Toast.makeText(context, if (n > 0) L.t("已清掉 $n 個詞", "$n words removed") else L.t("沒有清掉任何詞", "Nothing was removed"), Toast.LENGTH_SHORT).show()
                    confirmAction = null
                },
                onDismiss = { confirmAction = null }
            )
        }
        "words" -> ConfirmDialog(
            title = L.t("清除常用詞統計", "Clear word counts"),
            message = L.t("會刪除目前累積的 ${wordFreqNow.size} 個詞的統計資料，總覽頁的「常用詞」會歸零重新累積。\n互動紀錄與訊息數不受影響，此操作無法復原。", "This clears the counts for all ${wordFreqNow.size} words, and Common words starts again from zero.\nRecords and message counts are unaffected. This cannot be undone."),
            confirmLabel = L.t("清除", "Erase"),
            onConfirm = {
                viewModel.clearWordFreq()
                Toast.makeText(context, L.t("已清除常用詞統計", "Common words cleared"), Toast.LENGTH_SHORT).show()
                confirmAction = null
            },
            onDismiss = { confirmAction = null }
        )
        "abnormal" -> ConfirmDialog(
            title = L.t("清理異常紀錄", "Clean up bad records"),
            message = L.t("會刪除 $abnormalCount 筆停留時間超過 30 分鐘上限的紀錄，這些是舊版計時錯誤的產物。\n訊息紀錄不受影響，刪除後可在下方「復原」。", "This deletes $abnormalCount records whose chat time exceeds the 30-minute cap — leftovers from an old timing bug.\nMessage records are unaffected, and Undo below can bring them back."),
            confirmLabel = L.t("清理 $abnormalCount 筆", "Clean up $abnormalCount"),
            onConfirm = {
                val removed = viewModel.removeAbnormalRecords()
                abnormalCount = viewModel.countAbnormalRecords()
                Toast.makeText(context, L.t("已清理 $removed 筆異常紀錄", "$removed bad records cleaned up"), Toast.LENGTH_SHORT).show()
                confirmAction = null
            },
            onDismiss = { confirmAction = null }
        )
    }

    if (showGuideDialog) {
        UserGuideScreen { setShowGuideDialog(false) }
    }
    }
}

/**
 * 權限狀態列。
 * 狀態用「色點 + 短字」而不是一行純文字 —— 三個權限並排時，
 * 有沒有開必須一眼掃完，不能逐行讀。
 */
@Composable
fun PermissionRow(title: String, subtitle: String, isGranted: Boolean, declined: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontSize = T.Body, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 14.sp)
        }
        // ⚠️ 不要用「綠色膠囊 + 色點」表示正常狀態。
        //    正常本來就該安靜 —— 三個權限都開著時，三顆綠膠囊反而變成畫面上最搶眼的東西。
        //    已開啟＝低調灰字；未開啟＝橘字加箭號，把注意力留給真正需要動作的那一行。
        if (isGranted) {
            Text(L.t("已開啟", "On"), color = AppColors.TextTertiary, fontSize = T.Label,
                maxLines = 1, softWrap = false)
        } else {
            // 拒絕過兩次以上：使用者選擇不開，只留灰字，不再用橘色催
            val c = if (declined) AppColors.TextTertiary else AppColors.WorkText
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(L.t("未開啟", "Off"), color = c, fontWeight = if (declined) FontWeight.Normal else FontWeight.Bold,
                    fontSize = T.Label, maxLines = 1, softWrap = false)
                Text("›", fontSize = 17.sp, color = c,
                    maxLines = 1, softWrap = false, modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}

/**
 * 隱私權政策網址（GitHub Pages）。
 * ⚠️ 放在獨立的公開 repo「relatestats-privacy」—— 主 repo 是私人的，免費帳號的私人 repo 不能開 Pages。
 *    原始檔仍在本專案 docs/privacy-policy.html，改完要複製到那個 repo 的 index.html。
 * ⚠️ Play Console 填的網址必須跟這裡一樣。
 */
const val PLAY_STORE_URL = "https://play.google.com/store/apps/details?id=com.relatestats.app"

/**
 * Play 商店上的套件名。
 * ⚠️ 不要用 BuildConfig.APPLICATION_ID —— 開發版帶 ".debug" 後綴，
 *    拿去開商店只會得到「找不到這個應用程式」。商店上永遠是這一個。
 */
const val PLAY_PACKAGE = "com.relatestats.app"

/**
 * 贊助頁（Buy Me a Coffee）。
 *
 * ⚠️ 這杯咖啡**不能解鎖任何東西** —— 不給功能、不去廣告、不加額度。
 *    Google Play 的付款政策只在「款項換到 App 內的東西」時才要求走
 *    Play 帳務；純粹的贊助連結是可以的，但只要它跟任何功能掛勾，
 *    就變成繞過 Play 收費，會被下架。所以這一列永遠只是一個連結。
 * ⚠️ 一樣是丟 ACTION_VIEW 給瀏覽器，App 本身沒有網路權限。
 */
const val BUYMEACOFFEE_URL = "https://buymeacoffee.com/celinefu"

/**
 * 這一版的更新說明值不值得打斷使用者。
 *
 * ⚠️ 預設 **false**。只有真的改變使用方式的版本才設 true ——
 *    每一版都跳，第三次之後使用者就只會閉著眼睛按掉，
 *    真正重要的那次也會被一起按掉。
 *    平常的更新說明放在「設定 → 關於 → 更新紀錄」，想看的人自己會去看。
 * ⚠️ 發版時記得把它改回 false，不然下一版會繼承上一版的「重要」。
 */
const val WHATS_NEW_IMPORTANT = false

/**
 * 什麼樣的新版才值得自動跳出更新提示。
 *
 * ⚠️ `updatePriority` 是在**發布那一版時**設進 Play 的（0~5），
 *    由舊版的 App 讀出來——所以「這次重不重要」是你在發版時決定的，
 *    不是寫在 App 裡。設 >= 4 才跳。
 * ⚠️ 但 `inAppUpdatePriority` **只能透過 Play Developer API（Edits）設定**，
 *    Play Console 的網頁介面沒有這個欄位。沒設的話一律是 0，永遠不會自動跳。
 *    所以另外留一條退路：裝了太久沒更新（clientVersionStalenessDays）也會提醒一次。
 * ⚠️ 同一個新版只提醒一次。按了「稍後」就不要再追著問。
 */
const val UPDATE_PRIORITY_MIN = 4
const val UPDATE_STALE_DAYS = 30

/**
 * 更新紀錄，給使用者看的版本。
 *
 * ⚠️ 跟 docs/CHANGELOG.md 是兩份東西，不要直接把那邊的內容貼過來：
 *    那份寫的是「症狀／根因／修法」，給開發看的；這裡只寫
 *    「你會看到什麼不一樣」。
 * ⚠️ 新版加在最前面。只留最近 10 版，再往前的看 GitHub ——
 *    沒人會在手機上捲三十個版本。
 */
val RELEASE_NOTES: List<Pair<String, List<String>>> = listOf(
    "1.1.18" to listOf(
        "概況多了「做成分享圖」：訊息來自誰、幾點在聊、最常用的 App，整理成一張圖分享出去。有四種模板，比例和內容都可以自己選。",
        "深色模式下，按鈕上的字看得更清楚了。",
        "第一次開啟時會用一整頁說明無障礙服務收集什麼、用在哪裡，再由你決定要不要開。",
        "雲端備份停了會通知你，備份頁也會寫清楚從哪一天開始、為什麼沒成功。"
    ),
    "1.1.17" to listOf(
        "第一次使用時，只要先開「通知存取」就能開始。其他兩項權限等有了紀錄再問，不想開可以按「先不用」。",
        "從來沒開過無障礙服務的話，不會再收到「無障礙服務被關掉了」的通知。"
    ),
    "1.1.16" to listOf(
        "英文介面補上漏翻的地方：權限說明、第一次開啟的介紹、日期、聯絡人詳細資料與選單。中文介面的文字沒有變。",
        "切換語言之後，篩選與排序的按鈕會馬上跟著換，不用重開 App。"
    ),
    "1.1.15" to listOf(
        "從每日報告或分類的通知點進來時，會等開場畫面播完才打開，不再兩個疊在一起。",
        "開場畫面的記號不會再突然縮小，上方的時間和電量也看得清楚了。"
    ),
    "1.1.14" to listOf(
        "「設定 → 偵測診斷 → 複製紀錄」貼給開發者時，裡面的聊天室名字會自動換成代號（像「聯絡人#317」），不會把真名帶出去。你自己在畫面上看還是原本的名字。"
    ),
    "1.1.13" to listOf(
        "打開 App 多了一個開場畫面：記號、一條進度條、產品那句話。系統原本就會畫一張墨藍底的啟動圖，這一層接在它後面，所以看起來是同一張畫面長出文字，不是閃兩次。",
        "大約一秒，點一下就跳過，一次啟動只播一次。手機關掉動畫的話完全不會出現。"
    ),
    "1.1.12" to listOf(
        "每日報告的第一名下面會多一行小字，講今天跟平常哪裡不一樣——某個人佔掉大半、有人是這週第一次聊到、連續幾天都跟同一個人聊、互動都在晚上、人數比平常多或少。",
        "一天只講一句，挑最反常的那件事。今天沒有特別的事就不講，不會每天塞一句廢話給你。",
        "排行榜的頭像改用那個人的關係標籤顏色，跟正下方「跟誰聊」那條色帶對得起來了。"
    ),
    "1.1.11" to listOf(
        "每日報告改成先給人、再給數字：一打開就是今天聊最多的人，而且從三位加到五位。",
        "三張數字卡（訊息／對象／停留）降到最下面。它們適合回頭對照，不適合當開場白。",
        "英文版的總結句本來是中文句型套英文詞（\"today比yesterday多聊了一些\"），現在是正常的英文。"
    ),
    "1.1.10" to listOf(
        "使用說明與常見問題補上一件本來沒講的事：Android 系統層級的自動備份，會把設定、關係標籤、合併的帳號與常用詞同步到你自己的 Google 帳號（互動紀錄不在裡面），可以在手機的系統設定關掉。",
        "程式沒有改。是以前寫「所有資料只存在這支手機」寫得不夠準。"
    ),
    "1.1.9" to listOf(
        "備份檔拿掉了沒有用的「密碼」。那段做的不是真的加密，留著只會讓人誤以為檔案有保護。",
        "無障礙服務不再要求「讀取所有視窗」的權限——程式本來就只看最上層那一個。",
        "分享備份檔時開放的範圍縮到只剩那一個暫存資料夾。"
    ),
    "1.1.7" to listOf(
        "自己撥出去的通話不會再被歸到「分不出方向」。判斷方式跟原本一樣：對方打來一定先跳鈴響通知，我撥出去只有「通話中」——只是這個判斷以前漏了一條路沒套上。",
        "通話當下如果通知服務剛好在重啟，那一通還是會算「分不出方向」。沒看到誰先響的時候，寧可說不知道。",
        "舊的「分不出方向」紀錄補不回來。"
    ),
    "1.1.6" to listOf(
        "「設定 → 關於 → 版本」裡多了「檢查更新」—— 按下去會真的去問 Play 商店，告訴你是已經最新還是有新版可以更新。",
        "商店上有新版時，「版本」那一列會自己掛一句提醒，不會彈窗打斷你。",
        "按更新是在 App 裡背景下載，下載完才問你要不要重新啟動。"
    ),
    "1.1.5" to listOf(
        "永不記錄名單改成比對「名字長相」，名字裡的數字當通配 —— 封掉「收回讚 34」就連「收回讚 35」一起封，同一種東西不用封第二次。",
        "封鎖現在對通知、通話、停留時間四條路都有效，不會再從無障礙服務長回來。"
    ),
    "1.1.4" to listOf(
        "看別人的個人主頁、或在通話畫面，不會再被記成聊天室。",
        "通話的秒數本來就從通知拿，不會再跟停留時間重複計算。"
    ),
    "1.1.3" to listOf(
        "修正：IG／Messenger 通話時，同一通電話會被記成好幾十個聯絡人（名字後面的秒數每跳一次就多一個）。",
        "修正：說明文字裡的換行變成字面的「\\n」兩個字。",
        "英文版補完：時段、星期、常用詞的區間標籤，圖表圖例不再擠在一起。",
        "LINE 禮物、LINE 購物、LINE Pay 這類官方服務帳號不再被收成聯絡人。"
    ),
    "1.1.2" to listOf(
        "英文版完成：介面、使用說明、常見問題、通知與截圖模式都翻好了。",
        "切換在「設定 → 外觀 → 語言」（也可以跟著系統）。",
        "截圖模式的假名字也會跟著換成英文，分享的截圖不會中英混雜。"
    ),
    "1.1.1" to listOf(
        "「分享給朋友」改成分享 Play 商店連結（之前封測期間分享的是報名表）。"
    ),
    "1.1.0" to listOf(
        "英文版第一步：設定頁有「語言」可以切成 English（或跟著系統）。",
        "目前翻好的是介面；使用說明與常見問題還是中文，下一版補。",
        "英文介面的 LINE／IG 雜訊（N likes、Story、Keep Note…）也會被擋掉了。"
    ),
    "1.0.28" to listOf(
        "概況頁也能自訂了：日期列右邊的「☰ 排序」可以調整區塊順序、把用不到的藏起來。"
    ),
    "1.0.27" to listOf(
        "設定頁大整理：相似的功能收成一列，點進去再選。列數少了三分之一。",
        "偏好拆成「外觀」「通知」「偏好」三區，通知開關不用再整頁找兩次。",
        "「永不記錄名單」與「已保留的來源」合併成「例外名單」，固定出現。"
    ),
    "1.0.26" to listOf(
        "設定頁最下面的三個產品可以點了：壽星日開網站，Bandary 與 RelateStats 開 Play 商店。"
    ),
    "1.0.25" to listOf(
        "更新底層元件，修掉 Google Play 回報的三個技術問題。"
    ),
    "1.0.24" to listOf(
        "點進串文看貼文不會再被記成聊天室。",
        "「@2131955775」這類資源代碼、「24分鐘」這類時間標籤不再被收成聯絡人。",
        "通話統計的方向分類改成三欄等寬，不再東一塊西一塊。",
        "設定頁「關於」把版本、更新紀錄、前往商店更新併成一列。"
    ),
    "1.0.23" to listOf(
        "贊助那一列的說明改成「這個 App 不收費，咖啡是贊助作者」。"
    ),
    "1.0.22" to listOf(
        "許願改成直接開表單，不用在 App 裡打一次再寄一次。",
        "「備份與還原」改成整頁打開，不再是小彈窗。",
        "設定頁的分區更清楚，「關於」拿掉了多餘的灰色說明。"
    ),
    "1.0.21" to listOf(
        "許願板換成直接顯示大家送出的願望。送出後就會出現在上面，不要把真實姓名或聯絡方式寫進去。"
    ),
    "1.0.20" to listOf(
        "功能許願區多了「看大家的願望」，用瀏覽器打開公開的許願板。"
    ),
    "1.0.19" to listOf(
        "功能許願區多了「填表單許願」，直接送到開發者的清單，比 Email 可靠。",
        "按下去之前會先把你打的字複製好，到表單長按貼上就行。"
    ),
    "1.0.18" to listOf(
        "更新提示改成只有重要更新才跳，平常不會打擾你；同一版只提醒一次。",
        "想自己看有沒有新版：設定 → 關於 → 前往商店更新。"
    ),
    "1.0.17" to listOf(
        "有新版時會跳出更新提示，下載完再問你要不要重啟安裝。",
        "更新完第一次打開會跳出「這一版改了什麼」。"
    ),
    "1.0.16" to listOf(
        "備份收進「設定 → 備份 → 備份與還原」，點進去才看細節，設定頁不再被撐長。",
        "LINE 搜尋打的字、IG 限時動態介面、「[帳號] N 個新的讚」不再被收成聯絡人。"
    ),
    "1.0.15" to listOf(
        "設定頁「關於」多了「請我喝杯咖啡」。這個 App 不收費，咖啡是贊助作者，請不請都一樣好用。"
    ),
    "1.0.14" to listOf(
        "分析頁的常用詞會跟著日期篩選走了，不再是不管選什麼都一樣。",
        "逐日累積從這一版開始，只保留最近 90 天；選到更早的區間時卡片上會寫明。"
    ),
    "1.0.13" to listOf(
        "Threads 的「收回讚 34」這類計數按鈕不再被收成聯絡人。"
    ),
    "1.0.12" to listOf(
        "設定頁多了「關於」區：前往商店更新、更新紀錄、聯絡我們、版本資訊。",
        "點版本那一列會把版本與機型複製起來，回報問題時直接貼上就好。"
    ),
    "1.0.11" to listOf(
        "設定頁最下面的品牌區改成跟 Bandary、壽星日一致的排版，版本號移到最上面。"
    ),
    "1.0.10" to listOf(
        "滑 Threads／IG 動態牆時，不會再把貼文內文記成聊天室。",
        "名字讀起來像一整句話的，會被歸到「系統通知」，可在提醒卡還原。"
    ),
    "1.0.9" to listOf(
        "Threads 的「讚 92」這類計數按鈕不再被收成聯絡人。"
    ),
    "1.0.8" to listOf(
        "系統列顯示方式更新，舊版 Android 也能正確顯示無邊框畫面。"
    ),
    "1.0.7" to listOf(
        "聯絡人多選之後可以「合併」，一次把幾十個帳號歸到同一個人。",
        "綁定帳號可以搜尋後全選；多選列加了「完成」可以收掉勾選框。"
    ),
    "1.0.6" to listOf(
        "封測期間「分享給朋友」改成分享報名表。"
    ),
    "1.0.5" to listOf(
        "設定頁加上小數據所的品牌區與三個產品的連結。"
    ),
    "1.0.4" to listOf(
        "通話可以看到每一通各自多久，每個人的通話時長與停留時間分開顯示。"
    ),
    "1.0.3" to listOf(
        "通話統計加上總時長。",
        "IG／Threads 的動態推播不再被當成聯絡人。",
        "LINE 社群會歸到社群名稱，不再拆成一個個聯絡人。"
    )
)

/**
 * 英文版更新紀錄。
 *
 * ⚠️ 版本號與順序要跟 RELEASE_NOTES 一致 —— 更新後的「這一版改了什麼」
 *    是用 versionName 去這份清單裡找，對不到就只會顯示一句「沒有列出說明」。
 * ⚠️ 發新版時**兩份都要加**。只加中文的話，英文使用者的更新說明會缺一版。
 */
val RELEASE_NOTES_EN: List<Pair<String, List<String>>> = listOf(
    "1.1.18" to listOf(
        "Overview now has Make a share image: who your messages come from, when you chat and your top app, all in one picture. Pick from four templates and choose the size and what to include.",
        "Button text is easier to read in dark mode.",
        "The first time you open the app, a full page explains what the Accessibility service collects and why, and you decide whether to turn it on.",
        "If cloud backup stops working you get a notification, and the backup page shows since when and why."
    ),
    "1.1.17" to listOf(
        "Getting started now takes just Notification access. The other two permissions are only offered once you have some records, and you can tap Not now.",
        "If you never turned on the accessibility service, you no longer get a notification saying it was turned off."
    ),
    "1.1.16" to listOf(
        "Filled in the English text that was still missing: permission explanations, the first-run introduction, dates, contact details and menus.",
        "After switching language, the filter and sort buttons change right away, with no need to restart the app."
    ),
    "1.1.15" to listOf(
        "Opening the daily report or tagging from a notification now waits for the opening screen to finish, so the two no longer overlap.",
        "The mark on the opening screen no longer shrinks suddenly, and the clock and battery at the top stay readable."
    ),
    "1.1.14" to listOf(
        "When you copy the detection log (Settings \u2192 Detection diagnostics) to send to the developer, chat names in it are now swapped for codes like \"Contact#317\", so real names never leave your phone. On your own screen they still show in full."
    ),
    "1.1.13" to listOf(
        "Opening the app now has a proper opening screen: the mark, a progress bar and the one line about what this app is for. Android already draws an ink-navy launch image, and this sits right behind it, so it reads as one screen growing text rather than two flashes.",
        "About a second, tap to skip, once per launch. It never appears if animations are switched off on your phone."
    ),
    "1.1.12" to listOf(
        "One small line under the first name now tells you what was different about today \u2014 one person took most of it, someone you had not talked to all week, several days in a row with the same person, everything after 6 PM, more or fewer people than usual.",
        "Only one line a day, whichever is furthest from normal. On an ordinary day there is no line at all.",
        "Avatars in the list now take the colour of each person's relationship tag, so they match the band right below them."
    ),
    "1.1.11" to listOf(
        "The daily report leads with people instead of numbers: the ones you chatted with most are now the first thing you see, and the list went from three to five.",
        "The three number cards (messages, people, time) moved to the bottom. They are good for looking back, not for opening with.",
        "The summary line in English used to be a Chinese sentence with English words dropped in. It reads as English now."
    ),
    "1.1.10" to listOf(
        "The guide and FAQ now say something they left out: Android's own system backup syncs settings, relationship tags, merged accounts and common words to your own Google account (records are not included), and you can switch it off in your phone's settings.",
        "Nothing in the app changed. \"Everything stays on this phone\" was simply not accurate enough."
    ),
    "1.1.9" to listOf(
        "The backup file's \"password\" is gone. It was never real encryption, and leaving it in only suggested the file was protected.",
        "The accessibility service no longer asks to read every window — it only ever looked at the frontmost one.",
        "Sharing a backup now exposes only the one temporary folder it lives in."
    ),
    "1.1.7" to listOf(
        "Calls you place are no longer filed under Direction unknown. The tell is the same as before — an incoming call rings first, a call you place never does — it just was not applied on one of the two code paths.",
        "A call that happens while the notification service is restarting still counts as Direction unknown. If we did not see who rang first, we say so.",
        "Existing Direction unknown records cannot be recovered."
    ),
    "1.1.6" to listOf(
        "Settings → About → Version now has Check for updates — it really does ask the Play Store and tells you whether you are up to date or a newer build is available.",
        "When a newer build is live, the Version row quietly says so. No dialog.",
        "Updating downloads in the background inside the app, and only then asks whether to restart."
    ),
    "1.1.5" to listOf(
        "The never-record list now matches the shape of a name, with digits as wildcards — block \"34 likes\" and \"35 likes\" goes with it. No more blocking the same thing twice.",
        "A block now applies to notifications, calls and time in chat alike, so nothing grows back through the accessibility service."
    ),
    "1.1.4" to listOf(
        "Viewing someone's profile, or being on a call, is no longer recorded as a chat.",
        "Call duration already comes from the notification, so it no longer double-counts against time in chat."
    ),
    "1.1.3" to listOf(
        "Fixed: an IG or Messenger call was recorded as dozens of contacts — the timer after the name ticked and each tick made a new one.",
        "Fixed: line breaks in explanatory text showed up as a literal \"\\n\".",
        "English version finished off: time-of-day, weekday and word-range labels, and chart legends no longer collide.",
        "LINE's official service accounts (LINE Gift, LINE Shopping, LINE Pay…) are no longer collected as contacts."
    ),
    "1.1.2" to listOf(
        "The English version is complete: interface, user guide, FAQ, notifications and screenshot mode.",
        "Switch it under Settings → Appearance → Language (or leave it on Auto).",
        "Fake names in screenshot mode are now English too, so shared screenshots match the interface."
    ),
    "1.1.1" to listOf(
        "Share with a friend now shares the Play Store link (it shared a sign-up form during closed testing)."
    ),
    "1.1.0" to listOf(
        "First step of the English version: Settings now has a Language option.",
        "The interface is translated; the guide and FAQ follow in the next release.",
        "Noise from English LINE and Instagram interfaces (N likes, Story, Keep Note…) is filtered out too."
    ),
    "1.0.28" to listOf(
        "The Overview page is customisable now: ☰ Arrange, right of the date bar, reorders sections and hides the ones you don't use."
    ),
    "1.0.27" to listOf(
        "Big Settings clean-up: similar features collapse into one row that opens a chooser. A third fewer rows.",
        "Preferences split into Appearance, Notifications and Preferences, so both notification switches sit together.",
        "Never-record list and Kept sources merged into Exceptions, which is always visible."
    ),
    "1.0.26" to listOf(
        "The three products at the bottom of Settings are tappable: 壽星日 opens a website, Bandary and RelateStats open the Play Store."
    ),
    "1.0.25" to listOf(
        "Updated the underlying libraries, clearing three technical issues reported by Google Play."
    ),
    "1.0.24" to listOf(
        "Opening a thread to read a post is no longer recorded as a chat.",
        "Resource codes like \"@2131955775\" and time labels like \"24 minutes\" are no longer collected as contacts.",
        "Call direction is now three equal columns instead of scattered chips.",
        "About merges version, release notes and Update on Play Store into one row."
    ),
    "1.0.23" to listOf(
        "Reworded the sponsorship row: this app is free, and a coffee just supports the author."
    ),
    "1.0.22" to listOf(
        "Feature requests open the form directly, instead of typing once in the app and again in an email.",
        "Backup & restore opens as a full page rather than a small dialog.",
        "Clearer sections in Settings, and About lost its redundant grey captions."
    ),
    "1.0.21" to listOf(
        "The wish board now shows what people send as soon as they send it. Don't put real names or contact details in a wish."
    ),
    "1.0.20" to listOf(
        "Feature requests gained See everyone's wishes, which opens the public wish board in your browser."
    ),
    "1.0.19" to listOf(
        "Feature requests gained a form, which lands straight on the developer's list and is more reliable than email.",
        "What you typed is copied before the form opens, so you can just paste it in."
    ),
    "1.0.18" to listOf(
        "Update prompts now only appear for important updates, and each version is only offered once.",
        "To check yourself: Settings → About → Update on Play Store."
    ),
    "1.0.17" to listOf(
        "A prompt appears when a new version is available, and asks about restarting once it has downloaded.",
        "Opening the app after an update shows what changed."
    ),
    "1.0.16" to listOf(
        "Backup moved into Settings → Data → Backup & restore, so the Settings page is no longer stretched out.",
        "Text typed into LINE search, Instagram's story interface and \"[account] N new likes\" are no longer collected as contacts."
    ),
    "1.0.15" to listOf(
        "Settings → About gained Buy me a coffee. The app is free and the coffee just supports the author — it works the same either way."
    ),
    "1.0.14" to listOf(
        "Common words on the Insights page follow the date filter instead of showing the same thing for every range.",
        "Day-by-day counting starts with this version and keeps 90 days; earlier ranges say so on the card."
    ),
    "1.0.13" to listOf(
        "Counters like Threads' \"Unlike 34\" are no longer collected as contacts."
    ),
    "1.0.12" to listOf(
        "Settings gained an About section: update, release notes, contact and version.",
        "Tapping the version row copies your version and phone model, ready to paste into a bug report."
    ),
    "1.0.11" to listOf(
        "The brand block at the bottom of Settings now matches Bandary and 壽星日, with the version moved to the top."
    ),
    "1.0.10" to listOf(
        "Scrolling the Threads or Instagram feed no longer records post text as a chat.",
        "Names that read like a whole sentence are filed under System notice, and can be restored from the notice card."
    ),
    "1.0.9" to listOf(
        "Counters like Threads' \"Like 92\" are no longer collected as contacts."
    ),
    "1.0.8" to listOf(
        "Reworked how the system bars are handled, so edge-to-edge displays correctly on older Android too."
    ),
    "1.0.7" to listOf(
        "Select several contacts and Merge puts dozens of accounts under one person at once.",
        "Linking accounts supports search-then-select-all, and Done closes the tick boxes."
    ),
    "1.0.6" to listOf(
        "During closed testing, Share with a friend shares the sign-up form."
    ),
    "1.0.5" to listOf(
        "Added the 小數據所 brand block and links to the three products at the bottom of Settings."
    ),
    "1.0.4" to listOf(
        "Calls show how long each one lasted, with call time and chat time listed separately per person."
    ),
    "1.0.3" to listOf(
        "Calls gained a total duration.",
        "Feed pushes from Instagram and Threads are no longer treated as contacts.",
        "LINE communities are filed under the community name instead of split into individual contacts."
    )
)

/**
 * 更新紀錄照語言切換。
 * ⚠️ 用 get()：L.lang 可以在執行期改，存成 val 會定在第一次讀到的語言。
 */
val releaseNotes: List<Pair<String, List<String>>> get() = if (L.isEn) RELEASE_NOTES_EN else RELEASE_NOTES

/**
 * 品牌標語。
 * ⚠️ 要跟商店「簡短說明」的第一句一字不差（docs/play/SUBMISSION.md），
 *    也要跟社群宣傳圖上的那句一樣。品牌就是同一句話到處都一樣 ——
 *    改一邊沒改另一邊，比沒寫還糟。
 * ⚠️ 分享文案、設定頁頁尾、首次啟動引導頁都從這裡取，不要各寫一份。
 */
/**
 * 品牌層的字串。
 *
 * ⚠️ 品牌是「小數據所」，不是 RelateStats。RelateStats 只是它底下的三個產品之一
 *    （另外兩個是壽星日、Bandary）。完整規範是三個專案共用的那份 BRAND.md，
 *    見本專案 docs/BRAND.md 指到的位置。
 * ⚠️ 「日子有數」是**品牌** tagline；「看見你把時間花在誰身上」是 **RelateStats
 *    這個產品**的一句話。規範明文寫「兩個不同的東西，不要混用」——
 *    不要互換、不要合併成一句。
 * ⚠️ 品牌只出現在三個地方：署名層（頁尾、about）、開發者層（Play 開發者名稱）、
 *    對外帳號層（Threads、GitHub）。**不要把品牌名稱或品牌色（amber #F2A73B）
 *    放進 App 介面**，也不要為了品牌去動 App 自己的 icon 與商店主題圖片。
 */
/**
 * 顯示用的版本字串，例：`1.0.1 (78)`。
 *
 * ⚠️ 一定要把 build 號（versionCode）一起寫出來。
 *    versionName 在上架前的迭代不會每次都動，build 73 到 77 全都顯示「v1.0.0」，
 *    使用者回報問題時根本分不出手機上裝的是哪一版，
 *    連「你更新了沒」都沒辦法判斷。
 * ⚠️ 崩潰報告、意見回饋、許願都要帶這個字串，不要只帶 versionName。
 */
val APP_VERSION: String get() = BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")"

const val BRAND_HOUSE = "小數據所"
const val BRAND_HOUSE_TAGLINE = "日子有數"
/** 標準署名，用在頁尾 */
const val BRAND_SIGNATURE = "小數據所 · 日子有數"
/**
 * 個人署名，用在頁尾版權那一行。
 * ⚠️ 分隔符是「 · 」，跟 Bandary 與壽星日的頁尾一致。
 *    三個 App 的這一行要一模一樣，不要在這裡自己改成其他符號。
 */
const val BRAND_AUTHOR = "小數據所 · Celine Fu"

/**
 * Positioning statement。
 * ⚠️ 跟 tagline（日子有數）是兩個不同的東西，規範明文寫不要混用。
 *    tagline 跟記號綁在一起；這句只出現在「需要一句話說明白」的地方，
 *    設定頁的品牌區就是其中之一（網站頁尾也是這樣放）。
 */
const val BRAND_POSITIONING = "把沒人在記的生活，變成你看得懂的數據。"

/**
 * 小數據所旗下三個產品。
 * ⚠️ App 沒有網路權限，這些連結是丟 ACTION_VIEW 給瀏覽器開的，
 *    跟「隱私權政策」入口同一個做法，App 本身不連線。
 * ⚠️ 網址失效時整列會變成沒反應的字。改網址要同時改這裡與
 *    docs/play/SUBMISSION.md、社群貼文裡的連結。
 */
/**
 * 三個產品的目的地，**全部帶 UTM**。
 *
 * ⚠️ App 沒有 `INTERNET` 權限，量不到任何東西 ——
 *    所以轉換要在**目的地**量，不是在 App 裡量：
 *      · Play 商店：`&referrer=utm_source%3D...`，
 *        Play Console →「使用者客戶開發」報表看得到來源。
 *      · 壽星日網站：`?utm_source=...`，網站自己的分析看得到。
 *    這是唯一不用加網路權限也能知道「有多少人從 App 點過去」的做法。
 * ⚠️ `utm_campaign` 用**放置位置**命名（footer、about…），
 *    不是用產品名。同一個產品之後可能出現在好幾個地方，
 *    用位置命名才分得出是哪一處帶來的。
 * ⚠️ Play 的 referrer 參數整串要 **URL-encode**（`%3D` 是 `=`、`%26` 是 `&`），
 *    沒編碼的話 Play 只會收到第一段，後面全部丟掉。
 */
const val UTM_FOOTER = "utm_source=relatestats&utm_medium=app&utm_campaign=footer"
private const val UTM_FOOTER_ENC = "utm_source%3Drelatestats%26utm_medium%3Dapp%26utm_campaign%3Dfooter"

const val SHOUXINGRI_URL = "https://birthdaydeals.celine-fu-work.workers.dev/?" + UTM_FOOTER
const val BANDARY_STORE_URL =
    "https://play.google.com/store/apps/details?id=com.bandary.app&referrer=" + UTM_FOOTER_ENC
const val RELATESTATS_STORE_URL =
    "https://play.google.com/store/apps/details?id=com.relatestats.app&referrer=" + UTM_FOOTER_ENC
/**
 * 「分享給朋友」用的商店連結。
 *
 * ⚠️ campaign 用 `share` 不是 `footer` —— 這兩個位置的意義完全不同：
 *    footer 是「在 App 裡逛到」，share 是「被朋友推薦」。
 *    混成同一個 campaign 就分不出口碑帶來多少安裝，
 *    而那通常是最值得知道的那個數字。
 * ⚠️ referrer 整串要 URL-encode，沒編碼 Play 只會收到第一段。
 */
const val RELATESTATS_SHARE_URL =
    "https://play.google.com/store/apps/details?id=com.relatestats.app&referrer=" +
        "utm_source%3Drelatestats%26utm_medium%3Dapp%26utm_campaign%3Dshare"

/**
 * 封測報名表。
 * ⚠️ `IN_CLOSED_BETA` 關掉之後這兩個常數就沒有地方在用了，
 *    但先留著不要刪 —— 之後如果再開一輪封測，改一個布林值就回得去。
 */
const val RELATESTATS_BETA_URL = "https://forms.gle/6HT4LzRSsPA76b6s7"
const val BANDARY_BETA_URL = "https://forms.gle/FhBJgWBWb72MCg5x5"

/**
 * 還在封閉測試嗎。
 *
 * ⚠️ 封測期間「分享給朋友」不能分享 Play 連結 ——
 *    商店頁還沒過審，朋友點進去只會看到「找不到這個頁面」。
 *    這種第一印象比沒分享還糟。改成分享封測報名表。
 * ⚠️ 商店頁上線後把這裡改成 false，分享就自動換回 Play 連結。
 *    只有這一個開關，不要在別的地方再判斷一次。
 */
const val IN_CLOSED_BETA = false

/** ⚠️ RelateStats **這個產品**的一句話，不是品牌 tagline（見 BRAND_HOUSE_TAGLINE）。 */
const val PRODUCT_TAGLINE = "看見你把時間花在誰身上"

const val PRIVACY_POLICY_URL = "https://afortunadofu-bot.github.io/relatestats-privacy/"

/**
 * 開 Play 商店的本 App 頁面。
 *
 * ⚠️ App 沒有網路權限，**查不到**有沒有新版 —— 只能把使用者送到商店自己看。
 *    所以按鈕不要寫「檢查更新」，那會讓人以為真的查過了。
 * ⚠️ 先試 market://（直接跳 Play App），失敗才退回網頁版。
 *    有些機器沒有 Play 服務，兩個都會失敗，這時給一句提示就好。
 */
fun openPlayStore(context: Context) {
    val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + PLAY_PACKAGE))
    if (runCatching { context.startActivity(market) }.isSuccess) return
    if (runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_STORE_URL))) }.isSuccess) return
    Toast.makeText(context, L.t("找不到 Play 商店", "Play Store not found"), Toast.LENGTH_SHORT).show()
}

/**
 * 開郵件 App 寄給開發者。
 * ⚠️ 沒有郵件 App 就把信箱複製起來 —— App 沒有網路權限，不可能自己送出，
 *    一定要留一條使用者自己能走的路。
 */
fun contactDeveloper(context: Context, subject: String = "RelateStats") {
    val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + FEEDBACK_EMAIL))
        .putExtra(Intent.EXTRA_SUBJECT, subject)
    if (runCatching { context.startActivity(mail) }.isSuccess) return
    (context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager)
        ?.setPrimaryClip(android.content.ClipData.newPlainText(L.t("RelateStats 信箱", "RelateStats email"), FEEDBACK_EMAIL))
    Toast.makeText(context, L.t("找不到郵件 App，信箱已複製", "No mail app found — the address was copied"), Toast.LENGTH_SHORT).show()
}

/**
 * 用瀏覽器開一個網址。
 * ⚠️ App 沒有網路權限，這只是把網址交給瀏覽器，App 本身不連線 ——
 *    跟「隱私權政策」入口同一個做法。不要因為要顯示網頁內容就去加 INTERNET。
 */
fun openUrl(context: Context, url: String) {
    if (url.isBlank()) return
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, L.t("找不到瀏覽器", "No browser found"), Toast.LENGTH_SHORT).show() }
}

/** 開系統權限頁。⚠️ 一律先經過 PermissionDisclosureDialog，不要直接呼叫。 */
fun openPermissionSettings(context: Context, kind: String) {
    val svc = when (kind) {
        "notif" -> ComponentName(context, RelateNotificationService::class.java)
        "access" -> ComponentName(context, ChatTrackerService::class.java)
        else -> null
    }
    val action = when (kind) {
        "notif" -> Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
        "access" -> Settings.ACTION_ACCESSIBILITY_SETTINGS
        else -> Settings.ACTION_USAGE_ACCESS_SETTINGS
    }
    /**
     * ⚠️ 使用者最常卡在「跳過去之後在一整頁陌生選項裡找不到我們」。
     *    這裡盡量把他直接送到那一列：
     *    - 通知存取：Android 11 起有「單一 App 的通知存取」頁，一按就是開關。
     *    - 其餘：帶 :settings:fragment_args_key，多數機型（含三星）會自動捲到
     *      並標示我們那一列；不認得的機型會忽略，退回一般清單，不會出錯。
     * ⚠️ 深層頁面在少數機型上會直接丟例外，所以一定要留一條退路回一般清單。
     */
    val direct = if (kind == "notif" && Build.VERSION.SDK_INT >= 30 && svc != null) {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
            .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, svc.flattenToString())
    } else null

    val listIntent = Intent(action).apply {
        svc?.let { c ->
            val key = c.flattenToString()
            putExtra(":settings:fragment_args_key", key)
            putExtra(":settings:show_fragment_args", Bundle().apply { putString(":settings:fragment_args_key", key) })
        }
    }
    /**
     * ⚠️ 系統設定頁一打開就蓋住 App，剛才在對話框看到的步驟就看不到了。
     *    用 Toast 把「到了那頁要按哪一個」一起帶過去 ——
     *    使用者卡住的幾乎都是這一步（尤其無障礙要先進「已安裝的應用程式」）。
     */
    val hint = when (kind) {
        "notif" -> L.t("找到「RelateStats 通知監聽」，把開關打開", "Find \"RelateStats notification listener\" and turn it on")
        "access" -> L.t("往下找「已安裝的應用程式」→「RelateStats 停留時間監測」→ 打開開關", "Installed apps → \"RelateStats chat-time monitor\" → turn it on")
        else -> L.t("在清單裡找「RelateStats」，打開「允許使用記錄存取權」", "Find \"RelateStats\" and turn on \"Permit usage access\"")
    }
    val ok = (direct != null && runCatching { context.startActivity(direct) }.isSuccess) ||
        runCatching { context.startActivity(listIntent) }.isSuccess
    if (ok) Toast.makeText(context, hint, Toast.LENGTH_LONG).show()
}

/**
 * 權限的明確揭露（Google Play「使用者資料」政策要求的 Prominent Disclosure）。
 *
 * ⚠️ 規定：把使用者送去系統設定開權限**之前**，必須在 App 內用專門的畫面講清楚
 *    讀什麼、拿來做什麼、存在哪、會不會分享，而且要使用者主動按「同意」。
 *    只寫在隱私權政策、或引導頁的一句話都不算數。
 * ⚠️ 所有開權限的入口都要走這裡（設定頁、概況頁的警告卡）。新增入口時不要直接 startActivity。
 * ⚠️ 英文要跟 values-en/strings.xml 的 accessibility_desc 與服務名稱一致，改一邊要改另一邊。
 * ⚠️ 文字要跟 docs/play/SUBMISSION.md 的申報內容、docs/privacy-policy.html 一致 —— 審核會對照。
 */
@Composable
fun PermissionDisclosureDialog(kind: String, onAgree: () -> Unit, onDismiss: () -> Unit) {
    // 無障礙服務有自己的整頁說明，跟第一次開 App 看到的是同一頁，由 AccessDisclosureGate 畫。
    // ⚠️ 不要改回用 Dialog 包：有些手機上「滿版 Dialog」會從狀態列下面開始、也拿不到系統列的邊界，
    //    整頁往下偏，底部的「同意並前往設定」會被導覽列蓋住。
    if (kind == "access") {
        LaunchedEffect(Unit) { DataRepository.accessPageOpen.value = true; onDismiss() }
        return
    }
    val (title, items) = when (kind) {
        "notif" -> L.t("通知存取", "Notification access") to listOf(
            L.t("會讀取", "Reads") to L.t("LINE、Messenger、Instagram、WhatsApp、Telegram、Threads 與電話 App 的通知：寄件人名稱、App 名稱、時間與訊息文字。", "Notifications from LINE, Messenger, Instagram, WhatsApp, Telegram, Threads and the phone app: sender name, app name, time and message text."),
            L.t("用來", "Used to") to L.t("計算你跟每個人的訊息數、聊天時段與常用詞。", "Count messages per person, when you chat, and common words."),
            L.t("訊息文字", "Message text") to L.t("只拆成詞並累計次數，不保存訊息原文。", "Only split into words and counted. The original message is never stored."),
            L.t("其他 App", "Other apps") to L.t("的通知會直接略過，不記錄。", "Their notifications are skipped and never recorded.")
        )
        else -> L.t("使用紀錄存取", "Usage access") to listOf(
            L.t("會讀取", "Reads") to L.t("各 App 在前景使用的時間長度。", "How long each app is used in the foreground."),
            L.t("用來", "Used to") to L.t("計算聊天 App 佔你手機總使用時間的比例。", "Work out what share of your screen time goes to chat apps.")
        )
    }

    /**
     * 到了系統設定要按哪些按鈕。
     * ⚠️ 這三個權限都藏在系統設定的深處，尤其無障礙服務要先點進
     *    「已下載的應用程式」才看得到 App 清單 —— 沒有步驟說明，
     *    使用者進去看到一整頁陌生選項就直接退出來了。
     * ⚠️ 機型的字樣會有差異，所以寫「或」把常見的講法都列出來，
     *    不要只寫某一家的名稱。
     */
    val steps = when (kind) {
        "notif" -> listOf(
            L.t("按下面的「同意並前往設定」。Android 11 以上會直接開到 RelateStats 這一頁；舊一點的系統會開一份清單，在裡面找「RelateStats 通知監聽」。", "Tap \"Agree and open settings\" below. On Android 11 and later it opens the RelateStats page directly; older versions show a list, where you pick \"RelateStats notification listener\"."),
            L.t("把開關打開。", "Turn the switch on."),
            L.t("系統跳出確認視窗時按「允許」。", "When the system asks you to confirm, tap \"Allow\"."),
            L.t("按返回鍵回到 RelateStats 就完成了。", "Go back to RelateStats and you're done.")
        )
        else -> listOf(
            L.t("按下面的「同意並前往設定」，會跳到系統的「使用資訊存取權」清單。", "Tap \"Agree and open settings\" below to open the system Usage access list."),
            L.t("在清單裡找到「RelateStats」，點進去。", "Find \"RelateStats\" in the list and open it."),
            L.t("把「允許使用記錄存取權」打開。", "Turn on \"Permit usage access\"."),
            L.t("按返回鍵回到 RelateStats 就完成了。", "Go back to RelateStats and you're done.")
        )
    }

    /**
     * ⚠️ 為什麼不做成 App 內按一下就同意的彈窗：
     *    通知存取與無障礙服務是 Android 的特殊權限，**規定**只能在系統設定裡由
     *    使用者親手打開，沒有任何 API 可以讓 App 自己要到、也沒有執行階段的授權彈窗。
     *    能做的只有「把人送到正確的那一頁」＋「講清楚要按什麼」。
     *    使用紀錄存取同理。不要再花時間找繞過去的方法。
     */
    val stepNote = if (kind == "usage") null
    else L.t("這項權限 Android 規定只能在系統設定裡開，App 沒辦法用彈窗代替。下面照著按就好。", "Android only lets you turn this on in system settings; an app can't do it with a popup. Just follow these steps.")
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = { Text(L.t("開啟「$title」前請先了解", "Before you turn on \"$title\""), fontWeight = FontWeight.Black, fontSize = 17.sp, color = AppColors.TextPrimary) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                items.forEach { (k, v) ->
                    Row(modifier = Modifier.padding(bottom = 10.dp)) {
                        Text(k, fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextSecondary,
                            modifier = Modifier.width(64.dp))
                        Text(v, fontSize = T.Body, color = AppColors.TextPrimary, lineHeight = 20.sp, modifier = Modifier.weight(1f))
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(10.dp))
                        .background(AppColors.SurfaceAlt).padding(10.dp)
                ) {
                    Text(L.t("開啟步驟", "How to turn it on"), fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextPrimary)
                    stepNote?.let {
                        Text(it, fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 2.dp))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    steps.forEachIndexed { i, step ->
                        Row(modifier = Modifier.padding(top = if (i == 0) 0.dp else 4.dp)) {
                            Text(
                                "${i + 1}.", fontSize = T.Micro, fontWeight = FontWeight.Black,
                                color = AppColors.ActiveBlue, modifier = Modifier.width(18.dp)
                            )
                            Text(step, fontSize = T.Micro, color = AppColors.TextSecondary,
                                lineHeight = 17.sp, modifier = Modifier.weight(1f))
                        }
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp).clip(RoundedCornerShape(10.dp))
                        .background(AppColors.FriendBg).padding(10.dp)
                ) {
                    Text(L.t("資料只存在這支手機", "Your data stays on this phone"), fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.FriendText)
                    Text(L.t("本 App 沒有網路權限，無法把資料傳出手機，開發者也看不到。會離開手機的只有備份，而且都進你自己的 Google 帳號：你綁定的雲端備份，以及 Android 系統層級的自動備份（同步設定與名單，可在系統設定關掉）。隨時可以到系統設定關閉權限，或在 App 內清除資料。", "This app has no internet permission, so it cannot send anything off your phone and the developer cannot see it. Only backups leave, and both go to your own Google account: the cloud backup you link yourself, and Android's system backup (settings and lists, switchable off in system settings). You can revoke the permissions in system settings or erase the data in the app at any time."),
                        fontSize = T.Micro, color = AppColors.FriendText, lineHeight = 16.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = onAgree, colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)) { Text(L.t("同意並前往設定", "Agree and open settings"), maxLines = 1, softWrap = false) }
        },
        dismissButton = {
            TextButton(onClick = { DataRepository.notePermissionDeclined(kind); onDismiss() }) {
                Text(L.t("不同意", "Decline"), color = AppColors.TextSecondary)
            }
        }
    )
}

/**
 * 第一次進主畫面之前，先給看無障礙服務的說明頁。
 *
 * ⚠️ Google Play 規定這份說明要在**一般使用流程**裡出現，不能要使用者自己去選單或設定裡找。
 *    1.1.17 改成「有紀錄之後才問」，審查人員的手機沒有紀錄，1.1.18（128）因此被退件。
 *    不要再把它往後藏，也不要跟其他權限的說明併在一起。
 * ⚠️ 已經開著、開過、或回答過的人不會再看到。
 */
@Composable
fun AccessDisclosureGate(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val asked by DataRepository.accessAsked.collectAsState()
    val everOn by DataRepository.accessEverOn.collectAsState()
    // 按返回鍵只是這次先離開，不算同意也不算拒絕，下次開 App 會再問
    var later by rememberSaveable { mutableStateOf(false) }
    if (asked || everOn || later || remember { isAccessibilityServiceEnabled(context, ChatTrackerService::class.java) }) {
        AccessDisclosureOverlay(content)
        return
    }
    BackHandler { later = true }
    AccessDisclosureScreen(
        onAgree = { DataRepository.markAccessAsked(); openPermissionSettings(context, "access") },
        onDecline = { DataRepository.markAccessAsked(); DataRepository.notePermissionDeclined("access") }
    )
}

/** 從首頁或設定點「無障礙服務」時，把說明頁蓋在主畫面上。底下的畫面留著，關掉後停在原本的位置 */
@Composable
private fun AccessDisclosureOverlay(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val open by DataRepository.accessPageOpen.collectAsState()
    val close = { DataRepository.accessPageOpen.value = false }
    Box(modifier = Modifier.fillMaxSize()) {
        // 蓋住的時候，報讀軟體不要讀到底下的畫面
        Box(modifier = if (open) Modifier.fillMaxSize().clearAndSetSemantics { } else Modifier.fillMaxSize()) { content() }
        if (open) {
            BackHandler { close() }
            // Surface 會擋住點擊，不會按到底下的按鈕
            Surface(modifier = Modifier.fillMaxSize(), color = AppColors.Background) {
                AccessDisclosureScreen(
                    onAgree = { DataRepository.markAccessAsked(); close(); openPermissionSettings(context, "access") },
                    onDecline = { DataRepository.markAccessAsked(); DataRepository.notePermissionDeclined("access"); close() }
                )
            }
        }
    }
}

/**
 * 無障礙服務的明確揭露（Prominent Disclosure），整頁、只講這一項。
 *
 * ⚠️ 第一段用 Google 建議的句型（收集什麼、用在哪個功能、什麼情況下），
 *    而且要直接寫出「AccessibilityService API」。
 * ⚠️ 同意／不同意固定在底部，不用捲動就看得到。返回鍵不算同意。
 * ⚠️ 文字要跟 strings.xml 的 accessibility_desc（中英文）、docs/privacy-policy.html、
 *    docs/play/SUBMISSION.md 一致。改一個就要一起改。
 */
@Composable
fun AccessDisclosureScreen(onAgree: () -> Unit, onDecline: () -> Unit) {
    val rows = listOf(
        L.t("收集什麼", "What it collects") to L.t("聊天室名稱、是哪個 App、開始和結束的時間。為了找出名稱會檢查畫面上的文字，其他文字不會存下來。", "The chat name, which app it is in, and when you opened and left it. To find the name it checks the text on screen; nothing else is saved."),
        L.t("什麼時候", "When") to L.t("你使用 LINE、Messenger、Instagram、WhatsApp、Telegram、Threads 或電話 App 時。就算沒有打開 RelateStats 也會記錄。", "While you use LINE, Messenger, Instagram, WhatsApp, Telegram, Threads or the phone app, even when RelateStats is not open."),
        L.t("不會做的事", "What it never does") to L.t("不會保存訊息內容，也不會代替你點擊、輸入或更改設定。", "It never saves message content, and never taps, types or changes settings for you."),
        L.t("會給誰看", "Who can see it") to L.t("只有你。資料存在這支手機，App 沒有網路權限，不會分享給開發者或其他人。會離開手機的只有備份，而且是存到你自己的 Google 帳號。", "Only you. The data stays on this phone. The app has no internet permission and shares nothing with the developer or anyone else. Only backups leave the phone, and they go to your own Google account.")
    )
    val steps = listOf(
        L.t("按「同意並前往設定」", "Tap \"Agree and open settings\""),
        L.t("點「已安裝的應用程式」（或「已下載的應用程式」）", "Open \"Installed apps\" (or \"Downloaded apps\")"),
        L.t("點「RelateStats 停留時間監測」，打開開關，再按「允許」", "Open \"RelateStats chat-time monitor\", turn it on, then tap \"Allow\"")
    )
    Column(modifier = Modifier.fillMaxSize().background(AppColors.Background).systemBarsPadding()) {
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 20.dp)) {
            BrandMark(markSize = 34.dp)
            Text(L.t("要開啟「無障礙服務」嗎？", "Turn on the Accessibility service?"),
                fontSize = 22.sp, fontWeight = FontWeight.Black, color = AppColors.TextPrimary, lineHeight = 30.sp,
                modifier = Modifier.padding(top = 14.dp))
            Text(L.t("RelateStats 會透過 AccessibilityService API（無障礙服務）收集你打開的聊天室名稱和時間，用來計算你在每個聊天室停留多久。",
                "RelateStats uses the AccessibilityService API to collect the name of the chat you have open and the time, so it can measure how long you spend in each chat."),
                fontSize = 15.sp, color = AppColors.TextPrimary, lineHeight = 23.sp, modifier = Modifier.padding(top = 10.dp, bottom = 16.dp))
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(D.Radius)).background(AppColors.Surface)
                .border(1.dp, AppColors.BorderLight, RoundedCornerShape(D.Radius)).padding(horizontal = 14.dp, vertical = 4.dp)) {
                rows.forEachIndexed { i, (k, v) ->
                    if (i > 0) HorizontalDivider(color = AppColors.BorderLight)
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        Text(k, fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.ActiveBlue)
                        Text(v, fontSize = T.Body, color = AppColors.TextPrimary, lineHeight = 20.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
            Text(L.t("本 App 不是身障輔助工具。不開也能用，只是沒有停留時間；之後可以到「設定 → 服務」再開或關掉。",
                "This app is not an accessibility aid. It works without this, just with no time spent in chats. You can turn it on or off later under Settings → Services."),
                fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 18.sp, modifier = Modifier.padding(top = 12.dp))
            Text(L.t("怎麼開", "How to turn it on"), fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.TextPrimary,
                modifier = Modifier.padding(top = 16.dp, bottom = 2.dp))
            steps.forEachIndexed { i, step ->
                Row(modifier = Modifier.padding(top = 4.dp)) {
                    Text("${i + 1}.", fontSize = T.Label, fontWeight = FontWeight.Black, color = AppColors.ActiveBlue, modifier = Modifier.width(18.dp))
                    Text(step, fontSize = T.Label, color = AppColors.TextSecondary, lineHeight = 18.sp, modifier = Modifier.weight(1f))
                }
            }
        }
        HorizontalDivider(color = AppColors.BorderLight)
        // ⚠️ 上下排，不要並排：字體放大或螢幕窄的時候，並排會把「同意並前往設定」切掉。文字也要允許換行。
        Column(modifier = Modifier.fillMaxWidth().background(AppColors.Surface).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAgree, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.ActiveBlue)) {
                Text(L.t("同意並前往設定", "Agree and open settings"), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            OutlinedButton(onClick = onDecline, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AppColors.BorderStrong)) {
                Text(L.t("不同意", "Decline"), color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * 挑每晚回顧的時間。
 * ⚠️ 不用系統的 TimePickerDialog：那張是平台主題，App 是固定淺色主題，
 *    深色模式下會跳出一張白底的系統對話框，跟整個 App 對不起來。
 * ⚠️ 分鐘只給 00/15/30/45 四個選項 —— 回顧通知本來就有一小時的窗
 *    （setWindow，見 DailyRecap），給到分秒只是假精確。
 */
@Composable
fun RecapTimeDialog(hour: Int, minute: Int, onPick: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    var h by remember { mutableStateOf(hour) }
    var m by remember { mutableStateOf(minute.let { mi -> listOf(0, 15, 30, 45).minByOrNull { Math.abs(it - mi) } ?: 0 }) }
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = { Text(L.t("每晚回顧時間", "Recap time"), fontWeight = FontWeight.Black, fontSize = 17.sp, color = AppColors.TextPrimary) },
        text = {
            Column {
                Text(
                    String.format(Locale.US, "%02d:%02d", h, m),
                    fontSize = 32.sp, fontWeight = FontWeight.Black, color = AppColors.ActiveBlue,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), textAlign = TextAlign.Center
                )
                Text(L.t("小時", "h"), fontSize = T.Micro, fontWeight = FontWeight.Black, color = AppColors.TextTertiary)
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(24) { v ->
                        val on = v == h
                        Text(
                            String.format(Locale.US, "%02d", v),
                            fontSize = T.Body, fontWeight = if (on) FontWeight.Black else FontWeight.Medium,
                            color = if (on) AppColors.OnAccent else AppColors.TextPrimary,
                            maxLines = 1, softWrap = false,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                                .background(if (on) AppColors.ActiveBlue else AppColors.SurfaceAlt)
                                .clickable { h = v }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                Text(L.t("分鐘", "min"), fontSize = T.Micro, fontWeight = FontWeight.Black, color = AppColors.TextTertiary,
                    modifier = Modifier.padding(top = 14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0, 15, 30, 45).forEach { v ->
                        val on = v == m
                        Text(
                            String.format(Locale.US, "%02d", v),
                            fontSize = T.Body, fontWeight = if (on) FontWeight.Black else FontWeight.Medium,
                            color = if (on) AppColors.OnAccent else AppColors.TextPrimary,
                            textAlign = TextAlign.Center, maxLines = 1, softWrap = false,
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                                .background(if (on) AppColors.ActiveBlue else AppColors.SurfaceAlt)
                                .clickable { m = v }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
                Text(
                    L.t("實際發送會落在這個時間之後的一小時內 —— 系統會挑省電的時機發，不會分秒不差。", "It actually arrives within the hour after this time — the system picks a power-efficient moment rather than firing on the dot."),
                    fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = { onPick(h, m); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)) { Text(L.t("設定", "Settings"), maxLines = 1, softWrap = false) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) }
        }
    )
}

/**
 * 功能許願板（外部網頁，用瀏覽器開）。
 *
 * ⚠️ App 沒有 INTERNET 權限，也不會為了許願區去加。
 *    「App 沒有網路權限、資料無法離開這支手機」是隱私權政策、資料安全性申報、
 *    無障礙聲明與商店文案共同的基礎，加了就全部要重寫重報。
 *    許願板是外部網頁，App 只是丟一個 ACTION_VIEW 給瀏覽器，本身不連線。
 * ⚠️ 兩個網址空著的時候，許願區只會顯示「用 Email 寄出」那條路，
 *    不會出現點了沒反應的按鈕。建好表單把網址填進來就會自動出現。
 *    建立步驟見 docs/WISHLIST.md。
 */
const val WISHLIST_FORM_URL = "https://forms.gle/hwgPeSLk4zkG9scj6"
/**
 * 公開許願板。
 *
 * ⚠️ 這是 Google 試算表的「發布到網路」網址（pubhtml），**不是共用連結**。
 *    發布只開放指定的那一張工作表；共用是整份文件，
 *    而那份試算表裡還有封測報名的回應。兩者不能互換。
 * ⚠️ 網址裡的 gid 綁定某一張工作表。把那張表刪掉或改名重建，
 *    這個連結就會變成空白頁，而且舊版 App 裡的連結換不掉。
 * ⚠️ 目前指的是**表單原始回應**那張（Form Responses 2），不是過濾過的版本。
 *    代價有兩個，改網址之前要知道：
 *      1. 沒有審核 —— 使用者按下送出的那一秒就公開，
 *         他如果順手把朋友的真名或電話打進願望裡，那也一起公開。
 *      2. 表單之後多加一題，那一欄會自動出現在公開頁上，不會有任何提醒。
 *    要補上審核：另開一張工作表用 FILTER 只拉打勾的列，改發布那一張。
 *    作法寫在 docs/WISHLIST.md。
 */
const val WISHLIST_BOARD_URL = "https://docs.google.com/spreadsheets/d/e/2PACX-1vQnZaJB8Hq0IrOSqIGGDfJYDLtqPxBSyxqRcBVvXqRIDNUFVD7yWhLvDLHHKco82cCKjn55ZO63Pkb2/pubhtml?gid=856157770&single=true"

const val FEEDBACK_EMAIL = "celine.fu.work@gmail.com"

/**
 * 意見回饋。
 *
 * ⚠️ App 沒有網路權限，所以不可能自己送出表單 ——
 *    改成幫使用者把內容與裝置資訊寫好，交給他自己的郵件 App 寄出，
 *    沒有郵件 App 時退而求其次複製到剪貼簿。
 *    不要為了做表單去加 INTERNET，那會毀掉整個隱私說法與資料安全性申報。
 */
@Composable
fun FeedbackDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val kinds = listOf(L.t("問題回報", "Bug report"), L.t("功能建議", "Feature idea"), L.t("數字不對", "Wrong numbers"), L.t("其他", "Other"))
    var kind by remember { mutableStateOf(kinds[0]) }
    var text by remember { mutableStateOf("") }
    val deviceInfo = remember {
        L.t("裝置：", "Device: ") + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL +
            L.t("\nAndroid：", "\nAndroid: ") + android.os.Build.VERSION.RELEASE + L.t("（API ", " (API ") + android.os.Build.VERSION.SDK_INT + L.t("）", ")") +
            L.t("\nApp：v", "\nApp: v") + APP_VERSION
    }
    fun send() {
        val body = text.trim() + "\n\n———\n" + deviceInfo
        val mail = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + FEEDBACK_EMAIL)).apply {
            putExtra(Intent.EXTRA_SUBJECT, L.t("RelateStats 回饋：$kind", "RelateStats feedback: $kind"))
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val ok = runCatching { context.startActivity(mail) }.isSuccess
        if (!ok) {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            cm?.setPrimaryClip(android.content.ClipData.newPlainText(L.t("RelateStats 回饋", "RelateStats feedback"), "[$kind] " + body))
            Toast.makeText(context, L.t("找不到郵件 App，內容已複製，請貼給 $FEEDBACK_EMAIL", "No mail app found. The text was copied — please send it to $FEEDBACK_EMAIL"), Toast.LENGTH_LONG).show()
        }
        onDismiss()
    }
    AlertDialog(
        containerColor = AppColors.Surface,
        onDismissRequest = onDismiss,
        title = { Text(L.t("意見回饋", "Feedback"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = AppColors.TextPrimary) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(modifier = Modifier.fillMaxWidth().background(AppColors.Background, RoundedCornerShape(8.dp)).padding(2.dp)) {
                    kinds.forEach { k ->
                        val on = kind == k
                        Box(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp))
                                .background(if (on) AppColors.BrandPrimary else Color.Transparent)
                                .clickable { kind = k }.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(k, fontSize = T.Micro, maxLines = 1, softWrap = false,
                                color = if (on) AppColors.OnBrand else AppColors.TextSecondary,
                                fontWeight = if (on) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
                OutlinedTextField(
                    value = text, onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).heightIn(min = 120.dp),
                    placeholder = { Text(L.t("發生什麼事？在哪個畫面？", "What happened, and on which screen?"), fontSize = T.Body, color = AppColors.TextTertiary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.BrandPrimary, unfocusedBorderColor = AppColors.BorderLight),
                    shape = RoundedCornerShape(12.dp)
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(10.dp))
                        .background(AppColors.Background).padding(10.dp)
                ) {
                    Text(L.t("會一起附上", "will be included"), fontSize = T.Micro, fontWeight = FontWeight.Black, color = AppColors.TextSecondary)
                    Text(deviceInfo, fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 16.sp)
                    Text(L.t("不會附上你的聊天紀錄、聯絡人或任何統計資料。", "Your chats, contacts and stats are not attached."),
                        fontSize = T.Micro, color = AppColors.TextTertiary, lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 4.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = { send() }, enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.BrandPrimary),
                shape = RoundedCornerShape(10.dp)) { Text(L.t("用郵件送出", "Send by email"), maxLines = 1, softWrap = false) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(L.t("取消", "Cancel"), color = AppColors.TextSecondary) } }
    )
}

/** 通話那一列要寫「誰打的」。抓不到方向就只寫「通話」，不要猜。 */
fun callDirectionLabel(r: InteractionRecord): String = when (r.callDirection) {
    1 -> L.t("對方打來", "Incoming")
    2 -> L.t("我打出去", "Outgoing")
    else -> L.t("通話", "Call")
}

fun isNotificationServiceEnabled(context: Context): Boolean {
    val pkgName = context.packageName
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    return flat?.contains(pkgName) == true
}

fun isAccessibilityServiceEnabled(context: Context, serviceClass: Class<*>): Boolean {
    val expectedComponentName = ComponentName(context, serviceClass)
    val enabledServicesSetting = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
    val colonSplitter = TextUtils.SimpleStringSplitter(':')
    colonSplitter.setString(enabledServicesSetting)
    while (colonSplitter.hasNext()) {
        val componentNameString = colonSplitter.next()
        val enabledService = ComponentName.unflattenFromString(componentNameString)
        if (enabledService != null && enabledService == expectedComponentName) return true
    }
    return false
}