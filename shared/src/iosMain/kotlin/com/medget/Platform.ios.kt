package com.medget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.CompositingStrategy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import platform.Foundation.NSUserDefaults
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.UIKit.UIApplication
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.setStatusBarStyle
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_get_main_queue

@Composable
actual fun SystemBarIcons(light: Boolean) {
    SideEffect {
        // Requires UIViewControllerBasedStatusBarAppearance = NO in Info.plist.
        @Suppress("DEPRECATION")
        UIApplication.sharedApplication.setStatusBarStyle(
            if (light) UIStatusBarStyleLightContent else UIStatusBarStyleDarkContent,
            animated = true,
        )
    }
}

actual val FadeCompositing: CompositingStrategy = CompositingStrategy.Auto

actual val canBlurBackdrop: Boolean = true

actual val platformName: String = "ios"

actual fun platformKeyValueStore(): KeyValueStore = object : KeyValueStore {
    private val defaults = NSUserDefaults.standardUserDefaults
    override fun get(key: String): String? = defaults.stringForKey(key)
    override fun put(key: String, value: String) = defaults.setObject(value, forKey = key)
    override fun remove(key: String) = defaults.removeObjectForKey(key)
}

actual object Connectivity {
    private val state = MutableStateFlow(true)
    private val monitor = nw_path_monitor_create()

    init {
        nw_path_monitor_set_update_handler(monitor) { path ->
            state.value = nw_path_get_status(path) == nw_path_status_satisfied
        }
        nw_path_monitor_set_queue(monitor, dispatch_get_main_queue())
        nw_path_monitor_start(monitor)
    }

    actual val online: StateFlow<Boolean> = state
}

actual object Notifier {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    actual fun requestPermission() {
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
        ) { _, _ -> }
    }

    actual fun show(id: Int, title: String, body: String, channel: NotifyChannel, orderId: String?) {
        val content = UNMutableNotificationContent().apply {
            setTitle(title)
            setBody(body)
            if (orderId != null) setUserInfo(mapOf<Any?, Any?>("orderId" to orderId))
        }
        val request = UNNotificationRequest.requestWithIdentifier("medget-$id", content, null)
        center.addNotificationRequest(request) { _ -> }
    }
}
