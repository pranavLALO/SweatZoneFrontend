package com.example.sweatzone.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sweatzone.data.api.RetrofitClient
import com.example.sweatzone.data.dto.BodyProfileResponse
import com.example.sweatzone.data.dto.CustomRoutine
import com.example.sweatzone.data.dto.WorkoutHistoryItem
import com.example.sweatzone.data.dto.WorkoutStat
import com.example.sweatzone.data.local.LocalCacheManager
import com.example.sweatzone.data.local.TokenManager
import com.google.gson.Gson
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val _state = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val state: StateFlow<ProfileState> = _state

    private val _workoutHistory = MutableStateFlow<List<WorkoutHistoryItem>>(emptyList())
    val workoutHistory: StateFlow<List<WorkoutHistoryItem>> = _workoutHistory

    private val _customRoutines = MutableStateFlow<List<CustomRoutine>>(emptyList())
    val customRoutines: StateFlow<List<CustomRoutine>> = _customRoutines

    fun loadProfile(userId: Int) {
        viewModelScope.launch {
            // Offline-first: emit cached profile immediately while refreshing from network
            val cachedProfile = LocalCacheManager.getBodyProfile(userId)
            val (cachedStats, cachedTotal) = LocalCacheManager.getWeeklyStats(userId)
            val cachedHistory = LocalCacheManager.getWorkoutHistory(userId)
            val cachedRoutines = LocalCacheManager.getCustomRoutines(userId)
            if (cachedHistory.isNotEmpty()) _workoutHistory.value = cachedHistory
            if (cachedRoutines.isNotEmpty()) _customRoutines.value = cachedRoutines

            if (cachedProfile != null) {
                _state.value = ProfileState.Success(
                    profile = cachedProfile,
                    weeklyStats = cachedStats,
                    graphStats = cachedStats,
                    totalWorkouts = maxOf(cachedTotal, cachedHistory.size)
                )
            } else {
                _state.value = ProfileState.Loading
            }

            try {
                coroutineScope {
                    val profileDeferred = async { RetrofitClient.api.getBodyProfile(userId) }
                    val statsDeferred = async { runCatching { RetrofitClient.api.getWorkoutStats("week") }.getOrNull() }
                    val historyDeferred = async { runCatching { RetrofitClient.api.getWorkoutHistory() }.getOrNull() }
                    val routinesDeferred = async { runCatching { RetrofitClient.api.getCustomRoutines() }.getOrNull() }

                    val profileResponse = profileDeferred.await()
                    val statsResponse = statsDeferred.await()
                    val historyResponse = historyDeferred.await()
                    val routineResponse = routinesDeferred.await()

                    if (profileResponse.isSuccessful && profileResponse.body()?.status == true) {
                        val profile = profileResponse.body()!!.body_profile

                        var stats = emptyList<WorkoutStat>()
                        var total = 0
                        if (statsResponse != null && statsResponse.isSuccessful && statsResponse.body()?.status == true) {
                            stats = statsResponse.body()!!.data
                            total = statsResponse.body()!!.total_completed
                        }

                        if (historyResponse != null && historyResponse.isSuccessful && historyResponse.body()?.status == true) {
                            val list = historyResponse.body()?.data ?: emptyList()
                            _workoutHistory.value = list
                            LocalCacheManager.saveWorkoutHistory(userId, list)
                        }
                        if (routineResponse != null && routineResponse.isSuccessful && routineResponse.body()?.status == true) {
                            val list = routineResponse.body()?.data ?: emptyList()
                            _customRoutines.value = list
                            LocalCacheManager.saveCustomRoutines(userId, list)
                        }

                        if (profile != null) {
                            TokenManager.saveUserLevel(profile.activity_level)
                            TokenManager.saveUserGender(profile.gender)
                            TokenManager.saveUserGoal(profile.goal)
                            LocalCacheManager.saveBodyProfile(userId, profile)
                            LocalCacheManager.saveWeeklyStats(userId, stats, total)

                            _state.value = ProfileState.Success(
                                profile = profile,
                                weeklyStats = stats,
                                graphStats = stats,
                                totalWorkouts = maxOf(total, _workoutHistory.value.size)
                            )
                        } else if (_state.value !is ProfileState.Success) {
                            _state.value = ProfileState.Error("Profile empty")
                        }
                    } else if (_state.value !is ProfileState.Success) {
                        val errorBody = profileResponse.errorBody()?.string()
                        val message = if (!errorBody.isNullOrEmpty()) {
                            try {
                                Gson().fromJson(errorBody, BodyProfileResponse::class.java).message
                                    ?: "Failed to load profile"
                            } catch (_: Exception) {
                                "Failed to load profile"
                            }
                        } else {
                            profileResponse.body()?.message ?: "Failed to load profile"
                        }
                        _state.value = ProfileState.Error(message)
                    }
                }
            } catch (e: Exception) {
                if (_state.value !is ProfileState.Success) {
                    val errorMsg = if (e is IllegalStateException && e.message?.contains("Expected BEGIN_OBJECT") == true) {
                        "Invalid Server Response. Check your API URL."
                    } else {
                        e.message ?: "Network error"
                    }
                    _state.value = ProfileState.Error(errorMsg)
                }
            }
        }
    }

    fun updateStatsPeriod(period: String) {
        viewModelScope.launch {
            val currentState = _state.value
            if (currentState is ProfileState.Success) {
                try {
                    val statsResponse = RetrofitClient.api.getWorkoutStats(period)
                    val newStats = if (statsResponse.isSuccessful && statsResponse.body()?.status == true) {
                        val data = statsResponse.body()!!.data
                        if (data.isNotEmpty()) data else buildRealFallbackStats(period)
                    } else {
                        buildRealFallbackStats(period)
                    }
                    _state.value = currentState.copy(graphStats = newStats)
                } catch (_: Exception) {
                    _state.value = currentState.copy(graphStats = buildRealFallbackStats(period))
                }
            }
        }
    }

    private fun buildRealFallbackStats(period: String): List<WorkoutStat> {
        val history = _workoutHistory.value
        return when (period) {
            "year" -> {
                val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                months.mapIndexed { idx, label ->
                    val monthNum = (idx + 1).toString().padStart(2, '0')
                    val count = history.count { it.completed_at.contains("-$monthNum-") }
                    WorkoutStat(day = label, count = count)
                }
            }
            "month" -> {
                (1..4).map { wk ->
                    val count = history.count {
                        val day = it.completed_at.substringBefore(" ").substringAfterLast("-").take(2).toIntOrNull() ?: 0
                        day in ((wk - 1) * 7 + 1)..(wk * 7 + if (wk == 4) 3 else 0)
                    }
                    WorkoutStat(day = "Wk $wk", count = count)
                }
            }
            else -> emptyList()
        }
    }
}
