@file:OptIn(ExperimentalSharedTransitionApi::class)

package com.medget.design

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.layout.LayoutModifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.medget.resources.Res
import com.medget.resources.a11y_add
import com.medget.resources.a11y_cart
import com.medget.resources.a11y_close
import com.medget.resources.a11y_decrease
import com.medget.resources.a11y_increase
import com.medget.resources.a11y_notifications
import com.medget.resources.a11y_show_password
import com.medget.resources.back
import com.medget.resources.optional
import com.medget.resources.out_of_stock
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.max
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.dp

// =============================================================================================
// Shadows: the design's CSS box-shadows, mapped 1:1 onto Compose drop shadows.
// =============================================================================================

/** One CSS box-shadow. A data class, so equal shadows share one cached bitmap. */
@Immutable
data class Elevation(val y: Dp, val blur: Dp, val spread: Dp, val color: Color)

object Shadows {
    // The UI spec's shadow tokens (ui.md 1.4), value for value.
    private val faint = Elevation(1.dp, 2.dp, 0.dp, Color(0x0A0A1033))
    val Card = listOf(faint, Elevation(16.dp, 32.dp, (-20).dp, Color(0x57102060)))
    val Field = listOf(faint, Elevation(14.dp, 28.dp, (-18).dp, Color(0x59102060)))
    val Search = listOf(faint, Elevation(16.dp, 32.dp, (-18).dp, Color(0x61102060)))
    val Glass = listOf(Elevation(8.dp, 22.dp, (-12).dp, Color(0x4D102060)))
    val BlueButton = listOf(Elevation(12.dp, 24.dp, (-10).dp, Color(0xA61F4FE0)))
    val BlueSmall = listOf(Elevation(8.dp, 16.dp, (-6).dp, Color(0x991F4FE0)))
    val Hero = listOf(Elevation(26.dp, 44.dp, (-24).dp, Color(0xCC1F4FE0)))
    val NavBar = listOf(Elevation(6.dp, 22.dp, (-8).dp, Color(0x40102060)))
    val ActionBar = listOf(Elevation((-14).dp, 34.dp, (-20).dp, Color(0x73102060)))
    val RedBadge = listOf(Elevation(6.dp, 12.dp, (-6).dp, Color(0x99C81428)))
    val WhitePill = listOf(Elevation(4.dp, 12.dp, (-6).dp, Color(0x6606156A)))
    val Danger = listOf(Elevation(8.dp, 22.dp, (-14).dp, Color(0x59C81C34)))
    val Segment = listOf(Elevation(8.dp, 18.dp, (-10).dp, Color(0x73102060)))
    val Toast = listOf(Elevation(16.dp, 30.dp, (-14).dp, Color(0x990A1033)))
}

/** Draws CSS box-shadows; see ShadowCache.kt for how they stay cheap to draw. */
fun Modifier.shadows(shape: Shape, layers: List<Elevation>): Modifier =
    if (layers.isEmpty()) this else cachedShadows(shape, layers)

/** Frosted surface: white at .72, a 1px bright rim and the glass drop shadow (ui.md 1.8). */
fun Modifier.glass(shape: Shape, alpha: Float = 0.72f): Modifier =
    shadows(shape, Shadows.Glass)
        .background(Color.White.copy(alpha = alpha), shape)
        .border(1.dp, Color(0xF2FFFFFF), shape)

/** Solid white card with the `card` shadow. */
fun Modifier.card(shape: Shape, layers: List<Elevation> = Shadows.Card): Modifier =
    shadows(shape, layers).background(Color.White, shape)

/** Neutral "studio" backdrop behind every product shot. */
object StudioBrush : ShaderBrush() {
    override fun createShader(size: Size): Shader = RadialGradientShader(
        center = Offset(size.width * 0.5f, size.height * 0.28f),
        radius = max(size.width * 0.95f, size.height * 0.8f),
        colors = listOf(Color.White, Color(0xFFF1F4FA), Color(0xFFE4E9F4)),
        colorStops = listOf(0f, 0.6f, 1f),
    )
}

/** Tinted radial wash used by category tiles: radial-gradient(120% 90% at 70% 20%, tint, #fff 70%). */
@Immutable
class WashBrush(private val tint: Color, private val cx: Float = 0.7f, private val cy: Float = 0.2f, private val stop: Float = 0.7f) : ShaderBrush() {
    override fun createShader(size: Size): Shader = RadialGradientShader(
        center = Offset(size.width * cx, size.height * cy),
        radius = max(size.width * 1.2f, size.height * 0.9f),
        colors = listOf(tint, Color.White),
        colorStops = listOf(0f, stop),
    )

    override fun equals(other: Any?) = other is WashBrush && other.tint == tint && other.cx == cx && other.cy == cy
    override fun hashCode() = tint.hashCode()
}

// =============================================================================================
// Insets
// =============================================================================================

