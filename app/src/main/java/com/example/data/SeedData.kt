package com.example.data

import com.example.model.*

object SeedData {

    fun getInitialOrders(): List<Order> {
        return listOf(
            // 1. Overdue order (Thesis due yesterday)
            Order(
                orderId = "MP-261020-001",
                createdAt = "2026-10-20 09:30",
                channel = Channel.ONLINE,
                customerName = "Muhammad Hafiz Bin Razak",
                phone = "0127894561",
                productType = PriceTable.THESIS_HARDBOUND,
                size = "A4",
                material = "80gsm Simili + Dark Blue Rexine Cover",
                quantity = 3,
                finishing = "Hardbound Gold Hot Stamping",
                fileLink = "https://drive.google.com/thesis-hafiz-final-v2.pdf",
                fileVersion = "v2.0",
                urgent = false,
                quote = 75.00,
                quoteOverride = null,
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-20 11:00",
                paymentType = PaymentType.QR,
                depositStatus = DepositStatus.FIFTY_PERCENT,
                assignedGroup = MachineGroup.THESIS,
                dueDate = "2026-10-21 16:00", // Past date -> Overdue
                status = OrderStatus.IN_PRODUCTION,
                duplicateFlag = false,
                holdReason = null,
                delayReason = "Cover foil supplier delay"
            ),

            // 2. On Hold duplicate order (Same phone & file within 24h)
            Order(
                orderId = "MP-261022-002",
                createdAt = "2026-10-22 08:45",
                channel = Channel.ONLINE,
                customerName = "Siti Nur Aisyah",
                phone = "0193456789",
                productType = PriceTable.BANNER,
                size = "10ft x 4ft",
                material = "Tarpaulin 380gsm High-Res",
                quantity = 1,
                finishing = "Eyelets 4 corners & ropes",
                fileLink = "https://drive.google.com/karnival-batu-pahat-banner.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 320.00,
                approvalStatus = ApprovalStatus.PENDING,
                paymentType = PaymentType.PENDING,
                depositStatus = DepositStatus.NONE,
                assignedGroup = MachineGroup.LARGE_FORMAT,
                dueDate = "2026-10-23 18:00",
                status = OrderStatus.ON_HOLD,
                duplicateFlag = true,
                holdReason = "Potential duplicate submission detected within 24h (Phone: 0193456789, Banner 10x4)"
            ),

            // 3. Urgent Bulk order awaiting Manager review
            Order(
                orderId = "MP-261022-003",
                createdAt = "2026-10-22 09:15",
                channel = Channel.ONLINE,
                customerName = "Apex Events Enterprise (Mr. Chong)",
                phone = "0167123987",
                productType = PriceTable.OFFSET_BULK,
                size = "A5",
                material = "128gsm Art Paper Full Colour 2-sided",
                quantity = 1000,
                finishing = "Trim to size & shrink wrap",
                fileLink = "https://dropbox.com/apex-event-flyer-oct26.pdf",
                fileVersion = "v1.0",
                urgent = true, // Urgent + Bulk (1000)
                quote = 455.00, // 1000 * 0.35 * 1.30 = 455.00
                approvalStatus = ApprovalStatus.PENDING,
                paymentType = PaymentType.PENDING,
                depositStatus = DepositStatus.NONE,
                assignedGroup = MachineGroup.PHOTOSTAT,
                dueDate = "2026-10-23 12:00",
                status = OrderStatus.QUOTED,
                duplicateFlag = false
            ),

            // 4. Newly Received walk-in order
            Order(
                orderId = "MP-261022-004",
                createdAt = "2026-10-22 09:40",
                channel = Channel.WALK_IN,
                customerName = "Klinik Kesihatan Parit Raja (Pn. Salmah)",
                phone = "0178876543",
                productType = PriceTable.DOC_A4_COLOR,
                size = "A4",
                material = "100gsm Art Paper",
                quantity = 120,
                finishing = "Corner staple left",
                fileLink = "https://storage.mostprinting.com/in/klinik-infografik.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 60.00,
                approvalStatus = ApprovalStatus.PENDING,
                paymentType = PaymentType.INSTITUTIONAL_PO,
                depositStatus = DepositStatus.NONE,
                assignedGroup = MachineGroup.PHOTOSTAT,
                dueDate = "2026-10-23 15:00",
                status = OrderStatus.RECEIVED
            ),

            // 5. File Checked order
            Order(
                orderId = "MP-261022-005",
                createdAt = "2026-10-22 10:00",
                channel = Channel.ONLINE,
                customerName = "Rajan a/l Govindasamy",
                phone = "0112345678",
                productType = PriceTable.BUNTING,
                size = "2ft x 6ft",
                material = "Synthetic Paper + Matt Lamination",
                quantity = 2,
                finishing = "PVC pipe top & bottom with string",
                fileLink = "https://wetransfer.com/rajan-deepavali-bunting.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 120.00,
                approvalStatus = ApprovalStatus.PENDING,
                paymentType = PaymentType.QR,
                depositStatus = DepositStatus.NONE,
                assignedGroup = MachineGroup.LARGE_FORMAT,
                dueDate = "2026-10-24 17:00",
                status = OrderStatus.FILE_CHECKED,
                fileCheckNote = "Resolution 300DPI verified, CMYK profile OK"
            ),

            // 6. Quoted awaiting customer approval
            Order(
                orderId = "MP-261022-006",
                createdAt = "2026-10-22 10:15",
                channel = Channel.ONLINE,
                customerName = "Dapur Bonda Cookies",
                phone = "0135544332",
                productType = PriceTable.LABEL_PACKAGING,
                size = "5cm x 5cm Round",
                material = "Mirrorkote Gloss Sticker",
                quantity = 4,
                finishing = "Kiss-cut sheet",
                fileLink = "https://drive.google.com/dapur-bonda-logo-sticker.ai",
                fileVersion = "v1.0",
                urgent = false,
                quote = 160.00,
                approvalStatus = ApprovalStatus.PENDING,
                paymentType = PaymentType.PENDING,
                depositStatus = DepositStatus.NONE,
                assignedGroup = MachineGroup.LABEL,
                dueDate = "2026-10-24 14:00",
                status = OrderStatus.QUOTED
            ),

            // 7. Approved order (Spec locked, auto released)
            Order(
                orderId = "MP-261022-007",
                createdAt = "2026-10-22 10:30",
                channel = Channel.ONLINE,
                customerName = "Dr. Khairul Anuar (UTHM FKEE)",
                phone = "0199988776",
                productType = PriceTable.DOC_A4_BW,
                size = "A4",
                material = "75gsm PaperOne",
                quantity = 450,
                finishing = "Comb binding with plastic cover",
                fileLink = "https://drive.google.com/lab-module-fkee-sem1.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 45.00,
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-22 10:45",
                paymentType = PaymentType.BANK_TRANSFER,
                depositStatus = DepositStatus.PAID_IN_FULL,
                assignedGroup = MachineGroup.PHOTOSTAT,
                dueDate = "2026-10-23 11:00",
                status = OrderStatus.RELEASED
            ),

            // 8. Released job in queue for Large Format
            Order(
                orderId = "MP-261022-008",
                createdAt = "2026-10-22 10:50",
                channel = Channel.WALK_IN,
                customerName = "Restoran Seri Wangsa",
                phone = "0142233445",
                productType = PriceTable.BANNER,
                size = "20ft x 4ft",
                material = "Tarpaulin 380gsm Heavy Duty",
                quantity = 1,
                finishing = "Fold hem with eyelets every 2ft",
                fileLink = "https://drive.google.com/seri-wangsa-signage-v1.pdf",
                fileVersion = "v1.0",
                urgent = true,
                quote = 832.00, // 80 sqft * 8 * 1.30 = 832.00
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-22 11:10",
                paymentType = PaymentType.QR,
                depositStatus = DepositStatus.FIFTY_PERCENT,
                assignedGroup = MachineGroup.LARGE_FORMAT,
                dueDate = "2026-10-23 10:00",
                status = OrderStatus.RELEASED
            ),

            // 9. In Production (Photostat)
            Order(
                orderId = "MP-261022-009",
                createdAt = "2026-10-22 11:00",
                channel = Channel.ONLINE,
                customerName = "Cikgu Farah (SMK Dato Sulaiman)",
                phone = "0123344556",
                productType = PriceTable.DOC_A4_BW,
                size = "A4",
                material = "80gsm Simili",
                quantity = 250,
                finishing = "2 Hole punch left",
                fileLink = "https://drive.google.com/exam-paper-trial-spm.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 25.00,
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-22 11:15",
                paymentType = PaymentType.CASH,
                depositStatus = DepositStatus.PAID_IN_FULL,
                assignedGroup = MachineGroup.PHOTOSTAT,
                dueDate = "2026-10-23 16:00",
                status = OrderStatus.IN_PRODUCTION
            ),

            // 10. Completed but UNPAID -> Payment Gate test!
            Order(
                orderId = "MP-261022-010",
                createdAt = "2026-10-21 14:00",
                channel = Channel.WALK_IN,
                customerName = "Tan Ah Seng",
                phone = "0165566778",
                productType = PriceTable.THESIS_HARDBOUND,
                size = "A4",
                material = "80gsm + Maroon Cover",
                quantity = 2,
                finishing = "Hardbound Gold Emboss",
                fileLink = "https://drive.google.com/tan-masters-thesis.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 50.00,
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-21 14:30",
                paymentType = PaymentType.PENDING,
                depositStatus = DepositStatus.NONE, // UNPAID
                assignedGroup = MachineGroup.THESIS,
                dueDate = "2026-10-22 17:00",
                status = OrderStatus.COMPLETED // Handover BLOCKED by rule 9!
            ),

            // 11. Completed & PAID IN FULL -> Ready for Handover + WhatsApp ready notice
            Order(
                orderId = "MP-261022-011",
                createdAt = "2026-10-21 15:30",
                channel = Channel.ONLINE,
                customerName = "Persatuan Belia Bakri",
                phone = "0187766554",
                productType = PriceTable.BUNTING,
                size = "2ft x 6ft",
                material = "Synthetic Paper",
                quantity = 3,
                finishing = "Tripod stand included",
                fileLink = "https://drive.google.com/belia-bakri-program.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 180.00,
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-21 16:00",
                paymentType = PaymentType.QR,
                depositStatus = DepositStatus.PAID_IN_FULL, // FULLY PAID
                assignedGroup = MachineGroup.LARGE_FORMAT,
                dueDate = "2026-10-22 15:00",
                status = OrderStatus.COMPLETED
            ),

            // 12. Handed Over order (Historical finished)
            Order(
                orderId = "MP-261021-012",
                createdAt = "2026-10-21 08:00",
                channel = Channel.WALK_IN,
                customerName = "Ustaz Zakaria (Masjid Jamek)",
                phone = "0197711223",
                productType = PriceTable.DOC_A4_COLOR,
                size = "A4",
                material = "120gsm Art Paper",
                quantity = 80,
                finishing = "Saddle stitch booklet",
                fileLink = "https://drive.google.com/masjid-buletin-okt.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 40.00,
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-21 08:30",
                paymentType = PaymentType.CASH,
                depositStatus = DepositStatus.PAID_IN_FULL,
                assignedGroup = MachineGroup.PHOTOSTAT,
                dueDate = "2026-10-21 17:00",
                status = OrderStatus.HANDED_OVER
            ),

            // 13. Rework order (Audit tracking with reason code)
            Order(
                orderId = "MP-261022-013",
                createdAt = "2026-10-22 08:30",
                channel = Channel.ONLINE,
                customerName = "Zainal Abidin (Honey Bee Farm)",
                phone = "0134499887",
                productType = PriceTable.LABEL_PACKAGING,
                size = "6cm x 4cm Oval",
                material = "Transparent Waterproof Sticker",
                quantity = 3,
                finishing = "Die cut sheets",
                fileLink = "https://drive.google.com/pure-honey-label.pdf",
                fileVersion = "v1.0",
                urgent = false,
                quote = 120.00,
                approvalStatus = ApprovalStatus.APPROVED,
                approvedAt = "2026-10-22 09:00",
                paymentType = PaymentType.QR,
                depositStatus = DepositStatus.PAID_IN_FULL,
                assignedGroup = MachineGroup.LABEL,
                dueDate = "2026-10-23 17:00",
                status = OrderStatus.REWORK,
                reworkReason = "Machine fault",
                holdReason = "Printhead streak on magenta channel; head cleaned & re-running"
            )
        )
    }

