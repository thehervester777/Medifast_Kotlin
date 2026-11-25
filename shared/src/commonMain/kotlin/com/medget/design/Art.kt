package com.medget.design

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** Text drawn inside an illustration, positioned like SVG `<text text-anchor="middle">`. */
@Immutable
data class ArtText(
    val text: String,
    val x: Float,
    val y: Float,
    val size: Float,
    val weight: Int = 800,
    val color: Color = Color(0xFF0B1740),
    val display: Boolean = true,
)

/** A vector illustration in its own viewBox coordinate space. */
@Immutable
sealed interface Art {
    val viewBox: Rect
    val texts: List<ArtText> get() = emptyList()
}

enum class BoxPalette(
    val side: Pair<Color, Color>,
    val top: Pair<Color, Color>,
    val band: Pair<Color, Color>?,
    val stripe: Pair<Color, Color>,
    val edge: Color?,
) {
    Blue(
        Color(0xFF2B5BFF) to Color(0xFF0B2A94), Color(0xFFF4F7FF) to Color(0xFFD0DEFF),
        Color(0xFF1F4FE0) to Color(0xFF3B6BFF), Color(0xFFE02439) to Color(0xFFFF5C70), Color(0xFF0B2A94),
    ),
    Red(
        Color(0xFFE8344A) to Color(0xFF8F0F22), Color(0xFFFFF6F7) to Color(0xFFFFD3D9),
        Color(0xFFC41A30) to Color(0xFFEE4358), Color(0xFF1F4FE0) to Color(0xFF3B6BFF), Color(0xFF5A0716),
    ),
    Mystery(
        Color(0xFFE8344A) to Color(0xFF8F0F22), Color(0xFFF4F7FF) to Color(0xFFD0DEFF),
        null, Color(0xFFE02439) to Color(0xFFE02439), null,
    ),
}

enum class BoxMotif { Capsule, Syringe, Count, Question }

/** The isometric carton used for tablets and injections. */
@Immutable
data class BoxArt(
    val brand: String,
    val sub: String = "",
    val motif: BoxMotif = BoxMotif.Capsule,
    val palette: BoxPalette = BoxPalette.Blue,
    val count: String = "",
    val brandSize: Float = 14f,
    val subSize: Float = 11f,
    val onDark: Boolean = false,
) : Art {
    override val viewBox = Rect(24f, 56f, 200f, 252f)
    override val texts: List<ArtText> = buildList {
        if (palette.band != null) add(ArtText(brand, 84f, 110f, brandSize, color = Color.White))
        when (motif) {
            BoxMotif.Count -> {
                add(ArtText(count, 84f, 160f, 34f))
                add(ArtText(sub, 84f, 190f, 10.5f, 700, Color(0xFF44527F), display = false))
            }
            BoxMotif.Question -> add(ArtText("?", 84f, 170f, 64f, color = Palette.Blue))
            else -> if (sub.isNotEmpty()) add(ArtText(sub, 84f, 200f, subSize, 700, display = false))
        }
    }
}

/** Ointment tube (Moov). */
@Immutable
data class TubeArt(val brand: String) : Art {
    override val viewBox = Rect(10f, 6f, 110f, 250f)
    override val texts = listOf(ArtText(brand, 60f, 123f, 15f))
}

/** Injection vial (D3). */
@Immutable
data class VialArt(val brand: String, val sub: String) : Art {
    override val viewBox = Rect(14f, 4f, 106f, 228f)
    override val texts = listOf(
        ArtText(brand, 60f, 152f, 22f),
        ArtText(sub, 60f, 167f, 8f, 700, Color(0xFF5B6791), display = false),
    )
}

/** Lotion / suspension bottle. */
@Immutable
data class BottleArt(val brand: String, val volume: String, val form: String, val redCap: Boolean) : Art {
    override val viewBox = Rect(0f, 0f, 140f, 230f)
    override val texts = listOf(
        ArtText(brand, 70f, 111.5f, 11f, color = Color.White),
        ArtText(volume, 70f, 141f, 17f),
        ArtText(form, 70f, 157f, 9f, 700, Color(0xFF5B6791), display = false),
    )
}

data object CapsuleArt : Art { override val viewBox = Rect(0f, 0f, 240f, 270f) }
data object SyringeArt : Art { override val viewBox = Rect(0f, 0f, 240f, 240f) }
data object HygieneArt : Art { override val viewBox = Rect(0f, 0f, 130f, 230f) }
data object PillPackArt : Art { override val viewBox = Rect(0f, 0f, 180f, 190f) }
data object ThermometerArt : Art {
    override val viewBox = Rect(0f, 0f, 200f, 210f)
    override val texts = listOf(ArtText("36.8", 100f, 60f, 12f, 700, Color.White))
}
data object BagArt : Art { override val viewBox = Rect(0f, 20f, 220f, 250f) }
data object MagnifierArt : Art { override val viewBox = Rect(0f, 0f, 200f, 200f) }
data object AvatarArt : Art { override val viewBox = Rect(0f, 0f, 120f, 120f) }
data object LogoArt : Art { override val viewBox = Rect(0f, 0f, 76f, 74f) }

