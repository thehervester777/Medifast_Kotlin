package com.medget.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import com.medget.design.Grad
import com.medget.design.Shadows
import com.medget.design.Spinner
import com.medget.design.LocalScreen
import com.medget.design.glass
import com.medget.design.shadows
import androidx.compose.foundation.layout.height
import com.medget.design.Icon
import androidx.compose.runtime.Composable
import kotlinx.coroutines.delay
import com.medget.resources.chat_sending
import com.medget.resources.chat_welcome_hint
import com.medget.resources.chat_welcome
import com.medget.resources.chat_live
import com.medget.data.nowMillis
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.draw.alpha
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medget.LocalNav
import com.medget.data.ChatMessage
import com.medget.data.Conversation
import com.medget.data.Load
import com.medget.data.LocalStore
import com.medget.data.Rewards
import com.medget.data.WheelPrize
import com.medget.data.rememberResource
import com.medget.design.ActionBar
import com.medget.design.Bone
import com.medget.design.Ease
import com.medget.design.Enter
import com.medget.design.ErrorLine
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.InputField
import com.medget.design.MessageState
import com.medget.design.Palette
import com.medget.design.PrimaryButton
import com.medget.design.card
import com.medget.design.enter
import com.medget.design.errorMessage
import com.medget.design.tap
import com.medget.design.ui
import com.medget.design.Txt
import com.medget.design.display
import com.medget.resources.Res
import com.medget.resources.chat_empty
import com.medget.resources.chat_new_message
import com.medget.resources.chat_replied
import com.medget.resources.chat_reply_placeholder
import com.medget.resources.chat_send
import com.medget.resources.chat_sub
import com.medget.resources.chat_support
import com.medget.resources.chat_title
import com.medget.resources.chat_waiting
import com.medget.resources.chat_you
import com.medget.resources.spin_body
import com.medget.resources.spin_done
import com.medget.resources.spin_go
import com.medget.resources.spin_result
import com.medget.resources.spin_title
import com.medget.resources.spin_win
import com.medget.resources.spinning
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

// =============================================================================================
// Support chat
// =============================================================================================

/**
 * Live chat with MediFast support. One continuous thread (every earlier conversation, oldest first) with
 * the message box fixed at the bottom. Your message shows at once; staff replies appear the moment they
 * are written (the server pushes them to the app), and the thread scrolls to the newest message.
 */
