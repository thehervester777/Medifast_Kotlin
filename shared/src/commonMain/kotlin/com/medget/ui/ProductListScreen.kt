@file:OptIn(ExperimentalLayoutApi::class)

package com.medget.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.medget.ListKind
import com.medget.LocalNav
import com.medget.ProductListRoute
import com.medget.SystemBarIcons
import com.medget.data.Collection
import com.medget.data.Load
import com.medget.data.LocalStore
import com.medget.data.ProductQuery
import com.medget.data.rememberResource
import com.medget.design.Enter
import com.medget.design.ErrorState
import com.medget.design.Icons
import com.medget.design.MessageState
import com.medget.design.Palette
import com.medget.design.ProductCardSkeleton
import com.medget.design.ScreenSurface
import com.medget.design.TopBar
import com.medget.design.Txt
import com.medget.design.headerTop
import com.medget.design.navBarBottom
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.clear_filters
import com.medget.resources.good_discount
import com.medget.resources.list_empty
import com.medget.resources.list_empty_body
import com.medget.resources.list_empty_filtered
import com.medget.resources.new_products
import com.medget.resources.products_count
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import com.medget.design.enter

/**
 * Catalogue listing screen: shows products for one Category, one Brand,
 * Good Discount (>= 50% off), or New Arrivals (<= 30 days old).
 */
@Composable
fun ProductListScreen(route: ProductListRoute) {
    SystemBarIcons(light = false)
    val nav = LocalNav.current
    val store = LocalStore.current

    val initialQuery = remember(route) {
        when (route.kind) {
            ListKind.Category -> ProductQuery(categories = listOf(route.value))
            ListKind.Brand -> ProductQuery(brands = listOf(route.value))
            ListKind.GoodDiscount -> ProductQuery(collection = Collection.GoodDiscount)
            ListKind.NewArrivals -> ProductQuery(collection = Collection.NewArrivals)
        }
    }

    var query by remember(route) { mutableStateOf(initialQuery) }
    var filterOpen by remember { mutableStateOf(false) }

    // Cached, so returning from a product shows the page as it was instead of reloading it.
    val categoriesResource = rememberResource("categories", cacheKey = "categories") { store.api.categories() }
    val brandsResource = rememberResource("brands", cacheKey = "brands") { store.api.brands() }
    val productsResource = rememberResource("products_list", query, cacheKey = "products:$query", refreshKey = store.dataVersion) {
        store.api.products(query)
    }

    val categories = categoriesResource.value.orEmpty()
    val brands = brandsResource.value.orEmpty().map { it.name }

    val title = when {
        route.title.isNotBlank() -> route.title
        route.kind == ListKind.GoodDiscount -> stringResource(Res.string.good_discount)
        route.kind == ListKind.NewArrivals -> stringResource(Res.string.new_products)
        route.kind == ListKind.Category -> categories.firstOrNull { it.id == route.value }?.name ?: ""
        else -> route.value
    }

    val listState = rememberLazyListState()

    ScreenSurface {
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = headerTop(), bottom = 96.dp + navBarBottom()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item("topbar") {
                    Row(
                        Modifier.fillMaxWidth().enter(Enter.Rise, 60),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        TopBar(title, nav::back)
                    }
                }

                item("filterBar") {
                    FilterBar(
                        query = query,
                        onOpen = { filterOpen = true },
                        modifier = Modifier.fillMaxWidth().enter(Enter.Rise, 100),
                    )
                }

                when (val state = productsResource.state) {
                    is Load.Loading -> {
                        item("loading") {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                maxItemsInEachRow = 2,
                            ) {
                                repeat(6) {
                                    Box(Modifier.weight(1f)) {
                                        ProductCardSkeleton()
                                    }
                                }
                            }
                        }
                    }

                    is Load.Failed -> {
                        item("error") {
                            ErrorState(state.error, onRetry = { productsResource.reload() })
                        }
                    }

                    is Load.Ready -> {
                        val products = state.value
                        if (products.isEmpty()) {
                            item("empty") {
                                val filtered = query.filterCount > 0
                                MessageState(
                                    icon = if (filtered) Icons.Sliders else Icons.Kit,
                                    title = stringResource(if (filtered) Res.string.list_empty_filtered else Res.string.list_empty),
                                    body = stringResource(Res.string.list_empty_body),
                                    action = if (filtered) stringResource(Res.string.clear_filters) else null,
                                    onAction = { query = initialQuery.copy(sort = query.sort) },
                                )
                            }
                            item("request") {
                                RequestBanner(Modifier.fillMaxWidth().padding(top = 8.dp))
                            }
                        } else {
                            item("count") {
                                Txt(
                                    pluralStringResource(Res.plurals.products_count, products.size, products.size),
                                    ui(13f, 600, Palette.Slate),
                                )
                            }
                            val chunked = products.chunked(2)
                            items(chunked, key = { pair -> pair.first().id }) { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    for (product in row) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            ProductCard(product, origin = "list")
                                        }
                                    }
                                    if (row.size == 1) {
                                        Box(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                            item("request") {
                                RequestBanner(Modifier.fillMaxWidth().padding(top = 10.dp))
                            }
                        }
                    }
                }
            }

            // Floating cart button: only when the bag has something, and out of the way while the filter sheet is open.
            AnimatedVisibility(
                visible = store.cart.isNotEmpty() && !filterOpen,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 20.dp + navBarBottom()).zIndex(5f),
                enter = fadeIn(tween(200)) + scaleIn(tween(260), initialScale = 0.7f),
                exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.7f),
            ) { FloatingCartButton() }

            // Filter bottom sheet
            FilterSheet(
                visible = filterOpen,
                query = query,
                categories = categories,
                brands = brands,
                showCategories = route.kind != ListKind.Category,
                showBrands = route.kind != ListKind.Brand,
                onApply = { updated ->
                    query = updated
                    filterOpen = false
                },
                onDismiss = { filterOpen = false },
            )
        }
    }
}

