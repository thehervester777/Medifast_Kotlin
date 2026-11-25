package com.medget.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.medget.ListKind
import com.medget.LocalNav
import com.medget.NotificationsRoute
import com.medget.ProductListRoute
import com.medget.SearchRoute
import com.medget.data.Banner
import com.medget.data.Brand
import com.medget.data.Category
import com.medget.data.Collection
import com.medget.data.HomeFeed
import com.medget.data.Load
import com.medget.data.LocalStore
import com.medget.data.Rail
import com.medget.data.Tab
import com.medget.data.rememberResource
import com.medget.design.Art
import com.medget.design.ArtImage
import com.medget.design.Bone
import com.medget.design.Brand as BrandMark
import com.medget.design.CircleButton
import com.medget.design.DeepPanel
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.ErrorState
import com.medget.design.Grad
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.IconSpec
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.LocalMotionGate
import com.medget.design.LogoMark
import com.medget.design.Orb
import com.medget.design.Palette
import com.medget.design.ProductCardSkeleton
import com.medget.design.ScreenSurface
import com.medget.design.SectionHeader
import com.medget.design.Shadows
import com.medget.design.Txt
import com.medget.design.WashBrush
import com.medget.design.WithIntro
import com.medget.design.bangla
import com.medget.design.bannerArt
import com.medget.design.card
import com.medget.design.display
import com.medget.design.enter
import com.medget.design.floating
import com.medget.design.glass
import com.medget.design.headerTop
import com.medget.design.navBarBottom
import com.medget.design.rememberDataIntro
import com.medget.design.shadows
import com.medget.design.spinning
import com.medget.design.statusBarTop
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.discount
import com.medget.resources.good_discount
import com.medget.resources.good_discount_sub
import com.medget.resources.new_products
import com.medget.resources.new_products_sub
import com.medget.resources.off
import com.medget.resources.search_products
import com.medget.resources.shop_offer
import com.medget.resources.top_brands
import com.medget.resources.up_to
import com.medget.resources.view_all
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

// The Home tab: header, ticker, search, offers, collections, brands and product rails.
/** Space the floating tab bar occupies, so lists can scroll clear of it. */
@Composable
fun tabBarClearance(): Dp = 64.dp + 12.dp + navBarBottom() + 28.dp

/** The bag button now sits in the tab bar, so tabs need no extra room for it. */
internal val FabClearance = 0.dp

internal val Side = Modifier.padding(horizontal = 16.dp)

// =============================================================================================
// Home
// =============================================================================================

@Composable
fun HomeTab() {
    val store = LocalStore.current
    val list = rememberLazyListState()
    val feed = rememberResource("home", cacheKey = "home") { store.api.home() }
    val intro = rememberDataIntro(feed.state is Load.Ready)
    val collapsed by remember {
        derivedStateOf { list.firstVisibleItemIndex > 2 || (list.firstVisibleItemIndex == 2 && list.firstVisibleItemScrollOffset > 40) }
    }

    ScreenSurface {
        LazyColumn(
            state = list,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = headerTop(), bottom = tabBarClearance() + FabClearance),
        ) {
            item("header", contentType = "header") { HomeHeader(Side.enter(Enter.Rise, 50)) }
            when (val s = feed.state) {
                is Load.Ready -> homeFeed(s.value, intro)
                Load.Loading -> homeSkeleton()
                is Load.Failed -> {
                    item("search", contentType = "search") { SearchPill(Side.padding(top = 12.dp).enter(Enter.Rise, 120)) }
                    item("error") { ErrorState(s.error, { feed.reload() }, Modifier.padding(top = 24.dp)) }
                }
            }
        }

        AnimatedVisibility(
            collapsed,
            enter = slideInVertically(tween(320, easing = Ease.Emphasized)) { -it / 2 } + fadeIn(tween(220)),
            exit = slideOutVertically(tween(260, easing = Ease.Emphasized)) { -it / 2 } + fadeOut(tween(180)),
        ) {
            CompactHeader(onLogo = { list.requestScrollToItem(0) })
        }
    }
}

