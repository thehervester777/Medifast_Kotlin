package com.medget.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import coil3.compose.AsyncImage
import com.medget.data.OrderLine
import com.medget.data.Product
import androidx.compose.ui.unit.dp

/** Illustrations for the sample catalogue, keyed by product id. */
private val ProductArts: Map<String, Art> = mapOf(
    "stonil" to BoxArt("Stonil", "325mg", BoxMotif.Capsule, BoxPalette.Blue),
    "moov" to TubeArt("Moov"),
    "betamesal" to BottleArt("Betamesal", "30 ml", "Lotion", redCap = false),
    "metryl" to BottleArt("Metryl", "60 ml", "Suspension", redCap = true),
    "d3" to VialArt("D3", "200000 IU"),
    "hpc" to BoxArt("HPC DS", "500mg/2ml", BoxMotif.Syringe, BoxPalette.Red, brandSize = 13f, subSize = 10.5f),
    "fexo" to BoxArt("Fexo", "30 Tablets", BoxMotif.Count, BoxPalette.Blue, count = "120"),
    "ambee-paracetamol" to BoxArt("Ambee", "500mg", BoxMotif.Capsule, BoxPalette.Blue),
    "ambee-cetirizine" to BoxArt("Ambee", "10mg", BoxMotif.Capsule, BoxPalette.Red),
    "sun-omeprazole" to BoxArt("Sun Pharma", "20mg", BoxMotif.Capsule, BoxPalette.Red, brandSize = 12f),
    "sun-metformin" to BoxArt("Sun Pharma", "Metformin", BoxMotif.Count, BoxPalette.Blue, count = "500", brandSize = 12f),
    "bio-azithromycin" to BoxArt("Biopharma", "500mg", BoxMotif.Capsule, BoxPalette.Blue, brandSize = 12.5f),
    "osl-calcium" to BottleArt("OSL", "30 tabs", "Calcium + D3", redCap = false),
    "osl-zinc" to BottleArt("OSL Zinc", "100 ml", "Syrup", redCap = true),
    "sun-ceftriaxone" to VialArt("Cef", "1 g"),
    "bio-insulin" to VialArt("Ins", "100 IU/ml"),
    "hand-sanitizer" to HygieneArt,
    "antiseptic" to BottleArt("Antiseptic", "500 ml", "Liquid", redCap = false),
    "hand-wash" to BottleArt("Hand Wash", "200 ml", "Liquid", redCap = true),
    "oral-pill" to PillPackArt,
    "condoms" to BoxArt("Comfort", "3 pieces", BoxMotif.Count, BoxPalette.Red, count = "3"),
    "thermometer" to ThermometerArt,
    "bp-monitor" to BoxArt("Medisure", "Monitor", BoxMotif.Count, BoxPalette.Blue, count = "BP", brandSize = 13f),
    "glucometer" to BoxArt("Medisure", "Glucometer", BoxMotif.Count, BoxPalette.Red, count = "GLU", brandSize = 13f),
)

private val CategoryArts: Map<String, Art> = mapOf(
    "capsule" to CapsuleArt,
    "syringe" to SyringeArt,
    "hygiene" to HygieneArt,
    "pillpack" to PillPackArt,
    "thermometer" to ThermometerArt,
)

/** The illustration for a product id, or a labelled carton when the catalogue has none. */
fun productArt(id: String, name: String): Art = ProductArts[id] ?: BoxArt(
    name.take(9), "", BoxMotif.Capsule,
    if (id.hashCode() % 2 == 0) BoxPalette.Blue else BoxPalette.Red,
    brandSize = if (name.length > 7) 12f else 14f,
)

fun productArt(product: Product): Art = productArt(product.id, product.name)

fun categoryArt(key: String): Art = CategoryArts[key] ?: CapsuleArt

/** Banner art sits on deep blue, so cartons get their darker contact shadow. */
fun bannerArt(key: String): Art = when (val art = ProductArts[key] ?: CategoryArts[key] ?: CapsuleArt) {
    is BoxArt -> art.copy(onDark = true)
    else -> art
}

/** Art box for a given height, keeping the illustration's own proportions. */
fun artSize(art: Art, height: Dp): DpSize = DpSize(height * (art.viewBox.width / art.viewBox.height), height)

/**
 * A product on the studio backdrop: the catalogue photo when the API supplies one, otherwise the
 * product's illustration standing on its reflection.
 */
@Composable
fun ProductShot(
    product: Product,
    height: Dp,
    modifier: Modifier = Modifier,
    reflection: Dp = 20.dp,
    reflectionAlpha: Float = 0.16f,
    sharedKey: String? = null,
    artModifier: Modifier = Modifier,
) {
    val url = product.imageUrl
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = product.name,
            contentScale = ContentScale.Fit,
            modifier = modifier.then(artModifier).sharedArt(sharedKey).size(height * 1.1f, height),
        )
    } else {
        val art = productArt(product)
        val dims = artSize(art, height)
        StudioArt(art, dims.width, dims.height, modifier, reflection, reflectionAlpha, sharedKey, artModifier)
    }
}

/**
 * A rounded studio tile holding a product shot, with room for overlays (badges, buttons).
 * [lift] raises the shot (e.g. above a stepper); [reflection] is the mirrored floor below it.
 */
@Composable
fun ProductTile(
    product: Product,
    artHeight: Dp,
    modifier: Modifier = Modifier,
    radius: Dp = 18.dp,
    sharedKey: String? = null,
    lift: Dp = 0.dp,
    reflection: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(radius)
    Box(modifier.clip(shape).background(StudioBrush)) {
        ProductShot(
            product, artHeight, Modifier.align(Alignment.BottomCenter).padding(bottom = lift),
            reflection = reflection, sharedKey = sharedKey,
        )
        content()
    }
}

/** Square thumbnail for an order line. */
@Composable
fun LineThumb(line: OrderLine, size: Dp = 52.dp, border: Color = Color.White, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.size(size).clip(shape).background(StudioBrush).border(2.dp, border, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (line.imageUrl != null) {
            AsyncImage(line.imageUrl, line.name, Modifier.size(size * 0.8f), contentScale = ContentScale.Fit)
        } else {
            val art = productArt(line.productId, line.name)
            val dims = artSize(art, size * 0.77f)
            ArtImage(art, Modifier.size(dims.width, dims.height))
        }
    }
}
