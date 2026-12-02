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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.medget.design.card
import com.medget.design.glass
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import com.medget.design.display
import com.medget.design.errorMessage
import com.medget.design.navBarBottom
import com.medget.design.taka
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.design.InputField
import com.medget.resources.address_other_placeholder
import com.medget.resources.address_other_hint
import com.medget.resources.address_saved
import com.medget.resources.address_other
import com.medget.resources.error_rx
import com.medget.resources.rx_confirm
import com.medget.resources.rx_notice
import com.medget.resources.delivery_express
import com.medget.resources.delivery_express_body
import com.medget.resources.delivery_option
import com.medget.resources.delivery_standard
import com.medget.resources.delivery_standard_body
import com.medget.resources.delivery_charge
import com.medget.resources.delivery_free
import com.medget.resources.order_discount
import com.medget.resources.slide_to_order
import com.medget.resources.slide_to_order_hint
import com.medget.resources.add_address
import com.medget.resources.cash_on_delivery
import com.medget.resources.cash_on_delivery_body
import com.medget.resources.change
import com.medget.resources.checkout
import com.medget.resources.credit
import com.medget.resources.credit_body
import com.medget.resources.deliver_to
import com.medget.resources.discount
import com.medget.resources.error_need_address
import com.medget.resources.items_count
import com.medget.resources.items_more
import com.medget.resources.order_total
import com.medget.resources.payment_method
import com.medget.resources.placing_order
import com.medget.resources.review_order
import com.medget.resources.subtotal_mrp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import com.medget.design.overline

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
    var rxError by remember { mutableStateOf(false) }
    var slideReset by remember { mutableIntStateOf(0) }
    val visible = store.checkoutOpen && store.cart.isNotEmpty()
    LaunchedEffect(visible) {
        if (visible) {
            error = null
            needAddress = false
            rxError = false
            slideReset++
        }
    }
    // Re-price when the delivery speed changes.
    LaunchedEffect(store.express, visible) { if (visible) store.refreshQuote() }
    val close = { if (!placing) store.checkoutOpen = false }

    Sheet(visible, close, stringResource(Res.string.review_order)) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Items card (ui.md 2.8): white, 24 corner, rows 34 high with 14 text, "+ N more" 30 high.
            Column(Modifier.fillMaxWidth().card(RoundedCornerShape(24.dp)).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)) {
                store.cart.take(4).forEach { line ->
                    Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Txt(line.product.name, ui(14f, 700, Palette.Ink), Modifier.weight(1f), maxLines = 1)
                        Txt("${line.qty} × ${taka(line.product.price)}", ui(14f, 600, Palette.Slate), maxLines = 1)
                    }
                }
                if (store.cart.size > 4) {
                    Row(Modifier.fillMaxWidth().height(30.dp), verticalAlignment = Alignment.CenterVertically) {
                        Txt(stringResource(Res.string.items_more, store.cart.size - 4), ui(14f, 800, Palette.BlueDeep))
                    }
                }
            }
            // Address card (ui.md 2.8): glass, 24 corner, padding 14/12/6/12, a 40 tile and a "Change" link.
            // "Change" sends this one order somewhere else; the saved profile address is never touched here.
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Overline(stringResource(Res.string.deliver_to))
                val oneOff = store.orderAddress != null
                val address = if (oneOff) store.deliverTo else addressLine(store.profile)
                Row(
                    Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(start = 14.dp, top = 12.dp, end = 6.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconTile(Icons.Pin, bg = Color.White)
                    Column(Modifier.weight(1f)) {
                        Txt(store.profile.shop.ifBlank { store.profile.phone }, ui(15f, 800, Palette.Ink, 20f), maxLines = 1)
                        Txt(
                            address.ifEmpty { stringResource(Res.string.add_address) },
                            ui(13f, 600, if (address.isEmpty()) Palette.RedDeep else Palette.Slate, 18f), maxLines = 2,
                        )
                    }
                    TextLink(
                        stringResource(if (oneOff) Res.string.address_saved else Res.string.change),
                        { store.orderAddress = if (oneOff) null else ""; needAddress = false },
                        size = 13f,
                    )
                }
                if (oneOff) {
                    InputField(
                        store.orderAddress.orEmpty(), { store.orderAddress = it; needAddress = false }, Icons.Pin,
                        stringResource(Res.string.address_other_placeholder), multilineHeight = 96.dp,
                        label = stringResource(Res.string.address_other),
                    )
                    Txt(stringResource(Res.string.address_other_hint), ui(12.5f, 600, Palette.Slate, 17f))
                }
            }
            // Delivery speed: each option shows what it costs for this bag (the area's standard or express charge).
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Overline(stringResource(Res.string.delivery_option))
                val free = stringResource(Res.string.delivery_free)
                PaymentOption(
                    Icons.Truck, stringResource(Res.string.delivery_standard), stringResource(Res.string.delivery_standard_body), !store.express,
                    price = store.standardCharge?.let { if (it == 0) free else taka(it) },
                ) { store.express = false }
                PaymentOption(
                    Icons.Bolt, stringResource(Res.string.delivery_express), stringResource(Res.string.delivery_express_body), store.express,
                    price = store.expressCharge?.let { if (it == 0) free else taka(it) },
                ) { store.express = true }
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
            // Prescription medicine in the bag: the pharmacy confirms it will show the prescription on delivery.
            if (store.needsPrescription) {
                Column(
                    Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Info, 18.dp, Palette.BlueDeep, 2.2f)
                        Txt(stringResource(Res.string.rx_notice), ui(13.5f, 600, Palette.Ink, 19f), Modifier.weight(1f))
                    }
                    val ok = store.prescriptionOk
                    val rim by animateColorAsState(if (ok) Palette.Blue else Color(0xFFC9D2E6), tween(180), label = "rx")
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 44.dp)
                            .tap(pressedScale = 0.98f, haptic = true) { store.prescriptionOk = !ok; if (!ok) rxError = false }
                            .semantics(mergeDescendants = true) { role = Role.Checkbox; this.selected = ok },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            Modifier.size(24.dp).background(if (ok) Palette.Blue else Color.White, RoundedCornerShape(8.dp))
                                .border(1.5.dp, rim, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) { if (ok) Icon(Icons.Check, 16.dp, Color.White, 2.8f) }
                        Txt(stringResource(Res.string.rx_confirm), ui(14f, 700, Palette.Ink, 19f), Modifier.weight(1f))
                    }
                    if (rxError) ErrorLine(stringResource(Res.string.error_rx))
                }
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
                    needAddress = (if (store.orderAddress != null) store.deliverTo else addressLine(store.profile)).isEmpty()
                    rxError = store.needsPrescription && !store.prescriptionOk
                    if (needAddress || rxError) {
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
private fun PaymentOption(icon: IconSpec, title: String, body: String, selected: Boolean, price: String? = null, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    val rim by animateColorAsState(if (selected) Palette.Blue else Color(0xFFE3E8F4), tween(220), label = "rim")
    val dot by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.5f, stiffness = 600f), label = "dot")
    Row(
        Modifier.fillMaxWidth().tap(pressedScale = 0.98f, haptic = true, onClick = onClick)
            .semantics(mergeDescendants = true) { role = Role.RadioButton; this.selected = selected }
            .background(if (selected) Palette.BlueTint else Color.White, shape)
            .border(1.5.dp, rim, shape)
            .heightIn(min = 60.dp)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconTile(icon, size = 36.dp, bg = if (selected) Color.White else Palette.BlueTint, iconSize = 18.dp)
        Column(Modifier.weight(1f)) {
            Txt(title, ui(15f, 800, Palette.Ink, 20f), maxLines = 1, fit = true)
            Txt(body, ui(13f, 600, Palette.Slate, 18f))
        }
        if (price != null) Txt(price, ui(14f, 800, if (selected) Palette.BlueDeep else Palette.Ink), maxLines = 1)
        Box(
            Modifier.size(22.dp).border(2.dp, rim, CircleShape).padding(5.dp)
                .graphicsLayer { scaleX = dot; scaleY = dot }
                .background(Palette.Blue, CircleShape),
        )
    }
}
