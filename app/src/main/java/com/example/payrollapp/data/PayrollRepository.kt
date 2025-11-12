package com.example.payrollapp.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.util.*
import java.text.SimpleDateFormat
import kotlin.math.abs

class PayrollRepository(context: Context) {
    private val database = PayrollDatabase.getDatabase(context)
    private val employeeDao = database.employeeDao()
    private val salaryDao = database.salaryDao()
    private val settingsDao = database.payrollSettingsDao()

    // Employee operations
    fun getAllActiveEmployees(): Flow<List<Employee>> = employeeDao.getAllActive()
    
    suspend fun getAllActiveEmployeesList(): List<Employee> = employeeDao.getAllActiveEmployeesList()
    
    suspend fun getEmployee(id: Int): Employee? = employeeDao.getById(id)
    
    suspend fun insertEmployee(employee: Employee): Long {
        val settings = getOrCreateSettings()
        val employeeCode = if (employee.employeeCode.isEmpty()) {
            generateEmployeeCode(settings.lastEmployeeNumber + 1)
        } else {
            employee.employeeCode
        }
        
        val newEmployee = employee.copy(employeeCode = employeeCode)
        val id = employeeDao.insert(newEmployee)
        
        // Update last employee number
        if (employee.employeeCode.isEmpty()) {
            settingsDao.updateLastEmployeeNumber(settings.lastEmployeeNumber + 1)
        }
        
        return id
    }
    
    suspend fun updateEmployee(employee: Employee) = employeeDao.update(employee)
    
    suspend fun deleteEmployee(employee: Employee) = employeeDao.delete(employee)
    
    suspend fun deactivateEmployee(id: Int) = employeeDao.deactivateEmployee(id)
    
    suspend fun terminateEmployee(id: Int, terminationDate: Date) = 
        employeeDao.terminateEmployee(id, terminationDate.time)
    
    suspend fun reactivateEmployee(id: Int) = employeeDao.reactivateEmployee(id)
    
    suspend fun getTerminatedEmployees(): List<Employee> = employeeDao.getTerminatedEmployees()
    
    suspend fun getActiveEmployeesOnly(): List<Employee> = employeeDao.getActiveEmployeesOnly()
    
    suspend fun getEmployeeById(id: Int): Employee? = employeeDao.getById(id)

    // Salary operations
    fun getPendingSalaries(): Flow<List<Salary>> = salaryDao.getPendingSalaries()
    
    suspend fun getSalariesForEmployee(employeeId: Int): List<Salary> = 
        salaryDao.getSalariesForEmployee(employeeId)
    
    suspend fun getRecentManualPayments(limit: Int): List<Salary> = 
        salaryDao.getRecentManualPayments(limit)
    
    suspend fun getPaymentForEmployeeAndDate(employeeId: Int, workDate: Date): Salary? = 
        salaryDao.getPaymentForEmployeeAndDate(employeeId, workDate)
    
    suspend fun getPaymentsBetweenDates(employeeId: Int, startDate: Date, endDate: Date): List<Salary> = 
        salaryDao.getPaymentsBetweenDates(employeeId, startDate, endDate)
    
    suspend fun insertSalary(salary: Salary): Long = salaryDao.insert(salary)
    
    suspend fun markSalaryAsPaid(salaryId: Int) = 
        salaryDao.markAsPaid(salaryId, Date())

    // Dashboard statistics
    suspend fun getDashboardStats(): DashboardStats {
        val activeEmployeeCount = employeeDao.getActiveEmployeeCount()
        val totalManualPayments = salaryDao.getTotalManualPaymentCount()
        val totalPaymentAmount = salaryDao.getTotalManualPaymentAmount() ?: 0.0
        
        return DashboardStats(
            totalEmployees = activeEmployeeCount,
            totalManualPayments = totalManualPayments,
            totalPaymentAmount = totalPaymentAmount
        )
    }

