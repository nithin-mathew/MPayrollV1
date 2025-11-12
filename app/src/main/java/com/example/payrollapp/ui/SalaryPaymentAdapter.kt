package com.example.payrollapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.data.Employee
import com.example.payrollapp.data.Salary
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils

class SalaryPaymentAdapter(
    private val onSalaryAction: (Salary, String) -> Unit,
    private val onSelectionChanged: (Int, Salary, Boolean) -> Unit
) : RecyclerView.Adapter<SalaryPaymentAdapter.SalaryViewHolder>() {

    private var salaries = listOf<Salary>()
    private var employeeMap = mapOf<Int, Employee>()
    private var selectedSalaries = setOf<Int>()

    class SalaryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkboxSelect: CheckBox = itemView.findViewById(R.id.checkboxSelect)
        val textEmployeeName: TextView = itemView.findViewById(R.id.textEmployeeName)
        val textEmployeeCode: TextView = itemView.findViewById(R.id.textEmployeeCode)
        val textSalaryAmount: TextView = itemView.findViewById(R.id.textSalaryAmount)
        val textPeriod: TextView = itemView.findViewById(R.id.textPeriod)
        val textDueDate: TextView = itemView.findViewById(R.id.textDueDate)
        val textStatus: TextView = itemView.findViewById(R.id.textStatus)
        val buttonPayNow: Button = itemView.findViewById(R.id.buttonPayNow)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SalaryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_salary_payment, parent, false)
        return SalaryViewHolder(view)
    }

    override fun onBindViewHolder(holder: SalaryViewHolder, position: Int) {
        val salary = salaries[position]
        val employee = employeeMap[salary.employeeId]

        // Update checkbox state
        holder.checkboxSelect.isChecked = selectedSalaries.contains(salary.id)
        
        // Employee information
        holder.textEmployeeName.text = employee?.name ?: "Unknown Employee"
        holder.textEmployeeCode.text = employee?.employeeCode ?: "N/A"
        
        // Salary information
        holder.textSalaryAmount.text = CurrencyUtils.formatCurrency(salary.netAmount)
        holder.textPeriod.text = "Period: ${salary.period}"
        holder.textDueDate.text = "Work Date: ${DateUtils.formatDisplayDate(salary.workDate)}"
        
        // Status indication
        val isOverdue = DateUtils.isOverdue(salary.workDate)
        holder.textStatus.text = if (isOverdue) "OVERDUE" else "PENDING"
        holder.textStatus.setTextColor(
            if (isOverdue) 0xFFD32F2F.toInt() else 0xFFF57C00.toInt()
        )
        
        // Set click listeners
        holder.checkboxSelect.setOnCheckedChangeListener { _, isChecked ->
            onSelectionChanged(salary.id, salary, isChecked)
        }
        
        holder.buttonPayNow.setOnClickListener {
            onSalaryAction(salary, "pay")
        }
        
        holder.itemView.setOnClickListener {
            holder.checkboxSelect.isChecked = !holder.checkboxSelect.isChecked
        }
    }

    override fun getItemCount() = salaries.size

    fun updateSalaries(newSalaries: List<Salary>) {
        salaries = newSalaries
        notifyDataSetChanged()
    }
    
    fun updateEmployeeMap(newEmployeeMap: Map<Int, Employee>) {
        employeeMap = newEmployeeMap
        notifyDataSetChanged()
    }
    
    fun updateSelectedSalaries(newSelectedSalaries: Set<Int>) {
        selectedSalaries = newSelectedSalaries
        notifyDataSetChanged()
    }
    
    fun getCurrentSalaries(): List<Salary> = salaries
}
