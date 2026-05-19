package com.gamaangana.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamaangana.models.Hall
import com.gamaangana.repository.HallRepository
import kotlinx.coroutines.launch

// HomeViewModel manages data for HomeFragment.
// It owns LiveData so the fragment survives configuration changes.

class HomeViewModel : ViewModel() {

    private val hallRepository = HallRepository()

    private val _halls = MutableLiveData<List<Hall>>()
    val halls: LiveData<List<Hall>> = _halls

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadHalls()
    }

    fun loadHalls() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = hallRepository.getAllHalls()

            result.onSuccess { halls ->
                _halls.value = halls
            }.onFailure { exception ->
                _error.value = exception.message
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
