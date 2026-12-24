package com.example.sweatzone.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.sweatzone.data.dto.BodyProfileDto
import com.example.sweatzone.data.dto.CustomRoutine
import com.example.sweatzone.data.dto.TodayDietResponse
import com.example.sweatzone.data.dto.WorkoutHistoryItem
import com.example.sweatzone.data.dto.WorkoutStat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object LocalCacheManager {
    private const val PREF_NAME = "sweatzone_offline_cache"
    private lateinit var prefs: SharedPreferences
    private val gson = Gson()

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveBodyProfile(userId: Int, profile: BodyProfileDto) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString("profile_$userId", gson.toJson(profile)).apply()
    }

    fun getBodyProfile(userId: Int): BodyProfileDto? {
        if (!::prefs.isInitialized) return null
        val json = prefs.getString("profile_$userId", null) ?: return null
        return runCatching { gson.fromJson(json, BodyProfileDto::class.java) }.getOrNull()
    }

    fun saveWeeklyStats(userId: Int, stats: List<WorkoutStat>, total: Int) {
        if (!::prefs.isInitialized) return
        prefs.edit()
            .putString("stats_$userId", gson.toJson(stats))
            .putInt("total_$userId", total)
            .apply()
    }

    fun getWeeklyStats(userId: Int): Pair<List<WorkoutStat>, Int> {
        if (!::prefs.isInitialized) return emptyList<WorkoutStat>() to 0
        val json = prefs.getString("stats_$userId", null) ?: return emptyList<WorkoutStat>() to 0
        val total = prefs.getInt("total_$userId", 0)
        val type = object : TypeToken<List<WorkoutStat>>() {}.type
        val list = runCatching { gson.fromJson<List<WorkoutStat>>(json, type) }.getOrNull() ?: emptyList()
        return list to total
    }

    fun saveWorkoutHistory(userId: Int, history: List<WorkoutHistoryItem>) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString("history_$userId", gson.toJson(history)).apply()
    }

    fun getWorkoutHistory(userId: Int): List<WorkoutHistoryItem> {
        if (!::prefs.isInitialized) return emptyList()
        val json = prefs.getString("history_$userId", null) ?: return emptyList()
        val type = object : TypeToken<List<WorkoutHistoryItem>>() {}.type
        return runCatching { gson.fromJson<List<WorkoutHistoryItem>>(json, type) }.getOrNull() ?: emptyList()
    }

    fun saveCustomRoutines(userId: Int, routines: List<CustomRoutine>) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString("routines_$userId", gson.toJson(routines)).apply()
    }

    fun getCustomRoutines(userId: Int): List<CustomRoutine> {
        if (!::prefs.isInitialized) return emptyList()
        val json = prefs.getString("routines_$userId", null) ?: return emptyList()
        val type = object : TypeToken<List<CustomRoutine>>() {}.type
        return runCatching { gson.fromJson<List<CustomRoutine>>(json, type) }.getOrNull() ?: emptyList()
    }

    fun saveTodayDiet(userId: Int, plan: TodayDietResponse) {
        if (!::prefs.isInitialized) return
        prefs.edit().putString("diet_$userId", gson.toJson(plan)).apply()
    }

    fun getTodayDiet(userId: Int): TodayDietResponse? {
        if (!::prefs.isInitialized) return null
        val json = prefs.getString("diet_$userId", null) ?: return null
        return runCatching { gson.fromJson(json, TodayDietResponse::class.java) }.getOrNull()
    }

    fun clearAll() {
        if (!::prefs.isInitialized) return
        prefs.edit().clear().apply()
    }
}
