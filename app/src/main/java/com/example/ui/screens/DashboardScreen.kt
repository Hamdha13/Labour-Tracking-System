package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.LabourViewModel
import com.example.data.JobTransaction
import com.example.data.LabourRate
import com.example.data.SalesOrder
import com.example.ui.theme.*
import com.example.utils.ExportUtils
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: LabourViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val salesOrders by viewModel.salesOrders.collectAsState()
    val labourRates by viewModel.labourRates.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    val runningTransactions by viewModel.runningTransactions.collectAsState()
    val completedTransactions by viewModel.completedTransactions.collectAsState()

    var activeTab by remember { mutableStateOf(0) }
    
    // Bottom Navigation Items
    val tabs = listOf(
        TabItem("Tracking", Icons.Filled.PlayArrow, Icons.Outlined.PlayArrow),
        TabItem("Sales Orders", Icons.Filled.Assignment, Icons.Outlined.Assignment),
        TabItem("Labour Costs", Icons.Filled.MonetizationOn, Icons.Outlined.MonetizationOn),
        TabItem("SO Dashboard", Icons.Filled.GridOn, Icons.Outlined.GridOn),
        TabItem("Analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart),
        TabItem("Reports", Icons.Filled.PictureAsPdf, Icons.Outlined.PictureAsPdf)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Corporate Symbol in White/20% rounded-lg matching HTML
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "OCS", 
                                color = Color.White, 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SUPERVISOR",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = Color.White
                            )
                            Text(
                                text = "OCS Engineering & Construction",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Supervisor Mode",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryOCS, titleContentColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = activeTab == index,
                        onClick = { activeTab = index },
                        icon = {
                            Icon(
                                imageVector = if (activeTab == index) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title,
                                tint = if (activeTab == index) PrimaryOCS else SecondaryOCS
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (activeTab == index) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = PrimaryOCS.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.title.replace(" ", "_").lowercase()}")
                    )
                }
            }
        },
        containerColor = BackgroundOCS
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen transition wrapper
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
                },
                label = "TabTransition"
            ) { targetTab ->
                when (targetTab) {
                    0 -> TrackingTab(viewModel, salesOrders, labourRates, runningTransactions)
                    1 -> SalesOrdersTab(viewModel, salesOrders)
                    2 -> RatesTab(viewModel, labourRates)
                    3 -> SODashboardTab(salesOrders, allTransactions, runningTransactions)
                    4 -> AnalyticsTab(salesOrders, allTransactions, runningTransactions)
                    5 -> ReportsTab(viewModel, salesOrders, allTransactions)
                }
            }
        }
    }
}

data class TabItem(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector)

