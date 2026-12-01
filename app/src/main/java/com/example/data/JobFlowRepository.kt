package com.example.data

import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.*

class JobFlowRepository {

    private val _orders = MutableStateFlow<List<Order>>(SeedData.getInitialOrders())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _events = MutableStateFlow<List<JobEvent>>(SeedData.getInitialEvents())
    val events: StateFlow<List<JobEvent>> = _events.asStateFlow()

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    private val idDateFormat = SimpleDateFormat("yyMMdd", Locale.getDefault())

    fun resetDemoData() {
        _orders.value = SeedData.getInitialOrders()
        _events.value = SeedData.getInitialEvents()
    }

    fun getOrder(orderId: String): Order? {
        return _orders.value.find { it.orderId.equals(orderId, ignoreCase = true) }
    }

    fun getEventsForOrder(orderId: String): List<JobEvent> {
        return _events.value.filter { it.orderId.equals(orderId, ignoreCase = true) }
            .sortedByDescending { it.timestamp }
    }

    fun generateNextOrderId(): String {
        val todayPrefix = "MP-${idDateFormat.format(Date())}"
        val todayOrders = _orders.value.filter { it.orderId.startsWith(todayPrefix) }
        val nextSeq = todayOrders.size + 1
        return "$todayPrefix-${String.format(Locale.US, "%03d", nextSeq)}"
    }

    fun submitNewOrder(
        customerName: String,
        phone: String,
        channel: Channel,
        productType: String,
        size: String,
        material: String,
        quantity: Int,
        finishing: String,
        fileLink: String,
        fileVersion: String = "v1.0",
        urgent: Boolean = false,
        dueDate: String = "",
        role: UserRole = UserRole.CUSTOMER
    ): Pair<Order, Boolean> {
        val now = dateFormat.format(Date())
        val orderId = generateNextOrderId()
        val calculatedQuote = PriceTable.calculateQuote(productType, quantity, size, urgent)
        val defaultGroup = PriceTable.determineMachineGroup(productType)

        // Rule 2: Duplicate Screening within last 24h
        val cleanPhone = phone.trim().replace("-", "").replace(" ", "")
        val isDuplicate = _orders.value.any { existing ->
            val existingPhone = existing.phone.trim().replace("-", "").replace(" ", "")
            val samePhone = existingPhone == cleanPhone
            val sameProduct = existing.productType.equals(productType, ignoreCase = true)
            val sameQty = existing.quantity == quantity
            val sameFile = existing.fileLink.trim().equals(fileLink.trim(), ignoreCase = true) ||
                    (fileLink.isNotBlank() && existing.fileLink.contains(fileLink.substringAfterLast("/")))
            samePhone && sameProduct && sameQty && sameFile
        }

        val initialStatus = if (isDuplicate) {
            OrderStatus.ON_HOLD
        } else if (urgent || quantity >= 500 || productType.contains("bulk", ignoreCase = true)) {
            OrderStatus.QUOTED
        } else {
            OrderStatus.RECEIVED
        }

        val holdReason = if (isDuplicate) {
            "Potential duplicate submission detected within 24h ($cleanPhone, $productType, Qty $quantity)"
        } else null

        val finalDueDate = if (dueDate.isNotBlank()) dueDate else {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, if (urgent) 1 else 2)
            cal.set(Calendar.HOUR_OF_DAY, 17)
            cal.set(Calendar.MINUTE, 0)
            dateFormat.format(cal.time)
        }

        val newOrder = Order(
            orderId = orderId,
            createdAt = now,
            channel = channel,
            customerName = customerName,
            phone = cleanPhone,
            productType = productType,
            size = size,
            material = material,
            quantity = quantity,
            finishing = finishing,
            fileLink = fileLink,
            fileVersion = fileVersion,
            urgent = urgent,
            quote = calculatedQuote,
            assignedGroup = defaultGroup,
            dueDate = finalDueDate,
            status = initialStatus,
            duplicateFlag = isDuplicate,
            holdReason = holdReason
        )

        _orders.value = listOf(newOrder) + _orders.value

