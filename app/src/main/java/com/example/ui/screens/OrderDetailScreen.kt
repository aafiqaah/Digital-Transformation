package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.JobFlowViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun OrderDetailScreen(
    orderId: String,
    viewModel: JobFlowViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val events by viewModel.events.collectAsState()

    val order = orders.find { it.orderId == orderId }
    val orderEvents = events.filter { it.orderId == orderId }

    if (order == null) {
        IOSInsetGroup(modifier = modifier.padding(16.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Order not found.", color = IOSTextSecondaryLight)
                Spacer(modifier = Modifier.height(10.dp))
                IOSTextButton(text = "< Back", onClick = onBack)
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Large Title
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = order.orderId,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = "Single Shared Job Record • Channel: ${order.channel.label}",
                    style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
                )
            }
        }

        // Status & Assignment Inset Group
        item {
            IOSInsetGroup(header = "Status & Floor Assignment") {
                IOSRow(
                    title = "Production Status",
                    value = order.status.displayName
                )
                IOSRow(
                    title = "Machine Group",
                    value = order.assignedGroup.displayName
                )
                IOSRow(
                    title = "Scheduled Due",
                    value = order.dueDate,
                    showSeparator = false
                )
            }
        }

        // Rule 5: Specification Lock Card
        item {
            IOSInsetGroup(
                header = "Rule 5: Approval Lock",
                footer = if (order.isSpecLocked) {
                    "Approved at ${order.approvedAt ?: "intake"}. Locked read-only. Any alteration creates version ${order.fileVersion.replace("1.0", "2.0")} and requires re-approval."
                } else {
                    "Specification is pending approval. Counter or customer must approve before floor release."
                }
            ) {
                IOSRow(
                    title = "Lock State",
                    value = if (order.isSpecLocked) "LOCKED (Read-only)" else "UNLOCKED (Pending)",
                    showSeparator = false
                )
            }
        }

        // Job Specification Inset Group
        item {
            IOSInsetGroup(header = "Specification & Files") {
                IOSRow(title = "Customer", value = "${order.customerName} (${order.phone})")
                IOSRow(title = "Product", value = order.productType)
                IOSRow(title = "Size", value = order.size)
                IOSRow(title = "Quantity", value = "${order.quantity} units")
                IOSRow(title = "Material", value = order.material)
                IOSRow(title = "Finishing", value = order.finishing)
                IOSRow(title = "Artwork Version", value = order.fileVersion)
                IOSRow(title = "File Link", subtitle = order.fileLink, showSeparator = order.fileCheckNote != null)
                if (order.fileCheckNote != null) {
                    IOSRow(title = "File Check Log", subtitle = order.fileCheckNote, showSeparator = false)
                }
            }
        }

        // Pricing & Payment Gate Inset Group
        item {
            IOSInsetGroup(header = "Rule 9: Payment Gate & Ledger") {
                IOSRow(title = "Formula Quote", value = "RM ${String.format(Locale.US, "%.2f", order.quote)}")
                if (order.quoteOverride != null) {
                    IOSRow(title = "Manager Override", value = "RM ${String.format(Locale.US, "%.2f", order.quoteOverride)} (${order.overrideReason})")
                }
                IOSRow(title = "Final Total", value = "RM ${String.format(Locale.US, "%.2f", order.finalPrice)}")
                IOSRow(title = "Payment Method", value = order.paymentType.label)
                IOSRow(title = "Deposit Settlement", value = order.depositStatus.label)
                IOSRow(
                    title = "Handover Clearance",
                    value = if (order.isHandoverAllowed) "CLEARED" else "BLOCKED (Unpaid)",
                    showSeparator = false
                )
            }
        }

        // Primary Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!order.isSpecLocked) {
                    IOSButton(
                        text = "Approve Specifications & Lock",
                        onClick = { viewModel.approveOrder(order.orderId) }
                    )
                }

                IOSButton(
                    text = "Prepare WhatsApp Notice",
                    onClick = { viewModel.openWhatsAppDialog(order, isDelay = viewModel.isOverdue(order)) }
                )
            }
        }

        // Audit History Section Header
        item {
            Text(
                text = "AUDIT HISTORY (${orderEvents.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = IOSTextSecondaryLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.5.sp
                ),
                modifier = Modifier.padding(start = 16.dp, top = 6.dp)
            )
        }

        if (orderEvents.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("No history recorded yet.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(orderEvents, key = { it.eventId }) { event ->
                IOSInsetGroup {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        JobTimelineRow(
                            event = event,
                            isFirst = event == orderEvents.firstOrNull(),
                            isLast = event == orderEvents.lastOrNull()
                        )
                    }
                }
            }
        }
    }
}
