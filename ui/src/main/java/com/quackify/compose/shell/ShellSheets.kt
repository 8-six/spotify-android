package com.quackify.compose.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.quackify.compose.downloads.TrackDownloads
import com.quackify.backend.model.ConnectDevice
import com.quackify.compose.playlist.TrackItem
import com.quackify.backend.core.auth.EncoreAuth
import com.quackify.compose.sheets.AccountsSheet
import com.quackify.compose.sheets.AlbumOptionsSheet
import com.quackify.compose.sheets.ArtistOptionsSheet
import com.quackify.compose.sheets.EntityOptions
import com.quackify.compose.sheets.EntityOptionsSheet
import com.quackify.compose.sheets.LibraryCreateSheet
import com.quackify.compose.sheets.LibrarySortOption
import com.quackify.compose.sheets.LibrarySortSheet
import com.quackify.compose.sheets.LyricsProviderSheet
import com.quackify.compose.sheets.SortDirection
import com.quackify.compose.sheets.SleepTimerOption
import com.quackify.compose.sheets.SleepTimerSheet
import com.quackify.compose.sheets.CanvasResolutionSheet
import com.quackify.compose.sheets.EncoreConnectDeviceSheet
import com.quackify.compose.sheets.EncoreQueueSheet
import com.quackify.compose.sheets.ShowOptionsSheet
import com.quackify.compose.sheets.TrackOptionsSheet
import com.quackify.compose.sheets.toEncoreDevice
import com.quackify.backend.core.store.StreamSource
import com.quackify.compose.components.QuackifyToastState
import com.quackify.compose.components.RepeatMode
import com.quackify.compose.components.ShuffleMode

internal data class SheetFlags(
    val accounts: Boolean = false,
    val trackOptions: Boolean = false,
    val playlistOptions: Boolean = false,
    val albumOptions: Boolean = false,
    val showOptions: Boolean = false,
    val artistOptions: Boolean = false,
    val sort: Boolean = false,
    val create: Boolean = false,
    val device: Boolean = false,
    val queue: Boolean = false,
    val sleepTimer: Boolean = false,
    val canvasResolutionSheet: Boolean = false,
    val lyricsProviderSheet: Boolean = false,
)

