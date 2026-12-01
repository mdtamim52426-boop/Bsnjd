package com.example.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.activity.BlockOverlayActivity
import com.example.activity.UninstallShieldActivity
import com.example.data.BlocklistData
import com.example.data.SecurityPreferences

class ContentBlockerAccessibilityService : AccessibilityService() {

    private lateinit var prefs: SecurityPreferences
    private var lastBlockedTime = 0L
    private var lastSettingsInterceptTime = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        prefs = SecurityPreferences.getInstance(this)
        
        serviceInfo = serviceInfo?.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = flags or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
            notificationTimeout = 100
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (!::prefs.isInitialized) {
            prefs = SecurityPreferences.getInstance(this)
        }

        if (!prefs.isProtectionEnabled()) return

        val packageName = event.packageName?.toString() ?: return
        val rootNode = rootInActiveWindow ?: return

        // 1. Check for Settings / App Uninstall attempt protection
        if (prefs.isUninstallProtectionEnabled()) {
            checkAndProtectSettings(packageName, rootNode)
        }

        // 2. Check for Browser URL and content monitoring
        if (BlocklistData.BROWSER_PACKAGES.contains(packageName)) {
            checkAndBlockAdultContent(packageName, rootNode)
        }

        // 3. Check for Adult Apps blocking
        if (prefs.isAdultAppsBlocked() && BlocklistData.ADULT_OR_BYPASS_APPS.contains(packageName)) {
            blockAdultApp(packageName)
        }
    }

    private fun checkAndProtectSettings(packageName: String, rootNode: AccessibilityNodeInfo) {
        if (!BlocklistData.SYSTEM_SETTINGS_PACKAGES.contains(packageName)) return
        if (prefs.isGraceActive()) return // User recently authenticated with Master Password

        val now = System.currentTimeMillis()
        if (now - lastSettingsInterceptTime < 1500) return // Debounce

        // Search for PureShield mention or uninstall / admin deactivation attempts
        val windowText = extractAllText(rootNode).lowercase()
        val appPackage = packageName.lowercase()

        val isTargetingPureShield = windowText.contains("pureshield") ||
                windowText.contains("pure shield") ||
                windowText.contains("com.aistudio.pureshield")

        val isUninstallAction = windowText.contains("uninstall") ||
                windowText.contains("আনইনস্টল") ||
                windowText.contains("force stop") ||
                windowText.contains("clear storage") ||
                windowText.contains("clear data") ||
                windowText.contains("deactivate") ||
                windowText.contains("device admin")

        if (isTargetingPureShield || (packageName.contains("packageinstaller") && isTargetingPureShield)) {
            lastSettingsInterceptTime = now
            vibrateDevice()
            
            // Back out and launch UninstallShieldActivity
            performGlobalAction(GLOBAL_ACTION_BACK)
            
            val intent = Intent(this, UninstallShieldActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("TRIGGER_SOURCE", "SETTINGS_UNINSTALL_ATTEMPT")
            }
            startActivity(intent)
        }
    }

    private fun checkAndBlockAdultContent(packageName: String, rootNode: AccessibilityNodeInfo) {
        val now = System.currentTimeMillis()
        if (now - lastBlockedTime < 2000) return // Debounce

        val customKeywords = prefs.getCustomKeywords()
        
        // Find text in URL bars and visible nodes
        val urlText = findUrlBarText(rootNode)
        val match = if (urlText.isNotEmpty()) {
            BlocklistData.checkIsAdultContent(urlText, customKeywords)
        } else null

        val finalMatch = match ?: run {
            // Also inspect title / header / search box text
            val pageText = extractAllText(rootNode, maxDepth = 4, maxChars = 800)
            BlocklistData.checkIsAdultContent(pageText, customKeywords)
        }

        if (finalMatch != null) {
            lastBlockedTime = now
            vibrateDevice()

            // Navigate back in browser to exit adult page
            performGlobalAction(GLOBAL_ACTION_BACK)

            // Log the blocked event
            prefs.incrementBlockedCount(finalMatch.matchedWord, packageName)

            // Launch Block Overlay Activity
            val intent = Intent(this, BlockOverlayActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("BLOCKED_KEYWORD", finalMatch.matchedWord)
                putExtra("BLOCKED_CATEGORY", finalMatch.category)
                putExtra("PACKAGE_NAME", packageName)
            }
            startActivity(intent)
        }
    }

    private fun blockAdultApp(packageName: String) {
        val now = System.currentTimeMillis()
        if (now - lastBlockedTime < 2000) return
        lastBlockedTime = now

        vibrateDevice()
        performGlobalAction(GLOBAL_ACTION_HOME)

        prefs.incrementBlockedCount("Blocked App: $packageName", packageName)

        val intent = Intent(this, BlockOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("BLOCKED_KEYWORD", packageName)
            putExtra("BLOCKED_CATEGORY", "APP")
            putExtra("PACKAGE_NAME", packageName)
        }
        startActivity(intent)
    }

    private fun findUrlBarText(node: AccessibilityNodeInfo): String {
        val viewId = node.viewIdResourceName?.lowercase() ?: ""
        if (viewId.contains("url") || viewId.contains("location_bar") || viewId.contains("search_box") || viewId.contains("address")) {
            val text = node.text?.toString() ?: ""
            if (text.isNotBlank()) return text
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = findUrlBarText(child)
            if (found.isNotBlank()) return found
        }
        return ""
    }

    private fun extractAllText(node: AccessibilityNodeInfo, depth: Int = 0, maxDepth: Int = 5, maxChars: Int = 1200): String {
        if (depth > maxDepth) return ""
        val sb = StringBuilder()

        node.text?.let {
            if (it.isNotBlank()) sb.append(it).append(" ")
        }
        node.contentDescription?.let {
            if (it.isNotBlank()) sb.append(it).append(" ")
        }

        for (i in 0 until node.childCount) {
            if (sb.length >= maxChars) break
            val child = node.getChild(i) ?: continue
            sb.append(extractAllText(child, depth + 1, maxDepth, maxChars))
        }

        return sb.toString()
    }

    private fun vibrateDevice() {
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(200)
            }
        } catch (e: Exception) {
            Log.e("PureShieldService", "Vibration failed", e)
        }
    }

    override fun onInterrupt() {}

    companion object {
        fun isAccessibilityServiceEnabled(context: Context): Boolean {
            val expectedServiceName = "${context.packageName}/${ContentBlockerAccessibilityService::class.java.canonicalName}"
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false

            val colonSplitter = TextUtils.SimpleStringSplitter(':')
            colonSplitter.setString(enabledServices)

            while (colonSplitter.hasNext()) {
                val componentName = colonSplitter.next()
                if (componentName.equals(expectedServiceName, ignoreCase = true) ||
                    componentName.contains(context.packageName)
                ) {
                    return true
                }
            }
            return false
        }

        fun openAccessibilitySettings(context: Context) {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
