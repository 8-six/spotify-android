package com.quackify.compose.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.quackify.compose.R
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.EncoreAppTheme
import com.quackify.compose.theme.EncoreTheme
import androidx.compose.ui.res.stringResource

/**
 * A floating card above the tab bar, as in the official app. From the root
 * library it offers Playlist and Folder; inside a folder, Playlist only.
 */
@Composable
fun LibraryCreateSheet(
    isOpen: Boolean,
    onCreatePlaylist: () -> Unit,
    onCreateFolder: () -> Unit = {},
    showHeader: Boolean = true,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isOpen) return

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(interactionSource = null, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .padding(start = 24.dp, end = 24.dp, bottom = 96.dp)
                    .navigationBarsPadding()
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(EncoreColors.Card)
                    .clickable(interactionSource = null, indication = null, onClick = {})
                    .padding(vertical = 8.dp, horizontal = 16.dp)
            ) {
                CreateOptionItem(
                    title = stringResource(R.string.playlist),
                    subtitle = stringResource(R.string.create_a_playlist_with_songs_or_episodes),
                    iconRes = R.drawable.encore_icon_playlist_24,
                    onClick = {
                        onDismiss()
                        onCreatePlaylist()
                    }
                )

                if (showHeader) {
                    CreateOptionItem(
                        title = stringResource(R.string.folder),
                        subtitle = stringResource(R.string.organize_your_playlists),
                        iconRes = R.drawable.encore_icon_folder_24,
                        onClick = {
                            onDismiss()
                            onCreateFolder()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateOptionItem(
    title: String,
    subtitle: String,
    iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF383838)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = EncoreTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = EncoreTheme.typography.bodySmall.copy(
                    color = EncoreColors.TextSecondary,
                    fontSize = 13.sp
                )
            )
        }
    }
}
