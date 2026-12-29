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
        click(root, "做成分享圖"); spin(3000)
        fun dlg() = ShadowDialog.getLatestDialog()?.window?.decorView
        fun dialogShot(n: String) {
            val d = dlg() ?: return println("NO DIALOG $n")
            val base = shot(root); val c = Canvas(base); c.drawColor(0x99000000.toInt())
            val b = shot(d); println("DLG ${b.width}x${b.height} texts " + texts(d).map { it.second }.filter { it != "/" })
            c.drawBitmap(b, (base.width - b.width) / 2f, (base.height - b.height) / 2f, null); save(base, n)
        }
        dialogShot("2_dialog_tall_16_9")
        dlg()?.let { click(it, "4:3") }; spin(2000); dialogShot("3_dialog_tall_4_3")
        dlg()?.let { click(it, "橫式") }; spin(2000); dialogShot("4_dialog_wide_4_3")
        dlg()?.let { click(it, "16:9") }; spin(2000); dialogShot("5_dialog_wide_16_9")
        dlg()?.let { click(it, "取消") }; spin(800)
        val data = buildShareCardData(vm.cachedOverview, DateFilter(FilterType.WEEK, ts), Calendar.MONDAY)!!
        ShareFormat.entries.forEach { save(renderShareCard(data, it), "img_${it.name}") }
        DataRepository.setThemeMode("dark"); spin(2500); save(shot(root), "6_overview_dark")
        click(root, "做成分享圖"); spin(2500); dialogShot("9_dialog_dark"); dlg()?.let { click(it, "取消") }; spin(800)
        listOf("排行", "分析", "聯絡人", "設定").forEachIndexed { i, n -> click(root, n); spin(3000); save(shot(root), "dark_tab$i") }
        click(root, "概況"); spin(1500)
        DataRepository.setThemeMode("light"); vm.setLanguage("en"); spin(3000); save(shot(root), "7_overview_en")
        click(root, "Make a share image"); spin(2500); dialogShot("8_dialog_en")
    }
}