@Composable
fun statusBarTop(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

/** Top of the first row of content: just under the status bar (the design's 52px on a 47px bar). */
@Composable
fun headerTop(): Dp = max(statusBarTop() + 6.dp, 16.dp)

@Composable
fun navBarBottom(): Dp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

// =============================================================================================
// Text
// =============================================================================================

/**
 * Text in the app's type. The Taka sign (৳) isn't in Sora or Manrope and browsers have no system
 * font fallback, so it is drawn in the Bangla face everywhere for a consistent glyph.
 *
 * With [fit] the text shrinks (down to 72%) rather than clip when space is tight: on small phones,
 * with large system fonts, or in longer translations. Unless [maxLines] says otherwise, a fitted
 * single word stays on one line and a phrase may wrap to two, so words are never split.
 */
@Composable
fun Txt(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    align: TextAlign = TextAlign.Unspecified,
    strike: Boolean = false,
    fit: Boolean = false,
    minLines: Int = 1,
) {
    // A single word, price or number ("৳450", "৳1,625", "12") never breaks across lines: splitting
    // it mid-word is never right. It stays on one line, shrinking (fit) or ending in "…" if it must.
    val token = minLines == 1 && text.isNotEmpty() && text.trim().none { it.isWhitespace() }
    val lines = when {
        token -> 1
        fit && maxLines == Int.MAX_VALUE -> if (text.trim().any { it.isWhitespace() }) 2 else 1
        else -> maxLines
    }
    val autoSize = if (fit) rememberFit(style) else null
    // Auto-size only sees overflow when text is clipped; with an ellipsis it would never shrink.
    val overflow = if (fit || lines == Int.MAX_VALUE) TextOverflow.Clip else TextOverflow.Ellipsis
    // One-line text gets a few pixels of slack: Android can measure heavy bold digits a hair
    // narrower than it draws them, which pushed the last digit of a price onto its own line.
    @Suppress("NAME_SHADOWING")
    val modifier = if (lines == 1) modifier.then(OneLineSlack(with(LocalDensity.current) { (1.dp + (style.fontSize.value * 0.04f).dp).roundToPx() })) else modifier
    if ('৳' in text) {
        val bangla = LocalFonts.current.bangla
        val annotated = remember(text, bangla) {
            buildAnnotatedString {
                for (ch in text) {
                    if (ch == '৳') withStyle(SpanStyle(fontFamily = bangla, fontWeight = androidx.compose.ui.text.font.FontWeight.W600)) { append(ch) }
                    else append(ch)
                }
            }
        }
        BasicText(
            annotated,
            modifier,
            style = style.copy(
                textAlign = align,
                textDecoration = if (strike) TextDecoration.LineThrough else style.textDecoration,
            ),
            maxLines = lines,
            minLines = minLines,
            overflow = overflow,
            softWrap = !token,
            autoSize = autoSize,
        )
        return
    }
    BasicText(
        text,
        modifier,
        style = if (strike || align != TextAlign.Unspecified) {
            style.copy(
                textAlign = align,
                textDecoration = if (strike) TextDecoration.LineThrough else style.textDecoration,
            )
        } else style,
        maxLines = lines,
        minLines = minLines,
        overflow = overflow,
        softWrap = !token,
        autoSize = autoSize,
    )
}

/**
 * Lays one-line text out [slack] px wider than its natural width (never wider than allowed), so a
 * width measured a hair short can't wrap or clip the last character.
 */
private class OneLineSlack(private val slack: Int) : LayoutModifier {
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        if (!constraints.hasBoundedWidth) {
            val p = measurable.measure(constraints)
            return layout(p.width, p.height) { p.place(0, 0) }
        }
        val natural = measurable.maxIntrinsicWidth(constraints.maxHeight)
        val w = (natural + slack).coerceIn(constraints.minWidth, constraints.maxWidth)
        val p = measurable.measure(constraints.copy(minWidth = w, maxWidth = w))
        return layout(p.width, p.height) { p.place(0, 0) }
    }

    override fun equals(other: Any?) = other is OneLineSlack && other.slack == slack
    override fun hashCode() = slack
}

/** Shrink-to-fit sizing for [style]: from its own size down to 72% in small steps. */
@Composable
fun rememberFit(style: TextStyle): TextAutoSize = remember(style.fontSize) {
    TextAutoSize.StepBased(minFontSize = style.fontSize * 0.72f, maxFontSize = style.fontSize, stepSize = 0.25.sp)
}

@Composable
fun Txt(text: AnnotatedString, style: TextStyle, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Unspecified) {
    BasicText(text, modifier, style = style.copy(textAlign = align))
}

fun groupThousands(n: Int): String {
    val s = kotlin.math.abs(n).toString()
    val out = StringBuilder()
    for (i in s.indices) {
        if (i > 0 && (s.length - i) % 3 == 0) out.append(',')
        out.append(s[i])
    }
    return (if (n < 0) "-" else "") + out
}

fun taka(n: Int) = "৳" + groupThousands(n)

// =============================================================================================
// Interaction
// =============================================================================================