/** One text measurer for all illustrations; layouts are measured once per illustration in viewBox units. */
val LocalArtMeasurer = staticCompositionLocalOf<TextMeasurer> { error("Art measurer not provided") }

private val UnitDensity = Density(1f, 1f)

@Composable
fun ArtImage(art: Art, modifier: Modifier = Modifier) {
    val texts = rememberArtTexts(art)
    Spacer(modifier.drawBehind { drawArt(art, texts) })
}

@Composable
fun rememberArtTexts(art: Art): List<TextLayoutResult> {
    if (art.texts.isEmpty()) return emptyList()
    val measurer = LocalArtMeasurer.current
    val fonts = LocalFonts.current
    return remember(art, fonts) {
        art.texts.map { t ->
            measurer.measure(
                t.text,
                TextStyle(
                    fontFamily = if (t.display) fonts.sora else fonts.manrope,
                    fontWeight = FontWeight(t.weight),
                    fontSize = t.size.sp,
                    color = t.color,
                ),
                density = UnitDensity,
            )
        }
    }
}

/** Fits the illustration's viewBox into the draw area (SVG `xMidYMid meet`). */
fun DrawScope.drawArt(art: Art, texts: List<TextLayoutResult>) {
    val vb = art.viewBox
    val k = min(size.width / vb.width, size.height / vb.height)
    val ox = (size.width - vb.width * k) / 2f
    val oy = (size.height - vb.height * k) / 2f
    withTransform({
        translate(ox, oy)
        scale(k, k, Offset.Zero)
        translate(-vb.left, -vb.top)
    }) {
        when (art) {
            is BoxArt -> box(art, texts)
            is TubeArt -> tube(texts)
            is VialArt -> vial(texts)
            is BottleArt -> bottle(art, texts)
            CapsuleArt -> capsule()
            SyringeArt -> syringe()
            HygieneArt -> hygiene()
            PillPackArt -> pillPack()
            ThermometerArt -> thermometer(texts)
            BagArt -> bag()
            MagnifierArt -> magnifier()
            AvatarArt -> avatar()
            LogoArt -> logo()
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Drawing primitives in viewBox units
// ---------------------------------------------------------------------------------------------

private fun h(x0: Float, x1: Float, vararg stops: Pair<Float, Color>) =
    Brush.horizontalGradient(*stops, startX = x0, endX = x1)

private fun v(y0: Float, y1: Float, vararg stops: Pair<Float, Color>) =
    Brush.verticalGradient(*stops, startY = y0, endY = y1)

private fun lin(x0: Float, y0: Float, x1: Float, y1: Float, vararg stops: Pair<Float, Color>) =
    Brush.linearGradient(*stops, start = Offset(x0, y0), end = Offset(x1, y1))

private fun c(hex: Long, a: Float = 1f) = Color(hex).copy(alpha = a)

private fun DrawScope.rr(x: Float, y: Float, w: Float, hgt: Float, r: Float, brush: Brush, alpha: Float = 1f) =
    drawRoundRect(brush, Offset(x, y), Size(w, hgt), CornerRadius(r), alpha = alpha)

private fun DrawScope.rr(x: Float, y: Float, w: Float, hgt: Float, r: Float, color: Color, alpha: Float = 1f) =
    drawRoundRect(color, Offset(x, y), Size(w, hgt), CornerRadius(r), alpha = alpha)

private fun DrawScope.rrStroke(x: Float, y: Float, w: Float, hgt: Float, r: Float, color: Color, width: Float) =
    drawRoundRect(color, Offset(x, y), Size(w, hgt), CornerRadius(r), style = Stroke(width))

private fun DrawScope.line(x0: Float, y0: Float, x1: Float, y1: Float, color: Color, width: Float, alpha: Float) =
    drawLine(color, Offset(x0, y0), Offset(x1, y1), width, alpha = alpha)

private fun DrawScope.label(layout: TextLayoutResult, x: Float, y: Float) =
    drawText(layout, topLeft = Offset(x - layout.size.width / 2f, y - layout.firstBaseline))

/** Cheap stand-in for an SVG Gaussian-blurred ellipse (contact shadows). */
private fun DrawScope.softEllipse(cx: Float, cy: Float, rx: Float, ry: Float, color: Color, alpha: Float, blur: Float) {
    val ex = rx + blur * 2f
    val ey = ry + blur * 2f
    scale(1f, ey / ex, pivot = Offset(cx, cy)) {
        drawCircle(
            Brush.radialGradient(
                0f to color.copy(alpha = alpha),
                max(0f, (rx - blur) / ex) to color.copy(alpha = alpha),
                rx / ex to color.copy(alpha = alpha * 0.55f),
                1f to color.copy(alpha = 0f),
                center = Offset(cx, cy), radius = ex,
            ),
            radius = ex, center = Offset(cx, cy),
        )
    }
}

private fun poly(vararg xy: Float) = Path().apply {
    moveTo(xy[0], xy[1])
    var i = 2
    while (i < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 }
    close()
}

// ---------------------------------------------------------------------------------------------
// Carton
// ---------------------------------------------------------------------------------------------

private val BoxSide by lazy { poly(132f, 88f, 172f, 64f, 172f, 204f, 132f, 228f) }
private val BoxTop by lazy { poly(36f, 88f, 76f, 64f, 172f, 64f, 132f, 88f) }
private val BoxGloss by lazy { poly(36f, 88f, 80f, 88f, 36f, 170f) }
private val BoxGlossNarrow by lazy { poly(36f, 88f, 74f, 88f, 36f, 170f) }
private val CapsuleTop by lazy { parsePath("M72 160 V152 a12 12 0 0 1 24 0 V160 Z") }
private val CapsuleBottom by lazy { parsePath("M72 160 V168 a12 12 0 0 0 24 0 V160 Z") }

private fun DrawScope.box(a: BoxArt, t: List<TextLayoutResult>) {
    val p = a.palette
    val shadow = when {
        p == BoxPalette.Mystery -> c(0xFF06196A)
        a.onDark -> c(0xFF06156A)
        else -> c(0xFF0B1F7A)
    }
    softEllipse(112f, 238f, if (a.onDark) 80f else 84f, 9f, shadow, if (p == BoxPalette.Mystery) 0.5f else if (a.onDark) 0.4f else 0.28f, 6f)
    drawPath(BoxSide, h(132f, 172f, 0f to p.side.first, 1f to p.side.second))
    drawPath(BoxTop, lin(36f, 88f, 172f, 64f, 0f to p.top.first, 1f to p.top.second))
    drawRect(lin(36f, 88f, 132f, 228f, 0f to Color.White, 1f to c(0xFFE4ECFF)), Offset(36f, 88f), Size(96f, 140f))
    var ti = 0
    p.band?.let { band ->
        drawRect(h(36f, 132f, 0f to band.first, 1f to band.second), Offset(36f, 88f), Size(96f, 34f))
        label(t[ti++], 84f, 110f)
    }
    when (a.motif) {
        BoxMotif.Capsule -> rotate(-38f, Offset(84f, 160f)) {
            drawPath(CapsuleTop, c(0xFFF03348))
            drawPath(CapsuleBottom, c(0xFF0B2A94))
            rr(72f, 140f, 6f, 40f, 3f, Color.White, 0.35f)
        }
        BoxMotif.Syringe -> rotate(-38f, Offset(84f, 158f)) {
            rr(52f, 157f, 16f, 2.4f, 1.2f, c(0xFF8CA0D8))
            rr(66f, 150f, 34f, 16f, 4f, v(150f, 166f, 0f to Color.White, 1f to c(0xFFCFDCFB)))
            rrStroke(66f, 150f, 34f, 16f, 4f, c(0xFF2B5BFF), 1.6f)
            rr(70f, 153f, 16f, 10f, 2f, c(0xFFF03348))
            rr(100f, 156f, 12f, 4f, 1f, c(0xFF2B5BFF))
            rr(111f, 150f, 4f, 16f, 2f, c(0xFF2B5BFF))
        }
        BoxMotif.Count -> {
            label(t[ti++], 84f, 160f)
            label(t[ti++], 84f, 190f)
        }
        BoxMotif.Question -> label(t[ti++], 84f, 170f)
    }
    if (a.motif == BoxMotif.Capsule || a.motif == BoxMotif.Syringe) {
        if (ti < t.size) label(t[ti], 84f, 200f)
    }
    drawRect(h(36f, 132f, 0f to p.stripe.first, 1f to p.stripe.second), Offset(36f, 210f), Size(96f, 18f))
    drawPath(if (a.motif == BoxMotif.Count) BoxGlossNarrow else BoxGloss, Color.White, alpha = 0.35f)
    if (p.edge != null) {
        drawRect(Color.White, Offset(36f, 88f), Size(3f, 140f), alpha = 0.85f)
    }
    line(36f, 88f, 132f, 88f, Color.White, 1.5f, 0.9f)
    if (p.edge != null) line(132f, 88f, 132f, 228f, p.edge, 1f, 0.5f)
    line(132f, 88f, 172f, 64f, Color.White, 1.2f, 0.8f)
}

// ---------------------------------------------------------------------------------------------
// Tube, vial, bottle
// ---------------------------------------------------------------------------------------------

private val TubeBody by lazy { parsePath("M22 30 H98 V172 Q98 184 80 190 H40 Q22 184 22 172 Z") }
private val TubeRidges by lazy { parsePath("M47 196 V226 M53 196 V226 M59 196 V226 M65 196 V226 M71 196 V226") }
private val TubeCapLines by lazy { parsePath("M26 20 H94 M26 25 H94") }

private fun DrawScope.tube(t: List<TextLayoutResult>) {
    val red = h(
        22f, 98f, 0f to c(0xFFA60F26), 0.2f to c(0xFFE52B43), 0.36f to c(0xFFFF8191),
        0.56f to c(0xFFEC2F46), 1f to c(0xFF7F081D),
    )
    softEllipse(60f, 238f, 40f, 7f, c(0xFF0B1F7A), 0.28f, 4f)
    rr(22f, 14f, 76f, 18f, 2f, red)
    drawPath(TubeCapLines, Color.Black, alpha = 0.25f, style = Stroke(1.4f))
    clipPath(TubeBody) {
        drawPath(TubeBody, red)
        drawRect(Color.White, Offset(22f, 88f), Size(76f, 56f))
        drawRect(Palette.Blue, Offset(22f, 88f), Size(76f, 6f))
        drawRect(Palette.Blue, Offset(22f, 138f), Size(76f, 6f))
        label(t[0], 60f, 123f)
        drawRect(
            h(
                22f, 98f, 0f to c(0xFF000000, 0.3f), 0.3f to c(0xFFFFFFFF, 0.3f),
                0.55f to c(0xFFFFFFFF, 0f), 1f to c(0xFF000000, 0.35f),
            ),
            Offset(22f, 30f), Size(76f, 160f),
        )
    }
    rr(
        40f, 190f, 40f, 42f, 6f,
        h(
            40f, 80f, 0f to c(0xFF8AA2E6), 0.25f to Color.White, 0.42f to c(0xFFF2F6FF),
            0.75f to c(0xFFC2D2FA), 1f to c(0xFF6F89D4),
        ),
    )
    drawPath(TubeRidges, c(0xFF4A63B5), alpha = 0.25f, style = Stroke(1.5f))
}

private fun DrawScope.vial(t: List<TextLayoutResult>) {
    val glass = h(
        26f, 94f, 0f to c(0xFFC5D6FF, 0.9f), 0.3f to c(0xFFFFFFFF, 0.95f),
        0.7f to c(0xFFE3ECFF, 0.9f), 1f to c(0xFFA9BFF5, 0.95f),
    )
    softEllipse(60f, 214f, 38f, 7f, c(0xFF0B1F7A), 0.28f, 4f)
    rr(40f, 10f, 40f, 10f, 4f, h(40f, 80f, 0f to c(0xFFB7122B), 0.35f to c(0xFFFF6377), 1f to c(0xFFC9162E)))
    rr(
        36f, 18f, 48f, 20f, 4f,
        h(36f, 84f, 0f to c(0xFF8FA3D8), 0.3f to c(0xFFF1F5FF), 0.6f to c(0xFFBFCDF0), 1f to c(0xFF7188C8)),
    )
    drawRect(glass, Offset(43f, 36f), Size(34f, 16f))
    rr(26f, 48f, 68f, 160f, 16f, glass)
    rrStroke(26f, 48f, 68f, 160f, 16f, c(0xFFB5C7F5), 1f)
    rr(
        30f, 92f, 60f, 112f, 12f,
        h(30f, 90f, 0f to c(0xFF1B45D0), 0.3f to c(0xFF6F94FF), 0.7f to c(0xFF3B6BFF), 1f to c(0xFF0F2E9C)),
        alpha = 0.92f,
    )
    drawRect(Color.White, Offset(26f, 104f), Size(68f, 70f))
    drawRect(h(26f, 94f, 0f to c(0xFFB7122B), 0.35f to c(0xFFFF6377), 1f to c(0xFFC9162E)), Offset(26f, 104f), Size(68f, 14f))
    label(t[0], 60f, 152f)
    label(t[1], 60f, 167f)
    rr(33f, 56f, 6f, 140f, 3f, Color.White, 0.7f)
}

private fun DrawScope.bottle(a: BottleArt, t: List<TextLayoutResult>) {
    softEllipse(70f, 216f, 46f, 8f, c(0xFF0B1F7A), 0.28f, 5f)
    if (a.redCap) {
        rr(
            48f, 10f, 44f, 38f, 8f,
            h(48f, 92f, 0f to c(0xFF9A0C24), 0.3f to c(0xFFE42B44), 0.55f to c(0xFFFF7C8C), 1f to c(0xFF7E081C)),
        )
        var x = 55f
        while (x <= 85f) { rr(x, 14f, 2f, 30f, 1f, Color.White, 0.22f); x += 6f }
        rr(56f, 46f, 28f, 12f, 3f, h(56f, 84f, 0f to c(0xFFB5C4EC), 0.5f to c(0xFFF1F5FF), 1f to c(0xFF93A8E0)))
    } else {
        rr(
            52f, 12f, 36f, 34f, 9f,
            h(52f, 88f, 0f to c(0xFF0F2E9C), 0.3f to c(0xFF3B6BFF), 0.55f to c(0xFF6F94FF), 1f to c(0xFF0B2280)),
        )
        rr(52f, 12f, 36f, 8f, 4f, Color.White, 0.25f)
        rr(58f, 44f, 24f, 12f, 3f, h(58f, 82f, 0f to c(0xFFB5C4EC), 0.5f to c(0xFFF1F5FF), 1f to c(0xFF93A8E0)))
    }
    rr(
        28f, 54f, 84f, 158f, 24f,
        h(
            28f, 112f, 0f to c(0xFFC9D7FB), 0.18f to c(0xFFF4F7FF), 0.42f to Color.White,
            0.78f to c(0xFFE6EDFF), 1f to c(0xFFA9BDF2),
        ),
    )
    drawRect(Color.White, Offset(28f, 96f), Size(84f, 84f))
    val band = if (a.redCap) {
        h(28f, 112f, 0f to c(0xFFC41A30), 0.5f to c(0xFFEE4358), 1f to c(0xFFB7122B))
    } else {
        h(28f, 112f, 0f to c(0xFF1B45D0), 0.5f to c(0xFF3B6BFF), 1f to c(0xFF1636B4))
    }
    drawRect(band, Offset(28f, 96f), Size(84f, 22f))
    label(t[0], 70f, 111.5f)
    label(t[1], 70f, 141f)
    label(t[2], 70f, 157f)
    drawRect(if (a.redCap) Palette.Blue else Palette.Red, Offset(28f, 172f), Size(84f, 8f))
    rr(
        28f, 54f, 84f, 158f, 24f,
        h(
            28f, 112f, 0f to c(0xFF0B1F7A, 0.10f), 0.3f to c(0xFF0B1F7A, 0f),
            0.75f to c(0xFF0B1F7A, 0f), 1f to c(0xFF0B1F7A, 0.24f),
        ),
    )
    rr(37f, 62f, 7f, 140f, 3.5f, Color.White, 0.75f)
}

// ---------------------------------------------------------------------------------------------
// Category illustrations
// ---------------------------------------------------------------------------------------------

private val CapsuleClip by lazy { Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(78f, 34f, 162f, 230f, CornerRadius(42f))) } }

private fun DrawScope.capsule() {
    softEllipse(124f, 252f, 62f, 9f, c(0xFF06196A), 0.45f, 7f)
    rotate(32f, Offset(120f, 132f)) {
        clipPath(CapsuleClip) {
            drawRect(
                h(
                    78f, 162f, 0f to c(0xFF9A0C24), 0.22f to c(0xFFE42B44), 0.38f to c(0xFFFF7C8C),
                    0.55f to c(0xFFEE3047), 1f to c(0xFF7E081C),
                ),
                Offset(78f, 34f), Size(84f, 100f),
            )
            drawRect(
                h(
                    78f, 162f, 0f to c(0xFFF4F7FF), 0.22f to Color.White, 0.38f to Color.White,
                    0.6f to c(0xFFDCE6FF), 1f to c(0xFF9DB4F2),
                ),
                Offset(78f, 132f), Size(84f, 98f),
            )
            drawRect(Color.Black, Offset(78f, 128f), Size(84f, 6f), alpha = 0.22f)
            drawRect(Color.White, Offset(78f, 131f), Size(84f, 2f), alpha = 0.4f)
            drawOval(
                Brush.radialGradient(0f to c(0xFFFFFFFF, 0.55f), 1f to c(0xFFFFFFFF, 0f), center = Offset(108f, 49f), radius = 48f),
                Offset(76f, 34f), Size(80f, 60f),
            )
            drawOval(
                Brush.radialGradient(0f to c(0xFF0B1F7A, 0.3f), 1f to c(0xFF0B1F7A, 0f), center = Offset(139f, 238f), radius = 55f),
                Offset(84f, 178f), Size(92f, 72f),
            )
        }
        rr(89f, 56f, 9f, 56f, 4.5f, v(56f, 112f, 0f to c(0xFFFFFFFF, 0.9f), 1f to c(0xFFFFFFFF, 0f)), alpha = 0.8f)
    }
}

private val SyringeHub by lazy { parsePath("M56 108 H74 V132 H56 Q51 120 56 108Z") }
private val SyringeTicks by lazy { parsePath("M88 96 v9 M98 96 v6 M108 96 v9 M118 96 v6 M128 96 v9") }

private fun DrawScope.syringe() {
    softEllipse(124f, 222f, 80f, 8f, c(0xFF0B1F7A), 0.25f, 6f)
    rotate(-36f, Offset(120f, 120f)) {
        val blue = { y0: Float, y1: Float -> v(y0, y1, 0f to c(0xFF6F94FF), 0.5f to c(0xFF2B5BFF), 1f to c(0xFF0F2E9C)) }
        val glass = { y0: Float, y1: Float -> v(y0, y1, 0f to Color.White, 0.45f to c(0xFFE4ECFF), 1f to c(0xFFBFD0FA)) }
        rr(6f, 117f, 54f, 5f, 2.5f, v(117f, 122f, 0f to c(0xFFF4F7FF), 0.5f to c(0xFF9FB0D8), 1f to c(0xFF5E72A8)))
        drawPath(SyringeHub, blue(108f, 132f))
        rr(72f, 96f, 104f, 48f, 10f, glass(96f, 144f))
        rrStroke(72f, 96f, 104f, 48f, 10f, c(0xFFB2C5F6), 1.2f)
        rr(77f, 101f, 64f, 38f, 7f, v(101f, 139f, 0f to c(0xFFFF7A8B), 0.5f to c(0xFFF03348), 1f to c(0xFFB7122B)))
        drawPath(SyringeTicks, c(0xFF3D57AE), style = Stroke(1.6f, cap = StrokeCap.Round))
        rr(136f, 100f, 16f, 40f, 4f, blue(100f, 140f))
        rr(150f, 114f, 46f, 12f, 3f, glass(114f, 126f))
        rrStroke(150f, 114f, 46f, 12f, 3f, c(0xFFB2C5F6), 1f)
        rr(194f, 98f, 12f, 44f, 6f, blue(98f, 142f))
        rr(171f, 86f, 9f, 68f, 4.5f, glass(86f, 154f))
        rrStroke(171f, 86f, 9f, 68f, 4.5f, c(0xFFB2C5F6), 1f)
        rr(80f, 101f, 92f, 6f, 3f, Color.White, 0.55f)
    }
}

private val HygieneBody by lazy { parsePath("M28 118 Q28 92 52 90 H78 Q102 92 102 118 V196 Q102 214 84 214 H46 Q28 214 28 196 Z") }

private fun DrawScope.hygiene() {
    softEllipse(65f, 218f, 42f, 7f, c(0xFF0B1F7A), 0.28f, 4f)
    rr(76f, 48f, 36f, 12f, 5f, h(76f, 112f, 0f to c(0xFFB7122B), 0.35f to c(0xFFFF6377), 1f to c(0xFFC9162E)))
    rr(50f, 46f, 38f, 14f, 5f, h(50f, 88f, 0f to c(0xFFB7122B), 0.35f to c(0xFFFF6377), 1f to c(0xFFC9162E)))
    val white = h(54f, 78f, 0f to c(0xFF9DB1E8), 0.3f to Color.White, 0.7f to c(0xFFDCE6FF), 1f to c(0xFF8CA3DE))
    drawRect(white, Offset(54f, 58f), Size(24f, 14f))
    rr(54f, 70f, 24f, 20f, 3f, white)
    drawPath(
        HygieneBody,
        h(
            28f, 102f, 0f to c(0xFF0A2A9E), 0.2f to c(0xFF2858F0), 0.36f to c(0xFF8CA9FF),
            0.55f to c(0xFF2F62FF), 1f to c(0xFF071C74),
        ),
    )
    rr(40f, 126f, 50f, 54f, 11f, Color.White)
    rr(60f, 138f, 10f, 30f, 3f, c(0xFFF03348))
    rr(50f, 148f, 30f, 10f, 3f, c(0xFFF03348))
    rr(35f, 108f, 7f, 88f, 3.5f, Color.White, 0.45f)
}

private fun DrawScope.pillPack() {
    softEllipse(92f, 170f, 70f, 9f, c(0xFF0B1F7A), 0.28f, 6f)
    drawCircle(c(0xFF8FA7EC), 80f, Offset(90f, 100f))
    drawCircle(lin(10f, 12f, 170f, 172f, 0f to Color.White, 1f to c(0xFFD3E0FF)), 80f, Offset(90f, 92f))
    drawCircle(c(0xFFC3D3FA), 72f, Offset(90f, 92f), style = Stroke(1.5f))
    val step = 2f * PI.toFloat() / 28f
    for (i in 0 until 28) {
        val ang = -PI.toFloat() / 2f + i * step
        val cx = 90f + 57f * cos(ang)
        val cy = 92f + 57f * sin(ang)
        val red = i in 14..20
        drawCircle(
            Brush.radialGradient(
                *(if (red) arrayOf(0f to c(0xFFFFE1E5), 0.6f to c(0xFFFF7C8C), 1f to c(0xFFD91E36))
                else arrayOf(0f to Color.White, 0.6f to c(0xFFDDE7FF), 1f to c(0xFF9DB4F2))),
                center = Offset(cx - 3.2f, cy - 4f), radius = 14.4f,
            ),
            8f, Offset(cx, cy),
        )
    }
    drawCircle(c(0xFF7F96DC), 30f, Offset(90f, 96f))
    drawCircle(
        Brush.radialGradient(
            0f to c(0xFFFF7C8C), 0.6f to c(0xFFE52A43), 1f to c(0xFFA50E27),
            center = Offset(81f, 78f), radius = 54f,
        ),
        30f, Offset(90f, 90f),
    )
    rr(85f, 76f, 10f, 28f, 3f, Color.White)
    rr(76f, 85f, 28f, 10f, 3f, Color.White)
}

private val ThermoTip by lazy { parsePath("M91 158 H109 L105 188 Q100 194 95 188 Z") }

private fun DrawScope.thermometer(t: List<TextLayoutResult>) {
    softEllipse(104f, 196f, 62f, 8f, c(0xFF0B1F7A), 0.25f, 6f)
    rotate(36f, Offset(100f, 100f)) {
        drawPath(ThermoTip, h(91f, 109f, 0f to c(0xFF6E83BD), 0.4f to c(0xFFF4F7FF), 1f to c(0xFF6E83BD)))
        rr(
            76f, 14f, 48f, 150f, 24f,
            h(
                76f, 124f, 0f to c(0xFF9DB1E8), 0.28f to Color.White, 0.5f to c(0xFFEEF3FF),
                0.78f to c(0xFFC2D2FA), 1f to c(0xFF7B94D8),
            ),
        )
        rrStroke(76f, 14f, 48f, 150f, 24f, c(0xFFB5C7F5), 1f)
        rr(85f, 34f, 30f, 42f, 9f, lin(85f, 34f, 115f, 76f, 0f to Palette.Blue, 1f to c(0xFF0B2A94)))
        label(t[0], 100f, 60f)
        drawCircle(
            Brush.radialGradient(0f to c(0xFFFF7C8C), 0.6f to c(0xFFE52A43), 1f to c(0xFFA50E27), center = Offset(97.3f, 102.4f), radius = 16f),
            9f, Offset(100f, 106f),
        )
        drawRect(Palette.Blue, Offset(76f, 128f), Size(48f, 6f), alpha = 0.9f)
        rr(82f, 30f, 5f, 110f, 2.5f, Color.White, 0.7f)
    }
}

// ---------------------------------------------------------------------------------------------
// Empty states, avatar and logo
// ---------------------------------------------------------------------------------------------

private val BagHandleBack by lazy { parsePath("M84 96 V74 C84 40 136 40 136 74 V96") }
private val BagHandleFront by lazy { parsePath("M84 106 V82 C84 58 136 58 136 82 V106") }
private val BagBody by lazy { parsePath("M46 94 H174 L186 224 Q187 234 177 234 H43 Q33 234 34 224 Z") }
private val BagRim by lazy { parsePath("M46 94 H174 L176 114 H44 Z") }

private fun DrawScope.bag() {
    drawPath(BagHandleBack, c(0xFF9A0F24), style = Stroke(8f, cap = StrokeCap.Round))
    drawPath(BagBody, v(94f, 234f, 0f to c(0xFFFF6F81), 0.5f to c(0xFFEE3047), 1f to c(0xFFC21A32)))
    drawPath(
        BagBody,
        h(
            34f, 187f, 0f to c(0xFF000000, 0.18f), 0.25f to c(0xFFFFFFFF, 0.2f),
            0.6f to c(0xFFFFFFFF, 0f), 1f to c(0xFF000000, 0.3f),
        ),
    )
    drawPath(BagRim, Color.White, alpha = 0.2f)
    drawCircle(c(0xFFA50E27), 5f, Offset(84f, 106f))
    drawCircle(c(0xFFA50E27), 5f, Offset(136f, 106f))
    drawPath(BagHandleFront, h(84f, 136f, 0f to Color.White, 1f to c(0xFFB9CBFF)), style = Stroke(8f, cap = StrokeCap.Round))
    rr(86f, 142f, 48f, 48f, 14f, Color.White)
    rr(105f, 152f, 10f, 28f, 3f, Palette.Blue)
    rr(95f, 161f, 30f, 10f, 3f, Palette.Blue)
}

private val LensCapsuleClip by lazy { Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(-13f, -30f, 13f, 30f, CornerRadius(13f))) } }
private val LensGlint by lazy { parsePath("M56 78 A30 30 0 0 1 80 56") }

