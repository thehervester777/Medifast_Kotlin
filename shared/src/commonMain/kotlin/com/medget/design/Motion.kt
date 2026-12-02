package com.medget.design

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.invalidatePlacement
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp

/** Entrance styles from the design's motion spec (gl-rise, gl-up, gl-fade, gl-zoom, gl-slide, gl-pop). */
enum class Enter { Rise, Up, Fade, Zoom, Slide, Pop, Stretch }

/**
 * Whether a screen's intro has already played. Screens restored from the back stack rest on their
 * finished frame instead of replaying the stagger, and lazily composed rows don't animate in late.
 */
@Stable
class IntroState(played: Boolean, restoring: Boolean = false) {
    var played by mutableStateOf(played)

    /**
     * True while a screen coming back from the back stack (or a revisited tab) is being rebuilt.
     * Nothing animates in then, not even `always` entrances: the screen should look exactly as
     * it was left.
     */
    var restoring by mutableStateOf(restoring)
}

val LocalIntro = compositionLocalOf { IntroState(played = true) }

/** Wrap a screen so its `Modifier.enter` animations play once per visit. */
@Composable
fun IntroScope(content: @Composable () -> Unit) {
    var played by rememberSaveable { mutableStateOf(false) }
    val state = remember { IntroState(played = played, restoring = played) }
    LaunchedEffect(Unit) {
        // Everything composed in the first frame has latched its state by now.
        delay(32)
        played = true
        state.played = true
        state.restoring = false
    }
    CompositionLocalProvider(LocalIntro provides state, content = content)
}

/**
 * Intro state for content that arrives with server data. It plays its entrance when the data first
 * shows up, and follows the screen's own intro when the data was already cached. New [keys] (a new
 * search, say) start a fresh intro.
 */
@Composable
fun rememberDataIntro(ready: Boolean, vararg keys: Any?): IntroState {
    val outer = LocalIntro.current
    val state = remember(*keys) {
        IntroState(played = ready && outer.played, restoring = ready && outer.restoring)
    }
    LaunchedEffect(state, ready) {
        if (ready) {
            delay(32)
            state.played = true
            state.restoring = false
        }
    }
    return state
}

/** Provides [intro] to [content] so its `Modifier.enter` animations follow it. */
@Composable
fun WithIntro(intro: IntroState, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalIntro provides intro, content = content)
}

/**
 * Plays an entrance once when first attached. With [always] the animation also plays for content that
 * appears after the screen intro (e.g. a stepper replacing an add button).
 */
fun Modifier.enter(
    kind: Enter = Enter.Rise,
    delayMs: Int = 0,
    durationMs: Int = defaultDuration(kind),
    always: Boolean = false,
): Modifier = this then EnterElement(kind, delayMs, durationMs, always)

private fun defaultDuration(kind: Enter) = when (kind) {
    Enter.Rise -> 800
    Enter.Up -> 900
    Enter.Fade -> 700
    Enter.Zoom -> 900
    Enter.Slide -> 700
    Enter.Pop -> 600
    Enter.Stretch -> 350
}

private data class EnterElement(val kind: Enter, val delayMs: Int, val durationMs: Int, val always: Boolean) :
    ModifierNodeElement<EnterNode>() {
    override fun create() = EnterNode(kind, delayMs, durationMs, always)
    override fun update(node: EnterNode) {
        node.kind = kind
    }
}

