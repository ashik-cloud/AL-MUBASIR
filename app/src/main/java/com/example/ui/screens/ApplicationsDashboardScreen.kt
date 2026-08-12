package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.example.data.model.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsDashboardScreen(
    allRequests: List<GovernmentServiceRequest>,
    onRequestSelect: (String) -> Unit,
    onNavigateToMilestones: () -> Unit,
    onNavigateToChecklist: () -> Unit,
    onOpenCustomerCareVisaDialog: () -> Unit,
    onOpenIssueVisaDialog: (requestId: String, beneficiaryName: String) -> Unit,
    onOpenPaymentGateway: () -> Unit = {},
    modifier: Modifier = Modifier
) {

    var selectedFilterSystem by remember { mutableStateOf<GovernmentSystem?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = remember(allRequests, selectedFilterSystem, searchQuery) {
        allRequests.filter { req ->
            val matchesSystem = (selectedFilterSystem == null || req.system == selectedFilterSystem)
            val matchesQuery = searchQuery.isBlank() ||
                    req.serviceName.contains(searchQuery, ignoreCase = true) ||
                    req.beneficiaryName.contains(searchQuery, ignoreCase = true) ||
                    req.trackingNumber.contains(searchQuery, ignoreCase = true) ||
                    (req.visaNumber?.contains(searchQuery, ignoreCase = true) == true) ||
                    req.iqamaOrBorderId.contains(searchQuery, ignoreCase = true)
            matchesSystem && matchesQuery
        }
    }

    val totalActive = allRequests.size
    val totalIssuedVisas = allRequests.count { it.visaNumber != null }
    val totalDocumentsRequired = allRequests.sumOf { it.requiredChecklist.size }
    val totalDocumentsProvided = allRequests.sumOf { req -> req.requiredChecklist.count { it.isProvided } }
    val docReadinessPercent = if (totalDocumentsRequired > 0) (totalDocumentsProvided * 100) / totalDocumentsRequired else 0
    val totalActionRequired = allRequests.flatMap { it.milestones }.count { it.status == MilestoneStatus.ACTION_REQUIRED }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GovNavy)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dashboard Title & Quick Visa Filing Banner
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Applications Dashboard",
                            color = GovTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Live status, issued visa numbers & document compliance",
                            color = GovTextMuted,
                            fontSize = 12.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = onOpenPaymentGateway,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GovGold),
                            border = BorderStroke(1.dp, GovGold),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("dashboard_btn_payment_gateway")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = "Payment Gateway",
                                tint = GovGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Payment Gateway", color = GovGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onOpenCustomerCareVisaDialog,
                            colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("dashboard_btn_new_visa_filing")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Badge,
                                contentDescription = "New Visa Filing",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Visa Filing", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                }
            }
        }

        // Executive Summary Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Active Apps Metric
                MetricCard(
                    title = "Active Apps",
                    value = "$totalActive",
                    subtitle = "$totalActionRequired pending action",
                    icon = Icons.Default.Dashboard,
                    accentColor = GovEmeraldLight,
                    modifier = Modifier.weight(1f)
                )

                // Issued Visas Metric
                MetricCard(
                    title = "Issued Visas",
                    value = "$totalIssuedVisas",
                    subtitle = "${allRequests.count { it.visaDurationMonths != null }} visa requests",
                    icon = Icons.Default.ConfirmationNumber,
                    accentColor = GovGold,
                    modifier = Modifier.weight(1f)
                )

                // Document Readiness Metric
                MetricCard(
                    title = "Doc Compliance",
                    value = "$docReadinessPercent%",
                    subtitle = "$totalDocumentsProvided/$totalDocumentsRequired verified",
                    icon = Icons.Default.TaskAlt,
                    accentColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Search & Ministry Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by service, visa #, tracking #, or name...", color = GovTextMuted, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GovTextMuted) },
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
                        focusedContainerColor = GovCardSurface,
                        unfocusedContainerColor = GovCardSurface,
                        focusedTextColor = GovTextPrimary,
                        unfocusedTextColor = GovTextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("dashboard_search_input")
                )

                // Ministry filter tags
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        FilterChip(
                            selected = (selectedFilterSystem == null),
                            onClick = { selectedFilterSystem = null },
                            label = { Text("All Systems ($totalActive)", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GovEmerald,
                                selectedLabelColor = Color.White,
                                containerColor = GovCardSurface,
                                labelColor = GovTextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = (selectedFilterSystem == null),
                                borderColor = if (selectedFilterSystem == null) GovEmeraldLight else GovBorder
                            ),
                            modifier = Modifier.testTag("dashboard_filter_all")
                        )
                    }

                    items(GovernmentSystem.values()) { system ->
                        val isSelected = (selectedFilterSystem == system)
                        val count = allRequests.count { it.system == system }
                        if (count > 0) {
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilterSystem = if (isSelected) null else system },
                                label = { Text("${system.portalName} ($count)", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GovEmerald,
                                    selectedLabelColor = Color.White,
                                    containerColor = GovCardSurface,
                                    labelColor = GovTextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) GovEmeraldLight else GovBorder
                                ),
                                modifier = Modifier.testTag("dashboard_filter_${system.name}")
                            )
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Application Tracking Records (${filteredList.size})",
                    color = GovTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap card to view full details",
                    color = GovTextMuted,
                    fontSize = 11.sp
                )
            }
        }

        // Application Cards List
        if (filteredList.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GovCardSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No Applications",
                            tint = GovTextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No applications match your search criteria",
                            color = GovTextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(filteredList, key = { it.id }) { req ->
                DashboardApplicationCard(
                    req = req,
                    onSelect = {
                        onRequestSelect(req.id)
                        onNavigateToMilestones()
                    },
                    onManageChecklist = {
                        onRequestSelect(req.id)
                        onNavigateToChecklist()
                    },
                    onIssueVisa = {
                        onOpenIssueVisaDialog(req.id, req.beneficiaryName)
                    }
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GovBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = GovTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = GovTextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = GovTextMuted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun DashboardApplicationCard(
    req: GovernmentServiceRequest,
    onSelect: () -> Unit,
    onManageChecklist: () -> Unit,
    onIssueVisa: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var isExpanded by remember { mutableStateOf(false) }

    val currentStep = req.milestones.firstOrNull { it.status == MilestoneStatus.IN_PROGRESS }
        ?: req.milestones.firstOrNull { it.status == MilestoneStatus.ACTION_REQUIRED }
        ?: req.milestones.lastOrNull { it.status == MilestoneStatus.COMPLETED }
        ?: req.milestones.firstOrNull()

    val providedDocsCount = req.requiredChecklist.count { it.isProvided }
    val totalDocsCount = req.requiredChecklist.size
    val docReadiness = if (totalDocsCount > 0) (providedDocsCount * 100) / totalDocsCount else 0

    Card(
        colors = CardDefaults.cardColors(containerColor = GovCardSurface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (req.visaNumber != null) StatusSuccess.copy(alpha = 0.5f)
            else if (req.milestones.any { it.status == MilestoneStatus.ACTION_REQUIRED }) GovGold
            else GovBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("dashboard_card_${req.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Service Name & Ministry Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = GovNavy,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, GovEmeraldLight.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = req.system.portalName,
                            color = GovEmeraldLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = req.serviceName,
                        color = GovTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Progress Badge
                Surface(
                    color = when {
                        req.overallProgressPercent >= 100 -> StatusSuccess.copy(alpha = 0.2f)
                        req.overallProgressPercent >= 50 -> GovEmeraldLight.copy(alpha = 0.2f)
                        else -> GovGold.copy(alpha = 0.2f)
                    },
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "${req.overallProgressPercent}% Complete",
                        color = when {
                            req.overallProgressPercent >= 100 -> StatusSuccess
                            req.overallProgressPercent >= 50 -> GovEmeraldLight
                            else -> GovGold
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Beneficiary & Tracking / Visa Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Beneficiary:", color = GovTextMuted, fontSize = 11.sp)
                    Text(req.beneficiaryName, color = GovTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("ID: ${req.iqamaOrBorderId}", color = GovTextMuted, fontSize = 10.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Tracking Ref:", color = GovTextMuted, fontSize = 11.sp)
                    Text(req.trackingNumber, color = GovGoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Updated: ${req.lastUpdatedDate}", color = GovTextMuted, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Issued Visa Number Banner (if present) or Action Required Banner
            if (req.visaNumber != null) {
                Surface(
                    color = StatusSuccess.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, StatusSuccess.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Visa Issued",
                                tint = StatusSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("Official Visa Number Issued", color = StatusSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(req.visaNumber ?: "", color = GovTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        req.visaDurationMonths?.let { duration ->
                            Text(duration, color = GovEmeraldLight, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (req.customerCareFiled || req.representativeNotificationSent) {
                Surface(
                    color = GovGold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, GovGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Visa Pending",
                                tint = GovGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text("Visa Request Filed (${req.visaDurationMonths ?: "1 Year & 3 Months"})", color = GovGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Rep notification active. Click to assign visa #", color = GovTextMuted, fontSize = 10.sp)
                            }
                        }

                        Button(
                            onClick = onIssueVisa,
                            colors = ButtonDefaults.buttonColors(containerColor = GovGold),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.testTag("dashboard_btn_issue_visa_${req.id}")
                        ) {
                            Text("Issue Visa #", color = GovNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { req.overallProgressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = when {
                    req.overallProgressPercent >= 100 -> StatusSuccess
                    req.overallProgressPercent >= 50 -> GovEmeraldLight
                    else -> GovGold
                },
                trackColor = GovNavy
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Current Active Milestone & Document Compliance Summary Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                currentStep?.let { step ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when (step.status) {
                                        MilestoneStatus.COMPLETED -> StatusSuccess
                                        MilestoneStatus.IN_PROGRESS -> GovEmeraldLight
                                        MilestoneStatus.ACTION_REQUIRED -> GovGold
                                        MilestoneStatus.PENDING -> GovTextMuted
                                    }
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Step ${step.stepNumber}: ${step.title}",
                            color = GovTextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Document checklist pill
                Surface(
                    color = if (docReadiness >= 100) StatusSuccess.copy(alpha = 0.15f) else GovCardVariant,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (docReadiness >= 100) StatusSuccess.copy(alpha = 0.4f) else GovBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (docReadiness >= 100) Icons.Default.CheckCircle else Icons.Default.Folder,
                            contentDescription = "Docs",
                            tint = if (docReadiness >= 100) StatusSuccess else GovTextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$providedDocsCount/$totalDocsCount Docs",
                            color = if (docReadiness >= 100) StatusSuccess else GovTextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Expandable details (Government document requirements breakdown & action buttons)
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Divider(color = GovBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Government Document Requirements Checklist:",
                        color = GovEmeraldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    req.requiredChecklist.forEach { doc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (doc.isProvided) Icons.Default.TaskAlt else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (doc.isProvided) "Verified" else "Pending",
                                tint = if (doc.isProvided) StatusSuccess else GovGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = doc.documentTitle,
                                    color = GovTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Authority: ${doc.issuingAuthority}",
                                    color = GovTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Surface(
                                color = if (doc.isProvided) StatusSuccess.copy(alpha = 0.15f) else GovGold.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (doc.isProvided) "Verified" else "Required",
                                    color = if (doc.isProvided) StatusSuccess else GovGold,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSelect,
                            colors = ButtonDefaults.buttonColors(containerColor = GovEmerald),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("btn_view_milestones_${req.id}")
                        ) {
                            Icon(Icons.Default.Timeline, contentDescription = "Milestones", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Milestones", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onManageChecklist,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GovEmeraldLight),
                            border = BorderStroke(1.dp, GovEmeraldLight),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("btn_manage_docs_${req.id}")
                        ) {
                            Icon(Icons.Default.FactCheck, contentDescription = "Checklist", tint = GovEmeraldLight, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Documents", color = GovEmeraldLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = {
                                try {
                                    uriHandler.openUri(req.directPortalUrl)
                                } catch (_: Exception) {}
                            },
                            modifier = Modifier.testTag("btn_open_portal_${req.id}")
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = "Open Portal", tint = GovGold)
                        }
                    }
                }
            }
        }
    }
}
