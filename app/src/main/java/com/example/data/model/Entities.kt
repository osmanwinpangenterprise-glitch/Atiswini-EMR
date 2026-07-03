package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val barcode: String = "",
    val category: String = "General",
    val brand: String = "",
    val unit: String = "pcs",
    val costPrice: Double,
    val sellingPrice: Double,
    val imageUrl: String = "",
    val stockQty: Double = 0.0,
    val lowStockAlert: Double = 5.0,
    val status: String = "Active", // Active, Inactive
    val remoteId: String = "",
    val syncStatus: String = "SYNCED" // SYNCED, PENDING_INSERT, PENDING_UPDATE
)

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val outstandingBalance: Double = 0.0,
    val remoteId: String = "",
    val syncStatus: String = "SYNCED"
)

@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val contactName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val productsSupplied: String = "", // Comma separated list of categories or products
    val outstandingBalance: Double = 0.0,
    val remoteId: String = "",
    val syncStatus: String = "SYNCED"
)

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val customerId: Int = 0, // 0 for Walk-in Customer
    val customerName: String = "Walk-in Customer",
    val itemsJson: String, // JSON list of SaleItem
    val subtotal: Double,
    val discount: Double = 0.0,
    val taxRate: Double = 0.0,
    val taxAmount: Double = 0.0,
    val total: Double,
    val paymentMethod: String = "Cash", // Cash, Mobile Money, Card, Credit
    val paymentStatus: String = "Paid", // Paid, Pending, Refunded
    val cashierName: String = "System Admin",
    val remoteId: String = "",
    val syncStatus: String = "PENDING_INSERT" // Default to send to server
)

data class SaleItem(
    val productId: Int,
    val name: String,
    val price: Double,
    val quantity: Double,
    val total: Double
)

@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val supplierId: Int,
    val supplierName: String,
    val itemsJson: String, // JSON list of PurchaseItem
    val total: Double,
    val paymentStatus: String = "Paid", // Paid, Pending
    val remoteId: String = "",
    val syncStatus: String = "PENDING_INSERT"
)

data class PurchaseItem(
    val productId: Int,
    val name: String,
    val costPrice: Double,
    val quantity: Double,
    val total: Double
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String, // Utilities, Rent, Salaries, Transport, Maintenance, Miscellaneous
    val amount: Double,
    val description: String = "",
    val remoteId: String = "",
    val syncStatus: String = "PENDING_INSERT"
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val username: String,
    val passwordHash: String, // Simple base64/hashed pwd
    val email: String = "",
    val role: String = "Cashier" // Super Admin, Administrator, Manager, Cashier, Sales Officer, Store Keeper
)

@Entity(tableName = "settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)