private fun DrawScope.magnifier() {
    translate(121f, 121f) {
        rotate(-45f, Offset.Zero) {
            rr(-11f, -4f, 22f, 72f, 11f, h(-11f, 11f, 0f to c(0xFFB7122B), 0.35f to c(0xFFFF6377), 1f to c(0xFFB7122B)))
            rr(-8f, 0f, 4f, 60f, 2f, Color.White, 0.45f)
        }
    }
    drawCircle(
        Brush.radialGradient(
            0f to c(0xFFFFFFFF, 0.98f), 0.6f to c(0xFFE4ECFF, 0.75f), 1f to c(0xFFB7CBFF, 0.6f),
            center = Offset(70.5f, 67.5f), radius = 72f,
        ),
        45f, Offset(84f, 84f),
    )
    translate(84f, 84f) {
        rotate(38f, Offset.Zero) {
            clipPath(LensCapsuleClip) {
                drawRect(h(-13f, 13f, 0f to c(0xFFC41A30), 0.4f to c(0xFFFF7C8C), 1f to c(0xFFC41A30)), Offset(-13f, -30f), Size(26f, 31f))
                drawRect(h(-13f, 13f, 0f to c(0xFF143BC2), 0.4f to c(0xFF6F94FF), 1f to c(0xFF143BC2)), Offset(-13f, 0f), Size(26f, 30f))
                drawRect(Color.Black, Offset(-13f, -1.5f), Size(26f, 3f), alpha = 0.2f)
            }
            rr(-8f, -24f, 4f, 18f, 2f, Color.White, 0.7f)
        }
    }
    drawCircle(
        lin(25f, 25f, 143f, 143f, 0f to c(0xFF7FA0FF), 0.5f to c(0xFF2B5BFF), 1f to c(0xFF0B2A94)),
        52f, Offset(84f, 84f), style = Stroke(14f),
    )
    drawPath(LensGlint, Color.White, alpha = 0.7f, style = Stroke(6f, cap = StrokeCap.Round))
    drawCircle(Color.White, 59f, Offset(84f, 84f), alpha = 0.5f, style = Stroke(1.2f))
}