private fun LazyListScope.homeFeed(feed: HomeFeed, intro: com.medget.design.IntroState) {
    val announcement = feed.announcement
    if (!announcement.isNullOrBlank()) {
        item("ticker", contentType = "ticker") { WithIntro(intro) { Ticker(announcement, Side.enter(Enter.Rise, 120)) } }
    }
    item("search", contentType = "search") { WithIntro(intro) { SearchPill(Side.padding(top = 12.dp).enter(Enter.Rise, 190)) } }
    if (feed.banners.isNotEmpty()) {
        item("offers", contentType = "offers") {
            WithIntro(intro) { OfferCarousel(feed.banners, Modifier.padding(top = 16.dp).enter(Enter.Zoom, 270)) }
        }
    }
    item("collections", contentType = "collections") {
        WithIntro(intro) { CollectionShortcuts(Side.padding(top = 18.dp).enter(Enter.Rise, 360)) }
    }
    if (feed.brands.isNotEmpty()) {
        item("brandsHead", contentType = "head") {
            WithIntro(intro) {
                val nav = LocalNav.current
                SectionHeader(
                    stringResource(Res.string.top_brands), Side.padding(top = 24.dp).enter(Enter.Rise, 420),
                    action = stringResource(Res.string.view_all),
                    onAction = { nav.go(SearchRoute(companies = true)) },
                )
            }
        }
        item("brands", contentType = "brands") { WithIntro(intro) { BrandRow(feed.brands, Modifier.padding(top = 8.dp)) } }
    }
    feed.rails.forEachIndexed { i, rail ->
        if (rail.products.isEmpty()) return@forEachIndexed
        item("head-${rail.categoryId}", contentType = "head") {
            WithIntro(intro) {
                val nav = LocalNav.current
                SectionHeader(
                    rail.title, Side.padding(top = if (i == 0) 16.dp else 8.dp).enter(Enter.Rise, 600 + i * 60),
                    action = stringResource(Res.string.view_all),
                    onAction = { nav.go(ProductListRoute(ListKind.Category, rail.categoryId, rail.title)) },
                )
            }
        }
        item("rail-${rail.categoryId}", contentType = "rail") { WithIntro(intro) { ProductRail(rail, 660 + i * 60) } }
    }
}

private fun LazyListScope.homeSkeleton() {
    item("search", contentType = "search") { SearchPill(Side.padding(top = 12.dp).enter(Enter.Rise, 120)) }
    item("offersBone") { Bone(null, 206.dp, Side.padding(top = 16.dp), radius = 28.dp) }
    item("collectionsBone") {
        Row(Side.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Bone(null, 76.dp, Modifier.weight(1f), radius = 22.dp)
            Bone(null, 76.dp, Modifier.weight(1f), radius = 22.dp)
        }
    }
    item("brandsBone") {
        Row(Side.padding(top = 28.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            repeat(4) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Bone(64.dp, 64.dp, radius = 32.dp)
                    Bone(52.dp, 10.dp)
                }
            }
        }
    }
    item("railBone") {
        Column(Modifier.padding(top = 28.dp)) {
            Bone(120.dp, 18.dp, Side)
            Row(Modifier.padding(start = 16.dp, top = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) { ProductCardSkeleton(Modifier.width(168.dp)) }
            }
        }
    }
}

@Composable
private fun HomeHeader(modifier: Modifier) {
    val store = LocalStore.current
    val nav = LocalNav.current
    Row(modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        BrandMark(Modifier.weight(1f))
        CircleButton(Icons.Bell, { nav.go(NotificationsRoute) }, dot = store.unread > 0)
        Spacer(Modifier.width(10.dp))
        ShopAvatar(store.profile.shop) { store.showTab(Tab.Account) }
    }
}

/** The shop's initial on a dark disc; opens the Account tab. */
@Composable
fun ShopAvatar(shop: String, size: Dp = 44.dp, onClick: () -> Unit) {
    val initial = shop.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M"
    Box(
        Modifier.size(size).tap(pressedScale = 0.92f, haptic = true, onClick = onClick)
            .background(Palette.Ink, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Txt(initial, display(17f * (size / 44.dp), color = Color.White, lineHeight = 22f * (size / 44.dp))) }
}

/** Frosted bar that slides in once the big header has scrolled away, keeping search in reach. */
@Composable
private fun CompactHeader(onLogo: () -> Unit) {
    val store = LocalStore.current
    val nav = LocalNav.current
    Column(Modifier.fillMaxWidth().background(Palette.Canvas.copy(alpha = 0.94f))) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = statusBarTop() + 6.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(44.dp).tap(onClick = onLogo), contentAlignment = Alignment.Center) { LogoMark() }
            Row(
                Modifier.weight(1f).height(48.dp)
                    .tap(pressedScale = 0.98f) { nav.go(SearchRoute()) }
                    .card(RoundedCornerShape(24.dp), listOf(Elevation(12.dp, 24.dp, (-16).dp, Color(0x59102060))))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Search, 20.dp, Palette.Blue, 2f)
                Txt(stringResource(Res.string.search_products), ui(15f, 500, Palette.Slate), maxLines = 1)
            }
            CircleButton(Icons.Bell, { nav.go(NotificationsRoute) }, dot = store.unread > 0)
        }
        Hairline()
    }
}

