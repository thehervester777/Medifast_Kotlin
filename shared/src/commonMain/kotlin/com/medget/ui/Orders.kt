package com.medget.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.em
import com.medget.ContactRoute
import com.medget.LocalNav
import com.medget.OrderRoute
import com.medget.OrdersRoute
import com.medget.SystemBarIcons
import com.medget.data.Load
import com.medget.data.LocalStore
import com.medget.data.Order
import com.medget.data.OrderStatus
import com.medget.data.PaymentMethod
import com.medget.data.Tab
import com.medget.data.rememberResource
import com.medget.design.Bone
import com.medget.design.ButtonTone
import com.medget.design.DeepPanel
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.ErrorState
import com.medget.design.FillOrScrollColumn
import com.medget.design.Grad
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.IconSpec
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.LineThumb
import com.medget.design.LocalScreen
import com.medget.design.MessageState
import com.medget.design.Orb
import com.medget.design.Palette
import com.medget.design.PrimaryButton
import com.medget.design.RowSkeleton
import com.medget.design.ScreenSurface
import com.medget.design.Segmented
import com.medget.design.Shadows
import com.medget.design.SoftButton
import com.medget.design.SummaryRow
import com.medget.design.Toast
import com.medget.design.TopBar
import com.medget.design.Txt
import com.medget.design.blinking
import com.medget.design.breathing
import com.medget.design.card
import com.medget.design.display
import com.medget.design.glass
import com.medget.design.headerTop
import com.medget.design.navBarBottom
import com.medget.design.overline
import com.medget.design.taka
import com.medget.design.tap
import com.medget.design.ui
import com.medget.design.ErrorLine
import com.medget.design.errorMessage
import com.medget.resources.Res
import com.medget.resources.cancel_order
import com.medget.resources.cancel_order_confirm
import com.medget.resources.cancel_requested
import com.medget.resources.delivery_express
import com.medget.resources.delivery_standard
import com.medget.resources.notif_order_title
import com.medget.resources.delivery_option
import com.medget.resources.prize_won
import com.medget.resources.spin_win
import com.medget.resources.active_order
import com.medget.resources.and_more
import com.medget.resources.cash_on_delivery
import com.medget.resources.contact_us
import com.medget.resources.continue_shopping
import com.medget.resources.credit
import com.medget.resources.deliver_to
import com.medget.resources.discount
import com.medget.resources.filter_active
import com.medget.resources.filter_all
import com.medget.resources.filter_cancelled
import com.medget.resources.filter_delivered
import com.medget.resources.items
import com.medget.resources.items_count
import com.medget.resources.my_orders
import com.medget.resources.need_help_order
import com.medget.resources.order_cancelled_note
import com.medget.resources.order_details
import com.medget.resources.order_number
import com.medget.resources.order_placed
import com.medget.resources.order_status
import com.medget.resources.order_thanks
import com.medget.resources.order_total
import com.medget.resources.orders_empty_active
import com.medget.resources.orders_empty_all
import com.medget.resources.orders_empty_cancelled
import com.medget.resources.orders_empty_delivered
import com.medget.resources.past_orders
import com.medget.resources.payment
import com.medget.resources.placed_on
import com.medget.resources.qty_times
import com.medget.resources.reorder
import com.medget.resources.reorder_none
import com.medget.resources.start_shopping
import com.medget.resources.status_confirmed
import com.medget.resources.status_delivered
import com.medget.resources.status_packed
import com.medget.resources.status_shipped
import com.medget.resources.step_placed
import com.medget.resources.subtotal_mrp
import com.medget.resources.total
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.total_caps
import com.medget.resources.view_my_orders
import com.medget.resources.you_saved
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.random.Random
import androidx.compose.ui.unit.dp
import com.medget.design.enter
import com.medget.design.shadows

// =============================================================================================
// Confetti
// =============================================================================================

private class Confetto(
    val color: Color,
    val startX: Float,
    val startY: Float,
    val speedX: Float,
    val speedY: Float,
    val rotationSpeed: Float,
    val scale: Float,
    val delayMs: Int,
    val isCircle: Boolean,
)

private val ConfettiColors = listOf(
    Color(0xFF1F4FE0), Color(0xFF3864F8), Color(0xFF5E8BFF),
    Color(0xFFE0243B), Color(0xFFFF4D63), Color(0xFF16C784),
    Color(0xFFF7BA1E), Color(0xFF8B5CF6), Color(0xFF06B6D4),
)

