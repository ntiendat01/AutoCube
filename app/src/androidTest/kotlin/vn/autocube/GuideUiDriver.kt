package vn.autocube

import android.app.Instrumentation
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.io.File

internal class GuideUiDriver(private val test: Instrumentation) {
    private val automation get() = test.uiAutomation
    private fun nodes(): List<AccessibilityNodeInfo> {
        val root = automation.rootInActiveWindow ?: return emptyList()
        val all = mutableListOf<AccessibilityNodeInfo>()
        fun visit(node: AccessibilityNodeInfo) {
            all += node
            for (i in 0 until node.childCount) node.getChild(i)?.let(::visit)
        }
        visit(root)
        // ANR dialogs belong to the QA emulator, not to the app flow.
        if (root.packageName?.toString() != "vn.autocube") {
            all.firstOrNull { it.text?.toString()=="Wait" }?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            return emptyList()
        }
        return all
    }
    private fun find(text: String,prefix: Boolean = false) = nodes().firstOrNull {
        val a = it.text?.toString().orEmpty()
        val b = it.contentDescription?.toString().orEmpty()
        it.isVisibleToUser && if (prefix) a.startsWith(text) || b.startsWith(text) else a==text || b==text
    }
    fun scrollTo(text: String) {
        for (direction in listOf(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD, AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) {
            repeat(12) {
                if (find(text, true) != null) {
                    SystemClock.sleep(600)
                    if (find(text, true) != null) return
                }
                nodes().firstOrNull { it.isScrollable }?.performAction(direction)
                automation.waitForIdle(100, 2000)
                SystemClock.sleep(180)
            }
        }
        // Small windows can page past a short label. Use a gradual touch scroll as fallback.
        for (direction in listOf(1, -1)) repeat(24) {
            if (find(text, true) != null) return
            val rect = Rect()
            nodes().firstOrNull { it.isScrollable }?.getBoundsInScreen(rect)
            if (!rect.isEmpty) {
                val start = SystemClock.uptimeMillis()
                val span = rect.height() * .36f
                val x = rect.exactCenterX()
                val y = rect.exactCenterY() - direction * span / 2
                for (i in 0..8) {
                    val action = when (i) { 0 -> MotionEvent.ACTION_DOWN; 8 -> MotionEvent.ACTION_UP; else -> MotionEvent.ACTION_MOVE }
                    if (i == 8) SystemClock.sleep(150)
                    val event = MotionEvent.obtain(start, SystemClock.uptimeMillis(), action,
                        x, y + direction * span * minOf(i, 7) / 7, 0)
                    event.source = InputDevice.SOURCE_TOUCHSCREEN
                    automation.injectInputEvent(event, true)
                    event.recycle()
                    SystemClock.sleep(18)
                }
                SystemClock.sleep(200)
            }
        }
        await(text, true)
    }
    fun viewState(text: String): String {
        scrollTo(text)
        val node = await(text, true)
        node.refresh()
        return node.contentDescription?.toString().orEmpty()
    }
    fun has(text: String) = find(text)!=null
    fun awaitAbsent(text: String) {
        val deadline = SystemClock.uptimeMillis() + 5000
        while (has(text)) {
            check(SystemClock.uptimeMillis() < deadline) { "Still visible: $text" }
            SystemClock.sleep(100)
        }
    }
    fun await(text: String,prefix: Boolean = false): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis()+10_000
        while (SystemClock.uptimeMillis()<deadline) {
            find(text,prefix)?.let { return it }
            SystemClock.sleep(100)
        }
        error("Missing $text. Visible ${nodes().map { it.text ?: it.contentDescription }}")
    }
    fun click(text: String,prefix: Boolean = false) {
        for (direction in listOf(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD,AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) {
            repeat(8) {
                var node = find(text,prefix)
                if (node != null) {
                    while (node != null && !node.isClickable) node=node.parent
                    if (node?.isEnabled==true && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                        SystemClock.sleep(500)
                        return
                    }
                    SystemClock.sleep(250)
                }
                nodes().firstOrNull { it.isScrollable }?.performAction(direction)
                automation.waitForIdle(100, 2000)
                SystemClock.sleep(200)
            }
        }
        await(text,prefix).let {
            var node: AccessibilityNodeInfo? = it
            while (node != null && !node.isClickable) node=node.parent
            check(node?.performAction(AccessibilityNodeInfo.ACTION_CLICK)==true)
        }
        SystemClock.sleep(300)
    }
    fun tapText(text: String) {
        val rect=Rect();await(text,true).getBoundsInScreen(rect)
        val start=SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN,MotionEvent.ACTION_UP)) {
            val event=MotionEvent.obtain(start,SystemClock.uptimeMillis(),action,rect.exactCenterX(),rect.exactCenterY(),0)
            event.source=InputDevice.SOURCE_TOUCHSCREEN
            check(automation.injectInputEvent(event,true));event.recycle();SystemClock.sleep(80)
        }
        SystemClock.sleep(500)
    }
    private fun canvas() = await("Mô hình 3D, mặt đang xoay",true)
    private fun canvasState(): String {
        val node = canvas()
        return if (Build.VERSION.SDK_INT>=30) node.stateDescription?.toString().orEmpty()
        else node.extras.getCharSequence("androidx.view.accessibility.AccessibilityNodeInfoCompat.STATE_DESCRIPTION_KEY").toString()
    }
    fun awaitViewChanged() {
        val deadline=SystemClock.uptimeMillis()+5000
        while (SystemClock.uptimeMillis()<deadline) {
            if (canvasState().contains("Đã đổi góc nhìn")) return
            SystemClock.sleep(100)
        }
        error("Drag did not change camera")
    }
    fun awaitZoomChanged() {
        val deadline=SystemClock.uptimeMillis()+5000
        while (SystemClock.uptimeMillis()<deadline) {
            if (!canvasState().contains("100%")) return
            SystemClock.sleep(100)
        }
        error("Pinch did not change zoom: " + canvasState())
    }
    fun dragCube() {
        val rect = Rect();canvas().getBoundsInScreen(rect)
        val x=rect.centerX().toFloat();val y=rect.centerY().toFloat()
        val start=SystemClock.uptimeMillis()
        for (i in 0..12) {
            val action=when(i) { 0 -> MotionEvent.ACTION_DOWN;12 -> MotionEvent.ACTION_UP;else -> MotionEvent.ACTION_MOVE }
            val e=MotionEvent.obtain(start,SystemClock.uptimeMillis(),action,x+i*7,y-i*2,0)
            e.source=InputDevice.SOURCE_TOUCHSCREEN
            check(automation.injectInputEvent(e,true));e.recycle();SystemClock.sleep(16)
        }
        SystemClock.sleep(300)
    }
    fun pinchCube() {
        val rect=Rect();canvas().getBoundsInScreen(rect)
        val footer=Rect()
        find("Đã xoay")?.getBoundsInScreen(footer)
        val title=Rect()
        find("Quay lại")?.getBoundsInScreen(title)
        if (!footer.isEmpty) check(rect.intersect(0,title.bottom+8,rect.right,footer.top-8)) { "No visible cube area" }
        val centerX=rect.centerX().toFloat()
        val centerY=rect.centerY().toFloat()
        val start=SystemClock.uptimeMillis()
        fun inject(action: Int,count: Int,span: Float) {
            val props=Array(count) { index -> MotionEvent.PointerProperties().apply { id=index;toolType=MotionEvent.TOOL_TYPE_FINGER } }
            val coords=Array(count) { index -> MotionEvent.PointerCoords().apply {
                x=centerX+(if(index==0) -span else span)
                y=centerY
                pressure=1f
                size=1f
            } }
            val e=MotionEvent.obtain(start,SystemClock.uptimeMillis(),action,count,props,coords,0,0,1f,1f,0,0,InputDevice.SOURCE_TOUCHSCREEN,0)
            check(automation.injectInputEvent(e,true));e.recycle();SystemClock.sleep(50)
        }
        shot("guide-before-pinch")
        inject(MotionEvent.ACTION_DOWN,1,35f)
        inject(MotionEvent.ACTION_POINTER_DOWN or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),2,35f)
        for (i in 1..16) inject(MotionEvent.ACTION_MOVE,2,35f+i*4)
        inject(MotionEvent.ACTION_POINTER_UP or (1 shl MotionEvent.ACTION_POINTER_INDEX_SHIFT),2,99f)
        inject(MotionEvent.ACTION_UP,1,99f)
        SystemClock.sleep(500)
    }
    fun shot(name: String) {
        SystemClock.sleep(250)
        val bitmap = checkNotNull(automation.takeScreenshot())
        File(test.targetContext.cacheDir,"$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        bitmap.recycle()
    }
}
