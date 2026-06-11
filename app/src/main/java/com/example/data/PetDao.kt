package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PetDao {

    // Profile
    @Query("SELECT * FROM pet_profile WHERE id = 1 LIMIT 1")
    fun getPetProfile(): Flow<PetProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: PetProfile)

    // Daily Logs
    @Query("SELECT * FROM daily_logs ORDER BY timestamp DESC")
    fun getAllDailyLogs(): Flow<List<DailyLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyLog(log: DailyLog)

    @Delete
    suspend fun deleteDailyLog(log: DailyLog)

    // Health Reminders
    @Query("SELECT * FROM health_reminders ORDER BY dueDate ASC")
    fun getAllReminders(): Flow<List<HealthReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: HealthReminder)

    @Query("UPDATE health_reminders SET isCompleted = :completed, logDate = :logDate WHERE id = :id")
    suspend fun updateReminderStatus(id: Int, completed: Boolean, logDate: String)

    @Query("DELETE FROM health_reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Int)

    // Weight Records
    @Query("SELECT * FROM weight_records ORDER BY timestamp ASC")
    fun getAllWeightRecords(): Flow<List<WeightRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightRecord(record: WeightRecord)

    @Delete
    suspend fun deleteWeightRecord(record: WeightRecord)

    // Ledger Records
    @Query("SELECT * FROM ledger_records ORDER BY timestamp DESC")
    fun getAllLedgerRecords(): Flow<List<LedgerRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLedgerRecord(record: LedgerRecord)

    @Delete
    suspend fun deleteLedgerRecord(record: LedgerRecord)
}
