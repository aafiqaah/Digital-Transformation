package com.example

import com.example.data.JobFlowRepository
import com.example.data.PriceTable
import com.example.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ExampleUnitTest {

    private lateinit var repository: JobFlowRepository

    @Before
    fun setup() {
        repository = JobFlowRepository()
        repository.resetDemoData()
    }

    @Test
    fun testPriceTableCalculation() {
        // Document A4 B&W 100 pages = RM 10.00
        val bwQuote = PriceTable.calculateQuote(PriceTable.DOC_A4_BW, 100, "A4", urgent = false)
        assertEquals(10.00, bwQuote, 0.01)

        // Urgent (+30%) Document A4 B&W 100 pages = RM 13.00
        val urgentQuote = PriceTable.calculateQuote(PriceTable.DOC_A4_BW, 100, "A4", urgent = true)
        assertEquals(13.00, urgentQuote, 0.01)

        // Thesis hardbound 3 books = RM 75.00
        val thesisQuote = PriceTable.calculateQuote(PriceTable.THESIS_HARDBOUND, 3, "A4", urgent = false)
        assertEquals(75.00, thesisQuote, 0.01)

        // Banner 10ft x 4ft = 40 sqft * 8 = RM 320.00
        val bannerQuote = PriceTable.calculateQuote(PriceTable.BANNER, 1, "10ft x 4ft", urgent = false)
        assertEquals(320.00, bannerQuote, 0.01)
    }

    @Test
    fun testAutoOrderIdGeneration() {
        val nextId = repository.generateNextOrderId()
        assertTrue(nextId.startsWith("MP-"))
        assertEquals(13, nextId.length) // e.g. MP-261022-001 (13 chars)
    }

    @Test
    fun testDuplicateScreeningRule() {
        // Submit an order
        val (firstOrder, isDup1) = repository.submitNewOrder(
            customerName = "Amirul Hakim",
            phone = "0179998888",
            channel = Channel.ONLINE,
            productType = PriceTable.DOC_A4_BW,
            size = "A4",
            material = "80gsm",
            quantity = 50,
            finishing = "Staple",
            fileLink = "https://drive.google.com/amirul-notes.pdf"
        )
        assertFalse(isDup1)
        assertEquals(OrderStatus.RECEIVED, firstOrder.status)

        // Submit exact duplicate within 24 hours
        val (secondOrder, isDup2) = repository.submitNewOrder(
            customerName = "Amirul Hakim",
            phone = "0179998888",
            channel = Channel.ONLINE,
            productType = PriceTable.DOC_A4_BW,
            size = "A4",
            material = "80gsm",
            quantity = 50,
            finishing = "Staple",
            fileLink = "https://drive.google.com/amirul-notes.pdf"
        )
        assertTrue(isDup2)
        assertEquals(OrderStatus.ON_HOLD, secondOrder.status)
        assertTrue(secondOrder.duplicateFlag)
        assertNotNull(secondOrder.holdReason)
    }

    @Test
    fun testApprovalLockAndAutoRelease() {
        // Target an unapproved order
        val (order, _) = repository.submitNewOrder(
            customerName = "Lee Wei Keat",
            phone = "0123344111",
            channel = Channel.ONLINE,
            productType = PriceTable.BANNER,
            size = "10ft x 4ft",
            material = "Tarpaulin",
            quantity = 1,
            finishing = "Eyelets",
            fileLink = "https://drive.google.com/lee-banner.pdf"
        )

        // Approve it
        repository.approveOrder(order.orderId, UserRole.CUSTOMER)
        val approved = repository.getOrder(order.orderId)
        assertNotNull(approved)
        assertEquals(ApprovalStatus.APPROVED, approved!!.approvalStatus)
        assertEquals(OrderStatus.RELEASED, approved.status)
        assertEquals(MachineGroup.LARGE_FORMAT, approved.assignedGroup)
        assertTrue(approved.isSpecLocked)

        // Verify JobEvent logged
        val events = repository.getEventsForOrder(order.orderId)
        assertTrue(events.any { it.status == OrderStatus.APPROVED })
        assertTrue(events.any { it.status == OrderStatus.RELEASED })
    }

    @Test
    fun testPaymentGateBlocksHandover() {
        // Order MP-261022-010 is completed but depositStatus = NONE (unpaid)
        val unpaidOrder = repository.getOrder("MP-261022-010")
        assertNotNull(unpaidOrder)
        assertEquals(OrderStatus.COMPLETED, unpaidOrder!!.status)
        assertFalse(unpaidOrder.isHandoverAllowed)

        // Attempt Handover should be blocked!
        val handoverResult = repository.updateOrderStatus(
            orderId = "MP-261022-010",
            newStatus = OrderStatus.HANDED_OVER,
            role = UserRole.COUNTER_STAFF
        )
        assertFalse(handoverResult)

        // Now record payment
        repository.recordPayment(
            orderId = "MP-261022-010",
            paymentType = PaymentType.QR,
            depositStatus = DepositStatus.PAID_IN_FULL,
            role = UserRole.ACCOUNTANT
        )
        val paidOrder = repository.getOrder("MP-261022-010")
        assertTrue(paidOrder!!.isHandoverAllowed)

        // Now handover succeeds!
        val handoverResult2 = repository.updateOrderStatus(
            orderId = "MP-261022-010",
            newStatus = OrderStatus.HANDED_OVER,
            role = UserRole.COUNTER_STAFF
        )
        assertTrue(handoverResult2)
        assertEquals(OrderStatus.HANDED_OVER, repository.getOrder("MP-261022-010")!!.status)
    }

    @Test
    fun testCustomerTrackingLookup() {
        // Order MP-261020-001 has phone 0127894561 (ends in 4561)
        val found = repository.findOrderByTracking("MP-261020-001", "4561")
        assertNotNull(found)
        assertEquals("Muhammad Hafiz Bin Razak", found!!.customerName)

        // Wrong last 4 digits should fail
        val notFound = repository.findOrderByTracking("MP-261020-001", "9999")
        assertNull(notFound)
    }
}