private val AvatarClip by lazy { Path().apply { addOval(Rect(2f, 2f, 118f, 118f)) } }
private val AvatarSuit by lazy { parsePath("M10 124 C10 94 34 84 60 84 C86 84 110 94 110 124Z") }
private val AvatarCollar by lazy { parsePath("M46 85 L60 106 L74 85 Z") }
private val AvatarTie by lazy { parsePath("M56 94 H64 L66 112 L60 120 L54 112 Z") }
private val AvatarKnot by lazy { parsePath("M55 90 H65 L64 96 H56 Z") }
private val AvatarHair by lazy { parsePath("M37 52 C34 30 50 24 62 24 C77 24 86 35 83 52 C79 43 71 38 60 38 C49 38 41 43 37 52Z") }

private fun DrawScope.avatar() {
    clipPath(AvatarClip) {
        drawRect(lin(0f, 0f, 120f, 120f, 0f to Palette.BlueTint, 1f to c(0xFFB9CBFF)), Offset.Zero, Size(120f, 120f))
        drawPath(AvatarSuit, h(10f, 110f, 0f to Palette.Navy, 0.5f to Palette.Blue, 1f to c(0xFF0B2276)))
        drawPath(AvatarCollar, Color.White)
        drawPath(AvatarTie, c(0xFFF03348))
        drawPath(AvatarKnot, c(0xFFD91E36))
        rr(52f, 68f, 16f, 20f, 6f, c(0xFFE6A37B))
        drawCircle(v(30f, 74f, 0f to c(0xFFFAD9BD), 1f to c(0xFFEDB48C)), 22f, Offset(60f, 52f))
        drawPath(AvatarHair, c(0xFF1B1A38))
    }
    drawCircle(Color.White, 58f, Offset(60f, 60f), style = Stroke(4f))
}

