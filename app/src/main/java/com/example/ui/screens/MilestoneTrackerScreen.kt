package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GovernmentServiceRequest
import com.example.data.model.MilestoneStatus
import com.example.data.model.MilestoneStep
import com.example.ui.theme.*

@Composable
fun MilestoneTrackerScreen(
    requests: List<GovernmentServiceRequest>,
    selectedRequest: GovernmentServiceRequest?,
    onRequestSelect: (String) -> Unit,
    onStepStatusUpdate: (requestId: String, stepNumber: Int, newStatus: MilestoneStatus) -> Unit,
    onNavigateToChecklist: () -> Unit,
    onOpenNewRequestDialog: () -> Unit,
    onOpenCustomerCareVisaDialog: () -> Unit,
    onOpenIssueVisaDialog: (requestId: String, beneficiaryName: String) -> Unit,
    onOpenPaymentGateway: () -> Unit = {}
) {

    var expandedStepIndex by remember { mutableStateOf<Int?>(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("milestone_tracker_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Horizontal Carousel of Active Requests
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Tracking Requests",
                        color = GovTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = onOpenPaymentGateway,
                            modifier = Modifier
                                .background(GovNavy, RoundedCornerShape(10.dp))
                                .border(1.dp, GovGold, RoundedCornerShape(10.dp))
                                .testTag("btn_milestone_payment_gateway")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = "Payment Gateway",
                                tint = GovGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenCustomerCareVisaDialog,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GovGold),
                            border = BorderStroke(1.dp, GovGold),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("button_customer_care_visa_filing")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = "Visa Filing",
                                tint = GovGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Visa Filing", color = GovGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }


                        Button(
                            onClick = onOpenNewRequestDialog,
                            colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("button_add_new_tracking")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "New Request",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Tracking", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (requests.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = "No tracking requests found matching your filter or search.",
                            color = GovTextMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(requests) { req ->
                            val isSelected = (selectedRequest?.id == req.id)
                            RequestSelectorCard(
                                request = req,
                                isSelected = isSelected,
                                onClick = { onRequestSelect(req.id) }
                            )
                        }
                    }
                }
            }
        }

        // Selected Request Detailed Card
        selectedRequest?.let { req ->
            item {
                val completedSteps = req.milestones.count { it.status == MilestoneStatus.COMPLETED }
                val totalSteps = req.milestones.size
                val targetProgress = if (totalSteps > 0) completedSteps.toFloat() / totalSteps.toFloat() else (req.overallProgressPercent / 100f)
                val animatedProgress by animateFloatAsState(
                    targetValue = targetProgress,
                    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                    label = "milestone_progress_animation"
                )
                val animatedPercentage = (animatedProgress * 100).toInt()

                Card(
                    colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selected_request_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    color = GovEmerald.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = req.system.displayName + " • " + req.system.portalName,
                                        color = GovEmeraldLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = req.serviceName,
                                    color = GovTextPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tracking #: ${req.trackingNumber}",
                                    color = GovGoldBright,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(GovCardVariant)
                                    .border(2.dp, if (animatedPercentage == 100) StatusSuccess else GovEmeraldLight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$animatedPercentage%",
                                    color = GovTextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Representative Notification & Visa Status Card
                        if (req.customerCareFiled || req.representativeNotificationSent || req.visaNumber != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (req.visaNumber == null) GovGold.copy(alpha = 0.12f) else StatusSuccess.copy(alpha = 0.12f)
                                ),
                                border = BorderStroke(1.dp, if (req.visaNumber == null) GovGold else StatusSuccess),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("visa_rep_status_card")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (req.visaNumber == null) Icons.Default.NotificationsActive else Icons.Default.Verified,
                                                contentDescription = "Visa Status",
                                                tint = if (req.visaNumber == null) GovGold else StatusSuccess,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (req.visaNumber == null) "Representative Team Notification" else "Official Visa Issued",
                                                color = if (req.visaNumber == null) GovGold else StatusSuccess,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        req.visaDurationMonths?.let { duration ->
                                            Surface(
                                                color = GovNavy,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.5f))
                                            ) {
                                                Text(
                                                    text = duration,
                                                    color = GovEmeraldLight,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (req.visaNumber == null) {
                                        Text(
                                            text = "Customer Care filed Work Permit Visa request (${req.visaDurationMonths ?: "1 Year & 3 Months"}). Representative notification dispatched to verify establishment quota and issue official visa number.",
                                            color = GovTextPrimary,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = { onOpenIssueVisaDialog(req.id, req.beneficiaryName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth().testTag("button_issue_visa_action")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ConfirmationNumber,
                                                contentDescription = "Issue Visa Number",
                                                tint = GovNavy,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Issue Visa & Activate Tracking Number", color = GovNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text("Official Visa Number:", color = GovTextMuted, fontSize = 11.sp)
                                                Text(req.visaNumber ?: "", color = GovTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("Active Tracking Number:", color = GovTextMuted, fontSize = 11.sp)
                                                Text(req.trackingNumber, color = GovGoldBright, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Animated Step Completion Header Label
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Procedure Step Progress",
                                color = GovTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$completedSteps of $totalSteps steps ($animatedPercentage%)",
                                color = if (animatedPercentage == 100) StatusSuccess else GovEmeraldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Smooth Animated Progress Bar
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .testTag("animated_milestone_progress_bar"),
                            color = if (animatedPercentage == 100) StatusSuccess else GovEmeraldLight,
                            trackColor = GovCardVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Beneficiary: ${req.beneficiaryName}",
                                color = GovTextMuted,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "ID: ${req.iqamaOrBorderId}",
                                color = GovTextMuted,
                                fontSize = 12.sp
                            )
                        }

                        // Representative & Team Filing Guidance
                        req.representativeNotes?.let { repNote ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = GovCardVariant,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Representative Notes",
                                        tint = GovEmeraldLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = repNote,
                                        color = GovTextPrimary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val uriHandler = LocalUriHandler.current

                        // Action button to open official government portal
                        Button(
                            onClick = {
                                try {
                                    uriHandler.openUri(req.directPortalUrl)
                                } catch (_: Exception) {}
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("button_open_official_portal")
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = "Open Official Portal",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Open Official Portal (${req.system.portalName})",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Action button to check document prerequisites
                        OutlinedButton(
                            onClick = onNavigateToChecklist,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GovGoldBright),
                            border = BorderStroke(1.dp, GovGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("button_check_prerequisites")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FactCheck,
                                contentDescription = "Prerequisites Checklist",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Verify Prerequisites & Documents (${req.requiredChecklist.count { it.isProvided }}/${req.requiredChecklist.size} Ready)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Step-By-Step Milestones Timeline ("One By One Check")
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step-by-Step Milestone Checks",
                        color = GovTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${req.milestones.size} Steps Total",
                        color = GovTextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            items(req.milestones) { step ->
                MilestoneStepTimelineItem(
                    step = step,
                    isExpanded = (expandedStepIndex == step.stepNumber),
                    onToggleExpand = {
                        expandedStepIndex = if (expandedStepIndex == step.stepNumber) null else step.stepNumber
                    },
                    onMarkStatus = { newStatus ->
                        onStepStatusUpdate(req.id, step.stepNumber, newStatus)
                    }
                )
            }
        }
    }
}

@Composable
private fun RequestSelectorCard(
    request: GovernmentServiceRequest,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) GovCardVariant else GovCardSurface
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (isSelected) GovEmeraldLight else GovBorder
        ),
        modifier = Modifier
            .width(230.dp)
            .clickable { onClick() }
            .testTag("request_card_${request.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = request.system.portalName,
                    color = GovEmeraldLight,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${request.overallProgressPercent}%",
                    color = if (request.overallProgressPercent == 100) StatusSuccess else GovGoldBright,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = request.serviceName,
                color = GovTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = request.trackingNumber,
                color = GovTextMuted,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Milestone count status summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val actionNeeded = request.milestones.any { it.status == MilestoneStatus.ACTION_REQUIRED }
                if (actionNeeded) {
                    Text(
                        text = "⚠️ Action Needed",
                        color = StatusError,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    val activeStep = request.milestones.find { it.status == MilestoneStatus.IN_PROGRESS }
                    Text(
                        text = activeStep?.title ?: "Step ${request.milestones.count { it.status == MilestoneStatus.COMPLETED }}/${request.milestones.size}",
                        color = GovTextMuted,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun MilestoneStepTimelineItem(
    step: MilestoneStep,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onMarkStatus: (MilestoneStatus) -> Unit
) {
    val statusColor = when (step.status) {
        MilestoneStatus.COMPLETED -> StatusSuccess
        MilestoneStatus.IN_PROGRESS -> StatusInfo
        MilestoneStatus.ACTION_REQUIRED -> StatusError
        MilestoneStatus.PENDING -> StatusPending
    }

    val statusIcon = when (step.status) {
        MilestoneStatus.COMPLETED -> Icons.Default.CheckCircle
        MilestoneStatus.IN_PROGRESS -> Icons.Default.Sync
        MilestoneStatus.ACTION_REQUIRED -> Icons.Default.Warning
        MilestoneStatus.PENDING -> Icons.Default.HourglassEmpty
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (isExpanded) GovEmeraldLight.copy(alpha = 0.6f) else GovBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("milestone_step_${step.stepNumber}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Step Number Circle Badge
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.2f))
                        .border(1.5.dp, statusColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${step.stepNumber}",
                        color = statusColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = step.title,
                            color = GovTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Responsible: ${step.responsibleParty} (${step.systemName})",
                        color = GovTextMuted,
                        fontSize = 11.sp
                    )
                }

                // Status Badge
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = step.status.label,
                            tint = statusColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = step.status.label,
                            color = statusColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Toggle Details",
                    tint = GovTextMuted
                )
            }

            // Expanded Step Rule & Controls
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    HorizontalDivider(color = GovBorder, thickness = 1.dp)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = step.description,
                        color = GovTextPrimary,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (!step.rejectionReasonOrInstruction.isNullOrBlank()) {
                        Surface(
                            color = StatusError.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, StatusError)
                        ) {
                            Text(
                                text = "⚠️ " + step.rejectionReasonOrInstruction,
                                color = GovTextPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (step.officialRuleNote.isNotBlank()) {
                        Surface(
                            color = GovCardVariant,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, GovBorder)
                        ) {
                            Text(
                                text = "📜 Official System Rule: " + step.officialRuleNote,
                                color = GovGoldBright,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Est. Duration: ${step.estimatedDays}",
                            color = GovTextMuted,
                            fontSize = 11.sp
                        )
                        if (step.requiredDocuments.isNotEmpty()) {
                            Text(
                                text = "Docs: ${step.requiredDocuments.joinToString(", ")}",
                                color = GovEmeraldLight,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Simulate Step Milestone Action:",
                        color = GovTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Step Status Interactive Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { onMarkStatus(MilestoneStatus.COMPLETED) },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusSuccess),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_complete_step_${step.stepNumber}")
                        ) {
                            Text("Mark Done", fontSize = 11.sp, color = Color.White)
                        }

                        Button(
                            onClick = { onMarkStatus(MilestoneStatus.IN_PROGRESS) },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusInfo),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_inprogress_step_${step.stepNumber}")
                        ) {
                            Text("In Progress", fontSize = 11.sp, color = Color.White)
                        }

                        Button(
                            onClick = { onMarkStatus(MilestoneStatus.ACTION_REQUIRED) },
                            colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_actionreq_step_${step.stepNumber}")
                        ) {
                            Text("Flag Issue", fontSize = 11.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
