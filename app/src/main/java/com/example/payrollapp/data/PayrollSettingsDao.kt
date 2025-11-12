package com.example.payrollapp.data

import androidx.room.*

@Dao
interface PayrollSettingsDao {
    @Query("SELECT * FROM payroll_settings WHERE id = 1")
    suspend fun getSettings(): PayrollSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: PayrollSettings)

    @Query("UPDATE payroll_settings SET lastEmployeeNumber = :number WHERE id = 1")
    suspend fun updateLastEmployeeNumber(number: Int)
}
