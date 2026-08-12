package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerCareVisaDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        beneficiaryName: String,
        iqamaOrBorderId: String,
        durationMonths: String,
        companyName: String,
        notes: String
    ) -> Unit
) {
    var beneficiaryName by remember { mutableStateOf("Faisal Saleh Al-Malki") }
    var iqamaOrBorderId by remember { mutableStateOf("3092817490") }
    var selectedDuration by remember { mutableStateOf("1 Year & 3 Months (15 Months)") }
    var companyName by remember { mutableStateOf("Saudi Global Trading Co.") }
    var customerNotes by remember { mutableStateOf("Customer filed Work Permit Visa (15 Months). Dispatched notification to representative team.") }

    val durationOptions = listOf(
        "1 Year & 3 Months (15 Months)",
        "1 Year (12 Months)",
        "2 Years (24 Months)"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("dialog_customer_care_visa")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GovCardSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GovEmeraldLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = "Customer Care Visa Request",
                            tint = GovGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Customer Care Visa Filing",
                                color = GovTextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Work Permit & Representative Notification",
                                color = GovTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_customer_care_dialog")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GovTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Notification Badge Alert
                Surface(
                    color = GovGold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GovGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Representative Alert",
                            tint = GovGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Filing will trigger an instant notification to the representative team to issue the official visa & tracking number.",
                            color = GovTextPrimary,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Customer / Beneficiary Name
                OutlinedTextField(
                    value = beneficiaryName,
                    onValueChange = { beneficiaryName = it },
                    label = { Text("Customer / Worker Name", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_visa_beneficiary_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Iqama / Border / Passport
                OutlinedTextField(
                    value = iqamaOrBorderId,
                    onValueChange = { iqamaOrBorderId = it },
                    label = { Text("Iqama / Border / Passport ID", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_visa_iqama_id")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Company Name
                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("Company / Sponsor Entity", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_visa_company_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Duration Selector
                Text(
                    text = "Requested Work Permit Duration:",
                    color = GovTextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    durationOptions.forEach { option ->
                        val isSelected = (selectedDuration == option)
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedDuration = option },
                            label = { Text(option, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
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
                            modifier = Modifier.testTag("chip_duration_$option")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Customer Care Filing Notes
                OutlinedTextField(
                    value = customerNotes,
                    onValueChange = { customerNotes = it },
                    label = { Text("Customer Care Instructions", color = GovTextMuted) },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_visa_notes")
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = GovTextMuted)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            val finalBeneficiary = if (beneficiaryName.isBlank()) "Standard Applicant" else beneficiaryName
                            val finalIqama = if (iqamaOrBorderId.isBlank()) "3000000000" else iqamaOrBorderId
                            onSubmit(finalBeneficiary, finalIqama, selectedDuration, companyName, customerNotes)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_submit_customer_care_visa")
                    ) {
                        Text("Submit Filing & Notify Rep", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueVisaNumberDialog(
    requestId: String,
    beneficiaryName: String,
    onDismiss: () -> Unit,
    onIssue: (issuedVisaNumber: String, issuedTrackingNumber: String, representativeName: String) -> Unit
) {
    var visaNumber by remember { mutableStateOf("VISA-SA-2026-" + (100000..999999).random()) }
    var trackingNumber by remember { mutableStateOf("QIWA-WP-15M-" + (10000..99999).random()) }
    var representativeName by remember { mutableStateOf("Ahmad Al-Mansoor (Rep Officer)") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("dialog_issue_visa_number")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GovCardSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, GovGold),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ConfirmationNumber,
                            contentDescription = "Issue Visa",
                            tint = GovGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Issue Official Visa Number",
                                color = GovTextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Representative Action for $beneficiaryName",
                                color = GovTextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GovTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = GovCardVariant,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Filing Notification Verified",
                            color = GovEmeraldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Assigning the official government Visa Number will activate live tracking for the customer care and beneficiary.",
                            color = GovTextPrimary,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Visa Number Input
                OutlinedTextField(
                    value = visaNumber,
                    onValueChange = { visaNumber = it },
                    label = { Text("Government Visa Number", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovGold,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_issued_visa_number")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Tracking System Ref Number
                OutlinedTextField(
                    value = trackingNumber,
                    onValueChange = { trackingNumber = it },
                    label = { Text("Official Tracking System Ref #", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovGold,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_issued_tracking_number")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Representative Name
                OutlinedTextField(
                    value = representativeName,
                    onValueChange = { representativeName = it },
                    label = { Text("Assigned Representative Officer", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovGold,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_representative_officer_name")
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = GovTextMuted)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (visaNumber.isNotBlank() && trackingNumber.isNotBlank()) {
                                onIssue(visaNumber, trackingNumber, representativeName)
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_issue_visa_confirm")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AssignmentInd,
                            contentDescription = "Issue",
                            tint = GovNavy,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Issue Visa & Activate Tracking", color = GovNavy, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
