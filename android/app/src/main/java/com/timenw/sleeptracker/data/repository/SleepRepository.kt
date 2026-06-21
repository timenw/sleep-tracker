package com.timenw.sleeptracker.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.timenw.sleeptracker.data.model.*
import java.time.LocalDate

class SleepRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("sleep_tracker", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getSleepRecords(date: LocalDate = LocalDate.now()): List<SleepRecord> {
        val key = "sleeps_${date}"
        val json = prefs.getString(key, "[]") ?: "[]"
        val type = object : TypeToken<List<SleepRecord>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun addSleepRecord(record: SleepRecord) {
        val records = getSleepRecords(LocalDate.parse(record.date)).toMutableList()
        records.add(record)
        saveSleepRecords(records, LocalDate.parse(record.date))
    }

    fun removeSleepRecord(id: Long, date: LocalDate = LocalDate.now()) {
        val records = getSleepRecords(date).toMutableList()
        records.removeAll { it.id == id }
        saveSleepRecords(records, date)
    }

    private fun saveSleepRecords(records: List<SleepRecord>, date: LocalDate) {
        val key = "sleeps_${date}"
        prefs.edit().putString(key, gson.toJson(records)).apply()
    }

    fun getDailySummary(date: LocalDate = LocalDate.now()): DailySleepSummary {
        val records = getSleepRecords(date)
        if (records.isEmpty()) return DailySleepSummary(date = date.toString())

        val totalSleep = records.sumOf { it.sleepDurationMinutes() }
        val totalNap = records.sumOf { it.napMinutes }
        val avgQuality = records.map { it.sleepQuality }.average().toFloat()
        val avgEff = records.map { it.sleepEfficiency() }.average().toFloat()
        val avgDeep = records.map { it.deepSleepPercent }.average().toInt()
        val avgRem = records.map { it.remSleepPercent }.average().toInt()
        val totalAwake = records.sumOf { it.awakenings }

        return DailySleepSummary(
            date = date.toString(),
            totalSleepMinutes = totalSleep,
            totalNapMinutes = totalNap,
            avgQuality = avgQuality,
            avgEfficiency = avgEff,
            avgDeepSleep = avgDeep,
            avgRemSleep = avgRem,
            totalAwakenings = totalAwake,
            records = records
        )
    }

    fun getWeeklyData(): List<DailySleepSummary> {
        val today = LocalDate.now()
        return (0..6).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            getDailySummary(date)
        }.reversed()
    }

    fun getMonthlyData(): List<DailySleepSummary> {
        val today = LocalDate.now()
        return (0..29).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            getDailySummary(date)
        }.reversed()
    }

    fun getSleepFrequency(days: Int = 30): Map<String, Int> {
        val today = LocalDate.now()
        val freq = mutableMapOf<String, Int>()
        for (i in 0 until days) {
            val date = today.minusDays(i.toLong())
            val records = getSleepRecords(date)
            records.forEach { record ->
                val mood = record.mood.name
                freq[mood] = (freq[mood] ?: 0) + 1
            }
        }
        return freq
    }

    data class MoodTotal(
        val mood: String,
        val count: Int,
        val avgSleepHours: Float,
        val firstDate: String,
        val lastDate: String
    )

    fun getMoodAnalysis(): List<MoodTotal> {
        val today = LocalDate.now()
        val earliestDate = today.minusDays(365)
        val moodMap = mutableMapOf<String, MutableList<SleepRecord>>()

        var date = earliestDate
        while (!date.isAfter(today)) {
            val records = getSleepRecords(date)
            records.forEach { record ->
                moodMap.getOrPut(record.mood.name) { mutableListOf() }.add(record)
            }
            date = date.plusDays(1)
        }

        return moodMap.map { (moodName, records) ->
            val avgSleep = records.map { it.totalSleepHours() }.average().toFloat()
            val dates = records.map { it.date }.sorted()
            MoodTotal(
                mood = moodName,
                count = records.size,
                avgSleepHours = avgSleep,
                firstDate = dates.firstOrNull() ?: today.toString(),
                lastDate = dates.lastOrNull() ?: today.toString()
            )
        }.sortedByDescending { it.count }
    }

    fun getSettings(): UserSettings {
        val json = prefs.getString("settings", null)
        return if (json != null) gson.fromJson(json, UserSettings::class.java) else UserSettings()
    }

    fun saveSettings(settings: UserSettings) {
        prefs.edit().putString("settings", gson.toJson(settings)).apply()
    }
}