    fun getInitialEvents(): List<JobEvent> {
        return listOf(
            JobEvent("EVT-001", "MP-261020-001", OrderStatus.RECEIVED, UserRole.CUSTOMER, "2026-10-20 09:30", null, "Submitted via Online Portal"),
            JobEvent("EVT-002", "MP-261020-001", OrderStatus.FILE_CHECKED, UserRole.COUNTER_STAFF, "2026-10-20 10:15", null, "Preliminary margins verified"),
            JobEvent("EVT-003", "MP-261020-001", OrderStatus.APPROVED, UserRole.CUSTOMER, "2026-10-20 11:00", null, "Approved by customer online"),
            JobEvent("EVT-004", "MP-261020-001", OrderStatus.RELEASED, UserRole.COUNTER_STAFF, "2026-10-20 11:01", null, "Auto-released to Thesis Group"),
            JobEvent("EVT-005", "MP-261020-001", OrderStatus.IN_PRODUCTION, UserRole.OPERATOR_DESIGNER, "2026-10-21 09:00", null, "Binding assembly started"),

            JobEvent("EVT-006", "MP-261022-002", OrderStatus.RECEIVED, UserRole.CUSTOMER, "2026-10-22 08:45", null, "Order submitted"),
            JobEvent("EVT-007", "MP-261022-002", OrderStatus.ON_HOLD, UserRole.COUNTER_STAFF, "2026-10-22 08:46", null, "System auto duplicate screening matched 0193456789"),

            JobEvent("EVT-008", "MP-261022-003", OrderStatus.RECEIVED, UserRole.CUSTOMER, "2026-10-22 09:15", null, "Bulk + Urgent request"),
            JobEvent("EVT-009", "MP-261022-003", OrderStatus.QUOTED, UserRole.COUNTER_STAFF, "2026-10-22 09:20", null, "Standard formula applied (+30% urgent)"),

            JobEvent("EVT-010", "MP-261022-010", OrderStatus.COMPLETED, UserRole.OPERATOR_DESIGNER, "2026-10-22 11:00", null, "Production done. Pending payment at counter"),
            JobEvent("EVT-011", "MP-261022-011", OrderStatus.COMPLETED, UserRole.OPERATOR_DESIGNER, "2026-10-22 11:30", null, "All 3 buntings packed with tripod stands"),

            JobEvent("EVT-012", "MP-261022-013", OrderStatus.IN_PRODUCTION, UserRole.OPERATOR_DESIGNER, "2026-10-22 09:30", null, "Sticker printing started"),
            JobEvent("EVT-013", "MP-261022-013", OrderStatus.REWORK, UserRole.OPERATOR_DESIGNER, "2026-10-22 10:15", "Machine fault", "Streaking on magenta channel. Printhead cleaned")
        )
    }