    // Salary calculation based on joining date
    suspend fun generateMonthlySalariesForEmployee(employee: Employee) {
        val calendar = Calendar.getInstance()
        val currentDate = calendar.time
        
        // Calculate next payment date based on joining date
        val nextPaymentDate = calculateNextPaymentDate(employee.joiningDate, currentDate)
        
        // Check if salary already exists for this period
        val period = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(nextPaymentDate)
        val existingSalary = salaryDao.getSalariesForPeriod(period)
            .find { it.employeeId == employee.id }
        
        if (existingSalary == null) {
            val salary = Salary(
                employeeId = employee.id,
                amount = employee.salaryAmount,
                paymentDate = Date(0), // Will be set when paid
                workDate = nextPaymentDate, // Use workDate instead of dueDate
                period = period,
                isPaid = false,
                netAmount = employee.salaryAmount,
                isManualEntry = false // This is auto-generated, not manual
            )
            salaryDao.insert(salary)
        }
    }
    
    private fun calculateNextPaymentDate(joiningDate: Date, currentDate: Date): Date {
        val joiningCalendar = Calendar.getInstance().apply { time = joiningDate }
        val currentCalendar = Calendar.getInstance().apply { time = currentDate }
        
        val joiningDay = joiningCalendar.get(Calendar.DAY_OF_MONTH)
        
        // Set the payment date to joining day of current month
        val paymentCalendar = Calendar.getInstance().apply {
            time = currentDate
            set(Calendar.DAY_OF_MONTH, joiningDay)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        
        // If payment date for current month has passed, move to next month
        if (paymentCalendar.timeInMillis <= currentCalendar.timeInMillis) {
            paymentCalendar.add(Calendar.MONTH, 1)
        }
        
        return paymentCalendar.time
    }
    
    private suspend fun getOrCreateSettings(): PayrollSettings {
        return settingsDao.getSettings() ?: run {
            val defaultSettings = PayrollSettings()
            settingsDao.insertOrUpdateSettings(defaultSettings)
            defaultSettings
        }
    }
    
    private fun generateEmployeeCode(number: Int): String {
        return "EMP${String.format("%04d", number)}"
    }
    
    suspend fun getUpcomingPayments(days: Int = 7): List<Salary> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, days)
        val futureDate = calendar.time
        