/** Click with a springy press-scale instead of a ripple. */
@Composable
fun Modifier.tap(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    haptic: Boolean = false,
    onClick: () -> Unit,
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale = animateFloatAsState(
        if (pressed && enabled) pressedScale else 1f,
        spring(dampingRatio = 0.55f, stiffness = 700f),
        label = "press",
    )
    val feedback = LocalHapticFeedback.current
    return this
        .graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
        .clickable(source, null, enabled, role = Role.Button) {
            if (haptic) feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

/** Skews drawn content horizontally (the wordmark's `skewX(-8deg)`). */
fun Modifier.skewX(tangent: Float): Modifier = drawWithContent {
    val m = Matrix()
    m.values[Matrix.SkewX] = tangent
    val cy = size.height / 2f
    withTransform({
        translate(0f, cy)
        transform(m)
        translate(0f, -cy)
    }) { this@drawWithContent.drawContent() }
}

// =============================================================================================
// Shared element transitions
// =============================================================================================

val LocalSharedScope = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/**
 * Inside the main tabs, which stay composed beneath pushed screens rather than taking part in the
 * navigation transitions: whether they are the screen on top.
 */
val LocalShellOnTop = compositionLocalOf<Boolean?> { null }

private val ArtBounds = BoundsTransform { _, _ -> tween(560, easing = Ease.Emphasized) }

/** Lets a product shot fly between screens. */
@Composable
fun Modifier.sharedArt(key: String?): Modifier {
    if (key == null) return this
    val shared = LocalSharedScope.current ?: return this
    val anim = LocalNavAnimScope.current
    if (anim != null) {
        return with(shared) {
            this@sharedArt.sharedElement(rememberSharedContentState(key), anim, boundsTransform = ArtBounds)
        }
    }
    // In the main tabs the "screen" is visible exactly while it is on top.
    val onTop = LocalShellOnTop.current ?: return this
    return with(shared) {
        this@sharedArt.sharedElementWithCallerManagedVisibility(rememberSharedContentState(key), onTop, boundsTransform = ArtBounds)
    }
}

// =============================================================================================
// Screen scaffolding
// =============================================================================================

/** The canvas with its blue/coral morning glow in the top corners. */
@Composable
fun ScreenSurface(
    modifier: Modifier = Modifier,
    glow: Float = 0.24f,
    glowHeight: Dp = 430.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(Palette.Canvas)
            .drawBehind {
                if (glow <= 0.004f) return@drawBehind
                val h = glowHeight.toPx()
                val w = size.width
                // radial-gradient(85% 55% at 92% -6%, rgba(64,110,255,glow), transparent 62%)
                val c1 = Offset(w * 0.92f, -0.06f * h)
                val rx1 = w * 0.85f
                scale(1f, (h * 0.55f) / rx1, pivot = c1) {
                    drawCircle(
                        Brush.radialGradient(
                            0f to Color(0xFF406EFF).copy(alpha = glow), 0.62f to Color(0x00406EFF),
                            center = c1, radius = rx1,
                        ),
                        radius = rx1, center = c1,
                    )
                }
                // radial-gradient(65% 40% at -6% 2%, rgba(255,77,100,glow*.42), transparent 60%)
                val c2 = Offset(-0.06f * w, 0.02f * h)
                val rx2 = w * 0.65f
                scale(1f, (h * 0.4f) / rx2, pivot = c2) {
                    drawCircle(
                        Brush.radialGradient(
                            0f to Color(0xFFFF4D64).copy(alpha = glow * 0.42f), 0.6f to Color(0x00FF4D64),
                            center = c2, radius = rx2,
                        ),
                        radius = rx2, center = c2,
                    )
                }
            },
        content = content,
    )
}

/** Back button + large title row used across secondary screens. */
@Composable
fun TopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    titleSize: Float = 22f,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().height(40.dp).enter(Enter.Rise, 40),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // The back button is navigation: it keeps its own size whatever the shared round button becomes.
        if (onBack != null) CircleButton(Icons.Back, onBack, iconSize = 20.dp, size = 40.dp)
        Txt(title, display(titleSize, tracking = -0.03f), Modifier.weight(1f), maxLines = 1, fit = true)
        trailing()
    }
}

/** 44dp frosted circular button. */
@Composable
fun CircleButton(
    icon: IconSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Palette.Ink,
    stroke: Float = 1.8f,
    iconSize: Dp = 22.dp,
    size: Dp = 44.dp,
    dot: Boolean = false,
    badge: Int = 0,
    /** What a screen reader says; the common icons (back, bell, bag, close) have their own default. */
    description: String? = null,
) {
    val label = description ?: when (icon) {
        Icons.Back -> stringResource(Res.string.back)
        Icons.Bell -> stringResource(Res.string.a11y_notifications)
        Icons.Bag -> stringResource(Res.string.a11y_cart)
        Icons.CloseSmall, Icons.Close -> stringResource(Res.string.a11y_close)
        else -> null
    }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size).tap(onClick = onClick).glass(CircleShape)
                .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, iconSize, tint, stroke) }
        if (dot) {
            Box(
                Modifier.align(Alignment.TopEnd).offset((-11).dp, 10.dp).size(12.dp)
                    .background(Color.White, CircleShape).padding(2.dp).background(Palette.Red, CircleShape),
            )
        }
        if (badge > 0) CountBadge(badge, Modifier.align(Alignment.TopEnd).offset(3.dp, (-3).dp))
    }
}

/** Red counter that springs whenever the count changes. */
@Composable
fun CountBadge(count: Int, modifier: Modifier = Modifier, small: Boolean = false, ring: Color = Color(0xFFF6F8FC)) {
    val scale = remember { Animatable(1f) }
    var last by remember { mutableStateOf(count) }
    LaunchedEffect(count) {
        if (count != last) {
            last = count
            scale.snapTo(0.55f)
            scale.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 520f))
        }
    }
    val h = if (small) 18.dp else 20.dp
    Box(
        modifier
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
            .defaultMinSize(minWidth = h)
            .height(h)
            .background(ring, CircleShape)
            .padding(2.dp)
            .background(Grad.Red, CircleShape)
            .padding(horizontal = if (small) 3.dp else 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Txt(count.toString(), ui(if (small) 10f else 11f, 800, Color.White))
    }
}

// =============================================================================================
// Buttons
// =============================================================================================

/** Every button and pill is a capsule: the corner radius is half the height (ui.md 1.5). */
private fun capsule(height: Dp) = RoundedCornerShape(height / 2)

/** The 1px white highlight along the top edge of a primary button. */
private val TopHighlight = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent))

/** Small rotating arc shown while a request is in flight. */
@Composable
fun Spinner(size: Dp = 20.dp, color: Color = Color.White, modifier: Modifier = Modifier) {
    Spacer(
        modifier.size(size).spinning(800).drawBehind {
            val w = 2.4.dp.toPx()
            drawArc(
                color, startAngle = 0f, sweepAngle = 270f, useCenter = false,
                topLeft = Offset(w / 2, w / 2), size = Size(this.size.width - w, this.size.height - w),
                style = Stroke(w, cap = androidx.compose.ui.graphics.StrokeCap.Round),
            )
        },
    )
}

