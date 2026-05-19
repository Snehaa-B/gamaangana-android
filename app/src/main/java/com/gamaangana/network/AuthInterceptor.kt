package com.gamaangana.network

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import okhttp3.Interceptor
import okhttp3.Response

// AuthInterceptor automatically attaches the Firebase ID token to every request.
// Use this if you want ALL requests to be authenticated automatically.
// For this project we pass the token per-call in ApiService, so this class
// is provided as an optional alternative approach.

class AuthInterceptor : Interceptor {

    private val auth = FirebaseAuth.getInstance()

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking {
            try {
                auth.currentUser?.getIdToken(false)?.await()?.token
            } catch (e: Exception) {
                null
            }
        }

        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        return chain.proceed(request)
    }
}
