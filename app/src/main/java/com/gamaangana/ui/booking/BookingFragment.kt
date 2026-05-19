package com.gamaangana.ui.booking

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.gamaangana.databinding.FragmentBookingBinding
import com.gamaangana.viewmodels.BookingViewModel
import java.text.SimpleDateFormat
import java.util.*

class BookingFragment : Fragment() {

    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookingViewModel by viewModels()
    private var selectedDateIso: String? = null
    private var selectedHallId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Receive hallId passed from HomeFragment
        selectedHallId = arguments?.getInt("hallId", -1) ?: -1

        binding.btnSelectDate.setOnClickListener { showDatePicker() }
        binding.btnSubmitBooking.setOnClickListener { submitBooking() }

        observeViewModel()
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                cal.set(year, month, day)
                val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
                isoFormat.timeZone = TimeZone.getTimeZone("UTC")
                selectedDateIso = isoFormat.format(cal.time)

                val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.tvSelectedDate.text = displayFormat.format(cal.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun submitBooking() {
        val purpose = binding.etPurpose.text.toString().trim()

        if (selectedHallId == -1) {
            Toast.makeText(requireContext(), "Please select a hall first", Toast.LENGTH_SHORT).show()
            return
        }
        if (purpose.isEmpty()) {
            binding.etPurpose.error = "Purpose is required"
            return
        }
        if (selectedDateIso == null) {
            Toast.makeText(requireContext(), "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.createBooking(selectedHallId, purpose, selectedDateIso!!)
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnSubmitBooking.isEnabled = !loading
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.bookingCreated.observe(viewLifecycleOwner) { created ->
            if (created == true) {
                Toast.makeText(requireContext(), "Booking submitted!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
