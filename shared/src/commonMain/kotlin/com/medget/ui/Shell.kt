package com.medget.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.medget.LocalNav
import com.medget.LoginRoute
import com.medget.SystemBarIcons
import com.medget.canBlurBackdrop
import com.medget.data.BarTabs
import com.medget.data.LocalStore
import com.medget.data.Tab
import com.medget.design.ButtonTone
import com.medget.design.CountBadge
import com.medget.design.Ease
import com.medget.design.Icon
import com.medget.design.IconSpec
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.IntroScope
import com.medget.design.Palette
import com.medget.design.Shadows
import com.medget.design.SoftButton
import com.medget.design.Txt
import com.medget.design.display
import com.medget.design.navBarBottom
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.account
import com.medget.resources.cancel
import com.medget.resources.categories
import com.medget.resources.home
import com.medget.resources.logout
import com.medget.resources.logout_body
import com.medget.resources.logout_title
import com.medget.resources.open_cart
import com.medget.resources.orders
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.role
import com.medget.design.shadows

/**
 * Home, Categories, Orders and Account under the floating glass tab bar, and the bag, opened from
 * the round button beside the bar. [active] is false while another screen is pushed on top (the
 * shell stays composed underneath); it then leaves system back and the status bar to that screen.
 */
@Composable
fun MainShell(active: Boolean = true) {
    if (active) SystemBarIcons(light = false)
    val store = LocalStore.current
    val holder = rememberSaveableStateHolder()
    val flood = remember { CartFlood() }
    val scope = rememberCoroutineScope()
    BackPress(active && !store.checkoutOpen && !store.logoutAsk && store.tab == Tab.Cart) { store.showTab(store.cartFrom) }
    BackPress(active && !store.checkoutOpen && !store.logoutAsk && store.tab != Tab.Cart && store.tab != Tab.Home) {
        store.showTab(Tab.Home)
    }

    // What the glass bar floats over, recorded each frame so the bar can show it frosted.
    val backdrop = rememberGraphicsLayer()
    val backdropAt = remember { arrayOfNulls<LayoutCoordinates>(1) }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize()
                .onGloballyPositioned { backdropAt[0] = it }
                .recordInto(backdrop),
        ) {
            AnimatedContent(
                store.tab,
                transitionSpec = {
                    // Every screen here is opaque, so nothing ever fades through an empty frame:
                    // - a tab or the bag fades in over the current screen, which stays put until covered;
                    // - leaving the bag (its back button or the phone's), the tab is there at once and the
                    //   bag fades away on top of it, drifting a little to the right.
                    when {
                        initialState == Tab.Cart -> ContentTransform(
                            EnterTransition.None,
                            fadeOut(tween(220, easing = Ease.Css)) + slideOutHorizontally(tween(300, easing = Ease.Smooth)) { it / 10 },
                            targetContentZIndex = -1f,
                            sizeTransform = SizeTransform(clip = false),
                        )
                        targetState == Tab.Cart -> ContentTransform(
                            fadeIn(tween(300, easing = Ease.Css)) + slideInVertically(tween(480, easing = Ease.Smooth)) { it / 38 },
                            ExitTransition.KeepUntilTransitionsFinished,
                            sizeTransform = SizeTransform(clip = false),
                        )
                        else -> ContentTransform(
                            fadeIn(tween(240, easing = Ease.Css)) + slideInVertically(tween(420, easing = Ease.Smooth)) { it / 84 },
                            ExitTransition.KeepUntilTransitionsFinished,
                            sizeTransform = SizeTransform(clip = false),
                        )
                    }
                },
                label = "tabs",
            ) { tab ->
                holder.SaveableStateProvider(tab.name) {
                    IntroScope {
                        when (tab) {
                            Tab.Home -> HomeTab()
                            Tab.Categories -> CategoriesTab()
                            Tab.Orders -> OrdersScreen(asTab = true)
                            Tab.Account -> AccountTab()
                            Tab.Cart -> CartTab()
                        }
                    }
                }
            }
        }
        GlassTabBar(
            backdrop, backdropAt, flood,
            Modifier.align(Alignment.BottomCenter).zIndex(20f),
            onCart = { center ->
                if (store.tab == Tab.Cart || flood.active) return@GlassTabBar
                scope.launch { flood.run(center) { store.showTab(Tab.Cart) } }
            },
        )
        FloodLayer(flood, Modifier.zIndex(30f))
        LogoutSheet()
        CheckoutSheet()
    }
}

