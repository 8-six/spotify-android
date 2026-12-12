package com.quackify.compose.shell

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.quackify.compose.theme.EncoreColors
import kotlin.math.abs

@Composable
internal fun ProfileSidebarLayout(
    state: DrawerState,
    allowEdgeSwipe: Boolean,
    onOpen: () -> Unit,
    sidebar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val visible = state.isOpen || state.targetValue == DrawerValue.Open
    val direction = LocalLayoutDirection.current
    val systemGestures = WindowInsets.systemGestures
    val openLatest by rememberUpdatedState(onOpen)
    val edgeSwipe = if (allowEdgeSwipe && !visible) {
        Modifier.pointerInput(direction, systemGestures) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (down.type != PointerType.Touch) return@awaitEachGesture

                val rtl = direction == LayoutDirection.Rtl
                val systemInset = if (rtl) {
                    systemGestures.getRight(this, direction)
                } else {
                    systemGestures.getLeft(this, direction)
                }
                val start = systemInset.toFloat()
                val fromStart = if (rtl) size.width - down.position.x else down.position.x
                if (fromStart !in start..(start + 32.dp.toPx())) return@awaitEachGesture

                // Read after children so a seek bar, carousel or track swipe can take the drag first.
                while (true) {
                    val change = awaitPointerEvent().changes.singleOrNull() ?: break
                    if (!change.pressed || change.isConsumed) break
                    val delta = change.position - down.position
                    val inward = if (rtl) -delta.x else delta.x
                    when (edgeSwipeOutcome(inward, delta.y, viewConfiguration.touchSlop)) {
                        EdgeSwipe.Pending -> Unit
                        EdgeSwipe.Cancel -> break
                        EdgeSwipe.Open -> {
                            change.consume()
                            openLatest()
                            break
                        }
                    }
                }
            }
        }
    } else {
        Modifier
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val sidebarWidth = minOf(320.dp, maxWidth * 0.85f)
        ModalNavigationDrawer(
            drawerState = state,
            gesturesEnabled = visible,
            modifier = edgeSwipe,
            drawerContent = {
                ModalDrawerSheet(
                    drawerState = state,
                    modifier = Modifier.width(sidebarWidth),
                    drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                    drawerContainerColor = EncoreColors.Card,
                    drawerContentColor = EncoreColors.TextPrimary,
                    drawerTonalElevation = 0.dp,
                ) {
                    if (visible) sidebar()
                }
            },
        ) {
            // The official app pushes the page along with the drawer edge instead of
            // sliding the drawer over a fixed page; the scrim still dims the page.
            val sidebarPx = with(LocalDensity.current) { sidebarWidth.toPx() }
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    val offset = state.currentOffset
                    if (!offset.isNaN()) {
                        translationX = (sidebarPx + offset).coerceIn(0f, sidebarPx) *
                            if (direction == LayoutDirection.Rtl) -1f else 1f
                    }
                }.then(
                    if (visible) Modifier.clearAndSetSemantics { hideFromAccessibility() } else Modifier
                )
            ) {
                content()
            }
        }
    }
}

internal enum class EdgeSwipe { Pending, Open, Cancel }

/** Opens only for a mostly horizontal inward drag; a vertical or outward drag belongs to the content. */
internal fun edgeSwipeOutcome(inward: Float, vertical: Float, slop: Float): EdgeSwipe = when {
    abs(vertical) > slop || inward < -slop -> EdgeSwipe.Cancel
    inward > slop && inward > abs(vertical) -> EdgeSwipe.Open
    else -> EdgeSwipe.Pending
}
