package vn.autocube

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import java.util.concurrent.atomic.AtomicBoolean
import vn.autocube.ui.*
import vn.autocube.vision.ScanRotation
import vn.autocube.cube.*
import vn.autocube.data.SessionStore

/** Dedicated QA device only. Replaces its session and preferences with fixtures. */
class ExperienceInstrumentation : Instrumentation() {
    private var options = Bundle()
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        options = arguments ?: Bundle()
        start()
    }
    override fun onStart() {
        val result = Bundle()
        try {
            val store = SessionStore(targetContext)
            val prefs = targetContext.getSharedPreferences("experience", 0)
            check(prefs.edit().clear().commit())
            var activity: Activity? = null
            fun launch(saved: Checkpoint? = null) {
                runOnMainSync { activity?.finish() }
                if (saved != null) store.save(saved)
                activity = startActivitySync(Intent(targetContext, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            }
            val ui = GuideUiDriver(this)
            val prefix = options.getString("shotPrefix") ?: "experience"
            val cube = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
            val plan = Checkpoint(cube.facelets, SolveSession(cube, Move.parse("R' U U'"), 1, 7))
            launch(plan)
            ui.await("Tiếp tục")
            ui.shot(prefix + "-home")
            ui.click("Tùy chỉnh trải nghiệm")
            ui.click("Rung phản hồi", true)
            ui.click("Giảm chuyển động", true)
            ui.click("Minh họa chậm", true)
            ui.shot(prefix + "-settings")
            ui.click("Đóng")
            check(prefs.getBoolean("reduced_motion", false))
            check(prefs.getBoolean("slow", false))
            check(!prefs.getBoolean("haptics", true))
            launch()
            ui.await("Tiếp tục")
            ui.click("Tiếp tục")
            ui.click("Chưa xoay thêm")
            ui.click("Đã cầm đúng")
            ui.await("Bước 2 / 3")
            ui.click("Xem lại động tác")
            ui.scrollTo("Mô hình 3D, mặt đang xoay")
            var phaseDescription = ""
            repeat(30) {
                if (!phaseDescription.contains("Sau khi xoay, 12 ô đổi màu")) {
                    phaseDescription = ui.await("Mô hình 3D, mặt đang xoay", true).contentDescription.toString()
                    SystemClock.sleep(200)
                }
            }
            check(phaseDescription.contains("Sau khi xoay, 12 ô đổi màu")) { "Phase: $phaseDescription" }
            check(store.load() == plan)
            ui.shot(prefix + "-static")
            ui.click("Khối không giống hình")
            ui.click("So sánh trạng thái")
            ui.click("Nhìn mặt Sau")
            var camera = ui.viewState("Mô hình đối chiếu khối")
            repeat(20) {
                if (!camera.contains("Đã đổi góc nhìn")) {
                    SystemClock.sleep(200)
                    camera = ui.viewState("Mô hình đối chiếu khối")
                }
            }
            check(camera.contains("Đã đổi góc nhìn")) { "Missing camera state: $camera" }
            ui.click("Sau nước tiếp theo")
            SystemClock.sleep(300)
            check(camera == ui.viewState("Mô hình đối chiếu khối"))
            check(store.load() == plan)
            ui.shot(prefix + "-compare")
            ui.click("Theo bước đã lưu")
            check(camera == ui.viewState("Mô hình đối chiếu khối"))
            sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            ui.await("Bước 2 / 3")
            check(store.load() == plan)
            ui.click("Khối không giống hình")
            ui.click("Tôi bấm xác nhận nhầm")
            ui.click("Chưa xoay · Lùi một bước")
            ui.await("Bạn có xoay thêm từ lần trước?")
            check(store.load()!!.session!!.confirmed == 0)
            ui.shot(prefix + "-undo")

            val missing = Cube.SOLVED.facelets.replaceRange(45, 47, "??")
            launch(Checkpoint(missing))
            ui.scrollTo("Đã nhập 46/48 ô ngoài tâm")
            ui.await("Đã nhập 46/48 ô ngoài tâm")
            ui.click("Tiếp tục")
            ui.await("Còn 2 ô cần kiểm tra")
            ui.shot(prefix + "-review")
            ui.click("Kiểm tra ô còn thiếu")
            ui.await("Đang sửa hàng 1, cột 1", true)
            ui.click("Ô thiếu tiếp theo")
            ui.await("Đang sửa hàng 1, cột 2", true)
            ui.shot(prefix + "-editor")
            ui.click("Xanh dương")
            ui.scrollTo("Đang sửa hàng 1, cột 1")
            ui.await("Đang sửa hàng 1, cột 1", true)
            ui.click("Xanh dương")
            ui.click("Xong")
            ui.await("Đã kiểm tra 6 mặt")
            check(store.load()!!.draft == Cube.SOLVED.facelets)
            ui.shot(prefix + "-valid")

            val chars = emptyDraft().toCharArray().also { a -> repeat(9) { a[18 + it] = 'F' } }
            val raw = List<Int?>(54) { if (it in 18..26) 100 else null }
            launch(Checkpoint(String(chars), samples = raw))
            ui.scrollTo("Đã quét 1/6 mặt")
            ui.await("Đã quét 1/6 mặt")
            ui.scrollTo("Còn 40 ô cần điền hoặc kiểm tra")
            ui.await("Còn 40 ô cần điền hoặc kiểm tra")
            ui.scrollTo("Tiếp theo · Mặt Phải")
            ui.await("Tiếp theo · Mặt Phải")
            ui.shot(prefix + "-scan-home")
            ui.click("Tiếp tục")
            ui.await("Chuẩn bị quét")
            check(store.load()!!.samples == raw)
            check(prefs.getBoolean("reduced_motion", false) && prefs.getBoolean("slow", false))
            check(!prefs.getBoolean("haptics", true))
            val transitioned = AtomicBoolean(false)
            runOnMainSync {
                (activity as ComponentActivity).setContent {
                    AutoCubeTheme {
                        CompositionLocalProvider(LocalExperience provides ExperienceOptions(reducedMotion = true)) {
                            Column(Modifier.fillMaxSize().safeDrawingPadding()
                                .verticalScroll(rememberScrollState()).padding(20.dp)) {
                                ScanTransition(ScanRotation(Face.F, Face.R)) { transitioned.set(true) }
                            }
                        }
                    }
                }
            }
            ui.scrollTo("Đã đổi mặt")
            ui.await("Đã đổi mặt")
            SystemClock.sleep(2200)
            check(!transitioned.get()) { "Reduced scan transition auto-advanced" }
            ui.shot(prefix + "-scan-static")
            ui.click("Đã đổi mặt")
            check(transitioned.get())
            runOnMainSync { activity?.finish() }
            result.putString("status", "PASS")
            result.putString("checks", "Home counts, settings persistence, static replay, compare preserves camera/progress, undo, missing cells, scan resume")
            finish(Activity.RESULT_OK, result)
        } catch (e: Throwable) {
            runCatching { GuideUiDriver(this).shot("experience-failure") }
            result.putString("status", "FAILED")
            result.putString("error", e.stackTraceToString())
            finish(Activity.RESULT_CANCELED, result)
        }
    }
}