private class EnterNode(var kind: Enter, val delayMs: Int, val durationMs: Int, val always: Boolean) :
    Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    /** Null while at rest: the content is placed as is, with no graphics layer at all. */
    private var progress: Animatable<Float, AnimationVector1D>? = null

    override fun onAttach() {
        val intro = currentValueOf(LocalIntro)
        // Decided synchronously, so content that should not animate is never drawn hidden for a frame.
        if (intro.restoring || (!always && intro.played)) {
            progress = null
            return
        }
        val anim = Animatable(0f)
        progress = anim
        coroutineScope.launch {
            if (delayMs > 0) delay(delayMs.toLong())
            val easing: Easing = when (kind) {
                Enter.Pop, Enter.Stretch -> Ease.Spring
                else -> Ease.Emphasized
            }
            anim.animateTo(1f, tween(durationMs, easing = easing))
            // Done: drop the layer so the element costs nothing while scrolling.
            progress = null
            invalidatePlacement()
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val p = measurable.measure(constraints)
        return layout(p.width, p.height) {
            // Read here, not in measure: finishing the animation re-runs placement only.
            val anim = progress
            if (anim == null) {
                p.place(0, 0)
                return@layout
            }
            p.placeWithLayer(0, 0) {
                // Where supported, fade per draw call: no offscreen buffer and shadows aren't clipped.
                compositingStrategy = com.medget.FadeCompositing
                val t = anim.value
                when (kind) {
                    Enter.Rise -> { alpha = t.coerceIn(0f, 1f); translationY = (1f - t) * 18f * density }
                    Enter.Up -> { alpha = t.coerceIn(0f, 1f); translationY = (1f - t) * 40f * density }
                    Enter.Fade -> alpha = t
                    Enter.Zoom -> { alpha = t.coerceIn(0f, 1f); val s = 0.94f + 0.06f * t; scaleX = s; scaleY = s }
                    Enter.Slide -> { alpha = t.coerceIn(0f, 1f); translationX = (t - 1f) * 24f * density }
                    Enter.Pop -> { alpha = (t * 1.6f).coerceIn(0f, 1f); val s = 0.4f + 0.6f * t; scaleX = s; scaleY = s }
                    Enter.Stretch -> {
                        alpha = (t * 2f).coerceIn(0f, 1f)
                        scaleX = 0.3f + 0.7f * t
                        transformOrigin = TransformOrigin(1f, 0.5f)
                    }
                }
            }
        }
    }
}

/** Gentle vertical bob (gl-float): 7dp over [periodMs], driven entirely in the graphics layer. */
fun Modifier.floating(periodMs: Int = 5000, amplitude: Dp = 7.dp, phaseMs: Int = 0): Modifier =
    this then LoopElement(LoopKind.Float, periodMs, amplitude.value, phaseMs)

/** Continuous rotation (gl-spin). */
fun Modifier.spinning(periodMs: Int): Modifier = this then LoopElement(LoopKind.Spin, periodMs, 0f, 0)

/** Breathing scale/opacity used on hero rings (em-ring / os-ring). */
fun Modifier.breathing(periodMs: Int = 3600, phaseMs: Int = 0): Modifier =
    this then LoopElement(LoopKind.Breathe, periodMs, 0f, phaseMs)

/** Slow drift for background orbs (sp-orb). */
fun Modifier.drifting(periodMs: Int, phaseMs: Int = 0): Modifier =
    this then LoopElement(LoopKind.Drift, periodMs, 0f, phaseMs)

/** Blinking status dot (mo-blink). */
fun Modifier.blinking(periodMs: Int = 1600): Modifier = this then LoopElement(LoopKind.Blink, periodMs, 0f, 0)

/**
 * Lets a screen that stays composed while covered (the main tabs under a pushed screen) stop its
 * looping animations, so it requests no frames and costs nothing until it is shown again.
 */
@Stable
class MotionGate(private val isRunning: () -> Boolean = { true }) {
    val running: Boolean get() = isRunning()

    /** Runs [block] while the gate is open; it is cancelled when the gate closes and rerun on reopening. */
    suspend fun whileRunning(block: suspend () -> Unit) {
        snapshotFlow { running }.collectLatest { if (it) block() }
    }
}

val LocalMotionGate = staticCompositionLocalOf { MotionGate() }

private enum class LoopKind { Float, Spin, Breathe, Drift, Blink }

private data class LoopElement(val kind: LoopKind, val periodMs: Int, val amount: Float, val phaseMs: Int) :
    ModifierNodeElement<LoopNode>() {
    override fun create() = LoopNode(kind, periodMs, amount, phaseMs)
    override fun update(node: LoopNode) {}
}

