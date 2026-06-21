package com.timenw.sleeptracker.data.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Duration

/**
 * 睡眠记录
 */
data class SleepRecord(
    val id: Long = System.currentTimeMillis(),
    val bedTime: String = "",           // 上床时间 HH:mm
    val sleepTime: String = "",         // 入睡时间 HH:mm
    val wakeTime: String = "",          // 醒来时间 HH:mm
    val getUpTime: String = "",         // 起床时间 HH:mm
    val sleepQuality: Int = 3,          // 1-5 睡眠质量评分
    val deepSleepPercent: Int = 20,     // 深睡占比 %
    val remSleepPercent: Int = 20,      // REM占比 %
    val awakenings: Int = 0,            // 夜醒次数
    val napMinutes: Int = 0,            // 午睡分钟数
    val date: String = LocalDate.now().toString(),
    val note: String = "",
    val mood: SleepMood = SleepMood.NORMAL,
    val factors: List<SleepFactor> = emptyList()
) {
    // 计算睡眠时长（分钟）
    fun sleepDurationMinutes(): Int {
        return try {
            val sleep = LocalDateTime.of(LocalDate.parse(date), java.time.LocalTime.parse(sleepTime))
            val wake = if (wakeTime < sleepTime) {
                LocalDateTime.of(LocalDate.parse(date).plusDays(1), java.time.LocalTime.parse(wakeTime))
            } else {
                LocalDateTime.of(LocalDate.parse(date), java.time.LocalTime.parse(wakeTime))
            }
            Duration.between(sleep, wake).toMinutes().toInt()
        } catch (e: Exception) { 0 }
    }

    // 计算床上时长（分钟）
    fun bedDurationMinutes(): Int {
        return try {
            val bed = LocalDateTime.of(LocalDate.parse(date), java.time.LocalTime.parse(bedTime))
            val getUp = if (getUpTime < bedTime) {
                LocalDateTime.of(LocalDate.parse(date).plusDays(1), java.time.LocalTime.parse(getUpTime))
            } else {
                LocalDateTime.of(LocalDate.parse(date), java.time.LocalTime.parse(getUpTime))
            }
            Duration.between(bed, getUp).toMinutes().toInt()
        } catch (e: Exception) { 0 }
    }

    // 睡眠效率 = 睡眠时长 / 床上时长
    fun sleepEfficiency(): Float {
        val bed = bedDurationMinutes()
        return if (bed > 0) sleepDurationMinutes().toFloat() / bed.toFloat() * 100 else 0f
    }

    // 总睡眠时长（含午睡）
    fun totalSleepMinutes(): Int = sleepDurationMinutes() + napMinutes

    fun totalSleepHours(): Float = totalSleepMinutes() / 60f
}

/**
 * 睡眠心情
 */
enum class SleepMood(val displayName: String, val emoji: String) {
    GREAT("精神饱满", "😄"),
    GOOD("心情不错", "🙂"),
    NORMAL("一般", "😐"),
    TIRED("有些疲惫", "😴"),
    EXHAUSTED("精疲力竭", "😫")
}

/**
 * 影响睡眠的因素
 */
enum class SleepFactor(val displayName: String, val emoji: String) {
    CAFFEINE("咖啡因", "☕"),
    ALCOHOL("饮酒", "🍺"),
    EXERCISE("运动", "🏃"),
    STRESS("压力", "😰"),
    SCREEN("屏幕时间", "📱"),
    LATE_EAT("晚吃", "🍽️"),
    NOISE("噪音", "🔊"),
    TEMPERATURE("温度", "🌡️"),
    TRAVEL("旅行", "✈️"),
    NONE("无", "✅")
}

/**
 * 用户设置
 */
data class UserSettings(
    val targetSleepHours: Float = 8f,       // 目标睡眠时长
    val bedtimeReminderEnabled: Boolean = true,
    val bedtimeReminderHour: Int = 22,      // 就寝提醒时间
    val bedtimeReminderMinute: Int = 30,
    val wakeUpHour: Int = 7,                // 目标起床时间
    val wakeUpMinute: Int = 0,
    val weightKg: Float = 70f,
    val age: Int = 30
)

/**
 * 每日睡眠统计
 */
data class DailySleepSummary(
    val date: String = LocalDate.now().toString(),
    val totalSleepMinutes: Int = 0,
    val totalNapMinutes: Int = 0,
    val avgQuality: Float = 0f,
    val avgEfficiency: Float = 0f,
    val avgDeepSleep: Int = 0,
    val avgRemSleep: Int = 0,
    val totalAwakenings: Int = 0,
    val records: List<SleepRecord> = emptyList()
) {
    val totalSleepHours: Float get() = totalSleepMinutes / 60f
    val isTargetMet: Boolean get() = totalSleepMinutes >= 420  // 7小时
    val progressPercent: Float get() = (totalSleepMinutes / 480f * 100).coerceIn(0f, 150f)
}
