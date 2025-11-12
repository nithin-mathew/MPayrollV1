package com.example.payrollapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils
import com.example.payrollapp.viewmodel.EmployeeMonthlyData

class MonthlyEmployeeAdapter : RecyclerView.Adapter<MonthlyEmployeeAdapter.ViewHolder>() {
    
    private var employeeData = listOf<EmployeeMonthlyData>()
    
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textEmployeeName: TextView = itemView.findViewById(R.id.textEmployeeName)
        val textEmployeeCode: TextView = itemView.findViewById(R.id.textEmployeeCode)
        val textSalaryAmount: TextView = itemView.findViewById(R.id.textSalaryAmount)
        val textPaymentStatus: TextView = itemView.findViewById(R.id.textPaymentStatus)
        val textPaymentDate: TextView = itemView.findViewById(R.id.textPaymentDate)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_monthly_employee, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val employee = employeeData[position]
        
        holder.textEmployeeName.text = employee.employeeName
        holder.textEmployeeCode.text = employee.employeeCode
        holder.textSalaryAmount.text = CurrencyUtils.formatCurrency(employee.salaryAmount)
        
        if (employee.isPaid) {
            holder.textPaymentStatus.text = "PAID"
            holder.textPaymentStatus.setTextColor(0xFF4CAF50.toInt()) // Green
            holder.textPaymentDate.text = employee.paymentDate?.let { 
                "Paid: ${DateUtils.formatDisplayDate(it)}" 
            } ?: "Paid: Date unknown"
            holder.textPaymentDate.visibility = View.VISIBLE
        } else {
            holder.textPaymentStatus.text = "PENDING"
            holder.textPaymentStatus.setTextColor(0xFFF57C00.toInt()) // Orange
            holder.textPaymentDate.visibility = View.GONE
        }
    }
    
    override fun getItemCount() = employeeData.size
    
    fun updateEmployeeData(newData: List<EmployeeMonthlyData>) {
        employeeData = newData
        notifyDataSetChanged()
    }
}
