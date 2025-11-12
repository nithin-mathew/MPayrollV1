package com.example.payrollapp.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.payrollapp.R
import com.example.payrollapp.viewmodel.DashboardViewModel
import android.widget.*
import androidx.cardview.widget.CardView
import com.example.payrollapp.utils.CurrencyUtils

class DashboardActivity : AppCompatActivity() {
    private lateinit var viewModel: DashboardViewModel
    
    // Views
    private lateinit var totalEmployeesCard: CardView
    private lateinit var pendingPaymentsCard: CardView
    private lateinit var totalAmountCard: CardView
    private lateinit var employeesButton: Button
    private lateinit var paymentsButton: Button
    private lateinit var reportsButton: Button
    private lateinit var refreshButton: Button
    
    // Text views for stats
    private lateinit var totalEmployeesText: TextView
    private lateinit var pendingPaymentsText: TextView
    private lateinit var totalAmountText: TextView
    private lateinit var upcomingPaymentsList: ListView
    private lateinit var recentActivitiesList: ListView
    private lateinit var progressBar: ProgressBar
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_dashboard)
            
            initViews()
            setupViewModel()
            setupClickListeners()
            observeData()
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun initViews() {
        // Initialize all views
        totalEmployeesCard = findViewById(R.id.cardTotalEmployees)
        pendingPaymentsCard = findViewById(R.id.cardPendingPayments) 
        totalAmountCard = findViewById(R.id.cardTotalAmount)
        
        totalEmployeesText = findViewById(R.id.textTotalEmployees)
        pendingPaymentsText = findViewById(R.id.textPendingPayments)
        totalAmountText = findViewById(R.id.textTotalAmount)
        
        employeesButton = findViewById(R.id.buttonEmployees)
        paymentsButton = findViewById(R.id.buttonPayments)
        reportsButton = findViewById(R.id.buttonReports)
        refreshButton = findViewById(R.id.buttonRefresh)
        
        upcomingPaymentsList = findViewById(R.id.listUpcomingPayments)
        recentActivitiesList = findViewById(R.id.listRecentActivities)
        progressBar = findViewById(R.id.progressBar)
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]
    }
    
    private fun setupClickListeners() {
        employeesButton.setOnClickListener {
            startActivity(Intent(this, EmployeeListActivity::class.java))
        }
        
        paymentsButton.setOnClickListener {
            startActivity(Intent(this, ManualPaymentActivity::class.java))
        }
        
        reportsButton.setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }
        
        refreshButton.setOnClickListener {
            viewModel.refreshData()
        }
    }
    
    private fun observeData() {
        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }
        
        viewModel.dashboardStats.observe(this) { stats ->
            updateDashboardStats(stats)
        }
        
        viewModel.upcomingPayments.observe(this) { payments ->
            updateUpcomingPayments(payments)
        }
        
        viewModel.recentActivities.observe(this) { activities ->
            updateRecentActivities(activities)
        }
    }
    
    private fun updateDashboardStats(stats: com.example.payrollapp.data.DashboardStats) {
        totalEmployeesText.text = stats.totalEmployees.toString()
        pendingPaymentsText.text = stats.totalManualPayments.toString()
        totalAmountText.text = CurrencyUtils.formatCurrency(stats.totalPaymentAmount)
    }
    
    private fun updateUpcomingPayments(payments: List<com.example.payrollapp.data.Salary>) {
        val paymentStrings = payments.map { salary ->
            "Employee ID: ${salary.employeeId} - ${CurrencyUtils.formatCurrency(salary.netAmount)}"
        }
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, paymentStrings)
        upcomingPaymentsList.adapter = adapter
    }
    
    private fun updateRecentActivities(activities: List<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, activities)
        recentActivitiesList.adapter = adapter
    }
}
