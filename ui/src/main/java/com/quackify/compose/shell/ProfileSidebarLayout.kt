package com.quackify.compose.shell

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.quackify.compose.R
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.rememberAnimationsEnabled
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Open fraction of the profile sidebar: 0 = closed, 1 = open. A plain float, so an edge drag
 * can set it on every pointer event and the page, scrim and sheet follow the finger exactly.
 */
@Stable
internal class ProfileSidebarState(private val scope: CoroutineScope) {
    var progress by mutableFloatStateOf(0f)
        private set

    /** Set from composition: false under reduced motion, then open/close snap. */
    var animationsEnabled: Boolean = true

    private var job: Job? = null

    val isClosed: Boolean get() = progress <= 0f
    val isOpen: Boolean get() = progress >= 1f
    val isVisible: Boolean get() = progress > 0f

    fun open() = animateTo(1f)

    fun close() = animateTo(0f)

    /** Stops any running animation; call when a drag takes over. */
    fun beginDrag() {
        job?.cancel()
    }

    fun dragTo(fraction: Float) {
        progress = fraction.coerceIn(0f, 1f)
    }

    fun settle(velocityPxPerSec: Float, widthPx: Float) {
        animateTo(profileSidebarSettleTarget(progress, velocityPxPerSec), velocityPxPerSec / widthPx)
    }

    private fun animateTo(target: Float, initialVelocity: Float = 0f) {
        job?.cancel()
        if (!animationsEnabled) {
            progress = target
            return
        }
        job = scope.launch {
            animate(
                initialValue = progress,
                targetValue = target,
                initialVelocity = initialVelocity,
                animationSpec = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow),
            ) { value, _ -> progress = value }
        }
    }
}

@Composable
internal fun rememberProfileSidebarState(): ProfileSidebarState {
    val scope = rememberCoroutineScope()
    val state = remember(scope) { ProfileSidebarState(scope) }
    state.animationsEnabled = rememberAnimationsEnabled()
    return state
}

@Composable
internal fun ProfileSidebarLayout(
    state: ProfileSidebarState,
    allowEdgeSwipe: Boolean,
    onOpen: () -> Unit,
    sidebar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val visible = state.isVisible
    val direction = LocalLayoutDirection.current
    val sign = if (direction == LayoutDirection.Rtl) -1f else 1f
    val systemGestures = WindowInsets.systemGestures
    val scope = rememberCoroutineScope()
    val openLatest by rememberUpdatedState(onOpen)

    BackHandler(enabled = visible) { state.close() }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val sidebarWidth = minOf(320.dp, maxWidth * 0.85f)
        val sidebarPx = with(LocalDensity.current) { sidebarWidth.toPx() }

        // Closed: only a drag that starts in the edge strip opens it, and then it follows the finger.
        val edgeSwipe = if (allowEdgeSwipe) {
            Modifier.pointerInput(direction, systemGestures, sidebarPx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (down.type != PointerType.Touch || state.isVisible) return@awaitEachGesture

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
                        val inward = delta.x * sign
                        when (edgeSwipeOutcome(inward, delta.y, viewConfiguration.touchSlop)) {
                            EdgeSwipe.Pending -> Unit
                            EdgeSwipe.Cancel -> break
                            EdgeSwipe.Open -> {
                                change.consume()
                                state.beginDrag()
                                state.dragTo(inward / sidebarPx)
                                val tracker = VelocityTracker()
                                tracker.addPosition(change.uptimeMillis, change.position)
                                var lastX = change.position.x
                                while (true) {
                                    val c = awaitPointerEvent().changes.firstOrNull { it.id == change.id } ?: break
                                    tracker.addPosition(c.uptimeMillis, c.position)
                                    if (!c.pressed) break
                                    c.consume()
                                    state.dragTo(state.progress + (c.position.x - lastX) * sign / sidebarPx)
                                    lastX = c.position.x
                                }
                                val vx = tracker.calculateVelocity().x * sign
                                state.settle(vx, sidebarPx)
                                break
                            }
                        }
                    }
                }
            }
        } else {
            Modifier
        }

        // Open (or part open): a horizontal drag anywhere closes it, following the finger too.
        val closeDrag = if (visible) {
            Modifier.draggable(
                state = rememberDraggableState { delta -> state.dragTo(state.progress + delta * sign / sidebarPx) },
                orientation = Orientation.Horizontal,
                onDragStarted = { state.beginDrag() },
                onDragStopped = { velocity -> state.settle(velocity * sign, sidebarPx) },
            )
        } else {
            Modifier
        }

        Box(Modifier.fillMaxSize().then(edgeSwipe).then(closeDrag)) {
            // The official app pushes the page along with the drawer edge instead of
            // sliding the drawer over a fixed page; the scrim still dims the page.
            Box(
                Modifier.fillMaxSize().graphicsLayer { translationX = sidebarPx * state.progress * sign }.then(
                    if (visible) Modifier.clearAndSetSemantics { hideFromAccessibility() } else Modifier
                )
            ) {
                content()
            }

            if (visible) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { translationX = sidebarPx * state.progress * sign }
                        .background(Color.Black.copy(alpha = SCRIM_ALPHA * state.progress))
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            onClickLabel = stringResource(R.string.close),
                            role = Role.Button,
                        ) { state.close() }
                )
                Surface(
                    color = EncoreColors.Card,
                    contentColor = EncoreColors.TextPrimary,
                    shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(sidebarWidth)
                        .graphicsLayer { translationX = -(1f - state.progress) * sidebarPx * sign },
                ) {
                    Box(Modifier.fillMaxSize().windowInsetsPadding(DrawerDefaults.windowInsets)) {
                        sidebar()
                    }
                }
            }
        }
    }
}

private const val SCRIM_ALPHA = 0.32f
private const val FLING_VELOCITY_PX_PER_SEC = 800f

/** A fast fling decides the direction; a slow release snaps to the nearer end. */
internal fun profileSidebarSettleTarget(progress: Float, velocityPxPerSec: Float): Float = when {
    velocityPxPerSec > FLING_VELOCITY_PX_PER_SEC -> 1f
    velocityPxPerSec < -FLING_VELOCITY_PX_PER_SEC -> 0f
    progress >= 0.5f -> 1f
    else -> 0f
}

internal enum class EdgeSwipe { Pending, Open, Cancel }

/** Opens only for a mostly horizontal inward drag; a vertical or outward drag belongs to the content. */
internal fun edgeSwipeOutcome(inward: Float, vertical: Float, slop: Float): EdgeSwipe = when {
    abs(vertical) > slop || inward < -slop -> EdgeSwipe.Cancel
    inward > slop && inward > abs(vertical) -> EdgeSwipe.Open
    else -> EdgeSwipe.Pending
}
