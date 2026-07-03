package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.*
import com.example.data.remote.AemsApiService
import com.example.data.repository.AppRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.security.MessageDigest

class AemsViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    // --- Authentication State ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // --- POS Cart State ---
    private val _cartItems = MutableStateFlow<List<SaleItem>>(emptyList())
    val cartItems: StateFlow<List<SaleItem>> = _cartItems.asStateFlow()

    private val _cartDiscount = MutableStateFlow(0.0)
    val cartDiscount: StateFlow<Double> = _cartDiscount.asStateFlow()

    private val _cartTaxRate = MutableStateFlow(0.15) // Default VAT 15%
    val cartTaxRate: StateFlow<Double> = _cartTaxRate.asStateFlow()

    // --- UI General States ---
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    // --- Theme State ---
    private val _themeName = MutableStateFlow("Indigo Slate (Dark)")
    val themeName: StateFlow<String> = _themeName.asStateFlow()

    fun updateTheme(theme: String) {
        _themeName.value = theme
        viewModelScope.launch {
            repository.saveSetting("theme_name", theme)
        }
    }

    // --- Data Flows ---
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = repository.allCustomers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suppliers: StateFlow<List<Supplier>> = repository.allSuppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sales: StateFlow<List<Sale>> = repository.allSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val purchases: StateFlow<List<Purchase>> = repository.allPurchases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<List<AppSetting>> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Create default users if db is empty
        viewModelScope.launch {
            repository.allUsers.first().let { list ->
                if (list.isEmpty()) {
                    repository.insertUser(User(name = "Franklin Anafo", username = "admin", passwordHash = hashPassword("admin123"), email = "franklinanafo206@gmail.com", role = "Super Admin"))
                    repository.insertUser(User(name = "Atiswini Sales", username = "cashier", passwordHash = hashPassword("cashier123"), role = "Cashier"))
                    repository.insertUser(User(name = "Atiswini Store", username = "store", passwordHash = hashPassword("store123"), role = "Store Keeper"))
                }
            }
            // Create default settings
            repository.saveSetting("business_name", "Atiswini Enterprise")
            repository.saveSetting("business_phone", "0548225343")
            repository.saveSetting("business_email", "atiswinieneterprise@gmail.com")
            repository.saveSetting("currency", "GHS")
            repository.saveSetting("tax_rate", "15.0")

            // Load saved theme
            repository.getSettingValue("theme_name")?.let { savedTheme ->
                _themeName.value = savedTheme
            }
        }
    }

    // --- Authentication Functions ---
    fun login(username: String, password: String): Boolean {
        _isLoading.value = true
        _loginError.value = null
        var success = false
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null && user.passwordHash == hashPassword(password)) {
                _currentUser.value = user
                success = true
            } else {
                _loginError.value = "Invalid username or password"
            }
            _isLoading.value = false
        }
        return success
    }

    fun logout() {
        _currentUser.value = null
    }

    fun registerUser(user: User) {
        viewModelScope.launch {
            repository.insertUser(user.copy(passwordHash = hashPassword(user.passwordHash)))
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            repository.deleteUser(user)
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // --- Permissions ---
    fun hasPermission(feature: String): Boolean {
        val user = _currentUser.value ?: return false
        return when (user.role) {
            "Super Admin", "Administrator" -> true
            "Manager" -> feature != "Settings" && feature != "Users"
            "Cashier" -> feature == "POS" || feature == "Dashboard" || feature == "Customers"
            "Sales Officer" -> feature == "POS" || feature == "Dashboard" || feature == "Customers" || feature == "Sales"
            "Store Keeper" -> feature == "Products" || feature == "Inventory" || feature == "Dashboard" || feature == "Purchases"
            else -> false
        }
    }

    // --- POS Cart Operations ---
    fun addToCart(product: Product, quantity: Double = 1.0) {
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.productId == product.id }
        if (existingIndex >= 0) {
            val existing = currentList[existingIndex]
            val newQty = existing.quantity + quantity
            currentList[existingIndex] = existing.copy(
                quantity = newQty,
                total = newQty * existing.price
            )
        } else {
            currentList.add(
                SaleItem(
                    productId = product.id,
                    name = product.name,
                    price = product.sellingPrice,
                    quantity = quantity,
                    total = product.sellingPrice * quantity
                )
            )
        }
        _cartItems.value = currentList
    }

    fun updateCartItemQty(productId: Int, quantity: Double) {
        if (quantity <= 0.0) {
            removeFromCart(productId)
            return
        }
        val currentList = _cartItems.value.map {
            if (it.productId == productId) {
                it.copy(quantity = quantity, total = quantity * it.price)
            } else it
        }
        _cartItems.value = currentList
    }

    fun removeFromCart(productId: Int) {
        _cartItems.value = _cartItems.value.filter { it.productId != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _cartDiscount.value = 0.0
    }

    fun setDiscount(discount: Double) {
        _cartDiscount.value = discount
    }

    fun checkoutCart(paymentMethod: String, customer: Customer?, cashierName: String, onSuccess: () -> Unit) {
        val items = _cartItems.value
        if (items.isEmpty()) return

        _isLoading.value = true
        viewModelScope.launch {
            val subtotal = items.sumOf { it.total }
            val discount = _cartDiscount.value
            val taxRate = _cartTaxRate.value
            val taxAmount = (subtotal - discount) * taxRate
            val total = (subtotal - discount) + taxAmount

            val sale = Sale(
                customerId = customer?.id ?: 0,
                customerName = customer?.name ?: "Walk-in Customer",
                itemsJson = Gson().toJson(items),
                subtotal = subtotal,
                discount = discount,
                taxRate = taxRate,
                taxAmount = taxAmount,
                total = total,
                paymentMethod = paymentMethod,
                paymentStatus = "Paid",
                cashierName = cashierName
            )
            repository.insertSale(sale)
            clearCart()
            _isLoading.value = false
            onSuccess()
        }
    }

    // --- Product Operations ---
    fun addProduct(product: Product) {
        viewModelScope.launch {
            repository.insertProduct(product)
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    // --- Customer Operations ---
    fun addCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.insertCustomer(customer)
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.updateCustomer(customer)
        }
    }

    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.deleteCustomer(customer)
        }
    }

    // --- Supplier Operations ---
    fun addSupplier(supplier: Supplier) {
        viewModelScope.launch {
            repository.insertSupplier(supplier)
        }
    }

    fun updateSupplier(supplier: Supplier) {
        viewModelScope.launch {
            repository.updateSupplier(supplier)
        }
    }

    fun deleteSupplier(supplier: Supplier) {
        viewModelScope.launch {
            repository.deleteSupplier(supplier)
        }
    }

    // --- Purchase Operations ---
    fun checkoutPurchase(supplier: Supplier, items: List<PurchaseItem>) {
        if (items.isEmpty()) return
        viewModelScope.launch {
            val total = items.sumOf { it.total }
            val purchase = Purchase(
                supplierId = supplier.id,
                supplierName = supplier.name,
                itemsJson = Gson().toJson(items),
                total = total
            )
            repository.insertPurchase(purchase)
        }
    }

    // --- Expense Operations ---
    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            repository.insertExpense(expense)
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    // --- Settings Operations ---
    fun updateSetting(key: String, value: String) {
        viewModelScope.launch {
            repository.saveSetting(key, value)
        }
    }

    // --- Force Synchronization ---
    fun syncWithBackend() {
        _isLoading.value = true
        _syncMessage.value = null
        viewModelScope.launch {
            val success = repository.syncAllPending()
            _isLoading.value = false
            _syncMessage.value = if (success) "System synced successfully with production Apps Script backend!" else "Sync completed with warnings. Check internet connectivity."
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    // --- ViewModel Factory ---
    class Factory(
        private val application: Application,
        private val repository: AppRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AemsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AemsViewModel(application, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
