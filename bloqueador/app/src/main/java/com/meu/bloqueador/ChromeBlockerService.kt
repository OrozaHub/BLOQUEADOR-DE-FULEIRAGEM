package com.meu.bloqueador

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

/**
 * Accessibility service that monitors the Chrome address bar and redirects
 * the user to the home screen when a blocked domain is detected.
 */
class ChromeBlockerService : AccessibilityService() {

    private var lastBlockTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (BlockedDomainsStore.isDisabled(this)) return

        val root = rootInActiveWindow ?: return
        val urlNodes = root.findAccessibilityNodeInfosByViewId("com.android.chrome:id/url_bar")
        if (urlNodes.isNullOrEmpty()) return

        val url = urlNodes[0].text?.toString()?.lowercase() ?: return
        val blockedDomains = BlockedDomainsStore.getDomains(this)

        if (blockedDomains.any { domain -> url.contains(domain) }) {
            val now = System.currentTimeMillis()
            if (now - lastBlockTime > 1500) {
                lastBlockTime = now
                Toast.makeText(this, "Sem dopamina barata. Volta pro foco.", Toast.LENGTH_SHORT).show()
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
        }
    }

    override fun onInterrupt() {}
}
