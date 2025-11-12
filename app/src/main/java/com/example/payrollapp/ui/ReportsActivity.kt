package com.example.payrollapp.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.adapter.PaymentDetailAdapter
import com.example.payrollapp.data.Employee
import com.example.payrollapp.data.EmployeeSalarySummary
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils
import com.example.payrollapp.viewmodel.*
import com.google.android.material.tabs.TabLayout
import java.text.SimpleDateFormat
import java.util.Locale

class ReportsActivity : AppCompatActivity() {
    private lateinit var viewModel: ReportsViewModel
    
    // UI Components
    private lateinit var tabLayout: TabLayout
    private lateinit var progressBar: ProgressBar
    
    // Monthly Report Tab
    private lateinit var monthlyReportLayout: LinearLayout
    private lateinit var spinnerMonth: Spinner
    private lateinit var spinnerEmployee: Spinner
    private lateinit var cardCycleSummary: androidx.cardview.widget.CardView
    private lateinit var textSalaryCycleDates: TextView
    private lateinit var textTotalSalary: TextView
    private lateinit var textPaidAmount: TextView
    private lateinit var textPendingAmount: TextView
    private lateinit var textOverdueAmount: TextView
    private lateinit var textWorkingDays: TextView
    private lateinit var recyclerMonthlyEmployees: RecyclerView
    private lateinit var recyclerPaymentDetails: RecyclerView
    private lateinit var textNoPayments: TextView
    private lateinit var monthlyEmployeeAdapter: MonthlyEmployeeAdapter
    private lateinit var paymentDetailAdapter: PaymentDetailAdapter
    
    // Employee Report Tab
    private lateinit var employeeReportLayout: LinearLayout
    private lateinit var recyclerEmployeeReports: RecyclerView
    private lateinit var employeeReportAdapter: EmployeeReportAdapter
    