// =============================================================================================
// The bag's circular reveal
// =============================================================================================

/**
 * The brand-blue circle that floods out of the bag button and fills the screen, then dissolves
 * into the bag. While it grows, nothing underneath can be tapped.
 */
@Stable
private class CartFlood {
    var center by mutableStateOf(Offset.Zero)
    var id by mutableStateOf(0)
    val radius = Animatable(0f)
    val alpha = Animatable(0f)
    val active: Boolean get() = alpha.value > 0f

    suspend fun run(from: Offset, swap: () -> Unit) {
        center = from
        id++
        radius.snapTo(0f)
        alpha.snapTo(1f)
        radius.animateTo(1f, tween(560, easing = Ease.Reveal))
        swap()
        delay(40)
        alpha.animateTo(0f, tween(420, easing = Ease.Css))
    }
}

@Composable
private fun BoxScope.FloodLayer(flood: CartFlood, modifier: Modifier) {
    if (!flood.active) return
    Canvas(
        modifier.matchParentSize()
            .graphicsLayer { alpha = flood.alpha.value }
            .pointerInput(flood.id) { awaitEachGesture { awaitFirstDown().consume() } },
    ) {
        val c = flood.center
        val maxR = max(max(hypot(c.x, c.y), hypot(size.width - c.x, c.y)), max(hypot(c.x, size.height - c.y), hypot(size.width - c.x, size.height - c.y)))
        val r = maxR * flood.radius.value
        if (r > 0f) {
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFF3864F8), Color(0xFF1D47D9)), center = c, radius = r.coerceAtLeast(1f)),
                radius = r, center = c,
            )
        }
    }
}

// =============================================================================================
// Liquid-glass tab bar
// =============================================================================================

/** Records what this element draws into [layer] every frame, then draws it as usual, so glass above can show it blurred. */
private fun Modifier.recordInto(layer: GraphicsLayer) = drawWithContent {
    layer.record { this@drawWithContent.drawContent() }
    drawLayer(layer)
}

/**
 * "Liquid glass": the [backdrop] under this element, blurred and lightened by [tint], with a bright
 * sheen at the top and a light rim. [origin] says where this element sits within the backdrop.
 * Where blur isn't available (Android before 12) the tint goes nearly solid instead.
 */
@Composable
private fun Modifier.liquidGlass(backdrop: GraphicsLayer, shape: Shape, tint: Color, origin: () -> Offset): Modifier {
    val blurred = rememberGraphicsLayer()
    val fill = if (canBlurBackdrop) tint else tint.copy(alpha = maxOf(tint.alpha, 0.94f))
    return this
        .shadows(shape, Shadows.NavBar)
        .drawBehind {
            val outline = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawBehind)) }
            clipPath(outline) {
                if (canBlurBackdrop) {
                    val o = origin()
                    blurred.renderEffect = BlurEffect(16.dp.toPx(), 16.dp.toPx(), TileMode.Clamp)
                    blurred.record { translate(-o.x, -o.y) { drawLayer(backdrop) } }
                    drawLayer(blurred)
                }
                drawRect(fill)
                drawRect(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.5f), 0.55f to Color.White.copy(alpha = 0f)))
            }
            drawPath(outline, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0.3f))), style = Stroke(1.2.dp.toPx()))
        }
}

/** Where [holder]'s element sits within the recorded backdrop, whose coordinates are [backdropAt]. */
private fun originOf(backdropAt: Array<LayoutCoordinates?>, holder: Array<LayoutCoordinates?>): Offset {
    val r = backdropAt[0] ?: return Offset.Zero
    val c = holder[0] ?: return Offset.Zero
    return if (r.isAttached && c.isAttached) r.localPositionOf(c, Offset.Zero) else Offset.Zero
}

/** The tab bar: 64 high, 16 from each side, 12 above the bottom edge, 12 between the bar and the bag button. */
internal val BarHeight = 64.dp
private val BarSide = 16.dp
internal val BarBottom = 12.dp
private val BarGap = 12.dp

private class BarItem(val tab: Tab, val icon: IconSpec, val label: String)

