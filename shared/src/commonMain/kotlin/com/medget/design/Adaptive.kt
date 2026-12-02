package com.medget.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Narrowest layout the screens are designed for: the layout is never narrower than this, whatever the phone. */
private val DesignWidth = 360.dp

/** Never shrink further than this (a 295dp-wide window still reads as a 360dp one). */
private const val MinScale = 0.82f

/**
 * Sizes are the UI spec's (ui.md), 1:1 in dp on every phone 360dp wide or more: the layout simply gets
 * wider, as it does on the design's 390 frame. Only narrower windows are scaled down.
 */
private const val MaxScale = 1.0f

/**
 * Upper bound for the system font size (ui.md 1.1): text follows the system up to 1.15x. Beyond this,
 * fixed-size elements (buttons, chips, the tab bar) would clip.
 */
private const val MaxFontScale = 1.15f

/** The window the app draws into, in the app's (possibly scaled) dp. */
@Immutable
class ScreenSize(val width: Dp, val height: Dp, val usableHeight: Dp) {
    /**
     * Short phones (iPhone SE, 16:9 Androids): hero art and illustrations shrink so a screen's main
     * action stays visible without scrolling.
     */
    val short: Boolean get() = usableHeight < 680.dp
}

val LocalScreen = staticCompositionLocalOf { ScreenSize(390.dp, 844.dp, 763.dp) }

/**
 * Fits the app to the phone: narrow screens are scaled down and larger ones up (to [MaxScale]) uniformly so
 * every layout keeps its proportions, the system font size is capped at [MaxFontScale], and [LocalScreen] tells screens
 * how much room they have.
 */
@Composable
fun AdaptiveScreen(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(modifier) {
        val outer = LocalDensity.current
        val s = (maxWidth / DesignWidth).coerceIn(MinScale, MaxScale)
        val fontScale = outer.fontScale.coerceIn(0.85f, MaxFontScale)
        val density = remember(outer.density, s, fontScale) { Density(outer.density * s, fontScale) }
        CompositionLocalProvider(LocalDensity provides density) {
            val width = maxWidth / s
            val height = maxHeight / s
            val usable = height - statusBarTop() - navBarBottom()
            val screen = remember(width, height, usable) { ScreenSize(width, height, usable) }
            CompositionLocalProvider(LocalScreen provides screen) {
                Box(Modifier.fillMaxSize(), content = content)
            }
        }
    }
}

/** For brand marks and artwork text that must keep their size whatever the system font size. */
@Composable
fun NoFontScale(content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides remember(d.density) { Density(d.density, 1f) }, content = content)
}

/** [normal] on regular phones, [short] on short ones. */
@Composable
fun byHeight(normal: Dp, short: Dp): Dp = if (LocalScreen.current.short) short else normal

/**
 * A scrolling column whose content is at least as tall as the viewport, so a bottom block (pushed
 * down with `Spacer(Modifier.weight(1f))`) sits at the bottom when there is room and scrolls with
 * the content when there isn't.
 */
@Composable
fun FillOrScrollColumn(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier) {
        val viewport = maxHeight
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(
                Modifier.fillMaxWidth().heightIn(min = viewport).padding(contentPadding),
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlignment,
                content = content,
            )
        }
    }
}