@Composable
internal fun ShellSheets(
    flags: SheetFlags,
    selectedTrack: TrackItem?,
    canAddToQueue: Boolean = true,
    devices: List<ConnectDevice>,
    connectedDevice: String,
    userQueue: List<TrackItem>,
    queueFromContext: List<TrackItem>,
    toastState: QuackifyToastState? = null,
    trackTasteExcluded: Boolean? = null,
    trackPlaysOverride: Long? = null,
    onToggleTasteExclusion: (Boolean) -> Unit = {},
    queueSourceContext: String,
    currentTrackTitle: String,
    currentTrackArtist: String,
    currentTrackUri: String,
    currentTrackCoverUrl: String?,
    currentTrackIsExplicit: Boolean = false,
    playlistEntity: EntityOptions?,
    playlistEditable: Boolean,
    playlistSaved: Boolean?,
    albumTitle: String,
    albumArtist: String,
    albumCoverUrl: String?,
    albumUri: String = "",
    albumSaved: Boolean? = null,
    onToggleAlbumSaved: (() -> Unit)? = null,
    showName: String,
    showPublisher: String,
    showCoverUrl: String?,
    showUri: String = "",
    showFollowing: Boolean = false,
    onShowFollowToggle: () -> Unit = {},
    onDismissShowOptions: () -> Unit = {},
    artistName: String,
    artistAvatarUrl: String?,
    artistUri: String = "",
    artistAvatarLoading: Boolean = false,
    artistFollowing: Boolean = false,
    artistBanned: Boolean = false,
    onArtistFollowToggle: () -> Unit = {},
    onArtistRadio: () -> Unit = {},
    onDontPlayArtist: () -> Unit = {},
    sortOption: LibrarySortOption,
    sortDirection: SortDirection = SortDirection.DESCENDING,
    sleepTimer: SleepTimerOption?,
    sleepTimerEndsAtMs: Long = 0L,
    isPlaying: Boolean = false,
    shuffleMode: ShuffleMode = ShuffleMode.OFF,
    repeatMode: RepeatMode = RepeatMode.OFF,
    canShuffle: Boolean = true,
    canRepeat: Boolean = true,
    onPlayPauseClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {},
    canSmartShuffle: Boolean = false,
    onSmartShuffleClick: () -> Unit = {},
    onRepeatClick: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
    savedAccounts: List<EncoreAuth.Account>,
    activeAccountId: String,
    isFolder: Boolean = false,
    canvasAvailable: Boolean = false,
    isCanvasEnabled: Boolean = false,
    onCanvasToggle: () -> Unit = {},
    lyricsUnderCoverAvailable: Boolean = false,
    isLyricsUnderCoverEnabled: Boolean = true,
    onLyricsUnderCoverToggle: () -> Unit = {},
    showLyricsCardRow: Boolean = false,
    isLyricsCardEnabled: Boolean = true,
    onLyricsCardToggle: () -> Unit = {},
    showTranscriptCardRow: Boolean = false,
    isTranscriptCardEnabled: Boolean = true,
    onTranscriptCardToggle: () -> Unit = {},
    canvasResolution: Int = 1080,
    onCanvasResolution: (Int) -> Unit = {},
    onCanvasResolutionClick: () -> Unit = {},
    onDismissCanvasResolution: () -> Unit = {},
    trackOptionsFromPlayer: Boolean = false,
    playlistIsPrivate: Boolean = false,
    canAdministratePlaylist: Boolean = false,
    onPlaylistPrivacyToggle: (Boolean) -> Unit = {},
    lyricsProviderOrder: List<com.quackify.backend.library.lyrics.LyricsProvider> = com.quackify.backend.library.lyrics.LyricsProvider.offered,
    onLyricsProviderOrder: (List<com.quackify.backend.library.lyrics.LyricsProvider>) -> Unit = {},
    activeStreamKey: String = "",
    onDismissLyricsProvider: () -> Unit = {},
    onDismissAccounts: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onAddAccount: () -> Unit,
    onRemoveAccount: (String) -> Unit,
    onDismissTrackOptions: () -> Unit,
    onDismissPlaylistOptions: () -> Unit,
    onDismissAlbumOptions: () -> Unit,
    onDismissArtistOptions: () -> Unit,
    onDismissSort: () -> Unit,
    onDismissCreate: () -> Unit,
    onDismissDevice: () -> Unit,
    onDismissQueue: () -> Unit,
    onOpenQueue: () -> Unit = {},
    onDismissSleepTimer: () -> Unit,
    onShowCredits: () -> Unit,
    onEditPlaylist: () -> Unit,
    onTogglePlaylistSaved: () -> Unit,
    onDeletePlaylist: () -> Unit,
    onCopyLink: (String) -> Unit,
    onShare: (String) -> Unit,
    onAddToQueue: (TrackItem) -> Unit,
    onPlayNext: ((TrackItem) -> Unit)? = null,
    onViewArtist: (String, String) -> Unit,
    onViewAlbum: (String, String) -> Unit,
    onViewShow: () -> Unit = {},
    onViewEpisode: () -> Unit = {},
    onGoToArtist: (String) -> Unit,
    onSortSelected: (LibrarySortOption, SortDirection) -> Unit,
    onCreatePlaylist: () -> Unit,
    onCreateFolder: () -> Unit = {},
    onSelectDevice: (String) -> Unit,
    onDeviceVisible: (Boolean) -> Unit,
    onQueueTrackSelect: (TrackItem) -> Unit,
    onRemoveFromQueue: (TrackItem) -> Unit,
    onHideRecommendation: (TrackItem) -> Unit = {},
    onReorderQueue: (List<TrackItem>) -> Unit,
    onSleepTimerSelected: (SleepTimerOption) -> Unit,
    onRemoveTrackFromPlaylist: (() -> Unit)? = null,
    onSongRadio: (() -> Unit)? = null,
    onSleepTimerClick: (() -> Unit)? = null,
    onAlbumRadio: (() -> Unit)? = null,
    onAddToPlaylistFromAlbum: (() -> Unit)? = null,
    onAddToPlaylistFromTrack: (() -> Unit)? = null,
    onTrackLikeToggle: ((TrackItem) -> Unit)? = null,
    onAddPlaylistToAnother: (() -> Unit)? = null,
    onPlaylistMoveToFolder: (() -> Unit)? = null,
    canPlaylistMoveToFolder: Boolean = false,
) {
    AccountsSheet(
        isOpen = flags.accounts,
        onDismiss = onDismissAccounts,
        accounts = savedAccounts,
        activeAccountId = activeAccountId,
        onSwitchAccount = onSwitchAccount,
        onAddAccount = onAddAccount,
        onRemoveAccount = onRemoveAccount
    )

    ShellEntityOptionsSheets(
        flags = flags,
        selectedTrack = selectedTrack,
        canAddToQueue = canAddToQueue,
        trackTasteExcluded = trackTasteExcluded,
        trackPlaysOverride = trackPlaysOverride,
        onToggleTasteExclusion = onToggleTasteExclusion,
        lyricsUnderCoverAvailable = lyricsUnderCoverAvailable,
        isLyricsUnderCoverEnabled = isLyricsUnderCoverEnabled,
        onLyricsUnderCoverToggle = onLyricsUnderCoverToggle,
        showLyricsCardRow = showLyricsCardRow,
        isLyricsCardEnabled = isLyricsCardEnabled,
        onLyricsCardToggle = onLyricsCardToggle,
        showTranscriptCardRow = showTranscriptCardRow,
        isTranscriptCardEnabled = isTranscriptCardEnabled,
        onTranscriptCardToggle = onTranscriptCardToggle,
        playlistEntity = playlistEntity,
        playlistEditable = playlistEditable,
        playlistSaved = playlistSaved,
        albumTitle = albumTitle,
        albumArtist = albumArtist,
        albumCoverUrl = albumCoverUrl,
        albumUri = albumUri,
        albumSaved = albumSaved,
        onToggleAlbumSaved = onToggleAlbumSaved,
        showName = showName,
        showPublisher = showPublisher,
        showCoverUrl = showCoverUrl,
        showUri = showUri,
        showFollowing = showFollowing,
        onShowFollowToggle = onShowFollowToggle,
        onDismissShowOptions = onDismissShowOptions,
        artistName = artistName,
        artistAvatarUrl = artistAvatarUrl,
        artistUri = artistUri,
        artistAvatarLoading = artistAvatarLoading,
        artistFollowing = artistFollowing,
        artistBanned = artistBanned,
        onArtistFollowToggle = onArtistFollowToggle,
        onArtistRadio = onArtistRadio,
        onDontPlayArtist = onDontPlayArtist,
        currentTrackTitle = currentTrackTitle,
        currentTrackArtist = currentTrackArtist,
        currentTrackUri = currentTrackUri,
        currentTrackCoverUrl = currentTrackCoverUrl,
        onDismissTrackOptions = onDismissTrackOptions,
        onDismissPlaylistOptions = onDismissPlaylistOptions,
        onDismissAlbumOptions = onDismissAlbumOptions,
        onDismissArtistOptions = onDismissArtistOptions,
        onShowCredits = onShowCredits,
        onEditPlaylist = onEditPlaylist,
        onTogglePlaylistSaved = onTogglePlaylistSaved,
        onDeletePlaylist = onDeletePlaylist,
        onCopyLink = onCopyLink,
        onShare = onShare,
        onAddToQueue = onAddToQueue,
        onPlayNext = onPlayNext,
        onOpenQueue = onOpenQueue,
        onViewArtist = onViewArtist,
        onViewAlbum = onViewAlbum,
        onViewShow = onViewShow,
        onViewEpisode = onViewEpisode,
        onGoToArtist = onGoToArtist,
        canvasAvailable = canvasAvailable,
        isCanvasEnabled = isCanvasEnabled,
        onCanvasToggle = onCanvasToggle,
        canvasResolution = canvasResolution,
        onCanvasResolutionClick = onCanvasResolutionClick,
        onRemoveTrackFromPlaylist = onRemoveTrackFromPlaylist,
        onSongRadio = onSongRadio,
        onSleepTimerClick = onSleepTimerClick,
        onAlbumRadio = onAlbumRadio,
        onAddToPlaylistFromAlbum = onAddToPlaylistFromAlbum,
        onAddToPlaylistFromTrack = onAddToPlaylistFromTrack,
        onTrackLikeToggle = onTrackLikeToggle,
        onAddPlaylistToAnother = onAddPlaylistToAnother,
        onPlaylistMoveToFolder = onPlaylistMoveToFolder,
        canPlaylistMoveToFolder = canPlaylistMoveToFolder,
        sleepTimer = sleepTimer,
        trackOptionsFromPlayer = trackOptionsFromPlayer,
        playlistIsPrivate = playlistIsPrivate,
        canAdministratePlaylist = canAdministratePlaylist,
        onPlaylistPrivacyToggle = onPlaylistPrivacyToggle,
    )

    ShellLibrarySheets(
        flags = flags,
        isFolder = isFolder,
        sortOption = sortOption,
        sortDirection = sortDirection,
        sleepTimer = sleepTimer,
        sleepTimerEndsAtMs = sleepTimerEndsAtMs,
        devices = devices,
        connectedDevice = connectedDevice,
        userQueue = userQueue,
        queueFromContext = queueFromContext,
        toastState = toastState,
        queueSourceContext = queueSourceContext,
        currentTrackUri = currentTrackUri,
        currentTrackTitle = currentTrackTitle,
        currentTrackArtist = currentTrackArtist,
        currentTrackCoverUrl = currentTrackCoverUrl,
        currentTrackIsExplicit = currentTrackIsExplicit,
        canvasResolution = canvasResolution,
        onDismissSort = onDismissSort,
        onDismissCreate = onDismissCreate,
        onDismissDevice = onDismissDevice,
        onDismissQueue = onDismissQueue,
        onDismissSleepTimer = onDismissSleepTimer,
        onCanvasResolution = onCanvasResolution,
        onDismissCanvasResolution = onDismissCanvasResolution,
        lyricsProviderOrder = lyricsProviderOrder,
        onLyricsProviderOrder = onLyricsProviderOrder,
        activeStreamKey = activeStreamKey,
        onDismissLyricsProvider = onDismissLyricsProvider,
        onCreatePlaylist = onCreatePlaylist,
        onCreateFolder = onCreateFolder,
        onSortSelected = onSortSelected,
        onSelectDevice = onSelectDevice,
        onDeviceVisible = onDeviceVisible,
        onQueueTrackSelect = onQueueTrackSelect,
        onRemoveFromQueue = onRemoveFromQueue,
        onHideRecommendation = onHideRecommendation,
        onReorderQueue = onReorderQueue,
        onSleepTimerSelected = onSleepTimerSelected,
        isPlaying = isPlaying,
        shuffleMode = shuffleMode,
        repeatMode = repeatMode,
        canShuffle = canShuffle,
        canRepeat = canRepeat,
        onPlayPauseClick = onPlayPauseClick,
        onShuffleClick = onShuffleClick,
        canSmartShuffle = canSmartShuffle,
        onSmartShuffleClick = onSmartShuffleClick,
        onRepeatClick = onRepeatClick,
        onOpenSleepTimer = onOpenSleepTimer,
    )
}

