package com.gamaangana.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.gamaangana.R
import com.gamaangana.databinding.FragmentProfileBinding
import com.gamaangana.network.RetrofitClient
import com.gamaangana.repository.BookingRepository
import com.gamaangana.ui.auth.LoginActivity
import com.gamaangana.util.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()
    private val bookingRepository = BookingRepository()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardMyBookings.setOnClickListener {
            try {
                findNavController().navigate(R.id.action_profile_to_my_bookings)
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Could not open bookings: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        binding.rowAccountSettings.setOnClickListener {
            Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()
        }
        binding.rowNotifications.setOnClickListener {
            Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()
        }
        binding.rowHelpSupport.setOnClickListener {
            Toast.makeText(requireContext(), R.string.coming_soon, Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener { logout() }
    }

    override fun onResume() {
        super.onResume()
        loadUserProfile()
        loadBookingCount()
    }

    private fun loadUserProfile() {
        val firebaseUser = auth.currentUser
        binding.tvUserEmail.text = firebaseUser?.email ?: "—"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val token = firebaseUser?.getIdToken(true)?.await()?.token
                    ?: return@launch
                val response = RetrofitClient.api.getMe("Bearer $token")

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.data != null) {
                        val user = response.body()!!.data!!
                        binding.tvUserName.text = user.name
                        binding.tvUserRole.text = user.role
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.tvUserName.text = firebaseUser?.displayName ?: "User"
                    Toast.makeText(
                        requireContext(),
                        "Could not load profile",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun loadBookingCount() {
        CoroutineScope(Dispatchers.IO).launch {
            val result = bookingRepository.getBookings()
            withContext(Dispatchers.Main) {
                result.onSuccess { bookings ->
                    val count = bookings.size
                    binding.tvBookingHint.text = when (count) {
                        0 -> getString(R.string.tap_to_view_bookings)
                        1 -> "1 booking — tap to view"
                        else -> "$count bookings — tap to view"
                    }
                }
            }
        }
    }

    private fun logout() {
        SessionManager.clearAdminSession(requireContext())
        auth.signOut()
        startActivity(Intent(requireContext(), LoginActivity::class.java))
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
