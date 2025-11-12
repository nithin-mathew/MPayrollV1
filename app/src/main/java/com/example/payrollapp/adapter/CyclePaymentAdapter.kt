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

class CyclePaymentAdapter : RecyclerView.Adapter<CyclePaymentAdapter.PaymentViewHolder>() {
    private var payments = listOf<Salary>()

    fun updatePayments(newPayments: List<Salary>) {
        payments = newPayments
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaymentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cycle_payment, parent, false)
        return PaymentViewHolder(view)
    }

    override fun onBindViewHolder(holder: PaymentViewHolder, position: Int) {
        holder.bind(payments[position])
    }

    override fun getItemCount(): Int = payments.size

    class PaymentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textWorkDate: TextView = itemView.findViewById(R.id.textWorkDate)
        private val textAmount: TextView = itemView.findViewById(R.id.textAmount)
        private val textPaymentDate: TextView = itemView.findViewById(R.id.textPaymentDate)

        fun bind(payment: Salary) {
            textWorkDate.text = "Work: ${DateUtils.formatDisplayDate(payment.workDate)}"
            textAmount.text = CurrencyUtils.formatCurrency(payment.amount)
            textPaymentDate.text = "Paid: ${DateUtils.formatDisplayDate(payment.paymentDate)}"
        }
    }
}
