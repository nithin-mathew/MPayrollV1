package com.example.payrollapp.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.adapter.CyclePaymentAdapter
import com.example.payrollapp.viewmodel.ManualPaymentViewModel
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.*
import java.text.SimpleDateFormat

class ManualPaymentActivity : AppCompatActivity() {
    private lateinit var viewModel: ManualPaymentViewModel
    
    // Views
    private lateinit var buttonPreviousMonth: Button
    private lateinit var textSelectedMonth: TextView
    private lateinit var buttonNextMonth: Button
    private lateinit var autoCompleteEmployee: AutoCompleteTextView
    private lateinit var cardSalarySummary: CardView
    private lateinit var textSalaryCycleDates: TextView
    private lateinit var textTotalSalary: TextView
    private lateinit var textPaidAmount: TextView
    private lateinit var textPendingAmount: TextView
    private lateinit var textOverdueAmount: TextView
    private lateinit var textWorkingDays: TextView
    private lateinit var cardCyclePayments: CardView
    private lateinit var recyclerCyclePayments: RecyclerView
    private lateinit var textNoPayments: TextView
    private lateinit var layoutWorkDate: TextInputLayout
    private lateinit var editWorkDate: TextInputEditText
    private lateinit var layoutAmount: TextInputLayout
    private lateinit var editAmount: TextInputEditText
    private lateinit var buttonSavePayment: Button
    private lateinit var buttonCancel: Button
    private lateinit var progressBar: ProgressBar
    
    // Adapters
    private lateinit var cyclePaymentAdapter: CyclePaymentAdapter
    
