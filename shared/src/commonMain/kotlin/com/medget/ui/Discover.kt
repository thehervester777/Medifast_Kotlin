@file:OptIn(ExperimentalLayoutApi::class)

package com.medget.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medget.ListKind
import com.medget.LocalNav
import com.medget.OrderRoute
import com.medget.OrdersRoute
import com.medget.ProductListRoute
import com.medget.ProductRoute
import com.medget.RequestRoute
import com.medget.SearchRoute
import com.medget.SystemBarIcons
import com.medget.artKey
import com.medget.data.Load
import com.medget.data.LocalStore
import com.medget.data.Notice
import com.medget.data.NoticeKind
import com.medget.data.Product
import com.medget.data.ProductQuery
import com.medget.data.Tab
import com.medget.data.daysAgo
import com.medget.data.rememberResource
import com.medget.design.ActionBar
import com.medget.design.ArtImage
import com.medget.design.BlueTile
import com.medget.design.Bone
import com.medget.design.BoxArt
import com.medget.design.BoxMotif
import com.medget.design.BoxPalette
import com.medget.design.CircleButton
import com.medget.design.DeepPanel
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Enter
import com.medget.design.ErrorState
import com.medget.design.Grad
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.IconTile
import com.medget.design.Icons
import com.medget.design.MagnifierArt
import com.medget.design.MessageState
import com.medget.design.Orb
import com.medget.design.Overline
import com.medget.design.Palette
import com.medget.design.PrimaryButton
import com.medget.design.ProductCardSkeleton
import com.medget.design.ProductShot
import com.medget.design.RowSkeleton
import com.medget.design.ScreenSurface
import com.medget.design.SectionHeader
import com.medget.design.Segmented
import com.medget.design.Shadows
import com.medget.design.Stepper
import com.medget.design.TextLink
import com.medget.design.TintChip
import com.medget.design.TopBar
import com.medget.design.Txt
import com.medget.design.WithIntro
import com.medget.design.rememberDataIntro
import com.medget.design.bangla
import com.medget.design.byHeight
import com.medget.design.card
import com.medget.design.display
import com.medget.design.floating
import com.medget.design.glass
import com.medget.design.headerTop
import com.medget.design.navBarBottom
import com.medget.design.taka
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.about_product
import com.medget.resources.add_to_cart
import com.medget.resources.available_to_order
import com.medget.resources.cant_find
import com.medget.resources.clear
import com.medget.resources.companies
import com.medget.resources.earlier
import com.medget.resources.generic_name
import com.medget.resources.in_stock
import com.medget.resources.manufacturer
import com.medget.resources.mark_all_read
import com.medget.resources.new_count
import com.medget.resources.companies_count
import com.medget.resources.no_companies
import com.medget.resources.no_results
import com.medget.resources.no_results_body
import com.medget.resources.notifications
import com.medget.resources.notifications_empty
import com.medget.resources.notifications_empty_body
import com.medget.resources.out_of_stock
import com.medget.resources.pack_size
import com.medget.resources.percent_off
import com.medget.resources.product_details
import com.medget.resources.products
import com.medget.resources.recent_searches
import com.medget.resources.request_product
import com.medget.resources.results_count
import com.medget.resources.results_for
import com.medget.resources.save_percent
import com.medget.resources.search
import com.medget.resources.search_for_products
import com.medget.resources.search_hint
import com.medget.resources.search_companies
import com.medget.resources.search_products
import com.medget.resources.similar_products
import com.medget.resources.today_header
import com.medget.resources.unavailable
import com.medget.resources.units_available
import com.medget.resources.view_cart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.focus.focusRequester
import com.medget.design.enter
import com.medget.design.shadows

// =============================================================================================
// Notifications
// =============================================================================================

