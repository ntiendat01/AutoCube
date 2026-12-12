package vn.autocube

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import vn.autocube.cube.*
import vn.autocube.data.SessionStore

/** UI-only QA runner. Uses a known fixture and asserts persisted physical progress. */
class GuideUiSmokeInstrumentation : Instrumentation() {
    private var options = Bundle()
    override fun onCreate(arguments: Bundle?) { super.onCreate(arguments); options=arguments ?: Bundle(); start() }

    override fun onStart() {
        val result = Bundle()
        try {
            val cube = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
            val moves = Move.parse("R' U U' U2 U2 R R' R2 R2 F F' F2 F2 D D' D2 D2 L L' L2 L2 B B' B2 B2")
            val store = SessionStore(targetContext)
            store.save(Checkpoint(cube.facelets,SolveSession(cube,moves)))
            val ui = GuideUiDriver(this)
            val activity = startActivitySync(Intent(targetContext,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            ui.click("Tiếp tục")
            ui.click("Chưa xoay thêm")
            ui.click("Đã cầm đúng")
            ui.await("Bước 1 / 25")
            val prefix = options.getString("shotPrefix") ?: "guide-interactive"
            ui.shot(prefix)
            if (options.getString("visualOnly")=="true") {
                ui.click("Toàn bộ")
                ui.await("Chạm một nước để xem trước. Tiến độ giữ nguyên.")
                ui.shot(prefix+"-sheet")
                result.putString("status","PASS")
                result.putString("checks","Visual layout and sheet, confirmed=0")
                check(store.load()!!.session!!.confirmed==0)
                runOnMainSync { activity.finish() }
                finish(Activity.RESULT_OK,result)
                return
            }
            fun unchanged() { check(store.load()!!.session!!.confirmed==0) { "Preview mutated progress" } }
            // Actual touch injection into the canvas, not accessibility shortcuts.
            ui.dragCube()
            ui.awaitViewChanged()
            unchanged()
            ui.click("Về hướng chuẩn")
            ui.pinchCube()
            ui.awaitZoomChanged()
            unchanged()
            ui.shot(prefix+"-zoom")
            ui.click("Về hướng chuẩn")
            ui.click("Xem mặt")
            unchanged()
            ui.click("Về hướng chuẩn")
            ui.click("Chậm")
            ui.click("Xem lại động tác")
            SystemClock.sleep(1800)
            unchanged()
            ui.click("Toàn bộ")
            ui.await("Chạm một nước để xem trước. Tiến độ giữ nguyên.")
            ui.shot(prefix+"-sheet")
            ui.click("Bước 22, B, Chưa xác nhận",prefix = true)
            ui.await("Xem trước 22/25",prefix = true)
            SystemClock.sleep(1800)
            check(!ui.has("Đã xoay")) { "Confirm visible in reference mode" }
            unchanged()
            ui.shot(prefix+"-back-face")
            ui.click("Về bước hiện tại")
            ui.tapText("Bước 2, U, Chưa xác nhận")
            ui.await("Xem trước 2/25",prefix = true)
            unchanged()
            sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            ui.await("Bước 1 / 25")
            ui.click("Toàn bộ")
            sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            ui.await("Bước 1 / 25")
            unchanged()
            ui.click("Xem lại động tác")
            SystemClock.sleep(1800)
            ui.click("Đã xoay")
            ui.await("Bước 2 / 25")
            check(store.load()!!.session!!.confirmed==1)
            ui.shot(prefix+"-confirmed")
            ui.click("Toàn bộ")
            ui.click("Bước 1, R', Đã xác nhận",prefix = true)
            ui.await("Xem lại 1/25",prefix = true)
            check(store.load()!!.session!!.confirmed==1)
            ui.click("Về bước hiện tại")
            result.putString("status","PASS")
            result.putString("checks","drag, pinch, reset, focus, slow replay, sheet, B preview, back, confirmed=0 until explicit confirm=1")
            runOnMainSync { activity.finish() }
            finish(Activity.RESULT_OK,result)
        } catch (e: Throwable) {
            runCatching { GuideUiDriver(this).shot("guide-failure") }
            result.putString("status","FAILED")
            result.putString("error",e.stackTraceToString())
            finish(Activity.RESULT_CANCELED,result)
        }
    }
}
