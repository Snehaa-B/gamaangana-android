package com.gamaangana.ui.maintenance

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gamaangana.databinding.FragmentMaintenanceBinding
import com.gamaangana.viewmodels.MaintenanceViewModel

class MaintenanceFragment : Fragment() {

    private var _binding: FragmentMaintenanceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MaintenanceViewModel by viewModels()
    private lateinit var adapter: MaintenanceAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMaintenanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()

        binding.swipeRefresh.setOnRefreshListener { viewModel.loadItems() }
    }

    private fun setupRecyclerView() {
        adapter = MaintenanceAdapter { item, amount ->
            viewModel.addFunds(item.id, amount)
        }
        binding.rvMaintenanceItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@MaintenanceFragment.adapter
        }
    }

    private fun observeViewModel() {
        viewModel.items.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.swipeRefresh.isRefreshing = false
        }

        viewModel.stats.observe(viewLifecycleOwner) { stats ->
            stats?.let {
                binding.tvTotalCollected.text = "\u20B9${it.totalCollected}"
                binding.tvTotalGoal.text = "of \u20B9${it.totalRequired} goal"
                binding.progressBarTotal.progress = it.percentage
                binding.tvPercentage.text = "${it.percentage}% Collected"
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
