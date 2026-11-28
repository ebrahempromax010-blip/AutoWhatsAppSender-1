package com.elsayad.autosender

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoSendService : AccessibilityService() {
    companion object {
        var isRunning = false
        private var isBusy = false
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isRunning || isBusy) return
        val rootNode = rootInActiveWindow ?: return

        val sendNodes = rootNode.findAccessibilityNodeInfosByViewId("com.whatsapp:id/send")
            .ifEmpty { rootNode.findAccessibilityNodeInfosByViewId("com.whatsapp.w4b:id/send") }
            .ifEmpty { rootNode.findAccessibilityNodeInfosByText("إرسال") }
            .ifEmpty { rootNode.findAccessibilityNodeInfosByText("Send") }

        if (sendNodes.isNotEmpty()) {
            isBusy = true
            Handler(Looper.getMainLooper()).postDelayed({
                sendNodes[0].performAction(AccessibilityNodeInfo.ACTION_CLICK)
                Handler(Looper.getMainLooper()).postDelayed({
                    performGlobalAction(GLOBAL_ACTION_BACK)
                    Handler(Looper.getMainLooper()).postDelayed({
                        performGlobalAction(GLOBAL_ACTION_BACK)
                        isBusy = false
                    }, 800)
                }, 1200)
            }, 1500)
        }
    }

    override fun onInterrupt() {}
}
