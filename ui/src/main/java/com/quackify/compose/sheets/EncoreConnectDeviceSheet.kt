package com.quackify.compose.sheets

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quackify.compose.R
import com.quackify.backend.model.ConnectDevice
import com.quackify.backend.model.DeviceKind
import com.quackify.compose.components.EncoreIconButton
import com.quackify.compose.components.EncorePlayIndicator
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.EncoreAnimation
import com.quackify.compose.theme.EncoreCornerRadii
import com.quackify.compose.theme.EncoreSpacers
import com.quackify.compose.theme.EncoreAppTheme
import com.quackify.compose.theme.EncoreTheme
import com.quackify.compose.theme.rememberAnimationsEnabled
import androidx.compose.ui.res.stringResource

enum class DeviceType {
    PHONE,
    SPEAKER,
    COMPUTER,
    CAST,
    CAR,
    HEADPHONES,
    TV
}

data class EncoreDevice(
    val id: String,
    val name: String,
    val type: DeviceType,
    val isCurrent: Boolean = false,
    val protocol: String = "",
    val local: Boolean = false,
    /** True for a device only the local network browse can see. */
    val lan: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncoreConnectDeviceSheet(
    onDismissRequest: () -> Unit,
    currentDeviceName: String,
    currentTrackTitle: String,
    currentDeviceKind: DeviceKind?,
    currentDeviceLocal: Boolean,
    onSelectDevice: (EncoreDevice) -> Unit,
    devices: List<EncoreDevice> = emptyList(),
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val context = LocalContext.current
    // The bluetooth row must answer a device as it arrives or leaves, not the
    // moment the sheet happened to open: a plain remember froze the status
    // for the sheet's whole life, so the row only refreshed on reopen. An
    // AudioDeviceCallback keeps the state current while the sheet is open and
    // unregisters itself with it.
    val bluetoothStatusState = remember {
        mutableStateOf(BluetoothAudio.connectedStatus(context))
    }
    DisposableEffect(context) {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val watcher = object : AudioDeviceCallback() {
            private fun refresh() {
                bluetoothStatusState.value = BluetoothAudio.connectedStatus(context)
            }
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) = refresh()
            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) = refresh()
        }
        audioManager?.registerAudioDeviceCallback(watcher, Handler(Looper.getMainLooper()))
        onDispose { audioManager?.unregisterAudioDeviceCallback(watcher) }
    }
    val bluetoothStatus = bluetoothStatusState.value
    var showBluetoothStatus by remember { mutableStateOf(false) }
    val animationsEnabled = rememberAnimationsEnabled()

    EncoreModalBottomSheet(
        onDismissRequest = onDismissRequest,
        properties = BackNotDismissSheet,
        sheetState = sheetState,
        containerColor = EncoreColors.Sheet,
        contentColor = EncoreColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = modifier
    ) {
        BackHandler {
            if (showBluetoothStatus) showBluetoothStatus = false else onDismissRequest()
        }
        // The status page swaps in with the same rhythm as the sheet itself:
        // it rises from the bottom edge like a nested sheet and retracts the
        // same way on back, instead of appearing in one frame.
        AnimatedContent(
            targetState = if (showBluetoothStatus) bluetoothStatus else null,
            transitionSpec = {
                if (!animationsEnabled) {
                    fadeIn(tween(150)) togetherWith fadeOut(tween(150))
                } else if (targetState != null) {
                    (slideInVertically(
                        tween(EncoreAnimation.ScreenEnterDuration, easing = EncoreAnimation.BoxInterpolator)
                    ) { it } + fadeIn(tween(EncoreAnimation.ScreenEnterDuration))) togetherWith
                        (slideOutVertically(
                            tween(EncoreAnimation.ScreenExitDuration, easing = EncoreAnimation.BoxInterpolator)
                        ) { -it / 5 } + fadeOut(tween(EncoreAnimation.ScreenExitDuration)))
                } else {
                    (slideInVertically(
                        tween(EncoreAnimation.ScreenEnterDuration, easing = EncoreAnimation.BoxInterpolator)
                    ) { -it / 5 } + fadeIn(tween(EncoreAnimation.ScreenEnterDuration))) togetherWith
                        (slideOutVertically(
                            tween(EncoreAnimation.ScreenExitDuration, easing = EncoreAnimation.BoxInterpolator)
                        ) { it } + fadeOut(tween(EncoreAnimation.ScreenExitDuration)))
                }
            },
            label = "bluetoothStatusPage"
        ) { page ->
            if (page != null) {
                BluetoothAudioStatusPage(
                    status = page,
                    onBack = { showBluetoothStatus = false }
                )
                return@AnimatedContent
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(vertical = EncoreSpacers.Base)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = EncoreSpacers.Base),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.listening_on),
                        style = EncoreTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    EncoreIconButton(
                        iconRes = R.drawable.encore_icon_x_24,
                        contentDescription = stringResource(R.string.close),
                        onClick = onDismissRequest,
                        tint = EncoreColors.TextPrimary,
                        size = 48.dp,
                        iconSize = 20.dp
                    )
                }

                Spacer(modifier = Modifier.height(EncoreSpacers.Base))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = EncoreSpacers.Base)
                        .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
                        .background(EncoreColors.Card)
                        .semantics { selected = true }
                        .padding(EncoreSpacers.Base),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentDeviceName.ifBlank { stringResource(R.string.this_phone) },
                            style = EncoreTheme.typography.bodyMediumBold.copy(color = EncoreColors.TextPrimary)
                        )
                        if (currentTrackTitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EncorePlayIndicator(
                                    isPlaying = true,
                                    color = EncoreColors.Green,
                                    size = 12.dp
                                )
                                Spacer(modifier = Modifier.width(EncoreSpacers.Tighter4))
                                Text(
                                    text = stringResource(
                                        R.string.track_on_device,
                                        currentTrackTitle,
                                        if (currentDeviceLocal || currentDeviceName.isBlank()) {
                                            stringResource(R.string.this_phone)
                                        } else {
                                            currentDeviceName
                                        },
                                    ),
                                    style = EncoreTheme.typography.marginal.copy(color = EncoreColors.TextSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(EncoreSpacers.Base))

                    Icon(
                        painter = painterResource(id = currentDeviceIconRes(currentDeviceKind, currentDeviceLocal)),
                        contentDescription = stringResource(R.string.active_device),
                        tint = EncoreColors.TextPrimary,
                        modifier = Modifier.size(36.dp)
                    )

                    Spacer(modifier = Modifier.width(EncoreSpacers.Base))

                    Icon(
                        painter = painterResource(id = R.drawable.encore_icon_check_24),
                        contentDescription = null,
                        tint = EncoreColors.Green,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (bluetoothStatus != null) {
                    Spacer(modifier = Modifier.height(EncoreSpacers.Base))
                    BluetoothStatusRow(
                        status = bluetoothStatus,
                        onClick = { showBluetoothStatus = true }
                    )
                }

                Spacer(modifier = Modifier.height(EncoreSpacers.Looser2))

                Text(
                    text = stringResource(R.string.select_another_device),
                    style = EncoreTheme.typography.bodySmallBold.copy(color = EncoreColors.TextSecondary),
                    modifier = Modifier.padding(horizontal = EncoreSpacers.Base)
                )

                Spacer(modifier = Modifier.height(EncoreSpacers.Tighter2))

                val playingRemote = devices.any { it.isCurrent && !it.local }
                val otherDevices = devices.filter { !it.isCurrent && (!it.local || playingRemote) }
                if (otherDevices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = EncoreSpacers.Base)
                            .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
                            .background(EncoreColors.Card)
                            .padding(EncoreSpacers.Base),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.connect_no_devices),
                            style = EncoreTheme.typography.bodyMedium.copy(color = EncoreColors.TextSecondary),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = LocalConfiguration.current.screenHeightDp.dp * 0.85f)
                    ) {
                        items(
                            otherDevices,
                            key = { it.id }
                        ) { device ->
                            DeviceRow(
                                device = device,
                                onClick = { onSelectDevice(device) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(EncoreSpacers.Base))

                // No Jam backend exists in this codebase, so the official
                // two-button row collapses to the Bluetooth door alone; the
                // status row above stays, keeping the tech-detail page
                // reachable.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = EncoreSpacers.Base)
                        .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
                        .background(EncoreColors.Card)
                        .clickable(role = Role.Button) {
                            onDismissRequest()
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        }
                        .heightIn(min = 48.dp)
                        .padding(EncoreSpacers.Base),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.encore_icon_bluetooth_24),
                        contentDescription = null,
                        tint = EncoreColors.Green,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(EncoreSpacers.Base))
                    Text(
                        text = stringResource(R.string.find_bluetooth_devices),
                        style = EncoreTheme.typography.bodyMediumBold.copy(color = EncoreColors.TextPrimary)
                    )
                }
            }
        }
    }
}

