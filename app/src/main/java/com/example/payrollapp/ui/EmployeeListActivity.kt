package com.example.payrollapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.data.Employee
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils
import com.example.payrollapp.viewmodel.EmployeeListViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class EmployeeListActivity : AppCompatActivity() {
    private lateinit var viewModel: EmployeeListViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EmployeeAdapter
    private lateinit var searchView: SearchView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    private lateinit var emptyView: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee_list)
        
        setupToolbar()
        initViews()
        setupRecyclerView()
        setupViewModel()
        observeData()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Employee List"
    }
    
    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewEmployees)
        searchView = findViewById(R.id.searchViewEmployees)
        fabAdd = findViewById(R.id.fabAddEmployee)
        progressBar = findViewById(R.id.progressBar)
        emptyView = findViewById(R.id.textEmptyView)
        
        // Setup FAB click listener
        fabAdd.setOnClickListener {
            val intent = Intent(this, EmployeeEditActivity::class.java)
            startActivity(intent)
        }
        
        // Setup search functionality
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.searchEmployees(it) }
                return true
            }
            
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.searchEmployees(newText ?: "")
                return true
            }
        })
    }
    
    private fun setupRecyclerView() {
        adapter = EmployeeAdapter { employee, action ->
            when (action) {
                "edit" -> {
                    val intent = Intent(this, EmployeeEditActivity::class.java)
                    intent.putExtra("employee_id", employee.id)
                    startActivity(intent)
                }
                "delete" -> showDeleteConfirmation(employee)
                "terminate" -> showTerminateConfirmation(employee)
                "reactivate" -> showReactivateConfirmation(employee)
                "view" -> {
                    val intent = Intent(this, EmployeeEditActivity::class.java)
                    intent.putExtra("employee_id", employee.id)
                    intent.putExtra("view_only", true)
                    startActivity(intent)
                }
            }
        }
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[EmployeeListViewModel::class.java]
    }
    
    private fun observeData() {
        viewModel.allEmployees.observe(this) { employees ->
            updateEmployeeList(employees)
        }
        
        viewModel.filteredEmployees.observe(this) { employees ->
            updateEmployeeList(employees)
        }
        
        viewModel.isLoading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }
        
        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }
    
    private fun updateEmployeeList(employees: List<Employee>) {
        adapter.updateEmployees(employees)
        
        if (employees.isEmpty()) {
            emptyView.visibility = android.view.View.VISIBLE
            recyclerView.visibility = android.view.View.GONE
        } else {
            emptyView.visibility = android.view.View.GONE
            recyclerView.visibility = android.view.View.VISIBLE
        }
    }
    
    private fun showDeleteConfirmation(employee: Employee) {
        AlertDialog.Builder(this)
            .setTitle("Delete Employee")
            .setMessage("Are you sure you want to deactivate ${employee.name}? This action will hide the employee from the active list but preserve all salary records.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteEmployee(employee)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showTerminateConfirmation(employee: Employee) {
        AlertDialog.Builder(this)
            .setTitle("Terminate Employee")
            .setMessage("Are you sure you want to terminate ${employee.name}? This will mark them as terminated with today's date. You can reactivate them later if needed.")
            .setPositiveButton("Terminate") { _, _ ->
                viewModel.terminateEmployee(employee.id, java.util.Date())
                Toast.makeText(this, "${employee.name} has been terminated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showReactivateConfirmation(employee: Employee) {
        AlertDialog.Builder(this)
            .setTitle("Reactivate Employee")
            .setMessage("Are you sure you want to reactivate ${employee.name}? This will remove their termination date and mark them as active again.")
            .setPositiveButton("Reactivate") { _, _ ->
                viewModel.reactivateEmployee(employee.id)
                Toast.makeText(this, "${employee.name} has been reactivated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh data when returning from edit screen
        viewModel.searchEmployees(viewModel.searchQuery.value ?: "")
    }
}
