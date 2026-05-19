package com.gamaangana.network

import com.gamaangana.BuildConfig

/**
 * API base URL is set at build time (not hardcoded in app logic).
 *
 * Change production URL in: android/gradle.properties → API_BASE_URL
 * Override locally in: android/local.properties → api.base.url
 */
object ApiConfig {
    val baseUrl: String get() = BuildConfig.BASE_URL
}
