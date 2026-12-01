package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BlockedLogItem
import com.example.ui.theme.ShieldAlertRed
import com.example.ui.theme.ShieldEmeraldDark
import com.example.ui.theme.ShieldEmeraldLight
import com.example.ui.theme.ShieldWarningAmber
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    isBn: Boolean,
    cleanDays: Int,
    blockedCount: Int,
    blockedLogs: List<BlockedLogItem>,
    isProtectionActive: Boolean,
    isUninstallProtectionActive: Boolean,
    isAdultAppsBlocked: Boolean,
    isDeviceAdminActive: Boolean,
    isAccessibilityActive: Boolean,
    customKeywords: Set<String>,
    onToggleProtection: (Boolean, String) -> Boolean,
    onToggleUninstallProtection: (Boolean, String) -> Boolean,
    onToggleAdultApps: (Boolean, String) -> Boolean,
    onAddCustomKeyword: (String) -> Unit,
    onRemoveCustomKeyword: (String) -> Unit,
    onResetStreak: () -> Unit,
    onOpenUrgeSos: () -> Unit,
    onTestBlocker: () -> Unit,
    onActivateDeviceAdmin: () -> Unit,
    onActivateAccessibility: () -> Unit,
    onDeactivateAdminWithPassword: (String) -> Boolean,
    onLockApp: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val context = LocalContext.current
    var showPasswordDialogForAction by remember { mutableStateOf<String?>(null) } // "PROTECTION", "UNINSTALL_SHIELD", "ADULT_APPS", "DEACTIVATE_ADMIN"
    var enteredPassword by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    var showCustomKeywordsDialog by remember { mutableStateOf(false) }
    var newKeywordInput by remember { mutableStateOf("") }

    var showLogsDialog by remember { mutableStateOf(false) }
    var showResetStreakConfirm by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_icon_1794498992542),
                            contentDescription = "PureShield",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = "PureShield",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onToggleLanguage,
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("dashboard_language_button")
                        ) {
                            Text(text = if (isBn) "EN" else "বাং", fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = onLockApp,
                            modifier = Modifier.testTag("dashboard_lock_button")
                        ) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock App")
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // 1. Protection Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isProtectionActive && isDeviceAdminActive && isAccessibilityActive)
                            ShieldEmeraldDark else ShieldWarningAmber
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isProtectionActive) Icons.Default.Shield else Icons.Default.ShieldMoon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Text(
                            text = if (isProtectionActive && isDeviceAdminActive && isAccessibilityActive) {
                                if (isBn) "🛡️ পূর্ণাঙ্গ পর্ন ও আনইনস্টল সুরক্ষা সক্রিয়" else "🛡️ Full Porn & Tamper Shield Active"
                            } else {
                                if (isBn) "⚠️ কিছু প্রয়োজনীয় পারমিশন প্রয়োজন" else "⚠️ Action Required for Full Protection"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = if (isBn) {
                                "ফোন ব্রাউজার, অ্যাপ এবং ফোন সেটিংস সম্পূর্ণ পাহারা দেওয়া হচ্ছে। কোনো পর্ন কনটেন্ট প্রদর্শিত হবে না।"
                            } else {
                                "All browsers and phone settings are actively guarded. Adult content is blocked."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f)),
                            textAlign = TextAlign.Center
                        )

                        // Status badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.25f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isDeviceAdminActive) "✓ Admin Active" else "✗ Admin Off",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (!isDeviceAdminActive) {
                                        TextButton(
                                            onClick = onActivateDeviceAdmin,
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(
                                                text = if (isBn) "চালু করুন" else "Enable",
                                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.25f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isAccessibilityActive) "✓ Blocker Active" else "✗ Blocker Off",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (!isAccessibilityActive) {
                                        TextButton(
                                            onClick = onActivateAccessibility,
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(
                                                text = if (isBn) "চালু করুন" else "Enable",
                                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Urgent Urge Relief (Panic SOS) Button
            item {
                Button(
                    onClick = onOpenUrgeSos,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShieldEmeraldLight
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("dashboard_urge_sos_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SelfImprovement,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isBn) "প্রলোভন নিয়ন্ত্রণ সাহায্য (Urge SOS)" else "Emergency Urge Relief SOS",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // 3. Clean Streak Tracker
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = ShieldWarningAmber
                                )
                                Text(
                                    text = if (isBn) "পবিত্রতার দিনলিপি (Clean Streak)" else "Purity & Recovery Streak",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            TextButton(
                                onClick = { showResetStreakConfirm = true },
                                modifier = Modifier.testTag("dashboard_reset_streak_button")
                            ) {
                                Text(
                                    text = if (isBn) "রিসেট" else "Reset",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "$cleanDays ${if (isBn) "দিন" else "Days"}",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ShieldEmeraldLight
                                    )
                                )
                                Text(
                                    text = if (isBn) "আপনি সম্পূর্ণ পর্নমুক্ত রয়েছেন!" else "Porn-Free & Self-Controlled!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val milestoneLabel = when {
                                cleanDays >= 90 -> if (isBn) "🏆 ব্রেইন রিসেট" else "🏆 Brain Reset"
                                cleanDays >= 30 -> if (isBn) "🌟 নতুন অভ্যাস" else "🌟 New Habit"
                                cleanDays >= 14 -> if (isBn) "🔥 জয়ী মন" else "🔥 Mind Rewiring"
                                cleanDays >= 7 -> if (isBn) "💪 দৃঢ় সংকল্প" else "💪 Determined"
                                cleanDays >= 3 -> if (isBn) "🌱 ধৈর্যশীল" else "🌱 Patient"
                                else -> if (isBn) "🎯 প্রথম দিন" else "🎯 Day 1"
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = milestoneLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Blocked Content Counter & History
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = null,
                                    tint = ShieldAlertRed
                                )
                                Text(
                                    text = if (isBn) "ব্লককৃত প্রচেষ্টা" else "Blocked Attempts",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            TextButton(
                                onClick = { showLogsDialog = true },
                                modifier = Modifier.testTag("dashboard_view_logs_button")
                            ) {
                                Text(if (isBn) "লগ দেখুন ($blockedCount)" else "Logs ($blockedCount)")
                            }
                        }

                        Text(
                            text = if (isBn) {
                                "এখন পর্যন্ত সর্বমোট $blockedCount বার অ্যাডাল্ট কনটেন্ট ও ওয়েবসাইট সফলভাবে আটকানো হয়েছে।"
                            } else {
                                "A total of $blockedCount adult content and access attempts have been intercepted."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onTestBlocker,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_test_blocker_button")
                            ) {
                                Icon(imageVector = Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "টেস্ট করুন" else "Test Blocker")
                            }

                            Button(
                                onClick = { showCustomKeywordsDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_custom_keywords_button")
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "কাস্টম ব্লকলিস্ট" else "Custom Words")
                            }
                        }
                    }
                }
            }

            // 5. Cloudflare Family Safe DNS Setup (Network-Level Protection)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Dns, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (isBn) "নেটওয়ার্ক পর্যায়ে পর্ন বন্ধ (Private DNS)" else "Network Level Adult Blocking (Private DNS)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Text(
                            text = if (isBn) {
                                "ফোনের সেটিংস -> Network/Connection -> Private DNS-এ family.cloudflare-dns.com দিলে পুরো ফোনের সকল অ্যাপে পর্ন ওয়েবসাইট লোড হওয়া চিরতরে বন্ধ হয়ে যাবে।"
                            } else {
                                "Set Private DNS in Android Settings to family.cloudflare-dns.com for system-wide adult content filtration."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("DNS", "family.cloudflare-dns.com")
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(
                                        context,
                                        if (isBn) "DNS হোস্টনেম কপি করা হয়েছে!" else "DNS Hostname copied!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_copy_dns_button")
                            ) {
                                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "DNS কপি করুন" else "Copy DNS")
                            }

                            Button(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_open_dns_settings_button")
                            ) {
                                Icon(imageVector = Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "সেটিংস খুলুন" else "Open Settings")
                            }
                        }
                    }
                }
            }

            // 6. Security & Uninstall Toggles (Locked behind Master Password)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = if (isBn) "নিরাপত্তা ও আনইনস্টল সুরক্ষা সেটিংস" else "Security & Protection Settings",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        Text(
                            text = if (isBn) "যেকোনো সেটিংস পরিবর্তন করতে মাস্টার পাসওয়ার্ড প্রয়োজন।"
                            else "Modifying any protection setting requires Master Password verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Toggle 1: Uninstall & Settings Protection
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "আনইনস্টল ও সেটিংস শিল্ড" else "Uninstall & Settings Shield",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = if (isBn) "পাসওয়ার্ড ছাড়া ফোন সেটিংস বা আনইনস্টল ব্লক করে" else "Blocks access to phone settings/uninstall without PIN",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isUninstallProtectionActive,
                                onCheckedChange = {
                                    showPasswordDialogForAction = "UNINSTALL_SHIELD"
                                },
                                modifier = Modifier.testTag("dashboard_uninstall_shield_switch")
                            )
                        }

                        Divider()

                        // Toggle 2: Adult App Blocker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "অ্যাডাল্ট ও বেনামী ব্রাউজার ব্লক" else "Adult & Bypass Apps Blocker",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = if (isBn) "টিন্ডার, বেনামী ব্রাউজার ইত্যাদি প্রতিরোধ করে" else "Blocks adult dating and private bypass apps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isAdultAppsBlocked,
                                onCheckedChange = {
                                    showPasswordDialogForAction = "ADULT_APPS"
                                },
                                modifier = Modifier.testTag("dashboard_adult_apps_switch")
                            )
                        }
                    }
                }
            }

            // 7. Danger Zone / Deactivate with Password
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ShieldAlertRed.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isBn) "⚠️ অ্যাপ আনইনস্টল বা বন্ধ করার নিয়ম" else "⚠️ Legitimate App Deactivation",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ShieldAlertRed
                            )
                        )
                        Text(
                            text = if (isBn) {
                                "আপনি যদি বৈধভাবে এই অ্যাপ আনইনস্টল করতে চান, তবে নিচে মাস্টার পাসওয়ার্ড দিয়ে ডিভাইস অ্যাডমিন নিষ্ক্রিয় করতে হবে। পাসওয়ার্ড ছাড়া কেউ এই অ্যাপ মুছতে পারবে না।"
                            } else {
                                "To legitimately uninstall PureShield, you must authenticate with your Master Password to deactivate Device Admin."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp
                        )

                        OutlinedButton(
                            onClick = { showPasswordDialogForAction = "DEACTIVATE_ADMIN" },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ShieldAlertRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_deactivate_admin_button")
                        ) {
                            Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isBn) "পাসওয়ার্ড দিয়ে অ্যাডমিন ডিঅ্যাক্টিভেট করুন" else "Deactivate Admin with Password")
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Password Challenge Dialog for critical operations
    if (showPasswordDialogForAction != null) {
        val action = showPasswordDialogForAction
        AlertDialog(
            onDismissRequest = {
                showPasswordDialogForAction = null
                enteredPassword = ""
                passwordError = null
            },
            title = {
                Text(
                    text = if (isBn) "🔒 মাস্টার পাসওয়ার্ড দিন" else "🔒 Enter Master Password",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isBn) "এই পরিবর্তনটি করতে আপনার নিরাপত্তা পাসওয়ার্ড প্রদান করুন:"
                        else "Enter your master password to authorize this action:",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    OutlinedTextField(
                        value = enteredPassword,
                        onValueChange = {
                            enteredPassword = it
                            passwordError = null
                        },
                        label = { Text(if (isBn) "মাস্টার পাসওয়ার্ড" else "Master Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = passwordError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_action_password_input")
                    )

                    if (passwordError != null) {
                        Text(
                            text = passwordError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = when (action) {
                            "UNINSTALL_SHIELD" -> onToggleUninstallProtection(!isUninstallProtectionActive, enteredPassword)
                            "ADULT_APPS" -> onToggleAdultApps(!isAdultAppsBlocked, enteredPassword)
                            "DEACTIVATE_ADMIN" -> onDeactivateAdminWithPassword(enteredPassword)
                            else -> false
                        }

                        if (success) {
                            showPasswordDialogForAction = null
                            enteredPassword = ""
                            passwordError = null
                        } else {
                            passwordError = if (isBn) "ভুল পাসওয়ার্ড! অনুমোদন বাতিল হয়েছে।" else "Incorrect password! Authorization failed."
                        }
                    },
                    modifier = Modifier.testTag("dashboard_action_password_confirm_button")
                ) {
                    Text(if (isBn) "যাচাই করুন" else "Verify")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPasswordDialogForAction = null
                        enteredPassword = ""
                        passwordError = null
                    }
                ) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }

    // Custom Keywords Dialog
    if (showCustomKeywordsDialog) {
        AlertDialog(
            onDismissRequest = {
                showCustomKeywordsDialog = false
                newKeywordInput = ""
            },
            title = {
                Text(
                    text = if (isBn) "কাস্টম ব্লকলিস্ট" else "Custom Blocklist",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newKeywordInput,
                            onValueChange = { newKeywordInput = it },
                            label = { Text(if (isBn) "শব্দ বা ডোমেন" else "Keyword / Domain") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_keyword_input")
                        )
                        Button(
                            onClick = {
                                if (newKeywordInput.isNotBlank()) {
                                    onAddCustomKeyword(newKeywordInput)
                                    newKeywordInput = ""
                                }
                            },
                            modifier = Modifier.testTag("custom_keyword_add_button")
                        ) {
                            Text(if (isBn) "যোগ" else "Add")
                        }
                    }

                    if (customKeywords.isEmpty()) {
                        Text(
                            text = if (isBn) "কোনো কাস্টম শব্দ যোগ করা নেই।" else "No custom keywords added yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                        ) {
                            items(customKeywords.toList()) { word ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "• $word", style = MaterialTheme.typography.bodyMedium)
                                    IconButton(onClick = { onRemoveCustomKeyword(word) }) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCustomKeywordsDialog = false }) {
                    Text(if (isBn) "সম্পন্ন" else "Done")
                }
            }
        )
    }

    // Logs Dialog
    if (showLogsDialog) {
        val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
        AlertDialog(
            onDismissRequest = { showLogsDialog = false },
            title = {
                Text(
                    text = if (isBn) "সাম্প্রতিক ব্লককৃত লগ" else "Recent Block Logs",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                if (blockedLogs.isEmpty()) {
                    Text(
                        text = if (isBn) "এখনও কোনো লগ রেকর্ড নেই। আপনার ফোন সুরক্ষিত রয়েছে।" else "No logs yet. Your device is safe.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(blockedLogs) { log ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "🚫 ${log.reason}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = ShieldAlertRed
                                        )
                                        Text(
                                            text = dateFormat.format(Date(log.timestamp)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "উৎস: ${log.sourceApp}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLogsDialog = false }) {
                    Text(if (isBn) "বন্ধ করুন" else "Close")
                }
            }
        )
    }

    // Reset Streak Confirm
    if (showResetStreakConfirm) {
        AlertDialog(
            onDismissRequest = { showResetStreakConfirm = false },
            title = {
                Text(
                    text = if (isBn) "দিনলিপি রিসেট করবেন?" else "Reset Clean Streak?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = if (isBn) {
                        "আপনি কি আপনার পবিত্রতার দিনলিপি নতুন করে শুরু করতে চান? হতাশ হবেন না, প্রতিটা নতুন দিন একটি নতুন সূচনা।"
                    } else {
                        "Resetting your clean streak to Day 0. Don't be discouraged, every setback is a setup for a stronger comeback."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetStreak()
                        showResetStreakConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShieldAlertRed)
                ) {
                    Text(if (isBn) "হ্যাঁ, রিসেট করুন" else "Yes, Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStreakConfirm = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}