@Composable
private fun ConfettiBurst(modifier: Modifier) {
    val items = remember {
        val r = Random(42)
        List(42) {
            Confetto(
                color = ConfettiColors[it % ConfettiColors.size],
                startX = 0.5f + r.nextFloat() * 0.16f - 0.08f,
                startY = 0.38f,
                speedX = (r.nextFloat() - 0.5f) * 620f,
                speedY = -r.nextFloat() * 700f - 300f,
                rotationSpeed = (r.nextFloat() - 0.5f) * 720f,
                scale = 0.6f + r.nextFloat() * 0.6f,
                delayMs = r.nextInt(180),
                isCircle = r.nextBoolean(),
            )
        }
    }
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(200)
        anim.animateTo(1f, tween(2600, easing = Ease.Fall))
    }
    val t = anim.value
    if (t == 0f || t >= 1f) return
    Box(
        modifier.drawBehind {
            val gravity = 980f * density
            for (c in items) {
                val delayFactor = (c.delayMs / 2600f)
                val pt = ((t - delayFactor) / (1f - delayFactor)).coerceIn(0f, 1f)
                if (pt <= 0f) continue
                val x = c.startX * size.width + c.speedX * pt * density
                val y = c.startY * size.height + c.speedY * pt * density + 0.5f * gravity * pt * pt
                val rot = c.rotationSpeed * pt
                val alpha = (1f - pt).coerceIn(0f, 1f)
                val w = 9.dp.toPx() * c.scale
                val h = if (c.isCircle) w else 14.dp.toPx() * c.scale
                translate(x, y) {
                    rotate(rot) {
                        if (c.isCircle) {
                            drawCircle(c.color, radius = w / 2f, alpha = alpha)
                        } else {
                            val sz = Size(w, h)
                            val tl = Offset(-w / 2f, -h / 2f)
                            val r = CornerRadius(2.dp.toPx())
                            drawRoundRect(c.color, tl, sz, r, alpha = alpha)
                            if (c.scale > 0.9f) {
                                val d = 1.dp.toPx()
                                drawRoundRect(Color.White, tl, sz, r, alpha = alpha)
                                drawRoundRect(Palette.Blue.copy(alpha = 0.25f), tl, sz, r, alpha = alpha, style = Stroke(d))
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
fun OrderSuccessScreen(orderId: String) {
    SystemBarIcons(light = false)
    val nav = LocalNav.current
    val store = LocalStore.current
    val orderResource = rememberResource("order_success", orderId, cacheKey = store.orderCacheKey(orderId), refreshKey = store.dataVersion, pollMs = 8_000, alwaysFresh = true) {
        store.api.order(orderId)
    }
    val order = orderResource.value
    var spinFor by remember { mutableStateOf<String?>(null) }
    // An order big enough to earn a spin opens the prize wheel a moment after the confirmation.
    LaunchedEffect(order?.canSpin) {
        if (order?.canSpin == true) {
            kotlinx.coroutines.delay(1800)
            if (spinFor == null) spinFor = orderId
        }
    }
    BackPress(true) { nav.tab(Tab.Home) }
    val dy = headerTop() - 52.dp

    ScreenSurface(glow = 0.22f) {
        Box(
            Modifier.fillMaxWidth().height(520.dp).drawBehind {
                val c = Offset(size.width / 2f, size.height * 0.26f)
                drawCircle(Brush.radialGradient(0f to Color(0x33406EFF), 0.7f to Color(0x00406EFF), center = c, radius = size.width * 0.55f), size.width * 0.55f, c)
            },
        )
        // Buttons rest at the bottom when everything fits and scroll with the summary when it doesn't.
        FillOrScrollColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 28.dp + navBarBottom())) {
            val k = if (LocalScreen.current.short) 0.78f else 1f
            Box(Modifier.fillMaxWidth().padding(top = (40.dp + dy) * k).height(244.dp * k), contentAlignment = Alignment.Center) {
                Box(Modifier.size(236.dp * k).breathing(3600, 900).glass(CircleShape))
                Box(Modifier.size(184.dp * k).breathing(3600, 1100).glass(CircleShape))
                Box(
                    Modifier.size(120.dp * k).enter(Enter.Pop, 250, 700)
                        .shadows(CircleShape, listOf(Elevation(22.dp, 40.dp, (-16).dp, Color(0xD91F4FE0))))
                        .background(Grad.Blue, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { DrawnCheck(62.dp * k, delayMs = 750) }
            }
            Column(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(Modifier.fillMaxWidth().enter(Enter.Rise, 850), horizontalAlignment = Alignment.CenterHorizontally) {
                    Txt(stringResource(Res.string.order_placed), display(30f, lineHeight = 36f, tracking = -0.03f), maxLines = 1, fit = true)
                    Txt(
                        stringResource(Res.string.order_thanks, store.profile.shop),
                        ui(15f, 500, Palette.Slate, 22f), Modifier.padding(top = 8.dp).widthIn(max = 290.dp),
                        align = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
                if (order != null) {
                    Column(Modifier.fillMaxWidth().enter(Enter.Rise, 1000).glass(RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 4.dp)) {
                        SuccessRow(Icons.Receipt, stringResource(Res.string.order_number), order.number)
                        Hairline()
                        val count = order.lines.size
                        SuccessRow(
                            Icons.Cash, stringResource(Res.string.order_total),
                            taka(order.total) + " · " + pluralStringResource(Res.plurals.items_count, count, count),
                        )
                        if (order.saved > 0) {
                            Hairline()
                            SuccessRow(Icons.Tag, stringResource(Res.string.you_saved), taka(order.saved), red = true)
                        }
                        Hairline()
                        SuccessRow(Icons.Card, stringResource(Res.string.payment), paymentLabel(order.payment))
                        Hairline()
                        SuccessRow(Icons.Pin, stringResource(Res.string.deliver_to), order.deliverTo)
                    }
                }
            }
            Spacer(Modifier.weight(1f).heightIn(min = 24.dp))
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).enter(Enter.Rise, 1100),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (order?.canSpin == true) {
                    PrimaryButton(stringResource(Res.string.spin_win), { spinFor = orderId }, Modifier.fillMaxWidth(), leading = Icons.Sparkle)
                }
                PrimaryButton(stringResource(Res.string.continue_shopping), { nav.tab(Tab.Home) }, Modifier.fillMaxWidth(), trailing = Icons.ArrowRight)
                SoftButton(stringResource(Res.string.view_my_orders), { nav.replace(OrdersRoute) }, Modifier.fillMaxWidth(), leading = Icons.Receipt, height = 52.dp)
            }
        }
        ConfettiBurst(Modifier.fillMaxSize())
        SpinSheet(spinFor) { spinFor = null }
    }
}

@Composable
private fun SuccessRow(icon: IconSpec, label: String, value: String, red: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconTile(
            icon, size = 36.dp,
            bg = if (red) Palette.RedTint else Palette.BlueTint,
            fg = if (red) Palette.RedDeep else Palette.Blue,
        )
        Txt(label, ui(14f, 600, Palette.Slate), Modifier.weight(1f), maxLines = 1, fit = true)
        Txt(value, ui(15f, 800, if (red) Palette.RedDeep else Palette.Ink), Modifier.widthIn(max = 190.dp), align = TextAlign.End, fit = true)
    }
}

@Composable
private fun paymentLabel(method: PaymentMethod): String = stringResource(
    when (method) {
        PaymentMethod.CashOnDelivery -> Res.string.cash_on_delivery
        PaymentMethod.Credit -> Res.string.credit
    },
)

/** Puts an order's items back in the bag, then opens the bag or explains why nothing was added. */
@Composable
private fun rememberReorder(onNothing: (String) -> Unit): (Order) -> Unit {
    val store = LocalStore.current
    val nav = LocalNav.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    return { order ->
        if (!busy) {
            busy = true
            scope.launch {
                try {
                    if (store.reorder(order) > 0) nav.tab(Tab.Cart) else onNothing(getString(Res.string.reorder_none))
                } finally {
                    busy = false
                }
            }
        }
    }
}

// =============================================================================================
// My orders
// =============================================================================================

/**
 * My orders. [asTab] shows it as the Orders tab under the glass bar: a big title instead of a back
 * bar, and room at the bottom for the bar.
 */
@Composable
fun OrdersScreen(asTab: Boolean = false) {
    if (!asTab) SystemBarIcons(light = false)
    val nav = LocalNav.current
    val store = LocalStore.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val ordersResource = rememberResource("orders", cacheKey = "orders", refreshKey = store.dataVersion, pollMs = 8_000, alwaysFresh = true) {
        store.api.orders()
    }
    val allOrders = ordersResource.value.orEmpty()
    val active = allOrders.filter { it.status.isActive }
    val delivered = allOrders.filter { it.status == OrderStatus.Delivered }
    val cancelled = allOrders.filter { it.status == OrderStatus.Cancelled }
    val showActive = tab == 0 || tab == 1
    val showDelivered = tab == 0 || tab == 2
    val showCancelled = tab == 0 || tab == 3
    // Newest first, whatever order the server sends.
    val past = ((if (showDelivered) delivered else emptyList()) + (if (showCancelled) cancelled else emptyList()))
        .sortedByDescending { it.placedAt }
    var toast by remember { mutableStateOf<String?>(null) }
    val reorder = rememberReorder { toast = it }

    ScreenSurface {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = headerTop(),
                bottom = if (asTab) tabBarClearance() else 40.dp + navBarBottom(),
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item("bar") {
                if (asTab) TabTitle(stringResource(Res.string.my_orders), Modifier.height(44.dp).enter(Enter.Rise, 40))
                else TopBar(stringResource(Res.string.my_orders), nav::back)
            }
            item("filter") {
                Segmented(
                    listOf(
                        stringResource(Res.string.filter_all), stringResource(Res.string.filter_active),
                        stringResource(Res.string.filter_delivered), stringResource(Res.string.filter_cancelled),
                    ),
                    tab, { tab = it },
                    Modifier.enter(Enter.Rise, 120), fontSize = 13f,
                )
            }
            when (val state = ordersResource.state) {
                is Load.Loading -> {
                    items(3) { RowSkeleton(height = 110.dp) }
                }
                is Load.Failed -> {
                    item("error") {
                        ErrorState(state.error, onRetry = { ordersResource.reload() })
                    }
                }
                is Load.Ready -> {
                    if (showActive && active.isNotEmpty()) {
                        items(active.sortedByDescending { it.placedAt }, key = { "a-" + it.id }) { o ->
                            ActiveOrderCard(o, Modifier.animateItem().enter(Enter.Zoom, 200))
                        }
                    }
                    if (tab != 1 && past.isNotEmpty()) {
                        item("pastHead") {
                            Txt(stringResource(Res.string.past_orders), display(19f), Modifier.animateItem().padding(top = 6.dp).enter(Enter.Rise, 500))
                        }
                        items(past, key = { "p-" + it.id }) { o -> PastOrderCard(o, reorder, Modifier.animateItem().enter(Enter.Rise, 560)) }
                    }
                    val nothing = (showActive && active.isEmpty() && tab == 1) || (tab != 1 && past.isEmpty() && (tab != 0 || active.isEmpty())) || allOrders.isEmpty()
                    if (nothing) {
                        item("empty") {
                            MessageState(
                                Icons.Receipt,
                                stringResource(
                                    when (tab) {
                                        1 -> Res.string.orders_empty_active
                                        2 -> Res.string.orders_empty_delivered
                                        3 -> Res.string.orders_empty_cancelled
                                        else -> Res.string.orders_empty_all
                                    },
                                ),
                                "",
                                Modifier.animateItem(),
                                action = if (allOrders.isEmpty()) stringResource(Res.string.start_shopping) else null,
                                onAction = { nav.tab(Tab.Home) },
                            )
                        }
                    }
                }
            }
        }
        Toast(
            toast, { toast = null },
            Modifier.align(Alignment.BottomCenter).padding(bottom = if (asTab) tabBarClearance() else 32.dp + navBarBottom()),
        )
    }
}

@Composable
private fun StatusChip(order: Order, onBlue: Boolean) {
    val label = statusLabel(order.status)
    val icon = when (order.status) {
        OrderStatus.Pending -> null
        OrderStatus.Confirmed -> Icons.Check
        OrderStatus.Packed -> Icons.Kit
        OrderStatus.Shipped -> Icons.Truck
        OrderStatus.Delivered -> Icons.Check
        OrderStatus.Cancelled -> Icons.CloseSmall
    }
    val fg = if (order.status == OrderStatus.Cancelled) Palette.RedDeep else Palette.BlueDeep
    val bg = when {
        onBlue -> Color.White
        order.status == OrderStatus.Cancelled -> Palette.RedTint
        else -> Palette.BlueTint
    }
    Row(
        Modifier.height(if (onBlue) 28.dp else 24.dp)
            .then(if (onBlue) Modifier.shadows(RoundedCornerShape(14.dp), listOf(Elevation(8.dp, 18.dp, (-10).dp, Color(0x99061250)))) else Modifier)
            .background(bg, RoundedCornerShape(if (onBlue) 14.dp else 12.dp)).padding(start = if (onBlue) 10.dp else 8.dp, end = if (onBlue) 12.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (onBlue) 7.dp else 5.dp),
    ) {
        if (icon == null) Box(Modifier.size(8.dp).blinking().background(Palette.Blue, CircleShape))
        else Icon(icon, 13.dp, fg, 2.8f)
        Txt(label, ui(12f, 800, fg))
    }
}

@Composable
private fun ActiveOrderCard(order: Order, modifier: Modifier) {
    val nav = LocalNav.current
    DeepPanel(
        modifier.fillMaxWidth().tap(pressedScale = 0.98f) { nav.go(OrderRoute(order.id)) },
        shadow = listOf(Elevation(26.dp, 44.dp, (-24).dp, Color(0xD91F4FE0))),
        orbs = arrayOf(Orb(210.dp, right = (-84).dp, top = (-150).dp, fill = 0.09f, rim = 0.18f)),
        sweepAlpha = 0.16f, sweepPeriod = 7000, sweepDelay = 2000,
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Txt(
                    stringResource(Res.string.active_order) + " · " + order.number,
                    overline(Color.White).copy(letterSpacing = 0.12f.em), Modifier.weight(1f), maxLines = 1,
                )
                StatusChip(order, onBlue = true)
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Txt(stringResource(Res.string.placed_on, dayLabel(order.placedAt)), display(22f, color = Color.White, lineHeight = 28f))
                    Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Pin, 15.dp, Color.White, 2f)
                        Txt(order.deliverTo, ui(13f, 600, Color.White, 18f), maxLines = 1)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Txt(stringResource(Res.string.total_caps), overline(Color.White))
                    Txt(taka(order.total), display(22f, color = Color.White, lineHeight = 28f))
                }
            }
            Tracker(order.status.step, Modifier.padding(top = 18.dp), baseDelay = 500)
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp)
                    .drawBehind { drawRect(Color.White.copy(alpha = 0.2f), size = Size(size.width, 1.dp.toPx())) }
                    .padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ThumbStack(order, 44.dp, (-12).dp, Color(0xFF2752EC))
                Column(Modifier.weight(1f)) {
                    val count = order.lines.size
                    Txt(pluralStringResource(Res.plurals.items_count, count, count), ui(13f, 700, Color.White, 18f))
                    Txt(order.lines.joinToString(", ") { it.name }, ui(12f, 600, Color.White, 16f), maxLines = 1)
                }
                Box(
                    Modifier.size(36.dp).background(Color.White.copy(alpha = 0.16f), CircleShape).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.ChevronRight, 18.dp, Color.White, 2.4f) }
            }
        }
    }
}