@Composable
private fun ShellEntityOptionsSheets(
    flags: SheetFlags,
    selectedTrack: TrackItem?,
    canAddToQueue: Boolean,
    trackTasteExcluded: Boolean?,
    trackPlaysOverride: Long?,
    onToggleTasteExclusion: (Boolean) -> Unit,
    lyricsUnderCoverAvailable: Boolean,
    isLyricsUnderCoverEnabled: Boolean,
    onLyricsUnderCoverToggle: () -> Unit,
    showLyricsCardRow: Boolean,
    isLyricsCardEnabled: Boolean,
    onLyricsCardToggle: () -> Unit,
    showTranscriptCardRow: Boolean,
    isTranscriptCardEnabled: Boolean,
    onTranscriptCardToggle: () -> Unit,
    playlistEntity: EntityOptions?,
    playlistEditable: Boolean,
    playlistSaved: Boolean?,
    albumTitle: String,
    albumArtist: String,
    albumCoverUrl: String?,
    albumUri: String,
    albumSaved: Boolean?,
    onToggleAlbumSaved: (() -> Unit)?,
    showName: String,
    showPublisher: String,
    showCoverUrl: String?,
    showUri: String,
    showFollowing: Boolean,
    onShowFollowToggle: () -> Unit,
    onDismissShowOptions: () -> Unit,
    artistName: String,
    artistAvatarUrl: String?,
    artistUri: String,
    artistAvatarLoading: Boolean,
    artistFollowing: Boolean,
    artistBanned: Boolean,
    onArtistFollowToggle: () -> Unit,
    onArtistRadio: () -> Unit,
    onDontPlayArtist: () -> Unit,
    currentTrackTitle: String,
    currentTrackArtist: String,
    currentTrackUri: String,
    currentTrackCoverUrl: String?,
    onDismissTrackOptions: () -> Unit,
    onDismissPlaylistOptions: () -> Unit,
    onDismissAlbumOptions: () -> Unit,
    onDismissArtistOptions: () -> Unit,
    onShowCredits: () -> Unit,
    onEditPlaylist: () -> Unit,
    onTogglePlaylistSaved: () -> Unit,
    onDeletePlaylist: () -> Unit,
    onCopyLink: (String) -> Unit,
    onShare: (String) -> Unit,
    onAddToQueue: (TrackItem) -> Unit,
    onPlayNext: ((TrackItem) -> Unit)? = null,
    onOpenQueue: () -> Unit = {},
    onViewArtist: (String, String) -> Unit,
    onViewAlbum: (String, String) -> Unit,
    onViewShow: () -> Unit,
    onViewEpisode: () -> Unit,
    onGoToArtist: (String) -> Unit,
    canvasAvailable: Boolean,
    isCanvasEnabled: Boolean,
    onCanvasToggle: () -> Unit,
    canvasResolution: Int,
    onCanvasResolutionClick: () -> Unit,
    onRemoveTrackFromPlaylist: (() -> Unit)?,
    onSongRadio: (() -> Unit)?,
    onSleepTimerClick: (() -> Unit)? = null,
    sleepTimer: SleepTimerOption? = null,
    onAlbumRadio: (() -> Unit)?,
    onAddToPlaylistFromAlbum: (() -> Unit)?,
    onAddToPlaylistFromTrack: (() -> Unit)? = null,
    onTrackLikeToggle: ((TrackItem) -> Unit)? = null,
    onAddPlaylistToAnother: (() -> Unit)? = null,
    onPlaylistMoveToFolder: (() -> Unit)? = null,
    canPlaylistMoveToFolder: Boolean = false,
    trackOptionsFromPlayer: Boolean = false,
    playlistIsPrivate: Boolean = false,
    canAdministratePlaylist: Boolean = false,
    onPlaylistPrivacyToggle: (Boolean) -> Unit = {},
) {
    val downloadsContext = LocalContext.current
    TrackOptionsSheet(
        track = selectedTrack,
        isOpen = flags.trackOptions,
        onDismiss = onDismissTrackOptions,
        streamCount = trackPlaysOverride ?: selectedTrack?.plays?.takeIf { it > 0L },
        onAddToQueue = { selectedTrack?.let(onAddToQueue) },
        onPlayNext = onPlayNext?.let { handler -> { selectedTrack?.let(handler) } },
        onOpenQueue = onOpenQueue,
        canAddToQueue = canAddToQueue,
        onViewArtist = onViewArtist,
        onViewAlbum = onViewAlbum,
        onViewShow = onViewShow,
        onViewEpisode = onViewEpisode,
        onShare = { selectedTrack?.uri?.takeIf { it.isNotBlank() }?.let(onShare) },
        onShowCredits = onShowCredits,
        canvasAvailable = canvasAvailable,
        isCanvasEnabled = isCanvasEnabled,
        onCanvasToggle = onCanvasToggle,
        canvasResolution = canvasResolution,
        onCanvasResolutionClick = onCanvasResolutionClick,
        isTasteExcluded = trackTasteExcluded,
        onToggleTasteExclusion = onToggleTasteExclusion,
        onRemoveFromPlaylist = onRemoveTrackFromPlaylist,
        onSaveToggle = onTrackLikeToggle?.let { handler -> { selectedTrack?.let(handler) } },
        onAddToPlaylist = onAddToPlaylistFromTrack,
        onDownload = {
            // The download always rides the YTM catalogue alone, whatever
            // the Source Stream order says; the queue itself skips tracks
            // that already landed.
            selectedTrack?.let { TrackDownloads.enqueue(downloadsContext, it) }
        },
        onSongRadio = onSongRadio,
        onSleepTimerClick = onSleepTimerClick,
        sleepTimer = sleepTimer,
        lyricsUnderCoverAvailable = lyricsUnderCoverAvailable,
        isLyricsUnderCoverEnabled = isLyricsUnderCoverEnabled,
        onLyricsUnderCoverToggle = onLyricsUnderCoverToggle,
        showLyricsCardRow = showLyricsCardRow,
        isLyricsCardEnabled = isLyricsCardEnabled,
        onLyricsCardToggle = onLyricsCardToggle,
        showTranscriptCardRow = showTranscriptCardRow,
        isTranscriptCardEnabled = isTranscriptCardEnabled,
        onTranscriptCardToggle = onTranscriptCardToggle
    )

    EntityOptionsSheet(
        entity = playlistEntity,
        isOpen = flags.playlistOptions,
        onDismiss = onDismissPlaylistOptions,
        canEditPlaylist = playlistEditable,
        onEditPlaylist = onEditPlaylist,
        isSaved = playlistSaved,
        onSaveToggle = onTogglePlaylistSaved,
        canDeletePlaylist = playlistEditable,
        onDeletePlaylist = onDeletePlaylist,
        playlistIsPrivate = playlistIsPrivate,
        canAdministratePlaylist = canAdministratePlaylist,
        onPlaylistPrivacyToggle = onPlaylistPrivacyToggle,
        onAddToPlaylist = onAddPlaylistToAnother?.let { handler ->
            {
                // Only real playlists offer adding their tracks elsewhere.
                if (playlistEntity?.uri?.startsWith("spotify:playlist:") == true) handler()
            }
        },
        canMoveToFolder = canPlaylistMoveToFolder,
        onMoveToFolder = onPlaylistMoveToFolder ?: {},
        onCopyLink = { playlistEntity?.uri?.let(onCopyLink) },
        onShare = { playlistEntity?.uri?.let(onShare) }
    )

    AlbumOptionsSheet(
        title = albumTitle,
        artist = albumArtist,
        coverUrl = albumCoverUrl,
        isOpen = flags.albumOptions,
        onDismiss = onDismissAlbumOptions,
        isSaved = albumSaved == true,
        onAddToLibrary = { onToggleAlbumSaved?.invoke() },
        onGoToArtist = onGoToArtist,
        onAddToPlaylist = onAddToPlaylistFromAlbum,
        onAlbumRadio = onAlbumRadio,
        onShare = { albumUri.takeIf { it.startsWith("spotify:album:") }?.let(onShare) }
    )

    ShowOptionsSheet(
        showName = showName,
        publisher = showPublisher,
        coverUrl = showCoverUrl,
        isOpen = flags.showOptions,
        onDismiss = onDismissShowOptions,
        isFollowing = showFollowing,
        onFollowToggle = onShowFollowToggle,
        onShare = { showUri.takeIf { it.startsWith("spotify:show:") }?.let(onShare) }
    )

    ArtistOptionsSheet(
        artistName = artistName,
        avatarUrl = artistAvatarUrl,
        isOpen = flags.artistOptions,
        onDismiss = onDismissArtistOptions,
        isFollowing = artistFollowing,
        onFollowToggle = onArtistFollowToggle,
        onGoToRadio = onArtistRadio,
        isBanned = artistBanned,
        onDontPlayArtist = onDontPlayArtist,
        avatarLoading = artistAvatarLoading,
        onShare = { artistUri.takeIf { it.startsWith("spotify:artist:") }?.let(onShare) }
    )
}

