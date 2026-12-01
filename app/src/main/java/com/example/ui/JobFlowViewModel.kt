package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.JobFlowRepository
import com.example.data.PriceTable
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class JobFlowViewModel(
    private val repository: JobFlowRepository = JobFlowRepository()
) : ViewModel() {

    val orders: StateFlow<List<Order>> = repository.orders
    val events: StateFlow<List<JobEvent>> = repository.events

    private val _currentRole = MutableStateFlow(UserRole.CUSTOMER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _currentTab = MutableStateFlow("home")
    val currentTab: StateFlow<String> = _currentTab.asStateFlow()

    private val _selectedOrderId = MutableStateFlow<String?>(null)
    val selectedOrderId: StateFlow<String?> = _selectedOrderId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterStatus = MutableStateFlow<OrderStatus?>(null)
    val filterStatus: StateFlow<OrderStatus?> = _filterStatus.asStateFlow()

    private val _selectedMachineGroup = MutableStateFlow(MachineGroup.PHOTOSTAT)
    val selectedMachineGroup: StateFlow<MachineGroup> = _selectedMachineGroup.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    // Tracking state
    private val _trackingOrderId = MutableStateFlow("")
    val trackingOrderId: StateFlow<String> = _trackingOrderId.asStateFlow()

    private val _trackingPhoneLast4 = MutableStateFlow("")
    val trackingPhoneLast4: StateFlow<String> = _trackingPhoneLast4.asStateFlow()

    private val _trackedOrder = MutableStateFlow<Order?>(null)
    val trackedOrder: StateFlow<Order?> = _trackedOrder.asStateFlow()

    private val _trackingError = MutableStateFlow<String?>(null)
    val trackingError: StateFlow<String?> = _trackingError.asStateFlow()

    // WhatsApp Dialog state
    private val _whatsAppDialogOrder = MutableStateFlow<Order?>(null)
    val whatsAppDialogOrder: StateFlow<Order?> = _whatsAppDialogOrder.asStateFlow()

    private val _whatsAppIsDelayNotice = MutableStateFlow(false)
    val whatsAppIsDelayNotice: StateFlow<Boolean> = _whatsAppIsDelayNotice.asStateFlow()

    fun setRole(role: UserRole) {
        _currentRole.value = role
        // Set default tab for role
        _currentTab.value = when (role) {
            UserRole.CUSTOMER -> "home"
            UserRole.COUNTER_STAFF -> "orders"
            UserRole.PRODUCTION_MANAGER -> "dashboard"
            UserRole.OPERATOR_DESIGNER -> "jobs"
            UserRole.ACCOUNTANT -> "payments"
        }
        showToast("Switched role to ${role.label}")
    }

    fun setTab(tab: String) {
        _currentTab.value = tab
    }

    fun selectOrder(orderId: String?) {
        _selectedOrderId.value = orderId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterStatus(status: OrderStatus?) {
        _filterStatus.value = status
    }

    fun setSelectedMachineGroup(group: MachineGroup) {
        _selectedMachineGroup.value = group
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun openWhatsAppDialog(order: Order, isDelay: Boolean) {
        _whatsAppDialogOrder.value = order
        _whatsAppIsDelayNotice.value = isDelay
    }

    fun closeWhatsAppDialog() {
        _whatsAppDialogOrder.value = null
    }

    fun resetDemoData() {
        repository.resetDemoData()
        _selectedOrderId.value = null
        _trackedOrder.value = null
        showToast("Seeded demo data reset successfully!")
    }

    fun submitOrder(
        customerName: String,
        phone: String,
        channel: Channel,
        productType: String,
        size: String,
        material: String,
        quantity: Int,
        finishing: String,
        fileLink: String,
        fileVersion: String,
        urgent: Boolean,
        dueDate: String
    ): Order {
        val (newOrder, isDuplicate) = repository.submitNewOrder(
            customerName = customerName,
            phone = phone,
            channel = channel,
            productType = productType,
            size = size,
            material = material,
            quantity = quantity,
            finishing = finishing,
            fileLink = fileLink,
            fileVersion = fileVersion,
            urgent = urgent,
            dueDate = dueDate,
            role = _currentRole.value
        )

        if (isDuplicate) {
            showToast("Warning: Potential duplicate flagged. Held for Counter Staff review.")
        } else {
            showToast("Order ${newOrder.orderId} submitted! Quote: RM ${String.format(Locale.US, "%.2f", newOrder.quote)}")
        }
        return newOrder
    }

    fun resolveDuplicate(orderId: String, confirmAsSeparate: Boolean) {
        repository.resolveDuplicate(orderId, confirmAsSeparate, _currentRole.value)
        val msg = if (confirmAsSeparate) "Duplicate cleared: moved to File Checked" else "Duplicate cancelled"
        showToast(msg)
    }

    fun recordFileCheck(
        orderId: String,
        note: String,
        customerReupload: Boolean,
        newFileLink: String?,
        artworkCharge: Double?
    ) {
        repository.recordFileCheck(orderId, note, customerReupload, newFileLink, artworkCharge, _currentRole.value)
        showToast("File check recorded for $orderId")
    }

    fun approveOrder(orderId: String) {
        repository.approveOrder(orderId, _currentRole.value)
        showToast("Order $orderId Approved! Ticket auto-released to machine schedule.")
    }

    fun managerReviewOrder(
        orderId: String,
        overrideQuote: Double?,
        overrideReason: String?,
        newDueDate: String?,
        assignedGroup: MachineGroup?
    ) {
        repository.managerReviewOrder(
            orderId = orderId,
            overrideQuote = overrideQuote,
            overrideReason = overrideReason,
            newDueDate = newDueDate,
            assignedGroup = assignedGroup,
            role = _currentRole.value
        )
        showToast("Order $orderId approved & capacity assigned by Manager.")
    }

    fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        reasonCode: String? = null,
        note: String? = null
    ): Boolean {
        val success = repository.updateOrderStatus(orderId, newStatus, _currentRole.value, reasonCode, note)
        if (!success && newStatus == OrderStatus.HANDED_OVER) {
            showToast("HANDOVER BLOCKED: Payment not settled! Record payment first.")
        } else if (success) {
            showToast("Status updated to ${newStatus.displayName}")
        }
        return success
    }

    fun recordPayment(
        orderId: String,
        paymentType: PaymentType,
        depositStatus: DepositStatus
    ) {
        repository.recordPayment(orderId, paymentType, depositStatus, _currentRole.value)
        showToast("Payment recorded: ${depositStatus.label}")
    }

    fun rescheduleDueDate(
        orderId: String,
        newDueDate: String,
        delayReason: String
    ) {
        repository.rescheduleDueDate(orderId, newDueDate, delayReason, _currentRole.value)
        showToast("Schedule updated. WhatsApp delay notice ready.")
    }

    fun searchTracking(orderId: String, phoneLast4: String) {
        _trackingOrderId.value = orderId
        _trackingPhoneLast4.value = phoneLast4
        if (orderId.isBlank() || phoneLast4.length != 4) {
            _trackingError.value = "Please enter valid Order ID and last 4 digits of phone number."
            _trackedOrder.value = null
            return
        }

        val found = repository.findOrderByTracking(orderId, phoneLast4)
        if (found != null) {
            _trackedOrder.value = found
            _trackingError.value = null
        } else {
            _trackedOrder.value = null
            _trackingError.value = "No order found matching '$orderId' with phone ending in '$phoneLast4'."
        }
    }

    fun loadScenario(scenario: DemoScenario) {
        setRole(scenario.recommendedRole)
        if (scenario.targetOrderId != null) {
            selectOrder(scenario.targetOrderId)
        }
        _currentTab.value = when (scenario.id) {
            "S1" -> "new_order"
            "S2" -> "duplicates"
            "S3" -> "orders"
            "S4" -> "manager_queue"
            "S5" -> "jobs"
            "S6" -> "orders"
            else -> "home"
        }
        showToast("Loaded Scenario ${scenario.id}: Switched to ${scenario.recommendedRole.label}")
    }

    fun isOverdue(order: Order): Boolean {
        if (order.status == OrderStatus.COMPLETED || order.status == OrderStatus.HANDED_OVER) return false
        if (order.dueDate.isBlank()) return false
        return try {
            val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val due = df.parse(order.dueDate) ?: return false
            // Current simulated date/time
            val now = df.parse("2026-10-22 12:00") ?: Date()
            due.before(now)
        } catch (_: Exception) {
            false
        }
    }
}