/** Announcement marquee (gl-marquee) with soft faded edges. */
@Composable
private fun Ticker(text: String, modifier: Modifier) {
    val store = LocalStore.current
    AnimatedVisibility(
        store.tickerVisible,
        modifier,
        exit = shrinkVertically(tween(380, easing = Ease.Emphasized)) + fadeOut(tween(200)),
    ) {
        Row(
            Modifier.padding(top = 12.dp).fillMaxWidth().height(40.dp).glass(RoundedCornerShape(20.dp)).padding(start = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(28.dp).background(Palette.RedTint, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Megaphone, 16.dp, Palette.RedDeep, 2f)
            }
            Box(
                Modifier.weight(1f)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val edgeL = 14.dp.toPx() / size.width
                        val edgeR = 18.dp.toPx() / size.width
                        drawRect(
                            Brush.horizontalGradient(
                                0f to Color.Transparent, edgeL to Color.Black, (1f - edgeR) to Color.Black, 1f to Color.Transparent,
                            ),
                            blendMode = BlendMode.DstIn,
                        )
                    },
            ) {
                // The marquee stops while Home is covered by another screen.
                val running = LocalMotionGate.current.running
                Txt(
                    text,
                    bangla(14f, lineHeight = 20f),
                    if (!running) Modifier else Modifier.basicMarquee(
                        iterations = Int.MAX_VALUE,
                        repeatDelayMillis = 0,
                        initialDelayMillis = 1000,
                        spacing = MarqueeSpacing(48.dp),
                        velocity = 26.dp,
                    ),
                    maxLines = 1,
                )
            }
            Box(Modifier.size(44.dp).tap(pressedScale = 0.9f) { store.tickerVisible = false }, contentAlignment = Alignment.Center) {
                Icon(Icons.Close, 16.dp, Palette.Slate, 2.2f)
            }
        }
    }
}

@Composable
private fun SearchPill(modifier: Modifier) {
    val nav = LocalNav.current
    Row(
        modifier.fillMaxWidth().height(56.dp)
            .card(RoundedCornerShape(28.dp), Shadows.Search)
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier.weight(1f).height(56.dp).tap(pressedScale = 0.98f) { nav.go(SearchRoute()) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Search, 22.dp, Palette.Blue, 2f)
            Txt(stringResource(Res.string.search_products), ui(15f, 500, Palette.Slate), maxLines = 1)
        }
        Box(
            Modifier.size(44.dp).tap(pressedScale = 0.9f) { nav.go(SearchRoute(companies = true)) }
                .shadows(CircleShape, Shadows.BlueSmall).background(Grad.Blue, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Building, 20.dp, Color.White, 1.9f) }
    }
}

// ----------------------------------------------------------------------------------- Offers

/** A banner opens its product, collection or category, whichever the server set first. */
private fun openBanner(nav: com.medget.Nav, banner: Banner) {
    when {
        banner.productId != null -> nav.product(banner.productId, "offer-${banner.id}")
        banner.collection == Collection.GoodDiscount -> nav.go(ProductListRoute(ListKind.GoodDiscount))
        banner.collection == Collection.NewArrivals -> nav.go(ProductListRoute(ListKind.NewArrivals))
        banner.categoryId != null -> nav.go(ProductListRoute(ListKind.Category, banner.categoryId))
        else -> nav.go(SearchRoute())
    }
}

