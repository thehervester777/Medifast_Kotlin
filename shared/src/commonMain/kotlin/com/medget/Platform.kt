package com.medget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.CompositingStrategy
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Sets status/navigation bar icon colour for the screen currently entering. */
@Composable
expect fun SystemBarIcons(light: Boolean)

/**
 * Compositing used by fading layers. Android applies alpha per draw call natively (no offscreen
 * buffer, shadows unclipped); the Skia backend keeps the default strategy.
 */
expect val FadeCompositing: CompositingStrategy

/**
 * Whether a layer can blur what's behind it (Android 12 and later; everywhere else). The glass tab
 * bar needs it; without it the bar turns nearly solid so text never shows through sharp.
 */
expect val canBlurBackdrop: Boolean

/** Small persistent key-value storage (SharedPreferences, NSUserDefaults, localStorage). */
interface KeyValueStore {
    fun get(key: String): String?
    fun put(key: String, value: String)
    fun remove(key: String)
}

expect fun platformKeyValueStore(): KeyValueStore

/** Whether the device currently has a network connection. */
expect object Connectivity {
    val online: StateFlow<Boolean>
}

enum class NotifyChannel { Orders, Offers }

/** System notifications for order updates and offers. */
expect object Notifier {
    /** Asks for permission to post notifications where the platform requires it. */
    fun requestPermission()
    fun show(id: Int, title: String, body: String, channel: NotifyChannel, orderId: String?)
}

/** "android", "ios" or "web"; sent with the push token. */
expect val platformName: String

/** Push-messaging token from FCM (Android) once available; the app registers it with the backend. */
object PushTokens {
    val token = MutableStateFlow<String?>(null)

    /** Emits when a push message arrives so open screens can refresh. */
    val messages = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
}

/** Order to open when the app is launched from a notification. */
object DeepLinks {
    val orderId = MutableStateFlow<String?>(null)
}
