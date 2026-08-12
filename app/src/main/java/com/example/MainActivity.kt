package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BiometricAuthDialog
import com.example.ui.components.CustomerCareVisaDialog
import com.example.ui.components.GovHeaderBanner
import com.example.ui.components.IssueVisaNumberDialog
import com.example.ui.components.NewRequestDialog
import com.example.ui.components.PaymentGatewayDialog
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GovMilestoneViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GovMilestoneTheme {
                MainGovMilestoneScreen()
            }
        }
    }
}

@Composable
fun MainGovMilestoneScreen(
    viewModel: GovMilestoneViewModel = viewModel()
) {
    var selectedBottomTab by remember { mutableIntStateOf(0) } // 0 = Hub, 1 = Services Dashboard, 2 = Shopping, 3 = Milestones, 4 = Checklist, 5 = Payments, 6 = Rules
    var selectedShoppingVendor by remember { mutableStateOf("All Vendors / الكل") }
    var isBiometricUnlocked by remember { mutableStateOf(false) }
    var showBiometricAuthDialog by remember { mutableStateOf(false) }
    var pendingTabTarget by remember { mutableIntStateOf(1) }

    var showNewRequestDialog by remember { mutableStateOf(false) }
    var showCustomerCareVisaDialog by remember { mutableStateOf(false) }
    var showPaymentGatewayDialog by remember { mutableStateOf(false) }
    var issueVisaTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val navigateToTab: (Int) -> Unit = { target ->
        if (target != 0 && target != 2 && !isBiometricUnlocked) {
            pendingTabTarget = target
            showBiometricAuthDialog = true
        } else {
            selectedBottomTab = target
        }
    }

    val allRequests by viewModel.allRequests.collectAsStateWithLifecycle()
    val filteredRequests by viewModel.filteredRequests.collectAsStateWithLifecycle()
    val selectedRequest by viewModel.selectedRequest.collectAsStateWithLifecycle()
    val ruleGuides by viewModel.filteredRuleGuides.collectAsStateWithLifecycle()
    val paymentTransactions by viewModel.paymentTransactions.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedSystemFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val totalActiveCount = allRequests.size
    val totalActionRequiredCount = allRequests.flatMap { it.milestones }.count { it.status == com.example.data.model.MilestoneStatus.ACTION_REQUIRED }
    val totalChecklistProvided = selectedRequest?.requiredChecklist?.count { it.isProvided } ?: 0
    val totalChecklistSize = selectedRequest?.requiredChecklist?.size ?: 1
    val documentReadinessPercent = if (totalChecklistSize > 0) (totalChecklistProvided * 100) / totalChecklistSize else 0

    Scaffold(
        topBar = {
            if (selectedBottomTab in 1..5 && selectedBottomTab != 2) {
                GovHeaderBanner(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    selectedFilter = selectedFilter,
                    onFilterSelect = { viewModel.setSystemFilter(it) },
                    totalActive = totalActiveCount,
                    actionRequiredCount = totalActionRequiredCount,
                    documentReadinessPercent = documentReadinessPercent,
                    onOpenPaymentGateway = { showPaymentGatewayDialog = true }
                )
            }
        },

        bottomBar = {
            NavigationBar(
                containerColor = NavBackground,
                contentColor = GovTextPrimary,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(BorderStroke(1.dp, NavBorder))
                    .testTag("bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = (selectedBottomTab == 0),
                    onClick = { navigateToTab(0) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Hub") },
                    label = { Text("Hub / الرئيسية", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GovEmeraldLight,
                        selectedTextColor = GovEmeraldLight,
                        indicatorColor = GovCardVariant,
                        unselectedIconColor = GovTextMuted,
                        unselectedTextColor = GovTextMuted
                    ),
                    modifier = Modifier.testTag("tab_hub")
                )

                NavigationBarItem(
                    selected = (selectedBottomTab == 1),
                    onClick = { navigateToTab(1) },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Services") },
                    label = { Text("Services / خدمات", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GovEmeraldLight,
                        selectedTextColor = GovEmeraldLight,
                        indicatorColor = GovCardVariant,
                        unselectedIconColor = GovTextMuted,
                        unselectedTextColor = GovTextMuted
                    ),
                    modifier = Modifier.testTag("tab_services")
                )

                NavigationBarItem(
                    selected = (selectedBottomTab == 2),
                    onClick = { navigateToTab(2) },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Shopping") },
                    label = { Text("STAR365 Market", fontWeight = FontWeight.Bold, fontSize = 9.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GovEmeraldLight,
                        selectedTextColor = GovEmeraldLight,
                        indicatorColor = GovCardVariant,
                        unselectedIconColor = GovTextMuted,
                        unselectedTextColor = GovTextMuted
                    ),
                    modifier = Modifier.testTag("tab_shopping")
                )

                NavigationBarItem(
                    selected = (selectedBottomTab == 3),
                    onClick = { navigateToTab(3) },
                    icon = { Icon(Icons.Default.Timeline, contentDescription = "Milestones") },
                    label = { Text("Milestones / مراحلك", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GovEmeraldLight,
                        selectedTextColor = GovEmeraldLight,
                        indicatorColor = GovCardVariant,
                        unselectedIconColor = GovTextMuted,
                        unselectedTextColor = GovTextMuted
                    ),
                    modifier = Modifier.testTag("tab_milestones")
                )

                NavigationBarItem(
                    selected = (selectedBottomTab == 4),
                    onClick = { navigateToTab(4) },
                    icon = { Icon(Icons.Default.FactCheck, contentDescription = "Checklist") },
                    label = { Text("Checklist / قائمة", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GovEmeraldLight,
                        selectedTextColor = GovEmeraldLight,
                        indicatorColor = GovCardVariant,
                        unselectedIconColor = GovTextMuted,
                        unselectedTextColor = GovTextMuted
                    ),
                    modifier = Modifier.testTag("tab_checklist")
                )

                NavigationBarItem(
                    selected = (selectedBottomTab == 5),
                    onClick = { navigateToTab(5) },
                    icon = { Icon(Icons.Default.Payments, contentDescription = "Payments") },
                    label = { Text("Payments / دفع", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GovEmeraldLight,
                        selectedTextColor = GovEmeraldLight,
                        indicatorColor = GovCardVariant,
                        unselectedIconColor = GovTextMuted,
                        unselectedTextColor = GovTextMuted
                    ),
                    modifier = Modifier.testTag("tab_payments")
                )
            }
        },
        containerColor = GovNavy
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(GovNavy)
        ) {
            when (selectedBottomTab) {
                0 -> SuperAppHubScreen(
                    onEnterCorporateServices = { navigateToTab(1) },
                    onEnterStarMartShopping = {
                        selectedShoppingVendor = "All Vendors / الكل"
                        navigateToTab(2)
                    },
                    onEnterThampmileShopping = {
                        selectedShoppingVendor = "Thampmile / ثامبمايل"
                        navigateToTab(2)
                    }
                )
                1 -> ApplicationsDashboardScreen(
                    allRequests = allRequests,
                    onRequestSelect = { viewModel.selectRequest(it) },
                    onNavigateToMilestones = { selectedBottomTab = 3 },
                    onNavigateToChecklist = { selectedBottomTab = 4 },
                    onOpenCustomerCareVisaDialog = { showCustomerCareVisaDialog = true },
                    onOpenIssueVisaDialog = { reqId, beneficiary ->
                        issueVisaTarget = Pair(reqId, beneficiary)
                    },
                    onOpenPaymentGateway = { showPaymentGatewayDialog = true }
                )
                2 -> StarMartShoppingScreen(
                    onBackToHub = { selectedBottomTab = 0 },
                    initialVendor = selectedShoppingVendor
                )
                3 -> MilestoneTrackerScreen(
                    requests = filteredRequests,
                    selectedRequest = selectedRequest,
                    onRequestSelect = { viewModel.selectRequest(it) },
                    onStepStatusUpdate = { reqId, stepNo, status ->
                        viewModel.updateStepStatus(reqId, stepNo, status)
                    },
                    onNavigateToChecklist = { selectedBottomTab = 4 },
                    onOpenNewRequestDialog = { showNewRequestDialog = true },
                    onOpenCustomerCareVisaDialog = { showCustomerCareVisaDialog = true },
                    onOpenIssueVisaDialog = { reqId, beneficiary ->
                        issueVisaTarget = Pair(reqId, beneficiary)
                    },
                    onOpenPaymentGateway = { showPaymentGatewayDialog = true }
                )

                4 -> DocumentChecklistScreen(
                    request = selectedRequest,
                    allRequests = allRequests,
                    onRequestSelect = { viewModel.selectRequest(it) },
                    onToggleRequirement = { reqId, reqItemId ->
                        viewModel.toggleRequirement(reqId, reqItemId)
                    }
                )
                5 -> PaymentTransactionLogScreen(
                    transactions = paymentTransactions,
                    onOpenPaymentGateway = { showPaymentGatewayDialog = true }
                )
                6 -> MilestoneRulesGuideScreen(
                    ruleGuides = ruleGuides
                )
            }
        }
    }

    if (showNewRequestDialog) {
        NewRequestDialog(
            onDismiss = { showNewRequestDialog = false },
            onCreate = { serviceName, system, beneficiaryName, iqama, trackingNo ->
                viewModel.createNewTracking(serviceName, system, beneficiaryName, iqama, trackingNo)
            }
        )
    }

    if (showCustomerCareVisaDialog) {
        CustomerCareVisaDialog(
            onDismiss = { showCustomerCareVisaDialog = false },
            onSubmit = { beneficiary, iqama, duration, company, notes ->
                viewModel.createCustomerCareVisaRequest(
                    beneficiaryName = beneficiary,
                    iqamaOrBorderId = iqama,
                    durationMonths = duration,
                    companyName = company,
                    customerCareNotes = notes
                )
            }
        )
    }

    issueVisaTarget?.let { (reqId, beneficiary) ->
        IssueVisaNumberDialog(
            requestId = reqId,
            beneficiaryName = beneficiary,
            onDismiss = { issueVisaTarget = null },
            onIssue = { visaNo, trackingNo, repName ->
                viewModel.issueVisaAndTrackingNumber(
                    requestId = reqId,
                    issuedVisaNumber = visaNo,
                    issuedTrackingNumber = trackingNo,
                    representativeName = repName
                )
            }
        )
    }

    if (showBiometricAuthDialog) {
        BiometricAuthDialog(
            onAuthenticated = {
                isBiometricUnlocked = true
                selectedBottomTab = pendingTabTarget
                showBiometricAuthDialog = false
            },
            onCancel = {
                showBiometricAuthDialog = false
            }
        )
    }

    if (showPaymentGatewayDialog) {
        PaymentGatewayDialog(
            request = selectedRequest,
            allRequests = allRequests,
            onDismiss = { showPaymentGatewayDialog = false },
            onPaymentSuccess = { reqId, amount, method, last4, billerCode, billNumber, breakdown ->
                viewModel.processPayment(
                    requestId = reqId,
                    amountSar = amount,
                    paymentMethod = method,
                    cardLast4 = last4,
                    sadadBillerCode = billerCode,
                    sadadBillNumber = billNumber,
                    installmentBreakdown = breakdown
                )
            }
        )
    }
}


