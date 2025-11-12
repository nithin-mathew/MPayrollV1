package com.example.payrollapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.data.Employee
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils

class EmployeeAdapter(
    private val onEmployeeAction: (Employee, String) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder>() {
    
    private var employees = listOf<Employee>()
    
    fun updateEmployees(newEmployees: List<Employee>) {
        employees = newEmployees
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return EmployeeViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        holder.bind(employees[position])
    }
    
    override fun getItemCount(): Int = employees.size
    
    inner class EmployeeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textName: TextView = itemView.findViewById(R.id.textEmployeeName)
        private val textCode: TextView = itemView.findViewById(R.id.textEmployeeCode)
        private val textDesignation: TextView = itemView.findViewById(R.id.textDesignation)
        private val textSalary: TextView = itemView.findViewById(R.id.textSalary)
        private val textJoiningDate: TextView = itemView.findViewById(R.id.textJoiningDate)
        private val buttonEdit: Button = itemView.findViewById(R.id.buttonEdit)
        private val buttonDelete: Button = itemView.findViewById(R.id.buttonDelete)
        
        fun bind(employee: Employee) {
            textName.text = employee.name
            textCode.text = employee.employeeCode
            textDesignation.text = employee.designation
            textSalary.text = "${CurrencyUtils.formatCurrency(employee.salaryAmount)} (${employee.salaryType})"
            
            // Show joining date and termination status
            val joiningText = "Joined: ${DateUtils.formatDisplayDate(employee.joiningDate)}"
            if (employee.terminationDate != null) {
                textJoiningDate.text = "$joiningText | Terminated: ${DateUtils.formatDisplayDate(employee.terminationDate)}"
                textJoiningDate.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                textName.setTextColor(itemView.context.getColor(android.R.color.darker_gray))
                buttonDelete.text = "🔄" // Reactivate icon
                buttonDelete.backgroundTintList = itemView.context.getColorStateList(android.R.color.holo_blue_dark)
            } else {
                textJoiningDate.text = joiningText
                textJoiningDate.setTextColor(itemView.context.getColor(android.R.color.darker_gray))
                textName.setTextColor(itemView.context.getColor(android.R.color.black))
                buttonDelete.text = "🗑️" // Delete/terminate icon
                buttonDelete.backgroundTintList = itemView.context.getColorStateList(android.R.color.holo_red_dark)
            }
            
            buttonEdit.setOnClickListener {
                onEmployeeAction(employee, "edit")
            }
            
            buttonDelete.setOnClickListener {
                if (employee.terminationDate != null) {
                    onEmployeeAction(employee, "reactivate")
                } else {
                    onEmployeeAction(employee, "terminate")
                }
            }
            
            itemView.setOnClickListener {
                onEmployeeAction(employee, "view")
            }
        }
    }
}
