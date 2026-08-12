package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.data.model.PaymentMethodType
import com.example.data.model.PaymentTransaction
import com.example.ui.theme.*
import com.example.util.PdfInvoiceGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentTransactionLogScreen(
    transactions: List<PaymentTransaction>,
    onOpenPaymentGateway: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedMethodFilter by remember { mutableStateOf<PaymentMethodType?>(null) }
    var selectedTxnForInvoice by remember { mutableStateOf<PaymentTransaction?>(null) }

    val filteredTransactions = remember(transactions, searchQuery, selectedMethodFilter) {
        transactions.filter { txn ->
            val matchesSearch = searchQuery.isBlank() ||
                    txn.transactionId.contains(searchQuery, ignoreCase = true) ||
                    txn.requestId.contains(searchQuery, ignoreCase = true) ||
                    txn.serviceName.contains(searchQuery, ignoreCase = true) ||
                    (txn.sadadBillNumber?.contains(searchQuery, ignoreCase = true) == true)

            val matchesMethod = (selectedMethodFilter == null || txn.paymentMethod == selectedMethodFilter)
            matchesSearch && matchesMethod
        }
    }

    val totalSettledAmount = remember(transactions) {
        transactions.sumOf { it.amountSar }
    }

    val totalCount = transactions.size
    val sadadCount = remember(transactions) {
        transactions.count { it.paymentMethod == PaymentMethodType.SADAD || it.sadadBillerCode != null }
    }
    val bnplCount = remember(transactions) {
        transactions.count { it.paymentMethod.supportsInstallments }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_payment_transaction_log")
    ) {
        // Header Banner & New Payment FAB row
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GovGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = GovGold.copy(alpha = 0.2f),
                                shape = CircleShape,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = "Transactions",
                                        tint = GovGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Payment Gateway Transactions Log",
                                    color = GovTextPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ZATCA E-Invoices, SAMA Auth Receipts & SADAD Clearances",
                                    color = GovTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = onOpenPaymentGateway,
                            colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("btn_log_new_payment")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCard,
                                contentDescription = "New Payment",
                                tint = GovNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Payment", color = GovNavy, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Summary Stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            label = "Total Settled",
                            value = "${String.format("%.2f", totalSettledAmount)} SAR",
                            icon = Icons.Default.AccountBalanceWallet,
                            accentColor = GovGold,
                            modifier = Modifier.weight(1f)
                        )

                        StatCard(
                            label = "Completed Txns",
                            value = "$totalCount Cleared",
                            icon = Icons.Default.Verified,
                            accentColor = StatusSuccess,
                            modifier = Modifier.weight(1f)
                        )

                        StatCard(
                            label = "SADAD / BNPL",
                            value = "${sadadCount + bnplCount} Payments",
                            icon = Icons.Default.CreditScore,
                            accentColor = GovEmeraldLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Search & Filter Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Txn ID, App ID, Service, or SADAD #...", color = GovTextMuted, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GovGold) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = GovTextMuted)
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary,
                        focusedContainerColor = GovNavy,
                        unfocusedContainerColor = GovNavy
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_txn_search")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = (selectedMethodFilter == null),
                            onClick = { selectedMethodFilter = null },
                            label = { Text("All Gateway Networks", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GovEmerald,
                                selectedLabelColor = Color.White,
                                containerColor = GovNavy,
                                labelColor = GovTextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = (selectedMethodFilter == null),
                                borderColor = if (selectedMethodFilter == null) GovEmeraldLight else GovBorder
                            ),
                            modifier = Modifier.testTag("chip_filter_all_methods")
                        )
                    }

                    items(PaymentMethodType.values()) { method ->
                        val isSelected = (selectedMethodFilter == method)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedMethodFilter = if (isSelected) null else method
                            },
                            label = { Text(method.displayName, fontSize = 11.sp) },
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
                            modifier = Modifier.testTag("chip_filter_${method.name}")
                        )
                    }
                }
            }
        }

        // Transaction List Section
        if (filteredTransactions.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GovNavy),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, GovBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = "No Transactions",
                            tint = GovTextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No Payment Transactions Found",
                            color = GovTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Try adjusting your search query or filter chips",
                            color = GovTextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        } else {
            items(filteredTransactions, key = { it.transactionId }) { txn ->
                TransactionCard(
                    txn = txn,
                    onViewInvoice = { selectedTxnForInvoice = txn },
                    onDownloadInvoice = {
                        PdfInvoiceGenerator.generateAndShareInvoice(context, txn)
                    }
                )
            }
        }
    }

    // Modal Detailed Invoice / Tax Receipt Dialog
    selectedTxnForInvoice?.let { txn ->
        InvoiceReceiptDialog(
            txn = txn,
            onDismiss = { selectedTxnForInvoice = null },
            onDownloadPdf = {
                PdfInvoiceGenerator.generateAndShareInvoice(context, txn)
            }
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GovNavy,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Icon(imageVector = icon, contentDescription = label, tint = accentColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, color = GovTextMuted, fontSize = 10.sp)
            Text(text = value, color = GovTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TransactionCard(
    txn: PaymentTransaction,
    onViewInvoice: () -> Unit,
    onDownloadInvoice: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, GovBorder),
        modifier = Modifier.fillMaxWidth().testTag("card_txn_${txn.transactionId}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = GovGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = txn.paymentMethod.badgeLabel,
                            color = GovGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = txn.transactionId,
                        color = GovTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    color = StatusSuccess.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(StatusSuccess)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = txn.status,
                            color = StatusSuccess,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = txn.serviceName,
                        color = GovTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "App ID: ${txn.requestId} • Timestamp: ${txn.timestamp}",
                        color = GovTextMuted,
                        fontSize = 11.sp
                    )
                    txn.sadadBillNumber?.let {
                        Text(
                            text = "SADAD Biller 050 • Bill #: $it",
                            color = GovEmeraldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    txn.installmentBreakdown?.let {
                        Text(
                            text = "BNPL Plan: $it",
                            color = GovGoldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${txn.amountSar} SAR",
                        color = GovGoldBright,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "15% VAT Included",
                        color = GovTextMuted,
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = GovBorder)
            Spacer(modifier = Modifier.height(10.dp))

            // Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Auth: ${txn.authCode}",
                    color = GovTextMuted,
                    fontSize = 10.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onDownloadInvoice,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GovTextPrimary),
                        border = BorderStroke(1.dp, GovBorder),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_download_invoice_${txn.transactionId}")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "PDF", tint = GovTextMuted, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF Tax Invoice", fontSize = 11.sp)
                    }

                    Button(
                        onClick = onViewInvoice,
                        colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_view_receipt_${txn.transactionId}")
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = "View Receipt", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View Receipt", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvoiceReceiptDialog(
    txn: PaymentTransaction,
    onDismiss: () -> Unit,
    onDownloadPdf: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("dialog_invoice_receipt")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GovCardSurface),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, GovGold),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "ZATCA Verified",
                            tint = StatusSuccess,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Official ZATCA Tax Invoice", color = GovTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Kingdom of Saudi Arabia • E-Invoicing System", color = GovTextMuted, fontSize = 10.sp)
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GovTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // ZATCA QR Code Simulation Box
                Surface(
                    color = GovNavy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, GovBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // QR Code Graphic Box
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = "ZATCA QR Code",
                                    tint = Color.Black,
                                    modifier = Modifier.size(52.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text("ZATCA Compliant E-Invoice", color = GovGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("VAT Registration #: 300192837400003", color = GovTextMuted, fontSize = 10.sp)
                            Text("Merchant: Ministry Platform Clearance Services", color = GovTextMuted, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Itemized Breakdown
                val baseAmount = txn.amountSar / 1.15
                val vatAmount = txn.amountSar - baseAmount

                Column(modifier = Modifier.fillMaxWidth()) {
                    InvoiceLine("Service Name:", txn.serviceName)
                    InvoiceLine("Application ID:", txn.requestId)
                    InvoiceLine("Transaction Ref:", txn.transactionId)
                    InvoiceLine("Payment Method:", txn.paymentMethod.displayName)
                    InvoiceLine("SAMA Auth Code:", txn.authCode)
                    txn.sadadBillNumber?.let { InvoiceLine("SADAD Bill #:", "050 - $it") }
                    txn.installmentBreakdown?.let { InvoiceLine("BNPL Breakdown:", it) }
                    InvoiceLine("Timestamp:", txn.timestamp)

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = GovBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    InvoiceLine("Net Fee Amount (Excl. VAT):", String.format("%.2f SAR", baseAmount))
                    InvoiceLine("15% Saudi Standard VAT:", String.format("%.2f SAR", vatAmount))

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Amount Paid:", color = GovGoldBright, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${txn.amountSar} SAR", color = GovGoldBright, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GovTextPrimary),
                        border = BorderStroke(1.dp, GovBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Close")
                    }

                    Button(
                        onClick = {
                            onDownloadPdf()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = GovNavy, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Download PDF", color = GovNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun InvoiceLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = GovTextMuted, fontSize = 11.sp)
        Text(value, color = GovTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