/** Primary button (ui.md 2.1): 56 high, capsule, blue gradient, 22 side padding, 16/800 label, 20 icons. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: IconSpec? = null,
    trailing: IconSpec? = null,
    height: Dp = 56.dp,
    enabled: Boolean = true,
    fontSize: Float = 16f,
    sweep: Boolean = false,
    loading: Boolean = false,
) {
    val shape = capsule(height)
    if (loading) {
        Row(
            modifier.height(height).shadows(shape, Shadows.BlueButton).background(Grad.Blue, shape).padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spinner()
            Txt(text, ui(fontSize, 800, Color.White), maxLines = 1, fit = true)
        }
        return
    }
    val bg = if (enabled) {
        Modifier.shadows(shape, Shadows.BlueButton).background(Grad.Blue, shape).border(1.dp, TopHighlight, shape).clip(shape)
            .then(if (sweep) Modifier.sweep(60.dp, 0.3f) else Modifier)
    } else {
        Modifier.background(Palette.Disabled, shape)
    }
    val fg = if (enabled) Color.White else Palette.Slate
    Row(
        modifier.height(height).tap(enabled = enabled, onClick = onClick).then(bg).padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) Icon(leading, 20.dp, fg, 2f)
        Txt(text, ui(fontSize, 800, fg), Modifier.weight(1f, fill = false), maxLines = 1, fit = true)
        if (trailing != null) Icon(trailing, 20.dp, fg, 2.2f)
    }
}

enum class ButtonTone { Glass, Outline, Danger, White, Tint }

/**
 * Glass, outline, danger, white and tint buttons (ui.md 2.1). Unless told otherwise a glass, danger,
 * white or tint button is 48 high with a 14/800 label and an outline button is 56 high with 16/800.
 */
@Composable
fun SoftButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: ButtonTone = ButtonTone.Glass,
    leading: IconSpec? = null,
    trailing: IconSpec? = null,
    height: Dp = Dp.Unspecified,
    fontSize: Float = Float.NaN,
    horizontalPadding: Dp = 22.dp,
) {
    val h = if (height != Dp.Unspecified) height else if (tone == ButtonTone.Outline) 56.dp else 48.dp
    val size = if (!fontSize.isNaN()) fontSize else if (tone == ButtonTone.Outline) 16f else 14f
    val shape = capsule(h)
    val (surface, fg) = when (tone) {
        ButtonTone.Glass -> Modifier.glass(shape) to Palette.Ink
        ButtonTone.Outline -> Modifier.background(Color.White, shape).border(1.5.dp, Color(0xFFC9D6FB), shape) to Palette.BlueDeep
        ButtonTone.Danger -> Modifier.shadows(shape, Shadows.Danger).background(Color.White.copy(alpha = 0.72f), shape)
            .border(1.dp, Color(0xFFF6C9D0), shape) to Palette.RedDeep
        ButtonTone.White -> Modifier.shadows(shape, Shadows.WhitePill).background(Color.White, shape) to Palette.BlueDeep
        ButtonTone.Tint -> Modifier.background(Palette.BlueTint, shape) to Palette.BlueDeep
    }
    Row(
        modifier.height(h).tap(onClick = onClick).then(surface).padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(if (tone == ButtonTone.Tint) 6.dp else 10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) Icon(leading, if (size < 14f) 16.dp else 20.dp, fg, 2f)
        Txt(text, ui(size, 800, fg), Modifier.weight(1f, fill = false), maxLines = 1, fit = true)
        if (trailing != null) Icon(trailing, 20.dp, fg, 2.2f)
    }
}

/** Text link: 44 high, 14/800 deep blue. */
@Composable
fun TextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, size: Float = 14f, leading: IconSpec? = null) {
    Row(
        modifier.height(44.dp).tap(pressedScale = 0.94f, onClick = onClick).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (leading != null) Icon(leading, 18.dp, Palette.BlueDeep, 2.2f)
        Txt(text, ui(size, 800, Palette.BlueDeep), maxLines = 1, fit = true)
    }
}

/** Blue round "+" that adds a product to the cart: a 40 gradient circle in a 44 slot. */
@Composable
fun AddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.a11y_add)
    Box(modifier.size(44.dp).tap(pressedScale = 0.9f, haptic = true, onClick = onClick).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(40.dp).shadows(CircleShape, Shadows.BlueSmall).background(Grad.Blue, CircleShape),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Plus, 20.dp, Color.White, 2.4f) }
    }
}

/**
 * Glass −/qty/+ stepper (ui.md 2.1): a 40 high pill with 32 circle buttons in 40 slots (44 target),
 * minus on blue tint, plus on the blue gradient, the count in Sora 15. The count rolls as it changes.
 */
