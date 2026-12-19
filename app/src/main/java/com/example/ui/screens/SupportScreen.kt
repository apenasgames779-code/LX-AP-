package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.i18nString
import com.example.support.ActivePixCharge
import com.example.support.AuthorizedSupporter
import com.example.support.BackendCapabilities
import com.example.support.ConfirmedContribution
import com.example.support.LivePixConstants
import com.example.support.SupportConfigState
import com.example.support.SupportPlanConfig
import com.example.support.SupportType
import com.example.support.SupporterTier
import com.example.ui.components.LivePulseDot
import com.example.ui.components.SupportBenefitStatusCard
import com.example.ui.components.SupportHistoryCard
import com.example.ui.components.SupportImpactRow
import com.example.ui.components.SupportQrCodeCard
import com.example.ui.components.SupportTransparencyAndRefundCard
import com.example.ui.components.SupporterBadgeChip
import com.example.ui.components.SupporterShieldEmblem
import com.example.ui.components.supporterTierPalette
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed
import com.example.ui.theme.SupporterGold
import com.example.ui.theme.SupporterGoldLight

@Composable
fun SupportScreen(
    config: SupportConfigState,
    capabilities: BackendCapabilities,
    activePixCharge: ActivePixCharge?,
    confirmedHistory: List<ConfirmedContribution>,
    isSupportBusy: Boolean,
    onBack: () -> Unit,
    onSupportNow: () -> Unit,
    onSelectPlanSupport: (SupportPlanConfig) -> Unit,
    onCopyPayload: (String) -> Unit,
    onShareOfficialLink: () -> Unit,
    onCheckChargeStatus: (String) -> Unit,
    onRefreshHistory: () -> Unit,
    onCancelRecurring: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlans = config.activePlans()
    val authorizedSupporters = config.supporters.filter { it.publicConsentGranted }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .testTag("support_screen")
    ) {
        // Dedicated adaptive header with purple + gold styling
        Surface(color = ObsidianSurface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("support_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = i18nString(R.string.action_close),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = i18nString(R.string.support_screen_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            brush = Brush.horizontalGradient(listOf(NeonPurple, SupporterGoldLight))
                        ),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = i18nString(R.string.support_screen_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = SupporterGoldLight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onOpenAdmin,
                    modifier = Modifier.testTag("support_admin_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = i18nString(R.string.support_admin_title),
                        tint = SupporterGoldLight
                    )
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWide = maxWidth >= 600.dp

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1080.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Hero Card + Impact Pills
                item {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = visible,
                        enter = fadeIn() + slideInVertically { it / 6 }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SupportHeroCard(
                                isWide = isWide,
                                onSupportNow = onSupportNow,
                                onCopyOfficialLink = { onCopyPayload(LivePixConstants.OFFICIAL_SUPPORT_URL) }
                            )
                            SupportImpactRow()
                        }
                    }
                }

                // 2. Integrated PIX QR Code & Benefit Status/Validity
                item {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            SupportQrCodeCard(
                                activeCharge = activePixCharge,
                                isBusy = isSupportBusy,
                                capabilities = capabilities,
                                onCopyPayload = onCopyPayload,
                                onShareOfficialLink = onShareOfficialLink,
                                onOpenLivePix = onSupportNow,
                                onCheckStatus = onCheckChargeStatus,
                                modifier = Modifier.weight(1.05f)
                            )
                            Column(
                                modifier = Modifier.weight(0.95f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                BadgesShowcaseCard()
                                SupportBenefitStatusCard(
                                    contributions = confirmedHistory,
                                    isBusy = isSupportBusy,
                                    onRenew = onSupportNow,
                                    onCancelRecurring = onCancelRecurring,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            SupportQrCodeCard(
                                activeCharge = activePixCharge,
                                isBusy = isSupportBusy,
                                capabilities = capabilities,
                                onCopyPayload = onCopyPayload,
                                onShareOfficialLink = onShareOfficialLink,
                                onOpenLivePix = onSupportNow,
                                onCheckStatus = onCheckChargeStatus,
                                modifier = Modifier.fillMaxWidth()
                            )
                            BadgesShowcaseCard()
                            SupportBenefitStatusCard(
                                contributions = confirmedHistory,
                                isBusy = isSupportBusy,
                                onRenew = onSupportNow,
                                onCancelRecurring = onCancelRecurring,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 3. Support Plans (Dynamic active plans configured by admin)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = i18nString(R.string.support_plans_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = i18nString(R.string.support_plans_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (activePlans.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ObsidianCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                            ) {
                                Text(
                                    text = i18nString(R.string.support_plans_empty_active),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        } else if (isWide) {
                            activePlans.chunked(3).forEach { rowPlans ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowPlans.forEach { plan ->
                                        SupportPlanCard(
                                            plan = plan,
                                            supportsDynamicPix = capabilities.supportsDynamicPix,
                                            isBusy = isSupportBusy,
                                            onSelectPlan = { onSelectPlanSupport(plan) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(3 - rowPlans.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                activePlans.forEach { plan ->
                                    SupportPlanCard(
                                        plan = plan,
                                        supportsDynamicPix = capabilities.supportsDynamicPix,
                                        isBusy = isSupportBusy,
                                        onSelectPlan = { onSelectPlanSupport(plan) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Confirmed Contributions History
                item {
                    SupportHistoryCard(
                        contributions = confirmedHistory,
                        isSyncing = isSupportBusy,
                        capabilities = capabilities,
                        onRefresh = onRefreshHistory,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 5. Supporters Wall & Transparency/Refund Policy
                item {
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            SupportersWallCard(
                                supporters = authorizedSupporters,
                                isWide = true,
                                modifier = Modifier.weight(1.05f)
                            )
                            SupportTransparencyAndRefundCard(
                                onOpenLivePixSupport = onSupportNow,
                                modifier = Modifier.weight(0.95f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            SupportersWallCard(
                                supporters = authorizedSupporters,
                                isWide = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SupportTransparencyAndRefundCard(
                                onOpenLivePixSupport = onSupportNow,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportHeroCard(
    isWide: Boolean,
    onSupportNow: () -> Unit,
    onCopyOfficialLink: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.5.dp,
                Brush.linearGradient(
                    listOf(NeonPurple.copy(alpha = 0.8f), SupporterGold.copy(alpha = 0.75f))
                ),
                RoundedCornerShape(20.dp)
            )
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .height(265.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_support_hero),
                        contentDescription = i18nString(R.string.support_screen_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, ObsidianCard)))
                    )
                }
                HeroCopyAndActions(
                    onSupportNow = onSupportNow,
                    onCopyOfficialLink = onCopyOfficialLink,
                    modifier = Modifier.weight(1.1f).padding(20.dp)
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_support_hero),
                        contentDescription = i18nString(R.string.support_screen_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianCard.copy(alpha = 0.94f))))
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianSurface.copy(alpha = 0.88f))
                            .border(1.dp, SupporterGold.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LivePulseDot(color = SupporterGoldLight)
                        Text(
                            text = i18nString(R.string.support_hero_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = SupporterGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                HeroCopyAndActions(
                    onSupportNow = onSupportNow,
                    onCopyOfficialLink = onCopyOfficialLink,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroCopyAndActions(
    onSupportNow: () -> Unit,
    onCopyOfficialLink: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = i18nString(R.string.support_hero_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = i18nString(R.string.support_hero_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ObsidianSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = i18nString(R.string.support_official_link_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = SupporterGoldLight
                    )
                    Text(
                        text = LivePixConstants.OFFICIAL_SUPPORT_URL,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onCopyOfficialLink,
                    modifier = Modifier.testTag("support_copy_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = i18nString(R.string.support_copy_link),
                        tint = SupporterGoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Button(
            onClick = onSupportNow,
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(
                    brush = Brush.horizontalGradient(listOf(NeonPurple, SupporterGold)),
                    shape = RoundedCornerShape(14.dp)
                )
                .testTag("support_now_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text(
                    text = i18nString(R.string.support_cta_button),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        Text(
            text = i18nString(R.string.support_external_notice),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BadgesShowcaseCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = i18nString(R.string.support_badges_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = i18nString(R.string.support_badges_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SupporterTier.entries.forEach { tier ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        SupporterShieldEmblem(tier = tier, size = 48.dp)
                        Text(
                            text = i18nString(tier.labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = supporterTierPalette(tier).light,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportPlanCard(
    plan: SupportPlanConfig,
    supportsDynamicPix: Boolean,
    isBusy: Boolean,
    onSelectPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = supporterTierPalette(plan.tier)
    val displayName = plan.customName.ifBlank { i18nString(plan.tier.labelRes) }
    val displayTagline = plan.tagline.ifBlank { i18nString(defaultTaglineRes(plan.tier)) }
    val displayBenefits = plan.benefits.ifEmpty { defaultBenefitsRes(plan.tier).map { i18nString(it) } }
    val typeBadgeColor = when (plan.supportType) {
        SupportType.ONE_TIME -> CyberBlue
        SupportType.TIMED -> SupporterGoldLight
        SupportType.RECURRING -> NeonPurple
    }
    val typeLabel = when (plan.supportType) {
        SupportType.ONE_TIME -> i18nString(R.string.support_type_one_time)
        SupportType.TIMED -> i18nString(R.string.support_type_timed_days, plan.durationDays.coerceAtLeast(1))
        SupportType.RECURRING -> i18nString(R.string.support_type_recurring)
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        modifier = modifier
            .border(
                if (plan.tier == SupporterTier.GOLD) 2.dp else 1.2.dp,
                palette.primary.copy(alpha = if (plan.tier == SupporterTier.GOLD) 0.85f else 0.5f),
                RoundedCornerShape(18.dp)
            )
            .testTag("support_plan_card_${plan.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SupporterShieldEmblem(tier = plan.tier, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.light,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (plan.tier == SupporterTier.GOLD) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = SupporterGoldLight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = plan.amountLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Explicit non-misleading plan type badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = typeBadgeColor.copy(alpha = 0.14f),
                modifier = Modifier.border(1.dp, typeBadgeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            ) {
                Text(
                    text = typeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = typeBadgeColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Text(
                text = displayTagline,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                displayBenefits.forEach { benefit ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.padding(top = 2.dp).size(15.dp)
                        )
                        Text(
                            text = benefit,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onSelectPlan,
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("support_plan_button_${plan.id}")
            ) {
                Icon(
                    imageVector = if (supportsDynamicPix) Icons.Rounded.QrCode2 else Icons.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = palette.light,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(
                    text = i18nString(
                        if (supportsDynamicPix) R.string.support_plan_generate_pix_cta
                        else R.string.support_plan_cta
                    ),
                    color = palette.light,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SupportersWallCard(
    supporters: List<AuthorizedSupporter>,
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianCard,
        modifier = modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, tint = SupporterGoldLight, modifier = Modifier.size(22.dp))
                Column {
                    Text(
                        text = i18nString(R.string.support_wall_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = i18nString(R.string.support_wall_consent_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldFree
                    )
                }
            }

            if (supporters.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianSurface)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = NeonPurple.copy(alpha = 0.85f), modifier = Modifier.size(28.dp))
                    Text(
                        text = i18nString(R.string.support_wall_empty_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = i18nString(R.string.support_wall_empty_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (isWide && supporters.size > 1) {
                supporters.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { supporter ->
                            SupporterWallItem(supporter = supporter, modifier = Modifier.weight(1f))
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                supporters.forEach { supporter ->
                    SupporterWallItem(supporter = supporter, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun SupporterWallItem(
    supporter: AuthorizedSupporter,
    modifier: Modifier = Modifier
) {
    val palette = supporterTierPalette(supporter.tier)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ObsidianSurface,
        modifier = modifier.border(
            if (supporter.tier == SupporterTier.GOLD) 1.5.dp else 1.dp,
            palette.primary.copy(alpha = if (supporter.tier == SupporterTier.GOLD) 0.7f else 0.4f),
            RoundedCornerShape(12.dp)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SupporterShieldEmblem(tier = supporter.tier, size = 34.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = supporter.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (supporter.tier == SupporterTier.GOLD) SupporterGoldLight else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SupporterBadgeChip(tier = supporter.tier)
                    if (supporter.showAmountPublicly && supporter.publicAmountLabel.isNotBlank()) {
                        Text(
                            text = supporter.publicAmountLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = SupporterGoldLight
                        )
                    }
                }
                if (supporter.publicNote.isNotBlank()) {
                    Text(
                        text = supporter.publicNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SupportThankYouDialog(
    customMessage: String,
    onDismiss: () -> Unit
) {
    val bodyMessage = customMessage.ifBlank { i18nString(R.string.support_thanks_default_body) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(NeonPurple.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolunteerActivism,
                    contentDescription = null,
                    tint = SupporterGoldLight,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = i18nString(R.string.support_thanks_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AmberExpiring.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberExpiring.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                ) {
                    Text(
                        text = i18nString(R.string.support_status_unconfirmed),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AmberExpiring,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = bodyMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.94f)
                )
                Text(
                    text = i18nString(R.string.support_thanks_unconfirmed_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                modifier = Modifier.testTag("support_thanks_ok_button")
            ) {
                Text(i18nString(R.string.action_done))
            }
        }
    )
}

@Composable
fun SupportHomeBanner(
    onOpenSupport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(
                1.dp,
                Brush.horizontalGradient(listOf(NeonPurple.copy(alpha = 0.75f), SupporterGold.copy(alpha = 0.75f))),
                RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onOpenSupport)
            .testTag("home_support_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                SupporterShieldEmblem(tier = SupporterTier.BRONZE, size = 30.dp)
                SupporterShieldEmblem(tier = SupporterTier.SILVER, size = 34.dp)
                SupporterShieldEmblem(tier = SupporterTier.GOLD, size = 38.dp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = i18nString(R.string.support_banner_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = SupporterGoldLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = i18nString(R.string.support_banner_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(shape = RoundedCornerShape(10.dp), color = NeonPurple) {
                Text(
                    text = i18nString(R.string.support_banner_cta),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    maxLines = 1
                )
            }
        }
    }
}

private fun defaultTaglineRes(tier: SupporterTier): Int = when (tier) {
    SupporterTier.BRONZE -> R.string.support_default_tagline_bronze
    SupporterTier.SILVER -> R.string.support_default_tagline_silver
    SupporterTier.GOLD -> R.string.support_default_tagline_gold
}

private fun defaultBenefitsRes(tier: SupporterTier): List<Int> = when (tier) {
    SupporterTier.BRONZE -> listOf(
        R.string.support_default_b_bronze_1,
        R.string.support_default_b_bronze_2
    )
    SupporterTier.SILVER -> listOf(
        R.string.support_default_b_silver_1,
        R.string.support_default_b_silver_2,
        R.string.support_default_b_silver_3
    )
    SupporterTier.GOLD -> listOf(
        R.string.support_default_b_gold_1,
        R.string.support_default_b_gold_2,
        R.string.support_default_b_gold_3
    )
}