/** Overlapping product thumbnails; [overlap] is negative (how far each tucks under the previous). */
@Composable
private fun ThumbStack(order: Order, size: Dp, overlap: Dp, border: Color) {
    val shown = order.lines.take(3)
    val step = size + overlap
    Box(Modifier.width(size + step * (shown.size - 1)).height(size)) {
        shown.forEachIndexed { i, line ->
            LineThumb(line, size, border, Modifier.offset(x = step * i))
        }
    }
}

private val TrackSteps = listOf(
    Icons.Check to Res.string.step_placed, Icons.Receipt to Res.string.status_confirmed, Icons.Kit to Res.string.status_packed,
    Icons.Truck to Res.string.status_shipped, Icons.Home to Res.string.status_delivered,
)

/** Five-step delivery tracker: the line fills to the current step and the current dot pulses. */
@Composable
private fun Tracker(step: Int, modifier: Modifier, baseDelay: Int) {
    val fill = remember { Animatable(0f) }
    LaunchedEffect(step) {
        kotlinx.coroutines.delay((baseDelay + 300).toLong())
        fill.animateTo(1f, tween(900, easing = Ease.Emphasized))
    }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val track = maxWidth - 58.dp
        Box(Modifier.padding(start = 29.dp, top = 14.dp).width(track).height(3.dp).background(Color.White.copy(alpha = 0.28f), RoundedCornerShape(2.dp)))
        Box(
            Modifier.padding(start = 29.dp, top = 14.dp).width(track * (step / 4f)).height(3.dp)
                .graphicsLayer { scaleX = fill.value; transformOrigin = TransformOrigin(0f, 0.5f) }
                .background(Color.White, RoundedCornerShape(2.dp)),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TrackSteps.forEachIndexed { i, (icon, label) ->
                Column(
                    Modifier.width(58.dp).enter(Enter.Rise, baseDelay + i * 80, 600),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val reached = i <= step
                    Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                        if (i == step && step < 4) PulseRing()
                        Box(
                            Modifier.size(30.dp).then(
                                if (reached) Modifier.background(Color.White, CircleShape)
                                else Modifier.background(Color.White.copy(alpha = 0.14f), CircleShape)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                            ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(if (i < step) Icons.Check else icon, 15.dp, if (reached) Palette.Blue else Color.White, 2.4f)
                        }
                    }
                    Txt(stringResource(label), ui(11f, if (reached) 800 else 600, Color.White, 14f), maxLines = 1, fit = true)
                }
            }
        }
    }
}

