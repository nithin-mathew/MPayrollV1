package com.example.payrollapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActive(): Flow<List<Employee>>
    
    @Query("SELECT * FROM employees WHERE isActive = 1 ORDER BY name ASC")
    suspend fun getAllActiveEmployeesList(): List<Employee>

    @Query("SELECT * FROM employees ORDER BY name ASC")
    suspend fun getAll(): List<Employee>

    @Insert
    suspend fun insert(employee: Employee): Long

    @Update
    suspend fun update(employee: Employee)

    @Delete
    suspend fun delete(employee: Employee)

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun getById(id: Int): Employee?

    @Query("SELECT COUNT(*) FROM employees WHERE isActive = 1")
    suspend fun getActiveEmployeeCount(): Int

    @Query("SELECT * FROM employees WHERE employeeCode = :code")
    suspend fun getByEmployeeCode(code: String): Employee?

    @Query("UPDATE employees SET isActive = 0 WHERE id = :id")
    suspend fun deactivateEmployee(id: Int)
    
    @Query("UPDATE employees SET terminationDate = :terminationDate, isActive = 0 WHERE id = :id")
    suspend fun terminateEmployee(id: Int, terminationDate: Long)
    
    @Query("UPDATE employees SET terminationDate = NULL, isActive = 1 WHERE id = :id")
    suspend fun reactivateEmployee(id: Int)
    
    @Query("SELECT * FROM employees WHERE terminationDate IS NOT NULL ORDER BY terminationDate DESC")
    suspend fun getTerminatedEmployees(): List<Employee>
    
    @Query("SELECT * FROM employees WHERE terminationDate IS NULL AND isActive = 1 ORDER BY name ASC")
    suspend fun getActiveEmployeesOnly(): List<Employee>
}
