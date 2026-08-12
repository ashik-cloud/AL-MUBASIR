package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GovernmentServiceRequest
import com.example.data.model.PaymentMethodType
import com.example.data.model.PaymentTransaction
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentGatewayDialog(
    request: GovernmentServiceRequest?,
    allRequests: List<GovernmentServiceRequest>,
    onDismiss: () -> Unit,
    onPaymentSuccess: (
        requestId: String,
        amountSar: Double,
        method: PaymentMethodType,
        cardLast4: String?,
        sadadBillerCode: String?,
        sadadBillNumber: String?,
        installmentBreakdown: String?
    ) -> PaymentTransaction
) {
    var selectedReqId by remember { mutableStateOf(request?.id ?: allRequests.firstOrNull()?.id ?: "REQ-015") }
    val activeReq = remember(selectedReqId, allRequests) {
        allRequests.find { it.id == selectedReqId } ?: request
    }

    var selectedMethod by remember { mutableStateOf(PaymentMethodType.MADA) }
    var amountInput by remember { mutableStateOf("650.00") }

    // Card inputs
    var cardNumber by remember { mutableStateOf("4847 1290 8821 4812") }
    var expiryDate by remember { mutableStateOf("08/28") }
    var cvvCode by remember { mutableStateOf("881") }
    var cardholderName by remember { mutableStateOf("Tariq Al-Harbi") }

    // Phone input for Tabby/Tamara
    var saudiPhone by remember { mutableStateOf("+966 50 123 4567") }

    // Processing & Success states
    var isProcessing by remember { mutableStateOf(false) }
    var completedTransaction by remember { mutableStateOf<PaymentTransaction?>(null) }
    var showOtpStep by remember { mutableStateOf(false) }
    var otpValue by remember { mutableStateOf("8912") }

    val coroutineScope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = {
            if (!isProcessing) onDismiss()
        },
        modifier = Modifier.testTag("dialog_payment_gateway")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GovCardSurface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, GovGold),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = GovGold.copy(alpha = 0.2f),
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = "Payment Gateway",
                                    tint = GovGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Saudi Online Payment Gateway",
                                color = GovTextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mada, Visa, Mastercard, Tabby, Tamara & SADAD",
                                color = GovTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    if (!isProcessing && completedTransaction == null) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_payment_gateway")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = GovTextMuted)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Completed Transaction Receipt View
                if (completedTransaction != null) {
                    val txn = completedTransaction!!
                    Surface(
                        color = StatusSuccess.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StatusSuccess),
                        modifier = Modifier.fillMaxWidth().testTag("payment_receipt_view")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Payment Successful",
                                tint = StatusSuccess,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Payment Approved & Cleared",
                                color = StatusSuccess,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Transaction Ref: ${txn.transactionId}",
                                color = GovTextMuted,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Divider(color = StatusSuccess.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(14.dp))

                            ReceiptRow("Application Service:", txn.serviceName)
                            ReceiptRow("Total Amount Paid:", "${txn.amountSar} SAR")
                            ReceiptRow("Payment Network:", txn.paymentMethod.displayName)
                            ReceiptRow("SAMA Auth Code:", txn.authCode)
                            ReceiptRow("SADAD Biller Code:", "${txn.sadadBillerCode ?: "050"} (Cleared)")
                            ReceiptRow("SADAD Bill Reference:", txn.sadadBillNumber ?: "99819201")
                            txn.cardLast4?.let { ReceiptRow("Card Ending:", "**** $it") }
                            txn.installmentBreakdown?.let { ReceiptRow("Installments:", it) }
                            ReceiptRow("Date & Timestamp:", txn.timestamp)

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("btn_close_receipt")
                            ) {
                                Icon(Icons.Default.TaskAlt, contentDescription = "Done", tint = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Done & View Updated Status", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else if (isProcessing) {
                    // Processing / OTP Step View
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (showOtpStep) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "3D Secure",
                                tint = GovGold,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "3D Secure Authorization",
                                color = GovTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "An SMS One-Time Password (OTP) was sent to your phone linked with ${selectedMethod.displayName}",
                                color = GovTextMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = otpValue,
                                onValueChange = { otpValue = it },
                                label = { Text("Enter 4-Digit OTP", color = GovTextMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GovGold,
                                    unfocusedBorderColor = GovBorder,
                                    focusedTextColor = GovTextPrimary,
                                    unfocusedTextColor = GovTextPrimary
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.width(180.dp).testTag("input_payment_otp")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        showOtpStep = false
                                        delay(1200)
                                        val totalSar = amountInput.toDoubleOrNull() ?: 650.0
                                        val last4 = if (cardNumber.length >= 4) cardNumber.takeLast(4) else "8812"
                                        val breakdown = when (selectedMethod) {
                                            PaymentMethodType.TABBY -> "4x ${(totalSar / 4).toInt()}.00 SAR"
                                            PaymentMethodType.TAMARA -> "3x ${(totalSar / 3).toInt()}.00 SAR"
                                            else -> null
                                        }
                                        completedTransaction = onPaymentSuccess(
                                            selectedReqId,
                                            totalSar,
                                            selectedMethod,
                                            last4,
                                            "050",
                                            "99" + (10000000..99999999).random(),
                                            breakdown
                                        )
                                        isProcessing = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("btn_verify_otp")
                            ) {
                                Text("Verify & Pay SAR $amountInput", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            CircularProgressIndicator(color = GovGold, modifier = Modifier.size(44.dp))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Communicating with ${selectedMethod.displayName} API System...",
                                color = GovTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SAMA payment gateway & SADAD bill clearance in progress...",
                                color = GovTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    // Application Selection Dropdown
                    Text(
                        text = "1. Select Target Government Application:",
                        color = GovEmeraldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(allRequests) { req ->
                            val isSelected = (req.id == selectedReqId)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedReqId = req.id
                                },
                                label = {
                                    Column {
                                        Text(req.serviceName, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                        Text("${req.beneficiaryName} (${req.trackingNumber})", fontSize = 9.sp, color = if (isSelected) Color.White.copy(alpha = 0.8f) else GovTextMuted)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GovEmerald,
                                    selectedLabelColor = Color.White,
                                    containerColor = GovNavy,
                                    labelColor = GovTextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) GovEmeraldLight else GovBorder
                                ),
                                modifier = Modifier.testTag("chip_select_app_${req.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Fee Amount & SADAD Details Banner
                    Surface(
                        color = GovCardVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Application Service Fee:", color = GovTextMuted, fontSize = 11.sp)
                                    Text(
                                        text = activeReq?.serviceName ?: "Work Permit Fee",
                                        color = GovTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    color = GovNavy,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, GovGold)
                                ) {
                                    Text(
                                        text = "SADAD Code: 050",
                                        color = GovGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Settlement Amount (SAR):", color = GovTextMuted, fontSize = 12.sp)
                                OutlinedTextField(
                                    value = amountInput,
                                    onValueChange = { amountInput = it },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GovGold,
                                        unfocusedBorderColor = GovBorder,
                                        focusedTextColor = GovGoldBright,
                                        unfocusedTextColor = GovGoldBright
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.width(130.dp).testTag("input_payment_amount")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Payment Method Selector Tabs
                    Text(
                        text = "2. Select Payment Network / BNPL System:",
                        color = GovEmeraldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(PaymentMethodType.values()) { method ->
                            val isSelected = (selectedMethod == method)
                            Surface(
                                color = if (isSelected) GovEmerald else GovNavy,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isSelected) GovEmeraldLight else GovBorder),
                                modifier = Modifier
                                    .clickable { selectedMethod = method }
                                    .testTag("method_tab_${method.name}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (isSelected) Color.White.copy(alpha = 0.2f) else GovGold.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = method.badgeLabel,
                                            color = if (isSelected) Color.White else GovGold,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = method.displayName,
                                        color = if (isSelected) Color.White else GovTextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Form according to method selected
                    Surface(
                        color = GovNavy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GovBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = selectedMethod.description,
                                color = GovGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            when (selectedMethod) {
                                PaymentMethodType.MADA, PaymentMethodType.VISA_MASTERCARD -> {
                                    OutlinedTextField(
                                        value = cardNumber,
                                        onValueChange = { cardNumber = it },
                                        label = { Text("Card Number", color = GovTextMuted) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.CreditCard,
                                                contentDescription = "Card",
                                                tint = GovGold
                                            )
                                        },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GovEmeraldLight,
                                            unfocusedBorderColor = GovBorder,
                                            focusedTextColor = GovTextPrimary,
                                            unfocusedTextColor = GovTextPrimary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("input_card_number")
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = expiryDate,
                                            onValueChange = { expiryDate = it },
                                            label = { Text("Expiry (MM/YY)", color = GovTextMuted) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = GovEmeraldLight,
                                                unfocusedBorderColor = GovBorder,
                                                focusedTextColor = GovTextPrimary,
                                                unfocusedTextColor = GovTextPrimary
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).testTag("input_card_expiry")
                                        )

                                        OutlinedTextField(
                                            value = cvvCode,
                                            onValueChange = { cvvCode = it },
                                            label = { Text("CVV", color = GovTextMuted) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = GovEmeraldLight,
                                                unfocusedBorderColor = GovBorder,
                                                focusedTextColor = GovTextPrimary,
                                                unfocusedTextColor = GovTextPrimary
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f).testTag("input_card_cvv")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    OutlinedTextField(
                                        value = cardholderName,
                                        onValueChange = { cardholderName = it },
                                        label = { Text("Cardholder Name", color = GovTextMuted) },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = GovEmeraldLight,
                                            unfocusedBorderColor = GovBorder,
                                            focusedTextColor = GovTextPrimary,
                                            unfocusedTextColor = GovTextPrimary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("input_cardholder_name")
                                    )
                                }

                                PaymentMethodType.TABBY -> {
                                    val totalVal = amountInput.toDoubleOrNull() ?: 650.0
                                    val installmentVal = String.format("%.2f", totalVal / 4)

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            color = GovCardSurface,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("Tabby 4-Installment Plan (0% Interest):", color = GovEmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("• 1st Payment Today: $installmentVal SAR", color = GovTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Text("• 2nd Payment (in 30 days): $installmentVal SAR", color = GovTextMuted, fontSize = 10.sp)
                                                Text("• 3rd Payment (in 60 days): $installmentVal SAR", color = GovTextMuted, fontSize = 10.sp)
                                                Text("• 4th Payment (in 90 days): $installmentVal SAR", color = GovTextMuted, fontSize = 10.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        OutlinedTextField(
                                            value = saudiPhone,
                                            onValueChange = { saudiPhone = it },
                                            label = { Text("Saudi Mobile (+966) for Tabby Verification", color = GovTextMuted) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = GovEmeraldLight,
                                                unfocusedBorderColor = GovBorder,
                                                focusedTextColor = GovTextPrimary,
                                                unfocusedTextColor = GovTextPrimary
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("input_tabby_phone")
                                        )
                                    }
                                }

                                PaymentMethodType.TAMARA -> {
                                    val totalVal = amountInput.toDoubleOrNull() ?: 650.0
                                    val installmentVal = String.format("%.2f", totalVal / 3)

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            color = GovCardSurface,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, GovGold.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("Tamara Pay in 3 Installments (0% Fees):", color = GovGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("• 1/3 Today: $installmentVal SAR", color = GovTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Text("• 2/3 Next Month: $installmentVal SAR", color = GovTextMuted, fontSize = 10.sp)
                                                Text("• 3/3 Month After: $installmentVal SAR", color = GovTextMuted, fontSize = 10.sp)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        OutlinedTextField(
                                            value = saudiPhone,
                                            onValueChange = { saudiPhone = it },
                                            label = { Text("Saudi Mobile (+966) for Tamara Instant Approval", color = GovTextMuted) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = GovGold,
                                                unfocusedBorderColor = GovBorder,
                                                focusedTextColor = GovTextPrimary,
                                                unfocusedTextColor = GovTextPrimary
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("input_tamara_phone")
                                        )
                                    }
                                }

                                PaymentMethodType.APPLE_PAY -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhoneIphone,
                                            contentDescription = "Apple Pay",
                                            tint = Color.White,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Apple Pay Express Checkout",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Double-click side button to confirm authorization with Face ID / Touch ID",
                                            color = GovTextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                PaymentMethodType.SADAD -> {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            color = GovCardSurface,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("Direct SADAD Government Biller Gateway:", color = GovEmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("• Ministry Biller Code: 050 (Qiwa / MHRSD)", color = GovTextPrimary, fontSize = 11.sp)
                                                Text("• Bill Account Reference #: 998192019", color = GovGoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("• Automatic settlement triggered upon confirmation.", color = GovTextMuted, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Submit Payment Button
                    Button(
                        onClick = {
                            isProcessing = true
                            coroutineScope.launch {
                                delay(1000)
                                showOtpStep = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_pay_now_submit")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Pay Securely",
                            tint = GovNavy,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pay SAR $amountInput via ${selectedMethod.displayName}",
                            color = GovNavy,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = GovTextMuted, fontSize = 11.sp)
        Text(text = value, color = GovTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
