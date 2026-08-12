package com.example.data.model

enum class GovernmentSystem(
    val displayName: String,
    val portalName: String,
    val officialUrl: String
) {
    LABOUR_MINISTRY("Ministry of Human Resources", "Qiwa Portal", "https://qiwa.sa"),
    MINISTRY_OF_COMMERCE("Ministry of Commerce", "Business.sa Portal", "https://business.sa"),
    ZATCA_TAX_ZAKAT("Zakat, Tax & Customs Authority", "ZATCA ERAD Portal", "https://zatca.gov.sa"),
    CIVIL_REGISTRY("Passports & Civil Status", "Absher Platform", "https://absher.sa"),
    ELECTRICITY_COMPANY("Saudi Electricity Company", "SEC Alkahraba Portal", "https://www.alkahraba.com"),
    MUNICIPAL_AFFAIRS("Ministry of Municipalities", "Balady License Portal", "https://balady.gov.sa"),
    WAGE_PROTECTION("Wage Protection System", "WPS & E-Contracts", "https://qiwa.sa"),
    SOCIAL_INSURANCE("General Organization for Social Insurance", "GOSI Portal", "https://gosi.gov.sa"),
    HEALTH_COUNCIL("Council of Cooperative Health Insurance", "CCHI", "https://cchi.gov.sa")
}

enum class MilestoneStatus(val label: String) {
    COMPLETED("Completed"),
    IN_PROGRESS("In Progress"),
    ACTION_REQUIRED("Action Required"),
    PENDING("Awaiting Previous Step")
}

data class MilestoneStep(
    val stepNumber: Int,
    val title: String,
    val responsibleParty: String,
    val systemName: String,
    val description: String,
    val status: MilestoneStatus,
    val requiredDocuments: List<String> = emptyList(),
    val estimatedDays: String = "1-3 Days",
    val officialRuleNote: String = "",
    val rejectionReasonOrInstruction: String? = null
)

data class RequirementCheckItem(
    val id: String,
    val documentTitle: String,
    val category: String,
    val isProvided: Boolean,
    val ruleCondition: String,
    val issuingAuthority: String,
    val isMandatory: Boolean = true
)

data class GovernmentServiceRequest(
    val id: String,
    val trackingNumber: String,
    val serviceName: String,
    val system: GovernmentSystem,
    val beneficiaryName: String,
    val iqamaOrBorderId: String,
    val submissionDate: String,
    val lastUpdatedDate: String,
    val overallProgressPercent: Int,
    val milestones: List<MilestoneStep>,
    val requiredChecklist: List<RequirementCheckItem>,
    val directPortalUrl: String = system.officialUrl,
    val representativeNotes: String? = null,
    val visaNumber: String? = null,
    val visaDurationMonths: String? = null,
    val customerCareFiled: Boolean = false,
    val representativeNotificationSent: Boolean = false
)

data class MilestoneRuleGuide(
    val id: String,
    val serviceType: String,
    val title: String,
    val summary: String,
    val stepByStepOverview: List<String>,
    val keyRules: List<String>,
    val feesAndSADAD: String,
    val faq: List<Pair<String, String>>
)

enum class PaymentMethodType(
    val displayName: String,
    val description: String,
    val supportsInstallments: Boolean,
    val badgeLabel: String
) {
    MADA("Mada Card", "Saudi National Debit Network (0% Transaction Fee)", false, "MADA"),
    VISA_MASTERCARD("Visa / Mastercard", "Saudi & Global Credit Cards", false, "CARD"),
    TABBY("Tabby", "Split in 4 interest-free monthly payments", true, "TABBY 4x"),
    TAMARA("Tamara", "Pay in 3 or 4 interest-free installments", true, "TAMARA 3x"),
    APPLE_PAY("Apple Pay", "Instant 1-Touch Express Authorization", false, "APPLE PAY"),
    SADAD("SADAD Biller Code", "Direct Government Biller Code 050 / 013", false, "SADAD 050")
}

data class PaymentTransaction(
    val transactionId: String,
    val requestId: String,
    val serviceName: String,
    val amountSar: Double,
    val paymentMethod: PaymentMethodType,
    val timestamp: String,
    val sadadBillerCode: String? = null,
    val sadadBillNumber: String? = null,
    val status: String = "SUCCESS",
    val cardLast4: String? = null,
    val installmentBreakdown: String? = null,
    val authCode: String = "AUTH-" + (100000..999999).random()
)