@Composable
fun ChatScreen() {
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    val res = rememberResource("chats", cacheKey = "chats", refreshKey = store.dataVersion) { store.api.conversations() }
    var draft by rememberSaveable { mutableStateOf("") }
    var outbox by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var failure by remember { mutableStateOf<Throwable?>(null) }
    var sending by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

    // The server wakes this app within a moment of a staff reply; this quiet refresh is only the safety net
    // for a connection that dropped without telling us.
    LaunchedEffect(Unit) {
        while (true) {
            delay(4_000)
            res.reload(quiet = true)
        }
    }

    val sent = remember(res.value) { res.value.orEmpty().flatMap { it.messages }.sortedBy { it.at } }
    val count = sent.size + outbox.size
    LaunchedEffect(count, scroll.maxValue) { scroll.animateScrollTo(scroll.maxValue) }

    val send: () -> Unit = {
        val text = draft.trim()
        if (text.isNotEmpty() && !sending) {
            sending = true
            failure = null
            outbox = outbox + ChatMessage(false, text, nowMillis())
            draft = ""
            scope.launch {
                try {
                    val all = store.api.chat(text)
                    res.update { all }
                    res.reload(quiet = true)
                    outbox = emptyList()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    failure = e
                    draft = text
                    outbox = emptyList()
                } finally {
                    sending = false
                }
            }
        }
    }

    FormScreen(
        stringResource(Res.string.chat_title),
        scroll = scroll,
        bar = {
            // Composer (ui.md 3.18): a glass 52 pill (26 corner, 18 padding, 15/600 text) and a 52 round send button.
            ActionBar {
                Box(Modifier.weight(1f).height(52.dp).glass(RoundedCornerShape(26.dp)).padding(horizontal = 18.dp), contentAlignment = Alignment.CenterStart) {
                    if (draft.isEmpty()) Txt(stringResource(Res.string.chat_reply_placeholder), ui(15f, 600, Palette.Slate), maxLines = 1)
                    BasicTextField(
                        draft, { draft = it }, Modifier.fillMaxWidth(),
                        textStyle = ui(15f, 600, Palette.Ink), singleLine = true, cursorBrush = SolidColor(Palette.Blue),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { send() }),
                    )
                }
                Box(
                    Modifier.size(52.dp).tap(pressedScale = 0.9f, haptic = true, onClick = send)
                        .shadows(CircleShape, Shadows.BlueSmall).background(Grad.Blue, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { if (sending) Spinner(22.dp) else Icon(Icons.Send, 22.dp, Color.White, 2f) }
            }
        },
    ) {
        Row(
            Modifier.fillMaxWidth().card(RoundedCornerShape(24.dp)).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconTile(Icons.Headset, size = 44.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Txt(stringResource(Res.string.chat_support), ui(15f, 800, Palette.Ink, 20f), maxLines = 1)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(8.dp).background(Color(0xFF16A34A), CircleShape))
                    Txt(stringResource(Res.string.chat_live), ui(12.5f, 700, Palette.Slate), maxLines = 1)
                }
            }
        }

        when (val state = res.state) {
            is Load.Loading -> repeat(3) { Bone(null, 56.dp, radius = 20.dp) }
            is Load.Failed -> ErrorLine(errorMessage(state.error))
            is Load.Ready -> {
                // The greeting stays at the top of the thread; it used to vanish with the first message.
                Bubble(ChatMessage(true, stringResource(Res.string.chat_welcome), nowMillis()), showTime = false)
                Txt(stringResource(Res.string.chat_welcome_hint), ui(12.5f, 600, Palette.Slate, 18f), Modifier.padding(horizontal = 6.dp))
                var day = ""
                sent.forEach { m ->
                    val label = dayLabel(m.at)
                    if (label != day) {
                        day = label
                        Txt(label, ui(11.5f, 700, Palette.Slate), Modifier.fillMaxWidth().padding(top = 4.dp), align = TextAlign.Center)
                    }
                    Bubble(m)
                }
                outbox.forEach { Bubble(it, pending = true) }
            }
        }
        failure?.let { ErrorLine(errorMessage(it)) }
    }
}

@Composable
private fun Bubble(m: ChatMessage, pending: Boolean = false, showTime: Boolean = true) {
    val mine = !m.fromSupport
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (mine) Alignment.End else Alignment.Start) {
        val who = if (mine) stringResource(Res.string.chat_you) else stringResource(Res.string.chat_support)
        Txt(
            who + if (pending) " · " + stringResource(Res.string.chat_sending) else if (showTime) " · " + clockTime(m.at) else "",
            ui(11f, 600, Palette.Slate), Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
        )
        // Bubbles (ui.md 3.18): 20 corners with a 6 tail, at most 78% of the screen wide; mine are blue, theirs white.
        val bubble = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = if (mine) 20.dp else 6.dp, bottomEnd = if (mine) 6.dp else 20.dp)
        Box(
            Modifier.widthIn(max = LocalScreen.current.width * 0.78f).alpha(if (pending) 0.6f else 1f)
                .then(if (mine) Modifier.background(Grad.Blue, bubble) else Modifier.card(bubble))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) { Txt(m.text, ui(15f, 600, if (mine) Color.White else Palette.Ink, 21f)) }
    }
}
// =============================================================================================
// Spin & win
// =============================================================================================

private fun wheelColor(hex: String): Color {
    val h = hex.trim().removePrefix("#")
    return runCatching { Color(("FF" + h.takeLast(6)).toLong(16)) }.getOrDefault(Palette.Blue)
}

/**
 * The prize wheel, opened for an order that earned a spin. The server picks the prize; the wheel
 * then turns to land on it. [onClose] receives the prize title once it was played.
 */