private class LoopNode(val kind: LoopKind, val periodMs: Int, val amount: Float, val phaseMs: Int) :
    Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    private val phase = Animatable(0f)

    override fun onAttach() {
        val gate = currentValueOf(LocalMotionGate)
        coroutineScope.launch {
            if (phaseMs > 0 && kind != LoopKind.Spin) delay(phaseMs.toLong())
            gate.whileRunning {
                while (true) {
                    // Resumes mid-cycle after a pause.
                    val left = ((1f - phase.value) * periodMs).toInt().coerceAtLeast(1)
                    phase.animateTo(1f, tween(left, easing = LinearEasing))
                    phase.snapTo(0f)
                }
            }
        }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val p = measurable.measure(constraints)
        return layout(p.width, p.height) {
            p.placeWithLayer(0, 0) {
                compositingStrategy = com.medget.FadeCompositing
                val t = phase.value
                // A smooth 0 → 1 → 0 wave with ease-in-out on both halves.
                val wave = if (t < 0.5f) Ease.InOut.transform(t * 2f) else Ease.InOut.transform((1f - t) * 2f)
                when (kind) {
                    LoopKind.Float -> translationY = -wave * amount * density
                    LoopKind.Spin -> rotationZ = t * 360f
                    LoopKind.Breathe -> { val s = 1f + 0.06f * wave; scaleX = s; scaleY = s }
                    LoopKind.Drift -> { translationX = wave * 10f * density; translationY = -wave * 14f * density }
                    LoopKind.Blink -> alpha = 1f - 0.65f * wave
                }
            }
        }
    }
}

/**
 * The glossy light sweep (gl-sweep): a skewed highlight crosses the surface during the first half of
 * each [periodMs] cycle, then rests. No frames are produced while it rests.
 */
fun Modifier.sweep(
    bandWidth: Dp = 60.dp,
    alpha: Float = 0.3f,
    periodMs: Int = 5000,
    delayMs: Int = 2400,
    tint: Color = Color.White,
): Modifier = this then SweepElement(bandWidth.value, alpha, periodMs, delayMs, tint)

private data class SweepElement(val band: Float, val alpha: Float, val periodMs: Int, val delayMs: Int, val tint: Color) :
    ModifierNodeElement<SweepNode>() {
    override fun create() = SweepNode(band, alpha, periodMs, delayMs, tint)
    override fun update(node: SweepNode) {}
}

private class SweepNode(val band: Float, val peak: Float, val periodMs: Int, val delayMs: Int, val tint: Color) :
    Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {

    private var t = -1f
    private val path = Path()

    override fun onAttach() {
        val gate = currentValueOf(LocalMotionGate)
        coroutineScope.launch {
            delay(delayMs.toLong())
            gate.whileRunning {
                val anim = Animatable(0f)
                while (true) {
                    anim.snapTo(0f)
                    anim.animateTo(1f, tween(periodMs / 2, easing = Ease.InOut)) {
                        t = value
                        invalidateDraw()
                    }
                    t = -1f
                    invalidateDraw()
                    delay((periodMs / 2).toLong())
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (t < 0f) return
        val w = band * density
        val x = (-1.6f + 6.8f * t) * w
        val skew = size.height * 0.325f // tan(18°)
        path.reset()
        path.moveTo(x + skew, -20f)
        path.lineTo(x + w + skew, -20f)
        path.lineTo(x + w - skew, size.height + 20f)
        path.lineTo(x - skew, size.height + 20f)
        path.close()
        drawPath(
            path,
            Brush.horizontalGradient(
                0f to tint.copy(alpha = 0f), 0.5f to tint.copy(alpha = peak), 1f to tint.copy(alpha = 0f),
                startX = x - skew, endX = x + w + skew,
            ),
        )
    }
}

/** Offset helper for drawing. */
internal fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t

internal val ZeroOffset = Offset.Zero
