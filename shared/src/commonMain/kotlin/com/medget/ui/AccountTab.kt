package com.medget.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.medget.design.Ease
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.medget.ChangePasswordRoute
import com.medget.ChatRoute
import com.medget.ContactRoute
import com.medget.ListKind
import com.medget.LocalNav
import com.medget.NotificationsRoute
import com.medget.ProductListRoute
import com.medget.ProfileRoute
import com.medget.RequestRoute
import com.medget.data.LocalStore
import com.medget.data.OrderStatus
import com.medget.data.Tab
import com.medget.data.rememberResource
import com.medget.design.ButtonTone
import com.medget.design.CountBadge
import com.medget.design.DeepPanel
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.FrostTile
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.IconSpec
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.Orb
import com.medget.design.Overline
import com.medget.design.Palette
import com.medget.design.ScreenSurface
import com.medget.design.SoftButton
import com.medget.design.Txt
import com.medget.design.card
import com.medget.design.display
import com.medget.design.headerTop
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.chat_sub
import com.medget.resources.chat_title
import com.medget.resources.account
import com.medget.resources.active_orders
import com.medget.resources.change_password
import com.medget.resources.contact_sub
import com.medget.resources.contact_us
import com.medget.resources.delivered_orders
import com.medget.resources.good_discount
import com.medget.resources.good_discount_sub
import com.medget.resources.logout
import com.medget.resources.my_profile
import com.medget.resources.new_products
import com.medget.resources.new_products_sub
import com.medget.resources.notifications
import com.medget.resources.notifications_sub
import com.medget.resources.orders_placed
import com.medget.resources.profile_sub
import com.medget.resources.request_product
import com.medget.resources.request_sub
import com.medget.resources.see_my_orders
import com.medget.resources.shopping
import com.medget.resources.support
import org.jetbrains.compose.resources.stringResource
import com.medget.design.enter

/**
 * The Account tab: the shop, a summary of its orders, then everything that used to live in the side
 * menu, as rows. Log out asks first.
 */
@Composable
fun AccountTab() {
    val store = LocalStore.current
    val nav = LocalNav.current
    val profile = store.profile
    ScreenSurface {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = headerTop(), bottom = tabBarClearance()),
        ) {
            TabTitle(stringResource(Res.string.account), Modifier.height(44.dp).enter(Enter.Rise, 40))

            // The shop.
            Row(
                Modifier.padding(top = 14.dp).enter(Enter.Rise, 90).fillMaxWidth()
                    .tap(pressedScale = 0.98f) { nav.go(ProfileRoute) }
                    .card(RoundedCornerShape(24.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ShopAvatar(profile.shop, size = 56.dp) { nav.go(ProfileRoute) }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Txt(profile.shop.ifBlank { profile.phone }, ui(17f, 800, Palette.Ink, 22f), maxLines = 1, fit = true)
                    Txt(profile.phone, ui(13.5f, 600, Palette.Slate, 18f), maxLines = 1)
                }
                Icon(Icons.ChevronRight, 18.dp, Palette.Chevron, 2.2f)
            }

            OrdersHub(Modifier.padding(top = 10.dp).enter(Enter.Rise, 150)) { store.showTab(Tab.Orders) }

            Group(Modifier.padding(top = 10.dp).enter(Enter.Rise, 210), stringResource(Res.string.shopping)) {
                Row(Icons.Bell, stringResource(Res.string.notifications), stringResource(Res.string.notifications_sub), badge = store.unread) {
                    nav.go(NotificationsRoute)
                }
                Row(Icons.Percent, stringResource(Res.string.good_discount), stringResource(Res.string.good_discount_sub), divider = true, danger = true) {
                    nav.go(ProductListRoute(ListKind.GoodDiscount))
                }
                Row(Icons.Sparkle, stringResource(Res.string.new_products), stringResource(Res.string.new_products_sub), divider = true) {
                    nav.go(ProductListRoute(ListKind.NewArrivals))
                }
            }
            Group(Modifier.padding(top = 10.dp).enter(Enter.Rise, 270), stringResource(Res.string.account)) {
                Row(Icons.User, stringResource(Res.string.my_profile), stringResource(Res.string.profile_sub)) { nav.go(ProfileRoute) }
                Row(Icons.Lock, stringResource(Res.string.change_password), null, divider = true) { nav.go(ChangePasswordRoute) }
            }
            Group(Modifier.padding(top = 10.dp).enter(Enter.Rise, 330), stringResource(Res.string.support)) {
                Row(Icons.Headset, stringResource(Res.string.contact_us), stringResource(Res.string.contact_sub)) { nav.go(ContactRoute) }
                Row(Icons.Chat, stringResource(Res.string.chat_title), stringResource(Res.string.chat_sub), divider = true) { nav.go(ChatRoute) }
                Row(Icons.PlusSquare, stringResource(Res.string.request_product), stringResource(Res.string.request_sub), divider = true) {
                    nav.go(RequestRoute)
                }
            }
            SoftButton(
                stringResource(Res.string.logout), { store.logoutAsk = true },
                Modifier.padding(top = 14.dp).fillMaxWidth().enter(Enter.Rise, 390),
                tone = ButtonTone.Danger, leading = Icons.Logout,
            )
        }
    }
}

