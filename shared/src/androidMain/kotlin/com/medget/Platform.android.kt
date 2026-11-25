package com.medget

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.platform.LocalView
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Holds the application context; the host app calls [init] before showing any UI. */
object AndroidPlatform {
    @Volatile
    internal var context: Context? = null
        private set

    fun init(context: Context) {
        this.context = context.applicationContext
    }
}

@Composable
actual fun SystemBarIcons(light: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !light
            isAppearanceLightNavigationBars = !light
        }
    }
}

actual val FadeCompositing: CompositingStrategy = CompositingStrategy.ModulateAlpha

actual val canBlurBackdrop: Boolean = Build.VERSION.SDK_INT >= 31

actual val platformName: String = "android"

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

actual fun platformKeyValueStore(): KeyValueStore {
    val prefs = checkNotNull(AndroidPlatform.context) { "AndroidPlatform.init() was not called" }
        .getSharedPreferences("medget", Context.MODE_PRIVATE)
    return object : KeyValueStore {
        override fun get(key: String): String? = prefs.getString(key, null)
        override fun put(key: String, value: String) = prefs.edit().putString(key, value).apply()
        override fun remove(key: String) = prefs.edit().remove(key).apply()
    }
}

actual object Connectivity {
    private val state = MutableStateFlow(true)
    private var registered = false

    actual val online: StateFlow<Boolean>
        get() {
            register()
            return state
        }

    @Synchronized
    private fun register() {
        if (registered) return
        val context = AndroidPlatform.context ?: return
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return
        registered = true
        state.value = manager.getNetworkCapabilities(manager.activeNetwork)
            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        manager.registerDefaultNetworkCallback(
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    state.value = true
                }

                override fun onLost(network: Network) {
                    state.value = false
                }

                override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                    state.value = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                }
            },
        )
    }
}

actual object Notifier {
    /** Set by the host activity: launches the Android 13+ notification permission prompt. */
    var permissionRequester: (() -> Unit)? = null

    /** Monochrome status-bar icon supplied by the host app. */
    var smallIcon: Int = android.R.drawable.stat_notify_more

    const val EXTRA_ORDER_ID = "com.medget.ORDER_ID"
    private var channelsCreated = false

    actual fun requestPermission() {
        permissionRequester?.invoke()
    }

    actual fun show(id: Int, title: String, body: String, channel: NotifyChannel, orderId: String?) {
        val context = AndroidPlatform.context ?: return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        createChannels(context)
        // Reuses the running app (onNewIntent) instead of stacking a second copy.
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (orderId != null) putExtra(EXTRA_ORDER_ID, orderId)
        }
        val pending = launch?.let {
            PendingIntent.getActivity(context, id, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
        val notification = NotificationCompat.Builder(context, channel.id)
            .setSmallIcon(smallIcon)
            .setColor(0xFF1F4FE0.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }

    private val NotifyChannel.id: String get() = if (this == NotifyChannel.Orders) "orders" else "offers"

    private fun createChannels(context: Context) {
        if (channelsCreated) return
        channelsCreated = true
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(NotificationChannel("orders", "Order updates", NotificationManager.IMPORTANCE_HIGH))
        manager.createNotificationChannel(NotificationChannel("offers", "Offers", NotificationManager.IMPORTANCE_DEFAULT))
    }
}
