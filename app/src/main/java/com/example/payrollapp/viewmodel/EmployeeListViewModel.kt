package com.example.payrollapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.payrollapp.data.Employee
import com.example.payrollapp.data.PayrollRepository
import kotlinx.coroutines.launch

class EmployeeListViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PayrollRepository(application)
    
    // LiveData for employees list
    val allEmployees: LiveData<List<Employee>> = repository.getAllActiveEmployees().asLiveData()
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _searchQuery = MutableLiveData<String>()
    val searchQuery: LiveData<String> = _searchQuery
    
    private val _filteredEmployees = MutableLiveData<List<Employee>>()
    val filteredEmployees: LiveData<List<Employee>> = _filteredEmployees
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    init {
        _searchQuery.value = ""
    }
    
    fun searchEmployees(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            try {
                val allEmployeesList = repository.getAllActiveEmployeesList()
                val filtered = if (query.isEmpty()) {
                    allEmployeesList
                } else {
                    allEmployeesList.filter { employee ->
                        employee.name.contains(query, ignoreCase = true) ||
                        employee.employeeCode.contains(query, ignoreCase = true) ||
                        employee.designation.contains(query, ignoreCase = true)
                    }
                }
                _filteredEmployees.value = filtered
            } catch (e: Exception) {
                _errorMessage.value = "Error searching employees: ${e.message}"
            }
        }
    }
    
    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                // Instead of deleting, we deactivate the employee to maintain data integrity
                repository.deactivateEmployee(employee.id)
            } catch (e: Exception) {
                _errorMessage.value = "Error deleting employee: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun terminateEmployee(employeeId: Int, terminationDate: java.util.Date) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.terminateEmployee(employeeId, terminationDate)
            } catch (e: Exception) {
                _errorMessage.value = "Error terminating employee: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun reactivateEmployee(employeeId: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.reactivateEmployee(employeeId)
            } catch (e: Exception) {
                _errorMessage.value = "Error reactivating employee: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        _errorMessage.value = ""
    }
}
