package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.activity.BlockOverlayActivity
import com.example.data.SecurityPreferences
import com.example.receiver.PureShieldAdminReceiver
import com.example.service.ContentBlockerAccessibilityService
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.UrgeSosDialog
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var prefs: SecurityPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        prefs = SecurityPreferences.getInstance(this)
        val openSosMode = intent.getBooleanExtra("OPEN_SOS_MODE", false)

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isPasswordSet by remember { mutableStateOf(prefs.isPasswordSet()) }
                    var isUnlocked by remember { mutableStateOf(false) }
                    var language by remember { mutableStateOf(prefs.getLanguage()) }
                    val isBn = language == "bn"

                    var isDeviceAdminActive by remember {
                        mutableStateOf(PureShieldAdminReceiver.isDeviceAdminActive(this))
                    }
                    var isAccessibilityActive by remember {
                        mutableStateOf(ContentBlockerAccessibilityService.isAccessibilityServiceEnabled(this))
                    }

                    var cleanDays by remember { mutableStateOf(prefs.getCleanDays()) }
                    var blockedCount by remember { mutableStateOf(prefs.getBlockedCount()) }
                    var blockedLogs by remember { mutableStateOf(prefs.getBlockedLogs()) }
                    var isProtectionActive by remember { mutableStateOf(prefs.isProtectionEnabled()) }
                    var isUninstallProtectionActive by remember { mutableStateOf(prefs.isUninstallProtectionEnabled()) }
                    var isAdultAppsBlocked by remember { mutableStateOf(prefs.isAdultAppsBlocked()) }
                    var customKeywords by remember { mutableStateOf(prefs.getCustomKeywords()) }

                    var showUrgeSosDialog by remember { mutableStateOf(openSosMode) }

                    // Refresh lifecycle checks on resume
                    DisposableEffect(Unit) {
                        onDispose {}
                    }

                    LaunchedEffect(Unit) {
                        isDeviceAdminActive = PureShieldAdminReceiver.isDeviceAdminActive(this@MainActivity)
                        isAccessibilityActive = ContentBlockerAccessibilityService.isAccessibilityServiceEnabled(this@MainActivity)
                    }

                    if (!isPasswordSet) {
                        // 1. First-time Setup Wizard
                        SetupScreen(
                            isBn = isBn,
                            isDeviceAdminActive = isDeviceAdminActive,
                            isAccessibilityActive = isAccessibilityActive,
                            onActivateDeviceAdmin = {
                                try {
                                    startActivity(PureShieldAdminReceiver.getEnableAdminIntent(this@MainActivity))
                                } catch (e: Exception) {
                                    Toast.makeText(this@MainActivity, "Admin intent error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onActivateAccessibility = {
                                ContentBlockerAccessibilityService.openAccessibilitySettings(this@MainActivity)
                            },
                            onToggleLanguage = {
                                val next = if (isBn) "en" else "bn"
                                prefs.setLanguage(next)
                                language = next
                            },
                            onCompleteSetup = { password, question, answer ->
                                prefs.setPassword(password)
                                prefs.setSecurityQuestion(question, answer)
                                prefs.setProtectionEnabled(true)
                                prefs.setUninstallProtectionEnabled(true)
                                isPasswordSet = true
                                isUnlocked = true
                                cleanDays = prefs.getCleanDays()
                                Toast.makeText(
                                    this@MainActivity,
                                    if (isBn) "PureShield সুরক্ষা সম্পূর্ণ প্রস্তুত!" else "PureShield Protection Ready!",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        )
                    } else if (!isUnlocked) {
                        // 2. Lock Screen
                        LockScreen(
                            isBn = isBn,
                            securityQuestion = prefs.getSecurityQuestion(),
                            onUnlock = { password ->
                                val ok = prefs.verifyPassword(password)
                                if (ok) {
                                    isUnlocked = true
                                    prefs.grantTemporaryGrace(3)
                                }
                                ok
                            },
                            onVerifyRecovery = { answer ->
                                val ok = prefs.verifySecurityAnswer(answer)
                                if (ok) {
                                    isUnlocked = true
                                    prefs.grantTemporaryGrace(3)
                                }
                                ok
                            },
                            onToggleLanguage = {
                                val next = if (isBn) "en" else "bn"
                                prefs.setLanguage(next)
                                language = next
                            }
                        )
                    } else {
                        // 3. Main Dashboard
                        DashboardScreen(
                            isBn = isBn,
                            cleanDays = cleanDays,
                            blockedCount = blockedCount,
                            blockedLogs = blockedLogs,
                            isProtectionActive = isProtectionActive,
                            isUninstallProtectionActive = isUninstallProtectionActive,
                            isAdultAppsBlocked = isAdultAppsBlocked,
                            isDeviceAdminActive = isDeviceAdminActive,
                            isAccessibilityActive = isAccessibilityActive,
                            customKeywords = customKeywords,
                            onToggleProtection = { enable, password ->
                                if (prefs.verifyPassword(password)) {
                                    prefs.setProtectionEnabled(enable)
                                    isProtectionActive = enable
                                    true
                                } else false
                            },
                            onToggleUninstallProtection = { enable, password ->
                                if (prefs.verifyPassword(password)) {
                                    prefs.setUninstallProtectionEnabled(enable)
                                    isUninstallProtectionActive = enable
                                    true
                                } else false
                            },
                            onToggleAdultApps = { enable, password ->
                                if (prefs.verifyPassword(password)) {
                                    prefs.setAdultAppsBlocked(enable)
                                    isAdultAppsBlocked = enable
                                    true
                                } else false
                            },
                            onAddCustomKeyword = { kw ->
                                prefs.addCustomKeyword(kw)
                                customKeywords = prefs.getCustomKeywords()
                            },
                            onRemoveCustomKeyword = { kw ->
                                prefs.removeCustomKeyword(kw)
                                customKeywords = prefs.getCustomKeywords()
                            },
                            onResetStreak = {
                                prefs.resetStreak()
                                cleanDays = 0
                                Toast.makeText(
                                    this@MainActivity,
                                    if (isBn) "দিনলিপি নতুন করে শুরু করা হয়েছে।" else "Clean streak has been reset.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onOpenUrgeSos = {
                                showUrgeSosDialog = true
                            },
                            onTestBlocker = {
                                val testIntent = Intent(this@MainActivity, BlockOverlayActivity::class.java).apply {
                                    putExtra("BLOCKED_KEYWORD", "test_adult_site.com")
                                    putExtra("BLOCKED_CATEGORY", "TEST_SIMULATION")
                                }
                                startActivity(testIntent)
                            },
                            onActivateDeviceAdmin = {
                                startActivity(PureShieldAdminReceiver.getEnableAdminIntent(this@MainActivity))
                            },
                            onActivateAccessibility = {
                                ContentBlockerAccessibilityService.openAccessibilitySettings(this@MainActivity)
                            },
                            onDeactivateAdminWithPassword = { password ->
                                if (prefs.verifyPassword(password)) {
                                    PureShieldAdminReceiver.removeDeviceAdmin(this@MainActivity)
                                    isDeviceAdminActive = false
                                    Toast.makeText(
                                        this@MainActivity,
                                        if (isBn) "ডিভাইস অ্যাডমিন সফলভাবে ডিঅ্যাক্টিভেট করা হয়েছে।" else "Device admin deactivated.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    true
                                } else false
                            },
                            onLockApp = {
                                isUnlocked = false
                            },
                            onToggleLanguage = {
                                val next = if (isBn) "en" else "bn"
                                prefs.setLanguage(next)
                                language = next
                            }
                        )

                        // Urge SOS Dialog
                        if (showUrgeSosDialog) {
                            UrgeSosDialog(
                                isBn = isBn,
                                onDismiss = { showUrgeSosDialog = false },
                                onWonUrge = {
                                    Toast.makeText(
                                        this@MainActivity,
                                        if (isBn) "অভিনন্দন! আপনি প্রলোভন জয় করেছেন! 🌟" else "Congratulations! You conquered the urge! 🌟",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::prefs.isInitialized) {
            // Re-check system permissions on resume in case user enabled them in Settings
            // and returned to the app
        }
    }
}
