package com.medget.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.medget.LocalNav
import com.medget.OrderSuccessRoute
import com.medget.UpdateProfileRoute
import com.medget.data.LocalStore
import com.medget.data.PaymentMethod
import com.medget.design.Brand as BrandMark
import com.medget.design.ErrorLine
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.IconSpec
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.Overline
import com.medget.design.Palette
import com.medget.design.ProductTile
import com.medget.design.RollingNumber
import com.medget.design.SlideToConfirm
import com.medget.design.SummaryRow
import com.medget.design.TextLink
import com.medget.design.Txt
import com.medget.design.card
import com.medget.design.display
import com.medget.design.errorMessage
import com.medget.design.navBarBottom
import com.medget.design.overline
import com.medget.design.taka
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.slide_to_order
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.slide_to_order_hint
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.add_address
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.cash_on_delivery
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.cash_on_delivery_body
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.change
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.checkout
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.credit
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.credit_body
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.deliver_to
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.error_need_address
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.items_count
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_total
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.payment_method
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.placing_order
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.review_order
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.subtotal_mrp
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import com.medget.resources.order_discount
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.delivery_charge
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// The review-and-place-order sheet.
// ------------------------------------------------------------------------------- Checkout

/** Review sheet: items, delivery address, payment method, then Place Order. */
@Composable
fun BoxScope.CheckoutSheet() {
    val store = LocalStore.current
    val nav = LocalNav.current
    val scope = rememberCoroutineScope()
    var payment by remember { mutableStateOf(PaymentMethod.CashOnDelivery) }
    var placing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<Throwable?>(null) }
    var needAddress by remember { mutableStateOf(false) }
    var slideReset by remember { mutableIntStateOf(0) }
    val visible = store.checkoutOpen && store.cart.isNotEmpty()
    LaunchedEffect(visible) {
        if (visible) {
            error = null
            needAddress = false
            slideReset++
        }
    }
    val close = { if (!placing) store.checkoutOpen = false }

    Sheet(visible, close, stringResource(Res.string.review_order)) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Items
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                    store.cart.take(4).forEach { line ->
                        ProductTile(
                            line.product, 34.dp,
                            Modifier.size(48.dp).border(2.dp, Color.White, RoundedCornerShape(14.dp)),
                            radius = 14.dp,
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    Txt(pluralStringResource(Res.plurals.items_count, store.cart.size, store.cart.size), ui(15f, 800, Palette.Ink, 20f))
                    Txt(
                        store.cart.joinToString { it.product.name }, ui(12.5f, 600, Palette.Slate, 17f), maxLines = 1,
                    )
                }
            }
            // Address
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Overline(stringResource(Res.string.deliver_to), Modifier.weight(1f))
                    TextLink(stringResource(Res.string.change), { store.checkoutOpen = false; nav.go(UpdateProfileRoute) }, size = 13f)
                }
                val address = addressLine(store.profile)
                Row(
                    Modifier.fillMaxWidth().background(Palette.Mist, RoundedCornerShape(18.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(Icons.Pin, bg = Color.White)
                    Column(Modifier.weight(1f)) {
                        Txt(store.profile.shop.ifBlank { store.profile.phone }, ui(14.5f, 800, Palette.Ink, 20f), maxLines = 1)
                        Txt(
                            address.ifEmpty { stringResource(Res.string.add_address) },
                            ui(12.5f, 600, if (address.isEmpty()) Palette.RedDeep else Palette.Slate, 17f), maxLines = 2,
                        )
                    }
                }
            }
            // Payment
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Overline(stringResource(Res.string.payment_method))
                PaymentOption(
                    Icons.Cash, stringResource(Res.string.cash_on_delivery), stringResource(Res.string.cash_on_delivery_body),
                    payment == PaymentMethod.CashOnDelivery,
                ) { payment = PaymentMethod.CashOnDelivery }
                PaymentOption(
                    Icons.Card, stringResource(Res.string.credit), stringResource(Res.string.credit_body),
                    payment == PaymentMethod.Credit,
                ) { payment = PaymentMethod.Credit }
            }
            // Totals
            Column {
                val save = store.cartMrp - store.cartTotal
                SummaryRow(stringResource(Res.string.subtotal_mrp), taka(store.cartMrp))
                if (save > 0) SummaryRow(stringResource(Res.string.discount), "−" + taka(save), Palette.RedDeep, 800)
                if (store.orderDiscount > 0) SummaryRow(stringResource(Res.string.order_discount), "\u2212" + taka(store.orderDiscount), Palette.RedDeep, 800)
                store.deliveryCharge?.let { SummaryRow(stringResource(Res.string.delivery_charge), if (it == 0) stringResource(Res.string.delivery_free) else taka(it), Palette.Slate, 600) }
                Hairline(Modifier.padding(vertical = 6.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Txt(stringResource(Res.string.order_total), ui(15f, 800, Palette.Ink), Modifier.weight(1f))
                    RollingNumber(store.payable, display(22f, lineHeight = 28f), format = ::taka)
                }
            }
            if (needAddress) ErrorLine(stringResource(Res.string.error_need_address))
            error?.let { ErrorLine(errorMessage(it)) }
        }
        Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp + navBarBottom())) {
            // Slide to place the order; a missing address or a failed order sends the thumb back.
            SlideToConfirm(
                stringResource(if (placing) Res.string.placing_order else Res.string.slide_to_order),
                stringResource(Res.string.slide_to_order_hint, taka(store.payable)),
                {
                    error = null
                    needAddress = addressLine(store.profile).isEmpty()
                    if (needAddress) {
                        slideReset++
                        return@SlideToConfirm
                    }
                    placing = true
                    scope.launch {
                        try {
                            val order = store.placeOrder(payment)
                            store.checkoutOpen = false
                            nav.go(OrderSuccessRoute(order.id))
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Throwable) {
                            error = e
                            slideReset++
                        } finally {
                            placing = false
                        }
                    }
                },
                Modifier.fillMaxWidth(),
                resetKey = slideReset,
                busy = placing,
            )
        }
    }
}

@Composable
private fun PaymentOption(icon: IconSpec, title: String, body: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    val rim by animateColorAsState(if (selected) Palette.Blue else Color(0x140A1033), tween(220), label = "rim")
    val dot by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.5f, stiffness = 600f), label = "dot")
    Row(
        Modifier.fillMaxWidth().tap(pressedScale = 0.98f, haptic = true, onClick = onClick)
            .background(if (selected) Palette.BlueTint else Color.White, shape)
            .border(if (selected) 1.5.dp else 1.dp, rim, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconTile(icon, bg = if (selected) Color.White else Palette.BlueTint)
        Column(Modifier.weight(1f)) {
            Txt(title, ui(14.5f, 800, Palette.Ink, 20f), maxLines = 1, fit = true)
            Txt(body, ui(12.5f, 600, Palette.Slate, 17f))
        }
        Box(
            Modifier.size(22.dp).border(2.dp, rim, CircleShape).padding(5.dp)
                .graphicsLayer { scaleX = dot; scaleY = dot }
                .background(Palette.Blue, CircleShape),
        )
    }
}
