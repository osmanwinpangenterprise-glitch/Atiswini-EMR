package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.AppDatabase
import com.example.data.remote.AemsApiService
import com.example.data.repository.AppRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AemsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize local SQLite Database & DAO layer
        val database = AppDatabase.getDatabase(applicationContext)

        // 2. Initialize Retrofit Live API Services
        val apiService = AemsApiService.create()

        // 3. Initialize unified repository Pattern
        val repository = AppRepository(database, apiService)

        // 4. Create ViewModel via Simple Constructor Factory
        val factory = AemsViewModel.Factory(application, repository)
        val viewModel = ViewModelProvider(this, factory)[AemsViewModel::class.java]

        setContent {
            val themeName by viewModel.themeName.collectAsState()
            MyApplicationTheme(themeName = themeName) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val currentUser by viewModel.currentUser.collectAsState()

                    if (currentUser == null) {
                        LoginScreen(
                            viewModel = viewModel,
                            onLoginSuccess = { /* Managed by State Flow */ }
                        )
                    } else {
                        AppNavigationWrapper(
                            viewModel = viewModel,
                            onLogout = { viewModel.logout() }
                        ) { activeRoute, onNavigate ->
                            when (activeRoute) {
                                "Dashboard" -> DashboardScreen(viewModel, onNavigate = onNavigate)
                                "POS" -> PosScreen(viewModel = viewModel)
                                "Products" -> ProductManagementScreen(viewModel = viewModel)
                                "Inventory" -> InventoryScreen(viewModel = viewModel)
                                "Sales History" -> SalesHistoryScreen(viewModel = viewModel)
                                "Customers" -> CustomersScreen(viewModel = viewModel)
                                "Suppliers" -> SuppliersScreen(viewModel = viewModel)
                                "Purchases" -> PurchasesScreen(viewModel = viewModel)
                                "Expenses" -> ExpensesScreen(viewModel = viewModel)
                                "Reports" -> ReportsScreen(viewModel = viewModel)
                                "Settings" -> SettingsScreen(viewModel = viewModel)
                                else -> DashboardScreen(viewModel, onNavigate = onNavigate)
                            }
                        }
                    }
                }
            }
        }
    }
}
