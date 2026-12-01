package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.JobFlowViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountantPaymentsScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }
    var recordingPaymentOrder by remember { mutableStateOf<Order?>(null) }

    val filterOptions = listOf("All", "Blocked", "Unpaid", "Paid")

    val filteredOrders = orders.filter { order ->
        when (selectedFilter) {
            "Blocked" -> order.status == OrderStatus.COMPLETED && !order.isHandoverAllowed
            "Unpaid" -> order.depositStatus == DepositStatus.NONE && order.paymentType != PaymentType.INSTITUTIONAL_PO
            "Paid" -> order.depositStatus == DepositStatus.PAID_IN_FULL || order.paymentType == PaymentType.INSTITUTIONAL_PO
            else -> true
        }
    }

    val totalReceivable = orders.filter { it.depositStatus != DepositStatus.PAID_IN_FULL && it.paymentType != PaymentType.INSTITUTIONAL_PO }
        .sumOf {
            if (it.depositStatus == DepositStatus.FIFTY_PERCENT) it.finalPrice * 0.5 else it.finalPrice
        }

    val blockedCount = orders.count { it.status == OrderStatus.COMPLETED && !it.isHandoverAllowed }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Payments",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Rule 9: Payment Gate. Handover is blocked unless status is Paid in Full or Institutional LO/PO.",
                style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
            )
        }

        // Ledger Financial Overview Inset Group
        item {
            IOSInsetGroup(header = "Financial Overview") {
                IOSRow(
                    title = "Outstanding Receivables",
                    value = "RM ${String.format(Locale.US, "%.2f", totalReceivable)}"
                )
                IOSRow(
                    title = "Handover Blocked Jobs",
                    value = "$blockedCount jobs",
                    subtitle = if (blockedCount > 0) "Require payment settlement to release" else null,
                    showSeparator = false
                )
            }
        }

        // Segmented Control Filter
        item {
            IOSSegmentedControl(
                items = filterOptions,
                selectedItem = selectedFilter,
                onItemSelected = { selectedFilter = it },
                labelProvider = { it },
                modifier = Modifier.testTag("filter_unpaid_completed")
            )
        }

        // Orders List
        if (filteredOrders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No orders match this payment filter.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(filteredOrders, key = { it.orderId }) { order ->
                val isBlocked = order.status == OrderStatus.COMPLETED && !order.isHandoverAllowed
                IOSInsetGroup {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectOrder(order.orderId) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.orderId,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IOSPaymentBadge(depositStatus = order.depositStatus, paymentType = order.paymentType)
                                IOSStatusBadge(status = order.status)
                            }
                        }

                        if (isBlocked) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Handover Blocked: Settle balance to release",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = IOSRed,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${order.customerName} • ${order.productType} (${order.quantity} units)",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "RM ${String.format(Locale.US, "%.2f", order.finalPrice)}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = IOSBlue
                                    )
                                )
                                if (order.quoteOverride != null) {
                                    Text(
                                        text = "Discount: ${order.overrideReason}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = IOSGreen, fontSize = 11.sp)
                                    )
                                }
                            }

                            IOSTextButton(
                                text = "Update Payment",
                                onClick = { recordingPaymentOrder = order },
                                fontSize = 14,
                                modifier = Modifier.testTag("record_payment_button_${order.orderId}")
                            )
                        }
                    }
                }
            }
        }
    }

    // iOS Payment Record Bottom Sheet
    if (recordingPaymentOrder != null) {
        val target = recordingPaymentOrder!!
        var selectedPayType by remember { mutableStateOf(target.paymentType) }
        var selectedDeposit by remember { mutableStateOf(target.depositStatus) }

        ModalBottomSheet(
            onDismissRequest = { recordingPaymentOrder = null },
            containerColor = MaterialTheme.colorScheme.background,
            dragHandle = {
                Box(modifier = Modifier.padding(vertical = 10.dp).width(36.dp).height(5.dp).background(IOSGrey3, RoundedCornerShape(2.5.dp)))
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Record Payment: ${target.orderId}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                IOSInsetGroup(header = "Payment Method") {
                    PaymentType.values().forEachIndexed { idx, pt ->
                        IOSRow(
                            title = pt.label,
                            showSeparator = idx < PaymentType.values().size - 1,
                            icon = if (selectedPayType == pt) Icons.Default.Check else null,
                            onClick = { selectedPayType = pt }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                IOSInsetGroup(header = "Settlement Clearance") {
                    DepositStatus.values().forEachIndexed { idx, ds ->
                        IOSRow(
                            title = ds.label,
                            showSeparator = idx < DepositStatus.values().size - 1,
                            icon = if (selectedDeposit == ds) Icons.Default.Check else null,
                            onClick = { selectedDeposit = ds }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                IOSButton(
                    text = "Save Payment & Update Gate",
                    onClick = {
                        viewModel.recordPayment(
                            orderId = target.orderId,
                            paymentType = selectedPayType,
                            depositStatus = selectedDeposit
                        )
                        recordingPaymentOrder = null
                    },
                    modifier = Modifier.testTag("confirm_payment_dialog_button")
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
