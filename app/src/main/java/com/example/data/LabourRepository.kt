package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class LabourRepository(private val labourDao: LabourDao) {

    val allSalesOrders: Flow<List<SalesOrder>> = labourDao.getAllSalesOrders()
    val allLabourRates: Flow<List<LabourRate>> = labourDao.getAllLabourRates()
    val allJobTransactions: Flow<List<JobTransaction>> = labourDao.getAllJobTransactions()
    val runningJobTransactions: Flow<List<JobTransaction>> = labourDao.getRunningJobTransactions()
    val completedJobTransactions: Flow<List<JobTransaction>> = labourDao.getCompletedJobTransactions()

    fun getTransactionsForSalesOrder(salesOrderId: Int): Flow<List<JobTransaction>> {
        return labourDao.getTransactionsForSalesOrder(salesOrderId)
    }

    suspend fun getSalesOrderById(id: Int): SalesOrder? {
        return labourDao.getSalesOrderById(id)
    }

    suspend fun insertSalesOrder(salesOrder: SalesOrder) {
        labourDao.insertSalesOrder(salesOrder)
    }

    suspend fun updateSalesOrder(salesOrder: SalesOrder) {
        labourDao.updateSalesOrder(salesOrder)
    }

    suspend fun deleteSalesOrder(salesOrder: SalesOrder) {
        labourDao.deleteSalesOrder(salesOrder)
    }

    suspend fun insertLabourRate(labourRate: LabourRate) {
        labourDao.insertLabourRate(labourRate)
    }

    suspend fun getLabourRateByCategory(category: String): LabourRate? {
        return labourDao.getLabourRateByCategory(category)
    }

    suspend fun getJobTransactionById(id: Int): JobTransaction? {
        return labourDao.getJobTransactionById(id)
    }

    suspend fun insertJobTransaction(transaction: JobTransaction) {
        labourDao.insertJobTransaction(transaction)
    }

    suspend fun updateJobTransaction(transaction: JobTransaction) {
        labourDao.updateJobTransaction(transaction)
    }

    suspend fun deleteJobTransaction(transaction: JobTransaction) {
        labourDao.deleteJobTransaction(transaction)
    }

    // Prepopulate the database with OCS default configurations if empty
    suspend fun prepopulateIfEmpty() {
        val currentRates = allLabourRates.first()
        if (currentRates.isEmpty()) {
            // Seed default configurable rates
            val defaultRates = listOf(
                LabourRate("Fitter", 150.0),
                LabourRate("Welder", 180.0),
                LabourRate("Machinist", 160.0),
                LabourRate("Semi-Skilled Worker", 120.0),
                LabourRate("Helper", 90.0)
            )
            for (rate in defaultRates) {
                labourDao.insertLabourRate(rate)
            }
        }

        val currentOrders = allSalesOrders.first()
        if (currentOrders.isEmpty()) {
            // Seed initial realistic sales orders from the OCS prompt
            val defaultOrders = listOf(
                SalesOrder(
                    orderNumber = "SO-24015",
                    customerName = "L&T Heavy Engineering, Hazira",
                    projectDescription = "ASME U-Stamp Pressure Vessel PV-102 Fabrication",
                    plannedManhours = 120.0,
                    plannedLabourCost = 18000.0,
                    startDate = "2026-06-01",
                    targetCompletionDate = "2026-07-25",
                    isCompleted = false
                ),
                SalesOrder(
                    orderNumber = "SO-24016",
                    customerName = "BHEL Trichy, Boiler Auxiliaries",
                    projectDescription = "Shell & Tube Heat Exchanger HE-305 Shell Welding",
                    plannedManhours = 250.0,
                    plannedLabourCost = 41250.0,
                    startDate = "2026-06-10",
                    targetCompletionDate = "2026-08-30",
                    isCompleted = false
                ),
                SalesOrder(
                    orderNumber = "SO-24017",
                    customerName = "IOCL Refinery Project, Coimbatore",
                    projectDescription = "High Pressure Pump Component Machining & Assembly",
                    plannedManhours = 80.0,
                    plannedLabourCost = 11200.0,
                    startDate = "2026-06-15",
                    targetCompletionDate = "2026-07-15",
                    isCompleted = false
                ),
                SalesOrder(
                    orderNumber = "SO-24018",
                    customerName = "NTPC Thermal Power Station",
                    projectDescription = "Main Steam Header Pipe Fabrications & Testing",
                    plannedManhours = 150.0,
                    plannedLabourCost = 24000.0,
                    startDate = "2026-05-10",
                    targetCompletionDate = "2026-06-20",
                    isCompleted = true // Completed Sales Order to test metrics!
                )
            )
            for (order in defaultOrders) {
                labourDao.insertSalesOrder(order)
            }
            
            // Seed some completed transactions as a baseline for the dashboards and reports!
            val baselineTransactions = listOf(
                // 1. Transaction on SO-24015 (Fitter)
                JobTransaction(
                    salesOrderId = 1,
                    salesOrderNumber = "SO-24015",
                    labourCategory = "Fitter",
                    numPersonnel = 2,
                    startTime = System.currentTimeMillis() - 86400000 * 3 - 3600000 * 4, // 3 days ago, 4 hours duration
                    stopTime = System.currentTimeMillis() - 86400000 * 3,
                    activityDescription = "Pressure Vessel Alignment & Tack Welding preparation",
                    department = "Fabrication Shop",
                    workCenter = "FIT-01 Grid",
                    remarks = "Progressing well",
                    isRunning = false,
                    durationHours = 4.0,
                    manhours = 8.0,
                    ratePerHour = 150.0,
                    totalLabourCost = 1200.0
                ),
                // 2. Transaction on SO-24015 (Welder)
                JobTransaction(
                    salesOrderId = 1,
                    salesOrderNumber = "SO-24015",
                    labourCategory = "Welder",
                    numPersonnel = 3,
                    startTime = System.currentTimeMillis() - 86400000 * 2 - 3600000 * 3, // 2 days ago, 3 hours duration
                    stopTime = System.currentTimeMillis() - 86400000 * 2,
                    activityDescription = "Root run seam welding with MIG weld",
                    department = "Welding Booth",
                    workCenter = "WLD-04 Heavy",
                    remarks = "X-ray quality weld completed",
                    isRunning = false,
                    durationHours = 3.0,
                    manhours = 9.0,
                    ratePerHour = 180.0,
                    totalLabourCost = 1620.0
                ),
                // 3. Transaction on SO-24016 (Machinist)
                JobTransaction(
                    salesOrderId = 2,
                    salesOrderNumber = "SO-24016",
                    labourCategory = "Machinist",
                    numPersonnel = 1,
                    startTime = System.currentTimeMillis() - 86400000 - 3600000 * 8, // Yesterday, 8 hours duration
                    stopTime = System.currentTimeMillis() - 86400000,
                    activityDescription = "Flange face machining on CNC vertical borer",
                    department = "Machine Shop",
                    workCenter = "CNC-Borer-02",
                    remarks = "Extremely precise, checked by inspector",
                    isRunning = false,
                    durationHours = 8.0,
                    manhours = 8.0,
                    ratePerHour = 160.0,
                    totalLabourCost = 1280.0
                ),
                // 4. Transaction on SO-24018 (Helper - Completed SO)
                JobTransaction(
                    salesOrderId = 4,
                    salesOrderNumber = "SO-24018",
                    labourCategory = "Helper",
                    numPersonnel = 4,
                    startTime = System.currentTimeMillis() - 86400000 * 5 - 3600000 * 6, // 5 days ago, 6 hours duration
                    stopTime = System.currentTimeMillis() - 86400000 * 5,
                    activityDescription = "Material shifting, cleaning and hydro-test assistance",
                    department = "Quality Control Shop",
                    workCenter = "Test-Bed-01",
                    remarks = "Completed successfully",
                    isRunning = false,
                    durationHours = 6.0,
                    manhours = 24.0,
                    ratePerHour = 90.0,
                    totalLabourCost = 2160.0
                )
            )
            for (tx in baselineTransactions) {
                labourDao.insertJobTransaction(tx)
            }
        }
    }
}
