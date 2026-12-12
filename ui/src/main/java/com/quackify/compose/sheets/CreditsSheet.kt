package com.quackify.compose.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quackify.compose.share.Share
import com.quackify.backend.model.CreditPerson
import com.quackify.backend.model.Credits
import com.quackify.compose.theme.EncoreColors
import com.quackify.compose.theme.EncoreSpacers
import com.quackify.compose.theme.EncoreTheme
import androidx.compose.ui.res.stringResource
import com.quackify.compose.R

private const val SpotifySupportUrl = "https://support.spotify.com/contact-spotify-support/"

/** Merges duplicate entries for the same person, joining their roles with " • ". */
private fun List<CreditPerson>.mergedByName(): List<CreditPerson> =
    groupBy { it.name.trim() }
        .filterKeys { it.isNotEmpty() }
        .map { (name, people) ->
            val roles = people
                .map { it.role.trim() }
                .filter { it.isNotBlank() }
                .distinctBy { it.lowercase() }
            val uri = people.firstOrNull { it.uri.startsWith("spotify:artist:") }?.uri
                ?: people.firstOrNull { it.uri.isNotBlank() }?.uri.orEmpty()
            CreditPerson(name = name, role = roles.joinToString(" \u2022 "), uri = uri)
        }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreditsSheet(
    isOpen: Boolean,
    title: String,
    subtitle: String,
    imageUrl: String?,
    credits: Credits?,
    onDismiss: () -> Unit,
    onArtistClick: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val secondary14 = EncoreTheme.typography.bodyMedium.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = EncoreColors.TextSecondary
    )

    EncoreModalBottomSheet(
        onDismissRequest = onDismiss,
        properties = BackNotDismissSheet,
        sheetState = sheetState,
        containerColor = EncoreColors.Card,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(EncoreColors.TextSecondary.copy(alpha = 0.5f))
            )
        },
        modifier = modifier
    ) {
        BackHandler { onDismiss() }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = title,
                    style = EncoreTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = EncoreTheme.typography.bodySmall.copy(color = EncoreColors.TextSecondary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = EncoreColors.Divider, thickness = 1.dp)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                if (credits == null) {
                    Spacer(modifier = Modifier.height(EncoreSpacers.Looser))
                    Text(
                        text = stringResource(R.string.loading_credits),
                        style = EncoreTheme.typography.bodyMedium.copy(color = EncoreColors.TextSecondary)
                    )
                } else if (credits.isEmpty) {
                    Spacer(modifier = Modifier.height(EncoreSpacers.Looser))
                    Text(
                        text = stringResource(R.string.no_credits_for_this_track),
                        style = EncoreTheme.typography.bodyMedium.copy(color = EncoreColors.TextSecondary)
                    )
                } else {
                    credits.groups.forEach { group ->
                        Spacer(modifier = Modifier.height(EncoreSpacers.Looser))
                        Text(
                            text = group.name,
                            style = EncoreTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(EncoreSpacers.Tighter2))
                        group.people.mergedByName().forEach { person ->
                            val opens = person.uri.startsWith("spotify:artist:")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .then(
                                        if (opens) {
                                            Modifier.clickable(role = Role.Button, onClickLabel = stringResource(R.string.open_artist)) { onArtistClick(person.uri, person.name) }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = person.name,
                                        style = EncoreTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (person.role.isNotBlank()) {
                                        Text(
                                            text = person.role,
                                            style = secondary14,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (opens) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.encore_icon_chevron_right_24),
                                        contentDescription = null,
                                        tint = EncoreColors.TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (credits.sources.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(EncoreSpacers.Looser))
                        HorizontalDivider(color = EncoreColors.Divider, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(EncoreSpacers.Base))
                        Text(
                            text = stringResource(R.string.sources),
                            style = EncoreTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(EncoreSpacers.Tighter2))
                        credits.sources.forEach { source ->
                            Text(
                                text = source,
                                style = EncoreTheme.typography.bodyMedium.copy(color = EncoreColors.TextSecondary),
                                modifier = Modifier.padding(vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(EncoreSpacers.Base))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                OutlinedButton(
                    onClick = { Share.openUrl(context, SpotifySupportUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, EncoreColors.Divider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EncoreColors.TextPrimary)
                ) {
                    Text(text = stringResource(R.string.report_credit_error))
                }
            }
        }
    }
}
