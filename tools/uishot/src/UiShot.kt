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
    // 畫面沒關掉的話，會跟下一個測試搶同一個 DataRepository 的旗標
    private val opened = mutableListOf<org.robolectric.android.controller.ActivityController<MainActivity>>()
    private fun launch(i: android.content.Intent? = null) =
        (if (i == null) Robolectric.buildActivity(MainActivity::class.java) else Robolectric.buildActivity(MainActivity::class.java, i)).setup().also { opened += it }
    @org.junit.After fun closeAll() { opened.forEach { runCatching { it.pause().stop().destroy() } }; opened.clear(); idle(1000) } // idle：沒跑完的畫面更新留到下一個測試，Compose 會整個停住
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
        val act = launch().get()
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
        val root = launch().get().window.decorView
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

    /** 抓出被切掉或超出畫面的文字。ellipsis（…）另外標，那是刻意截短 */
    private fun audit(v: View, tag: String) {
        for (root in roots(v)) for (n in root.semanticsOwner.getAllSemanticsNodes(false)) {
            val res = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(res)
            val t = res.firstOrNull() ?: continue
            val text = t.layoutInput.text.text.replace("\n", "⏎").take(60)
            val b = n.boundsInRoot
            val dots = (0 until t.lineCount).any { t.isLineEllipsized(it) }
            // 沒捲進畫面的不算；bounds 比文字本身窄，表示被外層切掉
            val cut = b.width > 0 && b.height > 0 && (b.width < t.size.width - 2)
            // 有排版卻完全沒畫出來：按鈕被擠到看不見。左右滑的標籤列也會出現在這裡，那是正常的
            if ((b.width <= 0 || b.height <= 0) && t.size.width > 0 && n.layoutInfo.isPlaced) { println("GONE $tag | $text"); continue }
            if (dots) println("DOTS $tag | $text") else if ((0 until t.lineCount).any { t.getLineRight(it) - t.getLineLeft(it) > t.size.width + 2 } || (t.lineCount > 1 && t.getLineBottom(t.lineCount - 1) > t.size.height + 2)) println("CUT $tag | $text | ${t.size} lines=${t.lineCount}")
            else if (cut) println("CLIP $tag | $text | ${b.width.toInt()}<${t.size.width}")
            // 按鈕或標籤被擠成一個字一行
            if (t.lineCount >= 3 && text.length <= t.lineCount * 2) println("STACK $tag | $text | lines=${t.lineCount}")
        }
    }

    private fun layout(lang: String, font: Float) {
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        DataRepository.init(app); DataRepository.importBackupString(File(System.getProperty("fake")!!).readText().trim())
        DataRepository.isFirstLaunch.value = false; DataRepository.splashDone.value = true; DataRepository.accessAsked.value = true
        DataRepository.accessPageOpen.value = false; DataRepository.permDeclines.value = emptyMap()
        DataRepository.setThemeMode("light"); DataRepository.setLanguage(lang)
        // 備份頁要看得到已綁定的樣子
        DataRepository.cloudBackupUri.value = "content://com.google.android.apps.docs.storage/document/x"
        DataRepository.cloudBackupLocation.value = "Google 雲端硬碟 › RelateStats_雲端備份.txt"
        DataRepository.cloudBackupAccount.value = "someone.example@gmail.com"; DataRepository.cloudBackupLast.value = 1796216400000L
        val act = launch().get()
        val vm = ViewModelProvider(act)[RelateViewModel::class.java]; val root = act.window.decorView
        val spin = { ms: Int -> repeat((ms / 500).coerceAtLeast(1)) { idle(500); shot(root) } }
        val tag = "lay_${lang}_$font"
        fun t(zh: String, en: String) = if (lang == "zh") zh else en
        fun page(n: String) { audit(root, "$tag $n"); save(shot(root), "${tag}_$n") }
        fun dialog(n: String) {
            val d = ShadowDialog.getLatestDialog()?.takeIf { it.isShowing } ?: return println("NODIALOG $tag $n")
            val v = d.window!!.decorView; shot(v); audit(v, "$tag $n"); save(shot(v), "${tag}_$n"); d.onBackPressed(); spin(500)
        }
        vm.setTimeFilter(DateFilter(FilterType.WEEK, Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 24, 12, 0) }.timeInMillis))
        spin(4000); page("overview")
        listOf(t("排行", "Ranking") to "ranking", t("分析", "Insights") to "insights", t("聯絡人", "Contacts") to "contacts", t("設定", "Settings") to "settings")
            .forEach { (k, n) -> click(root, k); spin(2000); page(n) }
        // 設定頁裡的整頁與彈窗
        click(root, t("備份與還原", "Backup & restore")); spin(1000); page("backup"); act.onBackPressedDispatcher.onBackPressed(); spin(500)
        click(root, t("使用說明", "User guide")); spin(1000); page("guide"); act.onBackPressedDispatcher.onBackPressed(); spin(500)
        click(root, t("無障礙服務", "Accessibility service")); spin(1000); page("access"); act.onBackPressedDispatcher.onBackPressed(); spin(500)
        listOf(t("通知存取", "Notification access") to "notif", t("使用紀錄存取", "Usage access") to "usage", t("意見與許願", "Feedback & wishes") to "feedback",
            t("整理雜訊", "Clean up noise") to "tidy", t("清除資料", "Erase data") to "erase", t("逐筆檢視紀錄", "Browse records") to "records")
            .forEach { (k, n) -> if (click(root, k)) { spin(1000); dialog(n) } }
        click(root, t("每日報告", "Daily report")); spin(1000); dialog("recap")
        click(root, t("概況", "Overview"))
        // 關掉每日報告會切成「單日」，要換回單週才有分享圖
        vm.setTimeFilter(DateFilter(FilterType.WEEK, Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 24, 12, 0) }.timeInMillis)); spin(3000)
        click(root, t("做成分享圖", "Make a share image")); spin(1500); dialog("share")
    }
    /** 雲端備份失敗：備份頁要寫出來，連續兩次才發通知，一週內不重複，成功後歸零 */
    private fun backupFail(lang: String) {
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        val nm = shadowOf(app.getSystemService(android.app.NotificationManager::class.java))
        DataRepository.init(app); DataRepository.unbindCloudBackup(app)
        DataRepository.isFirstLaunch.value = false; DataRepository.splashDone.value = true; DataRepository.accessAsked.value = true
        DataRepository.accessPageOpen.value = false; DataRepository.setThemeMode("light"); DataRepository.setLanguage(lang)
        DataRepository.setCloudBackupInterval(1)
        check(DataRepository.cloudBackupProblemSince() == null) { "沒綁定不該有問題" }
        val day = 86_400_000L; val now = System.currentTimeMillis()
        val uri = android.net.Uri.parse("content://com.google.android.apps.docs.storage/document/gone")
        DataRepository.cloudBackupUri.value = uri.toString(); DataRepository.cloudBackupLocation.value = "Google 雲端硬碟 › RelateStats_雲端備份.txt"
        DataRepository.cloudBackupLast.value = now - day / 2
        check(DataRepository.cloudBackupProblemSince() == null) { "昨晚才備份過" }
        DataRepository.cloudBackupLast.value = now - 28 * day
        check(DataRepository.cloudBackupProblemSince() == now - 27 * day) { "太久沒備份也要顯示" }
        check(!DataRepository.cloudBackupIfDue(app)); DailyRecap.notifyBackupStopped(app)
        check(DataRepository.cloudBackupFailKind == 2) { "沒有長期權限 kind=${DataRepository.cloudBackupFailKind}" }
        check(nm.getNotification(9004) == null) { "第一次失敗不該通知" }
        DataRepository.cloudBackupIfDue(app); DailyRecap.notifyBackupStopped(app)
        val n = nm.getNotification(9004) ?: error("第二次失敗要通知")
        println("BKNOTE $lang ${n.extras.getCharSequence("android.title")} | ${n.extras.getCharSequence("android.text")}")
        nm.cancelAllForTest(app)
        DataRepository.cloudBackupIfDue(app); DailyRecap.notifyBackupStopped(app)
        check(nm.getNotification(9004) == null) { "一週內不該重複" }
        check(DataRepository.takeCloudBackupAlert(now + 7 * day)) { "滿一週要再提醒" }
        // 從通知點進來要直接開到備份頁
        val i = android.content.Intent(app, MainActivity::class.java).putExtra(DailyRecap.EXTRA_OPEN_BACKUP, true)
        val ctl = launch(i); val root = ctl.get().window.decorView
        repeat(6) { idle(500); shot(root) }
        val all = texts(root).map { it.second }
        check(all.any { it.contains(if (lang == "zh") "起沒有備份成功" else "No successful backup since") }) { "備份頁沒寫出來 $all" }
        save(shot(root), "bk_$lang"); audit(root, "bk_$lang")
        // 換成真的寫得進去的檔案
        shadowOf(app.contentResolver).registerOutputStream(uri, java.io.ByteArrayOutputStream())
        check(DataRepository.writeCloudBackup(app)) { "寫得進去時要成功" }
        check(DataRepository.cloudBackupFails.value == 0 && DataRepository.cloudBackupProblemSince() == null)
        DataRepository.unbindCloudBackup(app)
    }
    private fun org.robolectric.shadows.ShadowNotificationManager.cancelAllForTest(app: android.app.Application) =
        app.getSystemService(android.app.NotificationManager::class.java).cancel(9004)
    @Test @Config(sdk = [35], qualifiers = "w360dp-h780dp-notround-any-xhdpi") fun bkZh() = backupFail("zh")
    @Test @Config(sdk = [35], qualifiers = "w360dp-h780dp-notround-any-xhdpi") fun bkEn() = backupFail("en")

    // 360dp 是使用者的手機；高度拉長，捲動頁才會一次畫完
    @Test @Config(sdk = [35], qualifiers = "w360dp-h2600dp-notround-any-xhdpi") fun layZh() = layout("zh", 1f)
    @Test @Config(sdk = [35], qualifiers = "w360dp-h2600dp-notround-any-xhdpi") fun layZhBig() = layout("zh", 1.3f)
    @Test @Config(sdk = [35], qualifiers = "w360dp-h2600dp-notround-any-xhdpi") fun layEn() = layout("en", 1f)
    @Test @Config(sdk = [35], qualifiers = "w360dp-h2600dp-notround-any-xhdpi") fun layEnBig() = layout("en", 1.3f)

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
