package com.example.payrollapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeCode: String,
    val name: String,
    val designation: String,
    val joiningDate: Date,
    val terminationDate: Date? = null, // Termination date (null if active)
    val salaryType: String, // "daily", "monthly" or "weekly" 
    val salaryAmount: Double, // Daily rate in rupees (or monthly/weekly amount)
    val bankAccount: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val isActive: Boolean = true
)