@Composable
private fun ShellLibrarySheets(
    flags: SheetFlags,
    isFolder: Boolean,
    sortOption: LibrarySortOption,
    sortDirection: SortDirection,
    sleepTimer: SleepTimerOption?,
    sleepTimerEndsAtMs: Long = 0L,
    devices: List<ConnectDevice>,
    connectedDevice: String,
    userQueue: List<TrackItem>,
    queueFromContext: List<TrackItem>,
    toastState: QuackifyToastState? = null,
    queueSourceContext: String,
    currentTrackUri: String,
    currentTrackTitle: String,
    currentTrackArtist: String,
    currentTrackCoverUrl: String?,
    currentTrackIsExplicit: Boolean = false,
    canvasResolution: Int,
    onDismissSort: () -> Unit,
    onDismissCreate: () -> Unit,
    onDismissDevice: () -> Unit,
    onDismissQueue: () -> Unit,
    onDismissSleepTimer: () -> Unit,
    onCanvasResolution: (Int) -> Unit,
    onDismissCanvasResolution: () -> Unit,
    lyricsProviderOrder: List<com.quackify.backend.library.lyrics.LyricsProvider>,
    onLyricsProviderOrder: (List<com.quackify.backend.library.lyrics.LyricsProvider>) -> Unit,
    activeStreamKey: String = "",
    onDismissLyricsProvider: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onCreateFolder: () -> Unit,
    onSortSelected: (LibrarySortOption, SortDirection) -> Unit,
    onSelectDevice: (String) -> Unit,
    onDeviceVisible: (Boolean) -> Unit,
    onQueueTrackSelect: (TrackItem) -> Unit,
    onRemoveFromQueue: (TrackItem) -> Unit,
    onHideRecommendation: (TrackItem) -> Unit = {},
    onReorderQueue: (List<TrackItem>) -> Unit,
    onSleepTimerSelected: (SleepTimerOption) -> Unit,
    isPlaying: Boolean = false,
    shuffleMode: ShuffleMode = ShuffleMode.OFF,
    repeatMode: RepeatMode = RepeatMode.OFF,
    canShuffle: Boolean = true,
    canRepeat: Boolean = true,
    onPlayPauseClick: () -> Unit = {},
    onShuffleClick: () -> Unit = {},
    canSmartShuffle: Boolean = false,
    onSmartShuffleClick: () -> Unit = {},
    onRepeatClick: () -> Unit = {},
    onOpenSleepTimer: () -> Unit = {},
) {
    LibrarySortSheet(
        isOpen = flags.sort,
        currentSort = sortOption,
        currentDirection = sortDirection,
        onSortSelected = onSortSelected,
        onDismiss = onDismissSort
    )

    LibraryCreateSheet(
        isOpen = flags.create,
        onCreatePlaylist = onCreatePlaylist,
        onCreateFolder = onCreateFolder,
        showHeader = !isFolder,
        onDismiss = onDismissCreate
    )

    if (flags.device) {
        LaunchedEffect(Unit) { onDeviceVisible(true) }
        val mapped = devices.map { it.toEncoreDevice() }
        EncoreConnectDeviceSheet(
            onDismissRequest = {
                onDismissDevice()
                onDeviceVisible(false)
            },
            currentDeviceName = connectedDevice,
            currentTrackTitle = currentTrackTitle,
            currentDeviceKind = devices.firstOrNull { it.active }?.kind,
            currentDeviceLocal = devices.firstOrNull { it.active }?.local ?: true,
            devices = mapped,
            onSelectDevice = { device -> onSelectDevice(device.id) }
        )
    }

    if (flags.queue) {
        val queued = userQueue.filter { it.uri.isNotBlank() }
        val upcoming = queueFromContext
            .filter { it.uri.isNotBlank() }
            .filterNot { it.uri == currentTrackUri }
        EncoreQueueSheet(
            currentTrackTitle = currentTrackTitle,
            currentTrackArtist = currentTrackArtist,
            currentTrackCoverUrl = currentTrackCoverUrl,
            currentTrackIsExplicit = currentTrackIsExplicit,
            queueSourceContext = queueSourceContext,
            userQueue = queued,
            nextFromContext = upcoming,
            onDismissRequest = onDismissQueue,
            onTrackSelect = onQueueTrackSelect,
            onRemoveFromQueue = onRemoveFromQueue,
            onHideRecommendation = onHideRecommendation,
            onReorderQueue = onReorderQueue,
            isPlaying = isPlaying,
            shuffleMode = shuffleMode,
            repeatMode = repeatMode,
            canShuffle = canShuffle,
            canRepeat = canRepeat,
            isSleepTimerActive = sleepTimer != null && sleepTimer != SleepTimerOption.Off,
            onPlayPauseClick = onPlayPauseClick,
            onShuffleClick = onShuffleClick,
            canSmartShuffle = canSmartShuffle,
            onSmartShuffleClick = onSmartShuffleClick,
            onRepeatClick = onRepeatClick,
            onSleepTimerClick = {
                onDismissQueue()
                onOpenSleepTimer()
            },
            toastState = toastState
        )
    }

    if (flags.sleepTimer) {
        SleepTimerSheet(
            activeOption = sleepTimer,
            endsAtMs = sleepTimerEndsAtMs,
            onOptionSelected = onSleepTimerSelected,
            onDismiss = onDismissSleepTimer
        )
    }

    if (flags.canvasResolutionSheet) {
        CanvasResolutionSheet(
            selectedHeight = canvasResolution,
            onHeightSelected = onCanvasResolution,
            onDismiss = onDismissCanvasResolution
        )
    }


    if (flags.lyricsProviderSheet) {
        LyricsProviderSheet(
            activeStream = StreamSource.entries.firstOrNull { it.key == activeStreamKey },
            onDismiss = onDismissLyricsProvider
        )
    }
}
