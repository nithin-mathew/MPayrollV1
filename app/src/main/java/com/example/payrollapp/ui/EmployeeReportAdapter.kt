package com.example.payrollapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils
import com.example.payrollapp.viewmodel.EmployeeReportData

class EmployeeReportAdapter(
    private val onEmployeeClick: (EmployeeReportData) -> Unit
) : RecyclerView.Adapter<EmployeeReportAdapter.ViewHolder>() {
    
    private var reportData = listOf<EmployeeReportData>()
    
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textEmployeeName: TextView = itemView.findViewById(R.id.textEmployeeName)
        val textEmployeeCode: TextView = itemView.findViewById(R.id.textEmployeeCode)
        val textDesignation: TextView = itemView.findViewById(R.id.textDesignation)
        val textTotalEarnings: TextView = itemView.findViewById(R.id.textTotalEarnings)
        val textPendingAmount: TextView = itemView.findViewById(R.id.textPendingAmount)
        val textPaymentCounts: TextView = itemView.findViewById(R.id.textPaymentCounts)
        val textLastPayment: TextView = itemView.findViewById(R.id.textLastPayment)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee_report, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val report = reportData[position]
        val employee = report.employee
        
        holder.textEmployeeName.text = employee.name
        holder.textEmployeeCode.text = employee.employeeCode
        holder.textDesignation.text = employee.designation
        holder.textTotalEarnings.text = CurrencyUtils.formatCurrency(report.totalEarnings)
        holder.textPendingAmount.text = CurrencyUtils.formatCurrency(report.pendingAmount)
        holder.textPaymentCounts.text = "${report.totalPayments} paid, ${report.pendingPayments} pending"
        
        holder.textLastPayment.text = report.lastPaymentDate?.let { 
            "Last payment: ${DateUtils.formatDisplayDate(it)}" 
        } ?: "No payments yet"
        
        holder.itemView.setOnClickListener {
            onEmployeeClick(report)
        }
    }
    
    override fun getItemCount() = reportData.size
    
    fun updateReports(newReports: List<EmployeeReportData>) {
        reportData = newReports
        notifyDataSetChanged()
    }
}
