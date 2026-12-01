package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Channel
import com.example.model.UserRole
import com.example.ui.JobFlowViewModel
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideAndroidStatusBar()

        setContent {
            MyApplicationTheme {
                IOSAppContainer()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideAndroidStatusBar()
        }
    }

    private fun hideAndroidStatusBar() {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.statusBars())
    }
}

data class NavTabItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun IOSAppContainer(
    viewModel: JobFlowViewModel = viewModel()
) {
    // Outer Box: Centers inside a realistic 393px iPhone frame on wide viewports, fills height responsively
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE5E5EA)),
        contentAlignment = Alignment.Center
    ) {
        val isDesktopWidth = maxWidth > 440.dp
        val frameModifier = if (isDesktopWidth) {
            Modifier
                .width(393.dp)
                .fillMaxHeight()
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(44.dp))
                .background(MaterialTheme.colorScheme.background)
        } else {
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        }

        Surface(
            modifier = frameModifier,
            color = MaterialTheme.colorScheme.background
        ) {
            IOSMainApp(viewModel = viewModel)
        }
    }
}

@Composable
fun IOSMainApp(
    viewModel: JobFlowViewModel
) {
    val currentRole by viewModel.currentRole.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val selectedOrderId by viewModel.selectedOrderId.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()
    val whatsAppOrder by viewModel.whatsAppDialogOrder.collectAsState()
    val whatsAppIsDelay by viewModel.whatsAppIsDelayNotice.collectAsState()

    var bannerText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            bannerText = toastMessage
            viewModel.clearToast()
            delay(2800)
            bannerText = null
        }
    }

    // Hardware back gesture handler
    BackHandler(enabled = selectedOrderId != null || currentTab == "new_order" || currentTab == "walk_in") {
        if (selectedOrderId != null) {
            viewModel.selectOrder(null)
        } else {
            viewModel.setTab(
                when (currentRole) {
                    UserRole.CUSTOMER -> "home"
                    UserRole.COUNTER_STAFF -> "orders"
                    UserRole.PRODUCTION_MANAGER -> "dashboard"
                    UserRole.OPERATOR_DESIGNER -> "jobs"
                    UserRole.ACCOUNTANT -> "payments"
                }
            )
        }
    }

    // SF Symbols-style outline navigation tabs per role (Max 5 tabs)
    val tabs = remember(currentRole) {
        when (currentRole) {
            UserRole.CUSTOMER -> listOf(
                NavTabItem("home", "Home", Icons.Outlined.Home),
                NavTabItem("new_order", "Order", Icons.Outlined.AddCircleOutline),
                NavTabItem("approval", "Approvals", Icons.Outlined.CheckCircleOutline),
                NavTabItem("track", "Track", Icons.Outlined.Search),
                NavTabItem("demo_guide", "Guide", Icons.Outlined.HelpOutline)
            )
            UserRole.COUNTER_STAFF -> listOf(
                NavTabItem("orders", "Orders", Icons.Outlined.FormatListBulleted),
                NavTabItem("walk_in", "Intake", Icons.Outlined.PostAdd),
                NavTabItem("duplicates", "Duplicates", Icons.Outlined.ContentCopy),
                NavTabItem("demo_guide", "Guide", Icons.Outlined.HelpOutline)
            )
            UserRole.PRODUCTION_MANAGER -> listOf(
                NavTabItem("dashboard", "Dashboard", Icons.Outlined.Dashboard),
                NavTabItem("manager_queue", "Queue", Icons.Outlined.RateReview),
                NavTabItem("schedule", "Schedule", Icons.Outlined.CalendarToday),
                NavTabItem("demo_guide", "Guide", Icons.Outlined.HelpOutline)
            )
            UserRole.OPERATOR_DESIGNER -> listOf(
                NavTabItem("jobs", "Floor", Icons.Outlined.Print),
                NavTabItem("schedule", "Schedule", Icons.Outlined.CalendarToday),
                NavTabItem("demo_guide", "Guide", Icons.Outlined.HelpOutline)
            )
            UserRole.ACCOUNTANT -> listOf(
                NavTabItem("payments", "Ledger", Icons.Outlined.CreditCard),
                NavTabItem("orders", "Orders", Icons.Outlined.ReceiptLong),
                NavTabItem("demo_guide", "Guide", Icons.Outlined.HelpOutline)
            )
        }
    }

    val screenTitle = remember(selectedOrderId, currentTab) {
        if (selectedOrderId != null) {
            "Job Ticket"
        } else {
            when (currentTab) {
                "home" -> "MOST JobFlow"
                "new_order" -> "New Order"
                "approval" -> "Approvals"
                "track" -> "Track Order"
                "orders" -> "Orders"
                "walk_in" -> "Walk-in Intake"
                "duplicates" -> "Duplicates"
                "dashboard" -> "Dashboard"
                "manager_queue" -> "Review Queue"
                "jobs" -> "Shop Floor"
                "schedule" -> "Schedule"
                "payments" -> "Ledger"
                "demo_guide" -> "Demo Guide"
                else -> "MOST JobFlow"
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            Column {
                // Status Bar + Dynamic Island
                IOSStatusBar()

                // iOS Top Navigation Bar
                IOSTopNavBar(
                    title = screenTitle,
                    currentRole = currentRole,
                    onRoleSelected = { viewModel.setRole(it) },
                    onResetDemoData = { viewModel.resetDemoData() },
                    onOpenDemoGuide = { viewModel.setTab("demo_guide") },
                    backTitle = if (selectedOrderId != null) "Orders" else null,
                    onBack = if (selectedOrderId != null) {
                        { viewModel.selectOrder(null) }
                    } else null,
                    rightActionText = if (currentTab != "demo_guide" && selectedOrderId == null) "Guide" else null,
                    onRightAction = if (currentTab != "demo_guide" && selectedOrderId == null) {
                        { viewModel.setTab("demo_guide") }
                    } else null
                )

                // Slide-down Top Banner Notification (replacing toasts/snackbars)
                IOSTopBanner(message = bannerText)
            }
        },
        bottomBar = {
            IOSTabBar(
                tabs = tabs,
                currentTab = currentTab,
                onTabSelected = { tabId ->
                    viewModel.selectOrder(null)
                    viewModel.setTab(tabId)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Push Navigation Slide Animation
            AnimatedContent(
                modifier = Modifier.fillMaxSize(),
                targetState = Pair(selectedOrderId, currentTab),
                transitionSpec = {
                    if (targetState.first != null && initialState.first == null) {
                        slideInHorizontally(animationSpec = tween(250)) { it } togetherWith
                                slideOutHorizontally(animationSpec = tween(250)) { -it / 3 }
                    } else if (targetState.first == null && initialState.first != null) {
                        slideInHorizontally(animationSpec = tween(250)) { -it / 3 } togetherWith
                                slideOutHorizontally(animationSpec = tween(250)) { it }
                    } else {
                        fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                    }
                },
                label = "screen_navigation"
            ) { state ->
                val orderId = state.first
                val tab = state.second

                if (orderId != null) {
                    OrderDetailScreen(
                        orderId = orderId,
                        viewModel = viewModel,
                        onBack = { viewModel.selectOrder(null) }
                    )
                } else {
                    when (tab) {
                        // Customer Screens
                        "home" -> CustomerHomeScreen(
                            viewModel = viewModel,
                            onNavigateNewOrder = { viewModel.setTab("new_order") },
                            onNavigateTrack = { viewModel.setTab("track") },
                            onNavigateApproval = { viewModel.setTab("approval") }
                        )
                        "new_order" -> CustomerNewOrderScreen(
                            viewModel = viewModel,
                            channel = Channel.ONLINE,
                            onOrderSubmitted = { id -> viewModel.selectOrder(id) }
                        )
                        "approval" -> CustomerApprovalScreen(
                            viewModel = viewModel
                        )
                        "track" -> CustomerTrackScreen(
                            viewModel = viewModel
                        )

                        // Counter Screens
                        "orders" -> CounterOrdersListScreen(
                            viewModel = viewModel,
                            onNavigateWalkIn = { viewModel.setTab("walk_in") }
                        )
                        "walk_in" -> CustomerNewOrderScreen(
                            viewModel = viewModel,
                            channel = Channel.WALK_IN,
                            onOrderSubmitted = { id -> viewModel.selectOrder(id) }
                        )
                        "duplicates" -> CounterDuplicatesScreen(
                            viewModel = viewModel
                        )

                        // Production Manager Screens
                        "dashboard" -> ManagerDashboardScreen(
                            viewModel = viewModel,
                            onNavigateQueue = { viewModel.setTab("manager_queue") }
                        )
                        "manager_queue" -> ManagerQueueScreen(
                            viewModel = viewModel
                        )

                        // Operator Screens
                        "jobs" -> OperatorJobsScreen(
                            viewModel = viewModel
                        )
                        "schedule" -> OperatorScheduleScreen(
                            viewModel = viewModel
                        )

                        // Accountant Screens
                        "payments" -> AccountantPaymentsScreen(
                            viewModel = viewModel
                        )

                        // Shared Screens
                        "demo_guide" -> DemoGuideScreen(
                            viewModel = viewModel
                        )

                        else -> CustomerHomeScreen(
                            viewModel = viewModel,
                            onNavigateNewOrder = { viewModel.setTab("new_order") },
                            onNavigateTrack = { viewModel.setTab("track") },
                            onNavigateApproval = { viewModel.setTab("approval") }
                        )
                    }
                }
            }
        }

        // WhatsApp Modal Bottom Sheet
        if (whatsAppOrder != null) {
            WhatsAppDialog(
                order = whatsAppOrder!!,
                isDelayNotice = whatsAppIsDelay,
                onDismiss = { viewModel.closeWhatsAppDialog() }
            )
        }
    }
}