private val LogoPill by lazy { Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(34f, 4f, 70f, 70f, CornerRadius(18f))) } }

/** The "M" letterform, outlined so the mark never depends on font loading. */
val LogoM: Path by lazy {
    parsePath("M39 52L43.2 31L48.2 31L52.2 41L60.2 31L65.2 31L61 52L56.5 52L59.1 39L52.4 47.5L49.4 47.5L46.1 39L43.5 52Z")
}

private fun DrawScope.logo() {
    rr(2f, 22f, 34f, 4f, 2f, c(0xFFF0475C))
    rr(8f, 30f, 30f, 4f, 2f, c(0xFFF0475C))
    rr(2f, 38f, 36f, 4f, 2f, c(0xFF1F2D7A))
    rr(10f, 46f, 28f, 4f, 2f, c(0xFF1F2D7A))
    clipPath(LogoPill) {
        drawRect(h(34f, 70f, 0f to c(0xFFE02439), 0.5f to c(0xFFFF6377), 1f to c(0xFFE02439)), Offset(34f, 4f), Size(36f, 34f))
        drawRect(h(34f, 70f, 0f to c(0xFF0B1F7A), 0.5f to c(0xFF2E4BC7), 1f to c(0xFF0B1F7A)), Offset(34f, 36f), Size(36f, 34f))
        drawRect(Color.White, Offset(34f, 35f), Size(36f, 2f), alpha = 0.3f)
    }
    drawPath(LogoM, Color.White)
}
