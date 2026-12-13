package com.quackify.compose.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.MarqueeSpacing
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quackify.backend.model.DeviceKind
import com.quackify.compose.R
import com.quackify.compose.components.EncoreExplicitTag
import com.quackify.compose.components.EncoreHeartButton
import com.quackify.compose.components.EncoreIconButton
import com.quackify.compose.components.rememberSmoothColor
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.EncoreControlSizes
import com.quackify.compose.theme.EncoreCornerRadii
import com.quackify.compose.theme.EncoreSpacers
import com.quackify.compose.theme.EncoreAppTheme
import com.quackify.compose.theme.EncoreTheme
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.abs
import androidx.compose.ui.res.stringResource
import com.quackify.compose.sheets.DeviceIcons

private const val MINI_PLAYER_TINT_DURATION = 650

private const val MINI_PLAYER_TINT_VALUE = 0.42f
private const val MINI_PLAYER_MAX_SATURATION = 0.4f

/** Flat, desaturated, darkened cover colour: the official bar is a solid fill at about HSV V = 0.42. */
private fun miniPlayerTint(cover: Color): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(cover.toArgb(), hsv)
    hsv[1] = minOf(hsv[1], MINI_PLAYER_MAX_SATURATION)
    hsv[2] = MINI_PLAYER_TINT_VALUE
    return Color(android.graphics.Color.HSVToColor(hsv))
}

/**
 * Supports swiping the track title/artist (CarouselView) to skip tracks with real-time translation and spring physics.
 */
private fun resolveDeviceIcon(kind: DeviceKind?): Int = DeviceIcons.of(kind)

