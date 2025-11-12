package com.example.payrollapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.payrollapp.R
import com.example.payrollapp.data.Salary
import com.example.payrollapp.utils.CurrencyUtils
import com.example.payrollapp.utils.DateUtils

class PaymentDetailAdapter : RecyclerView.Adapter<PaymentDetailAdapter.PaymentDetailViewHolder>() {
    private var payments = listOf<Salary>()

    fun updatePayments(newPayments: List<Salary>) {
        payments = newPayments
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentDetailViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment_detail, parent, false)
        return PaymentDetailViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentDetailViewHolder, position: Int) {
        holder.bind(payments[position])
    }

    override fun getItemCount(): Int = payments.size

    class PaymentDetailViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textEmployeeName: TextView = itemView.findViewById(R.id.textEmployeeName)
        private val textPaymentDate: TextView = itemView.findViewById(R.id.textPaymentDate)
        private val textWorkDate: TextView = itemView.findViewById(R.id.textWorkDate)
        private val textAmount: TextView = itemView.findViewById(R.id.textAmount)
        private val textPaymentMethod: TextView = itemView.findViewById(R.id.textPaymentMethod)

        fun bind(payment: Salary) {
            textEmployeeName.text = if (payment.employeeName.isNotEmpty()) {
                payment.employeeName
            } else {
                "Employee ID: ${payment.employeeId}"
            }
            textPaymentDate.text = "Paid: ${DateUtils.formatDisplayDate(payment.paymentDate)}"
            textWorkDate.text = "Work: ${DateUtils.formatDisplayDate(payment.workDate)}"
            textAmount.text = CurrencyUtils.formatCurrency(payment.amount)
            textPaymentMethod.text = payment.paymentMethod
        }
    }
}
