package com.gamaangana.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.gamaangana.MainActivity
import com.gamaangana.AdminMainActivity
import com.gamaangana.databinding.ActivityLoginBinding
import com.gamaangana.models.AdminLoginRequest
import com.gamaangana.network.RetrofitClient
import com.gamaangana.util.NetworkErrors
import com.gamaangana.util.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private var isAdminMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        SessionManager.clearAdminSession(this)

        binding.toggleLoginType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            isAdminMode = checkedId == binding.btnAdminLogin.id
            binding.tvRegister.visibility = if (isAdminMode) View.GONE else View.VISIBLE
            binding.btnLogin.text = if (isAdminMode) "Admin Login" else getString(com.gamaangana.R.string.login)
            
            if (isAdminMode) {
                binding.etEmail.setText("admin@gamaangana.com")
                binding.etPassword.setText("Admin@123")
            } else {
                binding.etEmail.setText("")
                binding.etPassword.setText("")
            }
        }

        binding.btnLogin.setOnClickListener {
            if (isAdminMode) adminLogin() else userLogin()
        }
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun adminLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.adminLogin(AdminLoginRequest(email, password))
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val data = response.body()!!.data!!
                        SessionManager.saveAdminSession(this@LoginActivity, data.token, data.name)
                        auth.signOut()
                        startActivity(Intent(this@LoginActivity, AdminMainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, "Invalid admin credentials", Toast.LENGTH_LONG).show()
                    }
                    setLoading(false)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    Toast.makeText(this@LoginActivity, NetworkErrors.message(e), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun userLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        setLoading(true)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                val token = auth.currentUser?.getIdToken(true)?.await()?.token
                    ?: throw Exception("Could not get Firebase token")

                val response = RetrofitClient.api.getMe("Bearer $token")
                
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        SessionManager.clearAdminSession(this@LoginActivity)
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, "Account not registered in database. Please register.", Toast.LENGTH_LONG).show()
                        auth.signOut()
                    }
                    setLoading(false)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    Toast.makeText(this@LoginActivity, NetworkErrors.message(e), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
    }
}
