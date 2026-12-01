package com.example.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.data.SecurityPreferences
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ShieldAlertRed
import com.example.ui.theme.ShieldEmeraldLight

class UninstallShieldActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val prefs = remember { SecurityPreferences.getInstance(this) }
                val isBn = prefs.getLanguage() == "bn"

                UninstallShieldScreen(
                    isBn = isBn,
                    securityQuestion = prefs.getSecurityQuestion(),
                    onVerifyPassword = { input ->
                        val valid = prefs.verifyPassword(input)
                        if (valid) {
                            prefs.grantTemporaryGrace(3)
                        }
                        valid
                    },
                    onVerifySecurityAnswer = { answer ->
                        val valid = prefs.verifySecurityAnswer(answer)
                        if (valid) {
                            prefs.grantTemporaryGrace(3)
                        }
                        valid
                    },
                    onUnlockedSuccess = {
                        Toast.makeText(
                            this,
                            if (isBn) "সফলভাবে আনলক হয়েছে (৩ মিনিটের জন্য সুবিধা প্রদান করা হলো)" else "Successfully unlocked (3-minute grace granted)",
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(intent)
                        finish()
                    },
                    onExitToHome = {
                        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        startActivity(homeIntent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun UninstallShieldScreen(
    isBn: Boolean,
    securityQuestion: String,
    onVerifyPassword: (String) -> Boolean,
    onVerifySecurityAnswer: (String) -> Boolean,
    onUnlockedSuccess: () -> Unit,
    onExitToHome: () -> Unit
) {
    BackHandler {
        onExitToHome()
    }

    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var securityAnswerInput by remember { mutableStateOf("") }
    var forgotError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header & Shield icon
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(ShieldAlertRed.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock",
                        tint = ShieldAlertRed,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Text(
                    text = if (isBn) "🔒 আনইনস্টল সুরক্ষা সক্রিয়" else "🔒 Uninstall Protection Active",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isBn) {
                        "PureShield অথবা ফোন সেটিংসের এই অপশন পরিবর্তন বা আনইনস্টল করতে হলে আপনার মাস্টার পাসওয়ার্ড দিন।"
                    } else {
                        "To uninstall or modify PureShield / settings, enter your Master Password."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }

            // Input Form Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            errorMessage = null
                        },
                        label = { Text(if (isBn) "মাস্টার পাসওয়ার্ড" else "Master Password") },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (onVerifyPassword(passwordInput)) {
                                    onUnlockedSuccess()
                                } else {
                                    errorMessage = if (isBn) "ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।" else "Incorrect password! Try again."
                                }
                            }
                        ),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        isError = errorMessage != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("uninstall_shield_password_input")
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            if (onVerifyPassword(passwordInput)) {
                                onUnlockedSuccess()
                            } else {
                                errorMessage = if (isBn) "ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।" else "Incorrect password! Try again."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ShieldEmeraldLight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("uninstall_shield_submit_button")
                    ) {
                        Text(
                            text = if (isBn) "যাচাই করুন ও আনলক করুন" else "Verify & Unlock",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    if (securityQuestion.isNotBlank()) {
                        TextButton(
                            onClick = { showForgotDialog = true },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .testTag("uninstall_shield_forgot_button")
                        ) {
                            Icon(imageVector = Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "পাসওয়ার্ড ভুলে গেছেন?" else "Forgot Password?",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Cancel / Home button
            OutlinedButton(
                onClick = onExitToHome,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("uninstall_shield_cancel_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isBn) "বাতিল করে হোমে ফিরে যান" else "Cancel & Go to Home",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    // Forgot Password Dialog
    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = {
                showForgotDialog = false
                securityAnswerInput = ""
                forgotError = null
            },
            title = {
                Text(
                    text = if (isBn) "নিরাপত্তা প্রশ্ন দিয়ে উদ্ধার" else "Security Question Recovery",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isBn) "প্রশ্ন: $securityQuestion" else "Question: $securityQuestion",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    OutlinedTextField(
                        value = securityAnswerInput,
                        onValueChange = {
                            securityAnswerInput = it
                            forgotError = null
                        },
                        label = { Text(if (isBn) "আপনার উত্তর" else "Your Answer") },
                        singleLine = true,
                        isError = forgotError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (forgotError != null) {
                        Text(
                            text = forgotError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (onVerifySecurityAnswer(securityAnswerInput)) {
                            showForgotDialog = false
                            onUnlockedSuccess()
                        } else {
                            forgotError = if (isBn) "ভুল উত্তর! সঠিক উত্তর দিন।" else "Incorrect answer! Try again."
                        }
                    }
                ) {
                    Text(if (isBn) "যাচাই করুন" else "Verify")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }
}
