package com.gamaangana.util

import java.net.UnknownHostException

object NetworkErrors {
    fun message(throwable: Throwable): String {
        val root = generateSequence(throwable) { it.cause }.last()
        if (root is UnknownHostException) {
            return "Cannot reach the server (DNS failed). Check internet, then rebuild and retry."
        }
        return root.message ?: "Network error"
    }
}
