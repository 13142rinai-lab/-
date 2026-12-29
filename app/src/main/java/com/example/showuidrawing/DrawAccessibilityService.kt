package com.example.showuidrawing

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class DrawAccessibilityService : AccessibilityService() {
    companion object { @Volatile var instance: DrawAccessibilityService? = null }
    override fun onServiceConnected() { super.onServiceConnected(); instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { instance = null; super.onDestroy() }

    data class Point(val x: Float, val y: Float)

    // 仅执行由应用生成、预览并经用户确认的单条绘画轨迹。
    fun drawStroke(points: List<Point>, durationMs: Long = 900L, done: (Boolean) -> Unit = {}) {
        if (points.size < 2) { done(false); return }
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs.coerceIn(100, 10000))
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(),
            object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) { done(true) }
                override fun onCancelled(gestureDescription: GestureDescription?) { done(false) }
            }, null)
    }
}
