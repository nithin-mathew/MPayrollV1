package com.example.payrollapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface SalaryDao {
    @Query("SELECT * FROM salaries WHERE employeeId = :employeeId ORDER BY paymentDate DESC")
    suspend fun getSalariesForEmployee(employeeId: Int): List<Salary>

    @Insert
    suspend fun insert(salary: Salary): Long

    @Update
    suspend fun update(salary: Salary)

    @Query("SELECT * FROM salaries ORDER BY paymentDate DESC")
    suspend fun getAll(): List<Salary>

    @Query("SELECT * FROM salaries WHERE isPaid = 0 ORDER BY workDate ASC")
    fun getPendingSalaries(): Flow<List<Salary>>

    @Query("SELECT * FROM salaries WHERE workDate <= :date AND isPaid = 0")
    suspend fun getOverdueSalaries(date: Date): List<Salary>

    @Query("SELECT SUM(netAmount) FROM salaries WHERE isPaid = 0")
    suspend fun getTotalPendingAmount(): Double?

    @Query("SELECT COUNT(*) FROM salaries WHERE isPaid = 0")
    suspend fun getPendingPaymentCount(): Int

    @Query("SELECT * FROM salaries WHERE period = :period")
    suspend fun getSalariesForPeriod(period: String): List<Salary>

    @Query("UPDATE salaries SET isPaid = 1, paymentDate = :paymentDate WHERE id = :salaryId")
    suspend fun markAsPaid(salaryId: Int, paymentDate: Date)
    
    // Manual payment methods
    @Query("SELECT * FROM salaries WHERE isManualEntry = 1 ORDER BY paymentDate DESC LIMIT :limit")
    suspend fun getRecentManualPayments(limit: Int): List<Salary>
    
    @Query("SELECT * FROM salaries WHERE employeeId = :employeeId AND workDate = :workDate LIMIT 1")
    suspend fun getPaymentForEmployeeAndDate(employeeId: Int, workDate: Date): Salary?
    
    @Query("SELECT * FROM salaries WHERE employeeId = :employeeId AND workDate BETWEEN :startDate AND :endDate ORDER BY workDate DESC")
    suspend fun getPaymentsBetweenDates(employeeId: Int, startDate: Date, endDate: Date): List<Salary>
    
    @Query("SELECT * FROM salaries WHERE employeeId = :employeeId AND workDate BETWEEN :startDate AND :endDate ORDER BY workDate DESC")
    suspend fun getSalariesForEmployeeInPeriod(employeeId: Int, startDate: Date, endDate: Date): List<Salary>
    
    // Dashboard statistics for manual payments
    @Query("SELECT COUNT(*) FROM salaries WHERE isManualEntry = 1")
    suspend fun getTotalManualPaymentCount(): Int
    
    @Query("SELECT SUM(netAmount) FROM salaries WHERE isManualEntry = 1")
    suspend fun getTotalManualPaymentAmount(): Double?
}