@Composable
fun NotificationsScreen() {
    SystemBarIcons(light = false)
    val nav = LocalNav.current
    val store = LocalStore.current
    val scope = rememberCoroutineScope()
    val resource = rememberResource("notifications", cacheKey = "notifications", refreshKey = store.dataVersion, pollMs = 8_000, alwaysFresh = true) {
        store.api.notifications()
    }
    val notices = resource.value.orEmpty()
    val today = remember(notices) { notices.filter { daysAgo(it.at) == 0 } }
    val earlier = remember(notices) { notices.filter { daysAgo(it.at) > 0 } }
    val unread = remember(notices) { notices.filter { !it.read }.map { it.id } }

    ScreenSurface {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = headerTop(), bottom = 40.dp + navBarBottom()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item("bar") { TopBar(stringResource(Res.string.notifications), nav::back) }
            when (val state = resource.state) {
                Load.Loading -> items(4) { RowSkeleton(height = 88.dp) }
                is Load.Failed -> item("error") { ErrorState(state.error, { resource.reload() }) }
                is Load.Ready -> {
                    if (notices.isEmpty()) {
                        item("empty") {
                            MessageState(
                                Icons.Bell, stringResource(Res.string.notifications_empty),
                                stringResource(Res.string.notifications_empty_body),
                            )
                        }
                    }
                    if (unread.isNotEmpty()) {
                        item("unread") {
                            Row(Modifier.fillMaxWidth().height(32.dp).animateItem().enter(Enter.Fade, 100), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.height(22.dp).background(Palette.BlueTint, RoundedCornerShape(11.dp)).padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) { Txt(stringResource(Res.string.new_count, unread.size), ui(11.5f, 800, Palette.BlueDeep)) }
                                Box(Modifier.weight(1f))
                                TextLink(stringResource(Res.string.mark_all_read), { scope.launch { store.markRead(unread) } }, size = 13f)
                            }
                        }
                    }
                    if (today.isNotEmpty()) {
                        item("today") { Overline(stringResource(Res.string.today_header), Modifier.enter(Enter.Fade, 120)) }
                        itemsIndexed(today, key = { _, n -> n.id }) { i, n -> NoticeCard(n, Modifier.animateItem().enter(Enter.Rise, 140 + i * 60)) }
                    }
                    if (earlier.isNotEmpty()) {
                        item("earlier") { Overline(stringResource(Res.string.earlier), Modifier.padding(top = 4.dp).enter(Enter.Fade, 260)) }
                        itemsIndexed(earlier, key = { _, n -> n.id }) { i, n -> NoticeCard(n, Modifier.animateItem().enter(Enter.Rise, 300 + i * 60)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticeCard(notice: Notice, modifier: Modifier) {
    val store = LocalStore.current
    val nav = LocalNav.current
    val scope = rememberCoroutineScope()
    val unread = !notice.read
    val u by animateFloatAsState(if (unread) 1f else 0f, tween(300), label = "unread")
    val shape = RoundedCornerShape(20.dp)
    val (icon, bg, fg) = when (notice.kind) {
        NoticeKind.Order -> Triple(Icons.Receipt, Palette.BlueTint, Palette.Blue)
        NoticeKind.Offer -> Triple(Icons.Percent, Palette.RedTint, Palette.RedDeep)
        NoticeKind.Announcement -> Triple(Icons.Megaphone, Palette.Mist, Palette.Body)
        NoticeKind.Delivered -> Triple(Icons.Truck, Palette.BlueTint, Palette.Blue)
        NoticeKind.Cancelled -> Triple(Icons.CloseSmall, Palette.RedTint, Palette.RedDeep)
    }
    val open: (() -> Unit)? = when {
        notice.orderId != null -> { { nav.go(OrderRoute(notice.orderId)) } }
        notice.kind == NoticeKind.Offer -> { { nav.go(ProductListRoute(ListKind.GoodDiscount)) } }
        notice.kind == NoticeKind.Delivered || notice.kind == NoticeKind.Cancelled -> { { nav.go(OrdersRoute) } }
        else -> null
    }
    Box(
        modifier.fillMaxWidth().tap(pressedScale = 0.98f) {
            if (unread) store.markReadSoon(listOf(notice.id))
            open?.invoke()
        },
    ) {
        Box(
            Modifier.matchParentSize()
                .graphicsLayer { compositingStrategy = com.medget.FadeCompositing; alpha = u }
                .shadows(shape, Shadows.Card).background(Color.White, shape),
        )
        Row(
            Modifier.fillMaxWidth()
                .background(Color.White.copy(alpha = 0.5f * (1f - u)), shape)
                .border(1.dp, Color.White.copy(alpha = 0.9f), shape)
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconTile(icon, bg = bg, fg = fg)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Txt(notice.title, ui(15f, 800, Palette.Ink, 20f), Modifier.weight(1f))
                    Txt(noticeTime(notice.at), ui(12f, 600, Palette.Slate, 16f))
                    if (unread) {
                        Box(
                            Modifier.size(14.dp).background(Palette.Blue.copy(alpha = 0.16f), CircleShape).padding(3.dp)
                                .background(Palette.Blue, CircleShape),
                        )
                    }
                }
                if (notice.kind == NoticeKind.Announcement) Txt(notice.body, bangla(14f, lineHeight = 21f))
                else Txt(notice.body, ui(13f, 500, Palette.Body, 19f))
            }
        }
    }
}

// =============================================================================================
// Search
// =============================================================================================

@Composable
fun SearchScreen(route: SearchRoute) {
    SystemBarIcons(light = false)
    val nav = LocalNav.current
    val store = LocalStore.current
    var query by rememberSaveable { mutableStateOf(route.query) }
    var seg by rememberSaveable { mutableIntStateOf(if (route.companies) 1 else 0) }
    // Typing settles for a moment before a request goes out.
    var settled by rememberSaveable { mutableStateOf(route.query.trim()) }
    LaunchedEffect(query) {
        if (query.isBlank()) settled = "" else {
            delay(300)
            settled = query.trim()
        }
    }
    var filters by remember { mutableStateOf(ProductQuery()) }
    var filterOpen by remember { mutableStateOf(false) }
    var hasResults by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) {
        if (route.query.isEmpty() && !route.companies) {
            delay(480)
            runCatching { focus.requestFocus() }
        }
    }
    // A search that found something is kept in Recent searches when the user moves on.
    val keep by rememberUpdatedState(if (hasResults && seg == 0) settled else "")
    DisposableEffect(Unit) {
        onDispose { store.rememberSearch(keep) }
    }
    val categories = rememberResource("categories", cacheKey = "categories") { store.api.categories() }
    val brands = rememberResource("brands", cacheKey = "brands") { store.api.brands() }

    ScreenSurface(Modifier.imePadding()) {
        Column(Modifier.fillMaxSize().padding(top = headerTop())) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                TopBar(stringResource(Res.string.search), nav::back)
                SearchField(
                    query, { query = it }, focus, Modifier.enter(Enter.Rise, 100),
                    stringResource(if (seg == 1) Res.string.search_companies else Res.string.search_products),
                ) {
                    focusManager.clearFocus()
                    settled = query.trim()
                    store.rememberSearch(settled)
                }
                Segmented(
                    listOf(stringResource(Res.string.products), stringResource(Res.string.companies)), seg, { seg = it },
                    Modifier.enter(Enter.Rise, 170), icons = listOf(Icons.Kit, Icons.Building),
                )
            }
            val mode = when {
                seg == 1 -> 2
                settled.isBlank() -> 0
                else -> 1
            }
            AnimatedContent(
                mode,
                Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(280, 60)) togetherWith fadeOut(tween(160)) },
                label = "searchBody",
            ) { m ->
                when (m) {
                    0 -> SearchStart { query = it; settled = it }
                    1 -> ProductResults(settled, filters, { filterOpen = true }, { hasResults = it })
                    else -> CompanyResults(query)
                }
            }
        }
        FilterSheet(
            visible = filterOpen,
            query = filters,
            categories = categories.value.orEmpty(),
            brands = brands.value.orEmpty().map { it.name },
            onApply = { filters = it.copy(search = ""); filterOpen = false },
            onDismiss = { filterOpen = false },
        )
    }
}

