package com.gamaangana.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.gamaangana.R
import com.gamaangana.databinding.FragmentMyBookingsBinding
import com.gamaangana.repository.BookingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyBookingsFragment : Fragment() {

    private var _binding: FragmentMyBookingsBinding? = null
    private val binding get() = _binding!!

    private val bookingRepository = BookingRepository()
    private lateinit var adapter: UserBookingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            if (!findNavController().navigateUp()) {
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }

        adapter = UserBookingAdapter()
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter

        binding.swipeRefresh.setOnRefreshListener { loadBookings(showProgress = false) }

        loadBookings()
    }

    private fun loadBookings(showProgress: Boolean = true) {
        val b = _binding ?: return
        if (showProgress) {
            b.progress.isVisible = true
            b.tvEmpty.isVisible = false
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                bookingRepository.getBookings()
            }
            val bindingNow = _binding ?: return@launch
            bindingNow.swipeRefresh.isRefreshing = false
            bindingNow.progress.isVisible = false

            result.onSuccess { bookings ->
                adapter.submitList(bookings)
                bindingNow.tvEmpty.isVisible = bookings.isEmpty()
                bindingNow.rvBookings.isVisible = bookings.isNotEmpty()
                if (bookings.isEmpty()) {
                    bindingNow.tvEmpty.setText(R.string.no_bookings_yet)
                }
            }.onFailure { e ->
                bindingNow.tvEmpty.isVisible = true
                bindingNow.tvEmpty.text = e.message ?: getString(R.string.no_bookings_yet)
                Toast.makeText(
                    requireContext(),
                    e.message ?: "Could not load bookings",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
