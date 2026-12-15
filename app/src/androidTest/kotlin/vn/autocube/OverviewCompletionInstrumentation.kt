package vn.autocube

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import vn.autocube.cube.*
import vn.autocube.data.SessionStore

/** Runs only on a dedicated QA device, replacing its session with a known fixture. */
class OverviewCompletionInstrumentation : Instrumentation() {
    private var options = Bundle()
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        options = arguments ?: Bundle()
        start()
    }
    override fun onStart() {
        val result = Bundle()
        try {
            val cube = Cube("UUFUUFUUF"+"RRRRRRRRR"+"FFDFFDFFD"+"DDBDDBDDB"+"LLLLLLLLL"+"UBBUBBUBB")
            val moves = Move.parse("R' " + "U U' ".repeat(12))
            val store = SessionStore(targetContext)
            val saved = Checkpoint(cube.facelets, SolveSession(cube, moves))
            store.save(saved)
            val ui = GuideUiDriver(this)
            val activity = startActivitySync(Intent(targetContext, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            val prefix = options.getString("shotPrefix") ?: "finish-overview"
            ui.click("Tiếp tục")
            if (options.getString("fromGuide") == "true") {
                ui.click("Chưa xoay thêm")
                ui.click("Đã cầm đúng")
                ui.await("Bước 1 / 25")
            }
            ui.click("Toàn bộ", prefix = true)
            ui.await("Hoàn thành")
            check(store.load() == saved)
            ui.shot(prefix)
            ui.click("Hoàn thành")
            ui.await("Khối Rubik đã giải xong?")
            ui.shot(prefix + "-confirm")
            ui.click("Tiếp tục xem")
            ui.await("Hoàn thành")
            check(store.load() == saved)
            ui.click("Hoàn thành")
            ui.await("Khối Rubik đã giải xong?")
            sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            ui.awaitAbsent("Khối Rubik đã giải xong?")
            check(store.load() == saved)
            ui.click("Hoàn thành")
            ui.click("Khối đã giải")
            ui.await("Bạn đã giải xong!")
            check(store.load()!!.session == null)
            check(store.load()!!.draft == emptyDraft())
            ui.shot(prefix + "-done")
            // Start a fresh activity/ViewModel and verify that the plan is no longer resumable.
            runOnMainSync { activity.finish() }
            val reopened = startActivitySync(Intent(targetContext, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            ui.await("3×3 · Offline")
            check(!ui.has("Tiếp tục"))
            check(store.load()!!.session == null)
            runOnMainSync { reopened.finish() }
            result.putString("status", "PASS")
            result.putString("checks", "overview, cancel, Back, unchanged checkpoint, direct completion, reload")
            finish(Activity.RESULT_OK, result)
        } catch (e: Throwable) {
            runCatching { GuideUiDriver(this).shot("finish-overview-failure") }
            result.putString("status", "FAILED")
            result.putString("error", e.stackTraceToString())
            finish(Activity.RESULT_CANCELED, result)
        }
    }
}
