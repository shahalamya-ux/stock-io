package com.example.data

import kotlinx.coroutines.flow.Flow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val productDao = db.productDao()
    private val saleDao = db.saleDao()
    private val supplierDao = db.supplierDao()
    private val supplierTransactionDao = db.supplierTransactionDao()
    private val expenseDao = db.expenseDao()

    // Users & Auth
    suspend fun getUserByUsername(username: String): UserAccount? = userDao.getUserByUsername(username)
    suspend fun insertUser(user: UserAccount) = userDao.insertUser(user)
    suspend fun getUserCount(): Int = userDao.getUserCount()

    // Products
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    suspend fun getProductById(id: Int): Product? = productDao.getProductById(id)
    suspend fun insertProduct(product: Product) = productDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = productDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = productDao.deleteProduct(product)

    // Sales
    val allSales: Flow<List<Sale>> = saleDao.getAllSales()
    
    // Custom Transaction: Register a Sale and Decrement Stock
    suspend fun registerSale(
        productId: Int,
        quantity: Int,
        customerName: String,
        customerContact: String = "",
        customerEmail: String = "",
        customerNotes: String = "",
        customPrice: Double? = null
    ): Result<Unit> {
        val product = productDao.getProductById(productId) ?: return Result.failure(Exception("Product not found"))
        if (product.quantity < quantity) {
            return Result.failure(Exception("Insufficient stock. Only ${product.quantity} units available."))
        }

        val salePrice = customPrice ?: product.sellingPrice
        val sale = Sale(
            productId = productId,
            productName = product.name,
            quantity = quantity,
            buyingPrice = product.buyingPrice,
            sellingPrice = salePrice,
            customerName = customerName,
            customerContact = customerContact,
            customerEmail = customerEmail,
            customerNotes = customerNotes
        )
        
        // Save Sale
        saleDao.insertSale(sale)
        
        // Decrement Product Stock
        val updatedProduct = product.copy(quantity = product.quantity - quantity)
        productDao.updateProduct(updatedProduct)
        
        return Result.success(Unit)
    }

    suspend fun refundSale(sale: Sale) {
        saleDao.deleteSale(sale)
        val product = productDao.getProductById(sale.productId)
        if (product != null) {
            val updatedProduct = product.copy(quantity = product.quantity + sale.quantity)
            productDao.updateProduct(updatedProduct)
        }
    }

    // Suppliers
    val allSuppliers: Flow<List<Supplier>> = supplierDao.getAllSuppliers()
    val allSupplierTransactions: Flow<List<SupplierTransaction>> = supplierTransactionDao.getAllTransactions()
    
    suspend fun getSupplierById(id: Int): Supplier? = supplierDao.getSupplierById(id)
    
    suspend fun insertSupplier(name: String, contact: String, dueDate: Long): Long {
        val s = Supplier(
            name = name,
            contact = contact,
            dueDate = dueDate,
            totalPurchases = 0.0,
            totalPaid = 0.0,
            remainingBalance = 0.0
        )
        return supplierDao.insertSupplier(s)
    }

    suspend fun deleteSupplier(supplier: Supplier) {
        supplierTransactionDao.deleteTransactionsForSupplier(supplier.id)
        supplierDao.deleteSupplier(supplier)
    }

    // Record Supplier Purchase (increases balance)
    suspend fun recordSupplierPurchase(supplierId: Int, amount: Double, itemDescription: String) {
        val supplier = supplierDao.getSupplierById(supplierId) ?: return
        
        // 1. Log transaction
        val transaction = SupplierTransaction(
            supplierId = supplierId,
            type = "PURCHASE",
            amount = amount
        )
        supplierTransactionDao.insertTransaction(transaction)
        
        // 2. Update supplier cache
        val updatedSupplier = supplier.copy(
            totalPurchases = supplier.totalPurchases + amount,
            remainingBalance = supplier.remainingBalance + amount
        )
        supplierDao.updateSupplier(updatedSupplier)
        
        // Also log as an operating expense in the businesses books!
        val exp = Expense(
            amount = amount,
            category = "Inventory Purchase",
            description = "Purchased stock from ${supplier.name}: $itemDescription"
        )
        expenseDao.insertExpense(exp)
    }

    suspend fun buyProductFromSupplier(
        productId: Int,
        supplierId: Int,
        quantity: Int,
        unitBuyingPrice: Double,
        newSellingPrice: Double? = null
    ): Result<Unit> {
        val product = productDao.getProductById(productId) ?: return Result.failure(Exception("Product not found"))
        val supplier = supplierDao.getSupplierById(supplierId) ?: return Result.failure(Exception("Supplier not found"))
        
        if (quantity <= 0) {
            return Result.failure(Exception("Quantity must be greater than zero"))
        }
        if (unitBuyingPrice < 0) {
            return Result.failure(Exception("Buying price cannot be negative"))
        }

        val totalCost = quantity * unitBuyingPrice
        
        // 1. Log transaction
        val transaction = SupplierTransaction(
            supplierId = supplierId,
            type = "PURCHASE",
            amount = totalCost
        )
        supplierTransactionDao.insertTransaction(transaction)
        
        // 2. Update supplier cache
        val updatedSupplier = supplier.copy(
            totalPurchases = supplier.totalPurchases + totalCost,
            remainingBalance = supplier.remainingBalance + totalCost
        )
        supplierDao.updateSupplier(updatedSupplier)
        
        // 3. Log operating expense
        val exp = Expense(
            amount = totalCost,
            category = "Inventory Purchase",
            description = "Bought $quantity units of ${product.name} from ${supplier.name} @ ৳$unitBuyingPrice/unit"
        )
        expenseDao.insertExpense(exp)
        
        // 4. Update Product Stock & Prices
        val oldQty = product.quantity
        val oldPrice = product.buyingPrice
        val newQty = oldQty + quantity
        
        // Compute Weighted Average Cost
        val weightedAverageBuyingPrice = if (newQty > 0) {
            ((oldQty * oldPrice) + (quantity * unitBuyingPrice)) / newQty
        } else {
            unitBuyingPrice
        }
        
        val updatedProduct = product.copy(
            quantity = newQty,
            buyingPrice = weightedAverageBuyingPrice,
            sellingPrice = newSellingPrice ?: product.sellingPrice
        )
        productDao.updateProduct(updatedProduct)
        
        return Result.success(Unit)
    }

    // Record Supplier Payment (decreases balance)
    suspend fun recordSupplierPayment(supplierId: Int, amount: Double) {
        val supplier = supplierDao.getSupplierById(supplierId) ?: return
        val payAmount = minOf(amount, supplier.remainingBalance) // can't pay more than remaining
        if (payAmount <= 0) return
        
        // 1. Log payment transaction
        val transaction = SupplierTransaction(
            supplierId = supplierId,
            type = "PAYMENT",
            amount = payAmount
        )
        supplierTransactionDao.insertTransaction(transaction)
        
        // 2. Update supplier cache
        val updatedSupplier = supplier.copy(
            totalPaid = supplier.totalPaid + payAmount,
            remainingBalance = supplier.remainingBalance - payAmount
        )
        supplierDao.updateSupplier(updatedSupplier)
    }

    // One-Click Mark as Paid
    suspend fun markSupplierAsFullyPaid(supplierId: Int) {
        val supplier = supplierDao.getSupplierById(supplierId) ?: return
        if (supplier.remainingBalance <= 0) return
        recordSupplierPayment(supplierId, supplier.remainingBalance)
    }

    // Get Payment / Purchase History for a specific supplier
    fun getTransactionsForSupplier(supplierId: Int): Flow<List<SupplierTransaction>> {
        return supplierTransactionDao.getTransactionsForSupplier(supplierId)
    }

    // Expenses
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()
    suspend fun insertExpense(expense: Expense) = expenseDao.insertExpense(expense)
    suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)

    // Reset Database
    suspend fun clearAllTransactionalData() {
        db.clearAllTables()
        userDao.insertUser(UserAccount("admin", "admin123", "Admin"))
        userDao.insertUser(UserAccount("staff", "staff123", "Staff"))
    }
}