@Composable
fun Stepper(
    qty: Int,
    onDec: () -> Unit,
    onInc: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = 108.dp,
    height: Dp = 40.dp,
    /** False at the stock limit: the plus fades to 40% (it still answers a tap so the screen can say why). */
    canIncrease: Boolean = true,
) {
    val shape = RoundedCornerShape(height / 2)
    val slot = 40.dp
    val lessLabel = stringResource(Res.string.a11y_decrease)
    val moreLabel = stringResource(Res.string.a11y_increase)
    Row(
        modifier
            .then(if (width != null) Modifier.width(width) else Modifier)
            .height(height)
            .glass(shape)
            .padding(horizontal = (height - slot).coerceAtLeast(0.dp) / 2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(Modifier.size(slot).tap(pressedScale = 0.86f, haptic = true, onClick = onDec).semantics { contentDescription = lessLabel }, contentAlignment = Alignment.Center) {
            Box(Modifier.size(32.dp).background(Palette.BlueTint, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Minus, 16.dp, Palette.BlueDeep, 2.6f)
            }
        }
        RollingNumber(qty, display(15f), Modifier.defaultMinSize(minWidth = 22.dp))
        Box(Modifier.size(slot).tap(pressedScale = 0.86f, haptic = true, onClick = onInc).semantics { contentDescription = moreLabel }, contentAlignment = Alignment.Center) {
            Box(Modifier.size(32.dp).graphicsLayer { alpha = if (canIncrease) 1f else 0.4f }.background(Grad.Blue, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Plus, 16.dp, Color.White, 2.6f)
            }
        }
    }
}
/** A number that slides up when it grows and down when it shrinks. */
@Composable
fun RollingNumber(value: Int, style: TextStyle, modifier: Modifier = Modifier, format: (Int) -> String = { it.toString() }) {
    AnimatedContent(
        targetState = value,
        modifier = modifier,
        contentAlignment = Alignment.Center,
        transitionSpec = {
            val up = targetState > initialState
            (slideInVertically(tween(260, easing = Ease.Emphasized)) { if (up) it else -it } + fadeIn(tween(200)))
                .togetherWith(slideOutVertically(tween(260, easing = Ease.Emphasized)) { if (up) -it else it } + fadeOut(tween(160)))
                .using(SizeTransform(clip = true))
        },
        label = "roll",
    ) { Txt(format(it), style, align = TextAlign.Center) }
}

/** Remembers whether a value has ever changed since first composition. Not observable state. */
private class SwitchTracker(private var last: Boolean) {
    private var changed = false

    fun update(value: Boolean): Boolean {
        if (value != last) {
            last = value
            changed = true
        }
        return changed
    }
}

/** "+" until the product is in the cart, then a stepper that springs open from the right (gl-stretch). */
@Composable
fun AddOrStepper(
    qty: Int,
    onAdd: () -> Unit,
    onInc: () -> Unit,
    onDec: () -> Unit,
    modifier: Modifier = Modifier,
    stepperWidth: Dp? = null,
    canIncrease: Boolean = true,
) {
    // Animate only a real switch (added to / emptied from the bag), never a card that is merely
    // being built: scrolled into view, or shown again after navigating back.
    val inBag = qty > 0
    val switch = remember { SwitchTracker(inBag) }
    val animate = switch.update(inBag)
    Box(modifier, contentAlignment = Alignment.CenterEnd) {
        if (inBag) {
            Stepper(qty, onDec, onInc, Modifier.enter(Enter.Stretch, always = animate), canIncrease = canIncrease, width = stepperWidth)
        } else {
            AddButton(onAdd, Modifier.enter(Enter.Pop, durationMs = 380, always = animate))
        }
    }
}

// =============================================================================================
// Chips and badges
// =============================================================================================

@Composable
fun DiscountBadge(percent: Int, muted: Boolean, modifier: Modifier = Modifier) {
    // Offer badge (ui.md 2.3): 22 high, capsule, offer gradient and shadow, 11/800 white; muted when out of stock.
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier.height(22.dp)
            .then(
                if (muted) Modifier.background(Palette.Disabled, shape)
                else Modifier.shadows(shape, Shadows.RedBadge).background(Grad.Red, shape),
            )
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Txt("−$percent%", ui(11f, 800, if (muted) Palette.Slate else Color.White)) }
}

/** Tinted pill with an icon, e.g. "You save ৳573" or "Out of stock". */
@Composable
fun TintChip(
    text: String,
    icon: IconSpec,
    modifier: Modifier = Modifier,
    fg: Color = Palette.RedDeep,
    bg: Color = Palette.RedTint,
    height: Dp = 28.dp,
    fontSize: Float = 12.5f,
) {
    // Save chip (ui.md 2.3): red tint, a tag icon and 12-13/800 text, 28 high (32 on the product page).
    Row(
        modifier.height(height).background(bg, RoundedCornerShape(height / 2)).padding(start = 10.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, 14.dp, fg, 2.2f)
        Txt(text, ui(fontSize, 800, fg), maxLines = 1)
    }
}

/** Frosted "Out of stock" label laid over a studio tile. */
@Composable
fun OutOfStockPill(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(13.dp)
    Row(
        modifier.height(26.dp).glass(shape).padding(start = 8.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(Icons.Ban, 13.dp, Palette.RedDeep, 2.4f)
        Txt(
            stringResource(Res.string.out_of_stock),
            ui(11f, 800, Palette.RedDeep), maxLines = 1,
        )
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: String? = "View all", onAction: () -> Unit = {}) {
    // Section header (ui.md 3.5): 28 high, Sora 19; the "View all" link has a 44 touch target.
    Row(
        modifier.fillMaxWidth().height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Txt(title, display(19f, 700, tracking = -0.02f), Modifier.weight(1f, fill = false), maxLines = 1, fit = true)
        if (action != null) {
            Row(
                Modifier.requiredHeight(44.dp).offset(x = 8.dp).tap(pressedScale = 0.94f, onClick = onAction).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Txt(action, ui(13f, 800, Palette.Blue))
                Icon(Icons.ChevronRight, 16.dp, Palette.Blue, 2.4f)
            }
        }
    }
}

@Composable
fun Overline(text: String, modifier: Modifier = Modifier, color: Color = Palette.Slate) {
    Txt(text.uppercase(), overline(color), modifier)
}

/** Verified-seller tick + company name. */
@Composable
fun CompanyLine(company: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(Icons.Verified, 14.dp, Palette.Blue, 2.4f)
        Txt(company, ui(12f, 600, Palette.Slate, lineHeight = 16f), maxLines = 1)
    }
}

@Composable
fun PriceRow(price: Int, mrp: Int, muted: Boolean = false, size: Float = 18f, modifier: Modifier = Modifier) {
    // On narrow cards both prices shrink a little rather than push each other out.
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Txt(
            taka(price), display(size, color = if (muted) Palette.Slate else Palette.Ink, lineHeight = size + 6f),
            Modifier.weight(1f, fill = false), maxLines = 1, fit = true,
        )
        Txt(taka(mrp), ui(12f, 600, Palette.Slate), Modifier.weight(1f, fill = false), maxLines = 1, strike = true, fit = true)
    }
}

