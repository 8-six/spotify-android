package com.quackify.compose.sheets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quackify.compose.R
import com.quackify.compose.components.EncoreArtworkImage
import com.quackify.compose.components.EncoreExplicitTag
import com.quackify.compose.playlist.TrackItem
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.EncoreAppTheme
import com.quackify.compose.theme.EncoreTheme
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import java.text.NumberFormat
import java.util.Locale

/**
 * - Centered title & artist metadata
 * - Quick action row: Add to queue, Play next
 * - Vertical action list (official Spotify order): Save to your library,
 *   Share, Add to playlist, Remove from this playlist, Open queue, Go to
 *   album, Go to artist, taste-profile exclude, Sleep timer, Go to song
 *   radio, Show credits; then the Quackify-only rows after the credits
 *   (download, canvas, lyrics settings)
 * - Grapple dimensions: 36dp x 4dp with 10dp vertical margin
 * - Background: #242424 (bg_page_bottom_sheet_color)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackOptionsSheet(
    track: TrackItem?,
    isOpen: Boolean,
    onDismiss: () -> Unit,
    streamCount: Long? = null,
    onAddToQueue: () -> Unit = {},
    canAddToQueue: Boolean = true,
    onPlayNext: (() -> Unit)? = null,
    onViewArtist: (String, String) -> Unit = { _, _ -> },
    onViewAlbum: (String, String) -> Unit = { _, _ -> },
    onViewShow: () -> Unit = {},
    onViewEpisode: () -> Unit = {},
    onShare: () -> Unit = {},
    onShowCredits: () -> Unit = {},
    canvasAvailable: Boolean = false,
    isCanvasEnabled: Boolean = false,
    onCanvasToggle: () -> Unit = {},
    canvasResolution: Int = 1080,
    onCanvasResolutionClick: () -> Unit = {},
    lyricsUnderCoverAvailable: Boolean = false,
    isLyricsUnderCoverEnabled: Boolean = true,
    onLyricsUnderCoverToggle: () -> Unit = {},
    /** Whether the "lyrics card below the player" row is offered at all. */
    showLyricsCardRow: Boolean = false,
    isLyricsCardEnabled: Boolean = true,
    onLyricsCardToggle: () -> Unit = {},
    /** The transcript twin of the card row, offered on episodes only. */
    showTranscriptCardRow: Boolean = false,
    isTranscriptCardEnabled: Boolean = true,
    onTranscriptCardToggle: () -> Unit = {},
    /** null while the taste-profile check is still loading (row hidden). */
    isTasteExcluded: Boolean? = null,
    onToggleTasteExclusion: (Boolean) -> Unit = {},
    onRemoveFromPlaylist: (() -> Unit)? = null,
    onSongRadio: (() -> Unit)? = null,
    onSleepTimerClick: (() -> Unit)? = null,
    sleepTimer: SleepTimerOption? = null,
    /** Opens the "Save in" picker; null hides the row (non-track entities). */
    onAddToPlaylist: (() -> Unit)? = null,
    /** Queues the track for a YTM-only download; null hides the row. */
    onDownload: (() -> Unit)? = null,
    /** Opens the playback queue sheet; null hides the row. */
    onOpenQueue: (() -> Unit)? = null,
    /** The track-row heart callback; null hides the save row. */
    onSaveToggle: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (!isOpen || track == null) return

    val isEpisode = track.uri.startsWith("spotify:episode:")

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val scrollState = rememberScrollState()
    val canScrollBack by remember(scrollState) { derivedStateOf { scrollState.value > 0 } }
    val canScrollForward by remember(scrollState) { derivedStateOf { scrollState.canScrollForward } }
    val topFadeAlpha by animateFloatAsState(targetValue = if (canScrollBack) 1f else 0f, animationSpec = tween(120), label = "trackTopFadeAlpha")
    val bottomFadeAlpha by animateFloatAsState(targetValue = if (canScrollForward) 1f else 0f, animationSpec = tween(120), label = "trackBottomFadeAlpha")

    EncoreModalBottomSheet(
        onDismissRequest = onDismiss,
        properties = BackNotDismissSheet,
        sheetState = sheetState,
        containerColor = EncoreColors.Sheet,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = modifier
    ) {
        BackHandler { onDismiss() }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.85f)
                .navigationBarsPadding()
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Official layout: a compact row, small cover then title over artist.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                EncoreArtworkImage(
                    imageUrl = track.imageUrl,
                    contentDescription = track.title,
                    cornerRadius = 4.dp,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = EncoreTheme.typography.bodyMediumBold.copy(color = EncoreColors.TextPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (track.isExplicit) {
                            EncoreExplicitTag(modifier = Modifier.padding(end = 4.dp))
                        }
                        Text(
                            text = track.artist,
                            style = EncoreTheme.typography.bodySmall.copy(color = EncoreColors.TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    streamCount?.takeIf { it > 0L }?.let { plays ->
                        Text(
                            text = stringResource(
                                R.string.plays_count,
                                NumberFormat.getNumberInstance(Locale.getDefault()).format(plays)
                            ),
                            style = EncoreTheme.typography.bodySmall.copy(color = EncoreColors.TextSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = canAddToQueue, role = Role.Button) {
                            onDismiss()
                            onAddToQueue()
                        }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.encore_icon_add_to_queue_24),
                        contentDescription = null,
                        tint = if (canAddToQueue) EncoreColors.TextPrimary else EncoreColors.TextPrimary.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.add_to_queue),
                        style = EncoreTheme.typography.bodySmall.copy(
                            color = if (canAddToQueue) EncoreColors.TextSecondary else EncoreColors.TextSecondary.copy(alpha = 0.4f)
                        )
                    )
                }

                if (onPlayNext != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = canAddToQueue, role = Role.Button) {
                                onDismiss()
                                onPlayNext()
                            }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.encore_icon_play_next_24),
                            contentDescription = null,
                            tint = if (canAddToQueue) EncoreColors.TextPrimary else EncoreColors.TextPrimary.copy(alpha = 0.4f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.play_next),
                            style = EncoreTheme.typography.bodySmall.copy(
                                color = if (canAddToQueue) EncoreColors.TextSecondary else EncoreColors.TextSecondary.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.1f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            if (onSaveToggle != null && track.uri.startsWith("spotify:track:")) {
                val isSaved = track.saved == true
                ContextMenuRowItem(
                    title = if (isSaved) {
                        stringResource(R.string.remove_from_your_library)
                    } else {
                        stringResource(R.string.save_to_your_library)
                    },
                    iconRes = if (isSaved) {
                        R.drawable.encore_icon_saved_24
                    } else {
                        R.drawable.encore_icon_save_24
                    },
                    iconTint = if (isSaved) Color.Unspecified else EncoreColors.TextPrimary,
                    onClick = {
                        onDismiss()
                        onSaveToggle()
                    }
                )
            }

            ContextMenuRowItem(
                title = stringResource(R.string.share),
                iconRes = R.drawable.encore_icon_share_android_24,
                onClick = {
                    onDismiss()
                    onShare()
                }
            )

            if (onAddToPlaylist != null && track.uri.startsWith("spotify:track:")) {
                ContextMenuRowItem(
                    title = stringResource(R.string.add_to_playlist),
                    iconRes = R.drawable.encore_icon_add_to_playlist_24,
                    onClick = {
                        onDismiss()
                        onAddToPlaylist()
                    }
                )
            }

            if (onRemoveFromPlaylist != null) {
                ContextMenuRowItem(
                    title = stringResource(R.string.remove_from_this_playlist),
                    iconRes = R.drawable.encore_icon_minus_alt_24,
                    onClick = {
                        onDismiss()
                        onRemoveFromPlaylist()
                    }
                )
            }

            if (onOpenQueue != null) {
                ContextMenuRowItem(
                    title = stringResource(R.string.open_queue),
                    iconRes = R.drawable.encore_icon_queue_24,
                    onClick = {
                        onDismiss()
                        onOpenQueue()
                    }
                )
            }

            if (isEpisode) {
                ContextMenuRowItem(
                    title = stringResource(R.string.go_to_show),
                    iconRes = R.drawable.encore_icon_podcasts_24,
                    onClick = {
                        onDismiss()
                        onViewShow()
                    }
                )

                ContextMenuRowItem(
                    title = stringResource(R.string.go_to_episode),
                    iconRes = R.drawable.encore_icon_audio_24,
                    onClick = {
                        onDismiss()
                        onViewEpisode()
                    }
                )
            } else {
                ContextMenuRowItem(
                    title = stringResource(R.string.go_to_album),
                    iconRes = R.drawable.encore_icon_album_24,
                    onClick = {
                        onDismiss()
                        onViewAlbum(track.albumName.ifBlank { track.title }, track.albumUri)
                    }
                )

                ContextMenuRowItem(
                    title = stringResource(R.string.go_to_artist),
                    iconRes = R.drawable.encore_icon_artist_24,
                    onClick = {
                        onDismiss()
                        onViewArtist(track.artist, track.artistUri)
                    }
                )
            }

            if (isTasteExcluded != null) {
                ContextMenuRowItem(
                    title = if (isTasteExcluded) {
                        stringResource(R.string.include_in_taste_profile)
                    } else {
                        stringResource(R.string.exclude_from_taste_profile)
                    },
                    iconRes = R.drawable.encore_icon_tune_24,
                    onClick = {
                        onDismiss()
                        onToggleTasteExclusion(!isTasteExcluded)
                    }
                )
            }

            if (onSleepTimerClick != null) {
                val activeTimer = sleepTimer?.takeIf { it != SleepTimerOption.Off }
                ContextMenuRowItem(
                    title = if (activeTimer != null) {
                        stringResource(R.string.sleep_timer_with_duration, sleepTimerOptionLabel(activeTimer))
                    } else {
                        stringResource(R.string.sleep_timer)
                    },
                    iconRes = R.drawable.encore_icon_time_24,
                    iconTint = if (activeTimer != null) EncoreColors.Green else EncoreColors.TextPrimary,
                    textColor = if (activeTimer != null) EncoreColors.Green else EncoreColors.TextPrimary,
                    onClick = {
                        onDismiss()
                        onSleepTimerClick()
                    }
                )
            }

            if (onSongRadio != null && !isEpisode) {
                ContextMenuRowItem(
                    title = stringResource(R.string.go_to_song_radio),
                    iconRes = R.drawable.encore_icon_radio_24,
                    onClick = {
                        onDismiss()
                        onSongRadio()
                    }
                )
            }

            if (!isEpisode) {
                ContextMenuRowItem(
                    title = stringResource(R.string.view_song_credits),
                    iconRes = R.drawable.encore_icon_list_view_24,
                    onClick = {
                        onDismiss()
                        onShowCredits()
                    }
                )
            }

            if (!isEpisode) {
                val reportContext = androidx.compose.ui.platform.LocalContext.current
                ContextMenuRowItem(
                    title = stringResource(R.string.report),
                    iconRes = R.drawable.encore_icon_flag_24,
                    onClick = {
                        onDismiss()
                        com.quackify.compose.share.Share.openUrl(reportContext, "https://support.spotify.com/contact-spotify-support/")
                    }
                )
            }

            if (onDownload != null && !isEpisode && track.uri.startsWith("spotify:track:")) {
                ContextMenuRowItem(
                    title = stringResource(R.string.download),
                    iconRes = R.drawable.encore_icon_download_24,
                    onClick = {
                        onDismiss()
                        onDownload()
                    }
                )
            }

            if (canvasAvailable) {
                ContextMenuRowItem(
                    title = if (isCanvasEnabled) stringResource(R.string.turn_off_canvas) else stringResource(R.string.turn_on_canvas),
                    iconRes = if (isCanvasEnabled) {
                        R.drawable.encore_icon_video_24
                    } else {
                        R.drawable.encore_icon_video_outline_24
                    },
                    iconTint = if (isCanvasEnabled) EncoreColors.Green else EncoreColors.TextPrimary,
                    onClick = {
                        onDismiss()
                        onCanvasToggle()
                    }
                )
            }

            if (canvasAvailable) {
                ContextMenuRowItem(
                    title = stringResource(R.string.canvas_resolution),
                    iconRes = R.drawable.encore_icon_settings_24,
                    trailing = {
                        Text(
                            text = "${canvasResolution}p",
                            style = EncoreTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                color = EncoreColors.TextSecondary
                            )
                        )
                    },
                    onClick = {
                        onDismiss()
                        onCanvasResolutionClick()
                    }
                )
            }

            if (lyricsUnderCoverAvailable) {
                ContextMenuRowItem(
                    title = when {
                        isEpisode && isLyricsUnderCoverEnabled ->
                            stringResource(R.string.turn_off_transcript_under_cover)
                        isEpisode -> stringResource(R.string.turn_on_transcript_under_cover)
                        isLyricsUnderCoverEnabled -> stringResource(R.string.turn_off_lyrics_under_cover)
                        else -> stringResource(R.string.turn_on_lyrics_under_cover)
                    },
                    iconRes = R.drawable.encore_icon_mic_24,
                    iconTint = if (isLyricsUnderCoverEnabled) EncoreColors.Green else EncoreColors.TextPrimary,
                    onClick = {
                        onDismiss()
                        onLyricsUnderCoverToggle()
                    }
                )
            }

            // The card below the player is its own surface with its own row,
            // so the glanceable line above the title can stay while the
            // scrolling card goes. Episodes carry a transcript card instead,
            // which this switch does not touch — theirs sits below, its twin.
            if (showLyricsCardRow) {
                ContextMenuRowItem(
                    title = when {
                        isLyricsCardEnabled -> stringResource(R.string.turn_off_lyrics_card)
                        else -> stringResource(R.string.turn_on_lyrics_card)
                    },
                    iconRes = R.drawable.encore_icon_track_24,
                    iconTint = if (isLyricsCardEnabled) EncoreColors.Green else EncoreColors.TextPrimary,
                    onClick = {
                        onDismiss()
                        onLyricsCardToggle()
                    }
                )
            }

            // The episode mirror of the card row above: the transcript card
            // under the player gets the same three-dot switch the lyrics card
            // has, so a podcast can drop the scrolling card and keep the
            // glanceable line above the title too.
            if (showTranscriptCardRow) {
                ContextMenuRowItem(
                    title = when {
                        isTranscriptCardEnabled -> stringResource(R.string.turn_off_transcript_under_player)
                        else -> stringResource(R.string.turn_on_transcript_under_player)
                    },
                    iconRes = R.drawable.encore_icon_track_24,
                    iconTint = if (isTranscriptCardEnabled) EncoreColors.Green else EncoreColors.TextPrimary,
                    onClick = {
                        onDismiss()
                        onTranscriptCardToggle()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(24.dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EncoreColors.Sheet.copy(alpha = topFadeAlpha),
                            EncoreColors.Sheet.copy(alpha = 0f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(24.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EncoreColors.Sheet.copy(alpha = 0f),
                            EncoreColors.Sheet.copy(alpha = bottomFadeAlpha)
                        )
                    )
                )
        )
        }
    }
}

@Composable
fun ContextMenuRowItem(
    title: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = EncoreColors.TextPrimary,
    textColor: Color = EncoreColors.TextPrimary,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = EncoreTheme.typography.bodyMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = textColor
            ),
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}
