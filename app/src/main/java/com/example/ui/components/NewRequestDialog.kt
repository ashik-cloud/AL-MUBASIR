package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GovernmentSystem
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewRequestDialog(
    onDismiss: () -> Unit,
    onCreate: (serviceName: String, system: GovernmentSystem, beneficiaryName: String, iqama: String, trackingNo: String) -> Unit
) {
    var serviceName by remember { mutableStateOf("Worker Sponsorship Transfer") }
    var selectedSystem by remember { mutableStateOf(GovernmentSystem.LABOUR_MINISTRY) }
    var beneficiaryName by remember { mutableStateOf("") }
    var iqamaOrBorderId by remember { mutableStateOf("") }
    var trackingNumber by remember { mutableStateOf("") }

    var expandedSystemDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("dialog_new_tracking_request")
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GovCardSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AddCard,
                            contentDescription = "Add New Tracking",
                            tint = GovEmeraldLight,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "New Milestone Tracker",
                            color = GovTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GovTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Service Name Input
                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("Service / Application Name", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_service_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Government System Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedSystemDropdown,
                    onExpandedChange = { expandedSystemDropdown = !expandedSystemDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedSystem.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Government System Portal", color = GovTextMuted) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSystemDropdown) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GovEmeraldLight,
                            unfocusedBorderColor = GovBorder,
                            focusedTextColor = GovTextPrimary,
                            unfocusedTextColor = GovTextPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("dropdown_gov_system")
                    )

                    ExposedDropdownMenu(
                        expanded = expandedSystemDropdown,
                        onDismissRequest = { expandedSystemDropdown = false },
                        modifier = Modifier.background(GovCardVariant)
                    ) {
                        GovernmentSystem.values().forEach { sys ->
                            DropdownMenuItem(
                                text = { Text(sys.displayName, color = GovTextPrimary) },
                                onClick = {
                                    selectedSystem = sys
                                    expandedSystemDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Beneficiary Name
                OutlinedTextField(
                    value = beneficiaryName,
                    onValueChange = { beneficiaryName = it },
                    label = { Text("Beneficiary Full Name", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_beneficiary_name")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Iqama / Border ID
                OutlinedTextField(
                    value = iqamaOrBorderId,
                    onValueChange = { iqamaOrBorderId = it },
                    label = { Text("Iqama or Border Number", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_iqama_id")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Custom Tracking Number (Optional)
                OutlinedTextField(
                    value = trackingNumber,
                    onValueChange = { trackingNumber = it },
                    label = { Text("Tracking Ref # (Optional)", color = GovTextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GovEmeraldLight,
                        unfocusedBorderColor = GovBorder,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("input_tracking_number")
                )

                Spacer(modifier = Modifier.height(20.dp))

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
                            val finalIqama = if (iqamaOrBorderId.isBlank()) "2400000000" else iqamaOrBorderId
                            onCreate(serviceName, selectedSystem, finalBeneficiary, finalIqama, trackingNumber)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_create_tracking_submit")
                    ) {
                        Text("Create Milestone Timeline", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