@Composable
private fun OfferCarousel(banners: List<Banner>, modifier: Modifier) {
    val nav = LocalNav.current
    val pager = rememberPagerState { banners.size }
    val progress = remember { Animatable(0f) }
    val dragging = pager.isScrollInProgress
    val running = LocalMotionGate.current.running
    LaunchedEffect(pager.settledPage, dragging, running) {
        if (dragging || !running || banners.size < 2) return@LaunchedEffect
        progress.snapTo(0f)
        delay(if (pager.settledPage == 0) 1000 else 0)
        progress.animateTo(1f, tween(5000, easing = LinearEasing))
        pager.animateScrollToPage((pager.settledPage + 1) % banners.size, animationSpec = tween(750, easing = Ease.Emphasized))
    }
    // The slides' shared drop shadow is drawn once behind the pager: inside it, the pager's clip
    // would cut the shadow off.
    BoxWithConstraints(modifier.fillMaxWidth().height(206.dp)) {
        val cardWidth = maxWidth - 32.dp
        Box(Modifier.padding(horizontal = 16.dp).fillMaxSize().shadows(RoundedCornerShape(28.dp), Shadows.Hero))
        HorizontalPager(
            pager, Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 32.dp, key = { banners[it].id },
        ) { page ->
            val banner = banners[page]
            OfferCard(banner, pager, page, cardWidth) { openBanner(nav, banner) }
        }
        if (banners.size > 1) {
            Row(
                Modifier.align(Alignment.BottomStart).padding(start = 16.dp + 22.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(banners.size) { i ->
                    val active = i == pager.currentPage
                    val w by animateDpAsState(if (active) 26.dp else 6.dp, tween(400, easing = Ease.Emphasized), label = "dot")
                    Box(
                        Modifier.width(w).height(4.dp).clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = if (active) 0.32f else 0.45f)),
                    ) {
                        if (active) {
                            Box(
                                Modifier.fillMaxSize()
                                    .graphicsLayer { scaleX = progress.value; transformOrigin = TransformOrigin(0f, 0.5f) }
                                    .background(Color.White),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferCard(banner: Banner, pager: PagerState, page: Int, cardWidth: Dp, onClick: () -> Unit) {
    DeepPanel(
        Modifier.fillMaxSize().tap(pressedScale = 0.98f, onClick = onClick),
        shadow = emptyList(), // drawn once behind the pager
        orbs = arrayOf(
            Orb(270.dp, right = (-70).dp, top = (-90).dp, fill = 0.10f, rim = 0.20f),
            Orb(230.dp, right = 30.dp, bottom = (-130).dp, fill = 0.07f, rim = 0.14f),
        ),
    ) {
        fun offset() = (pager.currentPage - page) + pager.currentPageOffsetFraction
        val art = remember(banner.art) { bannerArt(banner.art) }
        val ratio = art.viewBox.width / art.viewBox.height
        // The art takes at most 36% of the card; the copy gets the rest and shrinks to fit it.
        val artHeight = min(146.dp, (cardWidth * 0.36f) / ratio)
        val artWidth = artHeight * ratio
        Column(
            Modifier.padding(start = 22.dp, top = 20.dp)
                .widthIn(max = cardWidth - 22.dp - artWidth - 26.dp)
                .graphicsLayer {
                    compositingStrategy = com.medget.FadeCompositing
                    translationX = offset() * 40.dp.toPx()
                    alpha = 1f - kotlin.math.abs(offset()).coerceAtMost(1f) * 0.6f
                },
        ) {
            Box(
                Modifier.height(22.dp).shadows(RoundedCornerShape(11.dp), listOf(Elevation(6.dp, 12.dp, (-6).dp, Color(0x99780014))))
                    .background(Grad.Red, RoundedCornerShape(11.dp)).padding(horizontal = 9.dp),
                contentAlignment = Alignment.Center,
            ) { Txt(banner.badge, ui(10.5f, 800, Color.White, tracking = 0.08f), maxLines = 1, fit = true) }
            Txt(stringResource(Res.string.up_to), ui(11f, 800, Color.White, tracking = 0.16f), Modifier.padding(top = 12.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Txt(
                    "${banner.percent}%", display(50f, color = Color.White, lineHeight = 54f, tracking = -0.04f),
                    Modifier.weight(1f, fill = false), fit = true,
                )
                Txt(stringResource(Res.string.off), display(20f, 600, Color.White), Modifier.padding(bottom = 8.dp), maxLines = 1)
            }
            Row(
                Modifier.padding(top = 10.dp).height(40.dp)
                    .shadows(RoundedCornerShape(20.dp), listOf(Elevation(10.dp, 20.dp, (-10).dp, Color(0xB306156A))))
                    .background(Color.White, RoundedCornerShape(20.dp)).padding(start = 16.dp, end = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Txt(stringResource(Res.string.shop_offer), ui(14f, 800, Palette.BlueDeep), Modifier.weight(1f, fill = false), fit = true)
                Box(Modifier.size(30.dp).background(Palette.BlueTint, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.ArrowRight, 16.dp, Palette.BlueDeep, 2.2f)
                }
            }
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 22.dp).size(artWidth.coerceAtLeast(96.dp), 22.dp)
                .drawBehind {
                    scale(1f, size.height / size.width) {
                        drawCircle(
                            Brush.radialGradient(0f to Color(0x7306156A), 1f to Color(0x0006156A), center = center, radius = size.width / 2f),
                        )
                    }
                },
        )
        ArtImage(
            art,
            Modifier.align(Alignment.TopEnd).padding(end = 20.dp, top = 22.dp).size(artWidth, artHeight)
                .graphicsLayer { translationX = offset() * -70.dp.toPx() }
                .floating(5000),
        )
    }
}

// ------------------------------------------------------------------------------ Collections

/** Shortcuts to the Good Discount and New Products pages. */
@Composable
private fun CollectionShortcuts(modifier: Modifier) {
    val nav = LocalNav.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CollectionTile(
            stringResource(Res.string.good_discount), stringResource(Res.string.good_discount_sub),
            Icons.Percent, Palette.RedTint, Palette.RedDeep, Modifier.weight(1f),
        ) { nav.go(ProductListRoute(ListKind.GoodDiscount)) }
        CollectionTile(
            stringResource(Res.string.new_products), stringResource(Res.string.new_products_sub),
            Icons.Sparkle, Palette.BlueTint, Palette.Blue, Modifier.weight(1f),
        ) { nav.go(ProductListRoute(ListKind.NewArrivals)) }
    }
}

@Composable
private fun CollectionTile(
    title: String,
    subtitle: String,
    icon: IconSpec,
    tint: Color,
    ink: Color,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    val wash = remember(tint) { WashBrush(tint, cx = 0.1f, cy = 0.1f, stop = 0.9f) }
    Row(
        modifier.heightIn(min = 76.dp).tap(pressedScale = 0.97f, onClick = onClick)
            .shadows(shape, Shadows.Card).clip(shape).background(wash)
            .padding(start = 10.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconTile(icon, size = 34.dp, radius = 11.dp, bg = Color.White, fg = ink, iconSize = 17.dp, stroke = 2.2f)
        Column(Modifier.weight(1f)) {
            Txt(title, ui(13.5f, 800, Palette.Ink, 18f, tracking = -0.01f), maxLines = 1, fit = true)
            Txt(subtitle, ui(11.5f, 600, Palette.Slate, 15f), maxLines = 2)
        }
    }
}

// ----------------------------------------------------------------------------------- Brands

/** Brands share the row when they fit (up to four); a longer list scrolls sideways. */
@Composable
private fun BrandRow(brands: List<Brand>, modifier: Modifier) {
    val nav = LocalNav.current
    val open = { brand: Brand -> nav.go(ProductListRoute(ListKind.Brand, brand.name, brand.name)) }
    if (brands.size <= 4) {
        Row(modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp)) {
            brands.forEachIndexed { i, brand ->
                BrandBubble(brand, i, Modifier.weight(1f).enter(Enter.Rise, 460 + i * 60)) { open(brand) }
            }
            repeat(4 - brands.size) { Spacer(Modifier.weight(1f)) }
        }
        return
    }
    LazyRow(
        modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        itemsIndexed(brands, key = { _, b -> b.id }) { i, brand ->
            BrandBubble(brand, i, Modifier.width(80.dp).enter(Enter.Rise, 460 + i * 60)) { open(brand) }
        }
    }
}

@Composable
private fun BrandBubble(brand: Brand, index: Int, modifier: Modifier, onClick: () -> Unit) {
    // Each ring starts at its own angle and turns at its own pace so the row never moves in lockstep.
    val ringStart = (index * 97) % 360
    val spinMs = 9000 + index * 1300
    Column(
        modifier.tap(pressedScale = 0.92f, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(64.dp).graphicsLayer { rotationZ = ringStart - 90f }.spinning(spinMs)
                    .drawBehind {
                        drawCircle(
                            Brush.sweepGradient(listOf(Palette.Blue, Palette.Periwinkle, Color(0xFFE0243B), Palette.Blue)),
                        )
                    },
            )
            Box(Modifier.size(60.dp).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
                Box(Modifier.size(54.dp).background(Color(brand.tint), CircleShape), contentAlignment = Alignment.Center) {
                    Txt(brand.initial, display(21f, color = Color(brand.ink)))
                }
            }
        }
        Txt(brand.name, ui(12f, 700, Palette.Body, 16f), Modifier.padding(horizontal = 2.dp), align = TextAlign.Center, fit = true)
    }
}

// ------------------------------------------------------------------------------------ Rails

/** A category shelf that scrolls sideways. */
@Composable
private fun ProductRail(rail: Rail, delay: Int) {
    LazyRow(
        Modifier.fillMaxWidth(),
        // Vertical room keeps the cards' shadows inside the row.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(rail.products, key = { _, p -> p.id }, contentType = { _, _ -> "card" }) { i, p ->
            ProductCard(p, "home-${rail.categoryId}", Modifier.width(168.dp).enter(Enter.Rise, delay + i.coerceAtMost(3) * 60))
        }
    }
}