@Composable
private fun PulseRing() {
    val t = rememberInfiniteTransition(label = "pulse")
    val p by t.animateFloat(
        0f, 1f,
        infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart, StartOffset(1800)),
        label = "p",
    )
    Box(
        Modifier.size(30.dp).drawBehind {
            val f = (p / 0.7f).coerceAtMost(1f)
            drawCircle(Color.White.copy(alpha = 0.55f * (1f - f)), radius = size.width / 2f + 10.dp.toPx() * f)
        },
    )
}

@Composable
private fun PastOrderCard(order: Order, onReorder: (Order) -> Unit, modifier: Modifier) {
    val nav = LocalNav.current
    Column(
        modifier.fillMaxWidth().tap(pressedScale = 0.98f) { nav.go(OrderRoute(order.id)) }
            .card(RoundedCornerShape(24.dp)).padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ThumbStack(order, 52.dp, (-16).dp, Color.White)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                StatusChip(order, onBlue = false)
                Txt(order.number, ui(13f, 800, Palette.Ink, 18f), maxLines = 1)
                val items = order.lines.size
                Txt(
                    stringResource(Res.string.placed_on, dayLabel(order.placedAt)) + " · " + pluralStringResource(Res.plurals.items_count, items, items),
                    ui(13f, 600, Palette.Slate, 18f),
                )
            }
            Txt(taka(order.total), display(17f, lineHeight = 22f), Modifier.align(Alignment.Top))
        }
        Hairline(Modifier.padding(top = 12.dp), Color(0x120A1033))
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            val first = order.lines.firstOrNull()?.name.orEmpty()
            Txt(
                if (order.lines.size > 1) stringResource(Res.string.and_more, first, order.lines.size - 1) else first,
                ui(13f, 600, Palette.Body, 18f), Modifier.weight(1f), maxLines = 1,
            )
            SoftButton(
                stringResource(Res.string.reorder), { onReorder(order) }, tone = ButtonTone.Tint,
                leading = Icons.Reorder, height = 44.dp, fontSize = 13f, horizontalPadding = 16.dp,
            )
        }
    }
}