@Composable
fun BoxScope.SpinSheet(orderId: String?, onClose: (String?) -> Unit) {
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    val visible = orderId != null
    var rewards by remember { mutableStateOf(Rewards()) }
    var loaded by remember { mutableStateOf(false) }
    var spinning by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<Throwable?>(null) }
    val turn = remember { Animatable(0f) }
    LaunchedEffect(orderId) {
        if (orderId != null) {
            result = null; error = null; spinning = false; loaded = false
            turn.snapTo(0f)
            rewards = runCatching { store.api.rewards() }.getOrDefault(Rewards())
            loaded = true
        }
    }
    val close = { if (!spinning) onClose(result) }

    Sheet(visible, close, stringResource(Res.string.spin_win)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Txt(stringResource(Res.string.spin_title), display(22f, lineHeight = 28f), align = TextAlign.Center)
            Txt(stringResource(Res.string.spin_body), ui(14f, 600, Palette.Slate, 20f), align = TextAlign.Center)
            Wheel(rewards.prizes, turn.value)
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                rewards.prizes.forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(12.dp).background(wheelColor(p.color), CircleShape))
                        Txt(p.title, ui(13.5f, 700, Palette.Body, 18f), maxLines = 1)
                    }
                }
            }
            result?.let { Txt(stringResource(Res.string.spin_result, it), display(19f, color = Palette.BlueDeep, lineHeight = 26f), align = TextAlign.Center) }
            error?.let { ErrorLine(errorMessage(it)) }
            if (result == null) {
                PrimaryButton(
                    stringResource(if (spinning) Res.string.spinning else Res.string.spin_go),
                    {
                        if (orderId != null && !spinning && rewards.prizes.isNotEmpty()) {
                            spinning = true
                            error = null
                            scope.launch {
                                try {
                                    val won = store.api.spin(orderId)
                                    val i = rewards.prizes.indexOfFirst { it.id == won.id }.coerceAtLeast(0)
                                    val slice = 360f / rewards.prizes.size
                                    val base = ceil(turn.value / 360f) * 360f + 5 * 360f
                                    turn.animateTo(base - (i + 0.5f) * slice, tween(4200, easing = Ease.Emphasized))
                                    result = won.title
                                    store.refreshData()
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Throwable) {
                                    error = e
                                } finally {
                                    spinning = false
                                }
                            }
                        }
                    },
                    Modifier.fillMaxWidth(), leading = Icons.Sparkle, enabled = loaded && rewards.prizes.isNotEmpty() && !spinning, loading = spinning,
                )
            } else {
                PrimaryButton(stringResource(Res.string.spin_done), close, Modifier.fillMaxWidth(), trailing = Icons.Check)
            }
        }
    }
}

/** Coloured slices with a pointer at the top; [rotation] turns the wheel clockwise, in degrees. */
@Composable
private fun Wheel(prizes: List<WheelPrize>, rotation: Float) {
    Box(Modifier.size(248.dp), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.size(248.dp).padding(top = 10.dp)) {
            val r = size.minDimension / 2f
            val c = Offset(size.width / 2f, size.height / 2f + 0f)
            if (prizes.isEmpty()) {
                drawCircle(Color(0xFFE5EAF7), r, c)
            } else {
                val slice = 360f / prizes.size
                rotate(rotation, c) {
                    prizes.forEachIndexed { i, p ->
                        drawArc(
                            wheelColor(p.color), -90f + i * slice, slice, true,
                            Offset(c.x - r, c.y - r), Size(r * 2, r * 2),
                        )
                        // A thin divider at the start of each slice.
                        val a = (-90f + i * slice) * PI.toFloat() / 180f
                        drawLine(Color.White, c, Offset(c.x + r * cos(a), c.y + r * sin(a)), 3f)
                    }
                }
            }
            drawCircle(Color.White, r, c, style = Stroke(6f))
            drawCircle(Color.White, 20f, c)
        }
        // The pointer.
        Canvas(Modifier.size(28.dp)) {
            val path = Path().apply {
                moveTo(size.width / 2f, size.height)
                lineTo(0f, 0f)
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path, Palette.Ink)
        }
    }
}
