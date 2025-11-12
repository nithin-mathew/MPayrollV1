package com.example.payrollapp.utils

import java.text.NumberFormat
import java.util.*

object CurrencyUtils {
    private val indianCurrencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    
    fun formatCurrency(amount: Double): String {
        return indianCurrencyFormat.format(amount)
    }
    
    fun formatCurrencyWithoutSymbol(amount: Double): String {
        return String.format(Locale.getDefault(), "%.2f", amount)
    }
    
    fun parseCurrency(currencyString: String): Double {
        return try {
            currencyString.replace("[₹,\\s]".toRegex(), "").toDouble()
        } catch (e: NumberFormatException) {
            0.0
        }
    }
}
