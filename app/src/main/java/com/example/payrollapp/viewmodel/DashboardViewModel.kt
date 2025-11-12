package com.example.payrollapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.payrollapp.data.DashboardStats
import com.example.payrollapp.data.PayrollRepository
import com.example.payrollapp.data.Salary
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PayrollRepository(application)
    
    private val _dashboardStats = MutableLiveData<DashboardStats>()
    val dashboardStats: LiveData<DashboardStats> = _dashboardStats
    
    private val _upcomingPayments = MutableLiveData<List<Salary>>()
    val upcomingPayments: LiveData<List<Salary>> = _upcomingPayments
    
    private val _recentActivities = MutableLiveData<List<String>>()
    val recentActivities: LiveData<List<String>> = _recentActivities
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    init {
        loadDashboardData()
    }
    
    fun loadDashboardData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Load dashboard statistics
                val stats = repository.getDashboardStats()
                _dashboardStats.value = stats
                
                // Load upcoming payments (next 7 days)
                val upcoming = repository.getUpcomingPayments(7)
                _upcomingPayments.value = upcoming
                
                // Generate recent activities (mock for now)
                _recentActivities.value = generateRecentActivities(stats)
                
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun generateRecentActivities(stats: DashboardStats): List<String> {
        val activities = mutableListOf<String>()
        
        if (stats.totalEmployees > 0) {
            activities.add("${stats.totalEmployees} active employees in system")
        }
        
        if (stats.totalManualPayments > 0) {
            activities.add("${stats.totalManualPayments} manual payments processed")
        }
        
        activities.add("Dashboard refreshed")
        
        return activities.take(5) // Show only 5 recent activities
    }
    
    fun refreshData() {
        loadDashboardData()
    }
}
