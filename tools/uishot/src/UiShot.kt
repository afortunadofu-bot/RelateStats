package com.example.relatestats

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.ViewModelProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w400dp-h860dp-notround-any-xhdpi")
class UiShot {
    private val out = File(System.getProperty("uishot")!!)
    private fun idle(ms: Int) { repeat(ms / 50) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(40) } }
    private fun save(b: Bitmap, n: String) { File(out, "$n.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }; println("SHOT $n ${b.width}x${b.height}") }
    private fun shot(v: View): Bitmap = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888).also { v.draw(Canvas(it)) }
    private fun roots(v: View): List<ViewRootForTest> = (if (v is ViewRootForTest) listOf(v) else emptyList()) +
        (if (v is ViewGroup) (0 until v.childCount).flatMap { roots(v.getChildAt(it)) } else emptyList())
    private fun texts(v: View) = roots(v).flatMap { it.semanticsOwner.getAllSemanticsNodes(true) }
        .map { n -> n to ((n.config.getOrNull(SemanticsProperties.Text) ?: emptyList()).joinToString("|") { it.text } + "/" + (n.config.getOrNull(SemanticsProperties.ContentDescription) ?: emptyList()).joinToString("|")) }
    private fun click(v: View, t: String): Boolean {
        val n = texts(v).firstOrNull { it.second.contains(t) && it.first.config.getOrNull(SemanticsActions.OnClick) != null }
        if (n == null) { println("NOCLICK $t | " + texts(v).map { it.second }.filter { it != "/" }.take(60)); return false }
        n.first.config[SemanticsActions.OnClick].action?.invoke(); return true
    }

    @Test fun shots() {
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        DataRepository.init(app)
        println("IMPORT " + DataRepository.importBackupString(File(System.getProperty("fake")!!).readText().trim()))
        DataRepository.isFirstLaunch.value = false
        DataRepository.splashDone.value = true
        DataRepository.setThemeMode("light"); DataRepository.setLanguage("zh")
        val cr = app.contentResolver
        android.provider.Settings.Secure.putString(cr, "enabled_notification_listeners", android.content.ComponentName(app, RelateNotificationService::class.java).flattenToString())
        android.provider.Settings.Secure.putString(cr, android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, android.content.ComponentName(app, ChatTrackerService::class.java).flattenToString())
        val act = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val vm = ViewModelProvider(act)[RelateViewModel::class.java]
        val root = act.window.decorView
        val spin = { ms: Int -> repeat((ms / 500).coerceAtLeast(1)) { idle(500); shot(root); ShadowDialog.getLatestDialog()?.window?.decorView?.takeIf { it.width > 0 }?.let { shot(it) } } }
        val ts = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 24, 12, 0) }.timeInMillis
        vm.setTimeFilter(DateFilter(FilterType.WEEK, ts))
        spin(6000)
        println("TEXTS " + texts(root).map { it.second }.filter { it != "/" }.take(80))
        save(shot(root), "1_overview_light")
        vm.addNewCategory("高中同學", "明哲"); spin(3000)
        click(root, "做成分享圖"); spin(3000)
        fun dlg() = ShadowDialog.getLatestDialog()?.window?.decorView
        fun dialogShot(n: String) {
            val d = dlg() ?: return println("NO DIALOG $n")
            val base = shot(root); val c = Canvas(base); c.drawColor(0x99000000.toInt())
            val b = shot(d); println("DLG ${b.width}x${b.height} texts " + texts(d).map { it.second }.filter { it != "/" })
            c.drawBitmap(b, (base.width - b.width) / 2f, (base.height - b.height) / 2f, null); save(base, n)
        }
        fun tap(vararg names: String) = names.forEach { n -> dlg()?.let { click(it, n) }; spin(500) }
        spin(1500); dialogShot("2_dialog_bubbles")
        tap("色塊", "4:3"); spin(1500); dialogShot("3_dialog_blocks")
        tap("時鐘", "16:9", "橫式"); spin(1500); dialogShot("4_dialog_clock")
        tap("收據", "直式", "自訂標籤", "互動對象", "最忙的一天", "停留時間"); spin(1500); dialogShot("5_dialog_receipt")
        println("SHOT saved=" + DataRepository.shareChoice())
        tap("泡泡", "自訂標籤", "互動對象", "最忙的一天", "停留時間"); spin(1000)
        dlg()?.let { click(it, "取消") }; spin(800)
        DataRepository.setThemeMode("dark"); spin(2500); save(shot(root), "6_overview_dark")
        click(root, "做成分享圖"); spin(2500); dialogShot("9_dialog_dark"); dlg()?.let { click(it, "取消") }; spin(800)
        listOf("排行", "分析", "聯絡人", "設定").forEachIndexed { i, n -> click(root, n); spin(3000); save(shot(root), "dark_tab$i") }
        click(root, "概況"); spin(1500)
        DataRepository.setThemeMode("light"); vm.setLanguage("en"); spin(3000); save(shot(root), "7_overview_en")
        click(root, "Make a share image"); spin(2500); dialogShot("8_dialog_en")
    }

    /** 乾淨安裝：介紹頁 → 無障礙說明頁 → 首頁。審查人員看到的就是這條路 */
    private fun firstRun(lang: String, theme: String, font: Float = 1f) {
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        org.robolectric.RuntimeEnvironment.setFontScale(font); DataRepository.accessPageOpen.value = false
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        DataRepository.init(app); DataRepository.splashDone.value = true
        // DataRepository 是單例，上一個測試的狀態會留著，要自己還原成乾淨安裝
        DataRepository.isFirstLaunch.value = true; DataRepository.accessAsked.value = false
        DataRepository.accessEverOn.value = false; DataRepository.permDeclines.value = emptyMap()
        DataRepository.setThemeMode(theme); DataRepository.setLanguage(lang)
        val root = Robolectric.buildActivity(MainActivity::class.java).setup().get().window.decorView
        val spin = { ms: Int -> repeat(ms / 500) { idle(500); shot(root) } }
        val tag = "ax_${lang}_${theme}_$font"
        spin(1500); save(shot(root), "${tag}_1")
        click(root, if (lang == "zh") "跳過" else "Skip"); spin(1500); save(shot(root), "${tag}_2")
        println("AX $tag " + texts(root).map { it.second }.filter { it != "/" })
        click(root, if (lang == "zh") "不同意" else "Decline"); spin(1500); save(shot(root), "${tag}_3")
        println("AX $tag asked=${DataRepository.accessAsked.value} declines=${DataRepository.permDeclines.value}")
        click(root, if (lang == "zh") "設定" else "Settings"); spin(1500)
        click(root, if (lang == "zh") "無障礙服務" else "Accessibility service"); spin(1500)
        println("AXPAGE open=${DataRepository.accessPageOpen.value} " + texts(root).map { it.second }.filter { it != "/" }.take(4)); save(shot(root), "${tag}_4")
        click(root, if (lang == "zh") "不同意" else "Decline"); spin(1000); println("AX back open=${DataRepository.accessPageOpen.value}"); save(shot(root), "${tag}_5")
        click(root, if (lang == "zh") "無障礙服務" else "Accessibility service"); spin(1500)
        click(root, if (lang == "zh") "同意並前往設定" else "Agree and open settings"); spin(1000)
        println("AX $tag started=" + shadowOf(app).nextStartedActivity)
    }
    @Test fun axZh() = firstRun("zh", "light")
    @Test fun axEn() = firstRun("en", "dark")
    /** 窄螢幕＋系統字體放到 1.5 倍：按鈕文字不可以被切掉 */
    @Test @Config(sdk = [35], qualifiers = "w340dp-h720dp-notround-any-xhdpi") fun axBigZh() = firstRun("zh", "light", 1.5f)
    @Test @Config(sdk = [35], qualifiers = "w340dp-h720dp-notround-any-xhdpi") fun axBigEn() = firstRun("en", "light", 1.5f)

    /** 只畫成品圖，不開 App，改版面時用這個比較快 */
    @Test fun templates() {
        fun sample(custom: Boolean): ShareCardData {
            val rows = if (custom) listOf(ShareRow("高中同學", 38, 0, true), ShareRow("朋友", 27, 0), ShareRow("家人", 18, 0), ShareRow("工作", 9, 0), ShareRow("登山社的學長姊們", 5, 0, true), ShareRow("未分類", 3, 0))
                else listOf(ShareRow(L.t("朋友", "Friend"), 49, 0), ShareRow(L.t("工作", "Work"), 28, 0), ShareRow(L.t("家人", "Family"), 15, 0), ShareRow(L.t("未分類", "Unsorted"), 5, 0), ShareRow(L.t("伴侶", "Partner"), 3, 0))
            return ShareCardData("12/21 – 12/27", rows[0], rows,
                listOf(3, 1, 0, 0, 0, 0, 1, 6, 14, 18, 12, 11, 22, 16, 9, 10, 13, 17, 21, 26, 34, 39, 28, 12),
                listOf(ShareStat(ShareItem.MSGS, "1,414", L.t("收到的訊息", "Messages received")), ShareStat(ShareItem.PEOPLE, "28", L.t("互動對象", "People")),
                    ShareStat(ShareItem.APP, "LINE 62%", L.t("最常用的 App", "Top app")), ShareStat(ShareItem.BUSIEST, "12/23", L.t("最忙的一天．271 則", "Busiest day · 271 msgs")),
                    ShareStat(ShareItem.STAY, "22h 55m", L.t("停留時間", "Time in chat")), ShareStat(ShareItem.PERSONA, L.t("平衡社交者", "Balanced socialiser"), L.t("社交人格", "Social type"))))
        }
        val few = setOf(ShareItem.HOURS, ShareItem.PEOPLE, ShareItem.APP, ShareItem.BUSIEST, ShareItem.STAY, ShareItem.PERSONA)
        for (lang in listOf("zh", "en")) {
            L.lang.value = lang
            ShareTemplate.entries.forEach { t ->
                ShareFormat.entries.forEach { f ->
                    save(renderShareCard(sample(false), f, t), "t_${lang}_${t.name}_${f.name}")
                    if (lang == "zh") {
                        save(renderShareCard(sample(true).only(few, t), f, t), "few_${t.name}_${f.name}")
                        save(renderShareCard(sample(true).only(ShareItem.entries.toSet() - ShareItem.RATIO, t), f, t), "min_${t.name}_${f.name}")
                    }
                }
            }
        }
    }
}
