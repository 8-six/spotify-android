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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.sp
import com.quackify.backend.core.auth.EncoreAuth
import com.quackify.compose.R
import com.quackify.compose.components.EncoreProfileAvatar
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.EncoreTheme

/** Spotify Premium's lilac pill; no Encore token carries it yet. */
private val PremiumLilac = Color(0xFFC9B8F2)

@Composable
internal fun ShellProfileSidebar(env: ShellSheetsEnv, onDismiss: () -> Unit) {
    val accountsLocked = EncoreAuth.customSpDc(env.context)
    // The stored account product, when the session saved one: the badge
    // only shows a plan the device already knows.
    val planName = EncoreAuth.account(env.context)?.product
        ?.takeIf { it.isNotBlank() }
        ?.replaceFirstChar { it.uppercase() }
    val textPrimary = EncoreColors.TextPrimary
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(EncoreColors.CardElevated)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = 72.dp)
                    .clickable(role = Role.Button) {
                        onDismiss()
                        env.pushCurrentState()
                        env.setCurrentScreen(ShellScreen.PROFILE)
                        env.onLoadProfile?.invoke()
                    }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EncoreProfileAvatar(
                    userDisplayName = env.userDisplayName,
                    avatarUrl = env.userAvatarUrl.ifBlank { null },
                    onClick = null,
                    avatarDescription = null,
                    size = 52.dp,
                    colorHex = env.userColorHex,
                )
                Column {
                    Text(
                        text = env.userDisplayName.ifBlank { stringResource(R.string.profile) },
                        style = EncoreTheme.typography.titleMedium,
                        color = textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.view_profile),
                        style = EncoreTheme.typography.bodySmall,
                        color = EncoreColors.TextSecondary,
                    )
                }
            }
            if (!accountsLocked) {
                HorizontalDivider(color = textPrimary.copy(alpha = 0.12f))
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable(role = Role.Button) {
                            onDismiss()
                            env.flags.isAccountsSheetOpen = true
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(32.dp).background(textPrimary.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(R.drawable.encore_icon_plus_24),
                            contentDescription = null,
                            tint = EncoreColors.TextSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.add_account),
                            style = EncoreTheme.typography.bodyMedium,
                            color = textPrimary,
                        )
                        Text(
                            text = stringResource(R.string.add_account_subtitle),
                            style = EncoreTheme.typography.bodySmall,
                            color = EncoreColors.TextSecondary,
                        )
                    }
                }
            }
        }

        // No standalone premium or stats destination exists: the plan
        // lives in Settings' account section, and the stats live inside
        // History (Recentes below), so only the premium row opens one.
        SidebarItem(
            R.string.your_premium,
            R.drawable.encore_icon_spotify_24,
            badgeText = planName,
            iconTint = Color.Unspecified,
        ) {
            onDismiss()
            env.handleOpenSettings()
        }
        SidebarItem(
            R.string.recents,
            R.drawable.encore_icon_time_24,
            enabled = !accountsLocked,
        ) {
            onDismiss()
            env.pushCurrentState()
            env.setCurrentScreen(ShellScreen.HISTORY)
            env.onOpenHistory?.invoke()
        }
        // Notifications (the activity feed) and What's new (new releases)
        // are different screens with different feeds, so both rows stay.
        SidebarItem(R.string.notifications, R.drawable.encore_icon_notifications_active_24, env.activityUnread) {
            onDismiss()
            env.navController.openActivity()
            env.onOpenActivity?.invoke()
        }
        SidebarItem(R.string.whats_new_lowercase, R.drawable.encore_icon_notification_new_24, env.whatsNewUnread) {
            onDismiss()
            env.pushCurrentState()
            env.setCurrentScreen(ShellScreen.NOTIFICATIONS)
        }
        SidebarItem(R.string.friend_activity, R.drawable.encore_icon_people_24) {
            onDismiss()
            env.navController.openFriendActivity()
            env.onOpenFriendActivity?.invoke()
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
    badgeText: String? = null,
    iconTint: Color? = null,
    onClick: () -> Unit,
) {
    val tint = iconTint ?: if (enabled) EncoreColors.TextPrimary else EncoreColors.TextDisabled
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
        if (!badgeText.isNullOrBlank()) {
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(PremiumLilac)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    style = EncoreTheme.typography.bodySmallBold.copy(fontSize = 11.sp),
                    color = Color.Black,
                )
            }
        }
        if (unread) Box(Modifier.size(8.dp).background(EncoreColors.Green, CircleShape))
    }
}
