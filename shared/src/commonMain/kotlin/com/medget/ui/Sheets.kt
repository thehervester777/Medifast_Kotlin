@file:OptIn(ExperimentalComposeUiApi::class)

package com.medget.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.medget.data.Locations
import com.medget.design.CircleButton
import com.medget.design.Ease
import com.medget.design.Elevation
import com.medget.design.Hairline
import com.medget.design.Icon
import com.medget.design.Icons
import com.medget.design.LocalScreen
import com.medget.design.Palette
import com.medget.design.Txt
import com.medget.design.display
import com.medget.design.navBarBottom
import com.medget.design.shadows
import com.medget.design.tap
import com.medget.design.ui
import com.medget.resources.Res
import com.medget.resources.bangladesh
import com.medget.resources.district_of
import com.medget.resources.division_of
import com.medget.resources.select_area
import com.medget.resources.select_district
import com.medget.resources.select_division
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** System back / swipe-back handler shared by drawers, sheets and multi-step flows. */
@Suppress("DEPRECATION")
@Composable
fun BackPress(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

/**
 * A bottom sheet over a dimmed backdrop: it slides up, can be dragged down to close, and closes
 * on back or a tap outside. Place inside a full-screen Box.
 */
@Composable
fun BoxScope.Sheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    BackPress(visible, onDismiss)
    AnimatedVisibility(visible, Modifier.matchParentSize(), enter = fadeIn(tween(300)), exit = fadeOut(tween(260))) {
        Box(
            Modifier.fillMaxSize().background(Color(0x660A1033))
                .clickable(remember { MutableInteractionSource() }, null, onClick = onDismiss),
        )
    }
    AnimatedVisibility(
        visible,
        modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(450, easing = Ease.Emphasized)) { it },
        exit = slideOutVertically(tween(320, easing = Ease.Emphasized)) { it },
    ) {
        val drag = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()
        val dragState = rememberDraggableState { delta -> scope.launch { drag.snapTo((drag.value + delta).coerceAtLeast(0f)) } }
        val shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = LocalScreen.current.height * 0.88f)
                .graphicsLayer { translationY = drag.value }
                .shadows(shape, listOf(Elevation((-18).dp, 40.dp, (-24).dp, Color(0x8C06156A))))
                .background(Palette.Canvas, shape)
                .border(1.dp, Color.White, shape)
                .clickable(remember { MutableInteractionSource() }, null) {}
                .padding(top = 10.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().draggable(
                    dragState, Orientation.Vertical,
                    onDragStopped = { velocity ->
                        if (drag.value > 120f || velocity > 1800f) {
                            onDismiss()
                            drag.snapTo(0f)
                        } else {
                            drag.animateTo(0f, spring(dampingRatio = 0.8f))
                        }
                    },
                ),
            ) {
                Box(
                    Modifier.align(Alignment.CenterHorizontally).size(40.dp, 5.dp)
                        .background(Color(0x290A1033), RoundedCornerShape(3.dp)),
                )
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 14.dp, top = 18.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Txt(title, display(22f, lineHeight = 28f, tracking = -0.02f))
                        if (subtitle != null) Txt(subtitle, ui(13f, 600, Palette.Slate, 18f))
                    }
                    trailing()
                    CircleButton(Icons.CloseSmall, onDismiss, stroke = 2.2f, iconSize = 20.dp)
                }
            }
            Hairline()
            content()
        }
    }
}

enum class LocField { Division, District, Area }

/** Holds a delivery location being edited, with the cascading reset rules of the picker. */
class LocationDraft(division: String, district: String, area: String) {
    var division by mutableStateOf(division)
    var district by mutableStateOf(district)
    var area by mutableStateOf(area)
    var picking by mutableStateOf<LocField?>(null)

    fun pick(field: LocField, value: String) {
        when (field) {
            LocField.Division -> if (value != division) { division = value; district = ""; area = "" }
            LocField.District -> if (value != district) { district = value; area = "" }
            LocField.Area -> area = value
        }
        picking = null
    }

