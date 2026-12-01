package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ShieldEmeraldLight
import com.example.ui.theme.ShieldWarningAmber

@Composable
fun SetupScreen(
    isBn: Boolean,
    isDeviceAdminActive: Boolean,
    isAccessibilityActive: Boolean,
    onActivateDeviceAdmin: () -> Unit,
    onActivateAccessibility: () -> Unit,
    onToggleLanguage: () -> Unit,
    onCompleteSetup: (password: String, question: String, answer: String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val defaultQuestions = if (isBn) listOf(
        "আপনার প্রিয় স্কুল বা মাদ্রাসার নাম কি?",
        "আপনার প্রথম প্রিয় শিক্ষকের নাম কি?",
        "আপনার জন্মস্থান বা প্রিয় শহর কোনটি?",
        "আপনার প্রিয় বইয়ের নাম কি?"
    ) else listOf(
        "What was the name of your first school?",
        "What is the name of your favorite teacher?",
        "What is your birth city?",
        "What is your favorite book?"
    )

    var selectedQuestion by remember { mutableStateOf(defaultQuestions[0]) }
    var customQuestion by remember { mutableStateOf("") }
    var isCustomSelected by remember { mutableStateOf(false) }
    var securityAnswer by remember { mutableStateOf("") }

    var validationError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Language selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onToggleLanguage,
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("setup_language_toggle_button")
                ) {
                    Icon(imageVector = Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = if (isBn) "English" else "বাংলা")
                }
            }

            // Header Icon & Title
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_icon_1794498992542),
                    contentDescription = "PureShield",
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                )
            }

            Text(
                text = if (isBn) "PureShield সেটআপ করুন" else "Welcome to PureShield",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )

            Text(
                text = if (isBn) {
                    "আপনার ফোনে যেকোনো পর্ন বা অ্যাডাল্ট কনটেন্ট সম্পূর্ণ বন্ধ করতে এবং পাসওয়ার্ড ছাড়া আনইনস্টল প্রতিরোধ করতে নিচের ধাপগুলো সম্পন্ন করুন।"
                } else {
                    "Block all adult & pornographic content on your device and prevent uninstallation without your Master Password."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            // Step 1 Card: Set Master Password
            Card(
                shape = RoundedCornerShape(18.dp),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ShieldEmeraldLight,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("1", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = if (isBn) "মাস্টার পাসওয়ার্ড সেট করুন" else "Set Master Password",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Text(
                        text = if (isBn) "এই পাসওয়ার্ড ছাড়া PureShield আনইনস্টল বা বন্ধ করা যাবে না।"
                        else "Without this password, PureShield cannot be uninstalled or disabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            validationError = null
                        },
                        label = { Text(if (isBn) "নতুন মাস্টার পাসওয়ার্ড (PIN বা টেক্সট)" else "New Master Password (PIN or Text)") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_password_input")
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            validationError = null
                        },
                        label = { Text(if (isBn) "পাসওয়ার্ড নিশ্চিত করুন" else "Confirm Password") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_confirm_password_input")
                    )
                }
            }

            // Step 2 Card: Security Question
            Card(
                shape = RoundedCornerShape(18.dp),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ShieldEmeraldLight,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("2", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = if (isBn) "জরুরি রিকভারি প্রশ্ন" else "Emergency Recovery Question",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Text(
                        text = if (isBn) "পাসওয়ার্ড ভুলে গেলে এই উত্তরের মাধ্যমে আনলক করতে পারবেন।"
                        else "If you ever forget your password, you can recover access using this answer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        defaultQuestions.forEach { q ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(
                                    selected = !isCustomSelected && selectedQuestion == q,
                                    onClick = {
                                        isCustomSelected = false
                                        selectedQuestion = q
                                    }
                                )
                                Text(
                                    text = q,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = securityAnswer,
                        onValueChange = {
                            securityAnswer = it
                            validationError = null
                        },
                        label = { Text(if (isBn) "আপনার গোপন উত্তর" else "Your Secret Answer") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_security_answer_input")
                    )
                }
            }

            // Step 3 Card: Device Administrator (Prevents Uninstallation)
            Card(
                shape = RoundedCornerShape(18.dp),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isDeviceAdminActive) ShieldEmeraldLight else ShieldWarningAmber,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isDeviceAdminActive) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                } else {
                                    Text("3", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = if (isBn) "ডিভাইস অ্যাডমিনিস্ট্রেটর (আনইনস্টল প্রতিরোধ)" else "Device Admin (Uninstall Protection)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Text(
                        text = if (isBn) {
                            "এটি সক্রিয় করলে ফোন সিস্টেমের সাধারণ সেটিংস থেকে এই অ্যাপটি কেউ আনইনস্টল করতে পারবে না।"
                        } else {
                            "Activating Device Admin stops normal Android uninstallation of this app."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onActivateDeviceAdmin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDeviceAdminActive) MaterialTheme.colorScheme.surfaceVariant else ShieldEmeraldLight,
                            contentColor = if (isDeviceAdminActive) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_device_admin_button")
                    ) {
                        Icon(
                            imageVector = if (isDeviceAdminActive) Icons.Default.CheckCircle else Icons.Default.Security,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDeviceAdminActive) {
                                if (isBn) "সক্রিয় রয়েছে ✓" else "Active ✓"
                            } else {
                                if (isBn) "ডিভাইস অ্যাডমিন সক্রিয় করুন" else "Activate Device Admin"
                            }
                        )
                    }
                }
            }

            // Step 4 Card: Accessibility Service (Blocks adult URLs & guards settings)
            Card(
                shape = RoundedCornerShape(18.dp),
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isAccessibilityActive) ShieldEmeraldLight else ShieldWarningAmber,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isAccessibilityActive) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                } else {
                                    Text("4", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = if (isBn) "পর্ন ব্লকার অ্যাক্সেসিবিলিটি সার্ভিস" else "Accessibility Adult Blocker",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Text(
                        text = if (isBn) {
                            "এটি ব্রাউজারে পর্ন ওয়েবসাইট ও কি-ওয়ার্ড স্ক্যান করে আটকে দেয় এবং পাসওয়ার্ড ছাড়া সেটিংসের মাধ্যমে অ্যাপ আনইনস্টল চেষ্টা রুখে দেয়।"
                        } else {
                            "Inspects browser URLs in real-time to block adult content and guards phone settings from unauthorized tampering."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = onActivateAccessibility,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAccessibilityActive) MaterialTheme.colorScheme.surfaceVariant else ShieldEmeraldLight,
                            contentColor = if (isAccessibilityActive) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setup_accessibility_button")
                    ) {
                        Icon(
                            imageVector = if (isAccessibilityActive) Icons.Default.CheckCircle else Icons.Default.Visibility,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAccessibilityActive) {
                                if (isBn) "ব্লকার সক্রিয় রয়েছে ✓" else "Blocker Active ✓"
                            } else {
                                if (isBn) "অ্যাক্সেসিবিলিটি চালু করুন" else "Enable Accessibility Blocker"
                            }
                        )
                    }
                }
            }

            // Error display
            AnimatedVisibility(visible = validationError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Finish Setup Button
            Button(
                onClick = {
                    if (password.length < 4) {
                        validationError = if (isBn) "পাসওয়ার্ড অন্তত ৪ অক্ষরের হতে হবে।" else "Password must be at least 4 characters."
                        return@Button
                    }
                    if (password != confirmPassword) {
                        validationError = if (isBn) "উভয় পাসওয়ার্ড হুবহু একই হতে হবে।" else "Passwords do not match."
                        return@Button
                    }
                    if (securityAnswer.isBlank()) {
                        validationError = if (isBn) "অনুগ্রহ করে নিরাপত্তা প্রশ্নের একটি উত্তর দিন।" else "Please provide a security answer."
                        return@Button
                    }

                    val question = if (isCustomSelected && customQuestion.isNotBlank()) customQuestion else selectedQuestion
                    onCompleteSetup(password, question, securityAnswer)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ShieldEmeraldLight),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("setup_finish_button")
            ) {
                Icon(imageVector = Icons.Default.Shield, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBn) "সুরক্ষা চালু করুন (Start PureShield)" else "Start PureShield Protection",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