/** Before typing: recent searches, then the illustration. */
@Composable
private fun SearchStart(onPick: (String) -> Unit) {
    val store = LocalStore.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        if (store.recentSearches.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(top = 14.dp).enter(Enter.Fade, 200), verticalAlignment = Alignment.CenterVertically) {
                Overline(stringResource(Res.string.recent_searches), Modifier.weight(1f))
                TextLink(stringResource(Res.string.clear), { store.clearSearches() }, size = 13f)
            }
            FlowRow(
                Modifier.fillMaxWidth().enter(Enter.Rise, 240),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                store.recentSearches.forEach { term ->
                    Row(
                        Modifier.height(40.dp).tap(pressedScale = 0.95f) { onPick(term) }.glass(RoundedCornerShape(20.dp))
                            .padding(start = 12.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Clock, 15.dp, Palette.Slate, 2f)
                        Txt(term, ui(13.5f, 700, Palette.Body), maxLines = 1)
                    }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(top = if (store.recentSearches.isEmpty()) 36.dp else 12.dp, bottom = 24.dp).enter(Enter.Zoom, 300),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OrbitIllustration(MagnifierArt, 140.dp, 140.dp, periodMs = 24000, diameter = byHeight(260.dp, 200.dp))
            Txt(stringResource(Res.string.search_for_products), display(21f), Modifier.padding(top = 8.dp))
            Txt(stringResource(Res.string.search_hint), ui(15f, 500, Palette.Slate, 22f), Modifier.padding(top = 6.dp), align = TextAlign.Center)
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onChange: (String) -> Unit,
    focus: FocusRequester,
    modifier: Modifier,
    placeholder: String,
    onSubmit: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val breathe = rememberInfiniteTransition(label = "breathe")
    val pulse by breathe.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier.fillMaxWidth().height(56.dp)
            .drawBehind {
                if (focused) {
                    val g = (4f + 3f * pulse) * density
                    drawRoundRect(
                        Palette.Blue.copy(alpha = 0.14f - 0.06f * pulse), Offset(-g, -g),
                        Size(size.width + 2 * g, size.height + 2 * g), CornerRadius(28.dp.toPx() + g),
                    )
                }
            }
            .shadows(shape, Shadows.Search)
            .background(Color.White, shape)
            .border(1.5.dp, if (focused) Palette.Blue else Color.White, shape)
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Search, 22.dp, Palette.Blue, 2f)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) Txt(placeholder, ui(16f, 500, Palette.Slate), maxLines = 1)
            BasicTextField(
                value, onChange,
                Modifier.fillMaxWidth().focusRequester(focus).onFocusChanged { focused = it.isFocused },
                textStyle = ui(16f, 600, Palette.Ink),
                singleLine = true,
                cursorBrush = SolidColor(Palette.Blue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            )
        }
        AnimatedContent(value.isEmpty(), transitionSpec = { (fadeIn(tween(200)) + scaleIn(tween(260), 0.7f)) togetherWith fadeOut(tween(120)) }, label = "trail") { empty ->
            if (empty) {
                Box(
                    Modifier.size(44.dp).tap(pressedScale = 0.9f, onClick = onSubmit)
                        .shadows(CircleShape, Shadows.BlueSmall).background(Grad.Blue, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.ArrowRight, 20.dp, Color.White, 2.2f) }
            } else {
                Box(Modifier.size(44.dp).tap(pressedScale = 0.88f) { onChange("") }, contentAlignment = Alignment.Center) {
                    Box(Modifier.size(26.dp).background(Palette.Disabled, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Close, 14.dp, Palette.Slate, 2.6f)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductResults(query: String, filters: ProductQuery, onFilters: () -> Unit, onResults: (Boolean) -> Unit) {
    val store = LocalStore.current
    val request = filters.copy(search = query)
    // Cached per search, so coming back from a product shows the same list instantly.
    val resource = rememberResource("search", request, cacheKey = "search:$request") { store.api.products(request) }
    // Results animate in when a search returns them, not when the screen is shown again.
    val intro = rememberDataIntro(resource.state is Load.Ready, request)
    LaunchedEffect(resource.state) { (resource.state as? Load.Ready)?.let { onResults(it.value.isNotEmpty()) } }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 40.dp + navBarBottom()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item("filters") { FilterBar(filters, onFilters) }
        when (val state = resource.state) {
            Load.Loading -> items(4) { RowSkeleton(height = 124.dp) }
            is Load.Failed -> item("error") { ErrorState(state.error, { resource.reload() }) }
            is Load.Ready -> {
                val results = state.value
                if (results.isEmpty()) {
                    item("empty") {
                        MessageState(
                            Icons.Search, stringResource(Res.string.no_results, query),
                            stringResource(Res.string.no_results_body),
                            Modifier.animateItem(),
                        )
                    }
                } else {
                    item("count") {
                        val suffix = stringResource(Res.string.results_for, query)
                        Txt(
                            buildAnnotatedString {
                                pushStyle(SpanStyle(color = Palette.Ink, fontWeight = FontWeight.W800))
                                append(pluralStringResource(Res.plurals.results_count, results.size, results.size))
                                pop()
                                append(" $suffix")
                            },
                            ui(14f, 700, Palette.Slate),
                            Modifier.animateItem(),
                        )
                    }
                    itemsIndexed(results, key = { _, p -> p.id }) { i, p ->
                        WithIntro(intro) {
                            ProductListCard(p, "search", Modifier.animateItem().enter(Enter.Slide, 80 + i.coerceAtMost(6) * 70))
                        }
                    }
                }
                item("request") { WithIntro(intro) { RequestBanner(Modifier.animateItem().padding(top = 2.dp).enter(Enter.Zoom, 200)) } }
            }
        }
    }
}

@Composable
private fun CompanyResults(query: String) {
    val store = LocalStore.current
    val resource = rememberResource("brands", cacheKey = "brands") { store.api.brands() }
    val intro = rememberDataIntro(resource.state is Load.Ready)
    val q = query.trim()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 40.dp + navBarBottom()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (val state = resource.state) {
            Load.Loading -> items(3) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CompanyCardSkeleton(Modifier.weight(1f))
                    CompanyCardSkeleton(Modifier.weight(1f))
                }
            }
            is Load.Failed -> item("error") { ErrorState(state.error, { resource.reload() }) }
            is Load.Ready -> {
                val companies = if (q.isEmpty()) state.value else state.value.filter { it.name.contains(q, ignoreCase = true) }
                if (companies.isEmpty()) {
                    item("none") { Txt(stringResource(Res.string.no_companies, q), ui(14f, 700, Palette.Slate)) }
                }
                if (companies.isNotEmpty()) {
                    item("count") {
                        Txt(
                            pluralStringResource(Res.plurals.companies_count, companies.size, companies.size),
                            ui(13f, 600, Palette.Slate),
                        )
                    }
                }
                // Two to a row, 12 apart; both cards in a row take the taller one's height.
                itemsIndexed(companies.chunked(2), key = { _, row -> row.first().id }) { r, row ->
                    WithIntro(intro) {
                        Row(
                            Modifier.animateItem().fillMaxWidth().height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            row.forEachIndexed { c, brand -> CompanyCard(brand, r * 2 + c, Modifier.weight(1f)) }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item("request") { RequestBanner(Modifier.animateItem().padding(top = 4.dp)) }
    }
}

/**
 * A company: a plate that takes the company's own colour as a soft gradient, a gradient monogram tile,
 * a faint oversized initial bleeding off the corner and a small arrow as the tap hint; the name underneath.
 */
@Composable
private fun CompanyCard(brand: com.medget.data.Brand, i: Int, modifier: Modifier) {
    val nav = LocalNav.current
    val tint = Color(brand.tint)
    val ink = Color(brand.ink)
    Column(
        modifier.fillMaxHeight().enter(Enter.Rise, 60 + i.coerceAtMost(8) * 50)
            .tap(pressedScale = 0.97f) { nav.go(ProductListRoute(ListKind.Brand, brand.name, brand.name)) }
            .card(RoundedCornerShape(24.dp)).padding(8.dp),
    ) {
        Box(
            Modifier.fillMaxWidth().height(88.dp).clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(tint, lerp(tint, ink, 0.16f)))),
        ) {
            Txt(
                brand.initial, display(96f, 800, ink.copy(alpha = 0.08f)),
                Modifier.align(Alignment.BottomEnd).offset(x = 12.dp, y = 8.dp),
            )
            Box(
                Modifier.align(Alignment.CenterStart).padding(start = 12.dp).size(48.dp)
                    .background(Brush.linearGradient(listOf(lerp(ink, Color.White, 0.18f), ink)), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Txt(brand.initial, display(22f, color = Color.White))
            }
            Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp).background(Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.ArrowRight, 14.dp, ink, 2.4f)
            }
        }
        Txt(
            brand.name, ui(13.5f, 700, Palette.Ink, 18f),
            Modifier.padding(start = 6.dp, end = 6.dp, top = 11.dp, bottom = 6.dp),
            maxLines = 3,
        )
    }
}

/** Placeholder with the shape of a company card. */
@Composable
private fun CompanyCardSkeleton(modifier: Modifier) {
    Column(modifier.card(RoundedCornerShape(24.dp)).padding(8.dp)) {
        Bone(null, 88.dp, radius = 18.dp)
        Column(Modifier.padding(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Bone(null, 12.dp)
            Bone(70.dp, 12.dp)
        }
    }
}

/** Shortcut to the Request Product form, shown under search results and catalogue lists. */
@Composable
fun RequestBanner(modifier: Modifier = Modifier) {
    val nav = LocalNav.current
    DeepPanel(
        modifier.fillMaxWidth().height(132.dp).tap(pressedScale = 0.98f) { nav.go(RequestRoute) },
        orbs = arrayOf(Orb(220.dp, right = (-50).dp, top = (-70).dp, fill = 0.10f, rim = 0.2f)),
        sweepDelay = 2000,
    ) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Txt(stringResource(Res.string.cant_find), display(19f, color = Color.White, lineHeight = 24f), Modifier.widthIn(max = 170.dp))
            Row(
                Modifier.height(40.dp)
                    .shadows(RoundedCornerShape(20.dp), Shadows.WhitePill)
                    .background(Color.White, RoundedCornerShape(20.dp)).padding(start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Txt(stringResource(Res.string.request_product), ui(14f, 800, Palette.BlueDeep))
                Icon(Icons.ArrowRight, 18.dp, Palette.BlueDeep, 2.2f)
            }
        }
        ArtImage(
            BoxArt("", motif = BoxMotif.Question, palette = BoxPalette.Mystery),
            Modifier.align(Alignment.TopEnd).padding(end = 18.dp, top = 16.dp).size(90.dp, 100.dp).floating(5000),
        )
    }
}

// =============================================================================================
// Product details
// =============================================================================================

private object HeroBrush : ShaderBrush() {
    override fun createShader(size: Size): Shader = RadialGradientShader(
        center = Offset(size.width * 0.5f, size.height * 0.42f),
        radius = size.width * 0.7f,
        colors = listOf(Color.White, Color(0xFFF2F5FB), Color(0xFFE3E8F4)),
        colorStops = listOf(0f, 0.56f, 1f),
    )
}

@Composable
fun ProductScreen(route: ProductRoute) {
    SystemBarIcons(light = false)
    val nav = LocalNav.current
    val store = LocalStore.current
    // Opened from a card, the product is already cached (Store.primeProduct): no loading flash.
    val resource = rememberResource("product", route.id, cacheKey = store.productCacheKey(route.id)) { store.api.product(route.id) }
    val product = resource.value
    val list = rememberLazyListState()
    val scrolled by remember { derivedStateOf { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 8 } }
    val frost by animateFloatAsState(if (scrolled) 1f else 0f, tween(260), label = "frost")
    val top = headerTop()

    ScreenSurface(glow = 0.22f, glowHeight = 360.dp) {
        if (product == null) {
            Box(Modifier.fillMaxSize()) {
                when (val state = resource.state) {
                    is Load.Failed -> ErrorState(state.error, { resource.reload() }, Modifier.align(Alignment.Center))
                    else -> Column(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = top + 56.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Bone(null, 276.dp, radius = 32.dp)
                        Bone(null, 150.dp, radius = 24.dp)
                        Bone(null, 72.dp, radius = 24.dp)
                    }
                }
                ProductTopBar(Modifier.padding(start = 16.dp, end = 16.dp, top = top))
            }
            return@ScreenSurface
        }
        ProductContent(product, route, list, top)
        // Sticky header that frosts over once content scrolls beneath it.
        ProductTopBar(
            Modifier.fillMaxWidth().drawBehind {
                if (frost > 0f) {
                    drawRect(Palette.Canvas.copy(alpha = 0.94f * frost))
                    drawRect(Color(0x0F0A1033).copy(alpha = 0.06f * frost), Offset(0f, size.height - 1.dp.toPx()), Size(size.width, 1.dp.toPx()))
                }
            }.padding(start = 16.dp, end = 16.dp, top = top, bottom = 12.dp),
        )
        ProductActions(product, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ProductTopBar(modifier: Modifier) {
    val nav = LocalNav.current
    val store = LocalStore.current
    Row(modifier.fillMaxWidth().height(44.dp).enter(Enter.Rise, 40), verticalAlignment = Alignment.CenterVertically) {
        CircleButton(Icons.Back, nav::back, iconSize = 20.dp, size = 40.dp)
        Txt(
            stringResource(Res.string.product_details), display(18f), Modifier.weight(1f).padding(horizontal = 8.dp),
            align = TextAlign.Center, maxLines = 1, fit = true,
        )
        CircleButton(Icons.Bag, { nav.tab(Tab.Cart) }, badge = store.cart.size, iconSize = 20.dp, size = 40.dp)
    }
}

@Composable
private fun ProductContent(product: Product, route: ProductRoute, list: androidx.compose.foundation.lazy.LazyListState, top: androidx.compose.ui.unit.Dp) {
    val nav = LocalNav.current
    val store = LocalStore.current
    val similar = rememberResource("similar", product.id, cacheKey = "similar:${product.id}") {
        store.api.products(ProductQuery(categories = listOf(product.categoryId))).filter { it.id != product.id && it.inStock }.take(8)
    }
    LazyColumn(
        state = list,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = top + 56.dp, bottom = 130.dp + navBarBottom()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item("hero") {
            val shape = RoundedCornerShape(32.dp)
            Box(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(276.dp).enter(Enter.Zoom, 100)
                    .shadows(shape, listOf(Elevation(1.dp, 2.dp, 0.dp, Color(0x0A0A1033)), Elevation(20.dp, 40.dp, (-24).dp, Color(0x66102060))))
                    .background(HeroBrush, shape),
            ) {
                Box(
                    Modifier.align(Alignment.Center).offset(y = (-11).dp).size(268.dp)
                        .background(Color.White.copy(alpha = 0.25f), CircleShape)
                        .border(1.dp, Palette.Blue.copy(alpha = 0.08f), CircleShape),
                )
                Box(
                    Modifier.align(Alignment.Center).offset(y = (-11).dp).size(196.dp)
                        .background(Color.White.copy(alpha = 0.45f), CircleShape)
                        .border(1.dp, Palette.Blue.copy(alpha = 0.1f), CircleShape),
                )
                if (product.discount > 0) {
                    // Out of stock: the same grey badge the list card shows, never a bright red offer.
                    val live = product.inStock
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(16.dp).height(30.dp)
                            .then(
                                if (live) Modifier.shadows(RoundedCornerShape(15.dp), listOf(Elevation(8.dp, 16.dp, (-8).dp, Color(0xB3C81428)))).background(Grad.Red, RoundedCornerShape(15.dp))
                                else Modifier.background(Palette.Disabled, RoundedCornerShape(15.dp)),
                            )
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Txt(stringResource(Res.string.percent_off, "${product.discount}%"), ui(13f, 800, if (live) Color.White else Palette.Slate)) }
                }
                ProductShot(
                    product, 184.dp,
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp)
                        .graphicsLayer {
                            // Gentle parallax: the shot lags and settles as the page scrolls.
                            val y = if (list.firstVisibleItemIndex == 0) list.firstVisibleItemScrollOffset.toFloat() else 0f
                            translationY = y * 0.35f
                            val s = 1f - (y / 2400f).coerceAtMost(0.08f)
                            scaleX = s; scaleY = s
                        }
                        .floating(5000, phaseMs = 1000),
                    reflection = 30.dp,
                    reflectionAlpha = 0.14f,
                    sharedKey = artKey(route.origin, product.id),
                )
            }
        }
        item("info") {
            Column(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth().enter(Enter.Rise, 200)
                    .card(RoundedCornerShape(24.dp)).padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp),
            ) {
                Txt(product.name, display(21f, lineHeight = 28f))
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Txt(taka(product.price), display(32f, lineHeight = 38f, tracking = -0.03f), Modifier.weight(1f, fill = false), maxLines = 1, fit = true)
                        Txt(taka(product.mrp), ui(15f, 600, Palette.Slate), Modifier.padding(bottom = 6.dp).weight(1f, fill = false), maxLines = 1, strike = true, fit = true)
                    }
                    if (product.discount > 0) {
                        TintChip(stringResource(Res.string.save_percent, "${product.discount}%"), Icons.Tag, height = 32.dp, fontSize = 13f)
                    }
                }
            }
        }
        item("stock") { StockCard(product, Modifier.padding(horizontal = 16.dp).enter(Enter.Rise, 260)) }
        if (product.packSize.isNotBlank() || product.genericName.isNotBlank() || product.description.isNotBlank()) {
            item("about") {
                Column(
                    Modifier.padding(horizontal = 16.dp).fillMaxWidth().enter(Enter.Rise, 300)
                        .card(RoundedCornerShape(24.dp)).padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Txt(stringResource(Res.string.about_product), ui(16f, 800))
                    if (product.packSize.isNotBlank()) DetailRow(Icons.Kit, stringResource(Res.string.pack_size), product.packSize)
                    if (product.genericName.isNotBlank()) DetailRow(Icons.Info, stringResource(Res.string.generic_name), product.genericName)
                    if (product.description.isNotBlank()) {
                        Hairline()
                        Txt(product.description, ui(14f, 500, Palette.Body, 21f))
                    }
                }
            }
        }
        item("maker") {
            Row(
                Modifier.padding(horizontal = 16.dp).fillMaxWidth().enter(Enter.Rise, 340)
                    .tap(pressedScale = 0.98f) { nav.go(ProductListRoute(ListKind.Brand, product.company, product.company)) }
                    .card(RoundedCornerShape(24.dp)).padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                IconTile(Icons.Building, size = 48.dp, radius = 14.dp, bg = Palette.Mist, fg = Palette.Body, iconSize = 22.dp, stroke = 1.9f)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Overline(stringResource(Res.string.manufacturer))
                    Txt(product.company, ui(14f, 700, Palette.Ink, 20f), maxLines = 1)
                }
                Box(Modifier.size(40.dp).glass(CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.ChevronRight, 18.dp, Palette.Blue, 2.4f)
                }
            }
        }
        val others = similar.value.orEmpty()
        if (others.isNotEmpty()) {
            item("similarHead") {
                SectionHeader(
                    stringResource(Res.string.similar_products), Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp).enter(Enter.Rise, 380),
                    action = null,
                )
            }
            item("similar") {
                LazyRow(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(others, key = { _, p -> p.id }) { i, p ->
                        ProductCard(p, "similar-${product.id}", Modifier.width(172.dp).enter(Enter.Rise, 440 + i.coerceAtMost(3) * 60))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(icon: com.medget.design.IconSpec, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        IconTile(icon, size = 36.dp, radius = 11.dp, iconSize = 17.dp)
        Column(Modifier.weight(1f)) {
            Overline(label)
            Txt(value, ui(14f, 700, Palette.Ink, 19f))
        }
    }
}

/**
 * Quantity and Add to Cart, pinned to the bottom. While the product is in the bag the stepper IS the bag's
 * quantity (and the button reads View Cart); before that it picks how many to add. Capped by the stock on hand.
 */
@Composable
private fun ProductActions(product: Product, modifier: Modifier) {
    val nav = LocalNav.current
    val store = LocalStore.current
    var qty by rememberSaveable { mutableIntStateOf(1) }
    val inCart = store.qty(product.id)
    val shown = if (inCart > 0) inCart else qty
    val limit = limitMessage(product)
    ActionBar(modifier) {
        if (product.inStock) {
            Stepper(
                shown,
                onDec = { if (inCart > 1) store.setQty(product, inCart - 1) else if (inCart == 0) qty = (qty - 1).coerceAtLeast(1) },
                onInc = {
                    when {
                        shown >= product.maxOrder -> store.say(limit)
                        inCart > 0 -> store.setQty(product, inCart + 1)
                        else -> qty += 1
                    }
                },
                width = 128.dp, height = 56.dp, canIncrease = shown < product.maxOrder,
            )
            AnimatedContent(
                inCart > 0,
                Modifier.weight(1f),
                transitionSpec = { (fadeIn(tween(200)) + scaleIn(tween(450, easing = Ease.Spring), 0.8f)) togetherWith fadeOut(tween(150)) },
                label = "add",
            ) { isAdded ->
                if (isAdded) {
                    Row(
                        Modifier.fillMaxWidth().height(56.dp).tap(pressedScale = 0.96f) { nav.tab(Tab.Cart) }
                            .shadows(RoundedCornerShape(28.dp), listOf(Elevation(12.dp, 24.dp, (-10).dp, Color(0xB31F4FE0))))
                            .background(Grad.Deep, RoundedCornerShape(28.dp)).padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(28.dp).background(Color.White.copy(alpha = 0.2f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Check, 16.dp, Color.White, 2.8f)
                        }
                        Txt(stringResource(Res.string.view_cart), ui(16f, 800, Color.White))
                        Icon(Icons.ArrowRight, 18.dp, Color.White, 2.4f)
                    }
                } else {
                    PrimaryButton(
                        stringResource(Res.string.add_to_cart), { store.add(product, qty) }, Modifier.fillMaxWidth(),
                        leading = Icons.Bag,
                    )
                }
            }
        } else {
            PrimaryButton(stringResource(Res.string.out_of_stock), {}, Modifier.weight(1f), enabled = false, leading = Icons.Ban)
        }
    }
}
@Composable
private fun StockCard(product: Product, modifier: Modifier) {
    val shape = RoundedCornerShape(24.dp)
    val inStock = product.inStock
    Row(
        modifier.fillMaxWidth()
            .then(
                if (inStock) Modifier.background(Grad.StockTint, shape).border(1.dp, Color(0xFFD3DFFB), shape)
                else Modifier.background(Palette.RedTint, shape).border(1.dp, Color(0xFFF6C9D0), shape),
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (inStock) {
            BlueTile(Icons.Check, size = 44.dp, radius = 14.dp, iconSize = 22.dp)
        } else {
            Box(
                Modifier.size(44.dp).background(Grad.Red, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Ban, 22.dp, Color.White, 2.4f) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Txt(
                stringResource(if (inStock) Res.string.in_stock else Res.string.out_of_stock),
                ui(16f, 800, if (inStock) Palette.BlueDeep else Palette.RedDeep, 20f),
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Kit, 15.dp, Palette.Body, 2f)
                val units = product.units
                Txt(
                    when {
                        !inStock -> stringResource(Res.string.unavailable)
                        units != null -> pluralStringResource(Res.plurals.units_available, units, units)
                        else -> stringResource(Res.string.available_to_order)
                    },
                    ui(13f, 600, Palette.Body, 18f),
                )
            }
        }
    }
}
