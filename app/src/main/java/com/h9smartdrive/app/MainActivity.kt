package com.h9smartdrive.app

import android.Manifest
import android.content.pm.PermissionInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.h9smartdrive.app.ui.H9SmartDriveApp
import com.h9smartdrive.app.ui.H9ViewModel

class MainActivity : ComponentActivity() {
    private var fullscreenMode = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: H9ViewModel = viewModel()
            H9SmartDriveApp(viewModel)
        }
        val requested = buildList {
            addAll(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            "android.car.permission.CAR_SPEED",
            "android.car.permission.CAR_ENGINE_DETAILED_3P",
            "android.car.permission.CAR_ENERGY",
            "android.car.permission.CAR_TIRES_3P",
            "android.car.permission.CAR_MILEAGE_3P",
            ))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.filter(::isRequestableAndMissing)
        if (requested.isNotEmpty()) {
            permissionLauncher.launch(requested.toTypedArray())
        }
    }

    fun setFullscreenMode(enabled: Boolean) {
        if (fullscreenMode == enabled) return
        fullscreenMode = enabled
        applyFullscreenMode()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && fullscreenMode) applyFullscreenMode()
    }

    private fun applyFullscreenMode() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (fullscreenMode) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    @Suppress("DEPRECATION")
    private fun isRequestableAndMissing(permission: String): Boolean {
        if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) return false
        val info = runCatching { packageManager.getPermissionInfo(permission, 0) }.getOrNull() ?: return false
        return info.protectionLevel and PermissionInfo.PROTECTION_MASK_BASE == PermissionInfo.PROTECTION_DANGEROUS
    }
}
