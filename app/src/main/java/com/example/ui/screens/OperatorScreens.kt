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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperatorJobsScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val selectedGroup by viewModel.selectedMachineGroup.collectAsState()

    var reworkOrderTarget by remember { mutableStateOf<Order?>(null) }

    val groupOrders = orders
        .filter { it.assignedGroup == selectedGroup && it.status != OrderStatus.HANDED_OVER }
        .sortedWith(compareBy({ !viewModel.isOverdue(it) }, { it.dueDate }))

    val machineGroups = listOf(
        MachineGroup.PHOTOSTAT,
        MachineGroup.LARGE_FORMAT,
        MachineGroup.THESIS,
        MachineGroup.LABEL
    )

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
                text = "Floor Tickets",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // iOS Segmented Control for Machine Groups
        item {
            IOSSegmentedControl(
                items = machineGroups,
                selectedItem = selectedGroup,
                onItemSelected = { viewModel.setSelectedMachineGroup(it) },
                labelProvider = {
                    when (it) {
                        MachineGroup.PHOTOSTAT -> "Photostat"
                        MachineGroup.LARGE_FORMAT -> "Large"
                        MachineGroup.THESIS -> "Thesis"
                        MachineGroup.LABEL -> "Labels"
                        else -> "Other"
                    }
                }
            )
        }

        if (groupOrders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No active tickets in ${selectedGroup.displayName}.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(groupOrders, key = { it.orderId }) { order ->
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
                                if (viewModel.isOverdue(order)) IOSOverdueBadge()
                                IOSStatusBadge(status = order.status)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Spec: ${order.size} • ${order.material} • ${order.finishing}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
                        )
                        Text(
                            text = "Artwork: ${order.fileVersion} (Approved) | Due: ${order.dueDate}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (viewModel.isOverdue(order)) IOSRed else IOSBlue,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        )

                        if (order.status == OrderStatus.REWORK && order.reworkReason != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = IOSRed.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Rework Active: ${order.reworkReason}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = IOSRed,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }

                        // Big iOS One-Tap Buttons
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            when (order.status) {
                                OrderStatus.RELEASED, OrderStatus.APPROVED -> {
                                    IOSButton(
                                        text = "Start Production",
                                        onClick = { viewModel.updateOrderStatus(order.orderId, OrderStatus.IN_PRODUCTION) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("operator_start_button_${order.orderId}")
                                    )
                                }
                                OrderStatus.IN_PRODUCTION, OrderStatus.REWORK -> {
                                    IOSButton(
                                        text = "Mark Completed",
                                        onClick = { viewModel.updateOrderStatus(order.orderId, OrderStatus.COMPLETED) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("operator_complete_button_${order.orderId}")
                                    )
                                }
                                OrderStatus.COMPLETED -> {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = IOSGreen.copy(alpha = 0.15f),
                                        modifier = Modifier.weight(1f).height(50.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "Completed (Ready for Pickup)",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = IOSGreen,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    IOSButton(
                                        text = "Pull to In Production",
                                        onClick = { viewModel.updateOrderStatus(order.orderId, OrderStatus.IN_PRODUCTION) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            if (order.status != OrderStatus.COMPLETED && order.status != OrderStatus.HANDED_OVER) {
                                IOSTextButton(
                                    text = "Rework...",
                                    onClick = { reworkOrderTarget = order },
                                    color = IOSRed,
                                    fontSize = 15,
                                    modifier = Modifier
                                        .align(Alignment.CenterVertically)
                                        .testTag("operator_rework_button_${order.orderId}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // iOS Rework Reason Code Bottom Sheet
    if (reworkOrderTarget != null) {
        val target = reworkOrderTarget!!
        var selectedReason by remember { mutableStateOf(ReworkReason.MACHINE_FAULT.label) }
        var reworkNotes by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { reworkOrderTarget = null },
            containerColor = MaterialTheme.colorScheme.background,
            dragHandle = {
                Box(modifier = Modifier.padding(vertical = 10.dp).width(36.dp).height(5.dp).background(IOSGrey3, RoundedCornerShape(2.5.dp)))
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Log Rework: ${target.orderId}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "Rule 7 requires mandatory reason code classification for quality analysis.",
                    style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 12.sp),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                IOSInsetGroup(header = "Mandatory Reason Code") {
                    ReworkReason.values().forEachIndexed { idx, r ->
                        IOSRow(
                            title = r.label,
                            showSeparator = idx < ReworkReason.values().size - 1,
                            icon = if (selectedReason == r.label) Icons.Default.Check else null,
                            iconTint = IOSRed,
                            onClick = { selectedReason = r.label }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                IOSInsetGroup(header = "Defect Description") {
                    IOSInputRow(
                        label = "Details",
                        value = reworkNotes,
                        onValueChange = { reworkNotes = it },
                        placeholder = "e.g. streaks on printhead #2",
                        showSeparator = false,
                        modifier = Modifier.testTag("rework_notes_input")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                IOSButton(
                    text = "Submit Rework Flag",
                    onClick = {
                        viewModel.updateOrderStatus(
                            orderId = target.orderId,
                            newStatus = OrderStatus.REWORK,
                            reasonCode = selectedReason,
                            note = reworkNotes.ifBlank { "Rework flagged: $selectedReason" }
                        )
                        reworkOrderTarget = null
                    },
                    isDestructive = true,
                    modifier = Modifier.testTag("confirm_rework_button")
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun OperatorScheduleScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    var selectedCalendarView by remember { mutableStateOf("Today") }

    val scheduledOrders = orders
        .filter { it.status != OrderStatus.COMPLETED && it.status != OrderStatus.HANDED_OVER && it.status != OrderStatus.ON_HOLD }
        .sortedBy { it.dueDate }

    val displayOrders = if (selectedCalendarView == "Today") {
        scheduledOrders.filter { it.dueDate.contains("Today") || viewModel.isOverdue(it) }
            .ifEmpty { scheduledOrders.take(5) }
    } else {
        scheduledOrders
    }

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
                text = "Schedule",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            IOSSegmentedControl(
                items = listOf("Today", "Week"),
                selectedItem = selectedCalendarView,
                onItemSelected = { selectedCalendarView = it },
                labelProvider = { it }
            )
        }

        if (displayOrders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No scheduled jobs in $selectedCalendarView timeline.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(displayOrders, key = { it.orderId }) { order ->
                IOSInsetGroup {
                    IOSRow(
                        title = "${order.orderId} • ${order.productType}",
                        subtitle = "${order.customerName} | Due: ${order.dueDate}",
                        value = order.assignedGroup.displayName,
                        showChevron = true,
                        showSeparator = false,
                        onClick = { viewModel.selectOrder(order.orderId) }
                    )
                }
            }
        }
    }
}
