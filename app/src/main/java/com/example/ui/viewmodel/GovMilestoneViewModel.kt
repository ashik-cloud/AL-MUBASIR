package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.repository.GovMilestoneRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class GovMilestoneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GovMilestoneRepository()

    private val _selectedSystemFilter = MutableStateFlow<GovernmentSystem?>(null)
    val selectedSystemFilter: StateFlow<GovernmentSystem?> = _selectedSystemFilter

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedRequestId = MutableStateFlow<String?>("REQ-001")
    val selectedRequestId: StateFlow<String?> = _selectedRequestId

    val allRequests = repository.requests
    val ruleGuides = repository.ruleGuides
    val paymentTransactions = repository.paymentTransactions

    val filteredRequests: StateFlow<List<GovernmentServiceRequest>> = combine(
        allRequests,
        _selectedSystemFilter,
        _searchQuery
    ) { requests, systemFilter, query ->
        requests.filter { req ->
            val matchesSystem = (systemFilter == null || req.system == systemFilter)
            val q = query.trim()
            val matchesQuery = q.isBlank() ||
                    req.trackingNumber.contains(q, ignoreCase = true) ||
                    req.serviceName.contains(q, ignoreCase = true) ||
                    req.beneficiaryName.contains(q, ignoreCase = true) ||
                    req.iqamaOrBorderId.contains(q, ignoreCase = true) ||
                    req.system.displayName.contains(q, ignoreCase = true) ||
                    req.system.portalName.contains(q, ignoreCase = true) ||
                    req.milestones.any { m ->
                        m.title.contains(q, ignoreCase = true) ||
                        m.description.contains(q, ignoreCase = true) ||
                        m.systemName.contains(q, ignoreCase = true) ||
                        m.responsibleParty.contains(q, ignoreCase = true) ||
                        m.officialRuleNote.contains(q, ignoreCase = true)
                    } ||
                    req.requiredChecklist.any { c ->
                        c.documentTitle.contains(q, ignoreCase = true) ||
                        c.category.contains(q, ignoreCase = true) ||
                        c.ruleCondition.contains(q, ignoreCase = true) ||
                        c.issuingAuthority.contains(q, ignoreCase = true)
                    }
            matchesSystem && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredRuleGuides: StateFlow<List<MilestoneRuleGuide>> = combine(
        ruleGuides,
        _searchQuery
    ) { guides, query ->
        val q = query.trim()
        if (q.isBlank()) {
            guides
        } else {
            guides.filter { guide ->
                guide.title.contains(q, ignoreCase = true) ||
                guide.serviceType.contains(q, ignoreCase = true) ||
                guide.summary.contains(q, ignoreCase = true) ||
                guide.keyRules.any { it.contains(q, ignoreCase = true) } ||
                guide.stepByStepOverview.any { it.contains(q, ignoreCase = true) } ||
                guide.faq.any { (q1, a1) -> q1.contains(q, ignoreCase = true) || a1.contains(q, ignoreCase = true) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedRequest: StateFlow<GovernmentServiceRequest?> = combine(
        filteredRequests,
        _selectedRequestId
    ) { requests, selectedId ->
        requests.find { it.id == selectedId } ?: requests.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun selectRequest(requestId: String) {
        _selectedRequestId.value = requestId
    }

    fun setSystemFilter(system: GovernmentSystem?) {
        _selectedSystemFilter.value = system
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleRequirement(requestId: String, requirementId: String) {
        repository.toggleRequirement(requestId, requirementId)
    }

    fun updateStepStatus(requestId: String, stepNumber: Int, newStatus: MilestoneStatus) {
        repository.updateMilestoneStepStatus(requestId, stepNumber, newStatus)
    }

    fun createNewTracking(
        serviceName: String,
        system: GovernmentSystem,
        beneficiaryName: String,
        iqamaOrBorderId: String,
        trackingNumber: String
    ) {
        val newReq = repository.createNewTrackingRequest(
            serviceName = serviceName,
            system = system,
            beneficiaryName = beneficiaryName,
            iqamaOrBorderId = iqamaOrBorderId,
            trackingNumber = trackingNumber
        )
        _selectedRequestId.value = newReq.id
    }

    fun createCustomerCareVisaRequest(
        beneficiaryName: String,
        iqamaOrBorderId: String,
        durationMonths: String,
        companyName: String,
        customerCareNotes: String
    ) {
        val newReq = repository.createCustomerCareVisaRequest(
            beneficiaryName = beneficiaryName,
            iqamaOrBorderId = iqamaOrBorderId,
            durationMonths = durationMonths,
            companyName = companyName,
            customerCareNotes = customerCareNotes
        )
        _selectedRequestId.value = newReq.id
    }

    fun issueVisaAndTrackingNumber(
        requestId: String,
        issuedVisaNumber: String,
        issuedTrackingNumber: String,
        representativeName: String
    ) {
        repository.issueVisaAndTrackingNumber(
            requestId = requestId,
            issuedVisaNumber = issuedVisaNumber,
            issuedTrackingNumber = issuedTrackingNumber,
            representativeName = representativeName
        )
    }

    fun processPayment(
        requestId: String,
        amountSar: Double,
        paymentMethod: PaymentMethodType,
        cardLast4: String? = null,
        sadadBillerCode: String? = null,
        sadadBillNumber: String? = null,
        installmentBreakdown: String? = null
    ): PaymentTransaction {
        return repository.processPayment(
            requestId = requestId,
            amountSar = amountSar,
            paymentMethod = paymentMethod,
            cardLast4 = cardLast4,
            sadadBillerCode = sadadBillerCode,
            sadadBillNumber = sadadBillNumber,
            installmentBreakdown = installmentBreakdown
        )
    }
}

