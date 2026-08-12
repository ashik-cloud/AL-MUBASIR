package com.example.repository

import com.example.data.model.*
import com.example.data.network.ApiConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GovMilestoneRepository {

    val apiBaseUrl: String = ApiConfig.BASE_URL

    private val _requests = MutableStateFlow<List<GovernmentServiceRequest>>(getInitialRequests())
    val requests: StateFlow<List<GovernmentServiceRequest>> = _requests.asStateFlow()

    private val _ruleGuides = MutableStateFlow<List<MilestoneRuleGuide>>(getInitialRuleGuides())
    val ruleGuides: StateFlow<List<MilestoneRuleGuide>> = _ruleGuides.asStateFlow()

    private val _paymentTransactions = MutableStateFlow<List<PaymentTransaction>>(getInitialPaymentTransactions())
    val paymentTransactions: StateFlow<List<PaymentTransaction>> = _paymentTransactions.asStateFlow()

    fun processPayment(
        requestId: String,
        amountSar: Double,
        paymentMethod: PaymentMethodType,
        cardLast4: String? = null,
        sadadBillerCode: String? = null,
        sadadBillNumber: String? = null,
        installmentBreakdown: String? = null
    ): PaymentTransaction {
        val currentList = _requests.value.toMutableList()
        val requestIndex = currentList.indexOfFirst { it.id == requestId }
        val reqName = if (requestIndex != -1) currentList[requestIndex].serviceName else "Government Service Fee"

        val transaction = PaymentTransaction(
            transactionId = "TXN-PG-" + (100000..999999).random(),
            requestId = requestId,
            serviceName = reqName,
            amountSar = amountSar,
            paymentMethod = paymentMethod,
            timestamp = "Just now",
            sadadBillerCode = sadadBillerCode ?: "050",
            sadadBillNumber = sadadBillNumber ?: ("99" + (10000000..99999999).random()),
            cardLast4 = cardLast4,
            installmentBreakdown = installmentBreakdown,
            status = "PAID & CLEARED"
        )

        _paymentTransactions.value = listOf(transaction) + _paymentTransactions.value

        if (requestIndex != -1) {
            val req = currentList[requestIndex]
            val updatedSteps = req.milestones.map { step ->
                if (step.title.contains("Payment", ignoreCase = true) || step.title.contains("SADAD", ignoreCase = true) || step.status == MilestoneStatus.ACTION_REQUIRED) {
                    step.copy(
                        status = MilestoneStatus.COMPLETED,
                        description = step.description + " (Paid ${amountSar} SAR via ${paymentMethod.displayName}. Ref: ${transaction.transactionId})"
                    )
                } else step
            }
            val completedCount = updatedSteps.count { it.status == MilestoneStatus.COMPLETED }
            val totalCount = updatedSteps.size
            val progressPercent = if (totalCount > 0) (completedCount * 100) / totalCount else 0

            currentList[requestIndex] = req.copy(
                milestones = updatedSteps,
                overallProgressPercent = progressPercent,
                lastUpdatedDate = "Just now",
                representativeNotes = ((req.representativeNotes ?: "") + "\nPayment Cleared: ${amountSar} SAR settled via ${paymentMethod.displayName} (Txn: ${transaction.transactionId})").trim()
            )
            _requests.value = currentList
        }

        return transaction
    }

    private fun getInitialPaymentTransactions(): List<PaymentTransaction> {
        return listOf(
            PaymentTransaction(
                transactionId = "TXN-PG-88201",
                requestId = "REQ-015",
                serviceName = "Work Permit & Residence Visa Fee",
                amountSar = 650.00,
                paymentMethod = PaymentMethodType.MADA,
                timestamp = "2026-08-07 14:22",
                sadadBillerCode = "050",
                sadadBillNumber = "8819203912",
                cardLast4 = "4812",
                status = "PAID & CLEARED"
            ),
            PaymentTransaction(
                transactionId = "TXN-PG-77102",
                requestId = "REQ-001",
                serviceName = "Worker Sponsorship Transfer SADAD Fee",
                amountSar = 2000.00,
                paymentMethod = PaymentMethodType.TABBY,
                timestamp = "2026-08-06 11:10",
                installmentBreakdown = "4x 500.00 SAR (1st Paid)",
                status = "PAID & CLEARED"
            )
        )
    }


    fun toggleRequirement(requestId: String, requirementId: String) {
        val currentList = _requests.value.toMutableList()
        val requestIndex = currentList.indexOfFirst { it.id == requestId }
        if (requestIndex != -1) {
            val req = currentList[requestIndex]
            val updatedChecklist = req.requiredChecklist.map { item ->
                if (item.id == requirementId) {
                    item.copy(isProvided = !item.isProvided)
                } else item
            }
            currentList[requestIndex] = req.copy(requiredChecklist = updatedChecklist)
            _requests.value = currentList
        }
    }

    fun updateMilestoneStepStatus(requestId: String, stepNumber: Int, newStatus: MilestoneStatus) {
        val currentList = _requests.value.toMutableList()
        val requestIndex = currentList.indexOfFirst { it.id == requestId }
        if (requestIndex != -1) {
            val req = currentList[requestIndex]
            val updatedSteps = req.milestones.map { step ->
                if (step.stepNumber == stepNumber) {
                    step.copy(status = newStatus)
                } else step
            }
            val completedCount = updatedSteps.count { it.status == MilestoneStatus.COMPLETED }
            val totalCount = updatedSteps.size
            val progressPercent = if (totalCount > 0) (completedCount * 100) / totalCount else 0

            currentList[requestIndex] = req.copy(
                milestones = updatedSteps,
                overallProgressPercent = progressPercent
            )
            _requests.value = currentList
        }
    }

    fun createNewTrackingRequest(
        serviceName: String,
        system: GovernmentSystem,
        beneficiaryName: String,
        iqamaOrBorderId: String,
        trackingNumber: String
    ): GovernmentServiceRequest {
        val newId = "REQ-" + (System.currentTimeMillis() % 1000000)
        val defaultSteps = listOf(
            MilestoneStep(
                stepNumber = 1,
                title = "Application & Document Submission",
                responsibleParty = "Applicant / Sponsor",
                systemName = system.portalName,
                description = "Electronic submission of service request and uploaded mandatory documents.",
                status = MilestoneStatus.COMPLETED,
                estimatedDays = "1 Day",
                officialRuleNote = "Rule: All attached documents must be valid with clear digital scans."
            ),
            MilestoneStep(
                stepNumber = 2,
                title = "Ministry Review & Prerequisite Verification",
                responsibleParty = "Labour / Government Auditor",
                systemName = system.displayName,
                description = "Government verification of establishment compliance, fees, and eligibility criteria.",
                status = MilestoneStatus.IN_PROGRESS,
                estimatedDays = "2-3 Days",
                officialRuleNote = "Rule: Establishment must maintain Green or Platinum Nitaqat rating."
            ),
            MilestoneStep(
                stepNumber = 3,
                title = "Approval & Payment Authorization",
                responsibleParty = "SADAD / Central Bank Biller",
                systemName = "SADAD Payment Gateway",
                description = "Final government approval generated and official bill issued for payment.",
                status = MilestoneStatus.PENDING,
                estimatedDays = "1 Day",
                officialRuleNote = "Rule: SADAD bill must be settled within 14 calendar days."
            ),
            MilestoneStep(
                stepNumber = 4,
                title = "Electronic Record & Card Update",
                responsibleParty = system.displayName,
                systemName = system.portalName,
                description = "Digital record update in government central databases and active status broadcast.",
                status = MilestoneStatus.PENDING,
                estimatedDays = "Immediate",
                officialRuleNote = "Rule: New status reflects automatically across Absher and Qiwa platforms."
            )
        )

        val defaultChecklist = listOf(
            RequirementCheckItem("RC1", "National / Iqama ID Scan", "Identity", true, "Must be valid for at least 30 days", system.displayName),
            RequirementCheckItem("RC2", "Active Electronic Contract", "Employment", true, "Must be registered on Qiwa WPS", "Ministry of Labour"),
            RequirementCheckItem("RC3", "Establishment Authorization Seal", "Corporate", false, "Must match Ministry records", "Commercial Registry"),
            RequirementCheckItem("RC4", "Clean Traffic Violation Record", "Compliance", true, "No unpaid traffic fines recorded", "Traffic Police")
        )

        val newRequest = GovernmentServiceRequest(
            id = newId,
            trackingNumber = if (trackingNumber.isBlank()) "GOV-${(10000..99999).random()}" else trackingNumber,
            serviceName = serviceName,
            system = system,
            beneficiaryName = beneficiaryName,
            iqamaOrBorderId = iqamaOrBorderId,
            submissionDate = "2026-08-07",
            lastUpdatedDate = "Just now",
            overallProgressPercent = 25,
            milestones = defaultSteps,
            requiredChecklist = defaultChecklist
        )

        _requests.value = listOf(newRequest) + _requests.value
        return newRequest
    }

    fun createCustomerCareVisaRequest(
        beneficiaryName: String,
        iqamaOrBorderId: String,
        durationMonths: String = "1 Year & 3 Months (15 Months)",
        companyName: String = "Saudi Global Enterprises Ltd.",
        customerCareNotes: String = "Customer filed request via Customer Care portal. Awaiting representative review & visa issuance."
    ): GovernmentServiceRequest {
        val newId = "REQ-VISA-" + (1000..9999).random()
        val tempTrackingNo = "PENDING-REP-" + (10000..99999).random()

        val initialMilestones = listOf(
            MilestoneStep(
                stepNumber = 1,
                title = "Customer Care Filing & Work Permit Selection",
                responsibleParty = "Customer Care Agent / Filing System",
                systemName = "Customer Care Portal & Qiwa Gateway",
                description = "Customer Care filed 1 Year & 3 Months (15 Months) Work Permit Visa request for $companyName.",
                status = MilestoneStatus.COMPLETED,
                estimatedDays = "Instant",
                officialRuleNote = "Filing details validated. Duration requested: 1 Year & 3 Months (15 Months)."
            ),
            MilestoneStep(
                stepNumber = 2,
                title = "Representative Notification & Visa Number Issuance",
                responsibleParty = "Representative Team Officer",
                systemName = "GovMilestone Internal Rep Portal",
                description = "Representative team received instant system notification. Action required to issue tracking visa number.",
                status = MilestoneStatus.ACTION_REQUIRED,
                estimatedDays = "Awaiting Rep Action",
                officialRuleNote = "Rule: Representative team must verify establishment quota & assign official government Visa ID."
            ),
            MilestoneStep(
                stepNumber = 3,
                title = "Ministry of Human Resources (Qiwa) Approval",
                responsibleParty = "Ministry Auditor / Qiwa",
                systemName = "Qiwa Work Permit Engine",
                description = "Final approval of 15-month work permit allocation and SADAD Biller Code 050 payment generation.",
                status = MilestoneStatus.PENDING,
                estimatedDays = "1-2 Days",
                officialRuleNote = "Rule: SADAD Code 050 work permit levy fee must be settled by representative or sponsor."
            ),
            MilestoneStep(
                stepNumber = 4,
                title = "Passports Dept (Absher / Muqeem) Visa Issuance",
                responsibleParty = "General Directorate of Passports (Jawazat)",
                systemName = "Absher Business & Muqeem Gateway",
                description = "Official issuance of 1 Year & 3 Months residence & work permit visa entry token.",
                status = MilestoneStatus.PENDING,
                estimatedDays = "1 Day",
                officialRuleNote = "Rule: Electronic visa stamp linked directly to border/iqama number."
            )
        )

        val initialChecklist = listOf(
            RequirementCheckItem("RC-V1", "Valid Passport / Border ID Copy", "Identity", true, "Must be valid for minimum 18 months", "Jawazat Passports"),
            RequirementCheckItem("RC-V2", "Signed Employment Offer / Contract", "Employment", true, "E-stamped on Qiwa portal", "Ministry of Labour"),
            RequirementCheckItem("RC-V3", "Company Establishment Nitaqat Green Certificate", "Compliance", true, "High Green or Platinum rating verified", "Qiwa Portal"),
            RequirementCheckItem("RC-V4", "Representative Team Authorization Token", "Internal", false, "Pending representative issuance", "GovMilestone Rep Desk")
        )

        val newRequest = GovernmentServiceRequest(
            id = newId,
            trackingNumber = tempTrackingNo,
            serviceName = "Work Permit & Residence Visa Request (1 Year & 3 Months)",
            system = GovernmentSystem.LABOUR_MINISTRY,
            beneficiaryName = beneficiaryName,
            iqamaOrBorderId = iqamaOrBorderId,
            submissionDate = "2026-08-07",
            lastUpdatedDate = "Just now",
            overallProgressPercent = 25,
            milestones = initialMilestones,
            requiredChecklist = initialChecklist,
            directPortalUrl = "https://qiwa.sa",
            representativeNotes = customerCareNotes,
            visaNumber = null,
            visaDurationMonths = durationMonths,
            customerCareFiled = true,
            representativeNotificationSent = true
        )

        _requests.value = listOf(newRequest) + _requests.value
        return newRequest
    }

    fun issueVisaAndTrackingNumber(
        requestId: String,
        issuedVisaNumber: String,
        issuedTrackingNumber: String,
        representativeName: String = "Senior Representative Team"
    ) {
        val currentList = _requests.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == requestId }
        if (index != -1) {
            val req = currentList[index]
            val updatedSteps = req.milestones.map { step ->
                if (step.stepNumber == 2) {
                    step.copy(
                        title = "Representative Notification & Visa Number Issuance",
                        responsibleParty = representativeName,
                        status = MilestoneStatus.COMPLETED,
                        description = "Representative $representativeName reviewed notification and issued official Visa #$issuedVisaNumber."
                    )
                } else if (step.stepNumber == 3) {
                    step.copy(status = MilestoneStatus.IN_PROGRESS)
                } else step
            }

            val updatedChecklist = req.requiredChecklist.map { item ->
                if (item.id == "RC-V4") item.copy(isProvided = true) else item
            }

            currentList[index] = req.copy(
                trackingNumber = issuedTrackingNumber,
                visaNumber = issuedVisaNumber,
                overallProgressPercent = 50,
                milestones = updatedSteps,
                requiredChecklist = updatedChecklist,
                representativeNotes = "Representative Notification Action Completed: Representative $representativeName verified establishment records, approved filing, and issued Visa #$issuedVisaNumber (Tracking Ref: $issuedTrackingNumber). Live tracking active.",
                lastUpdatedDate = "Just now"
            )
            _requests.value = currentList
        }
    }

    private fun getInitialRequests(): List<GovernmentServiceRequest> {
        return listOf(
            GovernmentServiceRequest(
                id = "REQ-015",
                trackingNumber = "QIWA-WP-15M-88912",
                serviceName = "Work Permit & Residence Visa (1 Year & 3 Months)",
                system = GovernmentSystem.LABOUR_MINISTRY,
                beneficiaryName = "Tariq Mansoor Al-Harbi",
                iqamaOrBorderId = "3091827410",
                submissionDate = "2026-08-07",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 25,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Customer Care Request Filing",
                        responsibleParty = "Customer Care Operations",
                        systemName = "GovMilestone Care Hub",
                        description = "Customer Care filed 1 Year & 3 Months (15 Months) work permit visa request.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Instant",
                        officialRuleNote = "Requested duration: 1 Year & 3 Months (15 Months)."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Representative Notification & Visa Number Issuance",
                        responsibleParty = "Representative Desk",
                        systemName = "Qiwa & Ministry Rep System",
                        description = "Representative notification sent. Awaiting representative to review and issue official tracking visa number.",
                        status = MilestoneStatus.ACTION_REQUIRED,
                        estimatedDays = "Action Pending",
                        officialRuleNote = "Rule: Representative verifies establishment Nitaqat quota and issues official visa."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Ministry of Human Resources (Qiwa) Verification",
                        responsibleParty = "Qiwa Portal Audit",
                        systemName = "Qiwa Platform",
                        description = "Verification of establishment quota and SADAD Biller Code 050 payment generation.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "1-2 Days",
                        officialRuleNote = "Rule: SADAD payment settles 15-month work permit fee."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Absher & Jawazat Visa Number Activation",
                        responsibleParty = "General Directorate of Passports",
                        systemName = "Absher Business Gateway",
                        description = "Final electronic visa activation and entry permit issuance for 1 Year & 3 Months.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Passport / Iqama record linked electronically across Absher & Qiwa."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-V1", "Valid Passport / Border ID", "Identity", true, "Must be valid for at least 18 months", "Jawazat Passports"),
                    RequirementCheckItem("RC-V2", "Qiwa E-Contract Attestation", "Employment", true, "Registered digital labor contract", "Ministry of Labour"),
                    RequirementCheckItem("RC-V3", "High Green Nitaqat Certificate", "Compliance", true, "Active Green status on Qiwa", "Qiwa Portal"),
                    RequirementCheckItem("RC-V4", "Representative Team Approval", "Internal", false, "Pending representative token issuance", "Representative Desk")
                ),
                directPortalUrl = "https://qiwa.sa",
                representativeNotes = "Customer Care Filing Notification: Customer Care filed 1 Year & 3 Months Work Permit request. Notification sent to representative team. Click 'Issue Visa Number' below to issue the official visa & tracking ID.",
                visaNumber = null,
                visaDurationMonths = "1 Year & 3 Months (15 Months)",
                customerCareFiled = true,
                representativeNotificationSent = true
            ),
            GovernmentServiceRequest(
                id = "REQ-001",
                trackingNumber = "MHRSD-TRN-88492",
                serviceName = "Worker Sponsorship Transfer",
                system = GovernmentSystem.LABOUR_MINISTRY,
                beneficiaryName = "Mohammed Abdullah Al-Mansoor",
                iqamaOrBorderId = "2498103392",
                submissionDate = "2026-08-01",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 40,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Transfer Request Creation",
                        responsibleParty = "New Employer",
                        systemName = "Qiwa Portal",
                        description = "New employer initiates the worker transfer request and attaches proposed labor contract terms.",
                        status = MilestoneStatus.COMPLETED,
                        requiredDocuments = listOf("Commercial Registration", "Proposed Qiwa Contract Draft"),
                        estimatedDays = "Instant",
                        officialRuleNote = "Rule: New employer establishment must be active and compliant with Nitaqat rules."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Employee Contract Acceptance & E-Sign",
                        responsibleParty = "Employee",
                        systemName = "Qiwa Individual",
                        description = "Employee reviews the job title, wage breakdown, and signs the job offer on Qiwa platform.",
                        status = MilestoneStatus.COMPLETED,
                        requiredDocuments = listOf("Digitally Signed E-Contract"),
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Employee has 10 calendar days to accept or reject the electronic job offer."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Current Employer Notice & Release",
                        responsibleParty = "Current Employer",
                        systemName = "Qiwa Portal",
                        description = "Current employer receives electronic notice for transfer request approval or automatic transition upon notice period completion.",
                        status = MilestoneStatus.IN_PROGRESS,
                        requiredDocuments = listOf("Clearance Certificate / Notice Period Confirmation"),
                        estimatedDays = "7 Days (Notice Period)",
                        officialRuleNote = "Rule 77: Automatic transfer triggers without current sponsor consent if contract expired or WPS non-compliant."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Ministry Security & Qualification Audit",
                        responsibleParty = "Ministry Auditor",
                        systemName = "MHRSD Central Engine",
                        description = "Government validation of profession quota, health insurance status, and professional accreditation.",
                        status = MilestoneStatus.PENDING,
                        requiredDocuments = listOf("Attested Degree", "Medical Fitness Certificate"),
                        estimatedDays = "1-2 Days",
                        officialRuleNote = "Rule: Qualification certificate must be verified via Ministry portal for skilled engineering/medical roles."
                    ),
                    MilestoneStep(
                        stepNumber = 5,
                        title = "SADAD Fee Payment & Final Iqama Issuance",
                        responsibleParty = "New Sponsor / Absher",
                        systemName = "Absher Business & SADAD",
                        description = "Payment of government transfer fee (SR 2,000 / 4,000 / 6,000 based on transfer frequency) and new Iqama card issuance.",
                        status = MilestoneStatus.PENDING,
                        requiredDocuments = listOf("SADAD Receipt", "Old Iqama Surrender"),
                        estimatedDays = "Immediate upon payment",
                        officialRuleNote = "Rule: Transfer fees must be paid within 14 days of Ministry approval."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-101", "Valid Passport Scan", "Identity", true, "Passport must have at least 6 months remaining validity.", "Passport Office"),
                    RequirementCheckItem("RC-102", "Current Iqama Card", "Identity", true, "Must be valid or within allowable grace period.", "Civil Status"),
                    RequirementCheckItem("RC-103", "Signed Qiwa Electronic Contract", "Employment", true, "Contract must specify working hours, wage, and probation period.", "Ministry of Labour"),
                    RequirementCheckItem("RC-104", "Medical Fitness Examination", "Health", false, "Required for workers changing sponsor after 2+ years.", "Approved Medical Center"),
                    RequirementCheckItem("RC-105", "Traffic Violations Clearance", "Compliance", true, "No pending unpaid traffic fines under employee ID.", "Traffic Department (Muroor)")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-002",
                trackingNumber = "MHRSD-OCC-40118",
                serviceName = "Occupation / Profession Change",
                system = GovernmentSystem.LABOUR_MINISTRY,
                beneficiaryName = "Ahmed Tariq Al-Hassan",
                iqamaOrBorderId = "2311094821",
                submissionDate = "2026-08-03",
                lastUpdatedDate = "2026-08-06",
                overallProgressPercent = 25,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Occupation Change Request Drafted",
                        responsibleParty = "Sponsor HR",
                        systemName = "Qiwa Business",
                        description = "Employer submits request to change worker's registered job title from General Accountant to Financial Controller.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Target occupation must be open for non-Saudi national quotas under Saudization rules."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Qualification & Professional Accreditation Verification",
                        responsibleParty = "Professional Licensing Board",
                        systemName = "Saudi Organization for Chartered Accountants (SOCPA)",
                        description = "Verification of university degree attestation and professional council membership.",
                        status = MilestoneStatus.ACTION_REQUIRED,
                        estimatedDays = "3-5 Days",
                        officialRuleNote = "Rule: Accounting professions require active SOCPA membership certificate before Ministry signoff.",
                        rejectionReasonOrInstruction = "Missing Action: Professional Council membership renewal required. Upload active SOCPA registration card to proceed."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Ministry of Labour Qualification Audit",
                        responsibleParty = "Labour Ministry",
                        systemName = "MHRSD Automated Audit",
                        description = "System checks whether target profession requires additional regulatory permissions or fee tiers.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "1-2 Days",
                        officialRuleNote = "Rule: Occupation change fee is SR 1,000 payable via SADAD Biller 050."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Absher & Civil Registry Occupation Update",
                        responsibleParty = "General Directorate of Passports",
                        systemName = "Absher Platform",
                        description = "Electronic update of profession title on official digital database and digital Iqama card.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "Instant after payment",
                        officialRuleNote = "Rule: Digital Iqama in Tawakkalna/Absher updates automatically within 2 hours of payment."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-201", "Attested University Bachelor Degree", "Education", false, "Degree must be attested by Ministry of Foreign Affairs & Saudi Embassy.", "Ministry of Foreign Affairs"),
                    RequirementCheckItem("RC-202", "Professional Accreditation Card (SOCPA/SCE)", "Licensing", false, "Active membership card required for accounting and engineering titles.", "Saudi Professional Board"),
                    RequirementCheckItem("RC-203", "Employer Commercial Registration Active", "Corporate", true, "CR must be active and in Green Saudization zone.", "Ministry of Commerce"),
                    RequirementCheckItem("RC-204", "Valid Iqama Status", "Identity", true, "Iqama must be unexpired at time of request.", "Passports Directorate")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-003",
                trackingNumber = "MHRSD-WPR-99231",
                serviceName = "Work Permit & Iqama Renewal",
                system = GovernmentSystem.CIVIL_REGISTRY,
                beneficiaryName = "Rashid Al-Khatib",
                iqamaOrBorderId = "2209483011",
                submissionDate = "2026-08-05",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 75,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Health Insurance & Medical Clearance",
                        responsibleParty = "Cooperative Insurance Provider",
                        systemName = "CCHI Database",
                        description = "Automatic electronic check verifying active cooperative health insurance policy.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Immediate",
                        officialRuleNote = "Rule: Health insurance coverage must be valid for the full 12 months renewal duration."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Establishment Wage Protection (WPS) Compliance",
                        responsibleParty = "Labour Ministry WPS",
                        systemName = "Qiwa Wage Protection",
                        description = "System checks employer compliance score in paying monthly salaries through official bank channels.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Instant",
                        officialRuleNote = "Rule: Employer WPS compliance score must exceed 80% to issue work permits."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "SADAD Work Permit Fee & Human Resources Levy",
                        responsibleParty = "Employer HR",
                        systemName = "SADAD Banking Biller 050",
                        description = "Payment of Work Permit Levy (SR 9,600/year for expatriates) and Iqama Renewal Fee (SR 650).",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Same day",
                        officialRuleNote = "Rule: Work permit fees must be settled prior to Absher electronic card extension."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Absher Electronic Iqama Extension",
                        responsibleParty = "Absher System",
                        systemName = "Absher Business",
                        description = "Final electronic renewal of Iqama expiration date for 12 additional months.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Iqama extension confirmed; digital card updated on Tawakkalna portal."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-301", "CCHI Active Health Insurance", "Health", true, "Verified electronically in CCHI database.", "Health Insurance Council"),
                    RequirementCheckItem("RC-302", "SADAD Work Permit Fee Paid", "Financial", true, "Settled under SADAD Code 050.", "Ministry of Finance"),
                    RequirementCheckItem("RC-303", "No Unpaid Muroor Fines", "Compliance", true, "Verified via Absher fines gateway.", "Traffic Police")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-004",
                trackingNumber = "MHRSD-CNT-77301",
                serviceName = "Contract Authentication & E-Attestation",
                system = GovernmentSystem.WAGE_PROTECTION,
                beneficiaryName = "Kareem Youssef",
                iqamaOrBorderId = "2510928374",
                submissionDate = "2026-08-06",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 100,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Contract Drafting & Wage Breakdown",
                        responsibleParty = "Employer HR",
                        systemName = "Qiwa Contracts",
                        description = "Employer fills standard labor contract including basic salary, housing allowance, transport allowance, and annual leave days.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Wage structure must comply with Saudi Labor Law minimum allowances and working hour limits."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Employee Review & Digital Signature",
                        responsibleParty = "Employee",
                        systemName = "Qiwa Individual App",
                        description = "Employee accesses Qiwa account, inspects every contract clause, and verifies via Absher OTP.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Digital OTP verification on Qiwa constitutes legally binding e-signature under Saudi Law."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Wage Protection System (WPS) Linkage",
                        responsibleParty = "Ministry System Engine",
                        systemName = "MHRSD WPS Gateway",
                        description = "Automatic registration of bank salary account (IBAN) for monthly automated compliance auditing.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Instant",
                        officialRuleNote = "Rule: Salary transfers matching the registered contract IBAN are audited monthly."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-401", "Active Local Bank Account IBAN", "Banking", true, "IBAN registered under employee name in Saudi Bank.", "Saudi Central Bank (SAMA)"),
                    RequirementCheckItem("RC-402", "Absher OTP Verification", "Security", true, "Two-factor authentication completed successfully.", "Absher Security")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-005",
                trackingNumber = "MOC-CR-55019",
                serviceName = "Commercial Registration (CR) Issuance",
                system = GovernmentSystem.MINISTRY_OF_COMMERCE,
                beneficiaryName = "Sultan Fahad Al-Otaibi",
                iqamaOrBorderId = "1082948102",
                submissionDate = "2026-08-04",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 75,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Trade Name Reservation & Activity Selection",
                        responsibleParty = "Business Owner",
                        systemName = "Business.sa (MoC Portal)",
                        description = "Select ISIC activity code and reserve official commercial trade name or use personal identity title.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Instant",
                        officialRuleNote = "Rule: Selected business activity must comply with ISIC Rev4 classification standards."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Articles of Association (AoA) E-Attestation",
                        responsibleParty = "Founding Partners",
                        systemName = "Ministry of Commerce Digital Notary",
                        description = "Drafting and digital signoff of company founding contract and share capital distribution.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: E-signatures completed by all partners via Nafath digital authentication."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Chamber of Commerce Membership & SADAD Payment",
                        responsibleParty = "Commercial Registry Biller",
                        systemName = "SADAD Biller 013 (MoC)",
                        description = "Unified bill generated for 1-year Commercial Registration fee (SR 200/yr for main CR) + Chamber of Commerce fee.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Same Day",
                        officialRuleNote = "Rule: CR fee is SR 200/year for primary CR and SR 100/year for branch CR."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Digital CR Certificate & Tax ID Generation",
                        responsibleParty = "Ministry of Commerce Engine",
                        systemName = "MC Digital Vault",
                        description = "Instant electronic issuance of Commercial Registration certificate linked with ZATCA Tax ID.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "Instant after payment",
                        officialRuleNote = "Rule: CR certificate available immediately in PDF format with QR code verification."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-501", "National ID / Iqama Validation", "Identity", true, "Owner identity verified via Nafath portal.", "Civil Information"),
                    RequirementCheckItem("RC-502", "National Address Registration", "Location", true, "Registered commercial premise address in Saudi Post (SPL).", "Saudi Post SPL"),
                    RequirementCheckItem("RC-503", "Commercial Activity Approval (ISIC)", "Licensing", true, "Selected activities do not require special preliminary security clearance.", "Ministry of Commerce")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-006",
                trackingNumber = "MOC-TNR-33921",
                serviceName = "Trade Name Reservation & Mawthooq Verification",
                system = GovernmentSystem.MINISTRY_OF_COMMERCE,
                beneficiaryName = "Noura Al-Dosari",
                iqamaOrBorderId = "1098273641",
                submissionDate = "2026-08-06",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 33,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Trade Name Availability & Linguistic Audit",
                        responsibleParty = "MoC Name Registrar",
                        systemName = "Business.sa Portal",
                        description = "Automated phonetic and linguistic screening to ensure the trade name is non-conflicting and culturally appropriate.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Trade name must not infringe existing registered trademarks or contain misleading titles."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Mawthooq E-Commerce Platform Authentication",
                        responsibleParty = "E-Commerce Licensing Dept",
                        systemName = "MoC Mawthooq Engine",
                        description = "Verification of social media selling channels, official website URL, and dedicated business bank account.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "2 Days",
                        officialRuleNote = "Rule: Mawthooq license is mandatory for all individuals or entities conducting e-commerce sales in Saudi Arabia."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "60-Day Trade Name Lock Payment",
                        responsibleParty = "SADAD Gateway",
                        systemName = "MoC SADAD Code 013",
                        description = "Payment of trade name reservation fee (SR 100) to lock the name reserved status for 60 calendar days.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "Immediate",
                        officialRuleNote = "Rule: Name lock expires after 60 days if CR is not issued within the period."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-601", "Active Commercial Bank IBAN", "Banking", true, "Local Saudi bank account under applicant name.", "Saudi Central Bank"),
                    RequirementCheckItem("RC-602", "Domain & E-Store Technical URL", "E-Commerce", true, "Registered e-store domain or social commerce handle.", "Communications Commission")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-007",
                trackingNumber = "MHRSD-MAT-11094",
                serviceName = "Maternity Leave & Female Worker Protection",
                system = GovernmentSystem.LABOUR_MINISTRY,
                beneficiaryName = "Fatimah Al-Zahrani",
                iqamaOrBorderId = "1078291048",
                submissionDate = "2026-08-02",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 50,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Medical Pregnancy Attestation & Due Date Verification",
                        responsibleParty = "Approved Hospital / CCHI",
                        systemName = "Ministry of Health (Seha Portal)",
                        description = "Official medical report specifying expected date of delivery and fitness assessment for duty.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule Article 151: Female worker is entitled to 10 weeks fully paid maternity leave starting up to 4 weeks prior to expected delivery."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "10-Week Fully Paid Leave Employer Registration",
                        responsibleParty = "Employer HR Dept",
                        systemName = "Qiwa Portal & GOSI",
                        description = "Formal registration of 10-week maternity absence schedule in company payroll and Qiwa system.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule Article 152: Employer is strictly prohibited from terminating or issuing warning notice during maternity leave or illness arising from pregnancy."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "GOSI Sanad Maternity Benefit Direct Payout",
                        responsibleParty = "General Organization for Social Insurance",
                        systemName = "GOSI Maternity Gateway",
                        description = "GOSI reimburses 100% of basic salary + housing allowance directly into employee bank IBAN.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "3-5 Days",
                        officialRuleNote = "Rule: Employee must have at least 12 months active GOSI subscription prior to delivery date."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Post-Natal Daily Nursing Hour Allowance Setup",
                        responsibleParty = "Employer & Employee",
                        systemName = "MHRSD Labor Inspection",
                        description = "Configuration of 1-hour daily paid nursing break for 24 months post-delivery as mandated by Saudi Labor Law.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "Upon Return",
                        officialRuleNote = "Rule Article 154: Female employee is entitled to 1 hour additional break per day for nursing without salary deduction."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-701", "Seha Electronic Maternity Certificate", "Medical", true, "Official delivery estimation report from Ministry of Health.", "Seha Platform"),
                    RequirementCheckItem("RC-702", "GOSI 12-Month Active Record", "Insurance", true, "Continuous social insurance contribution record.", "GOSI"),
                    RequirementCheckItem("RC-703", "Employee Personal Bank IBAN", "Financial", true, "Direct deposit IBAN for maternity benefit payout.", "Saudi Central Bank")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-008",
                trackingNumber = "MHRSD-RED-99012",
                serviceName = "Red Zone Status Remediation & Service Unblocking",
                system = GovernmentSystem.LABOUR_MINISTRY,
                beneficiaryName = "Al-Najma Contracting Co.",
                iqamaOrBorderId = "1010884920",
                submissionDate = "2026-08-01",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 25,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Nitaqat Red Zone Deficit & Service Block Notice",
                        responsibleParty = "MHRSD Automated System",
                        systemName = "Qiwa Nitaqat Portal",
                        description = "Establishment flagged in Red Zone due to Saudization ratio dropping below minimum threshold. Work permit renewals and transfer services suspended.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Instant",
                        officialRuleNote = "Red Zone Alert: Employees in Red establishments can transfer sponsorship without employer consent after notice."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Urgent Saudi Citizen Recruitment & Qiwa Attestation",
                        responsibleParty = "Company HR & Jadarat",
                        systemName = "Jadarat Employment Platform",
                        description = "Recruiting and registering required Saudi national employees to raise Saudization quota to Green tier.",
                        status = MilestoneStatus.ACTION_REQUIRED,
                        estimatedDays = "5-7 Days",
                        officialRuleNote = "Rule: Saudi employee registered under GOSI must receive minimum salary of SR 4,000 to count as full unit in Nitaqat.",
                        rejectionReasonOrInstruction = "Action Required: 2 additional Saudi employees needed to enter Low Green status and unblock work permit renewals."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "WPS Payroll Clearance & Penalty Resolution",
                        responsibleParty = "Company Finance Dept",
                        systemName = "Qiwa Wage Protection",
                        description = "Submitting delayed salary proof and clearing WPS non-compliance warnings.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "2 Days",
                        officialRuleNote = "Rule: WPS compliance must exceed 80% for 2 consecutive months to lift commercial sanctions."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Nitaqat Status Upgrade to Green & Unblocking",
                        responsibleParty = "MHRSD Audit Engine",
                        systemName = "MHRSD Central Gateway",
                        description = "Automated status recalculation; lifting blocks on Absher, Qiwa, and municipal services.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "Instant upon quota fulfillment",
                        officialRuleNote = "Rule: Status updates every Thursday night in government databases."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-801", "GOSI Active Saudi Payroll File", "Labour", false, "Saudi hires must be registered under company GOSI code.", "GOSI"),
                    RequirementCheckItem("RC-802", "WPS Bank Payment File (Payroll File)", "Banking", false, "Monthly salary transfers submitted via SAMA WPS format.", "Saudi Central Bank"),
                    RequirementCheckItem("RC-803", "Valid Commercial Registration (CR)", "Corporate", true, "Active MoC registration certificate.", "Ministry of Commerce")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-009",
                trackingNumber = "SEC-PWR-44109",
                serviceName = "Commercial Electricity Meter & Grid Connection",
                system = GovernmentSystem.ELECTRICITY_COMPANY,
                beneficiaryName = "Al-Riyadh Retail Trading Est.",
                iqamaOrBorderId = "1029384711",
                submissionDate = "2026-08-03",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 50,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Premise Lease & Balady Municipal License Audit",
                        responsibleParty = "Establishment Owner",
                        systemName = "Balady & SEC Shared Engine",
                        description = "Verification of commercial building license, safety certificate, and premise lease agreement.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Commercial electricity meters will not be issued without active Balady Municipal Activity License."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Engineering Electrical Load & Transformer Assessment",
                        responsibleParty = "SEC Field Engineer",
                        systemName = "Alkahraba Technical Audit",
                        description = "On-site technical evaluation of power load capacity (kVA), breaker specs, and safety grounding.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "3 Days",
                        officialRuleNote = "Rule: Commercial installations over 100 kVA require dedicated transformer space within property boundary."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "SADAD Connection & Meter Installation Fee Payment",
                        responsibleParty = "Subscriber",
                        systemName = "SADAD Code 002 (SEC Alkahraba)",
                        description = "Payment of official electrical connection fee based on requested load capacity.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Payment must be settled within 30 days of technical approval bill generation."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Smart Meter Installation & Power Energization",
                        responsibleParty = "SEC Field Technician",
                        systemName = "SEC Smart Grid",
                        description = "Physical installation of digital smart meter, feeder cable connection, and live grid power activation.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "2-4 Days",
                        officialRuleNote = "Rule: Power supply activated immediately following successful meter test and digital sealing."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-901", "Balady Commercial License", "Municipal", true, "Active municipal license for commercial activity.", "Ministry of Municipalities"),
                    RequirementCheckItem("RC-902", "Certified Electrician Safety Clearance", "Safety", true, "Civil Defense safety approval for electrical panel.", "Civil Defense (Defaa Madani)"),
                    RequirementCheckItem("RC-903", "Property Deed / Attested E-Lease (Ejar)", "Real Estate", true, "Attested lease contract registered on Ejar platform.", "Ejar Network")
                )
            ),
            GovernmentServiceRequest(
                id = "REQ-010",
                trackingNumber = "MOC-FORM-10294",
                serviceName = "LLC Company Formation & Commercial Incorporation",
                system = GovernmentSystem.MINISTRY_OF_COMMERCE,
                beneficiaryName = "Apex Gulf Solutions LLC",
                iqamaOrBorderId = "1092837401",
                submissionDate = "2026-08-01",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 75,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Trade Name Reservation & Activity Selection",
                        responsibleParty = "Founding Partners / Representative",
                        systemName = "Business.sa Portal",
                        description = "Selection of commercial trade name and primary ISIC economic activity codes.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Instant",
                        officialRuleNote = "Rule: Up to 5 related activities permitted per main Commercial Registration."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Articles of Association (AoA) E-Notarization",
                        responsibleParty = "MoC Digital Notary",
                        systemName = "Business.sa & Nafath",
                        description = "Drafting and e-signing company founding contract with share capital distribution.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: All founding partners must authenticate via Nafath digital notary."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Commercial Bank Capital IBAN Account Setup",
                        responsibleParty = "Corporate Bank Officer",
                        systemName = "Saudi Central Bank (SAMA Gateway)",
                        description = "Opening corporate capital deposit account and registering IBAN under company name.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Minimum capital requirement varies depending on ISIC sector classification."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "ZATCA Tax & Zakat Account Setup",
                        responsibleParty = "Tax Agent / ZATCA Engine",
                        systemName = "ZATCA ERAD Portal",
                        description = "Automatic linkage of new CR to ZATCA database for Tax Identification Number (TIN) allocation.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Tax account generated automatically upon CR payment settlement."
                    ),
                    MilestoneStep(
                        stepNumber = 5,
                        title = "CR & Chamber Certificate Issuance",
                        responsibleParty = "Ministry of Commerce",
                        systemName = "MC Digital Vault",
                        description = "SADAD bill settlement (Code 013) and instant download of commercial registration certificate.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "Instant",
                        officialRuleNote = "Rule: CR certificate issued with embedded QR code for electronic verification."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-1001", "National Address Registration (SPL)", "Location", true, "Registered commercial location in Saudi Post SPL database.", "Saudi Post SPL"),
                    RequirementCheckItem("RC-1002", "E-Notarized Articles of Association", "Legal", true, "Authenticated AoA contract signed via Nafath.", "MoC Digital Notary"),
                    RequirementCheckItem("RC-1003", "Corporate Bank Capital IBAN", "Banking", true, "Registered corporate bank IBAN in Saudi Bank.", "Saudi Central Bank"),
                    RequirementCheckItem("RC-1004", "ZATCA Tax Registration (TIN)", "Tax", true, "Tax ID allocated in ZATCA ERAD portal.", "ZATCA")
                ),
                directPortalUrl = "https://business.sa",
                representativeNotes = "Representative Filing Portal: Authorized representatives or team members can access Business.sa using company delegation credentials to complete incorporation and download the official CR PDF."
            ),
            GovernmentServiceRequest(
                id = "REQ-011",
                trackingNumber = "MOC-TRF-90311",
                serviceName = "Commercial Entity Ownership & Share Transfer",
                system = GovernmentSystem.MINISTRY_OF_COMMERCE,
                beneficiaryName = "Al-Baraka Trading & Services Co.",
                iqamaOrBorderId = "1083746201",
                submissionDate = "2026-08-02",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 40,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Board Resolution & Share Purchase Agreement (SPA)",
                        responsibleParty = "Outcoming & Incoming Shareholders",
                        systemName = "Business.sa Portal",
                        description = "Drafting official partner resolution approving transfer of shares and revised equity shares.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1-2 Days",
                        officialRuleNote = "Rule: SPA contract must state equity valuation, partner national IDs, and transfer price."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "MoC E-Notary Share Transfer Approval",
                        responsibleParty = "Ministry Notary Audit",
                        systemName = "Business.sa E-Notary Engine",
                        description = "Digital attestation of share transfer and amendment of company founding contract.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "2 Days",
                        officialRuleNote = "Rule: E-signatures required from both outgoing and incoming partners via Nafath."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Amended CR & Articles of Association (AoA) Re-issuance",
                        responsibleParty = "Ministry of Commerce",
                        systemName = "Business.sa Portal",
                        description = "Payment of MoC contract amendment fee and re-issuance of updated Commercial Registration.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: SADAD payment (Code 013) settles CR amendment fee of SR 500."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Qiwa Establishment Account Ownership Handover",
                        responsibleParty = "Company HR Representative",
                        systemName = "Qiwa Portal",
                        description = "Updating primary establishment super-admin and labor manager on Qiwa workforce portal.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Super-admin delegation must be transferred to new majority shareholder or appointed manager."
                    ),
                    MilestoneStep(
                        stepNumber = 5,
                        title = "ZATCA Shareholder Tax & Zakat Liability Clearance",
                        responsibleParty = "ZATCA Tax Audit",
                        systemName = "ZATCA ERAD Portal",
                        description = "Updating shareholder tax register on ZATCA portal and clearing prior liabilities.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "2 Days",
                        officialRuleNote = "Rule: ZATCA tax clearance certificate required to finalize share transfer records."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-1101", "Share Purchase Agreement (SPA)", "Legal", true, "Attested SPA signed by all shareholders.", "MoC Digital Notary"),
                    RequirementCheckItem("RC-1102", "MoC E-Notary Authentication Seal", "Government", true, "Digital notary approval token on Business.sa.", "Ministry of Commerce"),
                    RequirementCheckItem("RC-1103", "Active Commercial Registration (CR)", "Corporate", true, "Valid CR certificate prior to share transfer.", "Ministry of Commerce"),
                    RequirementCheckItem("RC-1104", "ZATCA Tax Clearance Certificate", "Tax", false, "Tax clearance for prior financial periods.", "ZATCA")
                ),
                directPortalUrl = "https://business.sa",
                representativeNotes = "Representative Filing Portal: Team representatives can submit Board Resolutions and execute share transfers directly on Business.sa and Qiwa platforms."
            ),
            GovernmentServiceRequest(
                id = "REQ-012",
                trackingNumber = "ZATCA-VAT-77102",
                serviceName = "VAT Registration & Phase 2 E-Invoicing Integration",
                system = GovernmentSystem.ZATCA_TAX_ZAKAT,
                beneficiaryName = "Horizon Digital Commerce Co.",
                iqamaOrBorderId = "1048291047",
                submissionDate = "2026-08-04",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 50,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Mandatory VAT Threshold Audit & Turnover Proof",
                        responsibleParty = "Company Financial Officer",
                        systemName = "ZATCA ERAD Portal",
                        description = "Validation of 12-month taxable revenue exceeding mandatory threshold of SR 375,000.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: VAT registration is mandatory if annual taxable sales exceed SR 375,000 (voluntary at SR 187,500)."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "ZATCA VAT Certificate & Tax ID (TIN) Generation",
                        responsibleParty = "ZATCA Revenue Dept",
                        systemName = "ZATCA ERAD Portal",
                        description = "Issuance of 15-digit VAT Account Number and official digital VAT Registration Certificate.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Instant",
                        officialRuleNote = "Rule: VAT Certificate must be prominently displayed at business premises and online e-commerce checkout."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Fatoora Phase 2 E-Invoicing API Integration",
                        responsibleParty = "IT & E-Invoicing Provider",
                        systemName = "ZATCA Fatoora Portal",
                        description = "Generating Cryptographic Stamp Identifiers (CSID) and linking POS/ERP systems with ZATCA real-time clearance gateway.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "3-5 Days",
                        officialRuleNote = "Rule: Phase 2 requires XML electronic invoices with UUID, cryptographic stamp, and ZATCA QR code."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Quarterly VAT Return Filing & SADAD Settlement",
                        responsibleParty = "Representative / Tax Agent",
                        systemName = "ZATCA SADAD Gateway (Code 020)",
                        description = "Submitting quarterly Output VAT collected minus Input VAT paid, and settling balance via SADAD Code 020.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "Quarterly",
                        officialRuleNote = "Rule: VAT returns must be filed within 30 days following the end of each tax period."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-1201", "Audited 12-Month Sales Revenue File", "Financial", true, "Bank statements or audited financial proof of SR 375k+ sales.", "Company Auditor"),
                    RequirementCheckItem("RC-1202", "ZATCA Tax ID Number (15-Digit TIN)", "Tax", true, "Active 15-digit Tax Identification Number.", "ZATCA"),
                    RequirementCheckItem("RC-1203", "Fatoora Phase 2 CSID Security Token", "E-Invoicing", false, "Cryptographic Stamp ID onboarded on ZATCA Fatoora portal.", "ZATCA Fatoora")
                ),
                directPortalUrl = "https://zatca.gov.sa",
                representativeNotes = "Representative Tax Portal: Filing representatives can log into ZATCA ERAD Portal to submit quarterly VAT declarations, generate SADAD Code 020 payment bills, and manage Fatoora e-invoicing tokens."
            ),
            GovernmentServiceRequest(
                id = "REQ-013",
                trackingNumber = "ZATCA-ZKT-44820",
                serviceName = "Annual Zakat Declaration & Regulatory Clearance Certificate",
                system = GovernmentSystem.ZATCA_TAX_ZAKAT,
                beneficiaryName = "Al-Majd Industrial Contracting Est.",
                iqamaOrBorderId = "1029384192",
                submissionDate = "2026-08-03",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 75,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Audited Financial Statements & Balance Sheet Upload",
                        responsibleParty = "Chartered Accountant (SOCPA)",
                        systemName = "ZATCA ERAD Portal",
                        description = "Submitting certified annual audit report, income statement, and balance sheet breakdown.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "2 Days",
                        officialRuleNote = "Rule: Financial statements must be audited by a licensed SOCPA chartered accountant in Saudi Arabia."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Zakat Base Calculation (2.5% Rate)",
                        responsibleParty = "ZATCA Assessment Engine",
                        systemName = "ZATCA Calculation Gateway",
                        description = "Calculation of Zakat base: [Paid-up Capital + Retained Earnings + Reserves - Fixed Assets - Long-term Investments] × 2.5%.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Zakat rate is 2.5% based on Gregorian calendar year (or 2.577% Hijri)."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "SADAD Zakat Bill Settlement (Biller Code 020)",
                        responsibleParty = "Company Finance Dept",
                        systemName = "SADAD Code 020 (ZATCA)",
                        description = "Payment of computed annual Zakat assessment via online banking SADAD gateway.",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "1 Day",
                        officialRuleNote = "Rule: Assessment must be settled within 120 days of the company's financial year-end."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Final Zakat Clearance Certificate Issuance",
                        responsibleParty = "ZATCA Authority",
                        systemName = "ZATCA ERAD Vault",
                        description = "Download of official Zakat Clearance Certificate required for government contract tenders, municipal renewals, and bank loans.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "Instant after payment",
                        officialRuleNote = "Rule: Zakat Certificate is mandatory to bid on government tenders and renew Commercial Registrations."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-1301", "SOCPA Certified Annual Audit Report", "Audit", true, "Audited balance sheet signed by registered Saudi accountant.", "SOCPA Accountant"),
                    RequirementCheckItem("RC-1302", "ZATCA ERAD Declaration Form", "Tax", true, "Completed Zakat return filed on ZATCA portal.", "ZATCA"),
                    RequirementCheckItem("RC-1303", "SADAD Payment Confirmation Receipt", "Banking", true, "SADAD bill settlement receipt under Code 020.", "Saudi Central Bank")
                ),
                directPortalUrl = "https://zatca.gov.sa",
                representativeNotes = "Representative Portal Link: Representatives can complete annual Zakat filings and instantly retrieve the Zakat Clearance Certificate on ZATCA ERAD Portal."
            ),
            GovernmentServiceRequest(
                id = "REQ-014",
                trackingNumber = "ZATCA-TAX-11904",
                serviceName = "Foreign Shareholder Corporate Income Tax & WHT Filing",
                system = GovernmentSystem.ZATCA_TAX_ZAKAT,
                beneficiaryName = "Saudi-European Logistics Joint Venture",
                iqamaOrBorderId = "1098273104",
                submissionDate = "2026-08-05",
                lastUpdatedDate = "2026-08-07",
                overallProgressPercent = 50,
                milestones = listOf(
                    MilestoneStep(
                        stepNumber = 1,
                        title = "Foreign Shareholding Ratio & Income Tax Assessment",
                        responsibleParty = "Tax Consultant",
                        systemName = "ZATCA Corporate Portal",
                        description = "Determination of taxable profit portion attributable to non-Saudi/non-GCC foreign shareholder equity (20% Income Tax rate).",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "2 Days",
                        officialRuleNote = "Rule: Foreign equity share of net profit is subject to 20% Corporate Income Tax (oil/gas sectors have special rates)."
                    ),
                    MilestoneStep(
                        stepNumber = 2,
                        title = "Quarterly Advance Tax Payment Installments",
                        responsibleParty = "Finance Dept",
                        systemName = "ZATCA SADAD Code 020",
                        description = "Filing and payment of 3 advance tax installments (25% each) due on 6th, 9th, and 12th months of tax year.",
                        status = MilestoneStatus.COMPLETED,
                        estimatedDays = "Quarterly",
                        officialRuleNote = "Rule: Advance tax required if tax liability in preceding year exceeded SR 500,000."
                    ),
                    MilestoneStep(
                        stepNumber = 3,
                        title = "Withholding Tax (WHT) Monthly Return Filing",
                        responsibleParty = "Representative / Finance Team",
                        systemName = "ZATCA WHT Gateway",
                        description = "Declaring and remitting tax withheld on foreign cross-border payments (5% dividends, 15% royalties/management fees, 5% technical services).",
                        status = MilestoneStatus.IN_PROGRESS,
                        estimatedDays = "Monthly",
                        officialRuleNote = "Rule: WHT returns must be filed within 10 days following the end of the month in which payment was made."
                    ),
                    MilestoneStep(
                        stepNumber = 4,
                        title = "Annual Corporate Tax Clearance Certificate",
                        responsibleParty = "ZATCA Central Audit",
                        systemName = "ZATCA ERAD Vault",
                        description = "Issuance of final Corporate Tax Certificate following year-end tax audit and full payment clearance.",
                        status = MilestoneStatus.PENDING,
                        estimatedDays = "3 Days",
                        officialRuleNote = "Rule: Tax clearance certificate is required for profit repatriation and MISA license renewals."
                    )
                ),
                requiredChecklist = listOf(
                    RequirementCheckItem("RC-1401", "MISA Foreign Investment License", "Licensing", true, "Active Ministry of Investment (MISA) license.", "Ministry of Investment"),
                    RequirementCheckItem("RC-1402", "Audited Profit & Loss Financial Statement", "Accounting", true, "Audited P&L specifying foreign vs local equity ratio.", "SOCPA Accountant"),
                    RequirementCheckItem("RC-1403", "Monthly Withholding Tax (WHT) Schedule", "Tax", true, "Schedule of non-resident payments made during the tax period.", "ZATCA")
                ),
                directPortalUrl = "https://zatca.gov.sa",
                representativeNotes = "Representative Tax Portal: Representatives log in via ZATCA ERAD to file monthly WHT returns by the 10th of every month and issue Corporate Tax Clearance Certificates."
            )
        )
    }

    private fun getInitialRuleGuides(): List<MilestoneRuleGuide> {
        return listOf(
            MilestoneRuleGuide(
                id = "RG-001",
                serviceType = "Worker Sponsorship Transfer",
                title = "Worker Sponsorship Transfer Rules & Milestones",
                summary = "Detailed official regulation breakdown for transferring employee sponsorship through the Qiwa and Absher portals.",
                stepByStepOverview = listOf(
                    "Step 1: New employer creates transfer request on Qiwa with job offer contract.",
                    "Step 2: Employee receives SMS notification and accepts job offer within 10 days on Qiwa Individual.",
                    "Step 3: Notice period countdown begins (if applicable) or immediate release if contract ended.",
                    "Step 4: Ministry performs automated Saudization and Nitaqat quota check.",
                    "Step 5: New employer pays SADAD transfer fee (SR 2,000 for 1st transfer, SR 4,000 for 2nd, SR 6,000 for 3rd+) and issues updated Iqama."
                ),
                keyRules = listOf(
                    "Rule 1: Transfer without current sponsor approval is allowed if employee hasn't received salary for 3 consecutive months.",
                    "Rule 2: Transfer without sponsor approval is allowed if current employer failed to issue/renew Iqama within 90 days of arrival.",
                    "Rule 3: Employee must have a valid passport with at least 6 months validity.",
                    "Rule 4: New establishment must be in Green or Platinum Nitaqat category."
                ),
                feesAndSADAD = "SADAD Biller Code: 050 (Ministry of Human Resources). First Transfer: SR 2,000 | Second Transfer: SR 4,000 | Third Transfer: SR 6,000.",
                faq = listOf(
                    "How long does the employee have to accept the transfer offer on Qiwa?" to "The employee has exactly 10 calendar days. If not accepted within 10 days, the request expires automatically.",
                    "When is the current sponsor's permission NOT required?" to "If the contract has expired, if wages were delayed for 90+ days, if the establishment is in Red zone, or if no work permit was issued upon arrival."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-002",
                serviceType = "Occupation Change",
                title = "Occupation & Profession Change Rules",
                summary = "Official guidelines for amending an employee's official job title on Iqama and Ministry records.",
                stepByStepOverview = listOf(
                    "Step 1: Employer selects target occupation on Qiwa Business portal.",
                    "Step 2: Professional body verification (e.g., SOCPA for accounting, SCE for engineering, SCHS for medical staff).",
                    "Step 3: Attestation of higher education certificates by Ministry of Foreign Affairs.",
                    "Step 4: Payment of SR 1,000 occupation change fee via SADAD Biller 050.",
                    "Step 5: Final electronic update on Absher and digital Iqama card."
                ),
                keyRules = listOf(
                    "Rule 1: Target profession must not be restricted under Saudi Only (100% Saudization) reserved job list.",
                    "Rule 2: Educational specialization must directly match or relate to the target technical profession.",
                    "Rule 3: Professional registration card must be valid at time of request submission."
                ),
                feesAndSADAD = "SADAD Biller Code: 050 | Standard Fee: SR 1,000 per request.",
                faq = listOf(
                    "Can a worker change profession if their Iqama is expired?" to "No, Iqama must be valid and active during the occupation change application process.",
                    "Which professions require mandatory council membership?" to "Engineering (Saudi Council of Engineers), Healthcare (Saudi Commission for Health Specialties), and Accounting/Finance (SOCPA)."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-003",
                serviceType = "Work Permit & Iqama Renewal",
                title = "Work Permit & Iqama Renewal Compliance Rules",
                summary = "Requirements and milestone steps for renewing annual work permits and expatriate residency cards.",
                stepByStepOverview = listOf(
                    "Step 1: CCHI electronic check for valid health insurance coverage.",
                    "Step 2: MHRSD Wage Protection System (WPS) compliance audit.",
                    "Step 3: Work permit fee calculation and SADAD payment (Biller 050).",
                    "Step 4: Iqama renewal fee payment (SR 650) via bank SADAD Passports service.",
                    "Step 5: Electronic renewal completion on Absher Business."
                ),
                keyRules = listOf(
                    "Rule 1: Work permit renewal can be issued for 3, 6, 9, or 12 months.",
                    "Rule 2: Expatriate levy is SR 800/month (SR 9,600/year) if non-Saudi workers exceed Saudi worker count.",
                    "Rule 3: All traffic fines under worker ID or establishment must be cleared prior to renewal."
                ),
                feesAndSADAD = "Work Permit Levy: SR 8,000 - SR 9,600/year | Iqama Renewal Fee: SR 650/year | Dependent Fee: SR 400/month per dependent.",
                faq = listOf(
                    "Can work permits be renewed for quarterly periods?" to "Yes! Saudi government allows work permit and Iqama renewals for 3, 6, 9, or 12 months flexibility.",
                    "What happens if Iqama is not renewed before expiry date?" to "A fine of SR 500 is applied for first late offense, SR 1,000 for second offense, and SR 1,000 + deportation warning for third offense."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-004",
                serviceType = "Commercial Registration (MoC)",
                title = "Ministry of Commerce (MoC) Business Issuance Rules",
                summary = "Complete step-by-step regulatory workflow for issuing main and branch Commercial Registrations (CR), trade names, and Articles of Association on Business.sa.",
                stepByStepOverview = listOf(
                    "Step 1: Reserve official trade name or opt for personal full name title on Business.sa.",
                    "Step 2: Select economic ISIC activity codes (maximum 5 related activities per main CR).",
                    "Step 3: Attest electronic Articles of Association (AoA) for LLC or Partnership entities via Nafath digital notary.",
                    "Step 4: Pay unified SADAD bill (Code 013) combining MoC registry fee and Chamber of Commerce subscription.",
                    "Step 5: Instant PDF download of digital Commercial Registration with QR code and ZATCA tax number."
                ),
                keyRules = listOf(
                    "Rule 1: Main CR fee is SR 200/year; Branch CR fee is SR 100/year.",
                    "Rule 2: Chamber of Commerce annual membership is mandatory and calculated based on entity capital class.",
                    "Rule 3: Trade name lock expires after 60 days if CR is not paid and finalized.",
                    "Rule 4: E-commerce activities require Mawthooq platform license and dedicated commercial IBAN."
                ),
                feesAndSADAD = "SADAD Biller Code: 013 (Ministry of Commerce) | Main CR: SR 200/yr | Branch CR: SR 100/yr | Trade Name Lock: SR 100.",
                faq = listOf(
                    "How fast is a Commercial Registration issued?" to "Instant! Once SADAD payment is received on Business.sa, the CR certificate is generated in seconds.",
                    "What is required for e-commerce stores?" to "All online stores operating in Saudi Arabia must hold an active CR with e-commerce ISIC code and be verified on Mawthooq platform."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-005",
                serviceType = "Maternity & Female Labor Rights",
                title = "Maternity Leave & Female Worker Protection Rules (Article 151)",
                summary = "Official Saudi Labor Law regulations protecting pregnant workers, maternity leave payments, GOSI Sanad benefits, and post-natal nursing rights.",
                stepByStepOverview = listOf(
                    "Step 1: Female employee provides official pregnancy medical certificate from Seha / authorized hospital.",
                    "Step 2: Scheduling 10-week maternity leave (4 weeks before expected delivery, 6 weeks after).",
                    "Step 3: Employer registers maternity absence on Qiwa and submits GOSI Sanad payout request.",
                    "Step 4: Direct reimbursement of 100% full wage into employee bank account by GOSI.",
                    "Step 5: Daily 1-hour nursing break allocated upon return to work for 24 calendar months."
                ),
                keyRules = listOf(
                    "Rule 1 (Article 151): Female employee is entitled to 10 weeks fully paid maternity leave.",
                    "Rule 2 (Article 152): Employer is strictly prohibited from terminating or issuing dismissal warning during maternity leave or pregnancy-related medical illness.",
                    "Rule 3 (Article 154): Mother is entitled to 1 hour daily paid break for nursing for 24 months post-delivery.",
                    "Rule 4: Leave can be extended for an additional 1 month unpaid if post-natal complications arise."
                ),
                feesAndSADAD = "100% Fully Paid Leave (Covered by GOSI / Employer) | No government fees required.",
                faq = listOf(
                    "Can an employer terminate a pregnant employee?" to "No! Article 152 of Saudi Labor Law strictly forbids terminating or threatening to terminate a female worker during pregnancy or maternity leave.",
                    "Who pays the salary during maternity leave?" to "Under GOSI Sanad system, GOSI reimburses the full salary directly to the female worker's registered IBAN."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-006",
                serviceType = "Red Zone & Nitaqat Sanctions",
                title = "Nitaqat Red Zone Status Consequences & Recovery Rules",
                summary = "Understanding Red Zone government service blocks, worker transfer rules without sponsor consent, and Saudization recovery steps.",
                stepByStepOverview = listOf(
                    "Step 1: Establishment Saudization ratio falls below Low Green threshold into Red Zone.",
                    "Step 2: Automatic block applied on work permit renewals, new visa issuance, and commercial activity transfers.",
                    "Step 3: Employees in Red establishment gain legal right to transfer sponsorship to another company on Qiwa without employer release.",
                    "Step 4: Employer recruits required Saudi nationals registered on GOSI (minimum SR 4,000 salary for full unit).",
                    "Step 5: Automated Nitaqat recalculation upgrades establishment to Green and lifts all service blocks."
                ),
                keyRules = listOf(
                    "Rule 1: Expatriate workers in Red Zone establishments can transfer to any Green company without notice period or sponsor approval.",
                    "Rule 2: Work permit renewals are completely blocked for Red Zone establishments.",
                    "Rule 3: Electricity meters and commercial activity licenses may face municipal suspension if Red status persists.",
                    "Rule 4: A Saudi employee counts as 1.0 full Saudization unit if salary is SR 4,000+; SR 3,000 counts as 0.5 unit."
                ),
                feesAndSADAD = "No direct fine for Red zone, but severe commercial blocks apply until Saudization quota is fulfilled.",
                faq = listOf(
                    "Can employees leave a Red Zone company without permission?" to "Yes! On Qiwa portal, any expatriate in a Red Zone establishment can accept a transfer offer from a Green establishment immediately without sponsor consent.",
                    "How quickly is Green status restored?" to "Status updates automatically every Thursday night once Saudi national GOSI registrations are verified."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-007",
                serviceType = "Saudi Electricity Connection",
                title = "Commercial Electricity Meter & Grid Connection Rules (SEC)",
                summary = "Official guidelines for requesting commercial power connections, load assessments, Balady license links, and SADAD Code 002 payment.",
                stepByStepOverview = listOf(
                    "Step 1: Submit electricity service request on SEC Alkahraba portal with commercial lease & Balady license.",
                    "Step 2: SEC engineering field audit assesses property breaker load (kVA) and transformer proximity.",
                    "Step 3: Biller generates connection fee invoice under SADAD Biller Code 002.",
                    "Step 4: Subscriber settles connection fee via online banking.",
                    "Step 5: SEC field team installs smart digital meter, grounds panel, and energizes live power supply."
                ),
                keyRules = listOf(
                    "Rule 1: Commercial electricity meters strictly require an active Balady Municipal Activity License.",
                    "Rule 2: Electricity disconnection alerts occur if monthly bills exceed grace period or if commercial license is revoked.",
                    "Rule 3: Heavy loads (>100 kVA) require subscriber to provide a dedicated electrical room/substation unit within premise grounds."
                ),
                feesAndSADAD = "SADAD Biller Code: 002 (Saudi Electricity Company) | Connection fees vary based on kVA load capacity.",
                faq = listOf(
                    "Can a commercial meter be installed without a municipal license?" to "No. Balady license electronic linkage is mandatory for commercial electricity meter issuance.",
                    "How to prevent power disconnection?" to "Ensure monthly SADAD bills are settled within 20 days of invoice date and maintain active municipal registration."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-008",
                serviceType = "Company Formation & Incorporation",
                title = "LLC Company Formation & Business Incorporation Rules",
                summary = "Complete legal framework for forming new Limited Liability Companies (LLC), Articles of Association e-notarization, and ZATCA linkage.",
                stepByStepOverview = listOf(
                    "Step 1: Reserve trade name and select ISIC activity codes on Business.sa.",
                    "Step 2: Draft Articles of Association (AoA) and authenticate e-signatures via Nafath.",
                    "Step 3: Open corporate bank account and deposit required capital.",
                    "Step 4: Automatic ZATCA tax account generation (TIN allocation).",
                    "Step 5: Pay SADAD Biller Code 013 and instantly issue Commercial Registration (CR)."
                ),
                keyRules = listOf(
                    "Rule 1: Trade name must be unique and comply with Ministry of Commerce naming guidelines.",
                    "Rule 2: All founding partners must authenticate through Nafath digital notary before CR issuance.",
                    "Rule 3: National Address SPL registration is mandatory for corporate registration."
                ),
                feesAndSADAD = "SADAD Biller Code: 013 (MoC) | Main CR: SR 200/yr | Chamber Fee: SR 2,000-10,000 depending on capital class.",
                faq = listOf(
                    "Can a team member or representative complete the formation process?" to "Yes! Authorized representatives can access Business.sa using company delegate credentials to complete all steps and download the CR.",
                    "Is physical notary visit required?" to "No, the entire Articles of Association e-notarization is completed digitally via Nafath OTP authentication."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-009",
                serviceType = "Company Transfer & Share Sale",
                title = "Commercial Entity Ownership & Share Transfer Rules",
                summary = "Regulatory procedure for transferring company shares, amending Articles of Association, and updating Qiwa & ZATCA records.",
                stepByStepOverview = listOf(
                    "Step 1: Draft Share Purchase Agreement (SPA) and partner resolution on Business.sa.",
                    "Step 2: E-notarization of share transfer and AoA contract amendment on MoC digital portal.",
                    "Step 3: Settle MoC amendment invoice via SADAD Biller 013.",
                    "Step 4: Transfer Qiwa establishment super-admin delegation to new owner.",
                    "Step 5: File updated shareholder register on ZATCA portal."
                ),
                keyRules = listOf(
                    "Rule 1: Share Purchase Agreement must detail transfer price, partner IDs, and equity percentage.",
                    "Rule 2: ZATCA tax clearance certificate is required to clear prior liability before finalizing transfer.",
                    "Rule 3: Qiwa establishment super-admin must be updated within 14 days of CR amendment."
                ),
                feesAndSADAD = "SADAD Biller Code: 013 | AoA Amendment Fee: SR 500.",
                faq = listOf(
                    "Where can representatives manage the transfer?" to "Representatives can file board resolutions and execute share transfers directly on Business.sa and Qiwa platforms.",
                    "What happens to existing employees after share transfer?" to "Existing employee contracts on Qiwa remain valid and automatically transition under the updated company CR."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-010",
                serviceType = "VAT & E-Invoicing Phase 2",
                title = "Value Added Tax (VAT) & Phase 2 E-Invoicing Rules",
                summary = "Official ZATCA tax rules for 15% VAT quarterly filing, SADAD Code 020 payment, and Fatoora Phase 2 cryptographic integration.",
                stepByStepOverview = listOf(
                    "Step 1: Check mandatory VAT threshold (SR 375,000+ taxable turnover).",
                    "Step 2: Generate 15-digit ZATCA Tax Identification Number (TIN) and VAT Certificate.",
                    "Step 3: Onboard Cryptographic Stamp Identifier (CSID) on ZATCA Fatoora e-invoicing portal.",
                    "Step 4: Submit quarterly VAT returns (Output VAT - Input VAT).",
                    "Step 5: Settle VAT bill via SADAD Biller Code 020."
                ),
                keyRules = listOf(
                    "Rule 1: Standard VAT rate in Saudi Arabia is 15% across all goods and taxable services.",
                    "Rule 2: Quarterly returns must be submitted within 30 days of period end (late fine is 5%-25% of tax due).",
                    "Rule 3: Phase 2 E-Invoices must contain UUID, cryptographic stamp, and ZATCA-compliant QR code."
                ),
                feesAndSADAD = "SADAD Biller Code: 020 (ZATCA Tax) | Quarterly Return Settlement.",
                faq = listOf(
                    "How can tax representatives file returns?" to "Tax agents or team representatives can log into ZATCA ERAD Portal to declare quarterly returns and manage Fatoora CSID tokens.",
                    "What is the penalty for late VAT return filing?" to "Failure to file return on time incurs a fine of 5% to 25% of the tax due."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-011",
                serviceType = "Annual Zakat Declaration",
                title = "ZATCA Annual Zakat Declaration & Clearance Certificate Rules",
                summary = "Rules for calculating Zakat base (2.5%), submitting SOCPA audited statements, and obtaining Zakat Clearance Certificates.",
                stepByStepOverview = listOf(
                    "Step 1: Upload SOCPA certified annual balance sheet on ZATCA ERAD portal.",
                    "Step 2: Automated calculation of Zakat base (Equity + Reserves - Fixed Assets) × 2.5%.",
                    "Step 3: Settle computed Zakat assessment via SADAD Biller Code 020.",
                    "Step 4: Download Zakat Clearance Certificate from ZATCA digital vault."
                ),
                keyRules = listOf(
                    "Rule 1: Zakat rate is 2.5% per Gregorian year (2.577% Hijri) applied to the computed Zakat base.",
                    "Rule 2: Financial statements must be audited by a SOCPA-registered chartered accountant.",
                    "Rule 3: Zakat Clearance Certificate is legally mandatory to bid on government tenders and renew municipal/CR licenses."
                ),
                feesAndSADAD = "SADAD Biller Code: 020 (ZATCA) | 2.5% of Zakat Base.",
                faq = listOf(
                    "Why is the Zakat Clearance Certificate essential?" to "Without a valid Zakat Certificate, companies cannot participate in Saudi government tenders or renew commercial licenses.",
                    "When is Zakat payment due?" to "Zakat declarations and SADAD payments are due within 120 days of the company's financial year-end."
                )
            ),
            MilestoneRuleGuide(
                id = "RG-012",
                serviceType = "Corporate Income Tax & WHT",
                title = "Foreign Shareholder Corporate Income Tax & Withholding Tax Rules",
                summary = "Regulations governing 20% Income Tax on foreign equity profits and monthly Withholding Tax (WHT) returns.",
                stepByStepOverview = listOf(
                    "Step 1: Assess foreign shareholder equity ratio (MISA foreign investment license).",
                    "Step 2: Calculate 20% Income Tax on taxable foreign profit share.",
                    "Step 3: File monthly Withholding Tax (WHT) returns for non-resident payments.",
                    "Step 4: Settle quarterly advance tax installments via SADAD Biller Code 020.",
                    "Step 5: Obtain Corporate Tax Clearance Certificate for profit repatriation."
                ),
                keyRules = listOf(
                    "Rule 1: Corporate Income Tax rate for foreign investor profit shares is 20%.",
                    "Rule 2: Monthly Withholding Tax (WHT) returns must be filed within 10 days following month end.",
                    "Rule 3: Dividends paid to non-resident partners attract 5% WHT; management fees attract 15% WHT."
                ),
                feesAndSADAD = "SADAD Biller Code: 020 (ZATCA) | 20% Corporate Tax | 5%-15% Withholding Tax.",
                faq = listOf(
                    "Can representatives handle WHT filing on ZATCA portal?" to "Yes, company representatives file monthly WHT schedules and download Tax Clearance Certificates on ZATCA ERAD Portal.",
                    "What is required for profit repatriation?" to "A valid ZATCA Tax Clearance Certificate is required before banks can process overseas dividend transfers."
                )
            )
        )
    }
}
