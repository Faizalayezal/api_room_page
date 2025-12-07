package com.example.api_room_page.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NetworkMonitor(context: Context) {

    private val _status = MutableStateFlow(false)
    val status: StateFlow<Boolean> = _status

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.value = true
        }

        override fun onLost(network: Network) {
            _status.value = false
        }
    }

    init {
        connectivityManager.registerDefaultNetworkCallback(callback)
    }
}
