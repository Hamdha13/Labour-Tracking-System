package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LabourDao {
    
    // --- Sales Orders ---
    @Query("SELECT * FROM sales_orders ORDER BY orderNumber ASC")
    fun getAllSalesOrders(): Flow<List<SalesOrder>>

    @Query("SELECT * FROM sales_orders WHERE id = :id")
    suspend fun getSalesOrderById(id: Int): SalesOrder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesOrder(salesOrder: SalesOrder)

    @Update
    suspend fun updateSalesOrder(salesOrder: SalesOrder)

    @Delete
    suspend fun deleteSalesOrder(salesOrder: SalesOrder)

    // --- Labour Rates ---
    @Query("SELECT * FROM labour_rates")
    fun getAllLabourRates(): Flow<List<LabourRate>>

    @Query("SELECT * FROM labour_rates WHERE category = :category")
    suspend fun getLabourRateByCategory(category: String): LabourRate?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabourRate(labourRate: LabourRate)

    // --- Job Transactions ---
    @Query("SELECT * FROM job_transactions ORDER BY startTime DESC")
    fun getAllJobTransactions(): Flow<List<JobTransaction>>

    @Query("SELECT * FROM job_transactions WHERE isRunning = 1 ORDER BY startTime DESC")
    fun getRunningJobTransactions(): Flow<List<JobTransaction>>

    @Query("SELECT * FROM job_transactions WHERE isRunning = 0 ORDER BY stopTime DESC")
    fun getCompletedJobTransactions(): Flow<List<JobTransaction>>

    @Query("SELECT * FROM job_transactions WHERE salesOrderId = :salesOrderId ORDER BY startTime DESC")
    fun getTransactionsForSalesOrder(salesOrderId: Int): Flow<List<JobTransaction>>

    @Query("SELECT * FROM job_transactions WHERE id = :id")
    suspend fun getJobTransactionById(id: Int): JobTransaction?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobTransaction(transaction: JobTransaction)

    @Update
    suspend fun updateJobTransaction(transaction: JobTransaction)

    @Delete
    suspend fun deleteJobTransaction(transaction: JobTransaction)
}
