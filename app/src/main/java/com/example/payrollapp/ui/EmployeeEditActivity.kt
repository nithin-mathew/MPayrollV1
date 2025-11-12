package com.example.payrollapp.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.payrollapp.R
import com.example.payrollapp.utils.DateUtils
import com.example.payrollapp.viewmodel.EmployeeEditViewModel
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.*

class EmployeeEditActivity : AppCompatActivity() {
    private lateinit var viewModel: EmployeeEditViewModel
    
    // Form fields
    private lateinit var layoutEmployeeCode: TextInputLayout
    private lateinit var editEmployeeCode: TextInputEditText
    private lateinit var layoutName: TextInputLayout
    private lateinit var editName: TextInputEditText
    private lateinit var layoutDesignation: TextInputLayout
    private lateinit var editDesignation: TextInputEditText
    private lateinit var layoutJoiningDate: TextInputLayout
    private lateinit var editJoiningDate: TextInputEditText
    private lateinit var layoutTerminationDate: TextInputLayout
    private lateinit var editTerminationDate: TextInputEditText
    private lateinit var spinnerSalaryType: Spinner
    private lateinit var layoutSalaryAmount: TextInputLayout
    private lateinit var editSalaryAmount: TextInputEditText
    private lateinit var layoutBankAccount: TextInputLayout
    private lateinit var editBankAccount: TextInputEditText
    private lateinit var layoutPhoneNumber: TextInputLayout
    private lateinit var editPhoneNumber: TextInputEditText
    private lateinit var layoutEmail: TextInputLayout
    private lateinit var editEmail: TextInputEditText
    
    // UI controls
    private lateinit var buttonSave: Button
    private lateinit var buttonCancel: Button
    private lateinit var progressBar: ProgressBar
    
