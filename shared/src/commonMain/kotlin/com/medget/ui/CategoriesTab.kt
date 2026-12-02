package com.medget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.medget.ListKind
import com.medget.LocalNav
import com.medget.ProductListRoute
import com.medget.SearchRoute
import com.medget.data.Category
import com.medget.data.Load
import com.medget.data.LocalStore
import com.medget.data.Tab
import com.medget.data.rememberResource
import com.medget.design.Art
import com.medget.design.ArtImage
import com.medget.design.Bone
import com.medget.design.Brand as BrandMark
import com.medget.design.CircleButton
import com.medget.design.DeepPanel
import com.medget.design.Enter
import com.medget.design.ErrorState
import com.medget.design.Icon
import com.medget.design.Icons
import com.medget.design.Orb
import com.medget.design.Palette
import com.medget.design.ScreenSurface
import com.medget.design.Shadows
import com.medget.design.Txt
import com.medget.design.WashBrush
import com.medget.design.WithIntro
import com.medget.design.artSize
import com.medget.design.card
import com.medget.design.categoryArt
import com.medget.design.display
import com.medget.design.floating
import com.medget.design.glass
import com.medget.design.headerTop
import com.medget.design.rememberDataIntro
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.categories
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import com.medget.design.enter
import com.medget.design.shadows

// The Categories tab: the category mosaic.
// =============================================================================================
// Categories
// =============================================================================================

@Composable
fun CategoriesTab() {
    val store = LocalStore.current
    val nav = LocalNav.current
    val categories = rememberResource("categories", cacheKey = "categories") { store.api.categories() }
    val intro = rememberDataIntro(categories.state is Load.Ready)
    ScreenSurface {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = headerTop(), bottom = tabBarClearance() + FabClearance),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(Modifier.fillMaxWidth().height(44.dp).enter(Enter.Rise, 50), verticalAlignment = Alignment.CenterVertically) {
                Txt(stringResource(Res.string.categories), display(30f, lineHeight = 36f, tracking = -0.03f), Modifier.weight(1f))
                CircleButton(Icons.Search, { nav.go(SearchRoute()) })
            }
            when (val s = categories.state) {
                is Load.Ready -> WithIntro(intro) { CategoryMosaic(s.value) }
                Load.Loading -> {
                    Bone(null, 184.dp, Modifier.padding(top = 8.dp), radius = 28.dp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Bone(null, 248.dp, Modifier.weight(1f), radius = 24.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Bone(null, 118.dp, radius = 16.dp)
                            Bone(null, 118.dp, radius = 16.dp)
                        }
                    }
                    Bone(null, 124.dp, radius = 24.dp)
                }
                is Load.Failed -> ErrorState(s.error, { categories.reload() }, Modifier.padding(top = 40.dp))
            }
        }
    }
}

/**
 * Lays out whatever categories the server sends: the first as a deep-blue hero, the next three as
 * a tall card beside two small ones, and the rest as wide cards.
 */