/** Rounded square holding an icon (field leading tiles, list rows). */
@Composable
fun IconTile(
    icon: IconSpec,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    radius: Dp = 12.dp,
    bg: Color = Palette.BlueTint,
    fg: Color = Palette.Blue,
    iconSize: Dp = 20.dp,
    stroke: Float = 2f,
) {
    Box(modifier.size(size).background(bg, RoundedCornerShape(radius)), contentAlignment = Alignment.Center) {
        Icon(icon, iconSize, fg, stroke)
    }
}

@Composable
fun BlueTile(icon: IconSpec, modifier: Modifier = Modifier, size: Dp = 38.dp, radius: Dp = 11.dp, iconSize: Dp = 19.dp, stroke: Float = 2.4f) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier.size(size).background(Palette.Blue, shape),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, iconSize, Color.White, stroke) }
}

/** Translucent tile on blue panels. */
@Composable
fun FrostTile(icon: IconSpec, modifier: Modifier = Modifier, size: Dp = 38.dp, radius: Dp = 11.dp, iconSize: Dp = 20.dp) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier.size(size).background(Color.White.copy(alpha = 0.16f), shape).border(1.dp, Color.White.copy(alpha = 0.32f), shape),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, iconSize, Color.White, 1.9f) }
}

@Composable
fun ErrorLine(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier.enter(Enter.Rise, durationMs = 400, always = true),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.Info, 16.dp, Palette.RedDeep, 2.2f)
        Txt(text, ui(13f, 700, Palette.RedDeep, lineHeight = 18f))
    }
}

// =============================================================================================
// Brand
// =============================================================================================

@Composable
fun Wordmark(size: Float = 21f, modifier: Modifier = Modifier, light: Boolean = false) {
    val text = remember(light) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = if (light) Color.White else Palette.Navy)) { append("Med") }
            withStyle(SpanStyle(color = if (light) Palette.Pink else Color(0xFFE0243B))) { append("get") }
        }
    }
    // A logo, not reading text: it keeps its size whatever the system font setting.
    NoFontScale { Txt(text, display(size, 800), modifier.skewX(-0.14f)) }
}

@Composable
fun LogoMark(modifier: Modifier = Modifier.size(36.dp, 35.dp)) {
    ArtImage(LogoArt, modifier)
}

@Composable
fun Brand(modifier: Modifier = Modifier, markWidth: Dp = 36.dp, textSize: Float = 21f) {
    Row(modifier.height(44.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LogoMark(Modifier.size(markWidth, markWidth * 0.974f))
        Wordmark(textSize)
    }
}

// =============================================================================================
// Decorative deep-blue panel
// =============================================================================================

/** A faint frosted circle; positions follow CSS (left/top or right/bottom of the panel). */
@Immutable
class Orb(
    val size: Dp,
    val left: Dp? = null,
    val top: Dp? = null,
    val right: Dp? = null,
    val bottom: Dp? = null,
    val fill: Float = 0.10f,
    val rim: Float = 0.2f,
)

fun Modifier.orbs(vararg orbs: Orb): Modifier = drawBehind {
    for (o in orbs) {
        val d = o.size.toPx()
        val x = o.left?.toPx() ?: (size.width - (o.right?.toPx() ?: 0f) - d)
        val y = o.top?.toPx() ?: (size.height - (o.bottom?.toPx() ?: 0f) - d)
        val c = Offset(x + d / 2f, y + d / 2f)
        drawCircle(Color.White.copy(alpha = o.fill), d / 2f, c)
        drawCircle(Color.White.copy(alpha = o.rim), d / 2f, c, style = Stroke(1.dp.toPx()))
    }
}

/** Deep-blue gradient surface with orbs and the light sweep (offer banners, totals, helpline). */
@Composable
fun DeepPanel(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    shadow: List<Elevation> = Shadows.Hero,
    orbs: Array<Orb> = emptyArray(),
    sweepAlpha: Float = 0.1f,
    sweepPeriod: Int = 6000,
    sweepDelay: Int = 1600,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    Box(
        modifier
            .shadows(shape, shadow)
            .clip(shape)
            .background(Grad.Deep)
            .orbs(*orbs)
            .then(if (sweepAlpha > 0f) Modifier.sweep(70.dp, sweepAlpha, sweepPeriod, sweepDelay) else Modifier),
        content = content,
    )
}

// =============================================================================================
// Product studio tile
// =============================================================================================

/** Product art on the studio backdrop, standing on a soft mirror reflection. */
@Composable
fun StudioArt(
    art: Art,
    artWidth: Dp,
    artHeight: Dp,
    modifier: Modifier = Modifier,
    reflection: Dp = 20.dp,
    reflectionAlpha: Float = 0.16f,
    sharedKey: String? = null,
    artModifier: Modifier = Modifier,
) {
    val texts = rememberArtTexts(art)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(
            artModifier
                .sharedArt(sharedKey)
                .size(artWidth, artHeight)
                .drawBehind { drawArt(art, texts) },
        )
        if (reflection > 0.dp) {
            Spacer(
                Modifier
                    .size(artWidth, reflection)
                    .clipToBounds()
                    .graphicsLayer {
                        alpha = reflectionAlpha
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        val h = artHeight.toPx()
                        withTransform({
                            translate(0f, h)
                            scale(1f, -1f, Offset.Zero)
                        }) {
                            val s = size
                            // Draw at the art's full size; the clip shows only its mirrored foot.
                            drawContext.size = Size(s.width, h)
                            drawArt(art, texts)
                            drawContext.size = s
                        }
                        drawRect(Brush.verticalGradient(listOf(Color.Black, Color.Transparent)), blendMode = BlendMode.DstIn)
                    },
            )
        }
    }
}

