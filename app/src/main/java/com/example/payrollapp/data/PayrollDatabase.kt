package com.example.payrollapp.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context

@Database(
    entities = [Employee::class, Salary::class, PayrollSettings::class], 
    version = 5,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PayrollDatabase : RoomDatabase() {
    abstract fun employeeDao(): EmployeeDao
    abstract fun salaryDao(): SalaryDao
    abstract fun payrollSettingsDao(): PayrollSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: PayrollDatabase? = null
        
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add employeeName column to salaries table
                database.execSQL("ALTER TABLE salaries ADD COLUMN employeeName TEXT NOT NULL DEFAULT ''")
            }
        }
        
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add terminationDate column to employees table
                database.execSQL("ALTER TABLE employees ADD COLUMN terminationDate INTEGER")
            }
        }

        fun getDatabase(context: Context): PayrollDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PayrollDatabase::class.java,
                    "payroll_database"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration() // For development
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
