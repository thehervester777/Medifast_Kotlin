package com.medget.design

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.shadow.DropShadowPainter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * The design's CSS box-shadows, made cheap enough for 120 Hz.
 *
 * Blurring is the expensive part, so each distinct shadow (shape, size, layers) is blurred once into
 * a small bitmap and kept in an app-wide cache; drawing it afterwards is a single scaled image.
 * Identical cards share one bitmap, and screens rebuilt on navigating back find theirs ready.
 * Bitmaps are rendered at up to 1/4 resolution: a blur loses nothing when scaled back up.
 * Hairline contact shadows (blur ≤ 3dp) need no blur at all and are drawn as plain shapes.
 */
internal fun Modifier.cachedShadows(shape: Shape, layers: List<Elevation>): Modifier =
    this then CachedShadowElement(shape, layers)

private data class CachedShadowElement(val shape: Shape, val layers: List<Elevation>) :
    ModifierNodeElement<CachedShadowNode>() {
    override fun create() = CachedShadowNode(shape, layers)
    override fun update(node: CachedShadowNode) {
        node.shape = shape
        node.layers = layers
        node.outline = null
        node.invalidateDraw()
    }
}

private val HairlineBlur = 3.dp

private class CachedShadowNode(var shape: Shape, var layers: List<Elevation>) : Modifier.Node(), DrawModifierNode {
    var outline: Outline? = null
    private var outlineSize = Size.Unspecified

    override fun ContentDrawScope.draw() {
        if (size.width > 0f && size.height > 0f) drawShadows()
        drawContent()
    }

    private fun DrawScope.drawShadows() {
        for (e in layers) {
            if (e.blur > HairlineBlur) continue
            if (outline == null || outlineSize != size) {
                outline = shape.createOutline(size, layoutDirection, this)
                outlineSize = size
            }
            translate(0f, e.y.toPx()) { drawOutline(outline!!, e.color) }
        }
        val baked = ShadowCache.obtain(shape, layers, size, this, layoutDirection) ?: return
        drawImage(
            baked.image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(baked.image.width, baked.image.height),
            dstOffset = IntOffset(-baked.pad, -baked.pad),
            dstSize = IntSize(baked.image.width * baked.scale, baked.image.height * baked.scale),
            filterQuality = FilterQuality.Low,
        )
    }
}

private class Baked(val image: ImageBitmap, val pad: Int, val scale: Int)

private data class ShadowKey(
    val shape: Shape,
    val layers: List<Elevation>,
    val width: Int,
    val height: Int,
    val density: Float,
    val layoutDirection: LayoutDirection,
)

/** Least-recently-used cache of baked shadows. Drawing happens on one thread, so no locking. */
private object ShadowCache {
    private const val MaxEntries = 96
    private val entries = LinkedHashMap<ShadowKey, Baked?>()

    fun obtain(shape: Shape, layers: List<Elevation>, size: Size, density: Density, direction: LayoutDirection): Baked? {
        val key = ShadowKey(shape, layers, size.width.roundToInt(), size.height.roundToInt(), density.density, direction)
        if (entries.containsKey(key)) {
            val hit = entries.remove(key)
            entries[key] = hit
            return hit
        }
        val baked = bake(shape, layers.filter { it.blur > HairlineBlur }, size, density, direction)
        entries[key] = baked
        if (entries.size > MaxEntries) entries.remove(entries.keys.first())
        return baked
    }

    private fun bake(shape: Shape, layers: List<Elevation>, size: Size, density: Density, direction: LayoutDirection): Baked? {
        if (layers.isEmpty()) return null
        with(density) {
            // How far the softest layer reaches past the element.
            val pad = ceil(layers.maxOf { (it.blur * 1.2f + abs(it.y.value).dp + max(it.spread.value, 0f).dp).toPx() }).toInt() + 2
            // Render small: the sharpest layer still keeps ~5px of blur at the reduced size.
            val sharpest = layers.minOf { (it.blur * 0.87f * 0.7f).toPx() }
            val scale = (sharpest / 5f).toInt().coerceIn(1, 4)
            val width = ceil((size.width + 2 * pad) / scale).toInt()
            val height = ceil((size.height + 2 * pad) / scale).toInt()
            val image = ImageBitmap(width, height)
            val small = Density(density.density / scale, density.fontScale)
            CanvasDrawScope().draw(small, direction, Canvas(image), Size(width.toFloat(), height.toFloat())) {
                translate(pad / scale.toFloat(), pad / scale.toFloat()) {
                    val element = Size(size.width / scale, size.height / scale)
                    for (e in layers) {
                        for (shadow in e.split()) {
                            with(DropShadowPainter(shape, shadow)) { draw(element) }
                        }
                    }
                }
            }
            return Baked(image, pad, scale)
        }
    }
}

/**
 * One CSS shadow as Compose shadows. Compose blurs with sigma ≈ 0.577·radius but pads its shadow
 * bitmap by only `radius`, cutting every shadow off at ~1.7σ. That is invisible for faint shadows but
 * leaves a hard edge under strong colored glows, so those are split into fainter layers of graded
 * softness whose combined opacity matches the original. Radii are scaled by 0.87 so the blur width
 * matches CSS (sigma = blur / 2).
 */
private fun Elevation.split(): List<Shadow> {
    val alpha = color.alpha
    val radius = blur * 0.87f
    val offset = DpOffset(0.dp, y)
    val n = if (blur >= 16.dp && alpha > 0.25f) ceil(alpha / 0.14f).toInt().coerceIn(2, 6) else 1
    if (n == 1) return listOf(Shadow(radius = radius, color = color, spread = spread, offset = offset))
    val each = 1f - (1f - alpha).pow(1f / n)
    return List(n) { i ->
        val softness = 0.7f + 0.6f * i / (n - 1f)
        Shadow(radius = radius * softness, color = color.copy(alpha = each), spread = spread, offset = offset)
    }
}
