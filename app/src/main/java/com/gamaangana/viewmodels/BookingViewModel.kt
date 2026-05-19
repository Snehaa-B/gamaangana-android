package com.gamaangana.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamaangana.models.Booking
import com.gamaangana.repository.BookingRepository
import kotlinx.coroutines.launch

class BookingViewModel : ViewModel() {

    private val bookingRepository = BookingRepository()

    private val _bookings = MutableLiveData<List<Booking>>()
    val bookings: LiveData<List<Booking>> = _bookings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Single-event for success navigation
    private val _bookingCreated = MutableLiveData<Boolean>()
    val bookingCreated: LiveData<Boolean> = _bookingCreated

    init {
        loadBookings()
    }

    fun loadBookings() {
        viewModelScope.launch {
            _isLoading.value = true
            bookingRepository.getBookings()
                .onSuccess { _bookings.value = it }
                .onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }

    fun createBooking(hallId: Int, purpose: String, bookingDate: String) {
        viewModelScope.launch {
            _isLoading.value = true
            bookingRepository.createBooking(hallId, purpose, bookingDate)
                .onSuccess {
                    _bookingCreated.value = true
                    loadBookings()         // Refresh list after creation
                }
                .onFailure { _error.value = it.message }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
