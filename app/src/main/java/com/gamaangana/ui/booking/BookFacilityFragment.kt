package com.gamaangana.ui.booking

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.gamaangana.databinding.FragmentBookFacilityBinding
import com.gamaangana.models.CreateBookingRequest
import com.gamaangana.models.Hall
import com.gamaangana.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class BookFacilityFragment : Fragment() {

    private var _binding: FragmentBookFacilityBinding? = null
    private val binding get() = _binding!!
    private val prefillHallId: Int by lazy { arguments?.getInt("hallId", -1) ?: -1 }
    private val prefillSlot: String by lazy { arguments?.getString("slotLabel").orEmpty() }
    private val prefillDate: String by lazy { arguments?.getString("selectedDate").orEmpty() }

    private var halls: List<Hall> = emptyList()
    private var selectedDateIso = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookFacilityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val purposes = listOf(
            "Community Event",
            "Wedding / Celebration",
            "Meeting",
            "Health / Yoga",
            "Other"
        )
        binding.spinnerPurpose.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            purposes
        )

        val user = FirebaseAuth.getInstance().currentUser
        binding.etName.setText(
            user?.displayName ?: user?.email?.substringBefore("@") ?: ""
        )

        if (prefillDate.isNotEmpty()) {
            selectedDateIso = prefillDate
            binding.tvDate.text = prefillDate
        }
        if (prefillSlot.isNotEmpty()) {
            binding.tvSlotInfo.text = "Time: $prefillSlot"
            binding.tvSlotInfo.visibility = View.VISIBLE
        }

        binding.btnPickDate.setOnClickListener { pickDate() }
        binding.btnSubmit.setOnClickListener { submit() }
        binding.btnBack.setOnClickListener { requireActivity().onBackPressedDispatcher.onBackPressed() }

        loadHalls()
    }

    private fun loadHalls() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val res = RetrofitClient.api.getAllHalls()
                withContext(Dispatchers.Main) {
                    if (res.isSuccessful) {
                        halls = res.body()?.data ?: emptyList()
                        val names = halls.map { it.name }
                        binding.spinnerHall.adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_dropdown_item,
                            names
                        )
                        if (prefillHallId > 0) {
                            val idx = halls.indexOfFirst { it.id == prefillHallId }
                            if (idx >= 0) binding.spinnerHall.setSelection(idx)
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

    private fun pickDate() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                cal.set(y, m, d)
                selectedDateIso = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                binding.tvDate.text = selectedDateIso
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun submit() {
        if (halls.isEmpty()) {
            Toast.makeText(requireContext(), "No halls available", Toast.LENGTH_SHORT).show()
            return
        }
        val hall = halls[binding.spinnerHall.selectedItemPosition]
        val name = binding.etName.text.toString().trim()
        val purposeCategory = binding.spinnerPurpose.selectedItem.toString()
        val details = binding.etDetails.text.toString().trim()

        if (name.isEmpty() || selectedDateIso.isEmpty()) {
            Toast.makeText(requireContext(), "Fill name and date", Toast.LENGTH_SHORT).show()
            return
        }

        val slotPart = if (prefillSlot.isNotEmpty()) "[$prefillSlot] " else ""
        val purpose = "$slotPart$purposeCategory${if (details.isNotEmpty()) " — $details" else ""} (by $name)"

        val bookingDate = "${selectedDateIso}T00:00:00.000Z"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val token = FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.await()?.token
                    ?: throw IllegalStateException("Could not get auth token")
                val authHeader = "Bearer $token"
                val res = RetrofitClient.api.createBooking(
                    authHeader,
                    CreateBookingRequest(hall.id, purpose, bookingDate)
                )
                withContext(Dispatchers.Main) {
                    if (res.isSuccessful) {
                        Toast.makeText(
                            requireContext(),
                            "Booking request submitted!",
                            Toast.LENGTH_LONG
                        ).show()
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                    } else {
                        val msg = when (res.code()) {
                            409 -> "Hall already booked for this date"
                            else -> "Booking failed (${res.code()})"
                        }
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