    private var isEditMode = false
    private var isViewOnlyMode = false
    private var selectedJoiningDate = Date()
    private var selectedTerminationDate: Date? = null
    private var isUpdatingFromViewModel = false // Flag to prevent circular updates
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee_edit)
        
        initViews()
        setupViewModel()
        setupDatePicker()
        setupSalaryTypeSpinner()
        setupListeners()
        
        // Check if editing existing employee
        val employeeId = intent.getIntExtra("employee_id", 0)
        isViewOnlyMode = intent.getBooleanExtra("view_only", false)
        
        if (employeeId > 0) {
            isEditMode = true
            viewModel.initializeForEdit(employeeId)
            supportActionBar?.title = if (isViewOnlyMode) "Employee Details" else "Edit Employee"
        } else {
            isEditMode = false
            viewModel.initializeForAdd()
            supportActionBar?.title = "Add Employee"
        }
        
        if (isViewOnlyMode) {
            setViewOnlyMode()
        }
        
        observeData()
    }
    
    private fun initViews() {
        // Initialize all form fields
        layoutEmployeeCode = findViewById(R.id.layoutEmployeeCode)
        editEmployeeCode = findViewById(R.id.editEmployeeCode)
        layoutName = findViewById(R.id.layoutName)
        editName = findViewById(R.id.editName)
        layoutDesignation = findViewById(R.id.layoutDesignation)
        editDesignation = findViewById(R.id.editDesignation)
        layoutJoiningDate = findViewById(R.id.layoutJoiningDate)
        editJoiningDate = findViewById(R.id.editJoiningDate)
        layoutTerminationDate = findViewById(R.id.layoutTerminationDate)
        editTerminationDate = findViewById(R.id.editTerminationDate)
        spinnerSalaryType = findViewById(R.id.spinnerSalaryType)
        layoutSalaryAmount = findViewById(R.id.layoutSalaryAmount)
        editSalaryAmount = findViewById(R.id.editSalaryAmount)
        layoutBankAccount = findViewById(R.id.layoutBankAccount)
        editBankAccount = findViewById(R.id.editBankAccount)
        layoutPhoneNumber = findViewById(R.id.layoutPhoneNumber)
        editPhoneNumber = findViewById(R.id.editPhoneNumber)
        layoutEmail = findViewById(R.id.layoutEmail)
        editEmail = findViewById(R.id.editEmail)
        
        buttonSave = findViewById(R.id.buttonSave)
        buttonCancel = findViewById(R.id.buttonCancel)
        progressBar = findViewById(R.id.progressBar)
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[EmployeeEditViewModel::class.java]
    }
    
    private fun setupDatePicker() {
        editJoiningDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.time = selectedJoiningDate
            
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedJoiningDate = calendar.time
                    editJoiningDate.setText(DateUtils.formatDisplayDate(selectedJoiningDate))
                    viewModel.updateEmployeeField("joiningDate", selectedJoiningDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        
        editTerminationDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            if (selectedTerminationDate != null) {
                calendar.time = selectedTerminationDate
            }
            
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    selectedTerminationDate = calendar.time
                    editTerminationDate.setText(DateUtils.formatDisplayDate(selectedTerminationDate!!))
                    viewModel.updateEmployeeField("terminationDate", selectedTerminationDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        
        // Add clear button functionality for termination date
        editTerminationDate.setOnLongClickListener {
            selectedTerminationDate = null
            editTerminationDate.setText("")
            viewModel.updateEmployeeField("terminationDate", null)
            Toast.makeText(this, "Termination date cleared (Employee reactivated)", Toast.LENGTH_SHORT).show()
            true
        }
    }
    
    private fun setupSalaryTypeSpinner() {
        val salaryTypes = arrayOf("daily", "weekly", "monthly")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, salaryTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSalaryType.adapter = adapter
        
        spinnerSalaryType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                viewModel.updateEmployeeField("salaryType", salaryTypes[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
    
    private fun setupListeners() {
        buttonSave.setOnClickListener {
            updateViewModelFromForm()
            viewModel.saveEmployee()
        }
        
        buttonCancel.setOnClickListener {
            finish()
        }
        
        // Setup text watchers for real-time updates
        setupTextWatchers()
    }
    
    private fun setupTextWatchers() {
        // Helper function to create text watcher with cursor preservation
        fun createTextWatcher(fieldName: String, updateAction: (String) -> Unit) = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                if (!isUpdatingFromViewModel) {
                    updateAction(s.toString())
                }
            }
        }
        
        editEmployeeCode.addTextChangedListener(createTextWatcher("employeeCode") { text ->
            viewModel.updateEmployeeField("employeeCode", text.trim())
        })
        
        editName.addTextChangedListener(createTextWatcher("name") { text ->
            viewModel.updateEmployeeField("name", text.trim())
        })
        
        editDesignation.addTextChangedListener(createTextWatcher("designation") { text ->
            viewModel.updateEmployeeField("designation", text.trim())
        })
        
        editSalaryAmount.addTextChangedListener(createTextWatcher("salaryAmount") { text ->
            if (text.isNotEmpty()) {
                viewModel.updateEmployeeField("salaryAmount", text.toDoubleOrNull() ?: 0.0)
            }
        })
        
        editBankAccount.addTextChangedListener(createTextWatcher("bankAccount") { text ->
            viewModel.updateEmployeeField("bankAccount", text.trim())
        })
        
        editPhoneNumber.addTextChangedListener(createTextWatcher("phoneNumber") { text ->
            viewModel.updateEmployeeField("phoneNumber", text.trim())
        })
        
        editEmail.addTextChangedListener(createTextWatcher("email") { text ->
            viewModel.updateEmployeeField("email", text.trim())
        })
    }
    
    private fun updateViewModelFromForm() {
        // TextWatchers handle real-time updates, this just ensures data is current before save
        // Update joining date since it's handled by date picker
        viewModel.updateEmployeeField("joiningDate", selectedJoiningDate)
        
        // Update termination date
        viewModel.updateEmployeeField("terminationDate", selectedTerminationDate)
        
        // Update salary type from spinner
        val salaryType = if (spinnerSalaryType.selectedItem != null) {
            spinnerSalaryType.selectedItem.toString()
        } else {
            "monthly"
        }
        viewModel.updateEmployeeField("salaryType", salaryType)
    }
    
    private fun observeData() {
        viewModel.employee.observe(this) { employee ->
            if (!isUpdatingFromViewModel) {
                updateFormFromEmployee(employee)
            }
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            buttonSave.isEnabled = !isLoading
        }
        
        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
        
        viewModel.saveSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Employee saved successfully", Toast.LENGTH_SHORT).show()
                finish()
                viewModel.clearSaveSuccess()
            }
        }
        
        viewModel.validationErrors.observe(this) { errors ->
            clearValidationErrors()
            errors.forEach { (field, message) ->
                when (field) {
                    "name" -> layoutName.error = message
                    "designation" -> layoutDesignation.error = message
                    "salaryAmount" -> layoutSalaryAmount.error = message
                    "email" -> layoutEmail.error = message
                    "phoneNumber" -> layoutPhoneNumber.error = message
                }
            }
        }
    }
    
    private fun updateFormFromEmployee(employee: com.example.payrollapp.data.Employee) {
        // Temporarily disable observers to prevent circular updates
        val wasUpdating = isUpdatingFromViewModel
        isUpdatingFromViewModel = true
        
        setTextSafely(editEmployeeCode, employee.employeeCode)
        setTextSafely(editName, employee.name)
        setTextSafely(editDesignation, employee.designation)
        selectedJoiningDate = employee.joiningDate
        setTextSafely(editJoiningDate, DateUtils.formatDisplayDate(employee.joiningDate))
        
        // Handle termination date
        selectedTerminationDate = employee.terminationDate
        setTextSafely(editTerminationDate, 
            if (employee.terminationDate != null) DateUtils.formatDisplayDate(employee.terminationDate) else ""
        )
        
        // Set salary type spinner
        val salaryTypes = arrayOf("daily", "weekly", "monthly")
        val position = salaryTypes.indexOf(employee.salaryType)
        if (position >= 0) {
            spinnerSalaryType.setSelection(position)
        }
        
        setTextSafely(editSalaryAmount, if (employee.salaryAmount > 0) employee.salaryAmount.toString() else "")
        setTextSafely(editBankAccount, employee.bankAccount)
        setTextSafely(editPhoneNumber, employee.phoneNumber)
        setTextSafely(editEmail, employee.email)
        
        // Restore the original flag state
        isUpdatingFromViewModel = wasUpdating
    }
    
    private fun setTextSafely(editText: TextInputEditText, text: String) {
        // Only update if the text is actually different to avoid unnecessary cursor movements
        if (editText.text.toString() != text) {
            val currentSelection = editText.selectionStart
            val wasUpdating = isUpdatingFromViewModel
            isUpdatingFromViewModel = true
            
            editText.setText(text)
            
            // Restore cursor position if it's still valid and the field is focused
            if (currentSelection <= text.length && editText.isFocused && currentSelection > 0) {
                try {
                    editText.setSelection(minOf(currentSelection, text.length))
                } catch (e: Exception) {
                    // Ignore cursor position errors
                }
            }
            
            isUpdatingFromViewModel = wasUpdating
        }
    }
    
    private fun clearValidationErrors() {
        layoutName.error = null
        layoutDesignation.error = null
        layoutSalaryAmount.error = null
        layoutEmail.error = null
        layoutPhoneNumber.error = null
    }
    
    private fun setViewOnlyMode() {
        editEmployeeCode.isEnabled = false
        editName.isEnabled = false
        editDesignation.isEnabled = false
        editJoiningDate.isEnabled = false
        spinnerSalaryType.isEnabled = false
        editSalaryAmount.isEnabled = false
        editBankAccount.isEnabled = false
        editPhoneNumber.isEnabled = false
        editEmail.isEnabled = false
        buttonSave.visibility = android.view.View.GONE
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
