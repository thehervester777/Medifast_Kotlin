package com.medget.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.min
import com.medget.LocalNav
import com.medget.UpdateProfileRoute
import com.medget.artKey
import com.medget.data.CartLine
import com.medget.data.LocalStore
import com.medget.data.Tab
import com.medget.design.Art
import com.medget.design.ArtImage
import com.medget.design.BagArt
import com.medget.design.Brand as BrandMark
import com.medget.design.CircleButton
import com.medget.design.DeepPanel
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.FillOrScrollColumn
import com.medget.design.Grad
import com.medget.design.Icon
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.Orb
import com.medget.design.Overline
import com.medget.design.Palette
import com.medget.design.PrimaryButton
import com.medget.design.ProductTile
import com.medget.design.RollingNumber
import com.medget.design.ScreenSurface
import com.medget.design.Shadows
import com.medget.design.Stepper
import com.medget.design.SummaryRow
import com.medget.design.TintChip
import com.medget.design.Txt
import com.medget.design.byHeight
import com.medget.design.card
import com.medget.design.display
import com.medget.design.enter
import com.medget.design.floating
import com.medget.design.glass
import com.medget.design.headerTop
import com.medget.design.navBarBottom
import com.medget.design.overline
import com.medget.design.shadows
import com.medget.design.spinning
import com.medget.design.taka
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.add_address
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.calculated_at_checkout
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.cart_empty_body
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.cart_empty_title
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.checkout
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.deliver_to
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_charge
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.items_count
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.my_bag
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.start_shopping
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.subtotal_mrp
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.total_caps
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.you_save
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import com.medget.resources.order_discount
import com.medget.resources.add_more_for_offer
import com.medget.resources.delivery_free
import com.medget.resources.add_more_for_offer
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

// The bag: lines, delivery address, summary and the checkout bar.
// =============================================================================================
// Cart
// =============================================================================================

@Composable
fun CartTab() {
    val store = LocalStore.current
    val lines = store.cart
    val empty = lines.isEmpty()
    // The server prices the bag (offers, delivery to this pharmacy area); ask again after every change.
    LaunchedEffect(lines.map { it.product.id to it.qty }) { store.refreshQuote() }
    ScreenSurface {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = headerTop(), bottom = 120.dp + navBarBottom()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item("head") {
                // The tab bar steps away in the bag, so back to where it was opened from is up here.
                Row(
                    Modifier.fillMaxWidth().height(44.dp).padding(bottom = 2.dp).enter(Enter.Rise, 40),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    CircleButton(Icons.Back, { store.showTab(store.cartFrom) })
                    Txt(stringResource(Res.string.my_bag), display(28f, lineHeight = 34f, tracking = -0.03f), Modifier.weight(1f))
                    Box(
                        Modifier.height(32.dp).glass(RoundedCornerShape(16.dp)).padding(horizontal = 14.dp).enter(Enter.Rise, 100),
                        contentAlignment = Alignment.Center,
                    ) {
                        Txt(
                            pluralStringResource(Res.plurals.items_count, lines.size, lines.size),
                            ui(13f, 800, if (empty) Palette.Slate else Palette.BlueDeep),
                        )
                    }
                }
            }
            items(lines, key = { it.product.id }) { line ->
                CartLineCard(line, Modifier.animateItem().enter(Enter.Rise, 120))
            }
            if (!empty) {
                item("address") { DeliveryCard(Modifier.animateItem().enter(Enter.Rise, 260)) }
                item("summary") { CartSummary(Modifier.animateItem().enter(Enter.Rise, 320)) }
            }
        }

        // Centred in the space between the title and the tab bar; scrolls on very short screens.
        AnimatedVisibility(empty, Modifier.fillMaxSize(), enter = fadeIn(tween(400)), exit = fadeOut(tween(200))) {
            FillOrScrollColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = headerTop() + 56.dp, bottom = 40.dp + navBarBottom()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { EmptyCart(Modifier) }
        }

        AnimatedVisibility(
            !empty,
            Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom()),
            enter = slideInVertically(tween(500, easing = Ease.Emphasized)) { it } + fadeIn(),
            exit = slideOutVertically(tween(320, easing = Ease.Emphasized)) { it } + fadeOut(),
        ) {
            CheckoutBar(store.payable) { store.checkoutOpen = true }
        }
    }
}

