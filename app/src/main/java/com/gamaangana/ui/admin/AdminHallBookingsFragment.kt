package com.gamaangana.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.gamaangana.databinding.FragmentAdminHallBookingsBinding
import com.gamaangana.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AdminHallBookingsFragment : Fragment() {

    private var _binding: FragmentAdminHallBookingsBinding? = null
    private val binding get() = _binding!!

    private val hallId: Int by lazy { arguments?.getInt("hallId") ?: -1 }
    private val hallName: String by lazy { arguments?.getString("hallName").orEmpty() }
    private val hallLocation: String by lazy { arguments?.getString("hallLocation").orEmpty() }

    private lateinit var adapter: AdminHallBookingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminHallBookingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.title = hallName.ifEmpty { "Hall bookings" }
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
        binding.tvHallSubtitle.text = hallLocation

        adapter = AdminHallBookingAdapter()
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter

        loadBookings()
    }

    private fun loadBookings() {
        if (hallId < 0) return

        binding.progress.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.getHallById(hallId)
                withContext(Dispatchers.Main) {
                    binding.progress.visibility = View.GONE
                    if (response.isSuccessful && response.body()?.success == true) {
                        val hall = response.body()!!.data!!
                        val bookings = hall.booking ?: emptyList()
                        adapter.submitList(bookings)
                        binding.tvEmpty.visibility =
                            if (bookings.isEmpty()) View.VISIBLE else View.GONE
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Could not load bookings",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progress.visibility = View.GONE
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