// =============================================================================================
// Order details
// =============================================================================================

@Composable
fun OrderDetailsScreen(orderId: String) {
    SystemBarIcons(light = false)
    val nav = LocalNav.current
    val store = LocalStore.current
    val orderResource = rememberResource("order_details", orderId, cacheKey = store.orderCacheKey(orderId), refreshKey = store.dataVersion, pollMs = 8_000, alwaysFresh = true) {
        store.api.order(orderId)
    }
    val order = orderResource.value
    var toast by remember { mutableStateOf<String?>(null) }
    val reorder = rememberReorder { toast = it }
    val title = stringResource(Res.string.order_details)
    var spinFor by remember { mutableStateOf<String?>(null) }
    var confirmCancel by remember { mutableStateOf(false) }
    var cancelBusy by remember { mutableStateOf(false) }
    var cancelError by remember { mutableStateOf<Throwable?>(null) }
    val scope = rememberCoroutineScope()

    ScreenSurface {
        if (order == null) {
            when (val state = orderResource.state) {
                is Load.Failed -> {
                    Column(Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = headerTop())) {
                        TopBar(title, nav::back)
                        ErrorState(state.error, onRetry = { orderResource.reload() })
                    }
                }
                else -> {
                    Column(
                        Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = headerTop()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        TopBar(title, nav::back)
                        Bone(null, 180.dp, radius = 24.dp)
                        RowSkeleton()
                        RowSkeleton()
                    }
                }
            }
            return@ScreenSurface
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = headerTop(), bottom = 28.dp + navBarBottom()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item("bar") { TopBar(title, nav::back) }
            item("status") {
                DeepPanel(
                    Modifier.fillMaxWidth().enter(Enter.Zoom, 100),
                    shadow = listOf(Elevation(26.dp, 44.dp, (-24).dp, Color(0xD91F4FE0))),
                    orbs = arrayOf(Orb(210.dp, right = (-84).dp, top = (-150).dp, fill = 0.09f, rim = 0.18f)),
                    sweepAlpha = 0.16f, sweepPeriod = 7000, sweepDelay = 2000,
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Txt(
                                stringResource(Res.string.order_status),
                                overline(Color.White).copy(letterSpacing = 0.14f.em), Modifier.weight(1f), maxLines = 1,
                            )
                            StatusChip(order, onBlue = true)
                        }
                        Txt(
                            stringResource(Res.string.placed_on, dayLabel(order.placedAt)) + " · " + clockTime(order.placedAt),
                            display(22f, color = Color.White, lineHeight = 28f), Modifier.padding(top = 10.dp),
                        )
                        Txt(stringResource(Res.string.notif_order_title, order.number), ui(14f, 800, Color.White, 20f), Modifier.padding(top = 2.dp))
                        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Pin, 15.dp, Color.White, 2f)
                            Txt(order.deliverTo, ui(13f, 600, Color.White, 18f))
                        }
                        Row(Modifier.padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Truck, 15.dp, Color.White, 2f)
                            Txt(
                                stringResource(if (order.express) Res.string.delivery_express else Res.string.delivery_standard) + " · " + paymentLabel(order.payment),
                                ui(13f, 600, Color.White, 18f),
                            )
                        }
                        if (order.status == OrderStatus.Cancelled) {
                            Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Ban, 18.dp, Color.White, 2.2f)
                                Txt(stringResource(Res.string.order_cancelled_note), ui(14f, 700, Color.White))
                            }
                        } else {
                            Tracker(order.status.step, Modifier.padding(top = 16.dp), baseDelay = 400)
                        }
                    }
                }
            }
            item("items") {
                Column(Modifier.fillMaxWidth().enter(Enter.Rise, 200).card(RoundedCornerShape(24.dp)).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Txt(stringResource(Res.string.items), display(17f, lineHeight = 24f), Modifier.weight(1f))
                        val count = order.lines.size
                        Box(Modifier.height(24.dp).background(Palette.BlueTint, RoundedCornerShape(12.dp)).padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Txt(pluralStringResource(Res.plurals.items_count, count, count), ui(12f, 800, Palette.BlueDeep))
                        }
                    }
                    order.lines.forEachIndexed { i, line ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LineThumb(line, 52.dp)
                            Column(Modifier.weight(1f)) {
                                Txt(line.name, ui(14f, 700, Palette.Ink, 19f), maxLines = 1)
                                Txt(stringResource(Res.string.qty_times, line.qty, taka(line.price)), ui(13f, 600, Palette.Slate, 18f), Modifier.padding(top = 2.dp))
                            }
                            Txt(taka(line.total), display(15f, lineHeight = 20f, tracking = -0.01f))
                        }
                        if (i < order.lines.lastIndex) Hairline()
                    }
                }
            }
            item("totals") {
                Column(Modifier.fillMaxWidth().enter(Enter.Rise, 280).glass(RoundedCornerShape(24.dp)).padding(horizontal = 16.dp, vertical = 12.dp)) {
                    SummaryRow(stringResource(Res.string.subtotal_mrp), taka(order.mrpTotal))
                    SummaryRow(stringResource(Res.string.discount), "\u2212" + taka(order.mrpTotal - order.linesTotal), Palette.RedDeep, 800)
                    if (order.discount > 0) SummaryRow(stringResource(Res.string.order_discount), "\u2212" + taka(order.discount), Palette.RedDeep, 800)
                    if (order.express) SummaryRow(stringResource(Res.string.delivery_option), stringResource(Res.string.delivery_express))
                    if (order.deliveryCharge > 0) SummaryRow(stringResource(Res.string.delivery_charge), taka(order.deliveryCharge))
                    SummaryRow(stringResource(Res.string.payment), paymentLabel(order.payment))
                    Hairline(Modifier.padding(top = 6.dp), Color(0x140A1033))
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Txt(stringResource(Res.string.total), ui(15f, 800), Modifier.weight(1f))
                        Txt(taka(order.total), display(21f, lineHeight = 28f))
                    }
                }
            }
            order.prize?.let { prize ->
                item("prize") {
                    Row(
                        Modifier.fillMaxWidth().enter(Enter.Rise, 300).glass(RoundedCornerShape(24.dp)).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconTile(Icons.Sparkle)
                        Txt(stringResource(Res.string.prize_won, prize), ui(14.5f, 800, Palette.Ink, 20f), Modifier.weight(1f))
                    }
                }
            }
            if (order.canSpin) {
                item("spin") {
                    PrimaryButton(
                        stringResource(Res.string.spin_win), { spinFor = order.id }, Modifier.fillMaxWidth().enter(Enter.Rise, 310),
                        leading = Icons.Sparkle,
                    )
                }
            }
            if (order.cancelRequest == "requested") {
                item("cancelNote") {
                    Row(
                        Modifier.fillMaxWidth().enter(Enter.Rise, 320).glass(RoundedCornerShape(24.dp)).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconTile(Icons.Clock)
                        Txt(stringResource(Res.string.cancel_requested), ui(14f, 700, Palette.Body, 19f), Modifier.weight(1f))
                    }
                }
            } else if (order.canCancel) {
                item("cancel") {
                    Column(Modifier.fillMaxWidth().enter(Enter.Rise, 320), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        cancelError?.let { ErrorLine(errorMessage(it)) }
                        SoftButton(
                            stringResource(if (confirmCancel) Res.string.cancel_order_confirm else Res.string.cancel_order),
                            {
                                if (!confirmCancel) {
                                    confirmCancel = true
                                } else if (!cancelBusy) {
                                    cancelBusy = true
                                    cancelError = null
                                    scope.launch {
                                        try {
                                            val updated = store.api.requestCancel(order.id)
                                            orderResource.update { updated }
                                            store.refreshData()
                                        } catch (e: kotlinx.coroutines.CancellationException) {
                                            throw e
                                        } catch (e: Throwable) {
                                            cancelError = e
                                        } finally {
                                            cancelBusy = false
                                            confirmCancel = false
                                        }
                                    }
                                }
                            },
                            Modifier.fillMaxWidth(), tone = ButtonTone.Danger, leading = Icons.Ban, height = 52.dp,
                        )
                    }
                }
            }
            if (!order.status.isActive) {
                item("reorder") {
                    PrimaryButton(
                        stringResource(Res.string.reorder), { reorder(order) }, Modifier.fillMaxWidth().enter(Enter.Rise, 320),
                        leading = Icons.Reorder,
                    )
                }
            }
            item("help") {
                Row(
                    Modifier.fillMaxWidth().enter(Enter.Rise, 340).glass(RoundedCornerShape(24.dp))
                        .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(Icons.Headset)
                    Txt(stringResource(Res.string.need_help_order), ui(14f, 700, Palette.Body, 19f), Modifier.weight(1f))
                    SoftButton(
                        stringResource(Res.string.contact_us), { nav.go(ContactRoute) }, tone = ButtonTone.White,
                        height = 44.dp, fontSize = 14f, horizontalPadding = 16.dp,
                    )
                }
            }
        }
        Toast(toast, { toast = null }, Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp + navBarBottom()))
        SpinSheet(spinFor) { spinFor = null }
    }
}
