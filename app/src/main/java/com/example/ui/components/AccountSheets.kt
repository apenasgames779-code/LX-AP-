package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.GoogleAccountProfile
import com.example.auth.LinkedAccountsState
import com.example.auth.SteamAccountProfile
import com.example.auth.SteamPrivacyState
import com.example.auth.SteamVerificationMethod
import com.example.i18n.i18nString
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AccountConnectionsSheet(
    accountsState: LinkedAccountsState,
    isGoogleConfigured: Boolean,
    isGoogleBusy: Boolean,
    isSteamBusy: Boolean,
    onAcceptConsent: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onConnectGoogle: () -> Unit,
    onDisconnectGoogle: () -> Unit,
    onLaunchSteamOpenId: () -> Unit,
    onLookupSteamPublic: (String) -> Unit,
    onDisconnectSteam: () -> Unit,
    onOpenSteamProfile: (String) -> Unit,
    onRevokeAll: () -> Unit,
    onDismiss: () -> Unit
) {
    var showSteamLookupDialog by remember { mutableStateOf(false) }
    var showRevokeConfirm by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasConsent = accountsState.consent.accepted

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NeonPurple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = NeonPurple,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = i18nString(R.string.accounts_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = i18nString(R.string.accounts_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberBlue
                    )
                }
            }

            // Consent & Privacy Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (hasConsent) EmeraldFree.copy(alpha = 0.55f) else AmberExpiring.copy(alpha = 0.65f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (hasConsent) Icons.Rounded.CheckCircle else Icons.Rounded.Policy,
                            contentDescription = null,
                            tint = if (hasConsent) EmeraldFree else AmberExpiring,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = i18nString(
                                if (hasConsent) R.string.accounts_consent_accepted else R.string.accounts_consent_title
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (hasConsent) EmeraldFree else AmberExpiring,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!hasConsent) {
                        Text(
                            text = i18nString(R.string.accounts_consent_required),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenPrivacyPolicy,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_privacy_policy_button")
                        ) {
                            Text(
                                text = i18nString(R.string.accounts_view_policy_btn),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        if (!hasConsent) {
                            Button(
                                onClick = onAcceptConsent,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldFree,
                                    contentColor = ObsidianSurface
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("accept_privacy_consent_button")
                            ) {
                                Text(
                                    text = i18nString(R.string.accounts_consent_accept_btn),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // GOOGLE CARD
            GoogleAccountCard(
                account = accountsState.googleAccount,
                isConfigured = isGoogleConfigured,
                isBusy = isGoogleBusy,
                onConnect = onConnectGoogle,
                onDisconnect = onDisconnectGoogle
            )

            // STEAM CARD
            SteamAccountCard(
                account = accountsState.steamAccount,
                isBusy = isSteamBusy,
                onConnectOpenId = onLaunchSteamOpenId,
                onOpenLookupDialog = { showSteamLookupDialog = true },
                onOpenProfile = onOpenSteamProfile,
                onDisconnect = onDisconnectSteam
            )

            // SECURITY & PRIVACY GUARANTEES
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = CyberBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = i18nString(R.string.accounts_security_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    SecurityBullet(i18nString(R.string.accounts_security_1))
                    SecurityBullet(i18nString(R.string.accounts_security_2))
                    SecurityBullet(i18nString(R.string.accounts_security_3))
                    SecurityBullet(i18nString(R.string.accounts_security_4))
                    SecurityBullet(i18nString(R.string.accounts_security_5))
                }
            }

            if (accountsState.googleAccount != null || accountsState.steamAccount != null || hasConsent) {
                HorizontalDivider(color = ObsidianBorder)
                OutlinedButton(
                    onClick = { showRevokeConfirm = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("revoke_all_accounts_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = PulseRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = i18nString(R.string.accounts_revoke_all_btn),
                        color = PulseRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showSteamLookupDialog) {
        SteamPublicLookupDialog(
            onSubmit = { input ->
                showSteamLookupDialog = false
                onLookupSteamPublic(input)
            },
            onDismiss = { showSteamLookupDialog = false }
        )
    }

    if (showRevokeConfirm) {
        AlertDialog(
            onDismissRequest = { showRevokeConfirm = false },
            containerColor = ObsidianSurface,
            title = { Text(i18nString(R.string.accounts_revoke_confirm_title)) },
            text = {
                Text(
                    text = i18nString(R.string.accounts_revoke_confirm_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRevokeConfirm = false
                        onRevokeAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PulseRed)
                ) {
                    Text(i18nString(R.string.accounts_revoke_confirm_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRevokeConfirm = false }) {
                    Text(i18nString(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoogleAccountCard(
    account: GoogleAccountProfile?,
    isConfigured: Boolean,
    isBusy: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (account != null) CyberBlue.copy(alpha = 0.65f) else ObsidianBorder,
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (account?.photoUrl != null) {
                        SafeAsyncImage(
                            url = account.photoUrl,
                            contentDescription = account.displayName,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .border(1.dp, CyberBlue, CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CyberBlue.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = CyberBlue,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = i18nString(R.string.accounts_google_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = i18nString(R.string.accounts_google_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (account != null) {
                    StatusPill(text = i18nString(R.string.accounts_connected_badge), color = EmeraldFree)
                }
            }

            if (account != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = account.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (account.email.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = account.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberBlue
                            )
                            if (account.emailVerified) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = i18nString(R.string.accounts_google_verified_email),
                                    tint = EmeraldFree,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        account.grantedScopes.forEach { scope ->
                            StatusPill(text = scope, color = CyberBlue)
                        }
                    }
                }
                OutlinedButton(
                    onClick = onDisconnect,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("disconnect_google_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        tint = PulseRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = i18nString(R.string.accounts_google_disconnect_btn),
                        color = PulseRed
                    )
                }
            } else {
                Text(
                    text = i18nString(R.string.accounts_google_scopes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = i18nString(R.string.accounts_google_no_password),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldFree
                )
                if (!isConfigured) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AmberExpiring.copy(alpha = 0.12f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AmberExpiring.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = AmberExpiring,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = i18nString(R.string.accounts_google_not_configured),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
                Button(
                    onClick = onConnect,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = ObsidianSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("connect_google_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ObsidianSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(i18nString(R.string.accounts_connecting), fontWeight = FontWeight.Bold)
                    } else {
                        Text(i18nString(R.string.accounts_google_connect_btn), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SteamAccountCard(
    account: SteamAccountProfile?,
    isBusy: Boolean,
    onConnectOpenId: () -> Unit,
    onOpenLookupDialog: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onDisconnect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (account != null) NeonPurple.copy(alpha = 0.65f) else ObsidianBorder,
                RoundedCornerShape(16.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (account?.avatarUrl != null) {
                        SafeAsyncImage(
                            url = account.avatarUrl,
                            contentDescription = account.personaName,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, NeonPurple, RoundedCornerShape(10.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NeonPurple.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SportsEsports,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = i18nString(R.string.accounts_steam_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = i18nString(R.string.accounts_steam_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (account != null) {
                    val isVerified = account.verificationMethod == SteamVerificationMethod.OPENID_VERIFIED
                    StatusPill(
                        text = i18nString(
                            if (isVerified) R.string.accounts_steam_verified_badge else R.string.accounts_steam_public_badge
                        ),
                        color = if (isVerified) EmeraldFree else AmberExpiring
                    )
                }
            }

            if (account != null) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = account.personaName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = i18nString(R.string.accounts_steam_id_label, account.steamId64),
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonPurple
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (account.privacyState == SteamPrivacyState.PUBLIC) Icons.Rounded.Public else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (account.privacyState == SteamPrivacyState.PUBLIC) EmeraldFree else AmberExpiring,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = i18nString(
                                if (account.privacyState == SteamPrivacyState.PUBLIC) {
                                    R.string.accounts_steam_privacy_public
                                } else {
                                    R.string.accounts_steam_privacy_private
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onOpenProfile(account.profileUrl) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_steam_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = i18nString(R.string.accounts_steam_open_profile),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onDisconnect,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("disconnect_steam_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = i18nString(R.string.accounts_steam_disconnect_btn),
                            tint = PulseRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                Text(
                    text = i18nString(R.string.accounts_steam_no_password),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldFree
                )
                Button(
                    onClick = onConnectOpenId,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("connect_steam_openid_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(i18nString(R.string.accounts_connecting))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = i18nString(R.string.accounts_steam_openid_btn),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenLookupDialog,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("lookup_steam_public_button")
                ) {
                    Text(
                        text = i18nString(R.string.accounts_steam_lookup_btn),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamPublicLookupDialog(
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = {
            Text(i18nString(R.string.accounts_steam_dialog_title), style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = i18nString(R.string.accounts_steam_dialog_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.take(120) },
                    label = { Text(i18nString(R.string.accounts_steam_input_label)) },
                    placeholder = { Text(i18nString(R.string.accounts_steam_input_hint)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ObsidianCard,
                        unfocusedContainerColor = ObsidianCard,
                        focusedBorderColor = NeonPurple,
                        unfocusedBorderColor = ObsidianBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("steam_lookup_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(input) },
                enabled = input.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                modifier = Modifier.testTag("confirm_steam_lookup_button")
            ) {
                Text(i18nString(R.string.accounts_steam_connect_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(i18nString(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicySheet(
    consentAccepted: Boolean,
    onAcceptConsent: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Policy,
                    contentDescription = null,
                    tint = EmeraldFree,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = i18nString(R.string.privacy_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            PolicySection(
                title = i18nString(R.string.privacy_section_data_title),
                body = i18nString(R.string.privacy_section_data_body)
            )
            PolicySection(
                title = i18nString(R.string.privacy_section_never_title),
                body = i18nString(R.string.privacy_section_never_body)
            )
            PolicySection(
                title = i18nString(R.string.privacy_section_storage_title),
                body = i18nString(R.string.privacy_section_storage_body)
            )
            PolicySection(
                title = i18nString(R.string.privacy_section_admin_title),
                body = i18nString(R.string.privacy_section_admin_body)
            )
            if (!consentAccepted) {
                Button(
                    onClick = {
                        onAcceptConsent()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldFree,
                        contentColor = ObsidianSurface
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("privacy_sheet_accept_button")
                ) {
                    Text(i18nString(R.string.privacy_accept_btn), fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(i18nString(R.string.action_close))
                }
            }
        }
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = CyberBlue
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun SecurityBullet(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldFree,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(15.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1
        )
    }
}
