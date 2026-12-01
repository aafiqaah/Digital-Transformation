package com.example.model

enum class UserRole(val label: String, val shortName: String) {
    CUSTOMER("Customer", "Cust"),
    COUNTER_STAFF("Counter Staff", "Counter"),
    PRODUCTION_MANAGER("Production Manager", "Manager"),
    OPERATOR_DESIGNER("Operator / Designer", "Operator"),
    ACCOUNTANT("Accountant", "Accounts")
}

enum class OrderStatus(val displayName: String) {
    RECEIVED("Received"),
    FILE_CHECKED("File Checked"),
    QUOTED("Quoted"),
    APPROVED("Approved"),
    RELEASED("Released"),
    IN_PRODUCTION("In Production"),
    COMPLETED("Completed"),
    HANDED_OVER("Handed Over"),
    ON_HOLD("On Hold"),
    REWORK("Rework")
}

enum class Channel(val label: String) {
    ONLINE("Online"),
    WALK_IN("Walk-in")
}

enum class ApprovalStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected")
}

enum class PaymentType(val label: String) {
    PENDING("Not Paid"),
    CASH("Cash"),
    QR("DuitNow QR"),
    BANK_TRANSFER("Bank Transfer"),
    INSTITUTIONAL_PO("Institutional LO/PO")
}

enum class DepositStatus(val label: String) {
    NONE("None (Unpaid)"),
    FIFTY_PERCENT("50% Deposit Paid"),
    PAID_IN_FULL("Paid in Full")
}

enum class MachineGroup(val displayName: String) {
    PHOTOSTAT("Photostat Group"),
    LARGE_FORMAT("Large Format Group"),
    THESIS("Thesis Group"),
    LABEL("Label Group"),
    UNASSIGNED("Unassigned")
}

enum class ReworkReason(val label: String) {
    WRONG_FILE("Wrong file"),
    WRONG_SPEC("Wrong specification"),
    MACHINE_FAULT("Machine fault"),
    MATERIAL_FAULT("Material fault"),
    CUSTOMER_CHANGE("Customer change")
}

data class JobEvent(
    val eventId: String,
    val orderId: String,
    val status: OrderStatus,
    val changedBy: UserRole,
    val timestamp: String,
    val reasonCode: String? = null,
    val note: String? = null
)

data class Order(
    val orderId: String,
    val createdAt: String,
    val channel: Channel,
    val customerName: String,
    val phone: String,
    val productType: String,
    val size: String = "A4",
    val material: String = "Standard 80gsm",
    val quantity: Int = 1,
    val finishing: String = "None",
    val fileLink: String = "",
    val fileVersion: String = "v1.0",
    val urgent: Boolean = false,
    val quote: Double = 0.0,
    val quoteOverride: Double? = null,
    val overrideReason: String? = null,
    val approvalStatus: ApprovalStatus = ApprovalStatus.PENDING,
    val approvedAt: String? = null,
    val paymentType: PaymentType = PaymentType.PENDING,
    val depositStatus: DepositStatus = DepositStatus.NONE,
    val assignedGroup: MachineGroup = MachineGroup.UNASSIGNED,
    val dueDate: String = "",
    val status: OrderStatus = OrderStatus.RECEIVED,
    val duplicateFlag: Boolean = false,
    val holdReason: String? = null,
    val reworkReason: String? = null,
    val fileCheckNote: String? = null,
    val delayReason: String? = null,
    val rescheduledDueDate: String? = null
) {
    val finalPrice: Double
        get() = quoteOverride ?: quote

    val isSpecLocked: Boolean
        get() = approvalStatus == ApprovalStatus.APPROVED

    val isHandoverAllowed: Boolean
        get() = depositStatus == DepositStatus.PAID_IN_FULL || paymentType == PaymentType.INSTITUTIONAL_PO

    val requiresManagerReview: Boolean
        get() = urgent || quantity >= 500 || productType.contains("bulk", ignoreCase = true)
}

data class DemoScenario(
    val id: String,
    val title: String,
    val subtitle: String,
    val recommendedRole: UserRole,
    val instructions: List<String>,
    val targetOrderId: String? = null
)
