package com.medget.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medget.LocalNav
import com.medget.artKey
import com.medget.data.LocalStore
import com.medget.data.Product
import com.medget.design.AddOrStepper
import com.medget.design.CompanyLine
import com.medget.design.DiscountBadge
import com.medget.design.Ease
import com.medget.design.Icons
import com.medget.design.OutOfStockPill
import com.medget.design.Palette
import com.medget.design.PriceRow
import com.medget.design.ProductTile
import com.medget.design.TintChip
import com.medget.design.Txt
import com.medget.design.card
import com.medget.design.display
import com.medget.design.taka
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.limit_max
import com.medget.resources.limit_stock
import com.medget.resources.out_of_stock
import org.jetbrains.compose.resources.stringResource

/** Why the plus button stopped: the stock on hand, or the most that can be ordered at once. */
@Composable
fun limitMessage(product: Product): String =
    if (product.units != null) stringResource(Res.string.limit_stock, product.maxOrder) else stringResource(Res.string.limit_max, product.maxOrder)

/** Vertical product card used in shelves, grids and the similar-products rail. */
@Composable
fun ProductCard(product: Product, origin: String, modifier: Modifier = Modifier) {
    val store = LocalStore.current
    val nav = LocalNav.current
    val qty = store.qty(product.id)
    val limit = limitMessage(product)
    val shape = RoundedCornerShape(24.dp)
    // In the bag, the shot rises and shrinks a little so the stepper never covers it.
    val inBag = qty > 0 && product.inStock
    val lift by animateDpAsState(if (inBag) 42.dp else 0.dp, tween(380, easing = Ease.Emphasized), label = "lift")
    val artHeight by animateDpAsState(
        when {
            !product.inStock -> 74.dp
            inBag -> 76.dp
            else -> 92.dp
        },
        tween(380, easing = Ease.Emphasized), label = "art",
    )
    Column(
        modifier
            .tap(pressedScale = 0.97f) { nav.product(product, origin) }
            .card(shape)
            .padding(8.dp),
    ) {
        ProductTile(
            product, artHeight,
            Modifier.fillMaxWidth().height(132.dp),
            sharedKey = artKey(origin, product.id),
            lift = lift,
            reflection = if (inBag) 0.dp else 20.dp,
        ) {
            if (product.discount > 0) DiscountBadge(product.discount, muted = !product.inStock, modifier = Modifier.padding(8.dp))
            if (product.inStock) {
                AddOrStepper(
                    qty,
                    onAdd = { store.add(product) },
                    onInc = { if (qty >= product.maxOrder) store.say(limit) else store.add(product) },
                    onDec = { store.setQty(product, qty - 1) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).fillMaxWidth(),
                    stepperWidth = 108.dp,
                    canIncrease = qty < product.maxOrder,
                )
            } else {
                OutOfStockPill(Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
            }
        }
        Column(Modifier.padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            CompanyLine(product.company)
            // Always two lines tall so prices line up across a row, at any font size.
            Txt(product.name, ui(15f, 800, Palette.Ink, 20f, -0.01f), maxLines = 2, minLines = 2)
            PriceRow(product.price, product.mrp, muted = !product.inStock, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/** Horizontal product row used by search results. */
@Composable
fun ProductListCard(product: Product, origin: String, modifier: Modifier = Modifier) {
    val store = LocalStore.current
    val nav = LocalNav.current
    val qty = store.qty(product.id)
    val limit = limitMessage(product)
    // The row is as tall as its text needs (larger system fonts), and never shorter than the photo.
    Row(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .tap(pressedScale = 0.98f) { nav.product(product, origin) }
            .card(RoundedCornerShape(24.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ProductTile(
            product, if (product.inStock) 76.dp else 70.dp, Modifier.size(104.dp),
            sharedKey = artKey(origin, product.id),
        ) {
            if (product.discount > 0 && product.inStock) {
                DiscountBadge(product.discount, muted = false, modifier = Modifier.padding(6.dp))
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight().heightIn(min = 104.dp).padding(top = 4.dp, end = 4.dp)) {
            CompanyLine(product.company)
            Txt(product.name, ui(15f, 800, Palette.Ink, 20f, -0.01f), Modifier.padding(top = 2.dp), maxLines = 2)
            Box(Modifier.weight(1f).heightIn(min = 6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Txt(
                        taka(product.price), display(18f, color = if (product.inStock) Palette.Ink else Palette.Slate, lineHeight = 22f),
                        maxLines = 1, fit = true,
                    )
                    Txt(taka(product.mrp), ui(12f, 600, Palette.Slate, 16f), maxLines = 1, strike = true)
                }
                if (product.inStock) {
                    AddOrStepper(
                        qty,
                        onAdd = { store.add(product) },
                        onInc = { if (qty >= product.maxOrder) store.say(limit) else store.add(product) },
                        onDec = { store.setQty(product, qty - 1) },
                        modifier = Modifier.offset(x = 4.dp, y = 4.dp),
                        stepperWidth = 112.dp,
                        canIncrease = qty < product.maxOrder,
                    )
                } else {
                    TintChip(stringResource(Res.string.out_of_stock), Icons.Ban, height = 32.dp, fontSize = 12f)
                }
            }
        }
    }
}