@Composable
private fun CartLineCard(line: CartLine, modifier: Modifier) {
    val store = LocalStore.current
    val nav = LocalNav.current
    val p = line.product
    Row(
        modifier.fillMaxWidth().card(RoundedCornerShape(24.dp)).padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProductTile(
            p, 70.dp,
            Modifier.size(92.dp).tap(pressedScale = 0.95f) { nav.product(p, "cart") },
            sharedKey = artKey("cart", p.id),
        )
        Column(Modifier.weight(1f).heightIn(min = 92.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f).padding(top = 2.dp)) {
                    Txt(p.name, ui(15f, 800, Palette.Ink, 20f, -0.01f), maxLines = 2)
                    Txt(p.company, ui(12f, 600, Palette.Slate, 16f), Modifier.padding(top = 2.dp), maxLines = 1)
                }
                Box(
                    Modifier.offset(x = 6.dp, y = (-6).dp).size(44.dp).tap(pressedScale = 0.88f, haptic = true) { store.remove(p.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.size(34.dp).glass(CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Trash, 17.dp, Palette.Slate, 1.9f)
                    }
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Stepper(line.qty, { store.setQty(p, (line.qty - 1).coerceAtLeast(1)) }, { store.add(p) })
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    RollingNumber(p.price * line.qty, display(17f, lineHeight = 22f), format = ::taka)
                    Txt(taka(p.mrp * line.qty), ui(12f, 600, Palette.Slate, 16f), strike = true)
                }
            }
        }
    }
}

internal fun addressLine(profile: com.medget.data.Profile): String =
    listOf(profile.address, profile.area, profile.district).filter { it.isNotBlank() }.distinct().joinToString(", ")

/** Where the order goes, taken from the profile. Tapping it opens Update Profile. */
@Composable
private fun DeliveryCard(modifier: Modifier) {
    val store = LocalStore.current
    val nav = LocalNav.current
    val profile = store.profile
    val address = addressLine(profile)
    Row(
        modifier.fillMaxWidth().tap(pressedScale = 0.98f) { nav.go(UpdateProfileRoute) }
            .card(RoundedCornerShape(24.dp)).padding(start = 12.dp, end = 10.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        IconTile(Icons.Pin, size = 44.dp, radius = 14.dp, iconSize = 21.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Overline(stringResource(Res.string.deliver_to))
            if (address.isEmpty()) {
                Txt(stringResource(Res.string.add_address), ui(14.5f, 800, Palette.BlueDeep, 20f))
            } else {
                Txt(profile.shop, ui(14.5f, 800, Palette.Ink, 20f), maxLines = 1)
                Txt(address, ui(12.5f, 600, Palette.Slate, 17f), maxLines = 2)
            }
        }
        Icon(Icons.ChevronRight, 18.dp, Palette.Chevron, 2.2f)
    }
}

@Composable
private fun CartSummary(modifier: Modifier) {
    val store = LocalStore.current
    val mrp = store.cartMrp
    val save = mrp - store.cartTotal + store.orderDiscount
    Column(modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 10.dp)) {
        if (save > 0) TintChip(stringResource(Res.string.you_save, taka(save)), Icons.Tag, fontSize = 12.5f)
        Column(Modifier.padding(top = 8.dp)) {
            SummaryRow(stringResource(Res.string.subtotal_mrp), taka(mrp))
            SummaryRow(stringResource(Res.string.discount), "\u2212" + taka(mrp - store.cartTotal), Palette.RedDeep, 800)
            if (store.orderDiscount > 0) SummaryRow(stringResource(Res.string.order_discount), "\u2212" + taka(store.orderDiscount), Palette.RedDeep, 800)
            val delivery = store.deliveryCharge
            SummaryRow(
                stringResource(Res.string.delivery_charge),
                when {
                    delivery == null -> stringResource(Res.string.calculated_at_checkout)
                    delivery == 0 -> stringResource(Res.string.delivery_free)
                    else -> taka(delivery)
                },
                Palette.Slate, 600,
            )
        }
        store.nextOffer?.let {
            TintChip(stringResource(Res.string.add_more_for_offer, taka(it.needed), (if (it.percent % 1.0 == 0.0) it.percent.toInt().toString() else it.percent.toString()) + "%"), Icons.Tag, fontSize = 12.5f)
        }
    }
}

