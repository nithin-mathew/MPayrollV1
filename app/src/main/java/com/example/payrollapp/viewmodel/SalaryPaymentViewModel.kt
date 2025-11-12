package com.example.payrollapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.payrollapp.data.Employee
import com.example.payrollapp.data.PayrollRepository
import com.example.payrollapp.data.Salary
import kotlinx.coroutines.launch

class SalaryPaymentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PayrollRepository(application)
    
    // LiveData for pending salaries
    val pendingSalaries: LiveData<List<Salary>> = repository.getPendingSalaries().asLiveData()
    
    private val _employeeMap = MutableLiveData<Map<Int, Employee>>()
    val employeeMap: LiveData<Map<Int, Employee>> = _employeeMap
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    private val _paymentSuccess = MutableLiveData<String>()
    val paymentSuccess: LiveData<String> = _paymentSuccess
    
    private val _selectedSalaries = MutableLiveData<Set<Int>>()
    val selectedSalaries: LiveData<Set<Int>> = _selectedSalaries
    
    private val _totalSelectedAmount = MutableLiveData<Double>()
    val totalSelectedAmount: LiveData<Double> = _totalSelectedAmount
    
    init {
        _selectedSalaries.value = emptySet()
        _totalSelectedAmount.value = 0.0
        loadEmployeeData()
    }
    
    private fun loadEmployeeData() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val employees = repository.getAllActiveEmployeesList()
                val employeeMap = employees.associateBy { it.id }
                _employeeMap.value = employeeMap
            } catch (e: Exception) {
                _errorMessage.value = "Error loading employee data: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun toggleSalarySelection(salaryId: Int, salary: Salary) {
        val currentSelected = _selectedSalaries.value ?: emptySet()
        val newSelected = if (currentSelected.contains(salaryId)) {
            currentSelected - salaryId
        } else {
            currentSelected + salaryId
        }
        
        _selectedSalaries.value = newSelected
        calculateTotalSelectedAmount()
    }
    
    fun selectAllSalaries(salaries: List<Salary>) {
        val allIds = salaries.map { it.id }.toSet()
        _selectedSalaries.value = allIds
        calculateTotalSelectedAmount()
    }
    
    fun clearAllSelections() {
        _selectedSalaries.value = emptySet()
        _totalSelectedAmount.value = 0.0
    }
    
    private fun calculateTotalSelectedAmount() {
        viewModelScope.launch {
            val selected = _selectedSalaries.value ?: emptySet()
            val salaries = pendingSalaries.value ?: emptyList()
            
            val total = salaries
                .filter { selected.contains(it.id) }
                .sumOf { it.netAmount }
            
            _totalSelectedAmount.value = total
        }
    }
    
    fun processSinglePayment(salary: Salary) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.markSalaryAsPaid(salary.id)
                val employeeName = _employeeMap.value?.get(salary.employeeId)?.name ?: "Employee"
                _paymentSuccess.value = "Payment processed for $employeeName"
            } catch (e: Exception) {
                _errorMessage.value = "Error processing payment: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun processBulkPayments() {
        val selectedIds = _selectedSalaries.value ?: emptySet()
        if (selectedIds.isEmpty()) {
            _errorMessage.value = "No salaries selected for payment"
            return
        }
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                var successCount = 0
                var failCount = 0
                
                selectedIds.forEach { salaryId ->
                    try {
                        repository.markSalaryAsPaid(salaryId)
                        successCount++
                    } catch (e: Exception) {
                        failCount++
                    }
                }
                
                if (failCount == 0) {
                    _paymentSuccess.value = "Successfully processed $successCount payments"
                } else {
                    _paymentSuccess.value = "Processed $successCount payments, $failCount failed"
                }
                
                clearAllSelections()
                
            } catch (e: Exception) {
                _errorMessage.value = "Error processing bulk payments: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun generateSalariesForAllEmployees() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val employees = repository.getAllActiveEmployeesList()
                
                employees.forEach { employee ->
                    repository.generateMonthlySalariesForEmployee(employee)
                }
                
                _paymentSuccess.value = "Generated salary schedules for ${employees.size} employees"
                
            } catch (e: Exception) {
                _errorMessage.value = "Error generating salaries: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun refreshData() {
        loadEmployeeData()
    }
    
    fun clearError() {
        _errorMessage.value = ""
    }
    
    fun clearSuccess() {
        _paymentSuccess.value = ""
    }
}
