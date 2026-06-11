package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class PetViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PetRepository

    val petProfile: StateFlow<PetProfile?>
    val allDailyLogs: StateFlow<List<DailyLog>>
    val allReminders: StateFlow<List<HealthReminder>>
    val allWeightRecords: StateFlow<List<WeightRecord>>
    val allLedgerRecords: StateFlow<List<LedgerRecord>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = PetRepository(database.petDao())

        petProfile = repository.petProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        allDailyLogs = repository.allDailyLogs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allReminders = repository.allReminders.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allWeightRecords = repository.allWeightRecords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allLedgerRecords = repository.allLedgerRecords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed with delicious sample data if database is empty!
        viewModelScope.launch {
            val currentProfile = repository.petProfile.stateIn(viewModelScope).value
            // we check if profile exists, otherwise seed everything
            seedDatabaseIfEmpty()
        }
    }

    private suspend fun seedDatabaseIfEmpty() {
        // Collect first to see if we already have a profile
        val existing = repository.petProfile.firstOrNull()
        if (existing == null) {
            val defaultProfile = PetProfile(
                id = 1,
                name = "小麻薯",
                animalType = "猫咪",
                breed = "布偶猫",
                birthday = "2025-06-11",
                targetWeight = 6.0,
                dailyFoodGoal = 180.0,
                avatarEmoji = "🐱"
            )
            repository.insertOrUpdateProfile(defaultProfile)

            // Seed daily logs
            val now = System.currentTimeMillis()
            repository.insertDailyLog(
                DailyLog(
                    type = "MOOD",
                    note = "抱着最喜欢的毛绒老鼠在客厅疯跑，心情大好！",
                    valueString = "开心",
                    timestamp = now - 14400000 // 4 hrs ago
                )
            )
            repository.insertDailyLog(
                DailyLog(
                    type = "FEEDING",
                    note = "吃了鸡肉罐头 + 鲜肉配方冻干",
                    valueDouble = 100.0,
                    timestamp = now - 7200000 // 2 hrs ago
                )
            )
            repository.insertDailyLog(
                DailyLog(
                    type = "PLAYTIME",
                    note = "用激光笔逗猫棒互动玩耍了20分钟，消耗了不少精力",
                    valueDouble = 20.0,
                    timestamp = now - 3600000 // 1 hr ago
                )
            )

            // Seed health reminders
            repository.insertReminder(
                HealthReminder(
                    reminderType = "DEWORM_OUT",
                    title = "体外驱虫 (爱沃克/博来恩)",
                    dueDate = now + 2 * 24 * 3600 * 1000L, // in 2 days
                    isCompleted = false
                )
            )
            repository.insertReminder(
                HealthReminder(
                    reminderType = "VACCINE",
                    title = "年度猫三联疫苗接种",
                    dueDate = now + 15 * 24 * 3600 * 1000L, // in 15 days
                    isCompleted = false
                )
            )
            repository.insertReminder(
                HealthReminder(
                    reminderType = "DEWORM_IN",
                    title = "体内驱虫 (拜宠清/妙巴)",
                    dueDate = now - 10 * 24 * 3600 * 1000L, // 10 days ago (completed)
                    isCompleted = true,
                    logDate = "2026-06-01"
                )
            )

            // Seed weight history
            val dayMs = 24 * 3600 * 1000L
            repository.insertWeightRecord(WeightRecord(timestamp = now - 90 * dayMs, weight = 4.2))
            repository.insertWeightRecord(WeightRecord(timestamp = now - 60 * dayMs, weight = 4.8))
            repository.insertWeightRecord(WeightRecord(timestamp = now - 30 * dayMs, weight = 5.2))
            repository.insertWeightRecord(WeightRecord(timestamp = now, weight = 5.5))

            // Seed ledger records
            repository.insertLedgerRecord(
                LedgerRecord(
                    category = "食品",
                    amount = 189.0,
                    note = "纽翠斯天然猫粮 2.5kg",
                    timestamp = now - 10 * dayMs
                )
            )
            repository.insertLedgerRecord(
                LedgerRecord(
                    category = "玩具",
                    amount = 35.0,
                    note = "剑麻小老鼠 + 旋转小球",
                    timestamp = now - 5 * dayMs
                )
            )
            repository.insertLedgerRecord(
                LedgerRecord(
                    category = "医疗",
                    amount = 299.0,
                    note = "宠物体检和耳朵清洁",
                    timestamp = now - 12 * dayMs
                )
            )
            repository.insertLedgerRecord(
                LedgerRecord(
                    category = "日用品",
                    amount = 45.0,
                    note = "膨润土猫砂 5L",
                    timestamp = now - 2 * dayMs
                )
            )
        }
    }

    // Profile updates
    fun updateProfile(
        name: String,
        breed: String,
        animalType: String,
        birthday: String,
        targetWeight: Double,
        dailyFoodGoal: Double,
        avatarEmoji: String
    ) {
        viewModelScope.launch {
            repository.insertOrUpdateProfile(
                PetProfile(
                    id = 1,
                    name = name,
                    breed = breed,
                    animalType = animalType,
                    birthday = birthday,
                    targetWeight = targetWeight,
                    dailyFoodGoal = dailyFoodGoal,
                    avatarEmoji = avatarEmoji
                )
            )
        }
    }

    // Log updates
    fun addFeedingLog(note: String, grams: Double) {
        viewModelScope.launch {
            repository.insertDailyLog(
                DailyLog(
                    type = "FEEDING",
                    note = note,
                    valueDouble = grams,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun addMoodLog(note: String, moodLabel: String) {
        viewModelScope.launch {
            repository.insertDailyLog(
                DailyLog(
                    type = "MOOD",
                    note = note,
                    valueString = moodLabel,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun addPlaytimeLog(note: String, minutes: Double) {
        viewModelScope.launch {
            repository.insertDailyLog(
                DailyLog(
                    type = "PLAYTIME",
                    note = note,
                    valueDouble = minutes,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun addGeneralLog(note: String) {
        viewModelScope.launch {
            repository.insertDailyLog(
                DailyLog(
                    type = "OTHER",
                    note = note,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteDailyLog(log: DailyLog) {
        viewModelScope.launch {
            repository.deleteDailyLog(log)
        }
    }

    // Reminders
    fun addReminder(type: String, title: String, dueDate: Long) {
        viewModelScope.launch {
            repository.insertReminder(
                HealthReminder(
                    reminderType = type,
                    title = title,
                    dueDate = dueDate,
                    isCompleted = false
                )
            )
        }
    }

    fun completeReminder(id: Int) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val dateStr = dateFormat.format(Date())
            repository.updateReminderStatus(id, true, dateStr)
        }
    }

    fun deleteReminder(id: Int) {
        viewModelScope.launch {
            repository.deleteReminderById(id)
        }
    }

    // Weight Records
    fun addWeightRecord(weight: Double) {
        viewModelScope.launch {
            repository.insertWeightRecord(
                WeightRecord(
                    timestamp = System.currentTimeMillis(),
                    weight = weight
                )
            )
        }
    }

    fun deleteWeightRecord(record: WeightRecord) {
        viewModelScope.launch {
            repository.deleteWeightRecord(record)
        }
    }

    // Ledger Records
    fun addLedgerRecord(category: String, amount: Double, note: String) {
        viewModelScope.launch {
            repository.insertLedgerRecord(
                LedgerRecord(
                    category = category,
                    amount = amount,
                    note = note,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteLedgerRecord(record: LedgerRecord) {
        viewModelScope.launch {
            repository.deleteLedgerRecord(record)
        }
    }
}

class PetViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PetViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
