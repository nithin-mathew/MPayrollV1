package com.example.payrollapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "salaries")
data class Salary(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: Int,
    val employeeName: String = "", // Employee name for easier reporting
    val amount: Double, // Amount in rupees for the payment
    val paymentDate: Date, // Date when payment was made
    val workDate: Date, // Date for which work was done (for daily payments)
    val period: String, // e.g., "2025-09-02" for daily, "2025-08" for monthly
    val isPaid: Boolean = true, // Always true for manual payments
    val paymentMethod: String = "Manual", // Payment method used
    val deductions: Double = 0.0,
    val allowances: Double = 0.0,
    val netAmount: Double = amount + allowances - deductions,
    val remarks: String = "",
    val isManualEntry: Boolean = true // Flag to indicate manual payment entry
)
