package com.medget.design

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.medget.Connectivity
import com.medget.data.api.ApiException
import com.medget.resources.Res
import com.medget.resources.error_generic_body
import com.medget.resources.error_generic_title
import com.medget.resources.error_offline_body
import com.medget.resources.error_offline_title
import com.medget.resources.error_server
import com.medget.resources.offline_banner
import com.medget.resources.try_again
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp

// =============================================================================================
// Skeletons
// =============================================================================================

private val SkeletonBase = Color(0xFFE4E8F2)

/** A light band that sweeps across placeholder shapes while content loads. */
fun Modifier.shimmer(): Modifier = this then ShimmerElement

private data object ShimmerElement : ModifierNodeElement<ShimmerNode>() {
    override fun create() = ShimmerNode()
    override fun update(node: ShimmerNode) {}
}

private class ShimmerNode : Modifier.Node(), DrawModifierNode, CompositionLocalConsumerModifierNode {
    private var t = 0f

    override fun onAttach() {
        val gate = currentValueOf(LocalMotionGate)
        coroutineScope.launch {
            gate.whileRunning {
                val anim = Animatable(0f)
                while (true) {
                    anim.snapTo(0f)
                    anim.animateTo(1f, tween(1300, easing = LinearEasing)) {
                        t = value
                        invalidateDraw()
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val w = size.width
        val x = -w + 2.4f * w * t
        drawRect(
            Brush.linearGradient(
                0f to Color.White.copy(alpha = 0f), 0.5f to Color.White.copy(alpha = 0.55f), 1f to Color.White.copy(alpha = 0f),
                start = Offset(x, 0f), end = Offset(x + w * 0.6f, size.height * 0.3f),
            ),
        )
    }
}

@Composable
fun Bone(width: Dp?, height: Dp, modifier: Modifier = Modifier, radius: Dp = 8.dp) {
    Box(
        modifier.then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(SkeletonBase)
            .shimmer(),
    )
}

/** Placeholder with the shape of a product card. */
@Composable
fun ProductCardSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.card(RoundedCornerShape(16.dp)).padding(8.dp)) {
        Bone(null, 132.dp, radius = 14.dp)
        Column(Modifier.padding(start = 6.dp, end = 6.dp, top = 12.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Bone(80.dp, 10.dp)
            Bone(null, 14.dp)
            Bone(70.dp, 16.dp)
        }
    }
}

/** Placeholder with the shape of a list row (orders, notifications, search results). */
@Composable
fun RowSkeleton(modifier: Modifier = Modifier, height: Dp = 104.dp) {
    Row(
        modifier.fillMaxWidth().card(RoundedCornerShape(16.dp)).padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Bone(height - 20.dp, height - 20.dp, radius = 12.dp)
        Column(Modifier.weight(1f).padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Bone(90.dp, 10.dp)
            Bone(null, 14.dp)
            Bone(120.dp, 14.dp)
        }
    }
}

// =============================================================================================
// Errors, empty states, offline
// =============================================================================================

@Composable
fun errorMessage(error: Throwable): String = when (error) {
    is ApiException.Offline -> stringResource(Res.string.error_offline_body)
    is ApiException.Rejected -> error.message ?: stringResource(Res.string.error_generic_body)
    is ApiException.Server -> stringResource(Res.string.error_server)
    else -> stringResource(Res.string.error_generic_body)
}

/** Full-width message for a list that failed to load, with a retry button. */
@Composable
fun ErrorState(error: Throwable, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val offline = error is ApiException.Offline
    MessageState(
        icon = if (offline) Icons.WifiOff else Icons.Info,
        title = stringResource(if (offline) Res.string.error_offline_title else Res.string.error_generic_title),
        body = errorMessage(error),
        action = stringResource(Res.string.try_again),
        onAction = onRetry,
        modifier = modifier,
        tint = if (offline) Palette.Slate else Palette.RedDeep,
    )
}

@Composable
fun MessageState(
    icon: IconSpec,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    tint: Color = Palette.Blue,
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp).enter(Enter.Zoom, durationMs = 500, always = true),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(84.dp).glass(CircleShape), contentAlignment = Alignment.Center) {
            Box(Modifier.size(56.dp).background(tint.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, 28.dp, tint, 2f)
            }
        }
        Txt(title, display(19f, lineHeight = 26f), Modifier.padding(top = 14.dp), align = TextAlign.Center)
        Txt(body, ui(14f, 500, Palette.Slate, 21f), Modifier.padding(top = 6.dp).widthIn(max = 300.dp), align = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(16.dp))
            SoftButton(action, onAction, tone = ButtonTone.Tint, height = 44.dp, fontSize = 14f, horizontalPadding = 20.dp)
        }
    }
}

/** Slim banner that drops in under the status bar while the device is offline. */
@Composable
fun OfflineBanner(modifier: Modifier = Modifier) {
    val online by Connectivity.online.collectAsState()
    AnimatedVisibility(
        !online,
        modifier,
        enter = slideInVertically(tween(380, easing = Ease.Emphasized)) { -it } + fadeIn(),
        exit = slideOutVertically(tween(300, easing = Ease.Emphasized)) { -it } + fadeOut(),
    ) {
        Row(
            Modifier.padding(top = statusBarTop() + 6.dp).height(36.dp)
                .shadows(RoundedCornerShape(14.dp), Shadows.Toast)
                .background(Palette.Ink, RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.WifiOff, 16.dp, Color.White, 2f)
            Txt(stringResource(Res.string.offline_banner), ui(12.5f, 700, Color.White), maxLines = 1)
        }
    }
}
