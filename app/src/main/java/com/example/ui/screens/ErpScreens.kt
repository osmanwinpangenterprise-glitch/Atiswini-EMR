package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AemsViewModel
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// --- Utility Formatters ---
fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    format.currency = Currency.getInstance("GHS")
    return format.format(amount).replace("USD", "GH₵").replace("$", "GH₵ ")
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

// --- Composable: Login Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: AemsViewModel,
    onLoginSuccess: () -> Unit
) {
    var username by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("admin123") }
    var showPassword by remember { mutableStateOf(false) }
    val error by viewModel.loginError.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Slate950, MaterialTheme.colorScheme.primary)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .widthIn(max = 450.dp)
                .testTag("login_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Brand/Logo Header
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(Indigo900, Indigo600))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = "AEMS Logo",
                        tint = Color.White,
                        modifier = Modifier.size(45.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "AEMS",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate950
                )
                Text(
                    text = "Atiswini Enterprise Management",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password") },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle Visibility"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input")
                )

                error?.let {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = it,
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val success = viewModel.login(username, password)
                        if (success) {
                            Toast.makeText(context, "Welcome back!", Toast.LENGTH_SHORT).show()
                            onLoginSuccess()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("submit_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Sign In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Location: Bulinga, Ghana | Admin Support: 0548225343",
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// --- Composable: Custom Responsive Navigation Drawer Layout ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigationWrapper(
    viewModel: AemsViewModel,
    onLogout: () -> Unit,
    content: @Composable (String, (String) -> Unit) -> Unit
) {
    var activeRoute by remember { mutableStateOf("Dashboard") }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val user by viewModel.currentUser.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()
    val context = LocalContext.current

    // Observe sync message to show toast
    LaunchedEffect(syncMessage) {
        syncMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearSyncMessage()
        }
    }

    val menuItems = listOf(
        Triple("Dashboard", Icons.Default.Dashboard, "Dashboard"),
        Triple("POS", Icons.Default.ShoppingCart, "POS"),
        Triple("Products", Icons.Default.Category, "Products"),
        Triple("Inventory", Icons.Default.Inventory, "Inventory"),
        Triple("Sales History", Icons.Default.Receipt, "Sales"),
        Triple("Customers", Icons.Default.People, "Customers"),
        Triple("Suppliers", Icons.Default.Business, "Suppliers"),
        Triple("Purchases", Icons.Default.LocalShipping, "Purchases"),
        Triple("Expenses", Icons.Default.AttachMoney, "Expenses"),
        Triple("Reports", Icons.Default.Assessment, "Reports"),
        Triple("Settings", Icons.Default.Settings, "Settings")
    ).filter { viewModel.hasPermission(it.third) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(300.dp)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp)
                ) {
                    // Header Brand
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Business, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("AEMS", color = MaterialTheme.colorScheme.onBackground, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Atiswini Enterprise", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Menu items
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(menuItems) { item ->
                            val isSelected = activeRoute == item.first
                            NavigationDrawerItem(
                                icon = { Icon(item.second, contentDescription = item.first, tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)) },
                                label = { Text(item.first, color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground) },
                                selected = isSelected,
                                onClick = {
                                    activeRoute = item.first
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    unselectedContainerColor = Color.Transparent
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    // User Info footer
                    user?.let { u ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = u.name.take(1).uppercase(),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(u.role, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
                            }
                            IconButton(onClick = { onLogout() }) {
                                Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(activeRoute, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("Atiswini Enterprise • Bulinga", fontSize = 11.sp, color = Color.Gray)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.syncWithBackend() }) {
                            Icon(Icons.Default.CloudSync, contentDescription = "Sync", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                content(activeRoute) { route -> activeRoute = route }
            }
        }
    }
}

// --- Composable: Dashboard Screen ---
@Composable
fun DashboardScreen(
    viewModel: AemsViewModel,
    onNavigate: (String) -> Unit
) {
    val products by viewModel.products.collectAsState()
    val sales by viewModel.sales.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val suppliers by viewModel.suppliers.collectAsState()

    // Aggregate statistics
    val totalProducts = products.size
    val lowStockItems = products.filter { it.stockQty <= it.lowStockAlert }.size
    val todaySalesSum = sales.filter {
        val cal = Calendar.getInstance()
        val today = cal.get(Calendar.DAY_OF_YEAR)
        val saleCal = Calendar.getInstance().apply { timeInMillis = it.timestamp }
        today == saleCal.get(Calendar.DAY_OF_YEAR)
    }.sumOf { it.total }

    val totalRevenue = sales.sumOf { it.total }
    val totalExpenses = expenses.sumOf { it.amount }
    val netProfit = totalRevenue - totalExpenses

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Welcome Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Indigo900)
        ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Atiswini Dashboard", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Operational hub for Bulinga wholesale & retail system.", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                Button(
                    onClick = { onNavigate("POS") },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Launch POS", color = Indigo600, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid of KPI Metrics Cards
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                MetricKpiCard("Today's Sales", formatCurrency(todaySalesSum), Icons.Default.AttachMoney, Emerald600)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                MetricKpiCard("Low Stock Alerts", lowStockItems.toString(), Icons.Default.Warning, Rose600)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f)) {
                MetricKpiCard("Total Profit", formatCurrency(netProfit), Icons.Default.TrendingUp, Indigo600)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                MetricKpiCard("Active Products", totalProducts.toString(), Icons.Default.Category, LightTertiary)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Chart Section
        Text("Sales & Revenue Trend", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate950)
        Spacer(modifier = Modifier.height(8.dp))
        SalesTrendChart(sales = sales)

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Activity and Stock Alerts side-by-side (if screen is wide) or list
        Text("Recent Sales History", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate950)
        Spacer(modifier = Modifier.height(8.dp))

        if (sales.isEmpty()) {
            EmptyStateIndicator("No sales recorded yet. Start in POS!")
        } else {
            sales.take(5).forEach { sale ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sale.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(formatDate(sale.timestamp), fontSize = 11.sp, color = Color.Gray)
                        }
                        Text(
                            text = formatCurrency(sale.total),
                            color = Emerald600,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricKpiCard(title: String, value: String, icon: ImageVector, tint: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 11.sp, color = Color.Gray)
                Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Slate950)
            }
        }
    }
}

// --- Canvas Line Chart ---
@Composable
fun SalesTrendChart(sales: List<Sale>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path()
                val points = sales.sortedBy { it.timestamp }.takeLast(7)
                if (points.isNotEmpty()) {
                    val maxVal = points.maxOf { it.total }.coerceAtLeast(100.0)
                    val widthStep = size.width / (points.size - 1).coerceAtLeast(1)
                    points.forEachIndexed { index, sale ->
                        val x = index * widthStep
                        val y = size.height - ((sale.total / maxVal) * size.height).toFloat()
                        if (index == 0) {
                            path.moveTo(x, y)
                        } else {
                            path.lineTo(x, y)
                        }
                        drawCircle(color = Indigo600, radius = 5.dp.toPx(), center = Offset(x, y))
                    }
                    drawPath(
                        path = path,
                        color = Emerald600,
                        style = Stroke(width = 3.dp.toPx())
                    )
                } else {
                    // Placeholder line
                    path.moveTo(0f, size.height / 2)
                    path.lineTo(size.width, size.height / 2)
                    drawPath(
                        path = path,
                        color = Color.LightGray,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
    }
}

// --- Empty State UI ---
@Composable
fun EmptyStateIndicator(msg: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
        Spacer(modifier = Modifier.height(8.dp))
        Text(msg, fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
    }
}

// --- Composable: POS (Point of Sale) Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(viewModel: AemsViewModel) {
    val products by viewModel.products.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val discount by viewModel.cartDiscount.collectAsState()
    val taxRate by viewModel.cartTaxRate.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    var paymentMethod by remember { mutableStateOf("Cash") }
    val context = LocalContext.current

    val filteredProducts = products.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.barcode.contains(searchQuery, ignoreCase = true)
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // Left Column: Catalog & Search (Weight 60%)
        Column(
            modifier = Modifier
                .weight(0.6f)
                .fillMaxHeight()
                .padding(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search products by name or barcode...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredProducts.isEmpty()) {
                EmptyStateIndicator("No products matching your search.")
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(140.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredProducts) { prod ->
                        Card(
                            modifier = Modifier
                                .padding(4.dp)
                                .clickable {
                                    if (prod.stockQty > 0) {
                                        viewModel.addToCart(prod)
                                    } else {
                                        Toast.makeText(context, "${prod.name} is Out of Stock!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(prod.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                                Text(prod.category, fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(formatCurrency(prod.sellingPrice), color = Emerald600, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (prod.stockQty > prod.lowStockAlert) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Rose600.copy(alpha = 0.1f))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("${prod.stockQty.toInt()} left", fontSize = 10.sp, color = if (prod.stockQty > prod.lowStockAlert) MaterialTheme.colorScheme.primary else Rose600)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right Column: Cart & Summary Panel (Weight 40%)
        Column(
            modifier = Modifier
                .weight(0.4f)
                .fillMaxHeight()
                .background(Slate950)
                .padding(12.dp)
        ) {
            Text("Active Cart", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Customer Selector
            var showCustDialog by remember { mutableStateOf(false) }
            Button(
                onClick = { showCustDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = selectedCustomer?.name ?: "Walk-in Customer",
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showCustDialog) {
                Dialog(onDismissRequest = { showCustDialog = false }) {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Select Customer", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn {
                                item {
                                    TextButton(onClick = {
                                        selectedCustomer = null
                                        showCustDialog = false
                                    }) { Text("Walk-in Customer") }
                                }
                                items(customers) { cust ->
                                    TextButton(onClick = {
                                        selectedCustomer = cust
                                        showCustDialog = false
                                    }) { Text(cust.name) }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Cart Items List
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cartItems) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(formatCurrency(item.price), color = Color.LightGray, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.updateCartItemQty(item.productId, item.quantity - 1) }) {
                                Icon(Icons.Default.Remove, contentDescription = null, tint = Color.White)
                            }
                            Text(item.quantity.toInt().toString(), color = Color.White)
                            IconButton(onClick = { viewModel.updateCartItemQty(item.productId, item.quantity + 1) }) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            // Cart Calculations Summary
            val subtotal = cartItems.sumOf { it.total }
            val taxAmount = (subtotal - discount) * taxRate
            val grandTotal = (subtotal - discount) + taxAmount

            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtotal:", color = Color.LightGray, fontSize = 12.sp)
                    Text(formatCurrency(subtotal), color = Color.White, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("VAT (15%):", color = Color.LightGray, fontSize = 12.sp)
                    Text(formatCurrency(taxAmount), color = Color.White, fontSize = 12.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(formatCurrency(grandTotal), color = Emerald600, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            // Payment Mode selectors
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                listOf("Cash", "Momo", "Card").forEach { mode ->
                    val isSelected = paymentMethod == mode
                    Button(
                        onClick = { paymentMethod = mode },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Text(mode, color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Checkout trigger
            Button(
                onClick = {
                    if (cartItems.isNotEmpty()) {
                        viewModel.checkoutCart(paymentMethod, selectedCustomer, "System Cashier") {
                            Toast.makeText(context, "Invoice Paid Successfully!", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                enabled = cartItems.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Process Payment", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

// --- Composable: Product Management Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductManagementScreen(viewModel: AemsViewModel) {
    val products by viewModel.products.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var costPrice by remember { mutableStateOf("") }
    var sellingPrice by remember { mutableStateOf("") }
    var stockQty by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add Product", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (products.isEmpty()) {
                EmptyStateIndicator("No products registered. Create one using the + button!")
            } else {
                LazyColumn {
                    items(products) { prod ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(45.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Category, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Barcode: ${prod.barcode.ifEmpty { "N/A" }}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatCurrency(prod.sellingPrice), color = Emerald600, fontWeight = FontWeight.Bold)
                                    Text("${prod.stockQty.toInt()} units in stock", fontSize = 11.sp, color = if (prod.stockQty <= prod.lowStockAlert) Rose600 else Color.Gray)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.deleteProduct(prod) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose600)
                                }
                            }
                        }
                    }
                }
            }

            if (showDialog) {
                Dialog(onDismissRequest = { showDialog = false }) {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text("Register Product", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = barcode, onValueChange = { barcode = it }, label = { Text("SKU / Barcode") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = costPrice, onValueChange = { costPrice = it }, label = { Text("Cost Price (GHS)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = sellingPrice, onValueChange = { sellingPrice = it }, label = { Text("Selling Price (GHS)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = stockQty, onValueChange = { stockQty = it }, label = { Text("Initial Stock Qty") }, modifier = Modifier.fillMaxWidth())

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        if (name.isNotEmpty() && costPrice.isNotEmpty() && sellingPrice.isNotEmpty()) {
                                            viewModel.addProduct(
                                                Product(
                                                    name = name,
                                                    barcode = barcode,
                                                    costPrice = costPrice.toDoubleOrNull() ?: 0.0,
                                                    sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                                                    stockQty = stockQty.toDoubleOrNull() ?: 0.0
                                                )
                                            )
                                            showDialog = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Register")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Composable: Customers Management Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(viewModel: AemsViewModel) {
    val customers by viewModel.customers.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add Customer", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (customers.isEmpty()) {
                EmptyStateIndicator("No registered customers yet.")
            } else {
                LazyColumn {
                    items(customers) { cust ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.People, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cust.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Phone: ${cust.phone.ifEmpty { "N/A" }}", fontSize = 11.sp, color = Color.Gray)
                                }
                                IconButton(onClick = { viewModel.deleteCustomer(cust) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Rose600)
                                }
                            }
                        }
                    }
                }
            }

            if (showDialog) {
                Dialog(onDismissRequest = { showDialog = false }) {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Register Customer", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        if (name.isNotEmpty()) {
                                            viewModel.addCustomer(
                                                Customer(
                                                    name = name,
                                                    phone = phone,
                                                    email = email,
                                                    address = address
                                                )
                                            )
                                            showDialog = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Register")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Composable: Expenses Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(viewModel: AemsViewModel) {
    val expenses by viewModel.expenses.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    var category by remember { mutableStateOf("Utilities") }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val categories = listOf("Utilities", "Rent", "Salaries", "Transport", "Maintenance", "Miscellaneous")

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (expenses.isEmpty()) {
                EmptyStateIndicator("No expenses recorded yet. Create one using the + button!")
            } else {
                LazyColumn {
                    items(expenses) { exp ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(14.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Rose600)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exp.category, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(exp.description, fontSize = 11.sp, color = Color.Gray)
                                }
                                Text(formatCurrency(exp.amount), color = Rose600, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(onClick = { viewModel.deleteExpense(exp) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Rose600)
                                }
                            }
                        }
                    }
                }
            }

            if (showDialog) {
                Dialog(onDismissRequest = { showDialog = false }) {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Record Expense", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            // Spinner Selection
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Category: $category")
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    categories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat) },
                                            onClick = {
                                                category = cat
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (GHS)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        if (amount.isNotEmpty()) {
                                            viewModel.addExpense(
                                                Expense(
                                                    category = category,
                                                    amount = amount.toDoubleOrNull() ?: 0.0,
                                                    description = description
                                                )
                                            )
                                            showDialog = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Record")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Theme Helper ---
fun getThemePreviewColors(themeName: String): Pair<Color, Color> {
    return when (themeName) {
        "Indigo Slate (Light)" -> Pair(Color(0xFF4F46E5), Color(0xFFF8FAFC))
        "Emerald Forest (Dark)" -> Pair(Color(0xFF34D399), Color(0xFF064E3B))
        "Emerald Forest (Light)" -> Pair(Color(0xFF059669), Color(0xFFF0FDF4))
        "Sunset Amber (Dark)" -> Pair(Color(0xFFFBBF24), Color(0xFF1C1917))
        "Sunset Amber (Light)" -> Pair(Color(0xFFD97706), Color(0xFFFEFBF6))
        "Crimson Rose (Dark)" -> Pair(Color(0xFFFDA4AF), Color(0xFF4C0519))
        "Crimson Rose (Light)" -> Pair(Color(0xFFE11D48), Color(0xFFFFF5F5))
        else -> Pair(Color(0xFF818CF8), Color(0xFF0F172A)) // "Indigo Slate (Dark)"
    }
}

// --- Composable: Settings Screen ---
@Composable
fun SettingsScreen(viewModel: AemsViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val currentThemeName by viewModel.themeName.collectAsState()

    val themes = listOf(
        "Indigo Slate (Dark)",
        "Indigo Slate (Light)",
        "Emerald Forest (Dark)",
        "Emerald Forest (Light)",
        "Sunset Amber (Dark)",
        "Sunset Amber (Light)",
        "Crimson Rose (Dark)",
        "Crimson Rose (Light)"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Enterprise Configuration", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Business Name: Atiswini Enterprise", fontSize = 14.sp)
                Text("Location: Bulinga, Ghana", fontSize = 14.sp)
                Text("Contact: 0548225343", fontSize = 14.sp)
                Text("Enterprise Email: atiswinieneterprise@gmail.com", fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("User Role Details", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                user?.let { u ->
                    Text("Logged in as: ${u.name}", fontSize = 14.sp)
                    Text("Role: ${u.role}", fontSize = 14.sp, color = Emerald600, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("App Theme Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                
                themes.forEach { t ->
                    val isSelected = t == currentThemeName
                    val previewColors = getThemePreviewColors(t)
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.updateTheme(t) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { viewModel.updateTheme(t) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = t,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(previewColors.first)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(previewColors.second)
                                    .border(1.dp, Color.Gray, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Designed for extreme performance and offline capability. Connected to live Apps Script production database.",
            fontSize = 11.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// --- Placeholder/Mock Screens ---
@Composable
fun InventoryScreen(viewModel: AemsViewModel) {
    ProductManagementScreen(viewModel) // Simplifies under user requested product stock operations
}

@Composable
fun SalesHistoryScreen(viewModel: AemsViewModel) {
    val sales by viewModel.sales.collectAsState()

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        Text("Transaction History", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))

        if (sales.isEmpty()) {
            EmptyStateIndicator("No sales recorded yet.")
        } else {
            LazyColumn {
                items(sales) { sale ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)) {
                        Row(modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Receipt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sale.customerName, fontWeight = FontWeight.Bold)
                                Text("Payment: ${sale.paymentMethod} | Status: ${sale.paymentStatus}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Text(formatCurrency(sale.total), color = Emerald600, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuppliersScreen(viewModel: AemsViewModel) {
    val suppliers by viewModel.suppliers.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add Supplier", tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            if (suppliers.isEmpty()) {
                EmptyStateIndicator("No suppliers registered yet.")
            } else {
                LazyColumn {
                    items(suppliers) { sup ->
                        Card(modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)) {
                            Row(modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Business, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sup.name, fontWeight = FontWeight.Bold)
                                    Text("Phone: ${sup.phone}", fontSize = 11.sp, color = Color.Gray)
                                }
                                IconButton(onClick = { viewModel.deleteSupplier(sup) }) {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Rose600)
                                }
                            }
                        }
                    }
                }
            }

            if (showDialog) {
                Dialog(onDismissRequest = { showDialog = false }) {
                    Card(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Add Supplier", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Supplier Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
                                Button(
                                    onClick = {
                                        if (name.isNotEmpty()) {
                                            viewModel.addSupplier(Supplier(name = name, phone = phone, email = email))
                                            showDialog = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Add")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PurchasesScreen(viewModel: AemsViewModel) {
    val purchases by viewModel.purchases.collectAsState()

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        Text("Purchase Orders", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))

        if (purchases.isEmpty()) {
            EmptyStateIndicator("No purchase orders registered.")
        } else {
            LazyColumn {
                items(purchases) { pur ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)) {
                        Row(modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pur.supplierName, fontWeight = FontWeight.Bold)
                                Text(formatDate(pur.timestamp), fontSize = 11.sp, color = Color.Gray)
                            }
                            Text(formatCurrency(pur.total), color = Emerald600, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportsScreen(viewModel: AemsViewModel) {
    val sales by viewModel.sales.collectAsState()
    val expenses by viewModel.expenses.collectAsState()

    val totalSales = sales.sumOf { it.total }
    val totalExpenses = expenses.sumOf { it.amount }
    val profit = totalSales - totalExpenses

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Atiswini Profit & Loss Statement", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Gross Revenue", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(formatCurrency(totalSales), color = Emerald600, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Total Operating Expenses", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(formatCurrency(totalExpenses), color = Rose600, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Net Operating Income (Profit)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(formatCurrency(profit), color = MaterialTheme.colorScheme.primary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
