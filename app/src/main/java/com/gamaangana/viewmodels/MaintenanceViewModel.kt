package com.gamaangana.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamaangana.models.MaintenanceItem
import com.gamaangana.models.MaintenanceStats
import com.gamaangana.repository.MaintenanceRepository
import kotlinx.coroutines.launch

class MaintenanceViewModel : ViewModel() {

    private val repository = MaintenanceRepository()

    private val _items = MutableLiveData<List<MaintenanceItem>>()
    val items: LiveData<List<MaintenanceItem>> = _items

    private val _stats = MutableLiveData<MaintenanceStats?>()
    val stats: LiveData<MaintenanceStats?> = _stats

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadItems()
    }

    fun loadItems() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getItems()
                .onSuccess { response ->
                    _items.value = response.data
                    _stats.value = response.stats
                }
                .onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }

    fun addFunds(itemId: Int, amount: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.addFunds(itemId, amount)
                .onSuccess { loadItems() }    // Reload to get updated stats
                .onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
