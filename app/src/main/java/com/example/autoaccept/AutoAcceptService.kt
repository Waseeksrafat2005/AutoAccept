package com.example.autoaccept

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoAcceptService : AccessibilityService() {

  private var lastClick = 0L

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    val root = rootInActiveWindow ?: return
    val now = System.currentTimeMillis()
    if (now - lastClick < 1500) return

    val nodes = root.findAccessibilityNodeInfosByText("Accept")
    for (n in nodes) {
      var node: AccessibilityNodeInfo? = n
      while (node != null && !node.isClickable) {
        node = node.parent
      }
      if (node != null) {
        node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        lastClick = now
        return
      }
    }
  }

  override fun onInterrupt() {}
}
