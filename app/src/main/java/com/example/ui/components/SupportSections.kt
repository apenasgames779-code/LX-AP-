package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.LocalAppLanguage
import com.example.i18n.i18nString
import com.example.support.ActivePixCharge
import com.example.support.BackendCapabilities
import com.example.support.ConfirmedContribution
import com.example.support.LivePixConstants
import com.example.support.PaymentStatus
import com.example.support.SupportType
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed
import com.example.ui.theme.SupporterGold
import com.example.ui.theme.SupporterGoldContainer
import com.example.ui.theme.SupporterGoldLight
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportQrCodeCard(
    activeCharge: ActivePixCharge?,
    isBusy: Boolean,
    capabilities: BackendCapabilities,
    onCopyPayload: (String) -> Unit,
    onShareOfficialLink: () -> Unit,
    onOpenLivePix: () -> Unit,
    onCheckStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDynamicPix = activeCharge != null && activeCharge.pixCopyPaste.isNotBlank()
    val qrContent = if (isDynamicPix) activeCharge!!.pixCopyPaste else LivePixConstants.OFFICIAL_SUPPORT_URL

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard,
        modifier = modifier
            .border(
                1.5.dp,
                Brush.linearGradient(
                    listOf(SupporterGold.copy(alpha = 0.65f), NeonPurple.copy(alpha = 0.65f))
                ),
                RoundedCornerShape(20.dp)
            )
            .testTag("support_qr_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = null,
                    tint = SupporterGoldLight,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = i18nString(
                            if (isDynamicPix) R.string.support_qr_dynamic_title
                            else R.string.support_qr_official_title
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = i18nString(
                            if (isDynamicPix) R.string.support_qr_dynamic_sub
                            else R.string.support_qr_official_sub
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Honest status pill
            val statusColor = when {
                activeCharge?.status == PaymentStatus.CONFIRMED -> EmeraldFree
                activeCharge?.status == PaymentStatus.PENDING -> AmberExpiring
                activeCharge?.status == PaymentStatus.EXPIRED ||
                    activeCharge?.status == PaymentStatus.CANCELLED -> PulseRed
                capabilities.reachable -> EmeraldFree
                else -> AmberExpiring
            }
            val statusLabel = when {
                activeCharge != null -> i18nString(activeCharge.status.labelRes)
                capabilities.reachable -> i18nString(R.string.support_backend_connected)
                else -> i18nString(R.string.support_backend_offline)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusColor.copy(alpha = 0.14f),
                modifier = Modifier.border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    textAlign = TextAlign.Center
                )
            }

            AnimatedContent(
                targetState = qrContent,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "qrContent"
            ) { payload ->
                ScannableQrCode(
                    content = payload,
                    contentDescriptionText = i18nString(R.string.support_qr_official_title),
                    size = 188.dp,
                    borderColor = if (isDynamicPix) EmeraldFree else SupporterGold
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onCopyPayload(qrContent) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDynamicPix) EmeraldFree else SupporterGold,
                        contentColor = ObsidianSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("support_qr_copy_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = i18nString(
                            if (isDynamicPix) R.string.support_qr_copy_pix
                            else R.string.support_copy_link
                        ),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOpenLivePix,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("support_qr_open_button")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = i18nString(R.string.support_qr_open_livepix),
                        color = NeonPurple,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onShareOfficialLink,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = i18nString(R.string.action_share),
                        tint = SupporterGoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (activeCharge != null && activeCharge.status == PaymentStatus.PENDING) {
                OutlinedButton(
                    onClick = { onCheckStatus(activeCharge.chargeId) },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("support_check_status_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = SupporterGoldLight
                        )
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = SupporterGoldLight, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = i18nString(R.string.support_check_status_btn),
                        color = SupporterGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = i18nString(R.string.support_qr_disclaimer),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SupportBenefitStatusCard(
    contributions: List<ConfirmedContribution>,
    isBusy: Boolean,
    onRenew: () -> Unit,
    onCancelRecurring: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlan = contributions.firstOrNull {
        it.status == PaymentStatus.CONFIRMED &&
            (it.expiresAtMillis == null || it.expiresAtMillis > System.currentTimeMillis())
    }
    val lang = LocalAppLanguage.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = modifier
            .border(
                1.dp,
                if (activePlan != null) SupporterGold.copy(alpha = 0.6f) else ObsidianBorder,
                RoundedCornerShape(16.dp)
            )
            .testTag("support_benefit_status_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = if (activePlan != null) SupporterGoldLight else NeonPurple,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = i18nString(R.string.support_validity_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (activePlan == null) {
                Text(
                    text = i18nString(R.string.support_validity_none),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SupporterShieldEmblem(tier = activePlan.tier, size = 38.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePlan.planName.ifBlank { i18nString(activePlan.tier.labelRes) },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SupporterGoldLight
                        )
                        val expiryText = activePlan.expiresAtMillis?.let { ts ->
                            val formatted = DateFormat.getDateInstance(DateFormat.MEDIUM, lang.javaLocale).format(Date(ts))
                            i18nString(R.string.support_validity_until, formatted)
                        } ?: i18nString(R.string.support_type_one_time)
                        Text(
                            text = expiryText,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldFree
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activePlan.canRenew) {
                        OutlinedButton(
                            onClick = onRenew,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(i18nString(R.string.support_renew_btn), color = SupporterGoldLight)
                        }
                    }
                    if (activePlan.supportType == SupportType.RECURRING &&
                        activePlan.canCancelRecurring &&
                        !activePlan.subscriptionId.isNullOrBlank()
                    ) {
                        OutlinedButton(
                            onClick = { onCancelRecurring(activePlan.subscriptionId) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, tint = PulseRed, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(i18nString(R.string.support_cancel_recurring_btn), color = PulseRed, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportHistoryCard(
    contributions: List<ConfirmedContribution>,
    isSyncing: Boolean,
    capabilities: BackendCapabilities,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = modifier
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
            .testTag("support_history_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = SupporterGoldLight,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = i18nString(R.string.support_history_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = i18nString(R.string.support_history_privacy_sub),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldFree
                        )
                    }
                }
                if (capabilities.configured) {
                    OutlinedButton(
                        onClick = onRefresh,
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = SupporterGoldLight)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = i18nString(R.string.action_refresh), tint = SupporterGoldLight, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (contributions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurface)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = i18nString(
                            if (capabilities.configured) R.string.support_history_empty_title
                            else R.string.support_history_no_backend_title
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = i18nString(
                            if (capabilities.configured) R.string.support_history_empty_desc
                            else R.string.support_history_no_backend_desc
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                contributions.forEach { item ->
                    val statusColor = when (item.status) {
                        PaymentStatus.CONFIRMED -> EmeraldFree
                        PaymentStatus.PENDING -> AmberExpiring
                        PaymentStatus.EXPIRED, PaymentStatus.CANCELLED -> PulseRed
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SupporterShieldEmblem(tier = item.tier, size = 32.dp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = item.supporterAlias.ifBlank {
                                        item.planName.ifBlank { i18nString(item.tier.labelRes) }
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val dateStr = if (item.confirmedAtMillis > 0L) {
                                    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, lang.javaLocale)
                                        .format(Date(item.confirmedAtMillis))
                                } else ""
                                Text(
                                    text = listOfNotNull(
                                        i18nString(item.supportType.labelRes),
                                        dateStr.takeIf { it.isNotBlank() }
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                item.amountLabelIfAuthorized?.let { amt ->
                                    Text(
                                        text = amt,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SupporterGoldLight
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = statusColor.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = i18nString(item.status.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportTransparencyAndRefundCard(
    onOpenLivePixSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var refundExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = CyberBlue,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = i18nString(R.string.support_security_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            CompactSecurityRow(i18nString(R.string.support_security_1))
            CompactSecurityRow(i18nString(R.string.support_security_2))
            CompactSecurityRow(i18nString(R.string.support_security_3))
            CompactSecurityRow(i18nString(R.string.support_security_4))
            CompactSecurityRow(i18nString(R.string.support_security_no_values))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SupporterGoldContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SupporterGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = SupporterGoldLight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = i18nString(R.string.support_webhook_info),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f)
                    )
                }
            }

            HorizontalDivider(color = ObsidianBorder)

            // Expandable Refund & Support Policy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { refundExpanded = !refundExpanded }
                    .padding(vertical = 8.dp)
                    .testTag("support_refund_policy_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Policy, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                    Text(
                        text = i18nString(R.string.support_refund_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Icon(
                    imageVector = if (refundExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = NeonPurple
                )
            }

            AnimatedVisibility(
                visible = refundExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = i18nString(R.string.support_refund_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onOpenLivePixSupport,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = SupporterGoldLight, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = i18nString(R.string.support_refund_portal_btn),
                            color = SupporterGoldLight,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSecurityRow(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = EmeraldFree,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SupportImpactRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            R.string.support_impact_servers,
            R.string.support_impact_free_games,
            R.string.support_impact_lives
        ).forEach { labelRes ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, NeonPurple.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SupporterGoldLight,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = i18nString(labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
