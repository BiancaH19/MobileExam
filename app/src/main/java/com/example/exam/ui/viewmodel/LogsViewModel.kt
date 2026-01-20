package com.example.exam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exam.data.Repository
import com.example.exam.data.dto.CalorieLogAddRequest
import com.example.exam.data.dto.CalorieLogDetails
import com.example.exam.data.dto.CalorieLogSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LogsViewModel(private val repository: Repository) : ViewModel() {

    val logs: StateFlow<List<CalorieLogSummary>> = repository.logs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _currentLog = MutableStateFlow<CalorieLogDetails?>(null)
    val currentLog: StateFlow<CalorieLogDetails?> = _currentLog.asStateFlow()

    init {
        fetchLogs()
    }

    fun fetchLogs() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.fetchLogs()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchLogDetails(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _currentLog.value = null

            val result = repository.getLog(id)
            result.onSuccess { _currentLog.value = it }
                .onFailure { _error.value = it.message }

            _isLoading.value = false
        }
    }

    fun addLog(
        date: String,
        amount: String,
        type: String,
        category: String,
        description: String,
        onSuccess: () -> Unit
    ) {
        val amountDouble = amount.toDoubleOrNull()
        if (date.isBlank() || amountDouble == null || type.isBlank() || category.isBlank() || description.isBlank()) {
            _error.value = "Invalid input."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val req = CalorieLogAddRequest(
                date = date,
                amount = amountDouble,
                type = type,
                category = category,
                description = description
            )

            val result = repository.addLog(req)
            result.onSuccess { onSuccess() }
                .onFailure { _error.value = it.message }

            _isLoading.value = false
        }
    }

    fun deleteLog(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = repository.deleteLog(id)
            result.onSuccess { onSuccess() }
                .onFailure { _error.value = it.message }

            _isLoading.value = false
        }
    }

    fun clearError() { _error.value = null }
}
