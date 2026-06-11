package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pet_profile")
data class PetProfile(
    @PrimaryKey val id: Int = 1, // We only have one primary pet for simplicity in this version, customisable!
    val name: String = "小麻薯",
    val animalType: String = "猫咪",
    val breed: String = "布偶猫",
    val birthday: String = "2025-06-11",
    val targetWeight: Double = 6.0,
    val dailyFoodGoal: Double = 180.0,
    val avatarEmoji: String = "🐱"
)

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String, // "FEEDING", "MOOD", "PLAYTIME", "OTHER"
    val note: String,
    val valueDouble: Double = 0.0, // food grams etc
    val valueString: String = ""  // mood label etc
)

@Entity(tableName = "health_reminders")
data class HealthReminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val reminderType: String, // "VACCINE" (疫苗), "DEWORM_IN" (体内驱虫), "DEWORM_OUT" (体外驱虫)
    val title: String,
    val dueDate: Long, // timestamp when it is due
    val isCompleted: Boolean = false,
    val logDate: String = "" // date when completed
)

@Entity(tableName = "weight_records")
data class WeightRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val weight: Double
)

@Entity(tableName = "ledger_records")
data class LedgerRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String, // "食品", "玩具", "精选医疗", "生活用品", "其他"
    val amount: Double,
    val note: String
)
