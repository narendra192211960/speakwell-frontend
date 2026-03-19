package com.simats.speakwell.utils

import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object NetworkErrorUtils {
    fun getReadableError(t: Throwable): String {
        return when (t) {
            is UnknownHostException -> "Cannot find server. Please check your IP address and Wi-Fi."
            is ConnectException -> "Connection Refused. Ensure your backend is running on the correct IP and Port."
            is SocketTimeoutException -> "Connection Timed Out. Your network might be slow or the server is busy."
            else -> "Network Error: ${t.localizedMessage ?: "Unknown error"}"
        }
    }
}