    // Summary Tab
    private lateinit var summaryLayout: ScrollView
    private lateinit var textTotalEmployees: TextView
    private lateinit var textActiveEmployees: TextView
    private lateinit var textTotalPayments: TextView
    private lateinit var textTotalPendingPayments: TextView
    private lateinit var textTotalAmountPaid: TextView
    private lateinit var textTotalAmountPending: TextView
    private lateinit var textCurrentMonthStats: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)
        
        setupToolbar()
        initViews()
        setupViewModel()
        setupTabs()
        setupAdapters()
        observeData()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Reports & Analytics"
    }
    
    private fun initViews() {
        tabLayout = findViewById(R.id.tabLayout)
        progressBar = findViewById(R.id.progressBar)
        
        // Monthly Report Tab
        monthlyReportLayout = findViewById(R.id.layoutMonthlyReport)
        spinnerMonth = findViewById(R.id.spinnerMonth)
        spinnerEmployee = findViewById(R.id.spinnerEmployee)
        cardCycleSummary = findViewById(R.id.cardCycleSummary)
        textSalaryCycleDates = findViewById(R.id.textSalaryCycleDates)
        textTotalSalary = findViewById(R.id.textTotalSalary)
        textPaidAmount = findViewById(R.id.textPaidAmount)
        textPendingAmount = findViewById(R.id.textPendingAmount)
        textOverdueAmount = findViewById(R.id.textOverdueAmount)
        textWorkingDays = findViewById(R.id.textWorkingDays)
        recyclerPaymentDetails = findViewById(R.id.recyclerPaymentDetails)
        textNoPayments = findViewById(R.id.textNoPayments)
        
        // Employee Report Tab
        employeeReportLayout = findViewById(R.id.layoutEmployeeReport)
        recyclerEmployeeReports = findViewById(R.id.recyclerEmployeeReports)
        
        // Summary Tab
        summaryLayout = findViewById(R.id.layoutSummary)
        textTotalEmployees = findViewById(R.id.textTotalEmployees)
        textActiveEmployees = findViewById(R.id.textActiveEmployees)
        textTotalPayments = findViewById(R.id.textTotalPayments)
        textTotalPendingPayments = findViewById(R.id.textTotalPendingPayments)
        textTotalAmountPaid = findViewById(R.id.textTotalAmountPaid)
        textTotalAmountPending = findViewById(R.id.textTotalAmountPending)
        textCurrentMonthStats = findViewById(R.id.textCurrentMonthStats)
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[ReportsViewModel::class.java]
    }
    
    private fun setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText("Monthly Report"))
        tabLayout.addTab(tabLayout.newTab().setText("Employee Reports"))
        tabLayout.addTab(tabLayout.newTab().setText("Summary"))
        
        // Show only the first tab initially
        showTab(0)
        
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.position?.let { showTab(it) }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }
    
    private fun showTab(position: Int) {
        monthlyReportLayout.visibility = if (position == 0) android.view.View.VISIBLE else android.view.View.GONE
        employeeReportLayout.visibility = if (position == 1) android.view.View.VISIBLE else android.view.View.GONE
        summaryLayout.visibility = if (position == 2) android.view.View.VISIBLE else android.view.View.GONE
    }
    
    private fun setupAdapters() {
        // Payment Detail Adapter
        paymentDetailAdapter = PaymentDetailAdapter()
        recyclerPaymentDetails.layoutManager = LinearLayoutManager(this)
        recyclerPaymentDetails.adapter = paymentDetailAdapter
        
        // Employee Report Adapter
        employeeReportAdapter = EmployeeReportAdapter { employee ->
            // Show detailed employee report dialog
            showEmployeeDetailDialog(employee)
        }
        recyclerEmployeeReports.layoutManager = LinearLayoutManager(this)
        recyclerEmployeeReports.adapter = employeeReportAdapter
    }
    
    private fun observeData() {
        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }
        
        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
        
        viewModel.availableMonths.observe(this) { months ->
            setupMonthSpinner(months)
        }
        
        viewModel.employeeSalarySummary.observe(this) { summary ->
            updateSalaryCycleSummary(summary)
        }
        
        viewModel.employeeReportData.observe(this) { employeeReports ->
            employeeReportAdapter.updateReports(employeeReports)
        }
        
        viewModel.paymentSummaryData.observe(this) { summaryData ->
            updateSummaryReport(summaryData)
        }
        
        viewModel.employees.observe(this) { employees ->
            setupEmployeeSpinner(employees)
        }
        
        viewModel.employeeSalarySummary.observe(this) { summary ->
            updateSalaryCycleSummary(summary)
        }
    }
    
    private fun setupMonthSpinner(months: List<String>) {
        // Convert yyyy-MM format to more readable format (e.g., "September 2025")
        val displayMonths = months.map { month ->
            try {
                val inputFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                val outputFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                val date = inputFormat.parse(month)
                date?.let { outputFormat.format(it) } ?: month
            } catch (e: Exception) {
                month
            }
        }
        
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, displayMonths)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerMonth.adapter = adapter
        
        spinnerMonth.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                // Use the original yyyy-MM format for the ViewModel
                viewModel.selectMonth(months[position])
                // Reload employee summary if employee is selected
                if (spinnerEmployee.selectedItemPosition > 0) {
                    val employees = viewModel.employees.value ?: return
                    val selectedEmployee = employees[spinnerEmployee.selectedItemPosition - 1]
                    viewModel.loadEmployeeSalarySummary(selectedEmployee.id, months[position])
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    
    private fun setupEmployeeSpinner(employees: List<Employee>) {
        val employeeNames = listOf("Select Employee") + employees.map { "${it.name} (${it.employeeCode})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, employeeNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerEmployee.adapter = adapter
        
        spinnerEmployee.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (position > 0) { // Skip "Select Employee" option
                    val selectedEmployee = employees[position - 1]
                    val selectedMonth = viewModel.selectedMonth.value ?: ""
                    viewModel.loadEmployeeSalarySummary(selectedEmployee.id, selectedMonth)
                    cardCycleSummary.visibility = android.view.View.VISIBLE
                } else {
                    cardCycleSummary.visibility = android.view.View.GONE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {
                cardCycleSummary.visibility = android.view.View.GONE
            }
        }
    }
    
    private fun updateSalaryCycleSummary(summary: EmployeeSalarySummary) {
        val dateFormat = java.text.SimpleDateFormat("MMM dd", java.util.Locale.getDefault())
        val yearFormat = java.text.SimpleDateFormat("yyyy", java.util.Locale.getDefault())
        
        textSalaryCycleDates.text = "${dateFormat.format(summary.cycleStartDate)} - ${dateFormat.format(summary.cycleEndDate)}, ${yearFormat.format(summary.cycleStartDate)}"
        textTotalSalary.text = CurrencyUtils.formatCurrency(summary.totalSalary)
        textPaidAmount.text = CurrencyUtils.formatCurrency(summary.paidAmount)
        textPendingAmount.text = CurrencyUtils.formatCurrency(summary.pendingAmount)
        textOverdueAmount.text = CurrencyUtils.formatCurrency(summary.overdueAmount)
        textWorkingDays.text = "${summary.workingDaysInCycle} days"
        
        // Update payment details
        if (summary.paymentsInCycle.isNotEmpty()) {
            paymentDetailAdapter.updatePayments(summary.paymentsInCycle)
            recyclerPaymentDetails.visibility = android.view.View.VISIBLE
            textNoPayments.visibility = android.view.View.GONE
        } else {
            recyclerPaymentDetails.visibility = android.view.View.GONE
            textNoPayments.visibility = android.view.View.VISIBLE
        }
    }
    
    private fun updateSummaryReport(summaryData: PaymentSummaryData) {
        textTotalEmployees.text = summaryData.totalEmployees.toString()
        textActiveEmployees.text = summaryData.activeEmployees.toString()
        textTotalPayments.text = summaryData.totalPayments.toString()
        textTotalPendingPayments.text = summaryData.pendingPayments.toString()
        textTotalAmountPaid.text = CurrencyUtils.formatCurrency(summaryData.totalAmountPaid)
        textTotalAmountPending.text = CurrencyUtils.formatCurrency(summaryData.totalAmountPending)
        
        textCurrentMonthStats.text = "Current Month: ${summaryData.currentMonthPaid} paid, " +
                "${summaryData.currentMonthPending} pending\n" +
                "Amount Paid: ${CurrencyUtils.formatCurrency(summaryData.currentMonthAmount)}"
    }
    
    private fun showEmployeeDetailDialog(employeeReport: EmployeeReportData) {
        val employee = employeeReport.employee
        val message = """
            Employee: ${employee.name} (${employee.employeeCode})
            Designation: ${employee.designation}
            Monthly Salary: ${CurrencyUtils.formatCurrency(employee.salaryAmount)}
            
            Total Earnings: ${CurrencyUtils.formatCurrency(employeeReport.totalEarnings)}
            Pending Amount: ${CurrencyUtils.formatCurrency(employeeReport.pendingAmount)}
            
            Total Payments: ${employeeReport.totalPayments}
            Pending Payments: ${employeeReport.pendingPayments}
            
            Last Payment: ${employeeReport.lastPaymentDate?.let { DateUtils.formatDisplayDate(it) } ?: "No payments yet"}
        """.trimIndent()
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Employee Report Details")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
