@file:OptIn(ExperimentalLayoutApi::class)

package com.medget.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.medget.LocalNav
import com.medget.data.Category
import com.medget.data.LocalStore
import com.medget.data.ProductQuery
import com.medget.data.SortOrder
import com.medget.data.Tab
import com.medget.design.CircleButton
import com.medget.design.CountBadge
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Grad
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.Icons
import com.medget.design.Overline
import com.medget.design.Palette
import com.medget.design.PrimaryButton
import com.medget.design.Shadows
import com.medget.design.TextLink
import com.medget.design.Txt
import com.medget.design.display
import com.medget.design.glass
import com.medget.design.navBarBottom
import com.medget.design.taka
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.any_price
import com.medget.resources.brand
import com.medget.resources.category
import com.medget.resources.filters
import com.medget.resources.price_range
import com.medget.resources.reset
import com.medget.resources.show_results
import com.medget.resources.sort_by
import com.medget.resources.sort_discount
import com.medget.resources.sort_newest
import com.medget.resources.sort_price_high
import com.medget.resources.sort_price_low
import com.medget.resources.sort_relevance
import kotlin.math.abs
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import com.medget.design.shadows

/** Upper end of the price slider; anything above counts as "and up". */
const val PRICE_CEILING = 4000
private const val PRICE_STEP = 50

@Composable
fun sortLabel(sort: SortOrder): String = stringResource(
    when (sort) {
        SortOrder.Relevance -> Res.string.sort_relevance
        SortOrder.PriceLowHigh -> Res.string.sort_price_low
        SortOrder.PriceHighLow -> Res.string.sort_price_high
        SortOrder.Discount -> Res.string.sort_discount
        SortOrder.Newest -> Res.string.sort_newest
    },
)

/** Pill toggle used for sort options, categories and brands. */
@Composable
fun Chip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    // Filter chip (ui.md 2.3): 20 corner, 13/800; the chosen one is solid blue with white text.
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier.height(40.dp).tap(pressedScale = 0.95f, haptic = true, onClick = onClick)
            .then(if (selected) Modifier.background(Palette.Blue, shape) else Modifier.background(Color.White, shape))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected) Icon(Icons.Check, 15.dp, Color.White, 2.6f)
        Txt(label, ui(13f, 800, if (selected) Color.White else Palette.Body), maxLines = 1)
    }
}

/** "Filters" and current-sort pills shown above a product list. */
@Composable
fun FilterBar(query: ProductQuery, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        // Sort & filter button (ui.md 2.3): glass, 40 high, 20 corner, 18 icon, 13/800 deep-blue label, a blue count bubble.
        Row(
            Modifier.height(40.dp).tap(pressedScale = 0.95f, onClick = onOpen).glass(RoundedCornerShape(20.dp)).padding(start = 14.dp, end = if (query.filterCount > 0) 10.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Sliders, 18.dp, Palette.BlueDeep, 2f)
            Txt(stringResource(Res.string.filters), ui(13f, 800, Palette.BlueDeep))
            if (query.filterCount > 0) {
                Box(
                    Modifier.defaultMinSize(minWidth = 20.dp).height(20.dp).background(Palette.Blue, RoundedCornerShape(10.dp)).padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) { Txt(query.filterCount.toString(), ui(11f, 800, Color.White)) }
            }
        }
        Row(
            Modifier.height(40.dp).tap(pressedScale = 0.95f, onClick = onOpen).glass(RoundedCornerShape(20.dp)).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Sort, 18.dp, Palette.BlueDeep, 2f)
            Txt(sortLabel(query.sort), ui(13f, 800, Palette.BlueDeep), maxLines = 1)
        }
    }
}

/** Two-thumb price slider. */
@Composable
fun PriceRangeSlider(min: Int, max: Int, onChange: (Int, Int) -> Unit, modifier: Modifier = Modifier) {
    val currentMin by rememberUpdatedState(min)
    val currentMax by rememberUpdatedState(max)
    val change by rememberUpdatedState(onChange)
    val thumb = 22.dp
    Box(
        modifier.fillMaxWidth().height(44.dp)
            .pointerInput(Unit) {
                val r = thumb.toPx() / 2
                fun valueAt(x: Float): Int {
                    val f = ((x - r) / (size.width - 2 * r)).coerceIn(0f, 1f)
                    return ((f * PRICE_CEILING) / PRICE_STEP).roundToInt() * PRICE_STEP
                }
                fun xOf(v: Int) = r + (size.width - 2 * r) * v / PRICE_CEILING.toFloat()
                var active = 0
                fun move(x: Float) {
                    val v = valueAt(x)
                    if (active == 0) change(v.coerceAtMost(currentMax - PRICE_STEP), currentMax)
                    else change(currentMin, v.coerceAtLeast(currentMin + PRICE_STEP))
                }
                detectHorizontalDragGestures(
                    onDragStart = { p -> active = if (abs(p.x - xOf(currentMin)) <= abs(p.x - xOf(currentMax))) 0 else 1 },
                ) { c, _ -> move(c.position.x) }
            }
            .pointerInput(Unit) {
                val r = thumb.toPx() / 2
                detectTapGestures { p ->
                    val f = ((p.x - r) / (size.width - 2 * r)).coerceIn(0f, 1f)
                    val v = ((f * PRICE_CEILING) / PRICE_STEP).roundToInt() * PRICE_STEP
                    if (abs(v - currentMin) <= abs(v - currentMax)) change(v.coerceAtMost(currentMax - PRICE_STEP), currentMax)
                    else change(currentMin, v.coerceAtLeast(currentMin + PRICE_STEP))
                }
            }
            .drawBehind {
                val r = thumb.toPx() / 2
                val y = size.height / 2
                val w = size.width - 2 * r
                val x0 = r + w * min / PRICE_CEILING.toFloat()
                val x1 = r + w * max / PRICE_CEILING.toFloat()
                val track = 5.dp.toPx()
                drawRoundRect(Palette.Mist, Offset(r, y - track / 2), Size(w, track), CornerRadius(track))
                drawRoundRect(Grad.Blue, Offset(x0, y - track / 2), Size(x1 - x0, track), CornerRadius(track))
                for (x in listOf(x0, x1)) {
                    drawCircle(Color(0x33102060), r + 2.dp.toPx(), Offset(x, y + 2.dp.toPx()))
                    drawCircle(Color.White, r, Offset(x, y))
                    drawCircle(Palette.Blue, r - 1.dp.toPx(), Offset(x, y), style = Stroke(2.dp.toPx()))
                    drawCircle(Palette.Blue, 4.dp.toPx(), Offset(x, y))
                }
            },
    )
}

