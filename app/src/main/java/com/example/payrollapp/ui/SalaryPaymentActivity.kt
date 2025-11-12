package com.example.payrollapp.ui

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.data.Employee
import com.example.payrollapp.data.Salary
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.viewmodel.SalaryPaymentViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class SalaryPaymentActivity : AppCompatActivity() {
    private lateinit var viewModel: SalaryPaymentViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: SalaryPaymentAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyView: TextView
    private lateinit var totalSelectedText: TextView
    private lateinit var buttonSelectAll: Button
    private lateinit var buttonClearSelection: Button
    private lateinit var buttonProcessSelected: Button
    private lateinit var buttonGenerateSalaries: Button
    private lateinit var fabRefresh: FloatingActionButton
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_salary_payment)
        
        setupToolbar()
        initViews()
        setupRecyclerView()
        setupViewModel()
        setupClickListeners()
        observeData()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Salary Payments"
    }
    
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewSalaries)
        progressBar = findViewById(R.id.progressBar)
        emptyView = findViewById(R.id.textEmptyView)
        totalSelectedText = findViewById(R.id.textTotalSelected)
        buttonSelectAll = findViewById(R.id.buttonSelectAll)
        buttonClearSelection = findViewById(R.id.buttonClearSelection)
        buttonProcessSelected = findViewById(R.id.buttonProcessSelected)
        buttonGenerateSalaries = findViewById(R.id.buttonGenerateSalaries)
        fabRefresh = findViewById(R.id.fabRefresh)
    }
    
    private fun setupRecyclerView() {
        adapter = SalaryPaymentAdapter(
            onSalaryAction = { salary, action ->
                when (action) {
                    "pay" -> showPaymentConfirmation(salary)
                    "select" -> viewModel.toggleSalarySelection(salary.id, salary)
                }
            },
            onSelectionChanged = { salaryId, salary, isSelected ->
                viewModel.toggleSalarySelection(salaryId, salary)
            }
        )
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[SalaryPaymentViewModel::class.java]
    }
    
    private fun setupClickListeners() {
        buttonSelectAll.setOnClickListener {
            val salaries = adapter.getCurrentSalaries()
            viewModel.selectAllSalaries(salaries)
        }
        
        buttonClearSelection.setOnClickListener {
            viewModel.clearAllSelections()
        }
        
        buttonProcessSelected.setOnClickListener {
            showBulkPaymentConfirmation()
        }
        
        buttonGenerateSalaries.setOnClickListener {
            showGenerateSalariesConfirmation()
        }
        
        fabRefresh.setOnClickListener {
            viewModel.refreshData()
        }
    }
    
    private fun observeData() {
        viewModel.pendingSalaries.observe(this) { salaries ->
            updateSalaryList(salaries)
        }
        
        viewModel.employeeMap.observe(this) { employeeMap ->
            adapter.updateEmployeeMap(employeeMap)
        }
        
        viewModel.selectedSalaries.observe(this) { selectedIds ->
            adapter.updateSelectedSalaries(selectedIds)
            updateSelectionControls(selectedIds)
        }
        
        viewModel.totalSelectedAmount.observe(this) { amount ->
            totalSelectedText.text = "Total Selected: ${CurrencyUtils.formatCurrency(amount)}"
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            updateButtonsEnabled(!isLoading)
        }
        
        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
        
        viewModel.paymentSuccess.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearSuccess()
            }
        }
    }
    
    private fun updateSalaryList(salaries: List<Salary>) {
        adapter.updateSalaries(salaries)
        
        if (salaries.isEmpty()) {
            emptyView.visibility = android.view.View.VISIBLE
            recyclerView.visibility = android.view.View.GONE
            emptyView.text = "No pending salary payments\n\nTap 'Generate Salaries' to create salary schedules for all employees"
        } else {
            emptyView.visibility = android.view.View.GONE
            recyclerView.visibility = android.view.View.VISIBLE
        }
    }
    
    private fun updateSelectionControls(selectedIds: Set<Int>) {
        val hasSelection = selectedIds.isNotEmpty()
        buttonClearSelection.isEnabled = hasSelection
        buttonProcessSelected.isEnabled = hasSelection
        
        val totalSalaries = adapter.getCurrentSalaries().size
        buttonSelectAll.text = if (selectedIds.size == totalSalaries) {
            "All Selected"
        } else {
            "Select All (${totalSalaries})"
        }
    }
    
    private fun updateButtonsEnabled(enabled: Boolean) {
        buttonSelectAll.isEnabled = enabled
        buttonClearSelection.isEnabled = enabled
        buttonProcessSelected.isEnabled = enabled
        buttonGenerateSalaries.isEnabled = enabled
    }
    
    private fun showPaymentConfirmation(salary: Salary) {
        val employee = viewModel.employeeMap.value?.get(salary.employeeId)
        val employeeName = employee?.name ?: "Employee ID: ${salary.employeeId}"
        
        AlertDialog.Builder(this)
            .setTitle("Process Payment")
            .setMessage("Process salary payment for $employeeName?\n\nAmount: ${CurrencyUtils.formatCurrency(salary.netAmount)}\nPeriod: ${salary.period}")
            .setPositiveButton("Process Payment") { _, _ ->
                viewModel.processSinglePayment(salary)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showBulkPaymentConfirmation() {
        val selectedCount = viewModel.selectedSalaries.value?.size ?: 0
        val totalAmount = viewModel.totalSelectedAmount.value ?: 0.0
        
        AlertDialog.Builder(this)
            .setTitle("Process Bulk Payments")
            .setMessage("Process $selectedCount salary payments?\n\nTotal Amount: ${CurrencyUtils.formatCurrency(totalAmount)}")
            .setPositiveButton("Process All") { _, _ ->
                viewModel.processBulkPayments()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showGenerateSalariesConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Generate Salary Schedules")
            .setMessage("This will generate salary schedules for all active employees based on their joining dates. Existing unpaid salaries will not be duplicated.\n\nContinue?")
            .setPositiveButton("Generate") { _, _ ->
                viewModel.generateSalariesForAllEmployees()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
