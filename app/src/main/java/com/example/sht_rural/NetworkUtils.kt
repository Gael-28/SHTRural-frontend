package com.example.sht_rural

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

@Composable
fun rememberTieneConexion(): Boolean {
    if (LocalInspectionMode.current) return false

    val context = LocalContext.current
    val connectivityManager = remember(context) {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }
    var tieneConexion by remember {
        mutableStateOf(verificarConexionActiva(connectivityManager))
    }

    DisposableEffect(connectivityManager) {
        val mainHandler = Handler(Looper.getMainLooper())
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                mainHandler.post {
                    tieneConexion = verificarConexionActiva(connectivityManager)
                }
            }

            override fun onLost(network: Network) {
                mainHandler.post {
                    val active = connectivityManager.activeNetwork
                    tieneConexion = if (active == null || active == network) {
                        false
                    } else {
                        verificarConexionActiva(connectivityManager)
                    }
                }
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                val conectado =
                    networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                mainHandler.post {
                    tieneConexion = if (connectivityManager.activeNetwork == network) {
                        conectado
                    } else {
                        verificarConexionActiva(connectivityManager)
                    }
                }
            }

            override fun onUnavailable() {
                mainHandler.post {
                    tieneConexion = false
                }
            }
        }

        try {
            connectivityManager.registerDefaultNetworkCallback(networkCallback)
        } catch (_: Exception) {
            tieneConexion = verificarConexionActiva(connectivityManager)
        }

        onDispose {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback)
            } catch (_: Exception) {
                // El callback ya pudo haberse liberado
            }
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    return tieneConexion
}

private fun verificarConexionActiva(connectivityManager: ConnectivityManager): Boolean {
    val network = connectivityManager.activeNetwork ?: return false
    val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