/** The deep blue card at the top of Account: how many orders, how many on the way, how many delivered. */
@Composable
private fun OrdersHub(modifier: Modifier, onOpen: () -> Unit) {
    val store = LocalStore.current
    val orders = rememberResource("orders", cacheKey = "orders", refreshKey = store.dataVersion) { store.api.orders() }.value.orEmpty()
    val active = orders.count { it.status.isActive }
    val delivered = orders.count { it.status == OrderStatus.Delivered }
    DeepPanel(
        modifier.fillMaxWidth().tap(pressedScale = 0.98f, onClick = onOpen),
        radius = 24.dp,
        shadow = listOf(Elevation(20.dp, 36.dp, (-20).dp, Color(0xD91F4FE0))),
        orbs = arrayOf(Orb(170.dp, right = (-40).dp, top = (-70).dp, fill = 0.10f, rim = 0.18f)),
        sweepAlpha = 0.16f, sweepPeriod = 7000, sweepDelay = 2200,
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FrostTile(Icons.Receipt, size = 40.dp, radius = 13.dp, iconSize = 20.dp)
                Column(Modifier.weight(1f)) {
                    Overline(stringResource(Res.string.orders_placed), color = Color.White.copy(alpha = 0.85f))
                    Txt(orders.size.toString(), display(26f, color = Color.White, lineHeight = 32f, tracking = -0.03f))
                }
            }
            // A bar split between orders on the way and delivered ones; it fills in when the card appears.
            val fill = remember { Animatable(0f) }
            LaunchedEffect(orders.size) { fill.animateTo(1f, tween(800, delayMillis = 250, easing = Ease.Smooth)) }
            Box(
                Modifier.fillMaxWidth().height(6.dp).drawBehind {
                    val r = CornerRadius(size.height / 2)
                    drawRoundRect(Color.White.copy(alpha = 0.16f), cornerRadius = r)
                    val total = orders.size.coerceAtLeast(1).toFloat()
                    val a = size.width * (active / total) * fill.value
                    val d = size.width * (delivered / total) * fill.value
                    if (d > 0f) drawRoundRect(Color.White, size = Size(a + d, size.height), cornerRadius = r)
                    if (a > 0f) drawRoundRect(Palette.Periwinkle, size = Size(a, size.height), cornerRadius = r)
                },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Stat(active.toString(), stringResource(Res.string.active_orders))
                Stat(delivered.toString(), stringResource(Res.string.delivered_orders))
                Spacer(Modifier.weight(1f))
                Txt(
                    stringResource(Res.string.see_my_orders), ui(14f, 800, Color.White).copy(textDecoration = TextDecoration.Underline),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String) {
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Txt(value, display(18f, color = Color.White, lineHeight = 22f))
        Txt(label, ui(13f, 700, Color.White.copy(alpha = 0.8f), 18f), Modifier.padding(bottom = 1.dp))
    }
}

/** A titled white card of rows. */
@Composable
private fun Group(modifier: Modifier, title: String, rows: @Composable GroupScope.() -> Unit) {
    Column(modifier.fillMaxWidth()) {
        Overline(title, Modifier.padding(start = 6.dp, bottom = 8.dp, top = 8.dp))
        Column(Modifier.fillMaxWidth().card(RoundedCornerShape(24.dp)).padding(vertical = 4.dp)) { GroupScope.rows() }
    }
}

private object GroupScope

/** An Account row: icon tile, label and a line under it, an optional count, a chevron. */
@Composable
private fun GroupScope.Row(
    icon: IconSpec,
    label: String,
    sub: String?,
    divider: Boolean = false,
    danger: Boolean = false,
    badge: Int = 0,
    onClick: () -> Unit,
) {
    Column {
        if (divider) Hairline(Modifier.padding(start = 64.dp))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).tap(pressedScale = 0.985f, onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (danger) IconTile(icon, bg = Palette.RedTint, fg = Palette.RedDeep) else IconTile(icon)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Txt(label, ui(15.5f, 800, if (danger) Palette.RedDeep else Palette.Ink, 20f), maxLines = 1, fit = true)
                if (sub != null) Txt(sub, ui(12.5f, 600, Palette.Slate, 17f), maxLines = 1)
            }
            if (badge > 0) CountBadge(badge, small = true, ring = Color.Transparent)
            Spacer(Modifier.width(2.dp))
            Icon(Icons.ChevronRight, 18.dp, Palette.Chevron, 2.2f)
        }
    }
}
