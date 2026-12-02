package com.medget.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalUriHandler
import com.medget.data.SupportInfo
import com.medget.data.nowMillis
import com.medget.design.ButtonTone
import com.medget.design.SoftButton
import kotlinx.coroutines.delay
import com.medget.resources.maintenance_any_moment
import com.medget.resources.maintenance_back_in
import com.medget.resources.maintenance_call
import com.medget.resources.maintenance_hm
import com.medget.resources.maintenance_min
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medget.data.LocalStore
import com.medget.data.MaintenanceStatus
import com.medget.data.localDateTime
import com.medget.design.Icons
import com.medget.design.MessageState
import com.medget.design.Palette
import com.medget.design.Txt
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.maintenance_auto
import com.medget.resources.maintenance_back_at
import com.medget.resources.maintenance_body_default
import com.medget.resources.maintenance_checking
import com.medget.resources.maintenance_title
import com.medget.resources.try_again
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Covers the whole app while the distributor has it in maintenance (switched on in the admin panel).
 * It shows the reason and, when given, the time the app returns, and it goes away by itself: the
 * store checks the server every few seconds while this is showing.
 */
@Composable
fun MaintenanceOverlay(modifier: Modifier = Modifier) {
    val store = LocalStore.current
    val current = store.maintenance
    var last by remember { mutableStateOf<MaintenanceStatus?>(null) }
    if (current != null) last = current
    AnimatedVisibility(current != null, modifier, enter = fadeIn(tween(300)), exit = fadeOut(tween(300))) {
        MaintenanceScreen(last ?: MaintenanceStatus(true))
    }
}

@Composable
private fun MaintenanceScreen(status: MaintenanceStatus) {
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    // The countdown ticks on its own; the helpline is public, so it loads even in maintenance.
    var now by remember { mutableStateOf(nowMillis()) }
    LaunchedEffect(Unit) { while (true) { delay(20_000); now = nowMillis() } }
    var support by remember { mutableStateOf<SupportInfo?>(null) }
    LaunchedEffect(Unit) { support = runCatching { store.api.support() }.getOrNull() }
    val uri = LocalUriHandler.current
    Box(
        Modifier.fillMaxSize().background(Palette.Canvas)
            // Nothing underneath may be tapped.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            MessageState(
                icon = Icons.Clock,
                title = stringResource(Res.string.maintenance_title),
                body = status.message.ifBlank { stringResource(Res.string.maintenance_body_default) },
                action = stringResource(if (checking) Res.string.maintenance_checking else Res.string.try_again),
                onAction = {
                    if (!checking) scope.launch {
                        checking = true
                        store.refreshStatus()
                        checking = false
                    }
                },
            )
            status.until?.let {
                val left = ((it - now) / 60_000).toInt()
                Txt(
                    stringResource(Res.string.maintenance_back_at, clock(it)),
                    ui(14f, 800, Palette.BlueDeep, 20f), Modifier.padding(horizontal = 24.dp), align = TextAlign.Center,
                )
                Txt(
                    if (left <= 0) stringResource(Res.string.maintenance_any_moment)
                    else stringResource(
                        Res.string.maintenance_back_in,
                        if (left >= 60) stringResource(Res.string.maintenance_hm, left / 60, left % 60) else stringResource(Res.string.maintenance_min, left),
                    ),
                    ui(13f, 600, Palette.Slate, 18f), Modifier.padding(top = 4.dp, start = 24.dp, end = 24.dp), align = TextAlign.Center,
                )
            }
            support?.takeIf { it.helpline.isNotBlank() }?.let { s ->
                Box(Modifier.padding(top = 16.dp)) {
                    SoftButton(
                        stringResource(Res.string.maintenance_call, s.helpline), { uri.openUri("tel:" + s.helpline.filter { c -> c.isDigit() || c == '+' }) },
                        tone = ButtonTone.Glass, height = 44.dp, fontSize = 14f, horizontalPadding = 20.dp,
                    )
                }
            }
            Txt(
                stringResource(Res.string.maintenance_auto), ui(12.5f, 600, Palette.Slate, 18f),
                Modifier.padding(start = 32.dp, end = 32.dp, top = 12.dp), align = TextAlign.Center,
            )
        }
    }
}

/** "26/11, 5:30 PM" in the phone's time zone. */
private fun clock(epochMillis: Long): String {
    val t = localDateTime(epochMillis)
    val h12 = (t.hour + 11) % 12 + 1
    val mm = t.minute.toString().padStart(2, '0')
    return "${t.dayOfMonth}/${t.monthNumber}, $h12:$mm ${if (t.hour < 12) "AM" else "PM"}"
}