/**
 * The bottom navigation: a floating glass capsule with the four tabs, and a round blue glass bag
 * button beside it. The selected tab sits in a glass lens that stretches like a drop of water as it
 * slides to the next one. The bar steps down out of the way in the bag, while a sheet is open and
 * while the bag's circle grows.
 */
@Composable
private fun GlassTabBar(
    backdrop: GraphicsLayer,
    backdropAt: Array<LayoutCoordinates?>,
    flood: CartFlood,
    modifier: Modifier,
    onCart: (Offset) -> Unit,
) {
    val store = LocalStore.current
    val shown = store.tab != Tab.Cart && !store.checkoutOpen && !store.logoutAsk && !flood.active
    val y = animateDpAsState(if (shown) 0.dp else 140.dp, tween(480, easing = Ease.Smooth), label = "barY")
    val fade by animateFloatAsState(if (shown) 1f else 0f, tween(if (shown) 360 else 200), label = "barFade")
    val selected = BarTabs.indexOf(if (store.tab == Tab.Cart) store.cartFrom else store.tab).coerceAtLeast(0)
    val pill = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val bag = remember { arrayOfNulls<LayoutCoordinates>(1) }
    // Reading y redraws the glass each frame of the slide, so its frosted picture stays lined up with what's behind.
    val pillOrigin = { y.value; originOf(backdropAt, pill) }
    val bagOrigin = { y.value; originOf(backdropAt, bag) }
    val items = listOf(
        BarItem(Tab.Home, Icons.Home, stringResource(Res.string.home)),
        BarItem(Tab.Categories, Icons.Grid, stringResource(Res.string.categories)),
        BarItem(Tab.Orders, Icons.Receipt, stringResource(Res.string.orders)),
        BarItem(Tab.Account, Icons.User, stringResource(Res.string.account)),
    )
    val cartLabel = stringResource(Res.string.open_cart)

    Row(
        modifier
            .offset { IntOffset(0, y.value.roundToPx()) }
            .graphicsLayer { alpha = fade }
            .then(if (shown) Modifier else Modifier.clearAndSetSemantics {})
            .fillMaxWidth()
            .padding(start = BarSide, end = BarSide, bottom = BarBottom + navBarBottom()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BarGap),
    ) {
        Box(
            Modifier
                .weight(1f)
                .height(BarHeight)
                .onGloballyPositioned { pill[0] = it }
                .liquidGlass(backdrop, RoundedCornerShape(percent = 50), Color.White.copy(alpha = 0.42f), pillOrigin),
        ) {
            LiquidTabs(items, selected, shown, dotOn = if (store.unread > 0) Tab.Account else null) { store.showTab(it.tab) }
        }
        Box(Modifier.size(BarHeight)) {
            Box(
                Modifier
                    .matchParentSize()
                    .onGloballyPositioned { bag[0] = it }
                    .tap(enabled = shown, pressedScale = 0.9f, haptic = true) {
                        val r = backdropAt[0]
                        val c = bag[0]
                        val center = if (r != null && c != null && r.isAttached && c.isAttached) r.localBoundingBoxOf(c, false).center else Offset.Zero
                        onCart(center)
                    }
                    .liquidGlass(backdrop, CircleShape, Palette.Blue.copy(alpha = 0.86f), bagOrigin)
                    .semantics { contentDescription = cartLabel; role = Role.Button },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Bag, 26.dp, Color.White, 2.2f) }
            if (store.cart.isNotEmpty()) {
                CountBadge(store.cart.size, Modifier.align(Alignment.TopEnd).offset(2.dp, (-2).dp), small = true, ring = Color.White)
            }
        }
    }
}

/**
 * The tabs and their lens. The lens's two edges follow the selection on different springs: the
 * leading edge leaps, the trailing edge catches up, so the lens stretches and thins as it moves,
 * then settles round again.
 */
