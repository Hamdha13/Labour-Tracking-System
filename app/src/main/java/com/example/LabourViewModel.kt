package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.JobTransaction
import com.example.data.LabourRate
import com.example.data.LabourRepository
import com.example.data.SalesOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class LabourViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LabourRepository
    
    val salesOrders: StateFlow<List<SalesOrder>>
    val labourRates: StateFlow<List<LabourRate>>
    val allTransactions: StateFlow<List<JobTransaction>>
    val runningTransactions: StateFlow<List<JobTransaction>>
    val completedTransactions: StateFlow<List<JobTransaction>>

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = LabourRepository(database.labourDao())

        // Start flows
        salesOrders = repository.allSalesOrders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        labourRates = repository.allLabourRates.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allTransactions = repository.allJobTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        runningTransactions = repository.runningJobTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        completedTransactions = repository.completedJobTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed default data if empty
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    fun login(username: String, password: String): Boolean {
        // Simple supervisor login
        if (username.lowercase().trim() == "supervisor" && password == "ocs123") {
            _isLoggedIn.value = true
            _loginError.value = null
            return true
        } else {
            _loginError.value = "Invalid Supervisor credentials. Hint: supervisor / ocs123"
            return false
        }
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun startJob(
        salesOrder: SalesOrder,
        category: String,
        personnelCount: Int,
        activityDesc: String,
        department: String,
        workCenter: String,
        remarks: String
    ) {
        viewModelScope.launch {
            val rateRecord = repository.getLabourRateByCategory(category)
            val hourlyRate = rateRecord?.ratePerHour ?: 100.0

            val transaction = JobTransaction(
                salesOrderId = salesOrder.id,
                salesOrderNumber = salesOrder.orderNumber,
                labourCategory = category,
                numPersonnel = personnelCount,
                startTime = System.currentTimeMillis(),
                activityDescription = activityDesc,
                department = department,
                workCenter = workCenter,
                remarks = remarks,
                isRunning = true,
                ratePerHour = hourlyRate
            )
            repository.insertJobTransaction(transaction)
        }
    }

    fun stopJob(transaction: JobTransaction, manualDurationHours: Double? = null) {
        viewModelScope.launch {
            val stopTime = System.currentTimeMillis()
            
            // Calculate duration
            val duration: Double = if (manualDurationHours != null) {
                manualDurationHours
            } else {
                val diffMs = stopTime - transaction.startTime
                val diffHrs = diffMs.toDouble() / (1000.0 * 60.0 * 60.0)
                // Round to 2 decimal places
                (diffHrs * 100.0).roundToInt() / 100.0
            }

            val totalManhours = duration * transaction.numPersonnel
            val totalCost = totalManhours * transaction.ratePerHour

            val updatedTransaction = transaction.copy(
                stopTime = if (manualDurationHours != null) transaction.startTime + (manualDurationHours * 3600000).toLong() else stopTime,
                isRunning = false,
                durationHours = (duration * 100.0).roundToInt() / 100.0,
                manhours = (totalManhours * 100.0).roundToInt() / 100.0,
                totalLabourCost = (totalCost * 100.0).roundToInt() / 100.0
            )

            repository.updateJobTransaction(updatedTransaction)
        }
    }

    fun addSalesOrder(
        orderNumber: String,
        customerName: String,
        projectDescription: String,
        plannedManhours: Double,
        plannedLabourCost: Double,
        startDate: String,
        targetCompletionDate: String
    ) {
        viewModelScope.launch {
            val order = SalesOrder(
                orderNumber = orderNumber,
                customerName = customerName,
                projectDescription = projectDescription,
                plannedManhours = plannedManhours,
                plannedLabourCost = plannedLabourCost,
                startDate = startDate,
                targetCompletionDate = targetCompletionDate,
                isCompleted = false
            )
            repository.insertSalesOrder(order)
        }
    }

    fun updateSalesOrderStatus(salesOrder: SalesOrder, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateSalesOrder(salesOrder.copy(isCompleted = isCompleted))
        }
    }

    fun deleteSalesOrder(salesOrder: SalesOrder) {
        viewModelScope.launch {
            repository.deleteSalesOrder(salesOrder)
        }
    }

    fun updateLabourRate(category: String, rate: Double) {
        viewModelScope.launch {
            val labourRate = LabourRate(category, rate)
            repository.insertLabourRate(labourRate)
            
            // Also update any currently running jobs in this category with the new hourly rate!
            val runningList = runningTransactions.value
            for (tx in runningList) {
                if (tx.labourCategory == category) {
                    repository.updateJobTransaction(tx.copy(ratePerHour = rate))
                }
            }
        }
    }
}