/**
 * Bottom sheet for sorting and filtering a product list. Changes stay in a draft until
 * "Show results" applies them.
 */
@Composable
fun BoxScope.FilterSheet(
    visible: Boolean,
    query: ProductQuery,
    categories: List<Category>,
    brands: List<String>,
    onApply: (ProductQuery) -> Unit,
    onDismiss: () -> Unit,
    showCategories: Boolean = true,
    showBrands: Boolean = true,
) {
    var draft by remember { mutableStateOf(query) }
    LaunchedEffect(visible) { if (visible) draft = query }

    Sheet(
        visible, onDismiss, stringResource(Res.string.filters),
        trailing = {
            TextLink(
                stringResource(Res.string.reset),
                {
                    draft = ProductQuery(
                        search = query.search, collection = query.collection,
                        categories = if (showCategories) emptyList() else query.categories,
                        brands = if (showBrands) emptyList() else query.brands,
                    )
                },
                size = 13.5f,
            )
        },
    ) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FilterSection(stringResource(Res.string.sort_by)) {
                SortOrder.entries.forEach { s -> Chip(sortLabel(s), draft.sort == s) { draft = draft.copy(sort = s) } }
            }
            if (showCategories && categories.isNotEmpty()) {
                FilterSection(stringResource(Res.string.category)) {
                    categories.forEach { c ->
                        val on = c.id in draft.categories
                        Chip(c.name, on) {
                            draft = draft.copy(categories = if (on) draft.categories - c.id else draft.categories + c.id)
                        }
                    }
                }
            }
            if (showBrands && brands.isNotEmpty()) {
                FilterSection(stringResource(Res.string.brand)) {
                    brands.forEach { b ->
                        val on = draft.brands.any { it.equals(b, true) }
                        Chip(b, on) {
                            draft = draft.copy(brands = if (on) draft.brands.filterNot { it.equals(b, true) } else draft.brands + b)
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Overline(stringResource(Res.string.price_range), Modifier.weight(1f))
                    val lo = draft.minPrice ?: 0
                    val hi = draft.maxPrice
                    Txt(
                        if (draft.minPrice == null && hi == null) stringResource(Res.string.any_price)
                        else taka(lo) + " – " + (hi?.let { taka(it) } ?: (taka(PRICE_CEILING) + "+")),
                        ui(13.5f, 800, Palette.BlueDeep),
                    )
                }
                PriceRangeSlider(draft.minPrice ?: 0, draft.maxPrice ?: PRICE_CEILING, { lo, hi ->
                    draft = draft.copy(minPrice = lo.takeIf { it > 0 }, maxPrice = hi.takeIf { it < PRICE_CEILING })
                })
            }
        }
        Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp + navBarBottom())) {
            PrimaryButton(stringResource(Res.string.show_results), { onApply(draft) }, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun FilterSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Overline(title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

/** Blue round bag button with a live count; it bounces whenever something is added. */
@Composable
fun FloatingCartButton(modifier: Modifier = Modifier) {
    val store = LocalStore.current
    val nav = LocalNav.current
    val count = store.cart.size
    val bounce = remember { Animatable(1f) }
    var last by remember { mutableStateOf(count) }
    LaunchedEffect(count) {
        if (count > last) {
            bounce.snapTo(0.8f)
            bounce.animateTo(1f, spring(dampingRatio = 0.35f, stiffness = 420f))
        }
        last = count
    }
    Box(modifier.size(60.dp).graphicsLayer { scaleX = bounce.value; scaleY = bounce.value }) {
        Box(
            Modifier.size(56.dp).align(Alignment.Center)
                .tap(pressedScale = 0.9f, haptic = true) { nav.tab(Tab.Cart) }
                .shadows(CircleShape, Shadows.BlueButton)
                .background(Grad.Blue, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Bag, 24.dp, Color.White, 2f) }
        if (count > 0) CountBadge(count, Modifier.align(Alignment.TopEnd), ring = Color.White)
    }
}
