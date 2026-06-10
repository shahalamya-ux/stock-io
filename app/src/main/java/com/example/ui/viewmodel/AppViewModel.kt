package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar

sealed class Screen {
    object Login : Screen()
    object Dashboard : Screen()
    object Inventory : Screen()
    object Sales : Screen()
    object Calendar : Screen()
    object Suppliers : Screen()
    object Expenses : Screen()
    object AdminSettings : Screen()
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = AppRepository(db)

    // Current Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Login)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Current Logged in User State
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    // Db Flow lists
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sales: StateFlow<List<Sale>> = repository.allSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val suppliers: StateFlow<List<Supplier>> = repository.allSuppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Supplier Transactions for history/reports
    val supplierTransactions: StateFlow<List<SupplierTransaction>> = repository.allSupplierTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Feedback alerts/notifications
    private val _notifications = MutableStateFlow<List<String>>(emptyList())
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    init {
        viewModelScope.launch {
            seedInitialDataIfNeeded()
            observeLowStockAndOverdue()
        }
    }

    // Navigation Helper
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    // Role-dependent operations
    fun isAdmin(): Boolean {
        return _currentUser.value?.role == "Admin"
    }

    // User Accounts Authentication
    fun login(username: String, password: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByUsername(username.trim())
            if (user != null && user.passwordHash == password) {
                _currentUser.value = user
                _currentScreen.value = Screen.Dashboard
                onSuccess()
            } else {
                onError("Invalid username or password.")
            }
        }
    }

    fun register(username: String, password: String, role: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (username.isBlank() || password.isBlank()) {
                onError("Username and password cannot be blank.")
                return@launch
            }
            val existing = repository.getUserByUsername(username.trim())
            if (existing != null) {
                onError("Username already exists.")
            } else {
                val newUser = UserAccount(username = username.trim(), passwordHash = password, role = role)
                repository.insertUser(newUser)
                onSuccess()
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = Screen.Login
    }

    // Inventory operations
    fun addProduct(name: String, quantity: Int, buyingPrice: Double, sellingPrice: Double, lowStockThreshold: Int) {
        viewModelScope.launch {
            val product = Product(
                name = name.trim(),
                quantity = quantity,
                buyingPrice = buyingPrice,
                sellingPrice = sellingPrice,
                lowStockThreshold = lowStockThreshold
            )
            repository.insertProduct(product)
            triggerNotification("Added product: $name")
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
            triggerNotification("Updated product: ${product.name}")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            triggerNotification("Deleted product: ${product.name}")
        }
    }

    // Register a client sale
    fun registerSale(
        productId: Int,
        quantity: Int,
        customerName: String,
        customerContact: String = "",
        customerEmail: String = "",
        customerNotes: String = "",
        customPrice: Double? = null,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.registerSale(
                productId = productId,
                quantity = quantity,
                customerName = customerName.trim(),
                customerContact = customerContact.trim(),
                customerEmail = customerEmail.trim(),
                customerNotes = customerNotes.trim(),
                customPrice = customPrice
            )
            if (res.isSuccess) {
                triggerNotification("Logged sales of $quantity units for $customerName")
            }
            onResult(res)
        }
    }

    // Supplier functions
    fun addSupplier(name: String, contact: String, daysUntilDue: Int) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, daysUntilDue)
            repository.insertSupplier(name.trim(), contact.trim(), calendar.timeInMillis)
            triggerNotification("Supplier registered: $name")
        }
    }

    fun recordSupplierPurchase(supplierId: Int, amount: Double, itemDescription: String) {
        viewModelScope.launch {
            repository.recordSupplierPurchase(supplierId, amount, itemDescription)
            triggerNotification("Logged purchase of $amount from supplier")
        }
    }

    fun buyProductFromSupplier(
        productId: Int,
        supplierId: Int,
        quantity: Int,
        unitBuyingPrice: Double,
        newSellingPrice: Double? = null,
        onResult: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.buyProductFromSupplier(
                productId = productId,
                supplierId = supplierId,
                quantity = quantity,
                unitBuyingPrice = unitBuyingPrice,
                newSellingPrice = newSellingPrice
            )
            if (res.isSuccess) {
                triggerNotification("Successfully logged purchase and restocked product")
            }
            onResult(res)
        }
    }

    fun recordSupplierPayment(supplierId: Int, amount: Double) {
        viewModelScope.launch {
            repository.recordSupplierPayment(supplierId, amount)
            triggerNotification("Logged payment of $amount to supplier")
        }
    }

    fun markSupplierAsFullyPaid(supplierId: Int) {
        viewModelScope.launch {
            repository.markSupplierAsFullyPaid(supplierId)
            triggerNotification("Supplier balance cleared!")
        }
    }

    fun deleteSupplier(supplier: Supplier) {
        viewModelScope.launch {
            repository.deleteSupplier(supplier)
            triggerNotification("Supplier removed.")
        }
    }

    // Expense functions
    fun addExpense(amount: Double, category: String, description: String) {
        viewModelScope.launch {
            val expense = Expense(
                amount = amount,
                category = category,
                description = description.trim()
            )
            repository.insertExpense(expense)
            triggerNotification("Log expense: $$amount on $category")
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    // Simple toast notification and notification tracking lists
    private fun triggerNotification(text: String) {
        val list = _notifications.value.toMutableList()
        list.add(0, text)
        _notifications.value = list.take(15) // limit list
    }

    // Automatic notifications based on stock and bills
    private suspend fun observeLowStockAndOverdue() {
        combine(products, suppliers) { prodList, supList ->
            val alerts = mutableListOf<String>()
            
            // Stock checks
            val lowStockCount = prodList.count { it.quantity <= it.lowStockThreshold }
            if (lowStockCount > 0) {
                alerts.add("$lowStockCount product(s) are low in stock!")
            }

            // Overdue checks
            val now = System.currentTimeMillis()
            val overdueSuppliers = supList.count { it.remainingBalance > 0 && it.dueDate < now }
            if (overdueSuppliers > 0) {
                alerts.add("$overdueSuppliers supplier payment(s) are overdue!")
            }
            
            alerts
        }.collect { currentAlerts ->
            val systemAlerts = _notifications.value.filter { !it.contains("are low") && !it.contains("overdue") }.toMutableList()
            systemAlerts.addAll(0, currentAlerts)
            _notifications.value = systemAlerts.take(15)
        }
    }

    // Reset database to standard clean slate
    fun resetDatabaseToCleanSlate() {
        viewModelScope.launch {
            repository.clearAllTransactionalData()
            _currentUser.value = null
            _currentScreen.value = Screen.Login
            triggerNotification("System database reset to clean slate.")
        }
    }

    // Seed database if empty so that we have standard user accounts to log in with
    private suspend fun seedInitialDataIfNeeded() {
        val count = repository.getUserCount()
        if (count == 0) {
            // Seed 2 basic users
            repository.insertUser(UserAccount("admin", "admin123", "Admin"))
            repository.insertUser(UserAccount("staff", "staff123", "Staff"))
        }
    }
}
