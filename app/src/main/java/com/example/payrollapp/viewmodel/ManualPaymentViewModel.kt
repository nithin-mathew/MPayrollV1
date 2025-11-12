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
import com.example.payrollapp.utils.DateUtils
import kotlinx.coroutines.launch
import java.util.*

class ManualPaymentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PayrollRepository(application)
    
    private val _employees = MutableLiveData<List<Employee>>()
    val employees: LiveData<List<Employee>> = _employees
    
    private val _recentPayments = MutableLiveData<List<Salary>>()
    val recentPayments: LiveData<List<Salary>> = _recentPayments
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess
    
    private val _employeeSalarySummary = MutableLiveData<EmployeeSalarySummary>()
    val employeeSalarySummary: LiveData<EmployeeSalarySummary> = _employeeSalarySummary
    
    private val _selectedMonth = MutableLiveData<Date>(Date())
    val selectedMonth: LiveData<Date> = _selectedMonth
    
    fun loadEmployees() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val allEmployees = repository.getAllActiveEmployeesList()
                _employees.value = allEmployees
            } catch (e: Exception) {
                _errorMessage.value = "Error loading employees: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun loadRecentPayments(limit: Int = 20) {
        viewModelScope.launch {
            try {
                val payments = repository.getRecentManualPayments(limit)
                _recentPayments.value = payments
            } catch (e: Exception) {
                _errorMessage.value = "Error loading recent payments: ${e.message}"
            }
        }
    }
    
    fun saveManualPayment(
        employeeId: Int,
        amount: Double,
        workDate: Date,
        allowances: Double = 0.0,
        deductions: Double = 0.0,
        paymentMethod: String = "Cash",
        remarks: String = ""
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                
                // Check if payment already exists for this employee and date
                val existingPayment = repository.getPaymentForEmployeeAndDate(employeeId, workDate)
                if (existingPayment != null) {
                    _errorMessage.value = "Payment already exists for this employee on this date"
                    return@launch
                }
                
                // Get employee name
                val employee = repository.getEmployee(employeeId)
                val employeeName = employee?.name ?: "Unknown Employee"
                
                val salary = Salary(
                    employeeId = employeeId,
                    employeeName = employeeName,
                    amount = amount,
                    paymentDate = Date(), // Current date/time
                    workDate = workDate,
                    period = DateUtils.formatDateForPeriod(workDate), // e.g., "2025-09-02"
                    isPaid = true,
                    paymentMethod = paymentMethod,
                    deductions = deductions,
                    allowances = allowances,
                    netAmount = amount + allowances - deductions,
                    remarks = remarks,
                    isManualEntry = true
                )
                
                repository.insertSalary(salary)
                _saveSuccess.value = true
                
            } catch (e: Exception) {
                _errorMessage.value = "Error saving payment: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun getDailyPaymentsForEmployee(employeeId: Int, startDate: Date, endDate: Date): LiveData<List<Salary>> {
        val result = MutableLiveData<List<Salary>>()
        viewModelScope.launch {
            try {
                val payments = repository.getPaymentsBetweenDates(employeeId, startDate, endDate)
                result.value = payments
            } catch (e: Exception) {
                _errorMessage.value = "Error loading employee payments: ${e.message}"
            }
        }
        return result
    }
    
    fun calculateEmployeeDailyRate(employee: Employee): Double {
        return when (employee.salaryType) {
            "daily" -> employee.salaryAmount
            "weekly" -> employee.salaryAmount / 7
            "monthly" -> employee.salaryAmount / 30 // Approximate
            else -> employee.salaryAmount
        }
    }
    
    fun loadEmployeeSalarySummary(employeeId: Int) {
        viewModelScope.launch {
            try {
                val month = _selectedMonth.value ?: Date()
                val summary = repository.getEmployeeSalarySummary(employeeId, month)
                _employeeSalarySummary.value = summary
            } catch (e: Exception) {
                _errorMessage.value = "Error loading salary summary: ${e.message}"
            }
        }
    }
    
    fun loadEmployeeSalarySummaryForCurrentCycle(employeeId: Int) {
        viewModelScope.launch {
            try {
                // Get the employee to check their joining date
                val employee = repository.getEmployeeById(employeeId)
                if (employee != null) {
                    // Calculate the current cycle month based on joining date
                    val calendar = Calendar.getInstance()
                    val today = Date()
                    calendar.time = employee.joiningDate
                    val joiningDay = calendar.get(Calendar.DAY_OF_MONTH)
                    
                    // Set to current month but adjust if needed
                    calendar.time = today
                    calendar.set(Calendar.DAY_OF_MONTH, joiningDay)
                    
                    // If this cycle start date is in the future, go to previous month
                    if (calendar.time.after(today)) {
                        calendar.add(Calendar.MONTH, -1)
                    }
                    
                    val currentCycleMonth = calendar.time
                    _selectedMonth.value = currentCycleMonth
                    
                    val summary = repository.getEmployeeSalarySummary(employeeId, currentCycleMonth)
                    _employeeSalarySummary.value = summary
                } else {
                    _errorMessage.value = "Employee not found"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error loading salary summary: ${e.message}"
            }
        }
    }
    
    fun setSelectedMonth(month: Date) {
        _selectedMonth.value = month
        // Reload summary if employee is selected
        _employeeSalarySummary.value?.let {
            // Find current employee ID and reload
            // This will be handled in the Activity
        }
    }
    
    fun navigateMonth(forward: Boolean) {
        val calendar = Calendar.getInstance()
        calendar.time = _selectedMonth.value ?: Date()
        if (forward) {
            calendar.add(Calendar.MONTH, 1)
        } else {
            calendar.add(Calendar.MONTH, -1)
        }
        setSelectedMonth(calendar.time)
    }
    
    fun clearError() {
        _errorMessage.value = ""
    }
    
    fun clearSaveSuccess() {
        _saveSuccess.value = false
    }
}
