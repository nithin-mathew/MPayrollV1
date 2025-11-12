package com.example.payrollapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.payrollapp.data.Employee
import com.example.payrollapp.data.PayrollRepository
import kotlinx.coroutines.launch
import java.util.*

class EmployeeEditViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PayrollRepository(application)
    
    private val _employee = MutableLiveData<Employee>()
    val employee: LiveData<Employee> = _employee
    
    private var currentEmployeeData: Employee? = null // Store current data without triggering UI updates
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    private val _saveSuccess = MutableLiveData<Boolean>()
    val saveSuccess: LiveData<Boolean> = _saveSuccess
    
    private val _validationErrors = MutableLiveData<Map<String, String>>()
    val validationErrors: LiveData<Map<String, String>> = _validationErrors
    
    private var isEditMode = false
    private var currentEmployeeId = 0
    
    fun initializeForAdd() {
        isEditMode = false
        _employee.value = Employee(
            employeeCode = "",
            name = "",
            designation = "",
            joiningDate = Date(),
            terminationDate = null,
            salaryType = "daily", // Default to daily for manual payment system
            salaryAmount = 0.0
        )
    }
    
    fun initializeForEdit(employeeId: Int) {
        isEditMode = true
        currentEmployeeId = employeeId
        loadEmployee(employeeId)
    }
    
    private fun loadEmployee(employeeId: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val employee = repository.getEmployee(employeeId)
                if (employee != null) {
                    _employee.value = employee
                } else {
                    _errorMessage.value = "Employee not found"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error loading employee: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateEmployeeField(field: String, value: Any?) {
        val currentEmployee = _employee.value ?: return
        
        val updatedEmployee = when (field) {
            "name" -> currentEmployee.copy(name = value as String)
            "employeeCode" -> currentEmployee.copy(employeeCode = value as String)
            "designation" -> currentEmployee.copy(designation = value as String)
            "joiningDate" -> currentEmployee.copy(joiningDate = value as Date)
            "terminationDate" -> currentEmployee.copy(
                terminationDate = value as Date?,
                isActive = value == null // Active if no termination date
            )
            "salaryType" -> currentEmployee.copy(salaryType = value as String)
            "salaryAmount" -> currentEmployee.copy(salaryAmount = value as Double)
            "bankAccount" -> currentEmployee.copy(bankAccount = value as String)
            "phoneNumber" -> currentEmployee.copy(phoneNumber = value as String)
            "email" -> currentEmployee.copy(email = value as String)
            else -> currentEmployee
        }
        
        _employee.value = updatedEmployee
    }
    
    fun saveEmployee() {
        val currentEmployee = _employee.value ?: return
        
        // Validate input
        val errors = validateEmployee(currentEmployee)
        if (errors.isNotEmpty()) {
            _validationErrors.value = errors
            return
        }
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                if (isEditMode) {
                    repository.updateEmployee(currentEmployee.copy(id = currentEmployeeId))
                } else {
                    val employeeId = repository.insertEmployee(currentEmployee)
                    // Generate salary schedule for new employee
                    val savedEmployee = repository.getEmployee(employeeId.toInt())
                    if (savedEmployee != null) {
                        repository.generateMonthlySalariesForEmployee(savedEmployee)
                    }
                }
                _saveSuccess.value = true
            } catch (e: Exception) {
                _errorMessage.value = "Error saving employee: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun validateEmployee(employee: Employee): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        
        if (employee.name.isBlank()) {
            errors["name"] = "Name is required"
        }
        
        if (employee.designation.isBlank()) {
            errors["designation"] = "Designation is required"
        }
        
        if (employee.salaryAmount <= 0) {
            errors["salaryAmount"] = "Salary amount must be greater than 0"
        }
        
        if (employee.email.isNotBlank() && !isValidEmail(employee.email)) {
            errors["email"] = "Invalid email format"
        }
        
        if (employee.phoneNumber.isNotBlank() && !isValidPhoneNumber(employee.phoneNumber)) {
            errors["phoneNumber"] = "Invalid phone number format"
        }
        
        return errors
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    private fun isValidPhoneNumber(phone: String): Boolean {
        return phone.matches(Regex("^[+]?[0-9]{10,13}$"))
    }
    
    fun clearError() {
        _errorMessage.value = ""
    }
    
    fun clearValidationErrors() {
        _validationErrors.value = emptyMap()
    }
    
    fun clearSaveSuccess() {
        _saveSuccess.value = false
    }
}