@Composable
private fun BluetoothStatusRow(
    status: BluetoothAudioStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = EncoreSpacers.Base)
            .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
            .background(EncoreColors.Card)
            .clickable(onClick = onClick)
            .padding(EncoreSpacers.Base),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.encore_icon_bluetooth_24),
            contentDescription = null,
            tint = EncoreColors.Green,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(EncoreSpacers.Base))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.bluetooth_connection_status),
                style = EncoreTheme.typography.bodyMediumBold.copy(color = EncoreColors.TextPrimary)
            )
            if (status.name.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = status.name,
                    style = EncoreTheme.typography.marginal.copy(color = EncoreColors.TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            painter = painterResource(id = R.drawable.encore_icon_chevron_right_24),
            contentDescription = stringResource(R.string.bluetooth_connection_status),
            tint = EncoreColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun BluetoothAudioStatusPage(
    status: BluetoothAudioStatus,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(vertical = EncoreSpacers.Base)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EncoreSpacers.Base),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EncoreIconButton(
                iconRes = R.drawable.encore_icon_arrow_left_24,
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
                tint = EncoreColors.TextPrimary,
                size = 48.dp,
                iconSize = 20.dp
            )
            Spacer(modifier = Modifier.width(EncoreSpacers.Base))
            Text(
                text = stringResource(R.string.bluetooth_connection_status),
                style = EncoreTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(modifier = Modifier.height(EncoreSpacers.Looser2))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EncoreSpacers.Base)
                .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
                .background(EncoreColors.Card)
                .padding(EncoreSpacers.Base),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.encore_icon_bluetooth_24),
                contentDescription = null,
                tint = EncoreColors.Green,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(EncoreSpacers.Base))

            Column {
                Text(
                    text = status.name.ifBlank { stringResource(R.string.bluetooth_audio_device) },
                    style = EncoreTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EncorePlayIndicator(
                        isPlaying = true,
                        color = EncoreColors.Green,
                        size = 12.dp
                    )
                    Spacer(modifier = Modifier.width(EncoreSpacers.Tighter4))
                    Text(
                        text = stringResource(R.string.bluetooth_connected),
                        style = EncoreTheme.typography.marginal.copy(color = EncoreColors.TextSecondary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(EncoreSpacers.Base))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = EncoreSpacers.Base)
                .clip(RoundedCornerShape(EncoreCornerRadii.Larger2))
                .background(EncoreColors.Card)
                .padding(EncoreSpacers.Base)
        ) {
            val detailRows = listOfNotNull(
                stringResource(R.string.bluetooth_detail_connection) to status.transport,
                status.address.takeIf { it.isNotBlank() }
                    ?.let { stringResource(R.string.bluetooth_detail_address) to it },
                status.sampleRates.takeIf { it.isNotEmpty() }
                    ?.let {
                        stringResource(R.string.bluetooth_detail_sample_rate) to
                            it.joinToString(", ") { sampleRateLabel(it) }
                    },
                status.channelCounts.takeIf { it.isNotEmpty() }
                    ?.let {
                        stringResource(R.string.bluetooth_detail_channels) to
                            it.joinToString(", ") { channelCountLabel(it) }
                    },
                status.formats.takeIf { it.isNotEmpty() }
                    ?.let { stringResource(R.string.bluetooth_detail_format) to it.joinToString(", ") },
            )
            detailRows.forEachIndexed { index, (label, value) ->
                if (index > 0) {
                    HorizontalDivider(
                        color = EncoreColors.Divider,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                BluetoothDetailRow(label = label, value = value)
            }
        }
    }
}

@Composable
private fun BluetoothDetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = EncoreTheme.typography.marginal.copy(color = EncoreColors.TextSecondary)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = EncoreTheme.typography.bodyMedium.copy(color = EncoreColors.TextPrimary)
        )
    }
}

