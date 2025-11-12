package com.example.payrollapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.payrollapp.data.Employee
import com.example.payrollapp.data.EmployeeSalarySummary
import com.example.payrollapp.data.PayrollRepository
import com.example.payrollapp.data.Salary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ReportsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PayrollRepository(application)
    
    private val _monthlyReportData = MutableLiveData<MonthlyReportData>()
    val monthlyReportData: LiveData<MonthlyReportData> = _monthlyReportData
    
    private val _employeeSalarySummary = MutableLiveData<EmployeeSalarySummary>()
    val employeeSalarySummary: LiveData<EmployeeSalarySummary> = _employeeSalarySummary
    
    private val _employees = MutableLiveData<List<Employee>>()
    val employees: LiveData<List<Employee>> = _employees
    
    private val _employeeReportData = MutableLiveData<List<EmployeeReportData>>()
    val employeeReportData: LiveData<List<EmployeeReportData>> = _employeeReportData
    
    private val _paymentSummaryData = MutableLiveData<PaymentSummaryData>()
    val paymentSummaryData: LiveData<PaymentSummaryData> = _paymentSummaryData
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    private val _selectedMonth = MutableLiveData<String>()
    val selectedMonth: LiveData<String> = _selectedMonth
    
    private val _availableMonths = MutableLiveData<List<String>>()
    val availableMonths: LiveData<List<String>> = _availableMonths
    
    init {
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
        _selectedMonth.value = currentMonth
        loadEmployees()
        loadAvailableMonths()
        loadMonthlyReport(currentMonth)
        loadEmployeeReports()
        loadPaymentSummary()
    }
    
    fun loadEmployees() {
        viewModelScope.launch {
            try {
                val employeeList = repository.getAllEmployees()
                _employees.value = employeeList
            } catch (e: Exception) {
                _errorMessage.value = "Error loading employees: ${e.message}"
            }
        }
    }
    
    fun loadEmployeeSalarySummary(employeeId: Int, selectedMonth: String) {
        viewModelScope.launch {
            try {
                // Parse the selected month to get a date within that month
                val monthDate = SimpleDateFormat("yyyy-MM", Locale.getDefault()).parse(selectedMonth)
                val calendar = Calendar.getInstance()
                calendar.time = monthDate ?: Date()
                calendar.set(Calendar.DAY_OF_MONTH, 15) // Use 15th as reference date for the month
                
                val summary = repository.getEmployeeSalarySummary(employeeId, calendar.time)
                _employeeSalarySummary.value = summary
            } catch (e: Exception) {
                _errorMessage.value = "Error loading salary summary: ${e.message}"
            }
        }
    }
    
    fun selectMonth(month: String) {
        _selectedMonth.value = month
        loadMonthlyReport(month)
    }
    
    private fun loadAvailableMonths() {
        viewModelScope.launch {
            try {
                val allEmployees = repository.getAllEmployees()
                val dateFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                val currentDate = Date()
                val availableMonths = mutableSetOf<String>()
                
                // Generate months based on employee salary cycles
                allEmployees.forEach { employee ->
                    val joiningDate = employee.joiningDate
                    val calendar = Calendar.getInstance()
                    calendar.time = joiningDate
                    
                    // Generate salary cycle months from joining date to current date + 2 months future
                    val endCalendar = Calendar.getInstance()
                    endCalendar.time = currentDate
                    endCalendar.add(Calendar.MONTH, 2) // Include 2 future months
                    
                    while (!calendar.time.after(endCalendar.time)) {
                        availableMonths.add(dateFormat.format(calendar.time))
                        calendar.add(Calendar.MONTH, 1)
                    }
                }
                
                // Also add last 12 months to ensure we have comprehensive coverage
                val calendar = Calendar.getInstance()
                for (i in 0..11) {
                    availableMonths.add(dateFormat.format(calendar.time))
                    calendar.add(Calendar.MONTH, -1)
                }
                
                val sortedMonths = availableMonths.toList()
                    .sorted()
                    .reversed() // Most recent first
                
                _availableMonths.value = sortedMonths.ifEmpty { 
                    listOf(dateFormat.format(Date()))
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error loading available months: ${e.message}"
                // Fallback to last 6 months if there's an error
                val dateFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                val calendar = Calendar.getInstance()
                val fallbackMonths = mutableListOf<String>()
                for (i in 0..5) {
                    fallbackMonths.add(dateFormat.format(calendar.time))
                    calendar.add(Calendar.MONTH, -1)
                }
                _availableMonths.value = fallbackMonths
            }
        }
    }
    
    private fun loadMonthlyReport(month: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                val salariesForMonth = repository.getSalariesForPeriod(month)
                val employeeMap = repository.getAllEmployees().associateBy { it.id }
                
                val totalPayroll = salariesForMonth.filter { it.isPaid }.sumOf { it.netAmount }
                val pendingPayroll = salariesForMonth.filter { !it.isPaid }.sumOf { it.netAmount }
                val paidCount = salariesForMonth.count { it.isPaid }
                val pendingCount = salariesForMonth.count { !it.isPaid }
                
                val employeeBreakdown = salariesForMonth.map { salary ->
                    val employee = employeeMap[salary.employeeId]
                    EmployeeMonthlyData(
                        employeeName = employee?.name ?: "Unknown",
                        employeeCode = employee?.employeeCode ?: "N/A",
                        salaryAmount = salary.netAmount,
                        isPaid = salary.isPaid,
                        paymentDate = if (salary.isPaid) salary.paymentDate else null
                    )
                }.sortedBy { it.employeeName }
                
                _monthlyReportData.value = MonthlyReportData(
                    month = month,
                    totalPayroll = totalPayroll,
                    pendingPayroll = pendingPayroll,
                    paidCount = paidCount,
                    pendingCount = pendingCount,
                    employeeBreakdown = employeeBreakdown,
                    paymentDetails = salariesForMonth.filter { it.isPaid }.sortedByDescending { it.paymentDate }
                )
                
            } catch (e: Exception) {
                _errorMessage.value = "Error loading monthly report: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun loadEmployeeReports() {
        viewModelScope.launch {
            try {
                val employees = repository.getAllEmployees()
                val employeeReports = employees.map { employee ->
                    val salaries = repository.getSalariesForEmployee(employee.id)
                    val totalEarnings = salaries.filter { it.isPaid }.sumOf { it.netAmount }
                    val pendingAmount = salaries.filter { !it.isPaid }.sumOf { it.netAmount }
                    val lastPayment = salaries.filter { it.isPaid }.maxByOrNull { it.paymentDate }
                    
                    EmployeeReportData(
                        employee = employee,
                        totalEarnings = totalEarnings,
                        pendingAmount = pendingAmount,
                        totalPayments = salaries.count { it.isPaid },
                        pendingPayments = salaries.count { !it.isPaid },
                        lastPaymentDate = lastPayment?.paymentDate,
                        salaryHistory = salaries.sortedByDescending { it.workDate }
                    )
                }.sortedBy { it.employee.name }
                
                _employeeReportData.value = employeeReports
                
            } catch (e: Exception) {
                _errorMessage.value = "Error loading employee reports: ${e.message}"
            }
        }
    }
    
    private fun loadPaymentSummary() {
        viewModelScope.launch {
            try {
                val allSalaries = repository.getAllSalaries()
                val allEmployees = repository.getAllEmployees()
                
                val totalEmployees = allEmployees.size
                val activeEmployees = allEmployees.count { it.isActive }
                val totalPayments = allSalaries.count { it.isPaid }
                val pendingPayments = allSalaries.count { !it.isPaid }
                val totalAmountPaid = allSalaries.filter { it.isPaid }.sumOf { it.netAmount }
                val totalAmountPending = allSalaries.filter { !it.isPaid }.sumOf { it.netAmount }
                
                // Current month statistics
                val currentMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
                val currentMonthSalaries = allSalaries.filter { it.period == currentMonth }
                val currentMonthPaid = currentMonthSalaries.count { it.isPaid }
                val currentMonthPending = currentMonthSalaries.count { !it.isPaid }
                val currentMonthAmount = currentMonthSalaries.filter { it.isPaid }.sumOf { it.netAmount }
                
                _paymentSummaryData.value = PaymentSummaryData(
                    totalEmployees = totalEmployees,
                    activeEmployees = activeEmployees,
                    totalPayments = totalPayments,
                    pendingPayments = pendingPayments,
                    totalAmountPaid = totalAmountPaid,
                    totalAmountPending = totalAmountPending,
                    currentMonthPaid = currentMonthPaid,
                    currentMonthPending = currentMonthPending,
                    currentMonthAmount = currentMonthAmount
                )
                
            } catch (e: Exception) {
                _errorMessage.value = "Error loading payment summary: ${e.message}"
            }
        }
    }
    
    fun refreshReports() {
        val currentMonth = _selectedMonth.value ?: SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
        loadAvailableMonths()
        loadMonthlyReport(currentMonth)
        loadEmployeeReports()
        loadPaymentSummary()
    }
    
    fun clearError() {
        _errorMessage.value = ""
    }
}

// Data classes for reports
data class MonthlyReportData(
    val month: String,
    val totalPayroll: Double,
    val pendingPayroll: Double,
    val paidCount: Int,
    val pendingCount: Int,
    val employeeBreakdown: List<EmployeeMonthlyData>,
    val paymentDetails: List<Salary>
)

data class EmployeeMonthlyData(
    val employeeName: String,
    val employeeCode: String,
    val salaryAmount: Double,
    val isPaid: Boolean,
    val paymentDate: Date?
)

data class EmployeeReportData(
    val employee: Employee,
    val totalEarnings: Double,
    val pendingAmount: Double,
    val totalPayments: Int,
    val pendingPayments: Int,
    val lastPaymentDate: Date?,
    val salaryHistory: List<Salary>
)

data class PaymentSummaryData(
    val totalEmployees: Int,
    val activeEmployees: Int,
    val totalPayments: Int,
    val pendingPayments: Int,
    val totalAmountPaid: Double,
    val totalAmountPending: Double,
    val currentMonthPaid: Int,
    val currentMonthPending: Int,
    val currentMonthAmount: Double
)
