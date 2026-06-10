package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.MonthlyProfitBarChart
import com.example.ui.components.ProfitVsExpensesChart
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.Screen
import com.example.utils.ExportUtils
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(viewModel: AppViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val context = LocalContext.current

    Scaffold(
        bottomBar = {
            if (currentScreen != Screen.Login) {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentScreen == Screen.Dashboard,
                        onClick = { viewModel.navigateTo(Screen.Dashboard) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                        label = { Text("Dashboard", fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Inventory,
                        onClick = { viewModel.navigateTo(Screen.Inventory) },
                        icon = { Icon(Icons.Default.List, contentDescription = "Inventory") },
                        label = { Text("Stock", fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Sales,
                        onClick = { viewModel.navigateTo(Screen.Sales) },
                        icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Sales") },
                        label = { Text("Sales", fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Calendar,
                        onClick = { viewModel.navigateTo(Screen.Calendar) },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = "Calendar") },
                        label = { Text("Calendar", fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Suppliers,
                        onClick = { viewModel.navigateTo(Screen.Suppliers) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Suppliers") },
                        label = { Text("Suppliers", fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Expenses,
                        onClick = { viewModel.navigateTo(Screen.Expenses) },
                        icon = { Icon(Icons.Default.Warning, contentDescription = "Expenses") },
                        label = { Text("Expenses", fontSize = 11.sp) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.Login -> LoginScreen(viewModel)
                Screen.Dashboard -> DashboardScreen(viewModel)
                Screen.Inventory -> InventoryScreen(viewModel)
                Screen.Sales -> SalesScreen(viewModel)
                Screen.Calendar -> CalendarScreen(viewModel)
                Screen.Suppliers -> SuppliersScreen(viewModel)
                Screen.Expenses -> ExpensesScreen(viewModel)
                Screen.AdminSettings -> AdminSettingsScreen(viewModel)
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: AppViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Admin") }
    var isRegistering by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            // Elegant Visual branding Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = "App Logo",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "INVENTO STOCK",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Modern Inventory & Cashflow Intelligence",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))

            // Card inputs
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRegistering) "Create Register Account" else "Sign In",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isRegistering) {
                        Text(
                            text = "Choose System Role:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedRole == "Admin", onClick = { selectedRole = "Admin" })
                                Text("Admin", style = MaterialTheme.typography.bodyMedium)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = selectedRole == "Staff", onClick = { selectedRole = "Staff" })
                                Text("Staff", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (isRegistering) {
                                viewModel.register(username, password, selectedRole,
                                    onSuccess = {
                                        Toast.makeText(context, "Registration Successful! Log in now.", Toast.LENGTH_SHORT).show()
                                        isRegistering = false
                                        password = ""
                                    },
                                    onError = { err ->
                                        Toast.makeText(context, "Error: $err", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            } else {
                                viewModel.login(username, password,
                                    onSuccess = {
                                        Toast.makeText(context, "Welcome $username!", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { err ->
                                        Toast.makeText(context, "Error: $err", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(if (isRegistering) "Register" else "Login")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(onClick = { isRegistering = !isRegistering }) {
                        Text(if (isRegistering) "Already have an account? Sign In" else "Create a staff/admin account")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Demo Credentials assist options
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().clickable {
                    username = "admin"
                    password = "admin123"
                    viewModel.login(username, password, {}, {})
                }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lock, contentDescription = "Demo Account", tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Demo Account Available (Tap to Quick Login)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Text("• Admin: admin / admin123\n• Staff: staff / staff123", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(viewModel: AppViewModel) {
    val products by viewModel.products.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Calculations
    val totalStockValue = products.sumOf { it.buyingPrice * it.quantity }
    
    // Daily calculation
    val todayStart = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    
    val dailySalesToday = sales.filter { it.timestamp >= todayStart }
    val dailySalesRevenue = dailySalesToday.sumOf { it.sellingPrice * it.quantity }
    val dailySalesProfit = dailySalesToday.sumOf { (it.sellingPrice - it.buyingPrice) * it.quantity }

    // Suppliers calculations
    val totalUnpaidSupplierBalance = suppliers.sumOf { it.remainingBalance }
    val now = System.currentTimeMillis()
    val overdueSuppliersList = suppliers.filter { it.remainingBalance > 0 && it.dueDate < now }

    // Profit and Cost for charts
    // Total gross profits
    val totalGrossProfitAllTime = sales.sumOf { (it.sellingPrice - it.buyingPrice) * it.quantity }
    val totalExpensesAllTime = expenses.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Welcome Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome Back,",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = currentUser?.username?.replaceFirstChar { it.uppercase() } ?: "User",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Role: ${currentUser?.role ?: "Staff"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { viewModel.navigateTo(Screen.Calendar) }) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = "Activity Calendar",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = { viewModel.navigateTo(Screen.AdminSettings) }) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Admin Area",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = { viewModel.logout() }) {
                Icon(
                    Icons.Default.ExitToApp,
                    contentDescription = "Logout",
                    tint = Color.Gray
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Notifications and Low Stock alert bar
        if (notifications.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Alerts",
                        tint = Color(0xFFEF4444)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Live Active Feed:",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = notifications.firstOrNull() ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        // Summary Cards Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Stock Value
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Stock Value", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "৳${String.format("%.2f", totalStockValue)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Current assets", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Color.Gray)
                }
            }

            // Daily Sales & Profit
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Daily Sales (Profit)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "৳${String.format("%.1f", dailySalesRevenue)} (৳${String.format("%.1f", dailySalesProfit)})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF10B981)
                    )
                    Text("${dailySalesToday.size} orders today", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // History Calendar Card
        Card(
            onClick = { viewModel.navigateTo(Screen.Calendar) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.tertiary, shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Calendar",
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "History Ledger Calendar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Check daily customer sales, buying details, cogs, profit margins & expenses diary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Navigate",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Supplier Balances Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Unpaid Supplier Balance",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (overdueSuppliersList.isNotEmpty()) Color(0xFFEF4444) else Color(0xFF10B981),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (overdueSuppliersList.isNotEmpty()) "OVERDUE BILLS" else "HEALTHY",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "৳${String.format("%.2f", totalUnpaidSupplierBalance)}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (overdueSuppliersList.isNotEmpty()) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface
                )
                
                if (overdueSuppliersList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Attention required on ${overdueSuppliersList.size} supplies! Overdue lines highlighted below in red.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CHARTS: Monthly Profits
        // Let's pass mock/historic data
        MonthlyProfitBarChart(
            profits = listOf(1420.0, 1680.0, 1100.0, 1550.0, 1780.0, maxOf(100.0, totalGrossProfitAllTime)),
            labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // CHARTS: Profit vs Expenses
        ProfitVsExpensesChart(
            profit = totalGrossProfitAllTime,
            expenses = totalExpensesAllTime
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun InventoryScreen(viewModel: AppViewModel) {
    val products by viewModel.products.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val isAdmin = viewModel.isAdmin()
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var filterLowStock by remember { mutableStateOf(false) }

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var productToEdit by remember { mutableStateOf<Product?>(null) }

    // Dialog state controllers
    var nameInput by remember { mutableStateOf("") }
    var quantityInput by remember { mutableStateOf("0") }
    var buyingPriceInput by remember { mutableStateOf("0.0") }
    var sellingPriceInput by remember { mutableStateOf("0.0") }
    var thresholdInput by remember { mutableStateOf("5") }

    val suppliers by viewModel.suppliers.collectAsState()
    var showRestockDialog by remember { mutableStateOf(false) }
    var productToRestock by remember { mutableStateOf<Product?>(null) }
    var restockSupplierId by remember { mutableStateOf<Int?>(null) }
    var restockQuantityInput by remember { mutableStateOf("10") }
    var restockBuyingPriceInput by remember { mutableStateOf("") }
    var restockSellingPriceInput by remember { mutableStateOf("") }
    var restockSupplierDropdownExpanded by remember { mutableStateOf(false) }

    val filteredProducts = products.filter {
        it.name.contains(searchQuery, ignoreCase = true) &&
                (!filterLowStock || (it.quantity <= it.lowStockThreshold))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Page Title & CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Product Inventory", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Track quantities and cost metrics", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            
            // Only Admin can add stock files
            if (isAdmin) {
                Button(
                    onClick = {
                        nameInput = ""
                        quantityInput = "10"
                        buyingPriceInput = "1.0"
                        sellingPriceInput = "2.0"
                        thresholdInput = "5"
                        showAddDialog = true
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Product")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar & Filter switch
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search products...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Show Low Stock Alerts Only", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = filterLowStock,
                onCheckedChange = { filterLowStock = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFF59E0B))
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Info, contentDescription = "No Item", tint = Color.LightGray, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No products found.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredProducts) { prod ->
                    val isLowStock = prod.quantity <= prod.lowStockThreshold
                    
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isLowStock) Color(0xFFFFF3CD) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isAdmin) {
                                    productToEdit = prod
                                    nameInput = prod.name
                                    quantityInput = prod.quantity.toString()
                                    buyingPriceInput = prod.buyingPrice.toString()
                                    sellingPriceInput = prod.sellingPrice.toString()
                                    thresholdInput = prod.lowStockThreshold.toString()
                                    showEditDialog = true
                                } else {
                                    // Staff cannot edit
                                    Toast.makeText(context, "Only Admin accounts can modify or delete stock records.", Toast.LENGTH_SHORT).show()
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = prod.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLowStock) Color(0xFF856404) else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isLowStock) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFDC2626), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("LOW STOCK", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row {
                                        Text("Qty: ${prod.quantity} • ", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Sale Price: ৳${prod.sellingPrice}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    
                                    // Role-Based View: Hide buying price from Staff role
                                    if (isAdmin) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Cost: ৳${prod.buyingPrice} • Unit Profit: ৳${String.format("%.2f", prod.sellingPrice - prod.buyingPrice)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = Color.Gray
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Cost metrics: [ADMIN ONLY]",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = Color.LightGray
                                        )
                                    }
                                }
    
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (isAdmin) "৳${String.format("%.1f", prod.quantity * prod.buyingPrice)}" else "N/A",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (isAdmin) "Asset Value" else "Secured Node",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                        color = Color.Gray
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        productToRestock = prod
                                        restockQuantityInput = "10"
                                        restockBuyingPriceInput = prod.buyingPrice.toString()
                                        restockSellingPriceInput = prod.sellingPrice.toString()
                                        restockSupplierId = suppliers.firstOrNull()?.id
                                        showRestockDialog = true
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ShoppingCart,
                                        contentDescription = "Buy",
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Buy / Restock Option", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Product Dialog
        if (showAddDialog) {
            Dialog(onDismissRequest = { showAddDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Add New Product", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = quantityInput, onValueChange = { quantityInput = it }, label = { Text("Quantity") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = buyingPriceInput, onValueChange = { buyingPriceInput = it }, label = { Text("Buying Price (৳)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = sellingPriceInput, onValueChange = { sellingPriceInput = it }, label = { Text("Selling Price (৳)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = thresholdInput, onValueChange = { thresholdInput = it }, label = { Text("Low Stock Threshold") }, modifier = Modifier.fillMaxWidth())
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(onClick = {
                                val qty = quantityInput.toIntOrNull() ?: 0
                                val buyPrice = buyingPriceInput.toDoubleOrNull() ?: 0.0
                                val sellPrice = sellingPriceInput.toDoubleOrNull() ?: 0.0
                                val thresh = thresholdInput.toIntOrNull() ?: 5
                                if (nameInput.isNotBlank()) {
                                    viewModel.addProduct(nameInput, qty, buyPrice, sellPrice, thresh)
                                    showAddDialog = false
                                } else {
                                    Toast.makeText(context, "Please enter product name", Toast.LENGTH_SHORT).show()
                                }
                            }) { Text("Save") }
                        }
                    }
                }
            }
        }

        // Edit/Delete Product Dialog
        if (showEditDialog && productToEdit != null) {
            Dialog(onDismissRequest = { showEditDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Edit Stock Product", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = quantityInput, onValueChange = { quantityInput = it }, label = { Text("Quantity") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = buyingPriceInput, onValueChange = { buyingPriceInput = it }, label = { Text("Buying Price (৳)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = sellingPriceInput, onValueChange = { sellingPriceInput = it }, label = { Text("Selling Price (৳)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = thresholdInput, onValueChange = { thresholdInput = it }, label = { Text("Low Stock Threshold") }, modifier = Modifier.fillMaxWidth())
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = {
                                    viewModel.deleteProduct(productToEdit!!)
                                    showEditDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Delete")
                            }
                            Row {
                                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(onClick = {
                                    val qty = quantityInput.toIntOrNull() ?: 0
                                    val buyPrice = buyingPriceInput.toDoubleOrNull() ?: 0.0
                                    val sellPrice = sellingPriceInput.toDoubleOrNull() ?: 0.0
                                    val thresh = thresholdInput.toIntOrNull() ?: 5
                                    if (nameInput.isNotBlank()) {
                                        val u = productToEdit!!.copy(
                                            name = nameInput.trim(),
                                            quantity = qty,
                                            buyingPrice = buyPrice,
                                            sellingPrice = sellPrice,
                                            lowStockThreshold = thresh
                                        )
                                        viewModel.updateProduct(u)
                                        showEditDialog = false
                                    }
                                }) { Text("Update") }
                            }
                        }
                    }
                }
            }
        }

        // Restock Product Dialog
        if (showRestockDialog && productToRestock != null) {
            val prod = productToRestock!!
            Dialog(onDismissRequest = { showRestockDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Supplier Stock Purchase", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Product: ${prod.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Dropdown select for Supplier
                        Text("Select Vendor Supplier:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.align(Alignment.Start), color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        if (suppliers.isEmpty()) {
                            Text(
                                "⚠️ No registered suppliers! Go to the 'Suppliers' tab to add a vendor supplier first.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            val selectedSupplier = suppliers.find { it.id == restockSupplierId }
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { restockSupplierDropdownExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(selectedSupplier?.name ?: "Choose Supplier...")
                                }
                                DropdownMenu(
                                    expanded = restockSupplierDropdownExpanded,
                                    onDismissRequest = { restockSupplierDropdownExpanded = false }
                                ) {
                                    suppliers.forEach { sup ->
                                        DropdownMenuItem(
                                            text = { Text("${sup.name} (${sup.contact})") },
                                            onClick = {
                                                restockSupplierId = sup.id
                                                restockSupplierDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = restockQuantityInput,
                            onValueChange = { restockQuantityInput = it },
                            label = { Text("Quantity to Buy") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = restockBuyingPriceInput,
                            onValueChange = { restockBuyingPriceInput = it },
                            label = { Text("Unit Buying Price (৳)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = restockSellingPriceInput,
                            onValueChange = { restockSellingPriceInput = it },
                            label = { Text("Set Selling Price (৳)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        // Live metrics summary card
                        val qty = restockQuantityInput.toIntOrNull() ?: 0
                        val unitBuy = restockBuyingPriceInput.toDoubleOrNull() ?: 0.0
                        val unitSell = restockSellingPriceInput.toDoubleOrNull() ?: 0.0
                        
                        val totalCost = qty * unitBuy
                        val newQtyOfProduct = prod.quantity + qty
                        val weightedUnitCost = if (newQtyOfProduct > 0) {
                            ((prod.quantity * prod.buyingPrice) + totalCost) / newQtyOfProduct
                        } else {
                            unitBuy
                        }
                        val projectedProfit = unitSell - weightedUnitCost

                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Cost Calculations & Projections", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Purchase Bill:", style = MaterialTheme.typography.bodySmall)
                                    Text("৳${String.format("%.2f", totalCost)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("New Average Unit Cost:", style = MaterialTheme.typography.bodySmall)
                                    Text("৳${String.format("%.2f", weightedUnitCost)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF4F46E5))
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("New unit margin forecast:", style = MaterialTheme.typography.bodySmall)
                                    Text("৳${String.format("%.2f", projectedProfit)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (projectedProfit >= 0) Color(0xFF10B981) else Color(0xFFEF4444))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { showRestockDialog = false }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = {
                                    val supplierId = restockSupplierId
                                    if (supplierId == null) {
                                        Toast.makeText(context, "Please select database supplier", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    if (qty <= 0) {
                                        Toast.makeText(context, "Please provide quantity higher than 0", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    if (unitBuy <= 0.0) {
                                        Toast.makeText(context, "Please provide unit buying cost", Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    viewModel.buyProductFromSupplier(
                                        productId = prod.id,
                                        supplierId = supplierId,
                                        quantity = qty,
                                        unitBuyingPrice = unitBuy,
                                        newSellingPrice = unitSell
                                    ) { res ->
                                        if (res.isSuccess) {
                                            showRestockDialog = false
                                        } else {
                                            Toast.makeText(context, "Error restocking product", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                enabled = (restockSupplierId != null)
                            ) {
                                Text("Confirm & Log")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen(viewModel: AppViewModel) {
    val sales by viewModel.sales.collectAsState()
    val products by viewModel.products.collectAsState()
    val isAdmin = viewModel.isAdmin()

    var searchQuery by remember { mutableStateOf("") }
    var showAddSaleDialog by remember { mutableStateOf(false) }

    // Forms
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var quantityInput by remember { mutableStateOf("1") }
    var customerInput by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var customerContactInput by remember { mutableStateOf("") }
    var customerEmailInput by remember { mutableStateOf("") }
    var customerNotesInput by remember { mutableStateOf("") }
    var suggestDropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    // Filtered by customer tracking
    val filteredSales = sales.filter {
        it.customerName.contains(searchQuery, ignoreCase = true) ||
                it.productName.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Sales Register", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Log outbound customer purchases", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Button(
                onClick = {
                    val defaultProd = products.firstOrNull()
                    selectedProduct = defaultProd
                    quantityInput = "1"
                    customerInput = ""
                    priceInput = defaultProd?.sellingPrice?.toString() ?: ""
                    customerContactInput = ""
                    customerEmailInput = ""
                    customerNotesInput = ""
                    showAddSaleDialog = true
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Sale")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Log Sale")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Customer Search / Customer Tracker Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by customer or product name...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search orders") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredSales.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "No Sales", tint = Color.LightGray, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No customer transactions recorded yet.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredSales) { sale ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sale.productName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                    Text("Customer: ${sale.customerName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (sale.customerContact.isNotEmpty()) {
                                        Text("Contact: ${sale.customerContact}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (sale.customerEmail.isNotEmpty()) {
                                        Text("Email: ${sale.customerEmail}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (sale.customerNotes.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text("Notes: ${sale.customerNotes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "৳${String.format("%.2f", sale.sellingPrice * sale.quantity)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF10B981)
                                    )
                                    Text(
                                        text = "${sale.quantity} units",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = Color.Gray
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dateFormat.format(Date(sale.timestamp)),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = Color.Gray
                                )
                                
                                if (isAdmin) {
                                    val markup = (sale.sellingPrice - sale.buyingPrice) * sale.quantity
                                    Text(
                                        text = "COGS: ৳${String.format("%.1f", sale.buyingPrice * sale.quantity)} • Profit: +৳${String.format("%.1f", markup)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0D9488) // teal visual
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Sale Dialog
        if (showAddSaleDialog) {
            Dialog(onDismissRequest = { showAddSaleDialog = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Record New Customer Sale", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Product Suggester Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { suggestDropdownExpanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(selectedProduct?.name ?: "Select Product...")
                            }
                            DropdownMenu(
                                expanded = suggestDropdownExpanded,
                                onDismissRequest = { suggestDropdownExpanded = false }
                            ) {
                                products.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text("${p.name} (Qty: ${p.quantity})") },
                                        onClick = {
                                            selectedProduct = p
                                            priceInput = p.sellingPrice.toString()
                                            suggestDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        if (selectedProduct != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Default price: ৳${selectedProduct!!.sellingPrice} • Stock: ${selectedProduct!!.quantity} available",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.align(Alignment.Start)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it },
                            label = { Text("Selling Unit Price (৳)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = quantityInput,
                            onValueChange = { quantityInput = it },
                            label = { Text("Quantity") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customerInput,
                            onValueChange = { customerInput = it },
                            label = { Text("Customer Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customerContactInput,
                            onValueChange = { customerContactInput = it },
                            label = { Text("Customer Contact/Phone") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customerEmailInput,
                            onValueChange = { customerEmailInput = it },
                            label = { Text("Customer Email (Optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = customerNotesInput,
                            onValueChange = { customerNotesInput = it },
                            label = { Text("Customer Address/Notes") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { showAddSaleDialog = false }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(onClick = {
                                val p = selectedProduct
                                val qty = quantityInput.toIntOrNull() ?: 1
                                val customPrice = priceInput.toDoubleOrNull()
                                if (p == null) {
                                    Toast.makeText(context, "Please select product first", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (customerInput.isBlank()) {
                                    Toast.makeText(context, "Please provide customer name", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.registerSale(
                                    productId = p.id,
                                    quantity = qty,
                                    customerName = customerInput,
                                    customerContact = customerContactInput,
                                    customerEmail = customerEmailInput,
                                    customerNotes = customerNotesInput,
                                    customPrice = customPrice
                                ) { result ->
                                    if (result.isSuccess) {
                                        showAddSaleDialog = false
                                    } else {
                                        Toast.makeText(context, result.exceptionOrNull()?.message ?: "Sales error", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }) { Text("Confirm Sale") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuppliersScreen(viewModel: AppViewModel) {
    val suppliers by viewModel.suppliers.collectAsState()
    val transactions by viewModel.supplierTransactions.collectAsState()
    val isAdmin = viewModel.isAdmin()

    var showAddSupplierDialog by remember { mutableStateOf(false) }
    var selectedSupplierForDetails by remember { mutableStateOf<Supplier?>(null) }
    
    // Purchase & Payment sheets
    var showPurchaseDialog by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    // Forms
    var nameInput by remember { mutableStateOf("") }
    var contactInput by remember { mutableStateOf("") }
    var billingDueInDays by remember { mutableStateOf("7") }

    var purchaseAmount by remember { mutableStateOf("") }
    var purchaseDesc by remember { mutableStateOf("") }

    var paymentAmount by remember { mutableStateOf("") }

    val products by viewModel.products.collectAsState()
    var purchaseTypeTab by remember { mutableStateOf(0) } // 0 = Registered Product, 1 = Miscellaneous
    var selectedProductIdForPurchase by remember { mutableStateOf<Int?>(null) }
    var purchaseProductDropdownExpanded by remember { mutableStateOf(false) }
    var purchaseUnitQtyInput by remember { mutableStateOf("10") }
    var purchaseUnitBuyingPriceInput by remember { mutableStateOf("") }
    var purchaseProductSellingPriceInput by remember { mutableStateOf("") }

    val context = LocalContext.current
    val now = System.currentTimeMillis()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Supplier Accounts", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Manage supplier purchase lines", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            if (isAdmin) {
                Button(
                    onClick = {
                        nameInput = ""
                        contactInput = ""
                        billingDueInDays = "7"
                        showAddSupplierDialog = true
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Supplier")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Vendor")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (suppliers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Person, contentDescription = "No Suppliers", tint = Color.LightGray, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No supplier accounts pre-registered.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(suppliers) { sup ->
                    val isPastDue = sup.remainingBalance > 0 && sup.dueDate < now
                    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val dueString = formatter.format(Date(sup.dueDate))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isPastDue) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSupplierForDetails = sup }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sup.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPastDue) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text("Contact: ${sup.contact}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Due Date: $dueString",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPastDue) Color(0xFFC62828) else Color.Gray
                                    )
                                }
                                
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "৳${String.format("%.2f", sup.remainingBalance)}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (sup.remainingBalance > 0) {
                                            if (isPastDue) Color(0xFFD32F2F) else Color(0xFFD97706)
                                        } else Color(0xFF10B981)
                                    )
                                    Text(
                                        text = "Remaining",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                        color = Color.Gray
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Purchase & payments buttons and One-click Quick mark as paid
                                if (sup.remainingBalance > 0) {
                                    Button(
                                        onClick = { viewModel.markSupplierAsFullyPaid(sup.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = "Mark Paid", modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Quick Pay", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        selectedSupplierForDetails = sup
                                        purchaseAmount = ""
                                        purchaseDesc = ""
                                        if (products.isNotEmpty()) {
                                            purchaseTypeTab = 0
                                            val firstProd = products.first()
                                            selectedProductIdForPurchase = firstProd.id
                                            purchaseUnitQtyInput = "10"
                                            purchaseUnitBuyingPriceInput = firstProd.buyingPrice.toString()
                                            purchaseProductSellingPriceInput = firstProd.sellingPrice.toString()
                                        } else {
                                            purchaseTypeTab = 1
                                        }
                                        showPurchaseDialog = true
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Log Supply", fontSize = 11.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        selectedSupplierForDetails = sup
                                        paymentAmount = ""
                                        showPaymentDialog = true
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Log Pay", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sub Detail Sheet / Dialog
        if (selectedSupplierForDetails != null) {
            val sup = selectedSupplierForDetails!!
            val supTx = transactions.filter { it.supplierId == sup.id }
            val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            Dialog(onDismissRequest = { selectedSupplierForDetails = null }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .heightIn(max = 500.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(sup.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Contact: ${sup.contact}", style = MaterialTheme.typography.bodySmall)
                        Text("Purchases Total: ৳${sup.totalPurchases}", style = MaterialTheme.typography.bodySmall)
                        Text("Paid Total: ৳${sup.totalPaid}", style = MaterialTheme.typography.bodySmall)
                        Text("Due Balance: ৳${sup.remainingBalance}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Supplier Payment History", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        
                        Divider(modifier = Modifier.padding(vertical = 8.dp))

                        if (supTx.isEmpty()) {
                            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                Text("No payment history.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                items(supTx) { tx ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(tx.type, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (tx.type == "PURCHASE") Color(0xFFEF4444) else Color(0xFF10B981))
                                            Text(formatter.format(Date(tx.timestamp)), style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Color.Gray)
                                        }
                                        Text("৳${tx.amount}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            if (isAdmin) {
                                TextButton(
                                    onClick = {
                                        viewModel.deleteSupplier(sup)
                                        selectedSupplierForDetails = null
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                                ) {
                                    Text("Remove")
                                }
                            }
                            TextButton(onClick = { selectedSupplierForDetails = null }) {
                                Text("Close")
                            }
                        }
                    }
                }
            }
        }

        // Add Supplier Dialog
        if (showAddSupplierDialog) {
            Dialog(onDismissRequest = { showAddSupplierDialog = false }) {
                Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Register Vendor Supplier", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Supplier Name") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = contactInput, onValueChange = { contactInput = it }, label = { Text("Contact info (Phone/Email)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = billingDueInDays, onValueChange = { billingDueInDays = it }, label = { Text("Payments Due In (Days)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { showAddSupplierDialog = false }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(onClick = {
                                val dueDays = billingDueInDays.toIntOrNull() ?: 7
                                if (nameInput.isNotBlank() && contactInput.isNotBlank()) {
                                    viewModel.addSupplier(nameInput, contactInput, dueDays)
                                    showAddSupplierDialog = false
                                } else {
                                    Toast.makeText(context, "Provide Name & Contact info", Toast.LENGTH_SHORT).show()
                                }
                            }) { Text("Register") }
                        }
                    }
                }
            }
        }

        // Add Supplier Purchase Supply Dialog
        if (showPurchaseDialog && selectedSupplierForDetails != null) {
            Dialog(onDismissRequest = { showPurchaseDialog = false }) {
                Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("Log Supplier Purchase", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Supplier: ${selectedSupplierForDetails!!.name}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))

                        if (products.isNotEmpty()) {
                            // Tab Selection
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (purchaseTypeTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { purchaseTypeTab = 0 }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Restock Product",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (purchaseTypeTab == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            if (purchaseTypeTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { purchaseTypeTab = 1 }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Custom Expense",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (purchaseTypeTab == 1) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        } else {
                            // Force miscellaneous tab if no products are in DB
                            purchaseTypeTab = 1
                        }

                        if (purchaseTypeTab == 0 && products.isNotEmpty()) {
                            // RESTOCK PRODUCT CONTENT
                            val chosenProduct = products.find { it.id == selectedProductIdForPurchase }
                            
                            Text("Select Registered Product:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { purchaseProductDropdownExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(chosenProduct?.name ?: "Choose Product...")
                                }
                                DropdownMenu(
                                    expanded = purchaseProductDropdownExpanded,
                                    onDismissRequest = { purchaseProductDropdownExpanded = false }
                                ) {
                                    products.forEach { p ->
                                        DropdownMenuItem(
                                            text = { Text("${p.name} (Qty: ${p.quantity})") },
                                            onClick = {
                                                selectedProductIdForPurchase = p.id
                                                purchaseUnitBuyingPriceInput = p.buyingPrice.toString()
                                                purchaseProductSellingPriceInput = p.sellingPrice.toString()
                                                purchaseProductDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = purchaseUnitQtyInput,
                                onValueChange = { purchaseUnitQtyInput = it },
                                label = { Text("Quantity to Buy") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = purchaseUnitBuyingPriceInput,
                                onValueChange = { purchaseUnitBuyingPriceInput = it },
                                label = { Text("Unit Buying Price (৳)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = purchaseProductSellingPriceInput,
                                onValueChange = { purchaseProductSellingPriceInput = it },
                                label = { Text("Set Selling Price (৳)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Projected cost details
                            val qty = purchaseUnitQtyInput.toIntOrNull() ?: 0
                            val uBuy = purchaseUnitBuyingPriceInput.toDoubleOrNull() ?: 0.0
                            val uSell = purchaseProductSellingPriceInput.toDoubleOrNull() ?: 0.0
                            val totalPurchaseCost = qty * uBuy

                            if (chosenProduct != null) {
                                val combinedQty = chosenProduct.quantity + qty
                                val estNewCost = if (combinedQty > 0) {
                                    ((chosenProduct.quantity * chosenProduct.buyingPrice) + totalPurchaseCost) / combinedQty
                                } else {
                                    uBuy
                                }
                                val projectedProfitMargin = uSell - estNewCost

                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Cost Calculations & Projections", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Total Purchase Bill:", style = MaterialTheme.typography.bodySmall)
                                            Text("৳${String.format("%.2f", totalPurchaseCost)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("New Average Unit Cost:", style = MaterialTheme.typography.bodySmall)
                                            Text("৳${String.format("%.2f", estNewCost)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF4F46E5))
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("New unit margin forecast:", style = MaterialTheme.typography.bodySmall)
                                            Text("৳${String.format("%.2f", projectedProfitMargin)}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (projectedProfitMargin >= 0) Color(0xFF10B981) else Color(0xFFEF4444))
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(20.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { showPurchaseDialog = false }) { Text("Cancel") }
                                Spacer(modifier = Modifier.width(12.dp))
                                Button(
                                    onClick = {
                                        val pId = selectedProductIdForPurchase
                                        if (pId == null) {
                                            Toast.makeText(context, "Select product first", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        if (qty <= 0) {
                                            Toast.makeText(context, "Quantity must be greater than zero", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        if (uBuy <= 0.0) {
                                            Toast.makeText(context, "Enter unit buying price", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        viewModel.buyProductFromSupplier(
                                            productId = pId,
                                            supplierId = selectedSupplierForDetails!!.id,
                                            quantity = qty,
                                            unitBuyingPrice = uBuy,
                                            newSellingPrice = uSell
                                        ) { res ->
                                            if (res.isSuccess) {
                                                showPurchaseDialog = false
                                            } else {
                                                Toast.makeText(context, "Error restocking product: ${res.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    enabled = (selectedProductIdForPurchase != null)
                                ) {
                                    Text("Log Product Purchase")
                                }
                            }

                        } else {
                            // CUSTOM / EXPENSE CONTENT
                            OutlinedTextField(value = purchaseAmount, onValueChange = { purchaseAmount = it }, label = { Text("Purchase Amount (৳)") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(value = purchaseDesc, onValueChange = { purchaseDesc = it }, label = { Text("Item details / batch notes") }, modifier = Modifier.fillMaxWidth())
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                TextButton(onClick = { showPurchaseDialog = false }) { Text("Cancel") }
                                Spacer(modifier = Modifier.width(12.dp))
                                Button(onClick = {
                                    val amt = purchaseAmount.toDoubleOrNull() ?: 0.0
                                    if (amt > 0) {
                                        viewModel.recordSupplierPurchase(selectedSupplierForDetails!!.id, amt, purchaseDesc)
                                        showPurchaseDialog = false
                                    } else {
                                        Toast.makeText(context, "Please enter purchase amount", Toast.LENGTH_SHORT).show()
                                    }
                                }) { Text("Confirm Purchase") }
                            }
                        }
                    }
                }
            }
        }

        // Add Supplier Payment Dialog
        if (showPaymentDialog && selectedSupplierForDetails != null) {
            Dialog(onDismissRequest = { showPaymentDialog = false }) {
                Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Log Payment Transaction", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Outstanding balance is ৳${selectedSupplierForDetails!!.remainingBalance}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(value = paymentAmount, onValueChange = { paymentAmount = it }, label = { Text("Payment Amount (৳)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { showPaymentDialog = false }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(onClick = {
                                val amt = paymentAmount.toDoubleOrNull() ?: 0.0
                                if (amt > 0) {
                                    viewModel.recordSupplierPayment(selectedSupplierForDetails!!.id, amt)
                                    showPaymentDialog = false
                                }
                            }) { Text("Confirm Payment") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpensesScreen(viewModel: AppViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    val isAdmin = viewModel.isAdmin()

    var showAddExpenseDialog by remember { mutableStateOf(false) }

    // Forms
    var amountInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Utilities") }
    var descInput by remember { mutableStateOf("") }

    val categories = listOf("Utilities", "Rent", "Shipping", "Salaries", "Marketing", "Other")
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Operating Expenses", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text("Log business operational costs", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            if (isAdmin) {
                Button(
                    onClick = {
                        amountInput = ""
                        descInput = ""
                        selectedCategory = "Utilities"
                        showAddExpenseDialog = true
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Log Expense")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Expense")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (expenses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Warning, contentDescription = "No Expenses", tint = Color.LightGray, modifier = Modifier.size(60.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No expenses logged for this month.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(expenses) { exp ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exp.description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row {
                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(exp.category, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(format.format(Date(exp.timestamp)), style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Color.Gray)
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "৳${exp.amount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFEF4444)
                                )
                                if (isAdmin) {
                                    IconButton(
                                        onClick = { viewModel.deleteExpense(exp) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Expense Dialog
        if (showAddExpenseDialog) {
            Dialog(onDismissRequest = { showAddExpenseDialog = false }) {
                Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
                        Text("Record Operational Expense", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(value = amountInput, onValueChange = { amountInput = it }, label = { Text("Expense Amount (৳)") }, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Category Suggester Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { categoryDropdownExpanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Category: $selectedCategory")
                            }
                            DropdownMenu(
                                expanded = categoryDropdownExpanded,
                                onDismissRequest = { categoryDropdownExpanded = false }
                            ) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat) },
                                        onClick = {
                                            selectedCategory = cat
                                            categoryDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = descInput, onValueChange = { descInput = it }, label = { Text("Details / description") }, modifier = Modifier.fillMaxWidth())
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            TextButton(onClick = { showAddExpenseDialog = false }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(onClick = {
                                val amt = amountInput.toDoubleOrNull() ?: 0.0
                                if (amt > 0 && descInput.isNotBlank()) {
                                    viewModel.addExpense(amt, selectedCategory, descInput)
                                    showAddExpenseDialog = false
                                } else {
                                    Toast.makeText(context, "Fill amount and details", Toast.LENGTH_SHORT).show()
                                }
                            }) { Text("Save") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSettingsScreen(viewModel: AppViewModel) {
    val products by viewModel.products.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()
    val context = LocalContext.current
    val isAdmin = viewModel.isAdmin()

    // Registration Form
    var regUser by remember { mutableStateOf("") }
    var regPass by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf("Staff") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.navigateTo(Screen.Dashboard) }) {
                Icon(Icons.Default.Home, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Admin Settings & Control", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Excel & PDF reporting download section
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Export Intelligence Dashboard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Export stock logs, ledger accounts, and sales audits immediately.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val file = ExportUtils.exportInventoryToCsv(context, products)
                            if (file != null) {
                                Toast.makeText(context, "Excel CSV exported: ${file.name}", Toast.LENGTH_SHORT).show()
                                ExportUtils.shareFile(context, file, "text/csv")
                            } else {
                                Toast.makeText(context, "Export error", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Excel Stock", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            val file = ExportUtils.exportSalesToCsv(context, sales)
                            if (file != null) {
                                Toast.makeText(context, "Excel CSV exported: ${file.name}", Toast.LENGTH_SHORT).show()
                                ExportUtils.shareFile(context, file, "text/csv")
                            } else {
                                Toast.makeText(context, "Export error", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Excel Sales", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            // Format PDF headers & rows
                            val headers = listOf("ID", "Product Name", "Qty", "Buy Price", "Sell Price")
                            val data = products.map { listOf(it.id.toString(), it.name, it.quantity.toString(), "৳${it.buyingPrice}", "৳${it.sellingPrice}") }
                            val file = ExportUtils.generatePdfReport(context, "INVENTO STOCK INVENTORY AUDIT", headers, data)
                            if (file != null) {
                                Toast.makeText(context, "PDF Report generated: ${file.name}", Toast.LENGTH_SHORT).show()
                                ExportUtils.shareFile(context, file, "application/pdf")
                            } else {
                                Toast.makeText(context, "PDF error", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("PDF Stock Audit", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            val headers = listOf("ID", "Customer", "Product", "Qty", "Price")
                            val data = sales.map { listOf(it.id.toString(), it.customerName, it.productName, it.quantity.toString(), "৳${it.sellingPrice}") }
                            val file = ExportUtils.generatePdfReport(context, "INVENTO STOCK TRANSACTION LOGS", headers, data)
                            if (file != null) {
                                Toast.makeText(context, "PDF Report generated: ${file.name}", Toast.LENGTH_SHORT).show()
                                ExportUtils.shareFile(context, file, "application/pdf")
                            } else {
                                Toast.makeText(context, "PDF error", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("PDF Sales Log", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Role based user account builder
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Role Account Register", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Admins can quickly generate system staff or supervisor accounts.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))

                if (isAdmin) {
                    OutlinedTextField(value = regUser, onValueChange = { regUser = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = regPass, onValueChange = { regPass = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))

                    Text("System role:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = regRole == "Admin", onClick = { regRole = "Admin" })
                            Text("Admin", style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = regRole == "Staff", onClick = { regRole = "Staff" })
                            Text("Staff", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.register(regUser, regPass, regRole,
                                onSuccess = {
                                    Toast.makeText(context, "Account Registered successfully: $regUser", Toast.LENGTH_SHORT).show()
                                    regUser = ""
                                    regPass = ""
                                },
                                onError = { err ->
                                    Toast.makeText(context, "Error: $err", Toast.LENGTH_SHORT).show()
                                }
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Register User Account")
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .background(Color(0xFFFFEBEE), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "Access Restricted: Only Admin accounts can register new users or manage general system databases. Please sign in as admin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Danger Zone: Clear App History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Deletes all inventory products, logged customer sales, expenses, and supplier transactional balances. System accounts (login access) will be preserved.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.resetDatabaseToCleanSlate()
                            Toast.makeText(context, "All product stock and ledger history has been deleted!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Wipe Ledger & Stock History", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarScreen(viewModel: AppViewModel) {
    val sales by viewModel.sales.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()
    val supplierTransactions by viewModel.supplierTransactions.collectAsState()

    var currentMonthCal by remember { mutableStateOf(Calendar.getInstance()) }

    var selectedDay by remember { mutableStateOf(Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) }
    var selectedMonth by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var selectedYear by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }

    val year = currentMonthCal.get(Calendar.YEAR)
    val month = currentMonthCal.get(Calendar.MONTH)

    val daysInMonth = currentMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    val firstDayOfWeek = Calendar.getInstance().apply {
        timeInMillis = currentMonthCal.timeInMillis
        set(Calendar.DAY_OF_MONTH, 1)
    }.get(Calendar.DAY_OF_WEEK)

    val monthName = SimpleDateFormat("MMMM yyyy", Locale.US).format(currentMonthCal.time)

    // Helper functions
    fun isSameDay(timestamp: Long, day: Int, mIdx: Int, yIdx: Int): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
        return cal.get(Calendar.DAY_OF_MONTH) == day &&
                cal.get(Calendar.MONTH) == mIdx &&
                cal.get(Calendar.YEAR) == yIdx
    }

    // Filtered data for selected day
    val selectedSales = sales.filter { isSameDay(it.timestamp, selectedDay, selectedMonth, selectedYear) }
    val selectedPurchases = supplierTransactions.filter { it.type == "PURCHASE" && isSameDay(it.timestamp, selectedDay, selectedMonth, selectedYear) }
    val selectedPayments = supplierTransactions.filter { it.type == "PAYMENT" && isSameDay(it.timestamp, selectedDay, selectedMonth, selectedYear) }
    val selectedExpenses = expenses.filter { isSameDay(it.timestamp, selectedDay, selectedMonth, selectedYear) }

    // Summary calculations for selected day
    val daySalesRevenue = selectedSales.sumOf { it.sellingPrice * it.quantity }
    val daySalesProfit = selectedSales.sumOf { (it.sellingPrice - it.buyingPrice) * it.quantity }
    val dayPurchaseCost = selectedPurchases.sumOf { it.amount }
    val dayExpensesCost = selectedExpenses.sumOf { it.amount } + selectedPayments.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Upper row header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Activity Calendar Diary",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Check daily sales cogs, profit margins & expenses",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            IconButton(onClick = { viewModel.navigateTo(Screen.Dashboard) }) {
                Icon(Icons.Default.Home, contentDescription = "Home", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Month Selector card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val newCal = Calendar.getInstance().apply {
                                timeInMillis = currentMonthCal.timeInMillis
                                add(Calendar.MONTH, -1)
                            }
                            currentMonthCal = newCal
                        }
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Previous Month")
                    }

                    Text(
                        text = monthName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    IconButton(
                        onClick = {
                            val newCal = Calendar.getInstance().apply {
                                timeInMillis = currentMonthCal.timeInMillis
                                add(Calendar.MONTH, 1)
                            }
                            currentMonthCal = newCal
                        }
                    ) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Next Month")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days headers
                val weekDays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDays.forEach { dayName ->
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Days Grid calculation
                val totalCells = mutableListOf<Int?>()
                for (i in 0 until (firstDayOfWeek - 1)) {
                    totalCells.add(null)
                }
                for (day in 1..daysInMonth) {
                    totalCells.add(day)
                }
                while (totalCells.size % 7 != 0) {
                    totalCells.add(null)
                }

                val weeks = totalCells.chunked(7)
                weeks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { day ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day != null) {
                                    val isSelected = (day == selectedDay && month == selectedMonth && year == selectedYear)
                                    
                                    val tempCal = Calendar.getInstance()
                                    val hasSale = sales.any {
                                        tempCal.timeInMillis = it.timestamp
                                        tempCal.get(Calendar.DAY_OF_MONTH) == day &&
                                        tempCal.get(Calendar.MONTH) == month &&
                                        tempCal.get(Calendar.YEAR) == year
                                    }
                                    
                                    val hasExpense = expenses.any {
                                        tempCal.timeInMillis = it.timestamp
                                        tempCal.get(Calendar.DAY_OF_MONTH) == day &&
                                        tempCal.get(Calendar.MONTH) == month &&
                                        tempCal.get(Calendar.YEAR) == year
                                    }
                                    
                                    val hasPurchase = supplierTransactions.any {
                                        tempCal.timeInMillis = it.timestamp
                                        tempCal.get(Calendar.DAY_OF_MONTH) == day &&
                                        tempCal.get(Calendar.MONTH) == month &&
                                        tempCal.get(Calendar.YEAR) == year
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else Color.Transparent
                                            )
                                            .clickable {
                                                selectedDay = day
                                                selectedMonth = month
                                                selectedYear = year
                                            }
                                            .padding(2.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = day.toString(),
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                        else MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (hasSale) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else Color(0xFF10B981))
                                                    )
                                                }
                                                if (hasPurchase) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else Color(0xFF6366F1))
                                                    )
                                                }
                                                if (hasExpense) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSelected) Color.White else Color(0xFFEF4444))
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Legend Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
                    Text("Sales", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF6366F1)))
                    Text("Supplier Buy", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                    Text("Operation Bills", style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Day header & summary
        val formattedSelectedDate = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(
            Calendar.getInstance().apply {
                set(Calendar.YEAR, selectedYear)
                set(Calendar.MONTH, selectedMonth)
                set(Calendar.DAY_OF_MONTH, selectedDay)
            }.time
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ledger Diary: $formattedSelectedDate",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Daily financial totals for the selected day
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sales Profit", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Color(0xFF2E7D32))
                    Text("৳${String.format("%.1f", daySalesProfit)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF0FF)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Buying Cost", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Color(0xFF283593))
                    Text("৳${String.format("%.1f", dayPurchaseCost)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF283593))
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Expenses/Paid", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Color(0xFFC62828))
                    Text("৳${String.format("%.1f", dayExpensesCost)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Detail 1: Previous Sales activity on selected day
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF10B981)))
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                    Text("Previous Customer Sales (${selectedSales.size})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (selectedSales.isEmpty()) {
                    Text("No customer sales recorded on this date.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(start = 14.dp))
                } else {
                    selectedSales.forEach { sale ->
                        val profit = (sale.sellingPrice - sale.buyingPrice) * sale.quantity
                        val totalSales = sale.sellingPrice * sale.quantity
                        Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(sale.productName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("৳${String.format("%.2f", totalSales)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                            }
                            val contactInfo = listOfNotNull(
                                "Qty: ${sale.quantity} units",
                                "Customer: ${sale.customerName}",
                                sale.customerContact.takeIf { it.isNotEmpty() }?.let { "Contact: $it" },
                                sale.customerEmail.takeIf { it.isNotEmpty() }?.let { "Email: $it" }
                            ).joinToString(" • ")

                            Text(
                                text = contactInfo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (sale.customerNotes.isNotEmpty()) {
                                Text(
                                    text = "Notes: ${sale.customerNotes}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            Text(
                                text = "Buying rate: ৳${sale.buyingPrice} • Sell rate: ৳${sale.sellingPrice} • Profit: +৳${String.format("%.1f", profit)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Color(0xFF0D9488)
                            )
                            Divider(modifier = Modifier.padding(top = 6.dp), color = Color.LightGray.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Detail 2: Buying / Supplier Purchases activity on selected day
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF6366F1).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF6366F1)))
                    Icon(Icons.Default.List, contentDescription = null, tint = Color(0xFF6366F1), modifier = Modifier.size(16.dp))
                    Text("Stock Buying / Supply Purchases (${selectedPurchases.size})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF6366F1))
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (selectedPurchases.isEmpty()) {
                    Text("No stock buying details recorded on this date.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(start = 14.dp))
                } else {
                    selectedPurchases.forEach { tx ->
                        val supplierName = suppliers.find { it.id == tx.supplierId }?.name ?: "Unknown Supplier"
                        Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Supply restock with $supplierName", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("৳${String.format("%.2f", tx.amount)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF6366F1))
                            }
                            Text(
                                text = "Supplier: $supplierName (Authorized buy log)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Divider(modifier = Modifier.padding(top = 6.dp), color = Color.LightGray.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Detail 3: Expenses / After-sales payments on selected day
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.25f), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    Text("After-Sales & General Expenses (${selectedExpenses.size + selectedPayments.size})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (selectedExpenses.isEmpty() && selectedPayments.isEmpty()) {
                    Text("No billing or operational outlays recorded on this date.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(start = 14.dp))
                } else {
                    selectedExpenses.forEach { exp ->
                        Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Expense: ${exp.category}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("৳${String.format("%.2f", exp.amount)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                            }
                            Text(
                                text = "Description: ${exp.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Divider(modifier = Modifier.padding(top = 6.dp), color = Color.LightGray.copy(alpha = 0.4f))
                        }
                    }
                    selectedPayments.forEach { tx ->
                        val supplierName = suppliers.find { it.id == tx.supplierId }?.name ?: "Unknown Supplier"
                        Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Paid Supplier Ledger", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("৳${String.format("%.2f", tx.amount)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                            }
                            Text(
                                text = "Creditor Payment made to: $supplierName",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Divider(modifier = Modifier.padding(top = 6.dp), color = Color.LightGray.copy(alpha = 0.4f))
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}
