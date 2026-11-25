package com.medget.design

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.medget.resources.Res
import com.medget.resources.hind_siliguri_500
import com.medget.resources.hind_siliguri_600
import com.medget.resources.manrope_400
import com.medget.resources.manrope_500
import com.medget.resources.manrope_600
import com.medget.resources.manrope_700
import com.medget.resources.manrope_800
import com.medget.resources.sora_600
import com.medget.resources.sora_700
import com.medget.resources.sora_800
import org.jetbrains.compose.resources.Font
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Colour palette from the design's "Glass" language. */
object Palette {
    val Ink = Color(0xFF0A1033)
    val Body = Color(0xFF2C3557)
    val Slate = Color(0xFF5B6483)
    val NavIcon = Color(0xFF3A4466)
    val Chevron = Color(0xFF9AA2BC)
    val Blue = Color(0xFF1F4FE0)
    val BlueDeep = Color(0xFF1A3FCC)
    val BlueTint = Color(0xFFEAF0FF)
    val Navy = Color(0xFF0F2A94)
    val Red = Color(0xFFE0243B)
    val RedDeep = Color(0xFFC81C34)
    val RedTint = Color(0xFFFFE7EB)
    val Canvas = Color(0xFFF3F5FA)
    val Mist = Color(0xFFEEF1F7)
    val Disabled = Color(0xFFE9ECF4)
    val Periwinkle = Color(0xFF8AA6FF)
    val Pink = Color(0xFFFF9AA6)
    val White = Color.White
    val Hairline = Color(0x0F0A1033)
}

/**
 * A CSS-style `linear-gradient(<angle>, ...)` that sizes itself to whatever it paints,
 * so the same brush instance can be shared by surfaces of any size.
 */
@Immutable
class AngleGradient(private val degrees: Float, private val stops: List<Pair<Float, Color>>) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val rad = degrees * (kotlin.math.PI.toFloat() / 180f)
        val dx = sin(rad)
        val dy = -cos(rad)
        val half = (abs(size.width * dx) + abs(size.height * dy)) / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        return LinearGradientShader(
            from = Offset(c.x - dx * half, c.y - dy * half),
            to = Offset(c.x + dx * half, c.y + dy * half),
            colors = stops.map { it.second },
            colorStops = stops.map { it.first },
        )
    }

    override fun equals(other: Any?) =
        other is AngleGradient && other.degrees == degrees && other.stops == stops

    override fun hashCode() = degrees.hashCode() * 31 + stops.hashCode()
}

object Grad {
    val Blue: Brush = Brush.verticalGradient(listOf(Color(0xFF3864F8), Color(0xFF1D47D9)))
    val Red: Brush = Brush.verticalGradient(listOf(Color(0xFFE3233D), Color(0xFFC81A31)))
    val Deep: Brush = AngleGradient(
        135f,
        listOf(0f to Color(0xFF3266FF), 0.46f to Color(0xFF1F4FE0), 1f to Color(0xFF1436B4)),
    )
    val Splash: Brush = AngleGradient(
        165f,
        listOf(
            0f to Color(0xFF3D6FFF), 0.38f to Color(0xFF2353EA),
            0.72f to Color(0xFF1638B8), 1f to Color(0xFF0C1E7E),
        ),
    )
    val StockTint: Brush = AngleGradient(135f, listOf(0f to Color(0xFFEAF0FF), 1f to Color(0xFFF6F8FF)))
}

/** Motion curves. `Emphasized` is the design's cubic-bezier(.2,.8,.2,1); `Spring` is (.2,.9,.3,1.25). */
object Ease {
    val Emphasized = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
    val Spring = CubicBezierEasing(0.2f, 0.9f, 0.3f, 1.25f)
    val InOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
    val Fall = CubicBezierEasing(0.25f, 0.6f, 0.5f, 1f)

    /** Screen moves, sheets, the tab bar: cubic-bezier(.22, 1, .36, 1). */
    val Smooth = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    /** CSS `ease`, for fades. */
    val Css = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    /** The circle that floods out of the cart button: cubic-bezier(.65, 0, .35, 1). */
    val Reveal = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

    /** Radio dots, check marks, small pops: cubic-bezier(.34, 1.56, .64, 1). */
    val Pop = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
}

@Immutable
class Fonts(val manrope: FontFamily, val sora: FontFamily, val bangla: FontFamily)

val LocalFonts = staticCompositionLocalOf<Fonts> { error("Fonts not provided") }

@Composable
fun rememberFonts(): Fonts {
    val m4 = Font(Res.font.manrope_400, FontWeight.W400)
    val m5 = Font(Res.font.manrope_500, FontWeight.W500)
    val m6 = Font(Res.font.manrope_600, FontWeight.W600)
    val m7 = Font(Res.font.manrope_700, FontWeight.W700)
    val m8 = Font(Res.font.manrope_800, FontWeight.W800)
    val s6 = Font(Res.font.sora_600, FontWeight.W600)
    val s7 = Font(Res.font.sora_700, FontWeight.W700)
    val s8 = Font(Res.font.sora_800, FontWeight.W800)
    val h5 = Font(Res.font.hind_siliguri_500, FontWeight.W500)
    val h6 = Font(Res.font.hind_siliguri_600, FontWeight.W600)
    return remember(m4, m5, m6, m7, m8, s6, s7, s8, h5, h6) {
        Fonts(
            manrope = FontFamily(m4, m5, m6, m7, m8),
            sora = FontFamily(s6, s7, s8),
            bangla = FontFamily(h5, h6),
        )
    }
}

private val TrimBoth = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

private fun style(
    family: FontFamily,
    size: Float,
    weight: Int,
    color: Color,
    lineHeight: Float,
    tracking: Float,
) = TextStyle(
    fontFamily = family,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = if (lineHeight > 0f) lineHeight.sp else TextUnit.Unspecified,
    letterSpacing = tracking.em,
    color = color,
    lineHeightStyle = TrimBoth,
)

/** Interface text: labels, body copy, buttons. */
@Composable
@ReadOnlyComposable
fun ui(size: Float, weight: Int = 600, color: Color = Palette.Ink, lineHeight: Float = 0f, tracking: Float = 0f) =
    style(LocalFonts.current.manrope, size, weight, color, lineHeight, tracking)

/** Display text: titles, prices, numerals. */
@Composable
@ReadOnlyComposable
fun display(size: Float, weight: Int = 700, color: Color = Palette.Ink, lineHeight: Float = 0f, tracking: Float = -0.02f) =
    style(LocalFonts.current.sora, size, weight, color, lineHeight, tracking)

/** Bangla announcements. */
@Composable
@ReadOnlyComposable
fun bangla(size: Float, weight: Int = 500, color: Color = Palette.Body, lineHeight: Float = 0f) =
    style(LocalFonts.current.bangla, size, weight, color, lineHeight, 0f)

/** Small caps-style overline ("TODAY", "MANUFACTURER"). */
@Composable
@ReadOnlyComposable
fun overline(color: Color = Palette.Slate, size: Float = 11f) =
    style(LocalFonts.current.manrope, size, 800, color, 14f, 0.14f)
