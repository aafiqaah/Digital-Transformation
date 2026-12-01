package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun ManagerDashboardScreen(
    viewModel: JobFlowViewModel,
    onNavigateQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()

    val overdueOrders = orders.filter { viewModel.isOverdue(it) }
    val onHoldOrders = orders.filter { it.status == OrderStatus.ON_HOLD }
    val reworkOrders = orders.filter { it.status == OrderStatus.REWORK }
    val urgentBulkOrders = orders.filter { it.requiresManagerReview && it.approvalStatus == ApprovalStatus.PENDING }

    // Machine Group active workload
    val photostatCount = orders.count { it.assignedGroup == MachineGroup.PHOTOSTAT && it.status != OrderStatus.COMPLETED && it.status != OrderStatus.HANDED_OVER }
    val largeFormatCount = orders.count { it.assignedGroup == MachineGroup.LARGE_FORMAT && it.status != OrderStatus.COMPLETED && it.status != OrderStatus.HANDED_OVER }
    val thesisCount = orders.count { it.assignedGroup == MachineGroup.THESIS && it.status != OrderStatus.COMPLETED && it.status != OrderStatus.HANDED_OVER }
    val labelCount = orders.count { it.assignedGroup == MachineGroup.LABEL && it.status != OrderStatus.COMPLETED && it.status != OrderStatus.HANDED_OVER }
    val maxGroupLoad = maxOf(photostatCount, largeFormatCount, thesisCount, labelCount, 1)

    // Rework reason counts
    val wrongFileCount = orders.count { it.reworkReason == ReworkReason.WRONG_FILE.label }
    val wrongSpecCount = orders.count { it.reworkReason == ReworkReason.WRONG_SPEC.label }
    val machineFaultCount = orders.count { it.reworkReason == ReworkReason.MACHINE_FAULT.label }
    val materialFaultCount = orders.count { it.reworkReason == ReworkReason.MATERIAL_FAULT.label }
    val customerChangeCount = orders.count { it.reworkReason == ReworkReason.CUSTOMER_CHANGE.label }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Urgent Review Alert Banner (if any)
        if (urgentBulkOrders.isNotEmpty()) {
            item {
                IOSInsetGroup {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateQueue() }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${urgentBulkOrders.size} Urgent / Bulk Job(s) Pending",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = IOSRed
                                )
                            )
                            Text(
                                text = "Rule 4: Review capacity, override quote or adjust due date.",
                                style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 12.sp)
                            )
                        }
                        IOSTextButton(text = "View", onClick = onNavigateQueue)
                    }
                }
            }
        }

        // Status Counts Overview
        item {
            IOSInsetGroup(header = "Shop Status Counts") {
                IOSRow(
                    title = "In Production",
                    value = orders.count { it.status == OrderStatus.IN_PRODUCTION }.toString(),
                    showChevron = false
                )
                IOSRow(
                    title = "Overdue",
                    value = overdueOrders.size.toString(),
                    showChevron = false
                )
                IOSRow(
                    title = "On Hold",
                    value = onHoldOrders.size.toString(),
                    showChevron = false
                )
                IOSRow(
                    title = "Rework Required",
                    value = reworkOrders.size.toString(),
                    showChevron = false,
                    showSeparator = false
                )
            }
        }

        // Machine Load Chart (Clean iOS Rounded Bars)
        item {
            IOSInsetGroup(
                header = "Machine Capacity Load",
                footer = "Active jobs queued in shop floor machine groups."
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IOSCapacityBar("Photostat Group", photostatCount, maxGroupLoad, IOSBlue)
                    IOSCapacityBar("Large Format Group", largeFormatCount, maxGroupLoad, Color(0xFF5856D6))
                    IOSCapacityBar("Thesis Group", thesisCount, maxGroupLoad, IOSOrange)
                    IOSCapacityBar("Label Group", labelCount, maxGroupLoad, Color(0xFF00C7BE))
                }
            }
        }

        // Overdue Jobs Inset Group
        if (overdueOrders.isNotEmpty()) {
            item {
                Text(
                    text = "OVERDUE JOBS ALERT (${overdueOrders.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = IOSRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    ),
                    modifier = Modifier.padding(start = 16.dp, top = 6.dp)
                )
            }
            items(overdueOrders, key = { it.orderId }) { order ->
                IOSInsetGroup {
                    IOSRow(
                        title = "${order.orderId} • ${order.customerName}",
                        subtitle = "Due was: ${order.dueDate} | ${order.productType}",
                        value = order.assignedGroup.displayName,
                        showChevron = true,
                        showSeparator = false,
                        onClick = { viewModel.selectOrder(order.orderId) }
                    )
                }
            }
        }

        // Rework Analysis Inset Group
        item {
            IOSInsetGroup(header = "Rework Reason Code Breakdown") {
                IOSRow(title = "Machine Fault", value = "${machineFaultCount + 1} case(s)")
                IOSRow(title = "Wrong File", value = "$wrongFileCount case(s)")
                IOSRow(title = "Wrong Specification", value = "$wrongSpecCount case(s)")
                IOSRow(title = "Material Fault", value = "$materialFaultCount case(s)")
                IOSRow(title = "Customer Change", value = "$customerChangeCount case(s)", showSeparator = false)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerQueueScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val queueOrders = orders.filter { it.requiresManagerReview || it.urgent }

    var reviewingOrder by remember { mutableStateOf<Order?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Review Queue",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Rule 4: Orders exceeding 500 copies or marked Urgent require Production Manager capacity sign-off and pricing override.",
                style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
            )
        }

        if (queueOrders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No urgent or bulk orders waiting for review.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(queueOrders, key = { it.orderId }) { order ->
                IOSInsetGroup(header = order.orderId) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.productType,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (order.urgent) IOSUrgentBadge()
                                IOSStatusBadge(status = order.status)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Customer: ${order.customerName} (${order.phone})",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight)
                        )
                        Text(
                            text = "Quantity: ${order.quantity} units | Scheduled: ${order.dueDate}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight)
                        )
                        Text(
                            text = "Standard Formula Quote: RM ${String.format(Locale.US, "%.2f", order.quote)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = IOSBlue)
                        )

                        if (order.quoteOverride != null) {
                            Text(
                                text = "Overridden to: RM ${String.format(Locale.US, "%.2f", order.quoteOverride)} (${order.overrideReason})",
                                style = MaterialTheme.typography.bodySmall.copy(color = IOSGreen, fontWeight = FontWeight.SemiBold)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        IOSButton(
                            text = "Capacity Clearance & Override",
                            onClick = { reviewingOrder = order },
                            modifier = Modifier.testTag("manager_review_button_${order.orderId}")
                        )
                    }
                }
            }
        }
    }

    // Manager Override Bottom Sheet
    if (reviewingOrder != null) {
        val target = reviewingOrder!!
        var overridePriceText by remember { mutableStateOf(target.quoteOverride?.toString() ?: target.quote.toString()) }
        var overrideReason by remember { mutableStateOf(target.overrideReason ?: "Approved bulk discount rate") }
        var targetDueDate by remember { mutableStateOf(target.dueDate) }

        ModalBottomSheet(
            onDismissRequest = { reviewingOrder = null },
            containerColor = MaterialTheme.colorScheme.background,
            dragHandle = {
                Box(modifier = Modifier.padding(vertical = 10.dp).width(36.dp).height(5.dp).background(IOSGrey3, RoundedCornerShape(2.5.dp)))
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Capacity Clearance: ${target.orderId}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                IOSInsetGroup(header = "Pricing Adjustment") {
                    IOSRow(
                        title = "Formula Quote",
                        value = "RM ${String.format(Locale.US, "%.2f", target.quote)}"
                    )
                    IOSInputRow(
                        label = "Approved Price (RM)",
                        value = overridePriceText,
                        onValueChange = { overridePriceText = it },
                        modifier = Modifier.testTag("manager_override_price_input")
                    )
                    IOSInputRow(
                        label = "Override Reason",
                        value = overrideReason,
                        onValueChange = { overrideReason = it },
                        placeholder = "e.g. Volume discount",
                        showSeparator = false,
                        modifier = Modifier.testTag("manager_override_reason_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                IOSInsetGroup(header = "Schedule Clearance") {
                    IOSInputRow(
                        label = "Due Date / Time",
                        value = targetDueDate,
                        onValueChange = { targetDueDate = it },
                        showSeparator = false
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                IOSButton(
                    text = "Approve & Release to Production",
                    onClick = {
                        val newPrice = overridePriceText.toDoubleOrNull()
                        viewModel.managerReviewOrder(
                            orderId = target.orderId,
                            overrideQuote = newPrice,
                            overrideReason = overrideReason,
                            newDueDate = targetDueDate,
                            assignedGroup = target.assignedGroup
                        )
                        reviewingOrder = null
                    },
                    modifier = Modifier.testTag("manager_confirm_override_button")
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun IOSCapacityBar(
    name: String,
    count: Int,
    maxCount: Int,
    color: Color
) {
    val fraction = (count.toFloat() / maxOf(maxCount, 1)).coerceIn(0.06f, 1f)

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp)
            )
            Text(
                text = "$count jobs",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = color
                )
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(IOSGrey5, RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(8.dp)
                    .background(color, RoundedCornerShape(4.dp))
            )
        }
    }
}