@Composable
private fun CategoryMosaic(categories: List<Category>) {
    val nav = LocalNav.current
    val open = { c: Category -> nav.go(ProductListRoute(ListKind.Category, c.id, c.name)) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        categories.firstOrNull()?.let { hero ->
            DeepPanel(
                Modifier.padding(top = 8.dp).fillMaxWidth().height(184.dp).enter(Enter.Zoom, 120)
                    .tap(pressedScale = 0.98f) { open(hero) },
                orbs = arrayOf(
                    Orb(250.dp, right = (-60).dp, top = (-80).dp, fill = 0.10f, rim = 0.2f),
                    Orb(240.dp, left = (-60).dp, bottom = (-140).dp, fill = 0.06f, rim = 0.12f),
                ),
                sweepPeriod = 7000, sweepDelay = 1400,
            ) {
                ArrowChip(Modifier.padding(start = 22.dp, top = 20.dp), onBlue = true)
                Txt(
                    hero.name, display(30f, color = Color.White, lineHeight = 34f, tracking = -0.03f),
                    Modifier.align(Alignment.BottomStart).padding(22.dp).fillMaxWidth(0.62f), fit = true,
                )
                val art = categoryArt(hero.art)
                val dims = artSize(art, 160.dp)
                ArtImage(art, Modifier.align(Alignment.TopEnd).padding(end = 18.dp, top = 10.dp).size(dims.width, dims.height).floating(6000))
            }
        }
        val mosaic = categories.drop(1).take(3)
        if (mosaic.size == 3) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val tall = mosaic[0]
                CategoryCard(Color(tall.tint), Modifier.weight(1f).height(248.dp).enter(Enter.Zoom, 200), { open(tall) }) {
                    val art = categoryArt(tall.art)
                    val dims = artSize(art, 150.dp)
                    ArtImage(
                        art,
                        Modifier.align(Alignment.TopCenter).padding(top = 14.dp)
                            .size(dims.width.coerceAtMost(150.dp), dims.height).floating(5000),
                    )
                    Row(
                        Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 16.dp, end = 12.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Txt(tall.name, ui(16f, 800, Palette.Ink, 20f), Modifier.weight(1f).padding(end = 6.dp), fit = true)
                        ArrowChip()
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallCategory(mosaic[1], 5400, 400, 260) { open(mosaic[1]) }
                    SmallCategory(mosaic[2], 5800, 800, 320) { open(mosaic[2]) }
                }
            }
        }
        val rest = if (mosaic.size == 3) categories.drop(4) else categories.drop(1)
        rest.forEachIndexed { i, c -> WideCategory(c, 380 + i * 60, 6200 + i * 400) { open(c) } }
    }
}

@Composable
private fun CategoryCard(
    tint: Color,
    modifier: Modifier,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    val wash = remember(tint) { WashBrush(tint) }
    Box(
        modifier.tap(pressedScale = 0.97f, onClick = onClick).shadows(shape, Shadows.Card).clip(shape).background(wash),
        content = content,
    )
}

@Composable
private fun SmallCategory(category: Category, period: Int, phase: Int, delay: Int, onClick: () -> Unit) {
    CategoryCard(Color(category.tint), Modifier.fillMaxWidth().height(118.dp).enter(Enter.Zoom, delay), onClick) {
        ArrowChip(Modifier.padding(14.dp))
        val art = categoryArt(category.art)
        val dims = artSize(art, 62.dp)
        ArtImage(art, Modifier.align(Alignment.TopEnd).padding(end = 10.dp, top = 8.dp).size(dims.width, dims.height).floating(period, phaseMs = phase))
        Txt(
            category.name, ui(15f, 800, Palette.Ink, 19f),
            Modifier.align(Alignment.BottomStart).padding(start = 14.dp, end = 12.dp, bottom = 12.dp), fit = true,
        )
    }
}

@Composable
private fun WideCategory(category: Category, delay: Int, period: Int, onClick: () -> Unit) {
    CategoryCard(Color(category.tint), Modifier.fillMaxWidth().height(124.dp).enter(Enter.Zoom, delay), onClick) {
        Column(
            Modifier.align(Alignment.CenterStart).padding(start = 16.dp).height(96.dp).fillMaxWidth(0.6f),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            ArrowChip()
            Txt(category.name, ui(16f, 800, Palette.Ink, 20f), fit = true)
        }
        val art = categoryArt(category.art)
        val dims = artSize(art, 100.dp)
        ArtImage(
            art,
            Modifier.align(Alignment.CenterEnd).padding(end = 22.dp).size(dims.width.coerceAtMost(130.dp), dims.height)
                .floating(period, phaseMs = 1200),
        )
    }
}

@Composable
private fun ArrowChip(modifier: Modifier = Modifier, onBlue: Boolean = false) {
    Box(
        modifier.size(34.dp).then(
            if (onBlue) Modifier.background(Color.White.copy(alpha = 0.18f), CircleShape)
            else Modifier.glass(CircleShape),
        ),
        contentAlignment = Alignment.Center,
    ) { Icon(Icons.ArrowUpRight, 16.dp, if (onBlue) Color.White else Palette.Blue, 2.2f) }
}
