package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "sales_orders")
data class SalesOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: String,
    val customerName: String,
    val projectDescription: String,
    val plannedManhours: Double,
    val plannedLabourCost: Double,
    val startDate: String,
    val targetCompletionDate: String,
    val isCompleted: Boolean = false
) : Serializable

@Entity(tableName = "labour_rates")
data class LabourRate(
    @PrimaryKey val category: String,
    val ratePerHour: Double
) : Serializable

@Entity(tableName = "job_transactions")
data class JobTransaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val salesOrderId: Int,
    val salesOrderNumber: String,
    val labourCategory: String,
    val numPersonnel: Int,
    val startTime: Long, // Epoch millisecond timestamp
    val stopTime: Long? = null, // Epoch millisecond timestamp
    val activityDescription: String = "",
    val department: String = "",
    val workCenter: String = "",
    val remarks: String = "",
    val isRunning: Boolean = true,
    val durationHours: Double = 0.0,
    val manhours: Double = 0.0,
    val ratePerHour: Double = 0.0,
    val totalLabourCost: Double = 0.0
) : Serializable
