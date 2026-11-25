package com.medget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.CompositingStrategy
import kotlinx.browser.localStorage
import kotlinx.browser.window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@Composable
actual fun SystemBarIcons(light: Boolean) = Unit

actual val FadeCompositing: CompositingStrategy = CompositingStrategy.Auto

actual val canBlurBackdrop: Boolean = true

actual val platformName: String = "web"

actual fun platformKeyValueStore(): KeyValueStore = object : KeyValueStore {
    override fun get(key: String): String? = localStorage.getItem(key)
    override fun put(key: String, value: String) = localStorage.setItem(key, value)
    override fun remove(key: String) = localStorage.removeItem(key)
}

actual object Connectivity {
    private val state = MutableStateFlow(window.navigator.onLine)

    init {
        window.addEventListener("online") { state.value = true }
        window.addEventListener("offline") { state.value = false }
    }

    actual val online: StateFlow<Boolean> = state
}

/** Browsers show order updates in the app's notification centre only. */
actual object Notifier {
    actual fun requestPermission() = Unit
    actual fun show(id: Int, title: String, body: String, channel: NotifyChannel, orderId: String?) = Unit
}
