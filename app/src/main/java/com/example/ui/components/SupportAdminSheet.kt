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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.i18nString
import com.example.support.BackendCapabilities
import com.example.support.ConfirmedContribution
import com.example.support.LivePixConstants
import com.example.support.SupportConfigState
import com.example.support.SupportPlanConfig
import com.example.support.SupportType
import com.example.support.SupporterTier
import com.example.ui.theme.AmberExpiring
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.PulseRed
import com.example.ui.theme.SupporterGold
import com.example.ui.theme.SupporterGoldLight
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SupportAdminSheet(
    config: SupportConfigState,
    capabilities: BackendCapabilities,
    confirmedHistory: List<ConfirmedContribution>,
    isSyncingPayments: Boolean,
    isUnlocked: Boolean,
    authError: String?,
    onSetupPasscode: (String, String) -> Unit,
    onUnlock: (String) -> Unit,
    onLock: () -> Unit,
    onSavePlan: (SupportPlanConfig) -> Unit,
    onTogglePlanActive: (String, Boolean) -> Unit,
    onDeletePlan: (String) -> Unit,
    onRefreshPayments: () -> Unit,
    onSaveThankYou: (String) -> Unit,
    onAddSupporter: (
        name: String,
        tier: SupporterTier,
        note: String,
        consent: Boolean,
        showAmount: Boolean,
        amountLabel: String
    ) -> Unit,
    onRemoveSupporter: (String) -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showResetConfirm by remember { mutableStateOf(false) }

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
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(NeonPurple.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = SupporterGoldLight,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = i18nString(R.string.support_admin_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = i18nString(R.string.support_admin_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = SupporterGoldLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (isUnlocked) {
                    IconButton(
                        onClick = onLock,
                        modifier = Modifier.testTag("admin_lock_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = i18nString(R.string.support_admin_lock_btn),
                            tint = AmberExpiring
                        )
                    }
                }
            }

            // Immutable privacy boundary notice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EmeraldFree.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldFree, modifier = Modifier.size(18.dp))
                    Text(
                        text = i18nString(R.string.support_admin_boundary_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f)
                    )
                }
            }

            if (!config.adminPinConfigured) {
                AdminSetupPasscodeSection(errorText = authError, onSubmit = onSetupPasscode)
            } else if (!isUnlocked) {
                AdminUnlockSection(errorText = authError, onUnlock = onUnlock)
            } else {
                var selectedSection by remember { mutableIntStateOf(0) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        0 to R.string.support_admin_tab_plans,
                        1 to R.string.support_admin_tab_payments,
                        2 to R.string.support_admin_tab_supporters,
                        3 to R.string.support_admin_tab_thanks
                    ).forEach { (index, labelRes) ->
                        FilterChip(
                            selected = selectedSection == index,
                            onClick = { selectedSection = index },
                            label = { Text(i18nString(labelRes), maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonPurple.copy(alpha = 0.28f),
                                selectedLabelColor = SupporterGoldLight
                            ),
                            modifier = Modifier.testTag("admin_tab_$index")
                        )
                    }
                }

                when (selectedSection) {
                    0 -> AdminPlansEditor(
                        config = config,
                        onSavePlan = onSavePlan,
                        onTogglePlanActive = onTogglePlanActive,
                        onDeletePlan = onDeletePlan,
                        onRequestReset = { showResetConfirm = true }
                    )
                    1 -> SupportHistoryCard(
                        contributions = confirmedHistory,
                        isSyncing = isSyncingPayments,
                        capabilities = capabilities,
                        onRefresh = onRefreshPayments,
                        modifier = Modifier.fillMaxWidth()
                    )
                    2 -> AdminSupportersManager(
                        config = config,
                        onAddSupporter = onAddSupporter,
                        onRemoveSupporter = onRemoveSupporter
                    )
                    3 -> AdminThankYouEditor(
                        currentMessage = config.customThankYouMessage,
                        onSaveMessage = onSaveThankYou
                    )
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ObsidianSurface,
            title = { Text(i18nString(R.string.support_admin_reset_title)) },
            text = {
                Text(
                    text = i18nString(R.string.support_admin_reset_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetDefaults()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PulseRed)
                ) {
                    Text(i18nString(R.string.support_admin_reset_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(i18nString(R.string.action_cancel), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}

@Composable
private fun AdminSetupPasscodeSection(
    errorText: String?,
    onSubmit: (String, String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = i18nString(R.string.support_admin_setup_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text = i18nString(R.string.support_admin_setup_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = pin,
            onValueChange = { pin = it.take(LivePixConstants.MAX_ADMIN_PIN_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_pin_label)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_setup_pin_input")
        )
        OutlinedTextField(
            value = confirmPin,
            onValueChange = { confirmPin = it.take(LivePixConstants.MAX_ADMIN_PIN_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_pin_confirm_label)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_setup_confirm_input")
        )
        if (!errorText.isNullOrBlank()) {
            Text(text = errorText, style = MaterialTheme.typography.bodySmall, color = PulseRed)
        }
        Button(
            onClick = { onSubmit(pin, confirmPin) },
            enabled = pin.trim().length >= LivePixConstants.MIN_ADMIN_PIN_LENGTH && confirmPin.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_setup_submit_button")
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(i18nString(R.string.support_admin_setup_btn), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdminUnlockSection(
    errorText: String?,
    onUnlock: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = i18nString(R.string.support_admin_unlock_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = pin,
            onValueChange = { pin = it.take(LivePixConstants.MAX_ADMIN_PIN_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_pin_label)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_unlock_pin_input")
        )
        if (!errorText.isNullOrBlank()) {
            Text(text = errorText, style = MaterialTheme.typography.bodySmall, color = PulseRed)
        }
        Button(
            onClick = { onUnlock(pin) },
            enabled = pin.trim().length >= LivePixConstants.MIN_ADMIN_PIN_LENGTH,
            colors = ButtonDefaults.buttonColors(containerColor = SupporterGold, contentColor = ObsidianSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_unlock_button")
        ) {
            Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(i18nString(R.string.support_admin_unlock_btn), fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminPlansEditor(
    config: SupportConfigState,
    onSavePlan: (SupportPlanConfig) -> Unit,
    onTogglePlanActive: (String, Boolean) -> Unit,
    onDeletePlan: (String) -> Unit,
    onRequestReset: () -> Unit
) {
    var selectedPlanId by remember { mutableStateOf(config.plans.firstOrNull()?.id ?: SupportConfigState.ID_BRONZE) }
    var isCreatingNew by remember { mutableStateOf(false) }

    val activePlan = if (isCreatingNew) null else config.plans.firstOrNull { it.id == selectedPlanId } ?: config.plans.firstOrNull()

    var customName by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.customName ?: "") }
    var selectedTier by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.tier ?: SupporterTier.BRONZE) }
    var amount by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.amountLabel ?: "R$ 15,00") }
    var tagline by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.tagline ?: "") }
    var benefitsText by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.benefits?.joinToString("\n") ?: "") }
    var supportType by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.supportType ?: SupportType.ONE_TIME) }
    var durationDaysText by remember(selectedPlanId, isCreatingNew) { mutableStateOf((activePlan?.durationDays ?: 30).takeIf { it > 0 }?.toString() ?: "30") }
    var isActive by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.isActive ?: true) }
    var livePixPlanId by remember(selectedPlanId, isCreatingNew) { mutableStateOf(activePlan?.livePixPlanId ?: "") }

    LaunchedEffect(activePlan) {
        if (activePlan != null && !isCreatingNew) {
            customName = activePlan.customName
            selectedTier = activePlan.tier
            amount = activePlan.amountLabel
            tagline = activePlan.tagline
            benefitsText = activePlan.benefits.joinToString("\n")
            supportType = activePlan.supportType
            durationDaysText = if (activePlan.durationDays > 0) activePlan.durationDays.toString() else "30"
            isActive = activePlan.isActive
            livePixPlanId = activePlan.livePixPlanId
        }
    }

    val isCorePlan = activePlan != null && (
        activePlan.id == SupportConfigState.ID_BRONZE ||
            activePlan.id == SupportConfigState.ID_SILVER ||
            activePlan.id == SupportConfigState.ID_GOLD
        )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            config.plans.forEach { plan ->
                val palette = supporterTierPalette(plan.tier)
                val label = plan.customName.ifBlank { i18nString(plan.tier.labelRes) }
                FilterChip(
                    selected = !isCreatingNew && selectedPlanId == plan.id,
                    onClick = {
                        isCreatingNew = false
                        selectedPlanId = plan.id
                    },
                    label = {
                        Text(
                            text = if (plan.isActive) label else "$label (off)",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { SupporterShieldEmblem(tier = plan.tier, size = 18.dp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.container,
                        selectedLabelColor = palette.light
                    )
                )
            }
            if (config.plans.size < LivePixConstants.MAX_PLANS) {
                FilterChip(
                    selected = isCreatingNew,
                    onClick = { isCreatingNew = true },
                    label = { Text(i18nString(R.string.support_admin_new_plan_btn)) },
                    leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldFree.copy(alpha = 0.22f),
                        selectedLabelColor = EmeraldFree
                    ),
                    modifier = Modifier.testTag("admin_new_plan_chip")
                )
            }
        }

        if (activePlan != null && !isCreatingNew) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianCard)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = i18nString(R.string.support_admin_plan_active_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isActive) EmeraldFree else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(
                    checked = isActive,
                    onCheckedChange = { checked ->
                        isActive = checked
                        onTogglePlanActive(activePlan.id, checked)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldFree),
                    modifier = Modifier.testTag("admin_plan_active_switch")
                )
            }
        }

        // Badge tier selector
        Text(text = i18nString(R.string.support_admin_tier_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SupporterTier.entries.forEach { tier ->
                val palette = supporterTierPalette(tier)
                FilterChip(
                    selected = selectedTier == tier,
                    onClick = { selectedTier = tier },
                    label = { Text(i18nString(tier.labelRes)) },
                    leadingIcon = { SupporterShieldEmblem(tier = tier, size = 16.dp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.container,
                        selectedLabelColor = palette.light
                    )
                )
            }
        }

        OutlinedTextField(
            value = customName,
            onValueChange = { customName = it.take(LivePixConstants.MAX_PLAN_NAME_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_plan_name_label)) },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_plan_name_input")
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it.take(LivePixConstants.MAX_AMOUNT_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_amount_label)) },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_plan_amount_input")
        )

        // Support type selector
        Text(text = i18nString(R.string.support_admin_type_label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SupportType.entries.forEach { type ->
                FilterChip(
                    selected = supportType == type,
                    onClick = { supportType = type },
                    label = { Text(i18nString(type.labelRes)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple.copy(alpha = 0.25f),
                        selectedLabelColor = SupporterGoldLight
                    )
                )
            }
        }

        if (supportType != SupportType.ONE_TIME) {
            OutlinedTextField(
                value = durationDaysText,
                onValueChange = { durationDaysText = it.filter { ch -> ch.isDigit() }.take(4) },
                label = { Text(i18nString(R.string.support_admin_duration_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = adminFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (supportType == SupportType.RECURRING) {
            OutlinedTextField(
                value = livePixPlanId,
                onValueChange = { livePixPlanId = it.take(LivePixConstants.MAX_PLAN_ID_LENGTH) },
                label = { Text(i18nString(R.string.support_admin_livepix_id_label)) },
                singleLine = true,
                colors = adminFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        OutlinedTextField(
            value = tagline,
            onValueChange = { tagline = it.take(LivePixConstants.MAX_TAGLINE_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_tagline_label)) },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = benefitsText,
            onValueChange = { benefitsText = it.take(LivePixConstants.MAX_BENEFIT_LENGTH * LivePixConstants.MAX_BENEFITS_PER_PLAN) },
            label = { Text(i18nString(R.string.support_admin_benefits_label)) },
            supportingText = { Text(i18nString(R.string.support_admin_benefits_hint)) },
            minLines = 3,
            maxLines = 6,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_plan_benefits_input")
        )
        Button(
            onClick = {
                val parsedBenefits = benefitsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(LivePixConstants.MAX_BENEFITS_PER_PLAN)
                val parsedDays = durationDaysText.toIntOrNull()?.coerceIn(1, LivePixConstants.MAX_DURATION_DAYS) ?: 30
                val planId = if (isCreatingNew) UUID.randomUUID().toString() else (activePlan?.id ?: UUID.randomUUID().toString())
                onSavePlan(
                    SupportPlanConfig(
                        id = planId,
                        customName = customName,
                        tier = selectedTier,
                        amountLabel = amount,
                        tagline = tagline,
                        benefits = parsedBenefits,
                        supportType = supportType,
                        durationDays = if (supportType == SupportType.ONE_TIME) 0 else parsedDays,
                        isActive = isActive,
                        livePixPlanId = livePixPlanId
                    )
                )
                if (isCreatingNew) {
                    isCreatingNew = false
                    selectedPlanId = planId
                }
            },
            enabled = amount.trim().isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_plan_button")
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(i18nString(R.string.support_admin_save_plan_btn), fontWeight = FontWeight.Bold)
        }

        if (activePlan != null && !isCreatingNew && !isCorePlan) {
            OutlinedButton(
                onClick = {
                    val toDelete = activePlan.id
                    onDeletePlan(toDelete)
                    selectedPlanId = SupportConfigState.ID_BRONZE
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = PulseRed, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(i18nString(R.string.support_admin_delete_plan_btn), color = PulseRed)
            }
        }

        OutlinedButton(
            onClick = onRequestReset,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = PulseRed, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(i18nString(R.string.support_admin_reset_btn), color = PulseRed)
        }
    }
}

@Composable
private fun AdminThankYouEditor(
    currentMessage: String,
    onSaveMessage: (String) -> Unit
) {
    var message by remember(currentMessage) { mutableStateOf(currentMessage) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = message,
            onValueChange = { message = it.take(LivePixConstants.MAX_THANK_YOU_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_thanks_label)) },
            placeholder = { Text(i18nString(R.string.support_thanks_default_body)) },
            minLines = 3,
            maxLines = 6,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_thanks_input")
        )
        Text(text = i18nString(R.string.support_admin_thanks_disclaimer), style = MaterialTheme.typography.bodySmall, color = AmberExpiring)
        Button(
            onClick = { onSaveMessage(message) },
            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_thanks_button")
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(i18nString(R.string.support_admin_save_thanks_btn), fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminSupportersManager(
    config: SupportConfigState,
    onAddSupporter: (
        name: String,
        tier: SupporterTier,
        note: String,
        consent: Boolean,
        showAmount: Boolean,
        amountLabel: String
    ) -> Unit,
    onRemoveSupporter: (String) -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf(SupporterTier.BRONZE) }
    var consentChecked by remember { mutableStateOf(false) }
    var showAmountChecked by remember { mutableStateOf(false) }
    var publicAmountLabel by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = i18nString(R.string.support_admin_supporter_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it.take(LivePixConstants.MAX_DISPLAY_NAME_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_supporter_name_label)) },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("admin_supporter_name_input")
        )
        OutlinedTextField(
            value = note,
            onValueChange = { note = it.take(LivePixConstants.MAX_PUBLIC_NOTE_LENGTH) },
            label = { Text(i18nString(R.string.support_admin_supporter_note_label)) },
            singleLine = true,
            colors = adminFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SupporterTier.entries.forEach { tier ->
                val palette = supporterTierPalette(tier)
                FilterChip(
                    selected = selectedTier == tier,
                    onClick = { selectedTier = tier },
                    label = { Text(i18nString(tier.labelRes)) },
                    leadingIcon = { SupporterShieldEmblem(tier = tier, size = 18.dp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.container,
                        selectedLabelColor = palette.light
                    )
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Checkbox(
                checked = consentChecked,
                onCheckedChange = { consentChecked = it },
                colors = CheckboxDefaults.colors(checkedColor = EmeraldFree),
                modifier = Modifier.testTag("admin_supporter_consent_checkbox")
            )
            Text(
                text = i18nString(R.string.support_admin_supporter_consent_label),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Checkbox(
                checked = showAmountChecked,
                onCheckedChange = { showAmountChecked = it },
                colors = CheckboxDefaults.colors(checkedColor = SupporterGold)
            )
            Text(
                text = i18nString(R.string.support_admin_supporter_show_amount_label),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }
        if (showAmountChecked) {
            OutlinedTextField(
                value = publicAmountLabel,
                onValueChange = { publicAmountLabel = it.take(LivePixConstants.MAX_AMOUNT_LENGTH) },
                label = { Text(i18nString(R.string.support_admin_amount_label)) },
                singleLine = true,
                colors = adminFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Button(
            onClick = {
                onAddSupporter(displayName, selectedTier, note, consentChecked, showAmountChecked, publicAmountLabel)
                displayName = ""
                note = ""
                consentChecked = false
                showAmountChecked = false
                publicAmountLabel = ""
            },
            enabled = consentChecked && displayName.trim().length >= 2,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldFree, contentColor = ObsidianSurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_supporter_button")
        ) {
            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(i18nString(R.string.support_admin_add_supporter_btn), fontWeight = FontWeight.Bold)
        }

        if (config.supporters.isNotEmpty()) {
            HorizontalDivider(color = ObsidianBorder)
            config.supporters.forEach { supporter ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    modifier = Modifier.fillMaxWidth().border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SupporterShieldEmblem(tier = supporter.tier, size = 28.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = supporter.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOfNotNull(
                                    i18nString(supporter.tier.badgeRes),
                                    supporter.publicAmountLabel.takeIf { supporter.showAmountPublicly && it.isNotBlank() }
                                ).joinToString(" • "),
                                style = MaterialTheme.typography.labelSmall,
                                color = supporterTierPalette(supporter.tier).light
                            )
                        }
                        IconButton(onClick = { onRemoveSupporter(supporter.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = i18nString(R.string.action_delete_list),
                                tint = PulseRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ObsidianCard,
    unfocusedContainerColor = ObsidianCard,
    focusedBorderColor = NeonPurple,
    unfocusedBorderColor = ObsidianBorder,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