@Composable
private fun LiquidTabs(items: List<BarItem>, selected: Int, enabled: Boolean, dotOn: Tab?, onSelect: (BarItem) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(4.dp)) {
        val slot = with(LocalDensity.current) { maxWidth.toPx() } / items.size
        val left = remember { Animatable(selected * slot) }
        val right = remember { Animatable((selected + 1) * slot) }
        LaunchedEffect(selected, slot) {
            val toLeft = selected * slot
            val toRight = toLeft + slot
            val forward = toLeft > left.value
            launch { left.animateTo(toLeft, spring(dampingRatio = 0.72f, stiffness = if (forward) 240f else 1100f)) }
            launch { right.animateTo(toRight, spring(dampingRatio = 0.72f, stiffness = if (forward) 1100f else 240f)) }
        }
        Box(
            Modifier
                .fillMaxSize()
                .layout { m, c ->
                    // When a spring overshoots, the lens presses flat against the capsule's end instead of leaving it.
                    val l = left.value.coerceIn(0f, c.maxWidth.toFloat())
                    val r = right.value.coerceIn(l, c.maxWidth.toFloat())
                    val p = m.measure(Constraints.fixed((r - l).roundToInt(), c.maxHeight))
                    layout(c.maxWidth, c.maxHeight) { p.place(l.roundToInt(), 0) }
                }
                .graphicsLayer {
                    // Thinner while stretched, like a drop pulled along a surface.
                    val stretch = ((right.value - left.value) / slot - 1f).coerceIn(0f, 1f)
                    scaleY = 1f - 0.14f * stretch
                }
                .drawBehind {
                    val r = CornerRadius(size.height / 2)
                    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.95f), Palette.BlueTint.copy(alpha = 0.95f))), cornerRadius = r)
                    drawRoundRect(Palette.Blue.copy(alpha = 0.08f), cornerRadius = r)
                    drawRoundRect(Color.White, cornerRadius = r, style = Stroke(1.dp.toPx()))
                },
        )
        Row(Modifier.fillMaxSize()) {
            items.forEachIndexed { i, item ->
                LiquidTab(item, i == selected, enabled, item.tab == dotOn, Modifier.weight(1f)) { onSelect(item) }
            }
        }
    }
}

@Composable
private fun LiquidTab(item: BarItem, selected: Boolean, enabled: Boolean, dot: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val ink by animateColorAsState(if (selected) Palette.BlueDeep else Palette.Ink.copy(alpha = 0.72f), tween(260), label = "tabInk")
    val pop = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        if (selected) {
            pop.snapTo(0.82f)
            pop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 520f))
        }
    }
    Column(
        modifier
            .fillMaxHeight()
            .tap(enabled = enabled, pressedScale = 0.92f, haptic = true, onClick = onClick)
            .semantics { this.selected = selected; contentDescription = item.label; role = Role.Tab },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }) {
            Icon(item.icon, 24.dp, ink, if (selected) 2.2f else 1.9f)
            if (dot) {
                Box(
                    Modifier.align(Alignment.TopEnd).offset(3.dp, (-2).dp).size(9.dp)
                        .drawBehind {
                            drawCircle(Color.White)
                            drawCircle(Palette.RedDeep, radius = size.minDimension / 2 - 1.5.dp.toPx())
                        },
                )
            }
        }
        Txt(item.label, ui(11f, if (selected) 800 else 700, ink), Modifier.padding(top = 3.dp), maxLines = 1, fit = true)
    }
}

// =============================================================================================
// Log out
// =============================================================================================

/** Asks before logging out, from the Account tab. */
@Composable
private fun BoxScope.LogoutSheet() {
    val store = LocalStore.current
    val nav = LocalNav.current
    val close = { store.logoutAsk = false }
    Sheet(store.logoutAsk, close, stringResource(Res.string.logout_title)) {
        Column(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp + navBarBottom()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IconTile(Icons.Logout, size = 56.dp, radius = 18.dp, bg = Palette.RedTint, fg = Palette.RedDeep, iconSize = 26.dp)
            Txt(
                stringResource(Res.string.logout_body), ui(15f, 600, Palette.Slate, 22f), Modifier.padding(top = 12.dp),
                align = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SoftButton(stringResource(Res.string.cancel), close, Modifier.weight(1f))
                SoftButton(
                    stringResource(Res.string.logout),
                    {
                        store.logoutAsk = false
                        store.signOut()
                        nav.restart(LoginRoute)
                    },
                    Modifier.weight(1f), tone = ButtonTone.Danger, leading = Icons.Logout,
                )
            }
        }
    }
}

/** Large page title used by the tabs, matching the bag's "My Bag". */
@Composable
fun TabTitle(text: String, modifier: Modifier = Modifier) {
    Txt(text, display(30f, lineHeight = 36f, tracking = -0.03f), modifier)
}