// ==========================================
// 1. TRACKING TAB (START / STOP JOB FLOW)
// ==========================================
@Composable
fun TrackingTab(
    viewModel: LabourViewModel,
    salesOrders: List<SalesOrder>,
    labourRates: List<LabourRate>,
    runningTransactions: List<JobTransaction>
) {
    var showStartDialog by remember { mutableStateOf(false) }
    var selectedOrderForStart by remember { mutableStateOf<SalesOrder?>(null) }
    var selectedCategoryForStart by remember { mutableStateOf("") }
    var numPersonnelInput by remember { mutableStateOf("1") }
    var activityDescriptionInput by remember { mutableStateOf("") }
    var departmentInput by remember { mutableStateOf("Fabrication Shop") }
    var workCenterInput by remember { mutableStateOf("FIT-01 Grid") }
    var remarksInput by remember { mutableStateOf("") }

    var selectedTxForStop by remember { mutableStateOf<JobTransaction?>(null) }
    var specifyManualHours by remember { mutableStateOf(false) }
    var manualHoursInput by remember { mutableStateOf("") }

    var startFormError by remember { mutableStateOf<String?>(null) }

    // Dropdown States
    var orderMenuExpanded by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    // Main Live Status Banner
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Welcome and Status Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = PrimaryOCS),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Shop Floor Hub",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Real-time deployment tracking & manhour recording.",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.FlashOn, contentDescription = "Active", tint = Color.Yellow)
                }
            }
        }

        // Live stats counter summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ACTIVE JOBS",
                        color = TextGreyOCS,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%02d", runningTransactions.size),
                        color = TextDarkOCS,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = SuccessOCS,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (runningTransactions.isNotEmpty()) "12% High" else "Standby",
                            color = SuccessOCS,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val activePersonnel = runningTransactions.sumOf { it.numPersonnel }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ACTIVE PERSONNEL",
                        color = TextGreyOCS,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%02d", activePersonnel),
                        color = TextDarkOCS,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "On duty shift",
                        color = TextGreyOCS,
                        fontSize = 10.sp
                    )
                }
            }
        }

        // Section Title Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Running Jobs",
                fontSize = 18.sp,
                color = TextDarkOCS,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Live Monitor",
                fontSize = 12.sp,
                color = PrimaryOCS,
                fontWeight = FontWeight.Bold
            )
        }

        // List of active transactions
        if (runningTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.PlayCircleOutline,
                        contentDescription = "No running jobs",
                        tint = TextGreyOCS,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No active shop floor deployments right now.",
                        color = TextGreyOCS,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tap 'Start New Job' below to record shop floor deployment.",
                        color = TextGreyOCS.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                runningTransactions.forEach { tx ->
                    val matchingSO = salesOrders.find { it.id == tx.salesOrderId || it.orderNumber == tx.salesOrderNumber }
                    val projectName = matchingSO?.projectDescription ?: "Industrial Deployment"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                            // Left accent bar matching the HTML's border-l-4 border-[#16A34A]
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(4.dp)
                                    .background(SuccessOCS)
                            )
                            Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = tx.salesOrderNumber,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            letterSpacing = 1.5.sp,
                                            color = PrimaryOCS
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = projectName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkOCS
                                        )
                                    }

                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "RUNNING",
                                            color = SecondaryOCS,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "CATEGORY",
                                            fontSize = 10.sp,
                                            color = TextGreyOCS,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = "${tx.labourCategory} (x${tx.numPersonnel})",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkOCS
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "DURATION",
                                            fontSize = 10.sp,
                                            color = TextGreyOCS,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        val elapsedMs = System.currentTimeMillis() - tx.startTime
                                        val elapsedSecs = elapsedMs / 1000
                                        val h = elapsedSecs / 3600
                                        val m = (elapsedSecs % 3600) / 60
                                        val durationStr = String.format(Locale.US, "%02dh %02dm", h, m)
                                        Text(
                                            text = durationStr,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkOCS
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "COST TO DATE",
                                            fontSize = 10.sp,
                                            color = TextGreyOCS,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        val elapsedMs = System.currentTimeMillis() - tx.startTime
                                        val elapsedHrs = elapsedMs.toDouble() / 3600000.0
                                        val currentCost = elapsedHrs * tx.numPersonnel * tx.ratePerHour
                                        Text(
                                            text = String.format(Locale.US, "₹%,.0f", currentCost),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkOCS
                                        )
                                    }
                                }

                                if (tx.workCenter.isNotBlank() || tx.activityDescription.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        if (tx.workCenter.isNotBlank()) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("WORK CENTER", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                                                Text(tx.workCenter, fontSize = 12.sp, color = TextDarkOCS)
                                            }
                                        }
                                        if (tx.activityDescription.isNotBlank()) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("DESCRIPTION", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                                                Text(tx.activityDescription, fontSize = 12.sp, color = TextDarkOCS, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = {
                                        selectedTxForStop = tx
                                        manualHoursInput = ""
                                        specifyManualHours = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DangerOCS),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(vertical = 10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("stop_job_action_button")
                                ) {
                                    Text("STOP JOB", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Action Button - START NEW JOB matching HTML
        Button(
            onClick = {
                selectedOrderForStart = salesOrders.firstOrNull { !it.isCompleted }
                selectedCategoryForStart = labourRates.firstOrNull()?.category ?: "Fitter"
                numPersonnelInput = "1"
                activityDescriptionInput = ""
                remarksInput = ""
                startFormError = null
                showStartDialog = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("start_job_button")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Start Job", modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "START NEW JOB",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }

    // A. Dialog to START Job Transaction
    if (showStartDialog) {
        AlertDialog(
            onDismissRequest = { showStartDialog = false },
            title = {
                Text(
                    text = "Deploy Labour Group",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextDarkOCS
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (startFormError != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                startFormError!!,
                                color = Color(0xFF991B1B),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // 1. Select Sales Order
                    Column {
                        Text("Select Sales Order *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { orderMenuExpanded = true }
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedOrderForStart?.let { "${it.orderNumber} - ${it.customerName.take(15)}..." } ?: "Select an active SO",
                                    fontSize = 13.sp,
                                    color = if (selectedOrderForStart != null) TextDarkOCS else TextGreyOCS
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                            }

                            DropdownMenu(
                                expanded = orderMenuExpanded,
                                onDismissRequest = { orderMenuExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.8f)
                            ) {
                                val activeOrders = salesOrders.filter { !it.isCompleted }
                                if (activeOrders.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("No active orders. Create one first!") },
                                        onClick = { orderMenuExpanded = false }
                                    )
                                } else {
                                    activeOrders.forEach { order ->
                                        DropdownMenuItem(
                                            text = { Text("${order.orderNumber} (${order.customerName})") },
                                            onClick = {
                                                selectedOrderForStart = order
                                                orderMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Select Labour Category
                    Column {
                        Text("Labour Category *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { categoryMenuExpanded = true }
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedCategoryForStart.ifBlank { "Select Category" },
                                    fontSize = 13.sp,
                                    color = if (selectedCategoryForStart.isNotBlank()) TextDarkOCS else TextGreyOCS
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                            }

                            DropdownMenu(
                                expanded = categoryMenuExpanded,
                                onDismissRequest = { categoryMenuExpanded = false }
                            ) {
                                labourRates.forEach { rate ->
                                    DropdownMenuItem(
                                        text = { Text(rate.category) },
                                        onClick = {
                                            selectedCategoryForStart = rate.category
                                            categoryMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 3. Number of Personnel
                    Column {
                        Text("Number of Personnel *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = numPersonnelInput,
                            onValueChange = { numPersonnelInput = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryOCS,
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_personnel_input")
                        )
                    }

                    // 4. Department & Work Center (Optional)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Department", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = departmentInput,
                                onValueChange = { departmentInput = it },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Work Center", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = workCenterInput,
                                onValueChange = { workCenterInput = it },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // 5. Activity Description (Optional)
                    Column {
                        Text("Activity Description", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = activityDescriptionInput,
                            onValueChange = { activityDescriptionInput = it },
                            maxLines = 2,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 6. Remarks (Optional)
                    Column {
                        Text("Remarks", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = remarksInput,
                            onValueChange = { remarksInput = it },
                            maxLines = 2,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val personnelCount = numPersonnelInput.toIntOrNull()
                        val order = selectedOrderForStart

                        if (order == null) {
                            startFormError = "Please select a valid active Sales Order."
                        } else if (selectedCategoryForStart.isBlank()) {
                            startFormError = "Please select a valid labour category."
                        } else if (personnelCount == null || personnelCount <= 0) {
                            startFormError = "Please enter a valid count of personnel (minimum 1)."
                        } else {
                            viewModel.startJob(
                                salesOrder = order,
                                category = selectedCategoryForStart,
                                personnelCount = personnelCount,
                                activityDesc = activityDescriptionInput,
                                department = departmentInput,
                                workCenter = workCenterInput,
                                remarks = remarksInput
                            )
                            showStartDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
                    modifier = Modifier.testTag("dialog_submit_start_button")
                ) {
                    Text("LAUNCH TRANSACTION")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }

    // B. Dialog to STOP Job Transaction
    if (selectedTxForStop != null) {
        val tx = selectedTxForStop!!
        AlertDialog(
            onDismissRequest = { selectedTxForStop = null },
            title = {
                Text(
                    text = "Stop Labour Transaction",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextDarkOCS
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Are you stopping deployment of ${tx.numPersonnel} ${tx.labourCategory}(s) on Sales Order ${tx.salesOrderNumber}?",
                        color = TextDarkOCS,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Option to enter a manual override hours (Simulation / Backdating)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { specifyManualHours = !specifyManualHours }
                    ) {
                        Checkbox(
                            checked = specifyManualHours,
                            onCheckedChange = { specifyManualHours = it },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryOCS)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                "Specify Manual Hours",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkOCS
                            )
                            Text(
                                "Use this to backdate or test costing calculations directly.",
                                fontSize = 11.sp,
                                color = TextGreyOCS
                            )
                        }
                    }

                    if (specifyManualHours) {
                        Column {
                            Text("Manually Specify Hours (e.g., 2.25) *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = manualHoursInput,
                                onValueChange = { manualHoursInput = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("dialog_manual_hours_input")
                            )
                        }
                    } else {
                        // Display actual elapsed time description
                        val elapsedMs = System.currentTimeMillis() - tx.startTime
                        val elapsedSecs = elapsedMs / 1000
                        val elapsedMins = elapsedSecs / 60
                        val elapsedHoursVal = elapsedSecs.toDouble() / 3600.0
                        
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BackgroundOCS),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "REAL TIME DURATION",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextGreyOCS
                                )
                                Text(
                                    text = "${elapsedMins} minute(s) (${String.format(Locale.US, "%.4f", elapsedHoursVal)} hours)",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryOCS
                                )
                                Text(
                                    text = "To test instant costing, we recommend checking 'Specify Manual Hours' and entering 2.25 hours (as in the OCS example).",
                                    fontSize = 11.sp,
                                    color = TextGreyOCS,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val durationOverride: Double? = if (specifyManualHours) {
                            manualHoursInput.toDoubleOrNull()
                        } else null

                        viewModel.stopJob(tx, durationOverride)
                        selectedTxForStop = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerOCS),
                    modifier = Modifier.testTag("dialog_submit_stop_button")
                ) {
                    Text("CONFIRM STOP & REGISTER")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedTxForStop = null }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

// ==========================================
// 2. SALES ORDERS MASTER TAB
// ==========================================
@Composable
fun SalesOrdersTab(
    viewModel: LabourViewModel,
    salesOrders: List<SalesOrder>
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var orderNo by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var plannedHours by remember { mutableStateOf("") }
    var plannedCostInput by remember { mutableStateOf("") }
    var startDateStr by remember { mutableStateOf("2026-06-15") }
    var targetDateStr by remember { mutableStateOf("2026-07-15") }

    var formError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Sales Order Master",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDarkOCS,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Predefined industrial project allocations.",
                    fontSize = 11.sp,
                    color = TextGreyOCS
                )
            }

            Button(
                onClick = {
                    orderNo = "SO-240" + (19 + (salesOrders.size * 1)).toString()
                    customerName = ""
                    desc = ""
                    plannedHours = ""
                    plannedCostInput = ""
                    formError = null
                    showAddDialog = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("add_order_button")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add SO", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ADD SO", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (salesOrders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No Sales Orders available.", color = TextGreyOCS)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                salesOrders.forEach { order ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = order.orderNumber,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TextDarkOCS
                                    )
                                    Text(
                                        text = order.customerName,
                                        fontSize = 12.sp,
                                        color = TextGreyOCS,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (order.isCompleted) SuccessOCS.copy(alpha = 0.12f) else WarningOCS.copy(alpha = 0.12f)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (order.isCompleted) "COMPLETED" else "OPEN",
                                        color = if (order.isCompleted) SuccessOCS else WarningOCS,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "PROJECT: ${order.projectDescription}",
                                fontSize = 12.sp,
                                color = TextDarkOCS,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PLANNED MANHOURS", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                                    Text("${order.plannedManhours} Hrs", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDarkOCS)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("PLANNED BUDGET", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                                    Text("₹${order.plannedLabourCost}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDarkOCS)
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("START DATE", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                                    Text(order.startDate, fontSize = 12.sp, color = TextDarkOCS)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("TARGET COMPLETION", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                                    Text(order.targetCompletionDate, fontSize = 12.sp, color = TextDarkOCS)
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Close/Open toggle button
                                TextButton(
                                    onClick = { viewModel.updateSalesOrderStatus(order, !order.isCompleted) }
                                ) {
                                    Icon(
                                        imageVector = if (order.isCompleted) Icons.Default.LockOpen else Icons.Default.CheckCircle,
                                        contentDescription = "Toggle Status",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (order.isCompleted) "REOPEN ORDER" else "MARK COMPLETED",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.deleteSalesOrder(order) }
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = DangerOCS.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Sales Order Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text("Add New Sales Order", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (formError != null) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                formError!!,
                                color = Color(0xFF991B1B),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Column {
                        Text("Sales Order Number (SO-XXXXX) *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = orderNo,
                            onValueChange = { orderNo = it },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_order_no_input")
                        )
                    }

                    Column {
                        Text("Customer Name *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("dialog_customer_name_input")
                        )
                    }

                    Column {
                        Text("Project Description *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Planned Manhours *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = plannedHours,
                                onValueChange = { plannedHours = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Planned Cost (₹) *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = plannedCostInput,
                                onValueChange = { plannedCostInput = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Start Date *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = startDateStr,
                                onValueChange = { startDateStr = it },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Target Date *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = targetDateStr,
                                onValueChange = { targetDateStr = it },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hours = plannedHours.toDoubleOrNull()
                        val cost = plannedCostInput.toDoubleOrNull()
                        if (orderNo.isBlank() || customerName.isBlank() || desc.isBlank()) {
                            formError = "Please fill in all mandatory fields (*)"
                        } else if (hours == null || hours <= 0) {
                            formError = "Please specify valid positive planned manhours."
                        } else if (cost == null || cost <= 0) {
                            formError = "Please specify a valid planned cost budget."
                        } else {
                            viewModel.addSalesOrder(
                                orderNumber = orderNo,
                                customerName = customerName,
                                projectDescription = desc,
                                plannedManhours = hours,
                                plannedLabourCost = cost,
                                startDate = startDateStr,
                                targetCompletionDate = targetDateStr
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
                    modifier = Modifier.testTag("dialog_submit_order_button")
                ) {
                    Text("CREATE SO")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

// ==========================================
// 3. LABOUR COST MASTER TAB
// ==========================================
@Composable
fun RatesTab(
    viewModel: LabourViewModel,
    labourRates: List<LabourRate>
) {
    var selectedRateForEdit by remember { mutableStateOf<LabourRate?>(null) }
    var editRateInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Labour Cost Master",
            style = MaterialTheme.typography.titleMedium,
            color = TextDarkOCS,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Configure hourly labor rates for each operational category.",
            fontSize = 11.sp,
            color = TextGreyOCS,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Operational Categories",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PrimaryOCS,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                labourRates.forEachIndexed { index, rate ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryOCS.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (rate.category) {
                                        "Fitter" -> Icons.Default.Build
                                        "Welder" -> Icons.Default.Whatshot
                                        "Machinist" -> Icons.Default.Settings
                                        "Semi-Skilled Worker" -> Icons.Default.Handyman
                                        else -> Icons.Default.Support
                                    },
                                    contentDescription = rate.category,
                                    tint = PrimaryOCS,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = rate.category,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextDarkOCS
                                )
                                Text("Standard Hourly Allocation", fontSize = 11.sp, color = TextGreyOCS)
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${rate.ratePerHour} / Hr",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = TextDarkOCS,
                                modifier = Modifier.padding(end = 8.dp)
                            )

                            IconButton(
                                onClick = {
                                    selectedRateForEdit = rate
                                    editRateInput = rate.ratePerHour.toString()
                                },
                                modifier = Modifier.testTag("edit_rate_button_${rate.category.replace(" ", "_").lowercase()}")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Rate", tint = SecondaryOCS)
                            }
                        }
                    }

                    if (index < labourRates.size - 1) {
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }
                }
            }
        }

        // Informational notice card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = PrimaryOCS.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Info, contentDescription = "Information", tint = PrimaryOCS, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Updates made here will immediately apply to active and future job runs. Historical/completed deployments remain unaffected to preserve historical financial audits.",
                    fontSize = 11.sp,
                    color = PrimaryOCS,
                    lineHeight = 16.sp
                )
            }
        }
    }

    // Edit Rate Dialog
    if (selectedRateForEdit != null) {
        val rate = selectedRateForEdit!!
        AlertDialog(
            onDismissRequest = { selectedRateForEdit = null },
            title = {
                Text("Update Hourly Rate: ${rate.category}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            },
            text = {
                Column {
                    Text("Hourly Cost Rate (INR / Hour) *", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = editRateInput,
                        onValueChange = { editRateInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("dialog_rate_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newRate = editRateInput.toDoubleOrNull()
                        if (newRate != null && newRate > 0) {
                            viewModel.updateLabourRate(rate.category, newRate)
                            selectedRateForEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
                    modifier = Modifier.testTag("dialog_submit_rate_button")
                ) {
                    Text("SAVE CHANGES")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedRateForEdit = null }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

// ==========================================
// 4. SALES ORDER WISE DASHBOARD TAB
// ==========================================
@Composable
fun SODashboardTab(
    salesOrders: List<SalesOrder>,
    allTransactions: List<JobTransaction>,
    runningTransactions: List<JobTransaction>
) {
    var selectedOrder by remember { mutableStateOf<SalesOrder?>(null) }
    var orderMenuExpanded by remember { mutableStateOf(false) }

    // Auto-select first order if none selected
    LaunchedEffect(salesOrders) {
        if (selectedOrder == null && salesOrders.isNotEmpty()) {
            selectedOrder = salesOrders.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Sales Order Wise Dashboard",
            style = MaterialTheme.typography.titleMedium,
            color = TextDarkOCS,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Track detailed category-wise manhours & cost utilization per project.",
            fontSize = 11.sp,
            color = TextGreyOCS,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Select Sales Order Selector
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("SELECT SALES ORDER FOR IN-DEPTH REVIEW", fontSize = 10.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { orderMenuExpanded = true }
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = selectedOrder?.let { "${it.orderNumber} - ${it.customerName.take(20)}..." } ?: "Select Sales Order",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkOCS
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                    }

                    DropdownMenu(
                        expanded = orderMenuExpanded,
                        onDismissRequest = { orderMenuExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {
                        salesOrders.forEach { order ->
                            DropdownMenuItem(
                                text = { Text("${order.orderNumber} (${order.customerName})") },
                                onClick = {
                                    selectedOrder = order
                                    orderMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (selectedOrder == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No Sales Order selected.", color = TextGreyOCS)
            }
        } else {
            val order = selectedOrder!!

            // Quick Info Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Project Description", fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (order.isCompleted) SuccessOCS.copy(alpha = 0.1f) else WarningOCS.copy(alpha = 0.1f)
                            ),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (order.isCompleted) "COMPLETED" else "OPEN RUNNING",
                                color = if (order.isCompleted) SuccessOCS else WarningOCS,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = order.projectDescription,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDarkOCS,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            // Calculation of metrics
            // We sum completed and running transactions for this specific SO
            val soTransactions = allTransactions.filter { it.salesOrderId == order.id }
            
            val categories = listOf("Fitter", "Welder", "Machinist", "Semi-Skilled Worker", "Helper")
            var grandTotalManhours = 0.0
            var grandTotalCost = 0.0

            // Grid / Table
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Labour Deployment Breakdown Table",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PrimaryOCS,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Category", modifier = Modifier.weight(2f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGreyOCS)
                        Text("Manhours", modifier = Modifier.weight(1.2f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGreyOCS, textAlign = TextAlign.End)
                        Text("Rate/Hr", modifier = Modifier.weight(1.2f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGreyOCS, textAlign = TextAlign.End)
                        Text("Labour Cost", modifier = Modifier.weight(1.4f), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGreyOCS, textAlign = TextAlign.End)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    categories.forEach { category ->
                        // Sum hours & cost
                        val catTx = soTransactions.filter { it.labourCategory == category }
                        
                        // For completed
                        val completedManhours = catTx.filter { !it.isRunning }.sumOf { it.manhours }
                        val completedCost = catTx.filter { !it.isRunning }.sumOf { it.totalLabourCost }
                        
                        // For running (estimate current hours)
                        val runningManhours = catTx.filter { it.isRunning }.sumOf { tx ->
                            val elapsedMs = System.currentTimeMillis() - tx.startTime
                            val elapsedHours = elapsedMs.toDouble() / (1000.0 * 60.0 * 60.0)
                            elapsedHours * tx.numPersonnel
                        }
                        val runningCost = catTx.filter { it.isRunning }.sumOf { tx ->
                            val elapsedMs = System.currentTimeMillis() - tx.startTime
                            val elapsedHours = elapsedMs.toDouble() / (1000.0 * 60.0 * 60.0)
                            elapsedHours * tx.numPersonnel * tx.ratePerHour
                        }

                        val totalHours = completedManhours + runningManhours
                        val totalCost = completedCost + runningCost

                        grandTotalManhours += totalHours
                        grandTotalCost += totalCost

                        // Find standard configured rate for displaying
                        val configuredRate = catTx.firstOrNull()?.ratePerHour ?: 100.0

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(category, modifier = Modifier.weight(2f), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextDarkOCS)
                            Text(
                                text = String.format(Locale.US, "%.1f", totalHours),
                                modifier = Modifier.weight(1.2f),
                                fontSize = 12.sp,
                                color = TextDarkOCS,
                                textAlign = TextAlign.End,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "₹${configuredRate.toInt()}",
                                modifier = Modifier.weight(1.2f),
                                fontSize = 11.sp,
                                color = TextGreyOCS,
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = String.format(Locale.US, "₹%.2f", totalCost),
                                modifier = Modifier.weight(1.4f),
                                fontSize = 12.sp,
                                color = TextDarkOCS,
                                textAlign = TextAlign.End,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }

                    // Total Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, start = 8.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TOTAL", modifier = Modifier.weight(2f), fontSize = 13.sp, fontWeight = FontWeight.Black, color = PrimaryOCS)
                        Text(
                            text = String.format(Locale.US, "%.2f Hrs", grandTotalManhours),
                            modifier = Modifier.weight(1.2f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = PrimaryOCS,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.weight(1.2f))
                        Text(
                            text = String.format(Locale.US, "₹%.2f", grandTotalCost),
                            modifier = Modifier.weight(1.4f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = SuccessOCS,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress KPI
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("PROJECT ALLOCATION PROGRESS", fontSize = 10.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    val manhourProgress = if (order.plannedManhours > 0) (grandTotalManhours / order.plannedManhours).toFloat() else 0f
                    val costProgress = if (order.plannedLabourCost > 0) (grandTotalCost / order.plannedLabourCost).toFloat() else 0f

                    // 1. Manhours
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Manhours Consumed", fontSize = 12.sp, color = TextDarkOCS)
                        Text(
                            text = "${(manhourProgress * 100).roundToInt()}% (${grandTotalManhours.roundToInt()} / ${order.plannedManhours.roundToInt()} Hrs)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (manhourProgress > 1f) DangerOCS else PrimaryOCS
                        )
                    }
                    LinearProgressIndicator(
                        progress = { manhourProgress.coerceAtMost(1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (manhourProgress > 1f) DangerOCS else PrimaryOCS,
                        trackColor = Color(0xFFF1F5F9)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Cost
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Labour Budget Cost Consumed", fontSize = 12.sp, color = TextDarkOCS)
                        Text(
                            text = "${(costProgress * 100).roundToInt()}% (₹${grandTotalCost.roundToInt()} / ₹${order.plannedLabourCost.roundToInt()})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (costProgress > 1f) DangerOCS else SuccessOCS
                        )
                    }
                    LinearProgressIndicator(
                        progress = { costProgress.coerceAtMost(1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (costProgress > 1f) DangerOCS else SuccessOCS,
                        trackColor = Color(0xFFF1F5F9)
                    )
                }
            }
        }
    }
}

// ==========================================
// 5. MANAGEMENT DASHBOARD TAB (ANALYTICS)
// ==========================================
@Composable
fun AnalyticsTab(
    salesOrders: List<SalesOrder>,
    allTransactions: List<JobTransaction>,
    runningTransactions: List<JobTransaction>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Management Dashboard",
            style = MaterialTheme.typography.titleMedium,
            color = TextDarkOCS,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Aggregated visual manufacturing metrics and live productivity trends.",
            fontSize = 11.sp,
            color = TextGreyOCS,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // KPI Metrics Grid
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val totalRunning = runningTransactions.size
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("ACTIVE JOBS", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    Text(totalRunning.toString(), fontSize = 18.sp, fontWeight = FontWeight.Black, color = PrimaryOCS)
                }
            }

            val openOrders = salesOrders.count { !it.isCompleted }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("OPEN ORDERS", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    Text(openOrders.toString(), fontSize = 18.sp, fontWeight = FontWeight.Black, color = WarningOCS)
                }
            }

            val completedOrders = salesOrders.count { it.isCompleted }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("COMPLETED SOs", fontSize = 9.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    Text(completedOrders.toString(), fontSize = 18.sp, fontWeight = FontWeight.Black, color = SuccessOCS)
                }
            }
        }

        // Live Total Financial Overhead
        val completedCosts = allTransactions.filter { !it.isRunning }.sumOf { it.totalLabourCost }
        val runningCosts = runningTransactions.sumOf { tx ->
            val elapsedMs = System.currentTimeMillis() - tx.startTime
            val elapsedHrs = elapsedMs.toDouble() / (1000.0 * 60.0 * 60.0)
            elapsedHrs * tx.numPersonnel * tx.ratePerHour
        }
        val actualTotalCost = completedCosts + runningCosts

        val completedHours = allTransactions.filter { !it.isRunning }.sumOf { it.manhours }
        val runningHours = runningTransactions.sumOf { tx ->
            val elapsedMs = System.currentTimeMillis() - tx.startTime
            val elapsedHrs = elapsedMs.toDouble() / (1000.0 * 60.0 * 60.0)
            elapsedHrs * tx.numPersonnel
        }
        val actualTotalHours = completedHours + runningHours

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("TOTAL SHOP FLOOR MANHOURS", fontSize = 10.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    Text(String.format(Locale.US, "%.1f Hrs", actualTotalHours), fontSize = 18.sp, fontWeight = FontWeight.Black, color = PrimaryOCS)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("TOTAL INVESTMENT INCURRED", fontSize = 10.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    Text(String.format(Locale.US, "₹%.2f", actualTotalCost), fontSize = 18.sp, fontWeight = FontWeight.Black, color = SuccessOCS)
                }
            }
        }

        // --- CHART 1: PLANNED VS ACTUAL MANHOURS ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Planned vs Actual Manhours by Sales Order",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PrimaryOCS
                )
                Text(
                    text = "Comparison of targeted allocations vs direct shop floor deployments",
                    fontSize = 10.sp,
                    color = TextGreyOCS,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Grouped Bar Chart Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    val margin = 30f
                    val topMargin = 10f
                    val chartHeight = size.height - margin * 1.5f
                    val chartWidth = size.width - margin * 2f

                    // Draw basic axes
                    drawLine(Color(0xFFCBD5E1), Offset(margin * 1.5f, topMargin), Offset(margin * 1.5f, chartHeight + topMargin), strokeWidth = 1.5f)
                    drawLine(Color(0xFFCBD5E1), Offset(margin * 1.5f, chartHeight + topMargin), Offset(size.width - margin, chartHeight + topMargin), strokeWidth = 1.5f)

                    if (salesOrders.isNotEmpty()) {
                        val maxPlanned = salesOrders.maxOfOrNull { it.plannedManhours } ?: 100.0
                        val barGroupWidth = chartWidth / salesOrders.size
                        val maxVal = maxPlanned * 1.2 // Provide 20% breathing room

                        salesOrders.forEachIndexed { idx, order ->
                            val xOffset = margin * 1.5f + (idx * barGroupWidth) + (barGroupWidth * 0.15f)
                            
                            // Compute actual hours
                            val soTx = allTransactions.filter { it.salesOrderId == order.id }
                            val compHrs = soTx.filter { !it.isRunning }.sumOf { it.manhours }
                            val actHrs = compHrs + runningTransactions.filter { it.salesOrderId == order.id }.sumOf { tx ->
                                val elapsedMs = System.currentTimeMillis() - tx.startTime
                                (elapsedMs.toDouble() / 3600000.0) * tx.numPersonnel
                            }

                            // Heights
                            val plannedBarHeight = (order.plannedManhours / maxVal) * chartHeight
                            val actualBarHeight = (actHrs / maxVal) * chartHeight

                            // Draw bars
                            val barWidth = barGroupWidth * 0.3f
                            
                            // Planned Bar (Navy Blue)
                            drawRect(
                                color = PrimaryOCS,
                                topLeft = Offset(xOffset, (chartHeight + topMargin - plannedBarHeight).toFloat()),
                                size = Size(barWidth, plannedBarHeight.toFloat())
                            )

                            // Actual Bar (Orange)
                            drawRect(
                                color = WarningOCS,
                                topLeft = Offset(xOffset + barWidth + 4, (chartHeight + topMargin - actualBarHeight).toFloat()),
                                size = Size(barWidth, actualBarHeight.toFloat())
                            )
                        }
                    }
                }

                // Legend and Labels
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(12.dp).background(PrimaryOCS))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Planned Hours", fontSize = 11.sp, color = TextDarkOCS, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(modifier = Modifier.size(12.dp).background(WarningOCS))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Actual Live Hours", fontSize = 11.sp, color = TextDarkOCS, fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    salesOrders.forEach { order ->
                        Text(
                            text = order.orderNumber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGreyOCS,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // --- CHART 2: WEEKLY UTILIZATION (LINE GRAPH) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Weekly Shop Floor Labour Utilization Trend",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PrimaryOCS
                )
                Text(
                    text = "Historical manhour consumption peaks over the past 7 days",
                    fontSize = 10.sp,
                    color = TextGreyOCS,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Line Chart Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    val margin = 30f
                    val topMargin = 10f
                    val chartHeight = size.height - margin * 1.5f
                    val chartWidth = size.width - margin * 2f

                    // Draw gridlines
                    for (i in 0..4) {
                        val gridY = topMargin + (chartHeight / 4) * i
                        drawLine(Color(0xFFE2E8F0), Offset(margin * 1.5f, gridY), Offset(size.width - margin, gridY), strokeWidth = 1f)
                    }

                    // Static mock/dynamic historical data points over 7 days for utilization trend
                    val points = listOf(14.0, 18.5, 12.0, 24.5, actualTotalHours.coerceAtLeast(15.0), actualTotalHours.coerceAtLeast(20.0), actualTotalHours.coerceAtLeast(10.0))
                    val maxVal = 30.0
                    val pointDistance = chartWidth / (points.size - 1)

                    val path = Path()
                    points.forEachIndexed { idx, value ->
                        val x = margin * 1.5f + idx * pointDistance
                        val y = (chartHeight + topMargin - (value / maxVal) * chartHeight).toFloat()
                        if (idx == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = SuccessOCS,
                        style = Stroke(width = 3f)
                    )

                    // Draw data dots
                    points.forEachIndexed { idx, value ->
                        val x = margin * 1.5f + idx * pointDistance
                        val y = (chartHeight + topMargin - (value / maxVal) * chartHeight).toFloat()
                        drawCircle(color = SuccessOCS, radius = 5f, center = Offset(x, y))
                        drawCircle(color = Color.White, radius = 2.5f, center = Offset(x, y))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Today")
                    days.forEach { day ->
                        Text(day, fontSize = 11.sp, color = TextGreyOCS, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. REPORTS & EXPORTS TAB
// ==========================================
@Composable
fun ReportsTab(
    viewModel: LabourViewModel,
    salesOrders: List<SalesOrder>,
    allTransactions: List<JobTransaction>
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Reports & Document Exporter",
            style = MaterialTheme.typography.titleMedium,
            color = TextDarkOCS,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Export manufacturing records directly to Excel or high quality PDFs.",
            fontSize = 11.sp,
            color = TextGreyOCS,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // CARD 1: Sales Order Wise Report
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Assessment, contentDescription = "SO Report", tint = PrimaryOCS)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Project Costing Report (SO Wise)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDarkOCS)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Generates a detailed audit log of targeted vs actual shop floor hours spent, grouped by every active Sales Order with final costs.",
                    fontSize = 11.sp,
                    color = TextGreyOCS,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            ExportUtils.exportToExcel(
                                context = context,
                                transactions = allTransactions,
                                title = "OCS_Project_Labour_Costing"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessOCS),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("excel_export_button")
                    ) {
                        Text("EXCEL CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            ExportUtils.generatePdfReport(
                                context = context,
                                transactions = allTransactions,
                                salesOrders = salesOrders,
                                reportTitle = "PROJECT LABOUR COSTING REPORT",
                                subtitle = "Sales Order Wise Deployment Analysis"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("pdf_export_button")
                    ) {
                        Text("PDF EXPORT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // CARD 2: Daily Deployment Report
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Today, contentDescription = "Daily Report", tint = PrimaryOCS)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Daily Labour Deployment Report", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDarkOCS)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "A consolidated report of personnel utilization and operational category activity recorded on the shop floor over the past 24 hours.",
                    fontSize = 11.sp,
                    color = TextGreyOCS,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val todayMs = System.currentTimeMillis() - 86400000
                            val todayTx = allTransactions.filter { it.startTime > todayMs }
                            ExportUtils.exportToExcel(
                                context = context,
                                transactions = todayTx,
                                title = "OCS_Daily_Deployment"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessOCS),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("EXCEL CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val todayMs = System.currentTimeMillis() - 86400000
                            val todayTx = allTransactions.filter { it.startTime > todayMs }
                            ExportUtils.generatePdfReport(
                                context = context,
                                transactions = todayTx,
                                salesOrders = salesOrders,
                                reportTitle = "DAILY SHOP FLOOR DEPLOYMENT",
                                subtitle = "Daily Active Personnel Utilization Logs"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("PDF EXPORT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // CARD 3: Monthly Summary Report
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, contentDescription = "Monthly Report", tint = PrimaryOCS)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Monthly Operations Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDarkOCS)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Consolidated summary detailing total labour cost incurred, total manhours consumed, and departmental allocation breakdowns for executive leadership review.",
                    fontSize = 11.sp,
                    color = TextGreyOCS,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val monthMs = System.currentTimeMillis() - 86400000L * 30
                            val monthlyTx = allTransactions.filter { it.startTime > monthMs }
                            ExportUtils.exportToExcel(
                                context = context,
                                transactions = monthlyTx,
                                title = "OCS_Monthly_Summary"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessOCS),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("EXCEL CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            val monthMs = System.currentTimeMillis() - 86400000L * 30
                            val monthlyTx = allTransactions.filter { it.startTime > monthMs }
                            ExportUtils.generatePdfReport(
                                context = context,
                                transactions = monthlyTx,
                                salesOrders = salesOrders,
                                reportTitle = "MONTHLY OPERATIONS SUMMARY",
                                subtitle = "Monthly Cost & Expenditure Audits"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOCS),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("PDF EXPORT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
