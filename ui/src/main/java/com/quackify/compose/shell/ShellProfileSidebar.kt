package com.quackify.compose.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.quackify.backend.core.auth.EncoreAuth
import com.quackify.compose.R
import com.quackify.compose.components.EncoreProfileAvatar
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.EncoreTheme

@Composable
internal fun ShellProfileSidebar(env: ShellSheetsEnv, onDismiss: () -> Unit) {
    val accountsLocked = EncoreAuth.customSpDc(env.context)
    val textPrimary = EncoreColors.TextPrimary
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f)
                    .heightIn(min = 72.dp)
                    .clickable(enabled = !accountsLocked, role = Role.Button) {
                        onDismiss()
                        env.flags.isAccountsSheetOpen = true
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EncoreProfileAvatar(
                    userDisplayName = env.userDisplayName,
                    avatarUrl = env.userAvatarUrl.ifBlank { null },
                    onClick = null,
                    avatarDescription = null,
                    size = 44.dp,
                    colorHex = env.userColorHex,
                )
                Column {
                    Text(
                        text = env.userDisplayName.ifBlank { stringResource(R.string.profile) },
                        style = EncoreTheme.typography.titleSmall,
                        color = textPrimary,
                    )
                    if (!accountsLocked) {
                        Text(
                            text = stringResource(R.string.switch_account),
                            style = EncoreTheme.typography.bodySmall,
                            color = EncoreColors.TextSecondary,
                        )
                    }
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    painterResource(R.drawable.encore_icon_x_24),
                    contentDescription = stringResource(R.string.close),
                    tint = textPrimary,
                )
            }
        }
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = textPrimary.copy(alpha = 0.12f))

        SidebarItem(R.string.my_profile, R.drawable.encore_icon_user_24) {
            onDismiss()
            env.pushCurrentState()
            env.setCurrentScreen(ShellScreen.PROFILE)
            env.onLoadProfile?.invoke()
        }
        SidebarItem(R.string.notifications, R.drawable.encore_icon_notifications_active_24, env.activityUnread) {
            onDismiss()
            env.navController.openActivity()
            env.onOpenActivity?.invoke()
        }
        SidebarItem(R.string.friend_activity, R.drawable.encore_icon_people_24) {
            onDismiss()
            env.navController.openFriendActivity()
            env.onOpenFriendActivity?.invoke()
        }
        SidebarItem(R.string.whats_new_lowercase, R.drawable.encore_icon_notification_new_24, env.whatsNewUnread) {
            onDismiss()
            env.pushCurrentState()
            env.setCurrentScreen(ShellScreen.NOTIFICATIONS)
        }
        SidebarItem(
            R.string.listening_history_lowercase,
            R.drawable.encore_icon_recently_played_24,
            enabled = !accountsLocked,
        ) {
            onDismiss()
            env.pushCurrentState()
            env.setCurrentScreen(ShellScreen.HISTORY)
            env.onOpenHistory?.invoke()
        }
        SidebarItem(R.string.settings_and_privacy, R.drawable.encore_icon_tune_24) {
            onDismiss()
            env.handleOpenSettings()
        }
    }
}

@Composable
private fun SidebarItem(
    title: Int,
    icon: Int,
    unread: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val tint = if (enabled) EncoreColors.TextPrimary else EncoreColors.TextDisabled
    val unreadLabel = stringResource(R.string.sidebar_unread)
    Row(
        modifier = Modifier.fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { if (unread) stateDescription = unreadLabel }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Text(stringResource(title), Modifier.weight(1f), color = tint, style = EncoreTheme.typography.bodyMedium)
        if (unread) Box(Modifier.size(8.dp).background(EncoreColors.Green, CircleShape))
    }
}
