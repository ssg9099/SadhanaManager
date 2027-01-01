package com.ssg9099.sadhanamanager

import android.os.SystemClock
import android.view.MotionEvent
import android.view.InputDevice
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val automation = instrumentation.uiAutomation

    private fun descendants(node: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val result = mutableListOf(node)
        for (i in 0 until node.childCount) node.getChild(i)?.let { result.addAll(descendants(it)) }
        return result
    }

    private fun find(text: String): AccessibilityNodeInfo {
        val deadline = SystemClock.uptimeMillis() + 10000
        while (SystemClock.uptimeMillis() < deadline) {
            val nodes = automation.rootInActiveWindow?.let(::descendants)
            val node = nodes?.lastOrNull { it.text?.toString() == text && it.isVisibleToUser }
            if (node != null) return node
            SystemClock.sleep(100)
        }
        error("Missing $text in " + automation.rootInActiveWindow?.let(::descendants)?.map { it.text })
    }

    private fun click(node: AccessibilityNodeInfo) {
        val bounds = Rect().also { node.getBoundsInScreen(it) }
        val now = SystemClock.uptimeMillis()
        for (action in listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)) {
            val event = MotionEvent.obtain(now,SystemClock.uptimeMillis(),action,
                bounds.exactCenterX(),bounds.exactCenterY(),0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            try { assertTrue(automation.injectInputEvent(event,true)) }
            finally { event.recycle() }
        }
        automation.waitForIdle(250,5000)
    }

    @Test fun mainTabsAndPeriodControlsAreReachable() {
        fun label(id: Int) = instrumentation.targetContext.getString(id)
        ActivityScenario.launch(MainActivity::class.java).use {
            find("+4")
            click(find(label(R.string.history)))
            find("✓ " + label(R.string.met) + "   ◐ " + label(R.string.partial) + "   – " + label(R.string.empty))
            click(find(label(R.string.stats)))
            click(find(label(R.string.month)))
            find(label(R.string.week))
            click(find(label(R.string.more)))
            find(label(R.string.theme))
            click(find(label(R.string.today)))
            find("+4")
        }
    }
}
