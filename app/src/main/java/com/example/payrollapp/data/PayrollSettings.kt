package com.example.payrollapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payroll_settings")
data class PayrollSettings(
    @PrimaryKey val id: Int = 1, // Single row table
    val companyName: String = "Company Name",
    val currency: String = "₹", // Rupees symbol
    val payrollCycleType: String = "monthly", // monthly, weekly, bi-weekly
    val defaultPaymentMethod: String = "Bank Transfer",
    val autoGenerateEmployeeCode: Boolean = true,
    val lastEmployeeNumber: Int = 0
)
