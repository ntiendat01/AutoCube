package vn.autocube

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import vn.autocube.cube.*
import vn.autocube.data.SessionStore

/** Seeds a QA session. Run only on a test device. */
class ReviewUiSmokeInstrumentation : Instrumentation() {
    private var options=Bundle()
    override fun onCreate(arguments: Bundle?) { super.onCreate(arguments);options=arguments?:Bundle();start() }
    override fun onStart() {
        val result=Bundle()
        try {
            val store=SessionStore(targetContext)
            val countMode=options.getString("countMode")=="true"
            val original=if(countMode) Cube.SOLVED.facelets.replaceRange(0,1,"R") else Cube.SOLVED.facelets.replaceRange(45,47,"??")
            store.save(Checkpoint(original))
            val activity=startActivitySync(Intent(targetContext,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            val ui=GuideUiDriver(this)
            val prefix=options.getString("shotPrefix")?:"review"
            ui.click("Tiếp tục")
            if(countMode) {
                ui.await("Chạm màu thừa",true)
                ui.click("Đỏ thừa 1 ô")
                ui.shot(prefix+"-counts")
                check(store.load()!!.draft==original)
                result.putString("status","PASS")
                result.putString("checks","count issue, excess-color filter preserves draft")
                runOnMainSync { activity.finish() }
                finish(Activity.RESULT_OK,result)
                return
            }
            ui.await("Còn 2 ô cần kiểm tra")
            ui.shot(prefix+"-missing")
            fun solveEnabled(): Boolean {
                var node: AccessibilityNodeInfo?=ui.await("Tìm lời giải")
                while(node!=null) {
                    if(!node.isEnabled) return false
                    if(node.isClickable) return true
                    node=node.parent
                }
                return false
            }
            check(!solveEnabled())
            ui.click("Kiểm tra ô còn thiếu")
            ui.await("Mặt Sau")
            ui.shot(prefix+"-editor")
            ui.click("Xanh dương");SystemClock.sleep(300)
            check(store.load()!!.draft[45]=='B')
            ui.click("Xanh dương");SystemClock.sleep(300)
            check(store.load()!!.draft==Cube.SOLVED.facelets)
            ui.click("Xoay dữ liệu mặt 90°")
            ui.await("Xem trước xoay dữ liệu 90°")
            ui.shot(prefix+"-rotate")
            ui.click("Hủy")
            ui.click("Quét lại mặt Sau")
            ui.await("Mặt Sau")
            ui.shot(prefix+"-rescan")
            check(store.load()!!.draft==Cube.SOLVED.facelets)
            sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            ui.await("Đã kiểm tra 6 mặt")
            check(solveEnabled())
            ui.shot(prefix+"-valid")
            check(store.load()!!.draft==Cube.SOLVED.facelets)
            result.putString("status","PASS")
            result.putString("checks","missing CTA disabled, correct face, next missing cell, rotate cancel, targeted rescan, Back preserves draft, valid CTA enabled")
            runOnMainSync { activity.finish() }
            finish(Activity.RESULT_OK,result)
        } catch(e: Throwable) {
            runCatching { GuideUiDriver(this).shot("review-failure") }
            result.putString("status","FAILED");result.putString("error",e.stackTraceToString())
            finish(Activity.RESULT_CANCELED,result)
        }
    }
}