@Composable
private fun CheckoutBar(total: Int, onCheckout: () -> Unit) {
    DeepPanel(
        Modifier.fillMaxWidth().height(76.dp),
        radius = 30.dp,
        shadow = listOf(Elevation(24.dp, 40.dp, (-20).dp, Color(0xD91F4FE0))),
        orbs = arrayOf(Orb(180.dp, right = (-40).dp, top = (-70).dp, fill = 0.10f, rim = 0.18f)),
        sweepAlpha = 0f,
    ) {
        Row(Modifier.fillMaxSize().padding(start = 22.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Txt(stringResource(Res.string.total_caps), overline(Color.White).copy(letterSpacing = 0.16f.em))
                RollingNumber(total, display(24f, color = Color.White, lineHeight = 30f, tracking = -0.03f), format = ::taka)
            }
            Row(
                Modifier.height(56.dp).tap(pressedScale = 0.95f, haptic = true, onClick = onCheckout)
                    .shadows(RoundedCornerShape(28.dp), listOf(Elevation(10.dp, 20.dp, (-10).dp, Color(0xB306156A))))
                    .background(Color.White, RoundedCornerShape(28.dp))
                    .padding(start = 22.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Txt(stringResource(Res.string.checkout), ui(16f, 800, Palette.BlueDeep), maxLines = 1, fit = true)
                Box(Modifier.size(40.dp).background(Grad.Blue, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.ArrowRight, 18.dp, Color.White, 2.4f)
                }
            }
        }
    }
}

@Composable
private fun EmptyCart(modifier: Modifier) {
    val store = LocalStore.current
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        OrbitIllustration(BagArt, 143.dp, 150.dp, diameter = byHeight(260.dp, 196.dp))
        Txt(stringResource(Res.string.cart_empty_title), display(22f), Modifier.padding(top = 8.dp), align = TextAlign.Center)
        Txt(
            stringResource(Res.string.cart_empty_body), ui(15f, 500, Palette.Slate, 22f), Modifier.padding(top = 6.dp),
            align = TextAlign.Center,
        )
        PrimaryButton(
            stringResource(Res.string.start_shopping), { store.showTab(Tab.Home) }, Modifier.padding(top = 22.dp).width(220.dp),
            trailing = Icons.ArrowRight, height = 52.dp, fontSize = 15f,
        )
    }
}

/**
 * Floating illustration inside a frosted disc with a slowly orbiting dashed ring. [diameter] scales
 * the whole group (smaller on short phones).
 */
@Composable
fun OrbitIllustration(art: Art, w: Dp, h: Dp, modifier: Modifier = Modifier, periodMs: Int = 26000, diameter: Dp = 260.dp) {
    val k = diameter / 260.dp
    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(236.dp * k).spinning(periodMs).drawBehind {
                val stroke = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx())))
                drawCircle(Palette.Blue.copy(alpha = 0.22f), size.width / 2f - 1.dp.toPx(), style = stroke)
                drawCircle(Grad.Blue, 6.dp.toPx(), Offset(size.width / 2f, 0f))
                drawCircle(Color(0xFFD71F37), 5.dp.toPx(), Offset(size.width, size.height / 2f))
                drawCircle(Palette.Periwinkle, 4.dp.toPx(), Offset(size.width * 0.15f, size.height * 0.85f))
            },
        )
        Box(Modifier.size(184.dp * k).glass(CircleShape))
        ArtImage(art, Modifier.size(w * k, h * k).floating(5000))
    }
}