@Composable
fun EncoreMiniPlayer(
    title: String,
    artist: String,
    isPlaying: Boolean,
    isBuffering: Boolean = false,
    progress: Float, // 0.0f to 1.0f
    isLiked: Boolean,
    onPlayPauseClick: () -> Unit,
    onLikeClick: () -> Unit,
    onDeviceClick: () -> Unit,
    onBarClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipNextClick: () -> Unit = {},
    onSkipPreviousClick: () -> Unit = {},
    onSeekFraction: ((Float) -> Unit)? = null,
    connectedDeviceName: String? = null,
    connectedDeviceKind: DeviceKind? = null,
    coverColor: Color = Color(0xFF5A3E85),
    coverUrl: String? = null,
    hasTrack: Boolean = true,
    isExplicit: Boolean = false,
    /** The playing track came in through a smart-shuffle recommendation. */
    isSmartShuffle: Boolean = false
) {
    val coroutineScope = rememberCoroutineScope()
    val nextLabel = stringResource(R.string.next)
    val previousLabel = stringResource(R.string.previous)
    val titleOffsetX = remember { Animatable(0f) }
    // The bar lifts with an upward drag and opens the player once the drag passes the threshold.
    val liftY = remember { Animatable(0f) }
    val openPlayer by rememberUpdatedState(onBarClick)
    var containerWidthPx by remember { mutableFloatStateOf(600f) }

    // The skips the swipe lands on, always the ones the latest composition
    // handed in: the drag detector holds its block for the life of the
    // player, and a callback it captured an eternity ago skips whatever
    // that eternity was pointing at.
    val skipNext by rememberUpdatedState(onSkipNextClick)
    val skipPrevious by rememberUpdatedState(onSkipPreviousClick)

    val dynamicTint by rememberSmoothColor(
        target = miniPlayerTint(coverColor),
        durationMillis = MINI_PLAYER_TINT_DURATION
    )

    // The same mesh gradient shimmer the tablet fullscreen backdrop runs,
    // scaled to a bar: pools drift over the tint and a light pass crosses
    // it, so the mini player carries the artwork's colour in motion. The
    // Personalization toggle simply starves it of its clock.
    val meshPalette = rememberDeepFeelPalette(coverColor)
    val meshClock = if (AmbientOptions.miniMeshShimmer) rememberMiniMeshClock(running = isPlaying && hasTrack) else null

    LaunchedEffect(title) {
        if (!titleOffsetX.isRunning && titleOffsetX.value != 0f) {
            titleOffsetX.snapTo(0f)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EncoreControlSizes.FloatingPlayerMargin)
            .graphicsLayer { translationY = liftY.value }
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(EncoreCornerRadii.Larger2))
            .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
            .background(EncoreColors.Background)
            .background(dynamicTint)
            .miniMeshShimmer(
                palette = meshPalette,
                dominantColor = coverColor,
                clock = meshClock,
            )
            .clickable(
                onClickLabel = stringResource(R.string.open_player),
                role = androidx.compose.ui.semantics.Role.Button,
                onClick = onBarClick
            )
            .semantics {
                // The swipe gestures have no touch-free equivalent otherwise.
                customActions = listOf(
                    CustomAccessibilityAction(nextLabel) { skipNext(); true },
                    CustomAccessibilityAction(previousLabel) { skipPrevious(); true },
                )
            }
            .pointerInput(Unit) {
                val openAt = -48.dp.toPx()
                val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
                val flingPxPerSec = -800.dp.toPx()
                // Finger position in the parent's frame: the bar's own frame moves with liftY.
                var lastRawY = 0f
                detectVerticalDragGestures(
                    onDragStart = { start -> tracker.resetTracking(); lastRawY = start.y + liftY.value },
                    onDragEnd = {
                        val open = liftY.value < openAt / 2f || tracker.calculateVelocity().y < flingPxPerSec
                        // Open first so the bar settling back overlaps the player entering.
                        if (open) openPlayer()
                        coroutineScope.launch { liftY.animateTo(0f, tween(200, easing = FastOutSlowInEasing)) }
                    },
                    onDragCancel = { coroutineScope.launch { liftY.animateTo(0f, tween(200)) } },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        val rawY = change.position.y + liftY.value
                        val fingerDelta = rawY - lastRawY
                        lastRawY = rawY
                        tracker.addPosition(change.uptimeMillis, androidx.compose.ui.geometry.Offset(change.position.x, rawY))
                        coroutineScope.launch {
                            // Upward only, with resistance so the bar feels attached but not loose.
                            liftY.snapTo((liftY.value + fingerDelta * 0.6f).coerceIn(openAt, 0f))
                        }
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = EncoreControlSizes.FloatingPlayerHeight)
        ) {
            // Grows with the font scale instead of clipping the second text line.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = EncoreControlSizes.FloatingPlayerHeight - 8.dp)
                    .padding(start = 8.dp, end = 4.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    coroutineScope.launch {
                                        val offset = titleOffsetX.value
                                        val threshold = (containerWidthPx * 0.25f).coerceAtLeast(40f)
                                        val exitDistance = containerWidthPx.coerceAtLeast(200f)
                                        if (offset < -threshold) {
                                            titleOffsetX.animateTo(-exitDistance, tween(160, easing = FastOutSlowInEasing))
                                            skipNext()
                                            titleOffsetX.snapTo(exitDistance)
                                            titleOffsetX.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
                                        } else if (offset > threshold) {
                                            titleOffsetX.animateTo(exitDistance, tween(160, easing = FastOutSlowInEasing))
                                            skipPrevious()
                                            titleOffsetX.snapTo(-exitDistance)
                                            titleOffsetX.animateTo(0f, tween(200, easing = FastOutSlowInEasing))
                                        } else {
                                            titleOffsetX.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
                                        }
                                    }
                                },
                                onHorizontalDrag = { _, dragAmount ->
                                    coroutineScope.launch {
                                        titleOffsetX.snapTo(titleOffsetX.value + dragAmount)
                                    }
                                }
                            )
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    com.quackify.compose.components.EncoreArtworkImage(
                        imageUrl = coverUrl,
                        contentDescription = null,
                        shape = RoundedCornerShape(EncoreCornerRadii.Base),
                        fallbackColor = coverColor,
                        modifier = Modifier.size(EncoreControlSizes.FloatingPlayerCoverSize)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clipToBounds()
                            .onSizeChanged { size ->
                                if (size.width > 0) {
                                    containerWidthPx = size.width.toFloat()
                                }
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    translationX = titleOffsetX.value
                                    val alphaFraction = (titleOffsetX.value.absoluteValue / containerWidthPx.coerceAtLeast(1f))
                                    alpha = (1f - alphaFraction).coerceIn(0.15f, 1f)
                                }
                        ) {
                            val deviceRow = !connectedDeviceName.isNullOrBlank()
                            val badgesOnTitle = deviceRow || artist.isBlank()
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (badgesOnTitle && isExplicit) {
                                    EncoreExplicitTag(modifier = Modifier.padding(end = 4.dp))
                                }
                                if (badgesOnTitle && isSmartShuffle) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.encore_icon_enhance_badge_16),
                                        contentDescription = stringResource(R.string.smart_shuffle_on),
                                        tint = EncoreColors.Green,
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .size(14.dp)
                                    )
                                }
                                Text(
                                    text = buildAnnotatedString {
                                        append(title)
                                        if (deviceRow && artist.isNotBlank()) {
                                            append(" \u2022 ")
                                            withStyle(SpanStyle(color = EncoreColors.TextSecondary)) {
                                                append(artist)
                                            }
                                        }
                                    },
                                    style = EncoreTheme.typography.bodySmallBold.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        color = EncoreColors.TextPrimary
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip,
                                    modifier = Modifier
                                        .weight(1f)
                                        .miniMarqueeFade()
                                        .basicMarquee(
                                            iterations = Int.MAX_VALUE,
                                            initialDelayMillis = 2000,
                                            repeatDelayMillis = 2500,
                                            spacing = MarqueeSpacing(32.dp),
                                            velocity = 30.dp
                                        )
                                )
                            }
                            if (!deviceRow) {
                                if (artist.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .miniMarqueeFade()
                                            .basicMarquee(
                                                iterations = Int.MAX_VALUE,
                                                initialDelayMillis = 2000,
                                                repeatDelayMillis = 2500,
                                                spacing = MarqueeSpacing(32.dp),
                                                velocity = 30.dp
                                            )
                                    ) {
                                        if (isExplicit) {
                                            EncoreExplicitTag(modifier = Modifier.padding(end = 4.dp))
                                        }
                                        // Same recommendation mark the fullscreen player
                                        // wears: a small sparkle left of the artist, or
                                        // left of the explicit tag when one is present.
                                        if (isSmartShuffle) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.encore_icon_enhance_badge_16),
                                                contentDescription = stringResource(R.string.smart_shuffle_on),
                                                tint = EncoreColors.Green,
                                                modifier = Modifier
                                                    .padding(end = 4.dp)
                                                    .size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = artist,
                                            style = EncoreTheme.typography.bodySmall.copy(
                                                color = EncoreColors.TextSecondary
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Clip
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .miniMarqueeFade()
                                        .basicMarquee(
                                            iterations = Int.MAX_VALUE,
                                            initialDelayMillis = 2000,
                                            repeatDelayMillis = 2500,
                                            spacing = MarqueeSpacing(32.dp),
                                            velocity = 30.dp
                                        )
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.encore_icon_connect_24),
                                        contentDescription = null,
                                        tint = EncoreColors.Green,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = connectedDeviceName,
                                        style = EncoreTheme.typography.marginal.copy(
                                            color = EncoreColors.Green
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            }
                        }
                    }
                }

                val hasConnectedDevice = !connectedDeviceName.isNullOrBlank()
                val connectIconRes = if (hasConnectedDevice) {
                    resolveDeviceIcon(connectedDeviceKind)
                } else {
                    R.drawable.encore_icon_devices_24
                }
                val connectIconTint = if (hasConnectedDevice) EncoreColors.Green else Color.White

                EncoreIconButton(
                    iconRes = connectIconRes,
                    contentDescription = if (hasConnectedDevice) stringResource(R.string.connected_to_device, connectedDeviceName) else stringResource(R.string.connect_to_device),
                    onClick = onDeviceClick,
                    size = EncoreControlSizes.FloatingPlayerButtonSize,
                    iconSize = 24.dp,
                    tint = connectIconTint
                )

                EncoreHeartButton(
                    isLiked = isLiked,
                    onLikeToggle = onLikeClick,
                    size = EncoreControlSizes.FloatingPlayerButtonSize,
                    iconSize = 24.dp
                )

                EncoreIconButton(
                    iconRes = if (isPlaying) R.drawable.encore_icon_pause_24 else R.drawable.encore_icon_play_24,
                    contentDescription = if (isPlaying) stringResource(R.string.pause) else stringResource(R.string.play),
                    onClick = if (hasTrack) onPlayPauseClick else ({}),
                    size = EncoreControlSizes.FloatingPlayerButtonSize,
                    iconSize = 24.dp,
                    tint = if (hasTrack) EncoreColors.TextPrimary else EncoreColors.TextSecondary,
                    isLoading = isBuffering,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }

            MiniSeekLine(
                progress = progress,
                onSeekFraction = onSeekFraction,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/**
 * The mini player's progress line, seekable. A finger on it thickens the
 * line so it is clear it is being moved; dragging left or right moves the
 * position and playback jumps there when the finger lifts. The touch
 * band is far taller than the 2dp line so the thin line can be hit; a
 * tap that never crosses the touch slop changes nothing (and does not
 * open the full player), and a cancelled drag is dropped.
 */
@Composable
private fun MiniSeekLine(
    progress: Float,
    onSeekFraction: ((Float) -> Unit)?,
    modifier: Modifier = Modifier
) {
    var seeking by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(0f) }

    // The gesture block restarts only when seekability itself turns, so
    // the progress and the seek it reads must be the live ones: a drag
    // starting from the first track's progress lands a fraction of a song
    // nobody is playing, and a seek through a callback captured an
    // eternity ago converts the fraction with the first track's duration —
    // or with none at all, and does nothing.
    val liveProgress by rememberUpdatedState(progress)
    val liveSeek by rememberUpdatedState(onSeekFraction)
    val thickness by animateDpAsState(
        targetValue = if (seeking) 5.dp else 2.dp,
        animationSpec = tween(120),
        label = "miniSeekThickness"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(18.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
        ) {
            val p = if (seeking) fraction else progress.coerceIn(0f, 1f)
            val th = thickness.toPx()
            val top = size.height - th
            val radius = CornerRadius(th / 2f)
            // Inset by the card's corner radius so the line never sits in the rounded notch.
            val inset = EncoreCornerRadii.Larger2.toPx()
            val trackWidth = size.width - 2 * inset
            drawRoundRect(
                color = EncoreColors.TextPrimary.copy(alpha = 0.14f),
                topLeft = Offset(inset, top),
                size = Size(trackWidth, th),
                cornerRadius = radius
            )
            drawRoundRect(
                color = EncoreColors.TextPrimary,
                topLeft = Offset(inset, top),
                size = Size(trackWidth * p, th),
                cornerRadius = radius
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(onSeekFraction != null) {
                    if (onSeekFraction == null) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = liveProgress.coerceIn(0f, 1f)
                        val slop = viewConfiguration.touchSlop
                        var moved = false
                        fraction = start
                        try {
                            val finished = horizontalDrag(down.id) { change ->
                                val dx = change.position.x - down.position.x
                                if (!moved && abs(dx) > slop) { moved = true; seeking = true }
                                if (moved) {
                                    fraction = (start + dx / size.width.toFloat().coerceAtLeast(1f))
                                        .coerceIn(0f, 1f)
                                }
                                change.consume()
                            }
                            // Seek before the line goes back to following
                            // playback, so it does not flick back.
                            if (finished && moved) liveSeek?.let { seek -> seek(fraction) }
                        } finally {
                            seeking = false
                        }
                    }
                }
        )
    }
}

/** Soft 12dp fade on the trailing end only, so a title at rest keeps its first letter intact. */
private fun Modifier.miniMarqueeFade(): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val edge = 12.dp.toPx().coerceAtMost(size.width / 2f)
        val stop = edge / size.width
        drawRect(
            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                0f to androidx.compose.ui.graphics.Color.Black,
                1f - stop to androidx.compose.ui.graphics.Color.Black,
                1f to androidx.compose.ui.graphics.Color.Transparent,
            ),
            blendMode = androidx.compose.ui.graphics.BlendMode.DstIn,
        )
    }