        // Log initial event
        val eventNote = if (isDuplicate) {
            "Duplicate intake flagged automatically: held for counter confirmation"
        } else if (newOrder.requiresManagerReview) {
            "Order created. Auto-routed to Production Manager queue (Urgent/Bulk rule)"
        } else {
            "Order created via ${channel.label} channel"
        }

        addJobEvent(
            orderId = orderId,
            status = initialStatus,
            changedBy = role,
            reasonCode = if (isDuplicate) "DUPLICATE_SCREENING" else null,
            note = eventNote
        )

        return Pair(newOrder, isDuplicate)
    }

    fun resolveDuplicate(orderId: String, confirmAsSeparate: Boolean, role: UserRole) {
        val now = dateFormat.format(Date())
        _orders.value = _orders.value.map { order ->
            if (order.orderId == orderId) {
                if (confirmAsSeparate) {
                    order.copy(
                        duplicateFlag = false,
                        holdReason = null,
                        status = OrderStatus.FILE_CHECKED
                    )
                } else {
                    order.copy(
                        status = OrderStatus.ON_HOLD,
                        holdReason = "Duplicate cancelled and archived by counter staff"
                    )
                }
            } else order
        }

        val note = if (confirmAsSeparate) {
            "Counter Staff confirmed order as valid separate job. Hold removed, moved to File Checked"
        } else {
            "Counter Staff confirmed as duplicate. Job cancelled / archived"
        }

        addJobEvent(
            orderId = orderId,
            status = if (confirmAsSeparate) OrderStatus.FILE_CHECKED else OrderStatus.ON_HOLD,
            changedBy = role,
            note = note
        )
    }

    fun recordFileCheck(
        orderId: String,
        note: String,
        customerReupload: Boolean,
        newFileLink: String?,
        artworkCharge: Double?,
        role: UserRole
    ) {
        _orders.value = _orders.value.map { order ->
            if (order.orderId == orderId) {
                val nextVersion = if (customerReupload) {
                    val currentNum = order.fileVersion.replace("v", "").replace(".0", "").toIntOrNull() ?: 1
                    "v${currentNum + 1}.0"
                } else order.fileVersion

                val updatedFile = if (!newFileLink.isNullOrBlank()) newFileLink else order.fileLink
                val updatedQuote = if (artworkCharge != null && artworkCharge > 0) {
                    order.quote + artworkCharge
                } else order.quote

                order.copy(
                    fileVersion = nextVersion,
                    fileLink = updatedFile,
                    quote = updatedQuote,
                    fileCheckNote = note,
                    status = OrderStatus.FILE_CHECKED
                )
            } else order
        }

        val extra = if (customerReupload) " [New version: file updated]" else if (artworkCharge != null) " [Artwork fee +RM $artworkCharge]" else ""
        addJobEvent(
            orderId = orderId,
            status = OrderStatus.FILE_CHECKED,
            changedBy = role,
            note = "File checked: $note$extra"
        )
    }

    // Rule 5 & 6: Customer or Counter approves order -> locks specs & auto releases
    fun approveOrder(orderId: String, role: UserRole) {
        val now = dateFormat.format(Date())
        var targetGroup = MachineGroup.UNASSIGNED

        _orders.value = _orders.value.map { order ->
            if (order.orderId == orderId) {
                targetGroup = if (order.assignedGroup != MachineGroup.UNASSIGNED) {
                    order.assignedGroup
                } else {
                    PriceTable.determineMachineGroup(order.productType)
                }

                order.copy(
                    approvalStatus = ApprovalStatus.APPROVED,
                    approvedAt = now,
                    assignedGroup = targetGroup,
                    status = OrderStatus.RELEASED
                )
            } else order
        }

        addJobEvent(
            orderId = orderId,
            status = OrderStatus.APPROVED,
            changedBy = role,
            note = "Specifications, file version and price locked by ${role.label}"
        )

        addJobEvent(
            orderId = orderId,
            status = OrderStatus.RELEASED,
            changedBy = role,
            note = "Rule 6 Auto-Release: ticket generated and dispatched to ${targetGroup.displayName}"
        )
    }

    // Manager capacity review, quote override & schedule adjustments
    fun managerReviewOrder(
        orderId: String,
        overrideQuote: Double?,
        overrideReason: String?,
        newDueDate: String?,
        assignedGroup: MachineGroup?,
        role: UserRole
    ) {
        _orders.value = _orders.value.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    quoteOverride = overrideQuote ?: order.quoteOverride,
                    overrideReason = if (overrideQuote != null) overrideReason else order.overrideReason,
                    dueDate = if (!newDueDate.isNullOrBlank()) newDueDate else order.dueDate,
                    assignedGroup = assignedGroup ?: order.assignedGroup,
                    status = OrderStatus.RELEASED
                )
            } else order
        }

        val overrideMsg = if (overrideQuote != null) " (Quote overridden to RM $overrideQuote: $overrideReason)" else ""
        addJobEvent(
            orderId = orderId,
            status = OrderStatus.RELEASED,
            changedBy = role,
            note = "Production Manager approved & scheduled$overrideMsg"
        )
    }

    // Operator status transitions & Rework
    fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        role: UserRole,
        reasonCode: String? = null,
        note: String? = null
    ): Boolean {
        val target = _orders.value.find { it.orderId == orderId } ?: return false

        // Rule 9: Payment gate for Handed Over
        if (newStatus == OrderStatus.HANDED_OVER && !target.isHandoverAllowed) {
            return false // Blocked!
        }

        _orders.value = _orders.value.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    status = newStatus,
                    reworkReason = if (newStatus == OrderStatus.REWORK) reasonCode else order.reworkReason
                )
            } else order
        }

        val eventNote = when {
            newStatus == OrderStatus.REWORK -> "Rework requested: $reasonCode. ${note ?: ""}"
            note != null -> note
            else -> "Status moved to ${newStatus.displayName} by ${role.label}"
        }

        addJobEvent(
            orderId = orderId,
            status = newStatus,
            changedBy = role,
            reasonCode = reasonCode,
            note = eventNote
        )
        return true
    }

    fun recordPayment(
        orderId: String,
        paymentType: PaymentType,
        depositStatus: DepositStatus,
        role: UserRole
    ) {
        _orders.value = _orders.value.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    paymentType = paymentType,
                    depositStatus = depositStatus
                )
            } else order
        }

        addJobEvent(
            orderId = orderId,
            status = _orders.value.find { it.orderId == orderId }?.status ?: OrderStatus.RECEIVED,
            changedBy = role,
            note = "Payment updated: ${paymentType.label} - ${depositStatus.label}"
        )
    }

    fun rescheduleDueDate(
        orderId: String,
        newDueDate: String,
        delayReason: String,
        role: UserRole
    ) {
        _orders.value = _orders.value.map { order ->
            if (order.orderId == orderId) {
                order.copy(
                    dueDate = newDueDate,
                    delayReason = delayReason,
                    rescheduledDueDate = newDueDate
                )
            } else order
        }

        addJobEvent(
            orderId = orderId,
            status = _orders.value.find { it.orderId == orderId }?.status ?: OrderStatus.RECEIVED,
            changedBy = role,
            note = "Schedule updated: new completion $newDueDate. Reason: $delayReason"
        )
    }

    fun findOrderByTracking(orderIdQuery: String, last4Phone: String): Order? {
        val qId = orderIdQuery.trim()
        val qPhone = last4Phone.trim()
        return _orders.value.find { order ->
            val matchId = order.orderId.equals(qId, ignoreCase = true) || order.orderId.endsWith(qId, ignoreCase = true)
            val cleanPhone = order.phone.replace("-", "").replace(" ", "")
            val matchPhone = cleanPhone.endsWith(qPhone)
            matchId && matchPhone
        }
    }

    private fun addJobEvent(
        orderId: String,
        status: OrderStatus,
        changedBy: UserRole,
        reasonCode: String? = null,
        note: String? = null
    ) {
        val now = dateFormat.format(Date())
        val newEvent = JobEvent(
            eventId = "EVT-${System.currentTimeMillis().toString().takeLast(6)}",
            orderId = orderId,
            status = status,
            changedBy = changedBy,
            timestamp = now,
            reasonCode = reasonCode,
            note = note
        )
        _events.value = listOf(newEvent) + _events.value
    }
}
