package com.medget.design

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp

/** SVG path data for a circle, so icons can be described purely as path strings. */
fun circlePath(cx: Float, cy: Float, r: Float) =
    "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0Z"

/** SVG path data for a rounded rectangle. */
fun roundRectPath(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r} ${y}H${x + w - r}A$r $r 0 0 1 ${x + w} ${y + r}V${y + h - r}A$r $r 0 0 1 ${x + w - r} ${y + h}" +
        "H${x + r}A$r $r 0 0 1 $x ${y + h - r}V${y + r}A$r $r 0 0 1 ${x + r} ${y}Z"

fun parsePath(d: String): Path = PathParser().parsePathString(d).toPath()

@Immutable
class IconPart(val d: String, val filled: Boolean = false, val color: Color? = null) {
    val path: Path by lazy { parsePath(d) }
}

/** A 24×24 stroke icon. Paths are parsed once and shared by every instance. */
@Immutable
class IconSpec(vararg val parts: IconPart) {
    constructor(vararg d: String) : this(*d.map { IconPart(it) }.toTypedArray())
}

private fun s(vararg d: String) = IconSpec(*d)

object Icons {
    val Back = s("m15 6-6 6 6 6")
    val ChevronRight = s("m9 6 6 6-6 6")
    val ChevronDown = s("m6 9 6 6 6-6")
    val ChevronUp = s("m6 15 6-6 6 6")
    val ArrowRight = s("M5 12h14M13 6l6 6-6 6")
    val ArrowLeft = s("M19 12H5M11 6l-6 6 6 6")
    val ArrowUpRight = s("M7 17 17 7M8 7h9v9")
    val Bell = s("M6 9a6 6 0 0 1 12 0c0 6 2 7.5 2 7.5H4S6 15 6 9Z", "M10 20a2 2 0 0 0 4 0")
    val Trolley = s(
        "M3 4h2.5l2.2 10.2a1.5 1.5 0 0 0 1.5 1.2h8.3a1.5 1.5 0 0 0 1.5-1.2L20.5 8H6.2",
        circlePath(10f, 19.5f, 1.4f), circlePath(17f, 19.5f, 1.4f),
    )
    val Bag = s("M6 7h12l1 13H5L6 7Z", "M9 7V6a3 3 0 0 1 6 0v1")
    val Search = s(circlePath(11f, 11f, 7f), "m20 20-3.5-3.5")
    val Building = s(
        "M4 21V5a1.5 1.5 0 0 1 1.5-1.5h7A1.5 1.5 0 0 1 14 5v16",
        "M14 10h4.5A1.5 1.5 0 0 1 20 11.5V21", "M2.5 21h19", "M8 7.5h2M8 11.5h2M8 15.5h2",
    )
    val Home = s("M3 10.5 12 3l9 7.5", "M5 9.5V20a1 1 0 0 0 1 1h4v-6h4v6h4a1 1 0 0 0 1-1V9.5")
    val Grid = s(
        roundRectPath(3f, 3f, 7.5f, 7.5f, 2f), roundRectPath(13.5f, 3f, 7.5f, 7.5f, 2f),
        roundRectPath(3f, 13.5f, 7.5f, 7.5f, 2f), roundRectPath(13.5f, 13.5f, 7.5f, 7.5f, 2f),
    )
    val Menu = s("M4 7h16M4 12h16M4 17h10")
    val Close = s("M6 6l12 12M18 6 6 18")
    val CloseSmall = s("M7 7l10 10M17 7 7 17")
    val Plus = s("M12 5v14M5 12h14")
    val Minus = s("M5 12h14")
    val Megaphone = s(
        "M3 11v2a1 1 0 0 0 1 1h2l5 4V6L6 10H4a1 1 0 0 0-1 1Z",
        "M15 9a4 4 0 0 1 0 6M18 6a8 8 0 0 1 0 12",
    )
    val Check = s("M5 12.5 9.5 17 19 7.5")
    val Ban = s(circlePath(12f, 12f, 9f), "m5.6 5.6 12.8 12.8")
    val Tag = s("M3 12V4h8l10 10-8 8L3 12Z", circlePath(7.5f, 8.5f, 1.2f))
    val Kit = s(
        roundRectPath(3f, 7f, 18f, 13f, 2.5f),
        "M9 7V5a1.5 1.5 0 0 1 1.5-1.5h3A1.5 1.5 0 0 1 15 5v2", "M12 11v5M9.5 13.5h5",
    )
    val Trash = s(
        "M4 7h16", "M9 7V5a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2",
        "M6 7l1 13a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1l1-13", "M10 11v6M14 11v6",
    )
    val Receipt = s("M6 3h12v18l-3-2-3 2-3-2-3 2V3Z", "M9 8h6M9 12h6")
    val Percent = s("M19 5 5 19", circlePath(7f, 7f, 2.4f), circlePath(17f, 17f, 2.4f))
    val Truck = s(
        "M3 6.5h11v9.5H3z", "M14 10h4l3 3.2V16h-7z",
        circlePath(7f, 17.5f, 1.8f), circlePath(17.5f, 17.5f, 1.8f),
    )
    val Pin = s("M12 21s7-6.2 7-11.5A7 7 0 0 0 5 9.5C5 14.8 12 21 12 21Z", circlePath(12f, 9.5f, 2.6f))
    val Phone = s("M5 4h4l2 5-2.5 1.5a11 11 0 0 0 5 5L15 13l5 2v4a2 2 0 0 1-2 2A16 16 0 0 1 3 6a2 2 0 0 1 2-2Z")
    val Headset = s(
        "M4 14v-2a8 8 0 0 1 16 0v2", roundRectPath(3f, 14f, 4.5f, 6f, 2f),
        roundRectPath(16.5f, 14f, 4.5f, 6f, 2f), "M20 20c0 1.5-2 2-5 2",
    )
    val Reorder = s(
        "M20 11a8 8 0 0 0-14.9-3.5", "M4 4v4h4", "M4 13a8 8 0 0 0 14.9 3.5", "M20 20v-4h-4",
    )
    val User = s(circlePath(12f, 8f, 4f), "M4 21c0-4 3.6-7 8-7s8 3 8 7")
    val Pencil = s("M4 20h4L19 9a2.8 2.8 0 0 0-4-4L4 16v4Z", "m13.5 6.5 4 4")
    val Lock = s(roundRectPath(5f, 11f, 14f, 10f, 3f), "M8 11V8a4 4 0 0 1 8 0v3", "M12 15v2.5")
    val Logout = s("M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4", "M16 17l5-5-5-5", "M21 12H9")
    val Bolt = s("M13 2 4 14h7l-1 8 9-12h-7l1-8Z")
    val Sparkle = s("M11 3l1.8 5.2L18 10l-5.2 1.8L11 17l-1.8-5.2L4 10l5.2-1.8L11 3Z", "M19 16v4M17 18h4")
    val PlusSquare = s(roundRectPath(4f, 4f, 16f, 16f, 4f), "M12 8.5v7M8.5 12h7")
    val Store = s("M4 10v10h16V10", "M3 4h18l-1.5 6h-15L3 4Z", "M9 20v-5h6v5")
    val Mail = s(roundRectPath(3f, 5f, 18f, 14f, 3f), "m4 7.5 8 5.5 8-5.5")
    val Map = s("M9 4 3.5 6.2v13.6L9 17.6l6 2.4 5.5-2.2V4.2L15 6.4 9 4Z", "M9 4v13.6M15 6.4V20")
    val Eye = s("M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z", circlePath(12f, 12f, 3f))
    val EyeOff = s(
        "M3 3l18 18", "M10.6 5.1A10.6 10.6 0 0 1 12 5c6.4 0 10 7 10 7a17 17 0 0 1-3.2 4.1",
        "M6.6 6.6C3.9 8.3 2 12 2 12s3.6 7 10 7a10.4 10.4 0 0 0 5.4-1.4", "M9.9 9.9a3 3 0 0 0 4.2 4.2",
    )
    val Info = s(circlePath(12f, 12f, 9f), "M12 11v5.5", "M12 7.6v.2")
    val Send = s("M21 3 10.5 13.5", "M21 3 14.5 21l-4-7.5L3 9.5 21 3Z")
    val Chat = IconSpec(
        IconPart("M4.5 5h15A1.5 1.5 0 0 1 21 6.5v9a1.5 1.5 0 0 1-1.5 1.5H10l-4.5 3.5V17h-1A1.5 1.5 0 0 1 3 15.5v-9A1.5 1.5 0 0 1 4.5 5Z"),
        IconPart(circlePath(8.5f, 11f, 1.1f), filled = true),
        IconPart(circlePath(12f, 11f, 1.1f), filled = true),
        IconPart(circlePath(15.5f, 11f, 1.1f), filled = true),
    )
    val ResetArrow = s("M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8", "M3 3v5h5")
    val SmallLock = IconSpec(
        IconPart("M10.1 11.3V9.8a1.9 1.9 0 0 1 3.8 0v1.5"),
        IconPart(roundRectPath(8.6f, 11.2f, 6.8f, 5.6f, 1.4f), filled = true),
    )
    val ShieldLock = IconSpec(
        IconPart("M12 3 5 6v5.2c0 4.3 2.9 8 7 9.8 4.1-1.8 7-5.5 7-9.8V6l-7-3Z"),
        IconPart(roundRectPath(9.2f, 11f, 5.6f, 4.6f, 1.1f), filled = true),
        IconPart("M10.4 11V9.9a1.6 1.6 0 0 1 3.2 0V11"),
    )
    val WifiOff = s(
        "M12 19.5h.01", "M8.6 15.8a5 5 0 0 1 6.8 0", "M5.2 12.3A10 10 0 0 1 9.7 10",
        "M18.8 12.3a10 10 0 0 0-2-1.4", "M2 8.6a15 15 0 0 1 4-2.5", "M22 8.6A15 15 0 0 0 11 5", "M3 3l18 18",
    )
    val Sliders = s(
        "M4 6h9M17 6h3M4 12h3M11 12h9M4 18h12M20 18h0",
        circlePath(15f, 6f, 2f), circlePath(9f, 12f, 2f), circlePath(18f, 18f, 2f),
    )
    val Sort = s("M7 4v16", "M3 16l4 4 4-4", "M17 20V4", "M13 8l4-4 4 4")
    val Clock = s(circlePath(12f, 12f, 9f), "M12 7v5l3 2")
    val Cash = s(roundRectPath(2.5f, 6f, 19f, 12f, 2.5f), circlePath(12f, 12f, 2.6f), "M6 10v4M18 10v4")
    val Card = s(roundRectPath(2.5f, 5f, 19f, 14f, 2.5f), "M2.5 10h19", "M6.5 15h4")
    val Facebook = s("M14.5 8.5H17V5h-2.6A4 4 0 0 0 10.4 9v2H8v3.5h2.4V21H14v-6.5h2.6l.5-3.5H14V9.3c0-.5.3-.8.5-.8Z")
    val YouTube = IconSpec(
        IconPart(roundRectPath(2.5f, 5.5f, 19f, 13f, 4f)),
        IconPart("M10 9.2v5.6l4.8-2.8L10 9.2Z", filled = true),
    )
    val WhatsApp = s(
        "M4 20l1.2-3.8A8.5 8.5 0 1 1 8.3 19.2L4 20Z",
        "M9.2 8.6c.3 2.9 2.9 5.6 6 6l1-1.3-1.9-.9-.8.8a4 4 0 0 1-2.6-2.6l.8-.8-.9-1.9-1.6.7Z",
    )
    val LinkedIn = IconSpec(
        IconPart(roundRectPath(3f, 3f, 18f, 18f, 3.5f)),
        IconPart("M8 10.5v6"),
        IconPart(circlePath(8f, 7.3f, 1f), filled = true),
        IconPart("M12 16.5v-6M12 13.2a2.6 2.6 0 0 1 5.2 0v3.3"),
    )
    val Globe = s(circlePath(12f, 12f, 9f), "M3 12h18", "M12 3a14 14 0 0 1 0 18M12 3a14 14 0 0 0 0 18")
    val Verified = IconSpec(
        IconPart(
            "M12 2.5l2.4 1.7 2.9-.2 1.1 2.7 2.4 1.7-.9 2.8.9 2.8-2.4 1.7-1.1 2.7-2.9-.2L12 21.5l-2.4-1.7-2.9.2" +
                "-1.1-2.7-2.4-1.7.9-2.8-.9-2.8 2.4-1.7 1.1-2.7 2.9.2L12 2.5Z",
            filled = true, color = Palette.Blue,
        ),
        IconPart("m8.5 12 2.5 2.5 4.5-5", color = Color.White),
    )
}

/** Draws [spec] scaled to the current draw area; stroke widths are in 24-unit icon space like SVG. */
fun DrawScope.drawIcon(spec: IconSpec, tint: Color, strokeWidth: Float) {
    val k = size.minDimension / 24f
    val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    scale(k, pivot = Offset.Zero) {
        for (part in spec.parts) {
            val c = part.color ?: tint
            if (part.filled) drawPath(part.path, c) else drawPath(part.path, c, style = stroke)
        }
    }
}

@Composable
fun Icon(spec: IconSpec, size: Dp, tint: Color, stroke: Float = 2f, modifier: Modifier = Modifier) {
    Spacer(modifier.size(size).drawBehind { drawIcon(spec, tint, stroke) })
}

/** Variant whose tint is read at draw time, so animated colours never recompose. */
@Composable
fun Icon(spec: IconSpec, size: Dp, stroke: Float = 2f, modifier: Modifier = Modifier, tint: () -> Color) {
    Spacer(modifier.size(size).drawBehind { drawIcon(spec, tint(), stroke) })
}
