package com.example.payrollapp.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val displayDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val inputDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val monthYearFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    private val periodFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault()) // Changed to year-month only
    
    fun formatDisplayDate(date: Date): String {
        return displayDateFormat.format(date)
    }
    
    fun formatMonthYear(date: Date): String {
        return monthYearFormat.format(date)
    }
    
    fun formatDateForPeriod(date: Date): String {
        return periodFormat.format(date)
    }
    
    fun parseInputDate(dateString: String): Date? {
        return try {
            inputDateFormat.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
    
    fun isToday(date: Date): Boolean {
        val today = Calendar.getInstance()
        val checkDate = Calendar.getInstance().apply { time = date }
        
        return today.get(Calendar.YEAR) == checkDate.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == checkDate.get(Calendar.DAY_OF_YEAR)
    }
    
    fun isOverdue(date: Date): Boolean {
        return date.before(Date())
    }
    
    fun daysBetween(startDate: Date, endDate: Date): Int {
        val diffInMillis = endDate.time - startDate.time
        return (diffInMillis / (1000 * 60 * 60 * 24)).toInt()
    }
}
