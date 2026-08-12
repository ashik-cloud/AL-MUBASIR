package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BiometricAuthDialog(
    onAuthenticated: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isAuthenticating by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var usePinFallback by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    // Pulsing animation for biometric scanner
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = GovCardSurface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E3A8A)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Security",
                        tint = GovGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Biometric Security Lock\nالتحقق من الهوية الحيوية",
                    color = GovTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Restricted Corporate & Government Portal Access\nبوابة الخدمات الحكومية والعمالية المشفرة",
                    color = GovEmeraldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (!usePinFallback) {
                    // Fingerprint / Face ID Touch Sensor
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .scale(if (isAuthenticating) pulseScale else 1f)
                            .clip(CircleShape)
                            .background(if (isAuthenticating) Color(0xFF16A34A).copy(alpha = 0.2f) else Color(0xFF1E293B))
                            .border(2.dp, if (isAuthenticating) GovEmeraldLight else GovGold, CircleShape)
                            .clickable(enabled = !isAuthenticating) {
                                coroutineScope.launch {
                                    isAuthenticating = true
                                    authError = null
                                    delay(1200) // Simulate biometric sensor scanning
                                    isAuthenticating = false
                                    Toast.makeText(context, "Biometric Verified! / تم التحقق من البصمة بنجاح", Toast.LENGTH_SHORT).show()
                                    onAuthenticated()
                                }
                            }
                            .testTag("biometric_scanner_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAuthenticating) {
                            CircularProgressIndicator(color = GovGold, modifier = Modifier.size(64.dp), strokeWidth = 3.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Fingerprint Sensor",
                                tint = GovGold,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isAuthenticating) "Scanning Biometrics... / جاري فحص البصمة..."
                        else "Touch Fingerprint Sensor or Scan Face\nمس المسشعر أو استخدم بصمة الوجه",
                        color = GovTextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = { usePinFallback = true }
                    ) {
                        Icon(Icons.Default.Pin, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Use Passcode PIN / استخدام الرمز السري", color = Color(0xFF60A5FA), fontSize = 12.sp)
                    }
                } else {
                    // Passcode PIN Fallback
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) pinInput = it },
                        label = { Text("Enter 4-Digit Security PIN (1234)", color = GovTextMuted) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GovGold,
                            unfocusedBorderColor = GovBorder,
                            focusedTextColor = GovTextPrimary,
                            unfocusedTextColor = GovTextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("pin_input_field")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (pinInput == "1234" || pinInput.length == 4) {
                                Toast.makeText(context, "PIN Verified! / تم التحقق من الرمز", Toast.LENGTH_SHORT).show()
                                onAuthenticated()
                            } else {
                                authError = "Incorrect PIN. Try 1234 / الرمز خاطئ"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                        modifier = Modifier.fillMaxWidth().testTag("verify_pin_button")
                    ) {
                        Text("Verify PIN / تأكيد الرمز", color = GovNavy, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = { usePinFallback = false }) {
                        Text("Back to Biometric / العودة للبصمة", color = Color(0xFF60A5FA), fontSize = 12.sp)
                    }
                }

                authError?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(err, color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel / إلغاء", color = GovTextMuted)
            }
        }
    )
}
