package com.medget.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.medget.AndroidPlatform
import com.medget.DeepLinks
import com.medget.data.AppConfig
import com.medget.MedgetApp
import com.medget.Notifier
import com.medget.PushTokens

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        AndroidPlatform.init(this)
        AppConfig.API_BASE_URL = BuildConfig.MEDGET_API_URL
        Notifier.smallIcon = R.drawable.ic_stat_medget
        Notifier.permissionRequester = ::askForNotifications
        fetchPushToken()
        openFrom(intent)
        requestHighestRefreshRate()
        setContent { MedgetApp() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openFrom(intent)
    }

    override fun onDestroy() {
        if (Notifier.permissionRequester == ::askForNotifications) Notifier.permissionRequester = null
        super.onDestroy()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        requestHighestRefreshRate()
    }

    /** A tapped order notification carries the order to show. */
    private fun openFrom(intent: Intent?) {
        intent?.getStringExtra(Notifier.EXTRA_ORDER_ID)?.let { DeepLinks.orderId.value = it }
    }

    /** Android 13+ asks before an app may post notifications. */
    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    /** Firebase is only configured when the build includes google-services.json. */
    @Suppress("DEPRECATION")
    private fun fetchPushToken() {
        if (FirebaseApp.getApps(this).isEmpty()) return
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { PushTokens.token.value = it }
        }
    }

    /**
     * Opts the window into the panel's fastest mode (120/144 Hz on capable devices) at the current
     * resolution. Without this many devices keep apps at 60 Hz.
     */
    private fun requestHighestRefreshRate() {
        val display: Display = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display else null)
            ?: @Suppress("DEPRECATION") windowManager.defaultDisplay
            ?: return
        val current = display.mode
        val best = display.supportedModes
            .filter { it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight }
            .maxByOrNull { it.refreshRate }
            ?: return
        val params = window.attributes
        if (params.preferredDisplayModeId != best.modeId) {
            params.preferredDisplayModeId = best.modeId
            params.preferredRefreshRate = best.refreshRate
            window.attributes = params
        }
    }
}