private fun sampleRateLabel(hz: Int): String = when {
    hz >= 1000 -> if (hz % 1000 == 0) "${hz / 1000} kHz" else "%.1f kHz".format(hz / 1000f)
    else -> "$hz Hz"
}

private fun channelCountLabel(count: Int): String = when (count) {
    1 -> "Mono"
    2 -> "Stereo"
    else -> "$count"
}

@Composable
private fun DeviceRow(
    device: EncoreDevice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconRes = when (device.type) {
        DeviceType.PHONE -> R.drawable.encore_icon_device_mobile_24
        DeviceType.SPEAKER -> R.drawable.encore_icon_device_speaker_24
        DeviceType.COMPUTER -> R.drawable.encore_icon_devices_24
        DeviceType.CAST -> R.drawable.encore_icon_chromecast_disconnected_24
        DeviceType.CAR -> R.drawable.encore_icon_device_car_24
        DeviceType.HEADPHONES -> R.drawable.encore_icon_device_headphones_24
        DeviceType.TV -> R.drawable.encore_icon_device_tv_24
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = EncoreSpacers.Base, vertical = EncoreSpacers.Tighter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = device.name,
            tint = EncoreColors.TextSecondary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(EncoreSpacers.Base))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                style = EncoreTheme.typography.bodyMediumBold.copy(color = EncoreColors.TextPrimary)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = device.protocol.ifBlank { stringResource(R.string.connect) },
                style = EncoreTheme.typography.marginal.copy(color = EncoreColors.TextSecondary)
            )
        }
    }
}

@Composable
fun ConnectDevice.toEncoreDevice(): EncoreDevice = EncoreDevice(
    id = id,
    name = if (local) stringResource(R.string.this_phone) else name.ifBlank { stringResource(R.string.unknown_device) },
    type = when (kind) {
        DeviceKind.PHONE, DeviceKind.TABLET -> DeviceType.PHONE
        DeviceKind.HEADPHONES -> DeviceType.HEADPHONES
        DeviceKind.COMPUTER, DeviceKind.CONSOLE -> DeviceType.COMPUTER
        DeviceKind.SPEAKER -> DeviceType.SPEAKER
        DeviceKind.TV, DeviceKind.RECEIVER, DeviceKind.STICK,
        DeviceKind.DONGLE -> DeviceType.TV
        DeviceKind.CAR -> DeviceType.CAR
        DeviceKind.CAST -> DeviceType.CAST
        DeviceKind.UNKNOWN -> DeviceType.COMPUTER
    },
    isCurrent = active,
    protocol = brand,
    local = local,
    lan = lan
)

private fun currentDeviceIconRes(kind: DeviceKind?, isLocal: Boolean): Int = when {
    isLocal -> R.drawable.encore_icon_device_mobile_24
    else -> DeviceIcons.of(kind)
}