    private var selectedWorkDate = Date()
    private var selectedEmployeeId = 0
    private var selectedEmployee: com.example.payrollapp.data.Employee? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manual_payment)
        
        supportActionBar?.title = "Manual Payment Entry"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        initViews()
        setupViewModel()
        setupDatePicker()
        setupEmployeeAutoComplete()
        setupListeners()
        observeData()
        
        // Initialize month display after ViewModel is set up
        updateMonthDisplay()
        
        // Load initial data
        viewModel.loadEmployees()
    }
    
    private fun initViews() {
        buttonPreviousMonth = findViewById(R.id.buttonPreviousMonth)
        textSelectedMonth = findViewById(R.id.textSelectedMonth)
        buttonNextMonth = findViewById(R.id.buttonNextMonth)
        autoCompleteEmployee = findViewById(R.id.autoCompleteEmployee)
        cardSalarySummary = findViewById(R.id.cardSalarySummary)
        textSalaryCycleDates = findViewById(R.id.textSalaryCycleDates)
        textTotalSalary = findViewById(R.id.textTotalSalary)
        textPaidAmount = findViewById(R.id.textPaidAmount)
        textPendingAmount = findViewById(R.id.textPendingAmount)
        textOverdueAmount = findViewById(R.id.textOverdueAmount)
        textWorkingDays = findViewById(R.id.textWorkingDays)
        cardCyclePayments = findViewById(R.id.cardCyclePayments)
        recyclerCyclePayments = findViewById(R.id.recyclerCyclePayments)
        textNoPayments = findViewById(R.id.textNoPayments)
        layoutWorkDate = findViewById(R.id.layoutWorkDate)
        editWorkDate = findViewById(R.id.editWorkDate)
        layoutAmount = findViewById(R.id.layoutAmount)
        editAmount = findViewById(R.id.editAmount)
        buttonSavePayment = findViewById(R.id.buttonSavePayment)
        buttonCancel = findViewById(R.id.buttonCancel)
        progressBar = findViewById(R.id.progressBar)
        
        // Set default work date to today
        editWorkDate.setText(DateUtils.formatDisplayDate(selectedWorkDate))
        
        // Setup cycle payments adapter
        cyclePaymentAdapter = CyclePaymentAdapter()
        recyclerCyclePayments.apply {
            layoutManager = LinearLayoutManager(this@ManualPaymentActivity)
            adapter = cyclePaymentAdapter
        }
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[ManualPaymentViewModel::class.java]
    }
    
    private fun setupDatePicker() {
        editWorkDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.time = selectedWorkDate
            
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedWorkDate = calendar.time
                    editWorkDate.setText(DateUtils.formatDisplayDate(selectedWorkDate))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }
    
    private fun showDatePicker(cycleStart: Date, cycleEnd: Date) {
        val calendar = Calendar.getInstance()
        calendar.time = selectedWorkDate
        
        val datePicker = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                val selectedDate = calendar.time
                
                // Check if selected date is within salary cycle
                if (selectedDate.before(cycleStart) || selectedDate.after(cycleEnd)) {
                    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    Toast.makeText(
                        this,
                        "Please select a date between ${dateFormat.format(cycleStart)} and ${dateFormat.format(cycleEnd)}",
                        Toast.LENGTH_LONG
                    ).show()
                    return@DatePickerDialog
                }
                
                selectedWorkDate = selectedDate
                editWorkDate.setText(DateUtils.formatDisplayDate(selectedWorkDate))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        
        // Set min and max dates for the picker
        datePicker.datePicker.minDate = cycleStart.time
        datePicker.datePicker.maxDate = cycleEnd.time
        datePicker.show()
    }
    
    private fun setupEmployeeAutoComplete() {
        // Will be set up when employees are loaded in observeData()
    }
    
    private fun setupListeners() {
        buttonPreviousMonth.setOnClickListener {
            viewModel.navigateMonth(false)
        }
        
        buttonNextMonth.setOnClickListener {
            viewModel.navigateMonth(true)
        }
        
        buttonSavePayment.setOnClickListener {
            savePayment()
        }
        
        buttonCancel.setOnClickListener {
            finish()
        }
        
        autoCompleteEmployee.setOnItemClickListener { _, _, position, _ ->
            val employee = viewModel.employees.value?.get(position)
            employee?.let {
                selectedEmployeeId = it.id
                // Auto-fill amount based on employee's daily rate
                val dailyRate = when (it.salaryType) {
                    "daily" -> it.salaryAmount
                    "weekly" -> it.salaryAmount / 7
                    "monthly" -> it.salaryAmount / 30 // Approximate daily rate
                    else -> it.salaryAmount
                }
                editAmount.setText(String.format("%.2f", dailyRate))
                
                // Load salary summary for the selected employee with their current cycle
                viewModel.loadEmployeeSalarySummaryForCurrentCycle(it.id)
                cardSalarySummary.visibility = View.VISIBLE
                cardCyclePayments.visibility = View.VISIBLE
                
                // Store selected employee for month changes
                selectedEmployee = it
            }
        }
    }
    
    private fun observeData() {
        viewModel.employees.observe(this) { employees ->
            setupEmployeeAutoCompleteAdapter(employees)
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            buttonSavePayment.isEnabled = !isLoading
        }
        
        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
        
        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Payment saved successfully!", Toast.LENGTH_SHORT).show()
                clearForm()
                
                // Refresh salary summary if employee is still selected
                if (selectedEmployeeId != 0) {
                    viewModel.loadEmployeeSalarySummary(selectedEmployeeId)
                }
                
                viewModel.clearSaveSuccess()
            }
        }
        
        viewModel.employeeSalarySummary.observe(this) { summary ->
            updateSalarySummaryDisplay(summary)
        }
        
        viewModel.selectedMonth.observe(this) { month ->
            updateMonthDisplay()
            // Reload salary summary if employee is selected
            selectedEmployee?.let { employee ->
                viewModel.loadEmployeeSalarySummary(employee.id)
            }
        }
    }
    
    private fun setupEmployeeAutoCompleteAdapter(employees: List<com.example.payrollapp.data.Employee>) {
        val employeeNames = employees.map { "${it.name} (${it.employeeCode})" }
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, employeeNames)
        autoCompleteEmployee.setAdapter(adapter)
        autoCompleteEmployee.threshold = 1 // Start showing suggestions after 1 character
    }
    
    private fun savePayment() {
        if (selectedEmployeeId == 0) {
            Toast.makeText(this, "Please select an employee", Toast.LENGTH_SHORT).show()
            return
        }
        
        val amount = editAmount.text.toString().toDoubleOrNull()
        if (amount == null || amount <= 0) {
            layoutAmount.error = "Please enter a valid amount"
            return
        }
        
        viewModel.saveManualPayment(
            employeeId = selectedEmployeeId,
            amount = amount,
            workDate = selectedWorkDate,
            allowances = 0.0,
            deductions = 0.0,
            paymentMethod = "Manual",
            remarks = "Daily payment entry"
        )
    }
    
    private fun clearForm() {
        autoCompleteEmployee.setText("")
        selectedEmployeeId = 0
        selectedEmployee = null
        editAmount.setText("")
        selectedWorkDate = Date()
        editWorkDate.setText(DateUtils.formatDisplayDate(selectedWorkDate))
        layoutAmount.error = null
        cardSalarySummary.visibility = View.GONE
        cardCyclePayments.visibility = View.GONE
    }
    
    private fun updateSalarySummaryDisplay(summary: com.example.payrollapp.data.EmployeeSalarySummary) {
        val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
        val yearFormat = SimpleDateFormat("yyyy", Locale.getDefault())
        
        textSalaryCycleDates.text = "${dateFormat.format(summary.cycleStartDate)} - ${dateFormat.format(summary.cycleEndDate)}, ${yearFormat.format(summary.cycleStartDate)}"
        textTotalSalary.text = CurrencyUtils.formatCurrency(summary.totalSalary)
        textPaidAmount.text = CurrencyUtils.formatCurrency(summary.paidAmount)
        textPendingAmount.text = CurrencyUtils.formatCurrency(summary.pendingAmount)
        textOverdueAmount.text = CurrencyUtils.formatCurrency(summary.overdueAmount)
        textWorkingDays.text = "${summary.workingDaysInCycle} days"
        
        // Update cycle payments
        if (summary.paymentsInCycle.isNotEmpty()) {
            cyclePaymentAdapter.updatePayments(summary.paymentsInCycle)
            recyclerCyclePayments.visibility = View.VISIBLE
            textNoPayments.visibility = View.GONE
        } else {
            recyclerCyclePayments.visibility = View.GONE
            textNoPayments.visibility = View.VISIBLE
        }
        
        // Update date picker to restrict to salary cycle dates
        updateDatePickerRestrictions(summary.cycleStartDate, summary.cycleEndDate)
    }
    
    private fun updateMonthDisplay() {
        val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        val selectedMonth = viewModel.selectedMonth.value ?: Date()
        textSelectedMonth.text = monthFormat.format(selectedMonth)
    }
    
    private fun updateDatePickerRestrictions(cycleStart: Date, cycleEnd: Date) {
        // Update the date picker setup to restrict dates to salary cycle
        editWorkDate.setOnClickListener {
            showDatePicker(cycleStart, cycleEnd)
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