@Composable
fun StudioTile(
    art: Art,
    artWidth: Dp,
    artHeight: Dp,
    modifier: Modifier = Modifier,
    radius: Dp = 18.dp,
    sharedKey: String? = null,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val shape = RoundedCornerShape(radius)
    Box(modifier.clip(shape).background(StudioBrush)) {
        StudioArt(art, artWidth, artHeight, Modifier.align(Alignment.BottomCenter), sharedKey = sharedKey)
        content()
    }
}

/** Small square product thumbnail without reflection (order rows). */
@Composable
fun ProductThumb(art: Art, size: Dp = 52.dp, border: Color = Color.White, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.size(size).clip(shape).background(StudioBrush).border(2.dp, border, shape),
        contentAlignment = Alignment.Center,
    ) {
        val (w, h) = thumbSize(art, size)
        ArtImage(art, Modifier.size(w, h))
    }
}

private fun thumbSize(art: Art, box: Dp): Pair<Dp, Dp> {
    val h = box * 0.77f
    val ratio = art.viewBox.width / art.viewBox.height
    return (h * ratio) to h
}

// =============================================================================================
// Inputs
// =============================================================================================

/** Fields are 56 high with an 18 corner (ui.md 2.2). */
private val FieldShape = RoundedCornerShape(18.dp)
private val SelectionColors = TextSelectionColors(handleColor = Palette.Blue, backgroundColor = Palette.Blue.copy(alpha = 0.25f))

@Composable
fun FieldLabel(label: String, required: Boolean = false, optional: Boolean = false) {
    val optionalText = stringResource(Res.string.optional)
    val t = buildAnnotatedString {
        append(label)
        if (required) withStyle(SpanStyle(color = Palette.RedDeep)) { append(" *") }
        if (optional) withStyle(SpanStyle(color = Palette.Slate, fontWeight = androidx.compose.ui.text.font.FontWeight.W600)) { append(" $optionalText") }
    }
    Txt(t, ui(13f, 800, Palette.Body, lineHeight = 18f))
}

/** Focus ring + rim shared by text fields and pickers: 1.5 white rim, blue on focus, red when invalid. */
@Composable
private fun Modifier.fieldChrome(focused: Boolean, error: Boolean, disabled: Boolean = false): Modifier {
    val ring = animateFloatAsState(if (focused || error) 1f else 0f, tween(200), label = "ring")
    val rim by animateColorAsState(
        when {
            error -> Palette.RedDeep
            focused -> Palette.Blue
            disabled -> Color(0x120A1033)
            else -> Color(0xF2FFFFFF)
        },
        tween(200), label = "rim",
    )
    val ringColor = if (error) Color(0x1FC81C34) else Color(0x241F4FE0)
    return this
        .drawBehind {
            val r = ring.value
            if (r > 0f) {
                val g = 4.dp.toPx() * r
                drawRoundRect(
                    ringColor.copy(alpha = ringColor.alpha * r),
                    Offset(-g, -g), Size(size.width + 2 * g, size.height + 2 * g),
                    CornerRadius(18.dp.toPx() + g),
                )
            }
        }
        .then(
            if (disabled) Modifier.background(Color.White.copy(alpha = 0.5f), FieldShape)
            else Modifier.shadows(FieldShape, Shadows.Field).background(Color.White, FieldShape),
        )
        .border(1.5.dp, rim, FieldShape)
}

@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    icon: IconSpec,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    required: Boolean = false,
    optional: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    error: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    multilineHeight: Dp? = null,
    /** Shown but not editable (a value that can't change here); drawn like a disabled field. */
    readOnly: Boolean = false,
    /** A line under the field, in red: what is wrong and what to do. */
    errorText: String? = null,
) {
    var focused by remember { mutableStateOf(false) }
    var reveal by remember { mutableStateOf(false) }
    val showPasswordLabel = stringResource(Res.string.a11y_show_password)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) FieldLabel(label, required, optional)
        Row(
            Modifier
                .fillMaxWidth()
                .height(multilineHeight ?: 56.dp)
                .fieldChrome(focused, error || errorText != null, disabled = readOnly)
                .padding(start = 8.dp, end = 6.dp, top = if (multilineHeight != null) 8.dp else 0.dp),
            verticalAlignment = if (multilineHeight != null) Alignment.Top else Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconTile(icon, bg = if (readOnly) Color(0x0D0A1033) else Palette.BlueTint, fg = if (readOnly) Palette.Slate else Palette.Blue)
            Box(
                Modifier.weight(1f).then(if (multilineHeight != null) Modifier.padding(top = 9.dp, bottom = 8.dp) else Modifier),
                contentAlignment = if (multilineHeight != null) Alignment.TopStart else Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Txt(placeholder, ui(16f, 600, Palette.Slate, lineHeight = 22f), maxLines = if (multilineHeight != null) 3 else 1)
                }
                CompositionLocalProvider(LocalTextSelectionColors provides SelectionColors) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
                        textStyle = ui(16f, 600, if (readOnly) Palette.Slate else Palette.Ink, lineHeight = 22f),
                        readOnly = readOnly,
                        singleLine = multilineHeight == null,
                        cursorBrush = SolidColor(Palette.Blue),
                        visualTransformation = if (password && !reveal) PasswordVisualTransformation() else VisualTransformation.None,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (password) KeyboardType.Password else keyboardType,
                            imeAction = imeAction,
                        ),
                        keyboardActions = KeyboardActions(onAny = { onImeAction() }),
                    )
                }
            }
            if (password) {
                Box(
                    Modifier.size(44.dp).tap(pressedScale = 0.9f) { reveal = !reveal }
                        .semantics { contentDescription = showPasswordLabel },
                    contentAlignment = Alignment.Center,
                ) { Icon(if (reveal) Icons.EyeOff else Icons.Eye, 20.dp, Palette.Slate, 2f) }
            }
        }
        if (errorText != null) ErrorLine(errorText)
    }
}

