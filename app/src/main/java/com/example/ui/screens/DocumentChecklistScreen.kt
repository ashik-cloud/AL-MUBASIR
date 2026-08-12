package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Warning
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
import com.example.data.model.RequirementCheckItem
import com.example.ui.theme.*

@Composable
fun DocumentChecklistScreen(
    request: GovernmentServiceRequest?,
    allRequests: List<GovernmentServiceRequest>,
    onRequestSelect: (String) -> Unit,
    onToggleRequirement: (requestId: String, requirementId: String) -> Unit
) {
    if (request == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Please select a tracking request to view document prerequisites.", color = GovTextMuted)
        }
        return
    }

    val items = request.requiredChecklist
    val totalCount = items.size
    val providedCount = items.count { it.isProvided }
    val missingMandatoryCount = items.count { !it.isProvided && it.isMandatory }
    val readinessPercent = if (totalCount > 0) (providedCount * 100) / totalCount else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("document_checklist_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Readiness Score Audit Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (missingMandatoryCount > 0) StatusError else GovEmeraldLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("doc_audit_score_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FactCheck,
                                contentDescription = "Prerequisites Audit",
                                tint = GovEmeraldLight,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Prerequisite Document Audit",
                                color = GovTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = if (missingMandatoryCount > 0) StatusError.copy(alpha = 0.2f) else StatusSuccess.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "$readinessPercent% Ready",
                                color = if (missingMandatoryCount > 0) StatusError else StatusSuccess,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Request: ${request.serviceName} (${request.trackingNumber})",
                        color = GovGoldBright,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (missingMandatoryCount > 0) {
                        Surface(
                            color = StatusError.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, StatusError.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Missing Items Alert",
                                    tint = StatusError,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "$missingMandatoryCount mandatory prerequisite document(s) missing or pending attestation. Upload these items to avoid government rejection.",
                                    color = GovTextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        Surface(
                            color = StatusSuccess.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "All Prerequisites Met",
                                    tint = StatusSuccess,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "All mandatory prerequisite documents verified and ready for government system processing!",
                                    color = GovTextPrimary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Checklist Section Header
        item {
            Text(
                text = "Document & Prerequisite Items Checklist",
                color = GovTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Interactive Prerequisite Items
        items(items) { checkItem ->
            PrerequisiteCheckItemRow(
                item = checkItem,
                onToggle = {
                    onToggleRequirement(request.id, checkItem.id)
                }
            )
        }
    }
}

@Composable
private fun PrerequisiteCheckItemRow(
    item: RequirementCheckItem,
    onToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (item.isProvided) GovCardSurface else GovCardVariant
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (item.isProvided) StatusSuccess.copy(alpha = 0.5f) else StatusError.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("check_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isProvided,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = StatusSuccess,
                    uncheckedColor = StatusError,
                    checkmarkColor = Color.White
                ),
                modifier = Modifier.testTag("checkbox_${item.id}")
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.documentTitle,
                        color = GovTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (item.isMandatory) {
                        Surface(
                            color = StatusError.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "Mandatory",
                                color = StatusError,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Condition: ${item.ruleCondition}",
                    color = GovGoldBright,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Category: ${item.category} • Authority: ${item.issuingAuthority}",
                    color = GovTextMuted,
                    fontSize = 11.sp
                )
            }

            Surface(
                color = if (item.isProvided) StatusSuccess.copy(alpha = 0.15f) else StatusError.copy(alpha = 0.15f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (item.isProvided) "Verified" else "Missing",
                    color = if (item.isProvided) StatusSuccess else StatusError,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
