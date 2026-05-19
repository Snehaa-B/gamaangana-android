package com.gamaangana.ui.hall

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.gamaangana.R
import com.gamaangana.databinding.FragmentHallDetailBinding
import com.gamaangana.models.Booking
import com.gamaangana.models.TimeSlot
import com.gamaangana.util.BookingDisplayUtil
import com.gamaangana.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HallDetailFragment : Fragment() {

    private var _binding: FragmentHallDetailBinding? = null
    private val binding get() = _binding!!
    private val hallId: Int by lazy { arguments?.getInt("hallId") ?: -1 }

    private var selectedDate: String = ""
    private var selectedSlot: TimeSlot? = null
    private lateinit var slotAdapter: TimeSlotAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHallDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        slotAdapter = TimeSlotAdapter { slot ->
            if (slot.status == "FREE") {
                selectedSlot = slot
                slotAdapter.selectedLabel = slot.label
            } else {
                Toast.makeText(requireContext(), "Slot already booked", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvSlots.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSlots.adapter = slotAdapter

        binding.btnPickDate.setOnClickListener { showDatePicker() }
        binding.btnRequestBooking.setOnClickListener { goToBook() }

        val cal = Calendar.getInstance()
        selectedDate = isoDate(cal)
        binding.tvSelectedDate.text = displayDate(cal)
        loadHall()
        loadAvailability()
    }

    private fun loadHall() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val res = RetrofitClient.api.getHallById(hallId)
                withContext(Dispatchers.Main) {
                    if (res.isSuccessful) {
                        res.body()?.data?.let { hall ->
                            binding.tvHallTitle.text = hall.name
                            binding.tvLocation.text = hall.location
                            binding.tvCapacity.text = "Capacity: ${hall.capacity}"
                            // Events for selected date come from availability API
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadAvailability() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val res = RetrofitClient.api.getHallAvailability(hallId, selectedDate)
                withContext(Dispatchers.Main) {
                    if (res.isSuccessful) {
                        val data = res.body()?.data
                        slotAdapter.submitList(data?.slots ?: emptyList())
                        showBookingsForDay(data?.bookings ?: emptyList())
                    }
                }
            } catch (_: Exception) { }
        }
    }

    private fun showBookingsForDay(bookings: List<Booking>) {
        val active = bookings.filter { it.status == "PENDING" || it.status == "APPROVED" }
        if (active.isEmpty()) {
            binding.tvEvents.text = "No bookings on this date"
            return
        }
        binding.tvEvents.text = active.joinToString("\n") { b ->
            val slot = BookingDisplayUtil.parseTimeSlot(b.purpose)
            val who = BookingDisplayUtil.displayUserName(b)
            val purpose = BookingDisplayUtil.parsePurposeWithoutSlot(b.purpose)
            "[$slot] $purpose (by $who) • ${b.status}"
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                cal.set(y, m, d)
                selectedDate = isoDate(cal)
                binding.tvSelectedDate.text = displayDate(cal)
                selectedSlot = null
                slotAdapter.selectedLabel = null
                loadAvailability()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun goToBook() {
        if (selectedSlot == null) {
            Toast.makeText(requireContext(), "Select a free time slot", Toast.LENGTH_SHORT).show()
            return
        }
        findNavController().navigate(
            R.id.action_hall_detail_to_book,
            bundleOf(
                "hallId" to hallId,
                "slotLabel" to selectedSlot!!.label,
                "selectedDate" to selectedDate
            )
        )
    }

    private fun isoDate(cal: Calendar) =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)

    private fun displayDate(cal: Calendar) =
        SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(cal.time)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