/** A select field that opens a bottom sheet picker. */
@Composable
fun PickerField(
    label: String,
    value: String,
    placeholder: String,
    icon: IconSpec,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FieldLabel(label, required = true)
        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .tap(enabled = enabled, pressedScale = 0.98f, onClick = onClick)
                .fieldChrome(focused = false, error = false, disabled = !enabled)
                .padding(start = 8.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            IconTile(
                icon,
                bg = if (enabled) Palette.BlueTint else Color(0x0D0A1033),
                fg = if (enabled) Palette.Blue else Palette.Slate,
            )
            Txt(
                value.ifEmpty { placeholder },
                ui(16f, if (value.isEmpty()) 600 else 700, if (value.isEmpty()) Palette.Slate else Palette.Ink, lineHeight = 22f),
                Modifier.weight(1f), maxLines = 1,
            )
            Icon(Icons.ChevronDown, 20.dp, if (enabled) Palette.Slate else Palette.Slate.copy(alpha = 0.55f), 2.2f)
        }
    }
}

// =============================================================================================
// Bars and overlays
// =============================================================================================

/** Frosted sticky action bar pinned to the bottom of a screen (ui.md 2.8): 28 top corners, 56 actions 12 apart. */
@Composable
fun ActionBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Row(
        modifier
            .fillMaxWidth()
            .enter(Enter.Up, 450)
            .shadows(shape, Shadows.ActionBar)
            .background(Color.White.copy(alpha = 0.92f), shape)
            .border(1.dp, Color(0xF2FFFFFF), shape)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp + max(navBarBottom(), 12.dp)),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/** Ink toast (ui.md 2.9): 44 high capsule, a blue disc with a tick, 14/800 white text; it springs up and dismisses itself. */
@Composable
fun Toast(message: String?, onDone: () -> Unit, modifier: Modifier = Modifier) {
    if (message == null) return
    LaunchedEffect(message) {
        delay(2400)
        onDone()
    }
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier
            .enter(Enter.Pop, durationMs = 420, always = true)
            .height(44.dp)
            .shadows(shape, Shadows.Toast)
            .background(Palette.Ink, shape)
            .padding(start = 12.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(24.dp).background(Grad.Blue, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Check, 14.dp, Color.White, 3f)
        }
        Txt(message, ui(14f, 800, Color.White))
    }
}

/** Glass segmented switch (ui.md 2.1): a 52 track with 4 padding and 44 pills; the selected pill is white and slides. */
@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<IconSpec>? = null,
    height: Dp = 52.dp,
    fontSize: Float = 14f,
) {
    val shape = RoundedCornerShape(height / 2)
    val pill = RoundedCornerShape((height - 8.dp) / 2)
    val thumb = animateFloatAsState(selected.toFloat(), spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow), label = "seg")
    Box(modifier.fillMaxWidth().height(height).glass(shape).padding(4.dp)) {
        Box(
            Modifier
                .fillMaxWidth(1f / options.size)
                .fillMaxSize()
                .graphicsLayer { translationX = thumb.value * size.width }
                .shadows(pill, Shadows.Segment)
                .background(Color.White, pill),
        )
        Row(Modifier.fillMaxSize()) {
            options.forEachIndexed { i, label ->
                val on = i == selected
                val color by animateColorAsState(if (on) Palette.Ink else Palette.Slate, tween(250), label = "segc")
                Row(
                    Modifier.weight(1f).fillMaxSize().tap(pressedScale = 0.97f) { onSelect(i) },
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (icons != null) Icon(icons[i], 18.dp, stroke = 2f) { color }
                    val style = ui(fontSize, if (on) 800 else 700)
                    BasicText(
                        label, Modifier.padding(horizontal = 2.dp), style = style, color = { color }, maxLines = 1,
                        overflow = TextOverflow.Clip, autoSize = rememberFit(style),
                    )
                }
            }
        }
    }
}
/** A row of label/value pairs used in order summaries. */
@Composable
fun SummaryRow(label: String, value: String, valueColor: Color = Palette.Ink, valueWeight: Int = 700) {
    Row(Modifier.fillMaxWidth().heightIn(min = 30.dp), verticalAlignment = Alignment.CenterVertically) {
        Txt(label, ui(14f, 600, Palette.Slate), Modifier.weight(1f))
        Txt(value, ui(14f, valueWeight, valueColor))
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier, color: Color = Color(0x120A1033)) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

/** Content padding helper for scrolling screens. */
@Composable
fun screenPadding(bottom: Dp = 32.dp) = PaddingValues(start = 16.dp, end = 16.dp, top = headerTop(), bottom = bottom + navBarBottom())

/** Helper to keep transform-origin math readable. */
val RightCenter = TransformOrigin(1f, 0.5f)

/** Keeps content top-aligned inside a box that is shorter than the content. */
fun Modifier.topAligned() = wrapContentHeight(Alignment.Top, unbounded = true)
