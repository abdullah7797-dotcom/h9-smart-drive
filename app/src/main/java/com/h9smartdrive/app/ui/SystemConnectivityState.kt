package com.h9smartdrive.app.ui

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

internal enum class ConnectionState {
    UNAVAILABLE,
    DISABLED,
    ENABLED,
    CONNECTED,
}

internal data class SystemConnectivityState(
    val wifi: ConnectionState = ConnectionState.UNAVAILABLE,
    val bluetooth: ConnectionState = ConnectionState.UNAVAILABLE,
)

@Composable
internal fun rememberSystemConnectivityState(): SystemConnectivityState {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    var state by remember(context) { mutableStateOf(readSystemConnectivityState(context)) }

    DisposableEffect(context, lifecycleOwner) {
        val refresh = { state = readSystemConnectivityState(context) }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) = refresh()
        }
        val filter = IntentFilter().apply {
            addAction(ConnectivityManager.CONNECTIVITY_ACTION)
            addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction("android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED")
            addAction("android.bluetooth.headset.profile.action.CONNECTION_STATE_CHANGED")
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
    return state
}

private fun readSystemConnectivityState(context: Context): SystemConnectivityState =
    SystemConnectivityState(
        wifi = readWifiState(context),
        bluetooth = readBluetoothState(context),
    )

private fun readWifiState(context: Context): ConnectionState {
    val wifiManager = context.getSystemService(WifiManager::class.java)
        ?: return ConnectionState.UNAVAILABLE
    if (!wifiManager.isWifiEnabled) return ConnectionState.DISABLED

    val connectivity = context.getSystemService(ConnectivityManager::class.java)
        ?: return ConnectionState.ENABLED
    val connected = connectivity.activeNetwork
        ?.let(connectivity::getNetworkCapabilities)
        ?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    return if (connected) ConnectionState.CONNECTED else ConnectionState.ENABLED
}

@Suppress("DEPRECATION")
private fun readBluetoothState(context: Context): ConnectionState {
    val adapter = BluetoothAdapter.getDefaultAdapter() ?: return ConnectionState.UNAVAILABLE
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
    ) {
        return ConnectionState.UNAVAILABLE
    }
    return runCatching {
        if (!adapter.isEnabled) return@runCatching ConnectionState.DISABLED
        val connected = listOf(
            BluetoothProfile.HEADSET,
            BluetoothProfile.A2DP,
            BluetoothProfile.GATT,
        ).any { profile -> adapter.getProfileConnectionState(profile) == BluetoothAdapter.STATE_CONNECTED }
        if (connected) ConnectionState.CONNECTED else ConnectionState.ENABLED
    }.getOrDefault(ConnectionState.UNAVAILABLE)
}