        return salaryDao.getOverdueSalaries(futureDate)
    }
    
    // Additional methods for reports
    suspend fun getAllSalaries(): List<Salary> = salaryDao.getAll()
    
    suspend fun getAllEmployees(): List<Employee> = employeeDao.getAll()
    
    suspend fun getSalariesForPeriod(period: String): List<Salary> = 
        salaryDao.getSalariesForPeriod(period)
    
    // Calculate paid and pending salary for an employee based on their salary cycle
    suspend fun getEmployeeSalarySummary(employeeId: Int, selectedMonth: Date = Date()): EmployeeSalarySummary {
        val employee = getEmployee(employeeId) ?: return EmployeeSalarySummary(0.0, 0.0, 0.0, 0.0, 0, Date(), Date(), emptyList())
        
        val calendar = Calendar.getInstance()
        calendar.time = selectedMonth
        
        // Calculate salary cycle start date based on joining date
        val joiningCalendar = Calendar.getInstance().apply { time = employee.joiningDate }
        val cycleStartDate = Calendar.getInstance().apply {
            set(Calendar.YEAR, calendar.get(Calendar.YEAR))
            set(Calendar.MONTH, calendar.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, joiningCalendar.get(Calendar.DAY_OF_MONTH))
            
            // If the cycle start date is in the future, move it to previous month
            if (time.after(selectedMonth)) {
                add(Calendar.MONTH, -1)
            }
        }
        
        val cycleEndDate = Calendar.getInstance().apply {
            time = cycleStartDate.time
            add(Calendar.MONTH, 1)
            add(Calendar.DAY_OF_MONTH, -1)
        }
        
        // Get all payments made in current salary cycle
        val paidSalaries = salaryDao.getSalariesForEmployeeInPeriod(
            employeeId, 
            cycleStartDate.time, 
            cycleEndDate.time
        )
        
        val totalPaidAmount = paidSalaries.sumOf { it.amount }
        
        // Calculate expected salary for the cycle
        val cycleWorkingDays = calculateWorkingDaysInCycle(cycleStartDate.time, cycleEndDate.time, selectedMonth)
        val totalCycleWorkingDays = calculateWorkingDaysInCycle(cycleStartDate.time, cycleEndDate.time, cycleEndDate.time)
        
        val expectedSalary = when (employee.salaryType) {
            "daily" -> employee.salaryAmount * totalCycleWorkingDays
            "weekly" -> {
                val weeksInCycle = totalCycleWorkingDays / 7.0
                employee.salaryAmount * weeksInCycle
            }
            "monthly" -> employee.salaryAmount
            else -> employee.salaryAmount * totalCycleWorkingDays
        }
        
        // Calculate overdue amount (salary for days that have passed but not paid)
        val currentDate = Date()
        val passedWorkingDays = if (currentDate.after(cycleEndDate.time)) {
            totalCycleWorkingDays
        } else {
            calculateWorkingDaysInCycle(cycleStartDate.time, cycleEndDate.time, currentDate)
        }
        
        val expectedAmountTillDate = when (employee.salaryType) {
            "daily" -> employee.salaryAmount * passedWorkingDays
            "weekly" -> {
                val weeksPassedInCycle = passedWorkingDays / 7.0
                employee.salaryAmount * weeksPassedInCycle
            }
            "monthly" -> {
                // For monthly salary, calculate proportional amount based on days passed
                val totalDaysInCycle = ((cycleEndDate.timeInMillis - cycleStartDate.timeInMillis) / (24 * 60 * 60 * 1000)).toInt() + 1
                val daysPassed = if (currentDate.after(cycleEndDate.time)) {
                    totalDaysInCycle
                } else {
                    ((currentDate.time - cycleStartDate.timeInMillis) / (24 * 60 * 60 * 1000)).toInt() + 1
                }
                (employee.salaryAmount * daysPassed) / totalDaysInCycle
            }
            else -> employee.salaryAmount * passedWorkingDays
        }
        
        // Overdue amount: when paid amount exceeds the expected salary for the cycle
        val overdueAmount = maxOf(0.0, totalPaidAmount - expectedSalary)
        val pendingSalary = maxOf(0.0, expectedSalary - totalPaidAmount)
        
        return EmployeeSalarySummary(
            paidAmount = totalPaidAmount,
            pendingAmount = pendingSalary,
            overdueAmount = overdueAmount,
            totalSalary = expectedSalary,
            workingDaysInCycle = totalCycleWorkingDays,
            cycleStartDate = cycleStartDate.time,
            cycleEndDate = cycleEndDate.time,
            paymentsInCycle = paidSalaries
        )
    }
    
    private fun calculateWorkingDaysInCycle(cycleStart: Date, cycleEnd: Date, currentDate: Date): Int {
        val calendar = Calendar.getInstance()
        calendar.time = cycleStart
        
        val endDate = if (currentDate.before(cycleEnd)) currentDate else cycleEnd
        var workingDays = 0
        
        while (!calendar.time.after(endDate)) {
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            // Count Monday to Friday as working days (Sunday = 1, Monday = 2, ..., Saturday = 7)
            if (dayOfWeek in 2..6) {
                workingDays++
            }
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }
        
        return workingDays
    }
}

data class DashboardStats(
    val totalEmployees: Int,
    val totalManualPayments: Int, // Total manual payments made
    val totalPaymentAmount: Double // Total amount paid through manual payments
)

data class EmployeeSalarySummary(
    val paidAmount: Double,
    val pendingAmount: Double,
    val overdueAmount: Double,
    val totalSalary: Double,
    val workingDaysInCycle: Int,
    val cycleStartDate: Date,
    val cycleEndDate: Date,
    val paymentsInCycle: List<Salary>
)
