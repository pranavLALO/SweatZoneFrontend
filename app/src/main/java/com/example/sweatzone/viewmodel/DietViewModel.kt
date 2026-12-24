package com.example.sweatzone.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sweatzone.data.local.LocalCacheManager
import com.example.sweatzone.data.repository.DietRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DietViewModel : ViewModel() {

    private val repository = DietRepository()

    private val _dietState = MutableStateFlow<DietState>(DietState.Idle)
    val dietState: StateFlow<DietState> = _dietState

    private val _waterGlasses = MutableStateFlow(0)
    val waterGlasses: StateFlow<Int> = _waterGlasses

    fun generateDietPlan(userId: Int, goal: String) {
        viewModelScope.launch {
            _dietState.value = DietState.Loading
            try {
                val response = repository.generateDietPlan(userId, goal)
                if (response.isSuccessful && response.body()?.status == true) {
                    _dietState.value = DietState.Success
                } else {
                    _dietState.value = DietState.Error("Failed to generate plan")
                }
            } catch (e: Exception) {
                _dietState.value = DietState.Error(e.message ?: "Network error")
            }
        }
    }

    fun getTodayDietPlan(userId: Int) {
        viewModelScope.launch {
            val cached = LocalCacheManager.getTodayDiet(userId)
            if (cached != null) {
                _dietState.value = DietState.TodayPlan(cached)
            } else {
                _dietState.value = DietState.Loading
            }
            try {
                val response = repository.getTodayDietPlan(userId)
                if (response.isSuccessful && response.body()?.status == true) {
                    val body = response.body()!!
                    LocalCacheManager.saveTodayDiet(userId, body)
                    _dietState.value = DietState.TodayPlan(body)
                } else if (_dietState.value !is DietState.TodayPlan) {
                    _dietState.value = DietState.Error("No diet found")
                }
            } catch (e: Exception) {
                if (_dietState.value !is DietState.TodayPlan) {
                    _dietState.value = DietState.Error(e.message ?: "Network error")
                }
            }
        }
    }

    fun getWater(userId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.getWater(userId)
                if (response.isSuccessful && response.body()?.status == true) {
                    _waterGlasses.value = response.body()?.glasses ?: 0
                }
            } catch (e: Exception) {
                // handle error silently for water
            }
        }
    }

    fun logWater(userId: Int, action: String) {
        viewModelScope.launch {
            try {
                val response = repository.logWater(userId, action)
                if (response.isSuccessful && response.body()?.status == true) {
                    _waterGlasses.value = response.body()?.glasses ?: 0
                }
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun resetState() {
        _dietState.value = DietState.Idle
    }
}
