package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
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
fun CounterOrdersListScreen(
    viewModel: JobFlowViewModel,
    onNavigateWalkIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filterStatus by viewModel.filterStatus.collectAsState()

    var showFileCheckSheetForOrder by remember { mutableStateOf<Order?>(null) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val filteredOrders = orders.filter { order ->
        val matchesSearch = searchQuery.isBlank() ||
                order.orderId.contains(searchQuery, ignoreCase = true) ||
                order.customerName.contains(searchQuery, ignoreCase = true) ||
                order.phone.contains(searchQuery)
        val matchesStatus = filterStatus == null || order.status == filterStatus
        matchesSearch && matchesStatus
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Large Title + Walk-in Action
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Orders",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                IOSTextButton(
                    text = "+ Walk-in",
                    onClick = onNavigateWalkIn,
                    fontSize = 17,
                    modifier = Modifier.testTag("counter_new_walkin_button")
                )
            }
        }

        // iOS Search Bar
        item {
            IOSSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.setSearchQuery(it) },
                onCancel = { viewModel.setSearchQuery("") },
                modifier = Modifier.testTag("counter_search_input")
            )
        }

        // Filter status selector pill row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (filterStatus != null) "Filtered by: ${filterStatus?.displayName}" else "All Orders (${orders.size})",
                    style = MaterialTheme.typography.labelSmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
                )
                IOSTextButton(
                    text = if (filterStatus != null) "Clear Filter" else "Filter...",
                    onClick = {
                        if (filterStatus != null) viewModel.setFilterStatus(null) else showFilterSheet = true
                    },
                    fontSize = 14
                )
            }
        }

        // Inset Grouped Orders List (Virtual itemized list for smooth infinite scrolling)
        if (filteredOrders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No orders match search query.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(filteredOrders, key = { it.orderId }) { order ->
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = order.orderId,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (order.urgent) IOSUrgentBadge()
                                if (viewModel.isOverdue(order)) IOSOverdueBadge()
                                if (order.duplicateFlag) IOSStatusBadge(status = OrderStatus.ON_HOLD)
                            }
                            IOSStatusBadge(status = order.status)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${order.customerName} • ${order.productType} (${order.quantity} units)",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                        Text(
                            text = "Due: ${order.dueDate} | RM ${String.format(Locale.US, "%.2f", order.finalPrice)}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 12.sp)
                        )

                        // Quick Action Buttons
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IOSPaymentBadge(depositStatus = order.depositStatus, paymentType = order.paymentType)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (order.status == OrderStatus.RECEIVED || order.status == OrderStatus.ON_HOLD) {
                                    IOSTextButton(
                                        text = "File Check",
                                        onClick = { showFileCheckSheetForOrder = order },
                                        fontSize = 13
                                    )
                                }
                                if (order.status == OrderStatus.QUOTED && order.approvalStatus == ApprovalStatus.PENDING) {
                                    IOSTextButton(
                                        text = "Approve",
                                        onClick = { viewModel.approveOrder(order.orderId) },
                                        color = IOSGreen,
                                        fontSize = 13
                                    )
                                }
                                if (order.status == OrderStatus.COMPLETED) {
                                    IOSTextButton(
                                        text = if (order.isHandoverAllowed) "Hand Over" else "Handover Locked",
                                        onClick = {
                                            val handed = viewModel.updateOrderStatus(order.orderId, OrderStatus.HANDED_OVER)
                                            if (handed) {
                                                viewModel.openWhatsAppDialog(order, false)
                                            }
                                        },
                                        color = if (order.isHandoverAllowed) IOSGreen else IOSRed,
                                        fontSize = 13,
                                        modifier = Modifier.testTag("handover_button_${order.orderId}")
                                    )
                                }
                                IOSTextButton(
                                    text = "WhatsApp",
                                    onClick = { viewModel.openWhatsAppDialog(order, isDelay = viewModel.isOverdue(order)) },
                                    fontSize = 13
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // File Check Action Bottom Sheet
    if (showFileCheckSheetForOrder != null) {
        val target = showFileCheckSheetForOrder!!
        var checkOption by remember { mutableStateOf("ok") }
        var checkNote by remember { mutableStateOf("Artwork verified 300DPI and CMYK.") }
        var newLink by remember { mutableStateOf(target.fileLink) }
        var chargeText by remember { mutableStateOf("15.00") }

        ModalBottomSheet(
            onDismissRequest = { showFileCheckSheetForOrder = null },
            containerColor = MaterialTheme.colorScheme.background,
            dragHandle = {
                Box(modifier = Modifier.padding(vertical = 10.dp).width(36.dp).height(5.dp).background(IOSGrey3, RoundedCornerShape(2.5.dp)))
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Record File Check: ${target.orderId}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                IOSInsetGroup(header = "Checklist Action") {
                    IOSRow(
                        title = "Artwork Verified OK",
                        showChevron = false,
                        icon = if (checkOption == "ok") Icons.Default.Check else null,
                        onClick = { checkOption = "ok" }
                    )
                    IOSRow(
                        title = "Customer Re-uploaded (Bumps to v2.0)",
                        showChevron = false,
                        icon = if (checkOption == "reupload") Icons.Default.Check else null,
                        onClick = { checkOption = "reupload" }
                    )
                    IOSRow(
                        title = "Designer Touch-up (Re-artwork fee)",
                        showChevron = false,
                        showSeparator = false,
                        icon = if (checkOption == "charge") Icons.Default.Check else null,
                        onClick = { checkOption = "charge" }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (checkOption == "reupload") {
                    IOSInsetGroup(header = "New File Details") {
                        IOSInputRow(
                            label = "File Link",
                            value = newLink,
                            onValueChange = { newLink = it },
                            showSeparator = false
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (checkOption == "charge") {
                    IOSInsetGroup(header = "Artwork Fee") {
                        IOSInputRow(
                            label = "Fee (RM)",
                            value = chargeText,
                            onValueChange = { chargeText = it },
                            showSeparator = false
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                IOSInsetGroup(header = "Audit Notes") {
                    IOSInputRow(
                        label = "Notes",
                        value = checkNote,
                        onValueChange = { checkNote = it },
                        showSeparator = false
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                IOSButton(
                    text = "Save File Check",
                    onClick = {
                        val fee = if (checkOption == "charge") chargeText.toDoubleOrNull() else null
                        viewModel.recordFileCheck(
                            orderId = target.orderId,
                            note = checkNote,
                            customerReupload = (checkOption == "reupload"),
                            newFileLink = if (checkOption == "reupload") newLink else null,
                            artworkCharge = fee
                        )
                        showFileCheckSheetForOrder = null
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Filter Status Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = MaterialTheme.colorScheme.background,
            dragHandle = {
                Box(modifier = Modifier.padding(vertical = 10.dp).width(36.dp).height(5.dp).background(IOSGrey3, RoundedCornerShape(2.5.dp)))
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Filter by Status",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                IOSInsetGroup {
                    IOSRow(
                        title = "All Statuses",
                        showChevron = false,
                        onClick = {
                            viewModel.setFilterStatus(null)
                            showFilterSheet = false
                        }
                    )
                    OrderStatus.values().forEachIndexed { idx, st ->
                        IOSRow(
                            title = st.displayName,
                            showSeparator = idx < OrderStatus.values().size - 1,
                            onClick = {
                                viewModel.setFilterStatus(st)
                                showFilterSheet = false
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun CounterDuplicatesScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val duplicateOrders = orders.filter { it.duplicateFlag || it.status == OrderStatus.ON_HOLD }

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
                text = "Duplicates",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Rule 2: Automated intake screening flags submissions matching phone + product + quantity + file link within 24 hours.",
                style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
            )
        }

        if (duplicateOrders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No duplicate submissions currently on hold.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(duplicateOrders, key = { it.orderId }) { order ->
                IOSInsetGroup(header = order.orderId) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Customer: ${order.customerName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            IOSStatusBadge(status = OrderStatus.ON_HOLD)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Phone: ${order.phone} | ${order.productType} (Qty: ${order.quantity})",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight)
                        )
                        Text(
                            text = "File: ${order.fileLink}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 12.sp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = IOSOrange.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = order.holdReason ?: "Duplicate intake detected within 24h",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = IOSOrange,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier.padding(8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IOSButton(
                                text = "Confirm Separate",
                                onClick = { viewModel.resolveDuplicate(order.orderId, confirmAsSeparate = true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("confirm_separate_button_${order.orderId}")
                            )
                            IOSButton(
                                text = "Cancel Duplicate",
                                onClick = { viewModel.resolveDuplicate(order.orderId, confirmAsSeparate = false) },
                                isDestructive = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("cancel_duplicate_button_${order.orderId}")
                            )
                        }
                    }
                }
            }
        }
    }
}
