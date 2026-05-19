package com.gamaangana.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.gamaangana.R
import com.gamaangana.databinding.FragmentHomeBinding
import com.gamaangana.viewmodels.HomeViewModel
import com.google.firebase.auth.FirebaseAuth

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var hallAdapter: HallAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        setupRecyclerView()
        observeViewModel()

        binding.swipeRefresh.setOnRefreshListener { viewModel.loadHalls() }

        binding.fabAddBooking.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_book_facility)
        }
    }

    private fun setupGreeting() {
        val user = FirebaseAuth.getInstance().currentUser
        val displayName = user?.displayName?.ifBlank { null }
            ?: user?.email?.substringBefore("@")
            ?: "Community"
        binding.tvGreeting.text = "Hello, $displayName!"
    }

    private fun setupRecyclerView() {
        hallAdapter = HallAdapter { hall ->
            findNavController().navigate(
                R.id.action_home_to_hall_detail,
                bundleOf("hallId" to hall.id)
            )
        }
        binding.rvHalls.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = hallAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.halls.observe(viewLifecycleOwner) { halls ->
            hallAdapter.submitList(halls)
            binding.swipeRefresh.isRefreshing = false
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
