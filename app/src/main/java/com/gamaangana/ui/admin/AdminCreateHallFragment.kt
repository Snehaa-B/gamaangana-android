package com.gamaangana.ui.admin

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
import com.gamaangana.databinding.FragmentAdminCreateHallBinding
import com.gamaangana.models.CreateHallRequest
import com.gamaangana.models.Hall
import com.gamaangana.network.RetrofitClient
import com.gamaangana.util.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminCreateHallFragment : Fragment() {

    private var _binding: FragmentAdminCreateHallBinding? = null
    private val binding get() = _binding!!

    private lateinit var hallAdapter: AdminHallAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminCreateHallBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        hallAdapter = AdminHallAdapter { hall -> openHallBookings(hall) }
        binding.rvHalls.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHalls.adapter = hallAdapter

        binding.btnCreateHall.setOnClickListener { createHall() }
        loadHalls()
    }

    override fun onResume() {
        super.onResume()
        loadHalls()
    }

    private fun loadHalls() {
        binding.progressHalls.visibility = View.VISIBLE
        binding.tvEmptyHalls.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.getAllHalls()
                withContext(Dispatchers.Main) {
                    binding.progressHalls.visibility = View.GONE
                    if (response.isSuccessful && response.body()?.success == true) {
                        val halls = response.body()?.data ?: emptyList()
                        hallAdapter.submitList(halls)
                        binding.tvEmptyHalls.visibility =
                            if (halls.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Could not load halls",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressHalls.visibility = View.GONE
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun createHall() {
        val name = binding.etHallName.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val capacityStr = binding.etCapacity.text.toString().trim()

        if (name.isEmpty() || location.isEmpty() || capacityStr.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val capacity = capacityStr.toIntOrNull()
        if (capacity == null || capacity <= 0) {
            Toast.makeText(requireContext(), "Invalid capacity", Toast.LENGTH_SHORT).show()
            return
        }

        val token = SessionManager.getAdminToken(requireContext()) ?: return

        binding.btnCreateHall.isEnabled = false
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.createHall(
                    "Bearer $token",
                    CreateHallRequest(name, location, capacity)
                )

                withContext(Dispatchers.Main) {
                    binding.btnCreateHall.isEnabled = true
                    if (response.isSuccessful) {
                        Toast.makeText(
                            requireContext(),
                            "Hall created successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                        binding.etHallName.text?.clear()
                        binding.etLocation.text?.clear()
                        binding.etCapacity.text?.clear()
                        loadHalls()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Failed to create hall",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.btnCreateHall.isEnabled = true
                    Toast.makeText(requireContext(), e.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun openHallBookings(hall: Hall) {
        findNavController().navigate(
            R.id.action_admin_create_hall_to_hall_bookings,
            bundleOf(
                "hallId" to hall.id,
                "hallName" to hall.name,
                "hallLocation" to hall.location
            )
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