    val complete: Boolean get() = division.isNotEmpty() && district.isNotEmpty() && area.isNotEmpty()
}

/** Bottom sheet listing divisions, districts or areas. Place inside a full-screen Box. */
@Composable
fun BoxScope.LocationSheet(draft: LocationDraft) {
    val field = draft.picking
    var shown by remember { mutableStateOf(LocField.Division) }
    if (field != null) shown = field
    val visible = field != null
    BackPress(visible) { draft.picking = null }

    AnimatedVisibility(visible, Modifier.matchParentSize(), enter = fadeIn(tween(300)), exit = fadeOut(tween(260))) {
        Box(
            Modifier.fillMaxSize().background(Color(0x610A1033))
                .clickable(remember { MutableInteractionSource() }, null) { draft.picking = null },
        )
    }
    AnimatedVisibility(
        visible,
        Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(450, easing = Ease.Emphasized)) { it },
        exit = slideOutVertically(tween(320, easing = Ease.Emphasized)) { it },
    ) {
        val options = when (shown) {
            LocField.Division -> Locations.divisions
            LocField.District -> Locations.districtsOf(draft.division)
            LocField.Area -> Locations.areasOf(draft.district)
        }
        val current = when (shown) {
            LocField.Division -> draft.division
            LocField.District -> draft.district
            LocField.Area -> draft.area
        }
        val (title, subtitle) = when (shown) {
            LocField.Division -> stringResource(Res.string.select_division) to stringResource(Res.string.bangladesh)
            LocField.District -> stringResource(Res.string.select_district) to stringResource(Res.string.division_of, draft.division)
            LocField.Area -> stringResource(Res.string.select_area) to stringResource(Res.string.district_of, draft.district)
        }
        val drag = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()
        val dragState = rememberDraggableState { delta -> scope.launch { drag.snapTo((drag.value + delta).coerceAtLeast(0f)) } }
        val shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 612.dp)
                .graphicsLayer { translationY = drag.value }
                .shadows(shape, listOf(Elevation((-24).dp, 48.dp, (-24).dp, Color(0x8006156A))))
                .background(Color.White.copy(alpha = 0.97f), shape)
                .border(1.dp, Color.White, shape)
                .clickable(remember { MutableInteractionSource() }, null) {}
                .padding(start = 14.dp, end = 14.dp, top = 10.dp),
        ) {
            Column(
                Modifier.fillMaxWidth().draggable(
                    dragState, Orientation.Vertical,
                    onDragStopped = { velocity ->
                        if (drag.value > 120f || velocity > 1800f) {
                            draft.picking = null
                            drag.snapTo(0f)
                        } else {
                            drag.animateTo(0f, spring(dampingRatio = 0.8f))
                        }
                    },
                ),
            ) {
                Box(
                    Modifier.align(Alignment.CenterHorizontally).size(40.dp, 5.dp)
                        .background(Color(0x290A1033), RoundedCornerShape(3.dp)),
                )
                Row(
                    Modifier.fillMaxWidth().padding(start = 6.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Txt(title, display(19f, lineHeight = 26f))
                        Txt(subtitle, ui(13f, 600, Palette.Slate, 18f))
                    }
                    CircleButton(Icons.CloseSmall, { draft.picking = null }, stroke = 2.2f, iconSize = 20.dp)
                }
            }
            Hairline(Modifier.padding(bottom = 8.dp))
            val selected = options.indexOf(current).coerceAtLeast(0)
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selected - 3).coerceAtLeast(0))
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 26.dp + navBarBottom()),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                itemsIndexed(options, key = { _, o -> o }) { _, option ->
                    val sel = option == current
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .tap(pressedScale = 0.98f) { draft.pick(shown, option) }
                            .background(if (sel) Palette.BlueTint else Color.Transparent, RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Txt(
                            option,
                            ui(16f, if (sel) 800 else 600, if (sel) Palette.BlueDeep else Palette.Ink, 22f),
                            Modifier.weight(1f),
                        )
                        if (sel) Icon(Icons.Check, 20.dp, Palette.Blue, 2.6f)
                    }
                }
            }
        }
    }
}
