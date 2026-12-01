package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PriceTable
import com.example.model.*
import com.example.ui.JobFlowViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun CustomerHomeScreen(
    viewModel: JobFlowViewModel,
    onNavigateNewOrder: () -> Unit,
    onNavigateTrack: () -> Unit,
    onNavigateApproval: () -> Unit,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val pendingApprovalOrders = orders.filter { it.status == OrderStatus.QUOTED && it.approvalStatus == ApprovalStatus.PENDING }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Large Title (iOS Human Interface Guidelines)
        item {
            Text(
                text = "MOST JobFlow",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )
        }

        // Welcome Hero Inset Card
        item {
            IOSInsetGroup(footer = "Parit Raja, Batu Pahat • Self-service intake & live production tracking") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Printing Order Portal",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "MOST Printing Enterprise • Parit Raja",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = IOSTextSecondaryLight,
                            fontSize = 12.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Unified job sheets with rule-based quoting and automated shop floor release upon customer approval.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = IOSTextSecondaryLight,
                            fontSize = 14.sp,
                            lineHeight = 19.sp
                        )
                    )
                }
            }
        }

        // Quick Actions Inset Group
        item {
            IOSInsetGroup(header = "Customer Actions") {
                IOSRow(
                    title = "New Print Order",
                    subtitle = "Instant rule quote & structured intake",
                    icon = Icons.Default.AddCircleOutline,
                    iconTint = IOSBlue,
                    showChevron = true,
                    onClick = onNavigateNewOrder,
                    modifier = Modifier.testTag("customer_home_new_order_card")
                )
                IOSRow(
                    title = "Track My Order",
                    subtitle = "Order ID + phone number lookup",
                    icon = Icons.Default.Search,
                    iconTint = IOSGreen,
                    showChevron = true,
                    onClick = onNavigateTrack,
                    modifier = Modifier.testTag("customer_home_track_card")
                )
                if (pendingApprovalOrders.isNotEmpty()) {
                    IOSRow(
                        title = "Pending Approvals",
                        subtitle = "${pendingApprovalOrders.size} order(s) awaiting your lock",
                        icon = Icons.Default.Verified,
                        iconTint = IOSOrange,
                        showChevron = true,
                        showSeparator = false,
                        onClick = onNavigateApproval
                    )
                }
            }
        }

        // Orders Stream Section Header
        item {
            Text(
                text = "ORDERS STREAM (${orders.size})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = IOSTextSecondaryLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.5.sp
                ),
                modifier = Modifier.padding(start = 16.dp, top = 6.dp)
            )
        }

        // Lazy-loaded orders list
        if (orders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("No orders in stream.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(orders, key = { it.orderId }) { order ->
                IOSInsetGroup {
                    IOSRow(
                        title = "${order.orderId} • ${order.productType}",
                        subtitle = "${order.customerName} | Due: ${order.dueDate}",
                        value = "RM ${String.format(Locale.US, "%.2f", order.finalPrice)}",
                        showChevron = true,
                        showSeparator = false,
                        onClick = { viewModel.selectOrder(order.orderId) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerNewOrderScreen(
    viewModel: JobFlowViewModel,
    channel: Channel = Channel.ONLINE,
    onOrderSubmitted: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var customerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var productType by remember { mutableStateOf(PriceTable.DOC_A4_BW) }
    var size by remember { mutableStateOf("A4") }
    var material by remember { mutableStateOf("80gsm Simili Paper") }
    var quantityText by remember { mutableStateOf("100") }
    var finishing by remember { mutableStateOf("Corner Staple") }
    var fileLink by remember { mutableStateOf("https://drive.google.com/my-print-file.pdf") }
    var fileVersion by remember { mutableStateOf("v1.0") }
    var urgent by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showProductPickerSheet by remember { mutableStateOf(false) }

    val quantity = quantityText.toIntOrNull() ?: 1
    val calculatedQuote = remember(productType, quantity, size, urgent) {
        PriceTable.calculateQuote(productType, quantity, size, urgent)
    }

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
                text = if (channel == Channel.WALK_IN) "Walk-in Intake" else "New Order",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (errorMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = IOSRed.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = IOSRed,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Customer Info Group
        item {
            IOSInsetGroup(header = "Customer Information") {
                IOSInputRow(
                    label = "Full Name",
                    value = customerName,
                    onValueChange = { customerName = it },
                    placeholder = "e.g. Ahmad Faiz",
                    modifier = Modifier.testTag("input_customer_name")
                )
                IOSInputRow(
                    label = "Phone",
                    value = phone,
                    onValueChange = { phone = it },
                    placeholder = "e.g. 0123456789",
                    showSeparator = false,
                    modifier = Modifier.testTag("input_customer_phone")
                )
            }
        }

        // Product Specification Group
        item {
            IOSInsetGroup(header = "Product Specification") {
                IOSRow(
                    title = "Product",
                    value = productType,
                    showChevron = true,
                    onClick = { showProductPickerSheet = true },
                    modifier = Modifier.testTag("select_product_type")
                )
                IOSInputRow(
                    label = "Size",
                    value = size,
                    onValueChange = { size = it }
                )
                IOSInputRow(
                    label = "Quantity",
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    modifier = Modifier.testTag("input_quantity")
                )
                IOSInputRow(
                    label = "Material",
                    value = material,
                    onValueChange = { material = it }
                )
                IOSInputRow(
                    label = "Finishing",
                    value = finishing,
                    onValueChange = { finishing = it },
                    showSeparator = false
                )
            }
        }

        // File & Delivery Group
        item {
            IOSInsetGroup(header = "Artwork File & Delivery") {
                IOSInputRow(
                    label = "File Link",
                    value = fileLink,
                    onValueChange = { fileLink = it },
                    placeholder = "drive.google.com/file...",
                    modifier = Modifier.testTag("input_file_link")
                )
                IOSInputRow(
                    label = "Version",
                    value = fileVersion,
                    onValueChange = { fileVersion = it }
                )
                // iOS Switch Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Urgent Processing (+30%)",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp)
                        )
                        Text(
                            text = "Next-day prioritized delivery",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 12.sp)
                        )
                    }
                    IOSSwitch(
                        checked = urgent,
                        onCheckedChange = { urgent = it },
                        modifier = Modifier.testTag("toggle_urgent")
                    )
                }
            }
        }

        // Live Calculated Quote Group
        item {
            IOSInsetGroup(
                header = "Calculated Price Quote",
                footer = "Rule 4: Standard products auto-calculate from Malaysian SME price tables without manual quote errors."
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Estimated Total",
                            style = MaterialTheme.typography.bodyLarge.copy(color = IOSTextSecondaryLight)
                        )
                        if (urgent) {
                            Text(
                                text = "Includes 30% urgent surcharge",
                                style = MaterialTheme.typography.labelSmall.copy(color = IOSOrange)
                            )
                        }
                    }
                    Text(
                        text = "RM ${String.format(Locale.US, "%.2f", calculatedQuote)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = IOSBlue
                        )
                    )
                }
            }
        }

        // Submit Button
        item {
            IOSButton(
                text = "Submit Order & Generate Ticket",
                onClick = {
                    if (customerName.isBlank()) {
                        errorMessage = "Please enter Customer Name."
                        return@IOSButton
                    }
                    if (phone.isBlank()) {
                        errorMessage = "Please enter Contact Phone Number."
                        return@IOSButton
                    }
                    if (fileLink.isBlank()) {
                        errorMessage = "Please enter File Link (URL/Cloud storage)."
                        return@IOSButton
                    }
                    if (productType == PriceTable.BANNER && (size.isBlank() || material.isBlank() || finishing.isBlank())) {
                        errorMessage = "Banners require Size, Material, and Finishing specifications."
                        return@IOSButton
                    }
                    if (quantity < 1) {
                        errorMessage = "Quantity must be at least 1."
                        return@IOSButton
                    }

                    errorMessage = null
                    val order = viewModel.submitOrder(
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
                        dueDate = ""
                    )
                    onOrderSubmitted(order.orderId)
                },
                modifier = Modifier.testTag("submit_order_button")
            )
            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Product Picker Action Sheet
    if (showProductPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showProductPickerSheet = false },
            containerColor = MaterialTheme.colorScheme.background,
            dragHandle = {
                Box(modifier = Modifier.padding(vertical = 10.dp).width(36.dp).height(5.dp).background(IOSGrey3, RoundedCornerShape(2.5.dp)))
            }
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Select Product Type",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                IOSInsetGroup {
                    PriceTable.standardProducts.forEachIndexed { idx, prod ->
                        IOSRow(
                            title = prod,
                            showSeparator = idx < PriceTable.standardProducts.size - 1,
                            onClick = {
                                productType = prod
                                showProductPickerSheet = false
                                when (prod) {
                                    PriceTable.BANNER -> {
                                        size = "10ft x 4ft"
                                        material = "Tarpaulin 380gsm"
                                        finishing = "Eyelets & Ropes"
                                    }
                                    PriceTable.BUNTING -> {
                                        size = "2ft x 6ft"
                                        material = "Synthetic Paper"
                                        finishing = "PVC Pipe Top & Bottom"
                                    }
                                    PriceTable.THESIS_HARDBOUND -> {
                                        size = "A4"
                                        material = "80gsm + Hardbound Cover"
                                        finishing = "Gold Hot Stamping"
                                    }
                                    PriceTable.LABEL_PACKAGING -> {
                                        size = "5cm x 5cm"
                                        material = "Mirrorkote Gloss"
                                        finishing = "Die-cut Sheet"
                                    }
                                    else -> {
                                        size = "A4"
                                        material = "80gsm Simili"
                                        finishing = "None"
                                    }
                                }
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
fun CustomerApprovalScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    val orders by viewModel.orders.collectAsState()
    val pendingOrders = orders.filter { it.approvalStatus == ApprovalStatus.PENDING }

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
                text = "Order Approval",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Rule 5 & 6: Customer approval locks price and artwork version, automatically releasing the ticket to the shop floor schedule.",
                style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
            )
        }

        if (pendingOrders.isEmpty()) {
            item {
                IOSInsetGroup {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No orders currently awaiting approval.", color = IOSTextSecondaryLight)
                    }
                }
            }
        } else {
            items(pendingOrders, key = { it.orderId }) { order ->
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
                            IOSStatusBadge(status = order.status)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Spec: ${order.size} • ${order.material} • ${order.finishing}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
                        )
                        Text(
                            text = "File Version: ${order.fileVersion} | Due: ${order.dueDate}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total: RM ${String.format(Locale.US, "%.2f", order.finalPrice)}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = IOSBlue
                                )
                            )

                            IOSButton(
                                text = "Approve & Lock",
                                onClick = { viewModel.approveOrder(order.orderId) },
                                modifier = Modifier
                                    .width(160.dp)
                                    .height(42.dp)
                                    .testTag("approve_button_${order.orderId}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerTrackScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    var searchId by remember { mutableStateOf("") }
    var searchPhoneLast4 by remember { mutableStateOf("") }
    val trackedOrder by viewModel.trackedOrder.collectAsState()
    val trackingError by viewModel.trackingError.collectAsState()
    val allEvents by viewModel.events.collectAsState()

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
                text = "Track Order",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "Rule 10: Lookup order status using Order ID + last 4 digits of phone number. No login or password required.",
                style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight, fontSize = 13.sp)
            )
        }

        // Search Inset Group
        item {
            IOSInsetGroup(header = "Order Identification") {
                IOSInputRow(
                    label = "Order ID",
                    value = searchId,
                    onValueChange = { searchId = it },
                    placeholder = "e.g. MP-261020-001",
                    modifier = Modifier.testTag("track_order_id_input")
                )
                IOSInputRow(
                    label = "Phone (Last 4)",
                    value = searchPhoneLast4,
                    onValueChange = { if (it.length <= 4) searchPhoneLast4 = it },
                    placeholder = "e.g. 4561",
                    showSeparator = false,
                    modifier = Modifier.testTag("track_phone_input")
                )
            }
        }

        item {
            IOSButton(
                text = "Track Status",
                onClick = { viewModel.searchTracking(searchId, searchPhoneLast4) },
                modifier = Modifier.testTag("track_submit_button")
            )
        }

        if (trackingError != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = IOSRed.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = trackingError ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(color = IOSRed),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Tracked Order Result
        if (trackedOrder != null) {
            val order = trackedOrder!!
            val orderEvents = allEvents.filter { it.orderId == order.orderId }

            item {
                IOSInsetGroup(header = "Live Status: ${order.orderId}") {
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
                            IOSStatusBadge(status = order.status)
                        }

                        if (viewModel.isOverdue(order)) {
                            Spacer(modifier = Modifier.height(6.dp))
                            IOSOverdueBadge()
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Customer: ${order.customerName} | Quantity: ${order.quantity}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSTextSecondaryLight)
                        )
                        Text(
                            text = "Scheduled Due: ${order.dueDate}",
                            style = MaterialTheme.typography.bodySmall.copy(color = IOSBlue, fontWeight = FontWeight.SemiBold)
                        )

                        if (!order.delayReason.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = IOSOrange.copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Delay Notice: Revised completion ${order.rescheduledDueDate ?: order.dueDate}. Reason: ${order.delayReason}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = IOSOrange,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    ),
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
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
}
