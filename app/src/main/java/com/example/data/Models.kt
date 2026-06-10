package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey val username: String,
    val passwordHash: String,
    val role: String // "Admin" or "Staff"
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int,
    val buyingPrice: Double,
    val sellingPrice: Double,
    val lowStockThreshold: Int = 5
)

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val buyingPrice: Double, // Cost of goods sold (COGS) at sale time
    val sellingPrice: Double, // Price item was sold for
    val customerName: String,
    val customerContact: String = "",
    val customerEmail: String = "",
    val customerNotes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class Supplier(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val contact: String,
    val totalPurchases: Double = 0.0,
    val totalPaid: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val dueDate: Long = 0L // timestamp of due date
)

@Entity(tableName = "supplier_transactions")
data class SupplierTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val supplierId: Int,
    val type: String, // "PURCHASE" or "PAYMENT"
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amount: Double,
    val category: String, // "Rent", "Utilities", "Shipping", "Other"
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)
