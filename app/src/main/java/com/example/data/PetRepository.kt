package com.example.data

import kotlinx.coroutines.flow.Flow

class PetRepository(private val petDao: PetDao) {

    // Pet Profile
    val petProfile: Flow<PetProfile?> = petDao.getPetProfile()

    suspend fun insertOrUpdateProfile(profile: PetProfile) {
        petDao.insertOrUpdateProfile(profile)
    }

    // Daily Logs
    val allDailyLogs: Flow<List<DailyLog>> = petDao.getAllDailyLogs()

    suspend fun insertDailyLog(log: DailyLog) {
        petDao.insertDailyLog(log)
    }

    suspend fun deleteDailyLog(log: DailyLog) {
        petDao.deleteDailyLog(log)
    }

    // Health Reminders
    val allReminders: Flow<List<HealthReminder>> = petDao.getAllReminders()

    suspend fun insertReminder(reminder: HealthReminder) {
        petDao.insertReminder(reminder)
    }

    suspend fun updateReminderStatus(id: Int, completed: Boolean, logDate: String) {
        petDao.updateReminderStatus(id, completed, logDate)
    }

    suspend fun deleteReminderById(id: Int) {
        petDao.deleteReminderById(id)
    }

    // Weight Records
    val allWeightRecords: Flow<List<WeightRecord>> = petDao.getAllWeightRecords()

    suspend fun insertWeightRecord(record: WeightRecord) {
        petDao.insertWeightRecord(record)
    }

    suspend fun deleteWeightRecord(record: WeightRecord) {
        petDao.deleteWeightRecord(record)
    }

    // Ledger Records
    val allLedgerRecords: Flow<List<LedgerRecord>> = petDao.getAllLedgerRecords()

    suspend fun insertLedgerRecord(record: LedgerRecord) {
        petDao.insertLedgerRecord(record)
    }

    suspend fun deleteLedgerRecord(record: LedgerRecord) {
        petDao.deleteLedgerRecord(record)
    }
}
