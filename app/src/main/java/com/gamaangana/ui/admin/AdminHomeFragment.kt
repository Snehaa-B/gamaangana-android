package com.gamaangana.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.gamaangana.databinding.FragmentAdminHomeBinding
import com.gamaangana.models.UpdateStatusRequest
import com.gamaangana.network.RetrofitClient
import com.gamaangana.util.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminHomeFragment : Fragment() {

    private var _binding: FragmentAdminHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: AdminBookingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AdminBookingAdapter(
            emptyList(),
            onApproveClick = { booking -> updateBookingStatus(booking.id, "APPROVED") },
            onRejectClick = { booking -> updateBookingStatus(booking.id, "REJECTED") }
        )

        binding.rvAdminBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAdminBookings.adapter = adapter

        binding.btnRaiseFund.setOnClickListener {
            Toast.makeText(requireContext(), "Raise fund feature coming soon!", Toast.LENGTH_SHORT).show()
        }

        loadPendingBookings()
    }

    private fun loadPendingBookings() {
        val token = SessionManager.getAdminToken(requireContext()) ?: return
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.getBookings("Bearer $token", "PENDING")
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.data != null) {
                        val bookings = response.body()!!.data!!
                        binding.tvTotalPending.text = bookings.size.toString()
                        adapter.submitList(bookings)
                    } else {
                        Toast.makeText(requireContext(), "Failed to load bookings", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateBookingStatus(id: Int, status: String) {
        val token = SessionManager.getAdminToken(requireContext()) ?: return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.updateBookingStatus(
                    "Bearer $token", 
                    id, 
                    UpdateStatusRequest(status)
                )
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Booking $status", Toast.LENGTH_SHORT).show()
                        loadPendingBookings() // refresh list
                    } else {
                        Toast.makeText(requireContext(), "Failed to update status", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
