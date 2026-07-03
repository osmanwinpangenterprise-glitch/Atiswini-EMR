package com.example.data.repository

import android.util.Log
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.remote.AemsApiService
import com.example.data.remote.AemsRequest
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AppRepository(
    private val db: AppDatabase,
    private val apiService: AemsApiService
) {
    private val TAG = "AppRepository"

    val allProducts: Flow<List<Product>> = db.productDao().getAllProducts()
    val allCustomers: Flow<List<Customer>> = db.customerDao().getAllCustomers()
    val allSuppliers: Flow<List<Supplier>> = db.supplierDao().getAllSuppliers()
    val allSales: Flow<List<Sale>> = db.saleDao().getAllSales()
    val allPurchases: Flow<List<Purchase>> = db.purchaseDao().getAllPurchases()
    val allExpenses: Flow<List<Expense>> = db.expenseDao().getAllExpenses()
    val allUsers: Flow<List<User>> = db.userDao().getAllUsers()
    val allSettings: Flow<List<AppSetting>> = db.settingDao().getAllSettings()

    // --- Products ---
    suspend fun insertProduct(product: Product) {
        val newId = db.productDao().insertProduct(product)
        val insertedProduct = product.copy(id = newId.toInt())
        syncProductRemote(insertedProduct)
    }

    suspend fun updateProduct(product: Product) {
        val updated = product.copy(syncStatus = "PENDING_UPDATE")
        db.productDao().updateProduct(updated)
        syncProductRemote(updated)
    }

    suspend fun deleteProduct(product: Product) {
        db.productDao().deleteProduct(product)
        try {
            apiService.executeAction(
                AemsRequest(
                    action = "delete",
                    table = "products",
                    id = product.remoteId.ifEmpty { product.id.toString() }
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete product remotely", e)
        }
    }

    private suspend fun syncProductRemote(product: Product) {
        try {
            val response = apiService.executeAction(
                AemsRequest(
                    action = if (product.remoteId.isEmpty()) "create" else "update",
                    table = "products",
                    id = product.remoteId,
                    data = mapOf(
                        "name" to product.name,
                        "barcode" to product.barcode,
                        "category" to product.category,
                        "brand" to product.brand,
                        "unit" to product.unit,
                        "costPrice" to product.costPrice.toString(),
                        "sellingPrice" to product.sellingPrice.toString(),
                        "stockQty" to product.stockQty.toString(),
                        "lowStockAlert" to product.lowStockAlert.toString(),
                        "status" to product.status
                    )
                )
            )
            if (response.isSuccessful && response.body()?.status == "success") {
                val remoteId = response.body()?.remoteId ?: product.remoteId.ifEmpty { UUID.randomUUID().toString() }
                db.productDao().updateProduct(product.copy(remoteId = remoteId, syncStatus = "SYNCED"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync product remotely", e)
        }
    }

    // --- Customers ---
    suspend fun insertCustomer(customer: Customer) {
        val newId = db.customerDao().insertCustomer(customer)
        val inserted = customer.copy(id = newId.toInt())
        syncCustomerRemote(inserted)
    }

    suspend fun updateCustomer(customer: Customer) {
        val updated = customer.copy(syncStatus = "PENDING_UPDATE")
        db.customerDao().updateCustomer(updated)
        syncCustomerRemote(updated)
    }

    suspend fun deleteCustomer(customer: Customer) {
        db.customerDao().deleteCustomer(customer)
        try {
            apiService.executeAction(
                AemsRequest(
                    action = "delete",
                    table = "customers",
                    id = customer.remoteId.ifEmpty { customer.id.toString() }
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete customer remotely", e)
        }
    }

    private suspend fun syncCustomerRemote(customer: Customer) {
        try {
            val response = apiService.executeAction(
                AemsRequest(
                    action = if (customer.remoteId.isEmpty()) "create" else "update",
                    table = "customers",
                    id = customer.remoteId,
                    data = mapOf(
                        "name" to customer.name,
                        "phone" to customer.phone,
                        "email" to customer.email,
                        "address" to customer.address,
                        "outstandingBalance" to customer.outstandingBalance.toString()
                    )
                )
            )
            if (response.isSuccessful && response.body()?.status == "success") {
                val remoteId = response.body()?.remoteId ?: customer.remoteId.ifEmpty { UUID.randomUUID().toString() }
                db.customerDao().updateCustomer(customer.copy(remoteId = remoteId, syncStatus = "SYNCED"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync customer remotely", e)
        }
    }

    // --- Suppliers ---
    suspend fun insertSupplier(supplier: Supplier) {
        val newId = db.supplierDao().insertSupplier(supplier)
        val inserted = supplier.copy(id = newId.toInt())
        syncSupplierRemote(inserted)
    }

    suspend fun updateSupplier(supplier: Supplier) {
        val updated = supplier.copy(syncStatus = "PENDING_UPDATE")
        db.supplierDao().updateSupplier(updated)
        syncSupplierRemote(updated)
    }

    suspend fun deleteSupplier(supplier: Supplier) {
        db.supplierDao().deleteSupplier(supplier)
        try {
            apiService.executeAction(
                AemsRequest(
                    action = "delete",
                    table = "suppliers",
                    id = supplier.remoteId.ifEmpty { supplier.id.toString() }
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete supplier remotely", e)
        }
    }

    private suspend fun syncSupplierRemote(supplier: Supplier) {
        try {
            val response = apiService.executeAction(
                AemsRequest(
                    action = if (supplier.remoteId.isEmpty()) "create" else "update",
                    table = "suppliers",
                    id = supplier.remoteId,
                    data = mapOf(
                        "name" to supplier.name,
                        "contactName" to supplier.contactName,
                        "phone" to supplier.phone,
                        "email" to supplier.email,
                        "address" to supplier.address,
                        "productsSupplied" to supplier.productsSupplied,
                        "outstandingBalance" to supplier.outstandingBalance.toString()
                    )
                )
            )
            if (response.isSuccessful && response.body()?.status == "success") {
                val remoteId = response.body()?.remoteId ?: supplier.remoteId.ifEmpty { UUID.randomUUID().toString() }
                db.supplierDao().updateSupplier(supplier.copy(remoteId = remoteId, syncStatus = "SYNCED"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync supplier remotely", e)
        }
    }

    // --- Sales ---
    suspend fun insertSale(sale: Sale) {
        val newId = db.saleDao().insertSale(sale)
        val inserted = sale.copy(id = newId.toInt())
        
        // Also deduct items from stockQty locally
        try {
            val type = object : com.google.gson.reflect.TypeToken<List<SaleItem>>() {}.type
            val items: List<SaleItem> = com.google.gson.Gson().fromJson(sale.itemsJson, type)
            for (item in items) {
                val prod = db.productDao().getProductById(item.productId)
                if (prod != null) {
                    val updatedQty = (prod.stockQty - item.quantity).coerceAtLeast(0.0)
                    db.productDao().updateProduct(prod.copy(stockQty = updatedQty))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to adjust product stock on sale", e)
        }

        syncSaleRemote(inserted)
    }

    private suspend fun syncSaleRemote(sale: Sale) {
        try {
            val response = apiService.executeAction(
                AemsRequest(
                    action = "create",
                    table = "sales",
                    data = mapOf(
                        "timestamp" to sale.timestamp.toString(),
                        "customerId" to sale.customerId.toString(),
                        "customerName" to sale.customerName,
                        "itemsJson" to sale.itemsJson,
                        "subtotal" to sale.subtotal.toString(),
                        "discount" to sale.discount.toString(),
                        "taxRate" to sale.taxRate.toString(),
                        "taxAmount" to sale.taxAmount.toString(),
                        "total" to sale.total.toString(),
                        "paymentMethod" to sale.paymentMethod,
                        "paymentStatus" to sale.paymentStatus,
                        "cashierName" to sale.cashierName
                    )
                )
            )
            if (response.isSuccessful && response.body()?.status == "success") {
                val remoteId = response.body()?.remoteId ?: UUID.randomUUID().toString()
                db.saleDao().updateSale(sale.copy(remoteId = remoteId, syncStatus = "SYNCED"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync sale remotely", e)
        }
    }

    // --- Purchases ---
    suspend fun insertPurchase(purchase: Purchase) {
        val newId = db.purchaseDao().insertPurchase(purchase)
        val inserted = purchase.copy(id = newId.toInt())

        // Also increase items in stockQty locally
        try {
            val type = object : com.google.gson.reflect.TypeToken<List<PurchaseItem>>() {}.type
            val items: List<PurchaseItem> = com.google.gson.Gson().fromJson(purchase.itemsJson, type)
            for (item in items) {
                val prod = db.productDao().getProductById(item.productId)
                if (prod != null) {
                    val updatedQty = prod.stockQty + item.quantity
                    db.productDao().updateProduct(prod.copy(stockQty = updatedQty))
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to adjust product stock on purchase", e)
        }

        syncPurchaseRemote(inserted)
    }

    private suspend fun syncPurchaseRemote(purchase: Purchase) {
        try {
            val response = apiService.executeAction(
                AemsRequest(
                    action = "create",
                    table = "purchases",
                    data = mapOf(
                        "timestamp" to purchase.timestamp.toString(),
                        "supplierId" to purchase.supplierId.toString(),
                        "supplierName" to purchase.supplierName,
                        "itemsJson" to purchase.itemsJson,
                        "total" to purchase.total.toString(),
                        "paymentStatus" to purchase.paymentStatus
                    )
                )
            )
            if (response.isSuccessful && response.body()?.status == "success") {
                val remoteId = response.body()?.remoteId ?: UUID.randomUUID().toString()
                db.purchaseDao().updatePurchase(purchase.copy(remoteId = remoteId, syncStatus = "SYNCED"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync purchase remotely", e)
        }
    }

    // --- Expenses ---
    suspend fun insertExpense(expense: Expense) {
        val newId = db.expenseDao().insertExpense(expense)
        val inserted = expense.copy(id = newId.toInt())
        syncExpenseRemote(inserted)
    }

    suspend fun updateExpense(expense: Expense) {
        val updated = expense.copy(syncStatus = "PENDING_UPDATE")
        db.expenseDao().updateExpense(updated)
        syncExpenseRemote(updated)
    }

    suspend fun deleteExpense(expense: Expense) {
        db.expenseDao().deleteExpense(expense)
        try {
            apiService.executeAction(
                AemsRequest(
                    action = "delete",
                    table = "expenses",
                    id = expense.remoteId.ifEmpty { expense.id.toString() }
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete expense remotely", e)
        }
    }

    private suspend fun syncExpenseRemote(expense: Expense) {
        try {
            val response = apiService.executeAction(
                AemsRequest(
                    action = if (expense.remoteId.isEmpty()) "create" else "update",
                    table = "expenses",
                    id = expense.remoteId,
                    data = mapOf(
                        "timestamp" to expense.timestamp.toString(),
                        "category" to expense.category,
                        "amount" to expense.amount.toString(),
                        "description" to expense.description
                    )
                )
            )
            if (response.isSuccessful && response.body()?.status == "success") {
                val remoteId = response.body()?.remoteId ?: expense.remoteId.ifEmpty { UUID.randomUUID().toString() }
                db.expenseDao().updateExpense(expense.copy(remoteId = remoteId, syncStatus = "SYNCED"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync expense remotely", e)
        }
    }

    // --- Users ---
    suspend fun insertUser(user: User) {
        db.userDao().insertUser(user)
    }

    suspend fun updateUser(user: User) {
        db.userDao().updateUser(user)
    }

    suspend fun deleteUser(user: User) {
        db.userDao().deleteUser(user)
    }

    suspend fun getUserByUsername(username: String): User? {
        return db.userDao().getUserByUsername(username)
    }

    // --- Settings ---
    suspend fun saveSetting(key: String, value: String) {
        db.settingDao().insertSetting(AppSetting(key, value))
    }

    suspend fun getSettingValue(key: String): String? {
        return db.settingDao().getSettingValue(key)
    }

    // --- Full Force Sync ---
    suspend fun syncAllPending(): Boolean {
        var success = true
        try {
            val unsyncedProducts = db.productDao().getUnsyncedProducts()
            for (p in unsyncedProducts) {
                syncProductRemote(p)
            }

            val unsyncedCustomers = db.customerDao().getUnsyncedCustomers()
            for (c in unsyncedCustomers) {
                syncCustomerRemote(c)
            }

            val unsyncedSuppliers = db.supplierDao().getUnsyncedSuppliers()
            for (s in unsyncedSuppliers) {
                syncSupplierRemote(s)
            }

            val unsyncedSales = db.saleDao().getUnsyncedSales()
            for (sl in unsyncedSales) {
                syncSaleRemote(sl)
            }

            val unsyncedPurchases = db.purchaseDao().getUnsyncedPurchases()
            for (pu in unsyncedPurchases) {
                syncPurchaseRemote(pu)
            }

            val unsyncedExpenses = db.expenseDao().getUnsyncedExpenses()
            for (ex in unsyncedExpenses) {
                syncExpenseRemote(ex)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Full sync failed", e)
            success = false
        }
        return success
    }
}