    val demoScenarios = listOf(
        DemoScenario(
            id = "S1",
            title = "S1: Standard Online Order & Auto-Quote",
            subtitle = "Automatic ID, rule quote calculation, zero manual pricing error",
            recommendedRole = UserRole.CUSTOMER,
            instructions = listOf(
                "Switch to Customer role.",
                "Tap 'New Order' button on Home.",
                "Select 'Document A4 B&W', enter Qty = 100, notice live quote RM 10.00.",
                "Toggle 'Urgent (+30%)' to see quote become RM 13.00.",
                "Tap 'Submit Order' -> unique ID MP-YYMMDD-XXX is generated immediately."
            )
        ),
        DemoScenario(
            id = "S2",
            title = "S2: Duplicate Screening at Intake",
            subtitle = "Second order with same phone+product within 24h triggers On Hold",
            recommendedRole = UserRole.COUNTER_STAFF,
            instructions = listOf(
                "Switch to Counter Staff role.",
                "Open 'Duplicates' tab (Order MP-261022-002 is flagged On Hold).",
                "Review duplicate warning alert with customer details.",
                "Tap 'Confirm as Separate Order' to release hold, or 'Cancel Duplicate' to log resolution."
            ),
            targetOrderId = "MP-261022-002"
        ),
        DemoScenario(
            id = "S3",
            title = "S3: Banner File Correction & Approval Lock",
            subtitle = "Counter staff records file fix; approval locks specifications read-only",
            recommendedRole = UserRole.COUNTER_STAFF,
            instructions = listOf(
                "Switch to Counter Staff role -> Orders list.",
                "Select Order MP-261022-005 (Bunting).",
                "Tap 'Record File Check' -> choose 'Customer re-uploaded corrected artwork' (increments to v2.0).",
                "Switch to Customer -> Approval tab, tap 'Approve Job'.",
                "Observe specs and fileVersion are now LOCKED (read-only) and job auto-released."
            ),
            targetOrderId = "MP-261022-005"
        ),
        DemoScenario(
            id = "S4",
            title = "S4: Urgent Bulk Order Manager Override",
            subtitle = "Orders with Qty >= 500 or Urgent route to Production Manager capacity queue",
            recommendedRole = UserRole.PRODUCTION_MANAGER,
            instructions = listOf(
                "Switch to Production Manager role -> 'Manager Queue' tab.",
                "Select Order MP-261022-003 (Urgent 1,000 flyers).",
                "Review Machine Capacity bar chart and current shop load.",
                "Enter quote override (e.g. RM 400.00) with reason 'Loyalty corporate discount'.",
                "Tap 'Approve & Release' -> assigned to Photostat group with new price."
            ),
            targetOrderId = "MP-261022-003"
        ),
        DemoScenario(
            id = "S5",
            title = "S5: Operator One-Tap Status & Audit Trail",
            subtitle = "Operator moves ticket through In Production to Done with full timestamping",
            recommendedRole = UserRole.OPERATOR_DESIGNER,
            instructions = listOf(
                "Switch to Operator/Designer role -> 'My Jobs' tab.",
                "Find Order MP-261022-008 or MP-261022-009.",
                "Tap 'Start Production' -> status updates in real time to In Production.",
                "Tap 'Mark Completed' -> updates to Completed.",
                "Check Order Detail -> full Job History shows exact timestamps and operator role."
            ),
            targetOrderId = "MP-261022-008"
        ),
        DemoScenario(
            id = "S6",
            title = "S6: Customer Tracking, Delay & WhatsApp Notice",
            subtitle = "Self-service tracking by ID + last 4 digits phone, pre-composed WhatsApp notice",
            recommendedRole = UserRole.COUNTER_STAFF,
            instructions = listOf(
                "Switch to Counter Staff -> Orders list -> MP-261022-011 (Completed).",
                "Tap 'Prepare WhatsApp Notice' -> review pre-composed message with pickup ready status.",
                "Or select MP-261020-001 (Overdue), tap 'Send Delay Notice' with revised due date.",
                "Switch to Customer -> 'Track' tab, enter 'MP-261020-001' and phone '4561' to view live status."
            ),
            targetOrderId = "MP-261020-001"
        )
    )
}
