package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.i18n.i18nString
import com.example.support.SupporterTier
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SupporterBronze
import com.example.ui.theme.SupporterBronzeContainer
import com.example.ui.theme.SupporterBronzeLight
import com.example.ui.theme.SupporterGold
import com.example.ui.theme.SupporterGoldContainer
import com.example.ui.theme.SupporterGoldLight
import com.example.ui.theme.SupporterSilver
import com.example.ui.theme.SupporterSilverContainer
import com.example.ui.theme.SupporterSilverLight

data class TierVisualPalette(
    val primary: Color,
    val light: Color,
    val container: Color
)

fun supporterTierPalette(tier: SupporterTier): TierVisualPalette = when (tier) {
    SupporterTier.BRONZE -> TierVisualPalette(
        primary = SupporterBronze,
        light = SupporterBronzeLight,
        container = SupporterBronzeContainer
    )
    SupporterTier.SILVER -> TierVisualPalette(
        primary = SupporterSilver,
        light = SupporterSilverLight,
        container = SupporterSilverContainer
    )
    SupporterTier.GOLD -> TierVisualPalette(
        primary = SupporterGold,
        light = SupporterGoldLight,
        container = SupporterGoldContainer
    )
}

/**
 * Custom metallic gaming shield emblem for Bronze, Silver, and Gold community supporters.
 */
@Composable
fun SupporterShieldEmblem(
    tier: SupporterTier,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val palette = supporterTierPalette(tier)
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val shieldPath = Path().apply {
            moveTo(w * 0.5f, h * 0.06f)
            lineTo(w * 0.90f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.62f)
            quadraticTo(w * 0.72f, h * 0.84f, w * 0.5f, h * 0.95f)
            quadraticTo(w * 0.28f, h * 0.84f, w * 0.16f, h * 0.62f)
            lineTo(w * 0.10f, h * 0.22f)
            close()
        }

        val innerPath = Path().apply {
            moveTo(w * 0.5f, h * 0.16f)
            lineTo(w * 0.79f, h * 0.28f)
            lineTo(w * 0.74f, h * 0.59f)
            quadraticTo(w * 0.65f, h * 0.76f, w * 0.5f, h * 0.85f)
            quadraticTo(w * 0.35f, h * 0.76f, w * 0.26f, h * 0.59f)
            lineTo(w * 0.21f, h * 0.28f)
            close()
        }

        drawPath(
            path = shieldPath,
            brush = Brush.linearGradient(
                colors = listOf(palette.light, palette.primary),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        drawPath(
            path = innerPath,
            color = palette.container
        )
        drawPath(
            path = shieldPath,
            color = palette.light.copy(alpha = 0.85f),
            style = Stroke(width = w * 0.045f, join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Distinct tier core symbol inside the shield
        when (tier) {
            SupporterTier.BRONZE -> {
                // Single chevron emblem
                val chevron = Path().apply {
                    moveTo(w * 0.34f, h * 0.56f)
                    lineTo(w * 0.5f, h * 0.38f)
                    lineTo(w * 0.66f, h * 0.56f)
                }
                drawPath(
                    path = chevron,
                    color = palette.light,
                    style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            SupporterTier.SILVER -> {
                // Faceted diamond emblem
                val diamond = Path().apply {
                    moveTo(w * 0.5f, h * 0.31f)
                    lineTo(w * 0.66f, h * 0.50f)
                    lineTo(w * 0.5f, h * 0.69f)
                    lineTo(w * 0.34f, h * 0.50f)
                    close()
                }
                drawPath(
                    path = diamond,
                    brush = Brush.linearGradient(listOf(palette.light, palette.primary))
                )
            }
            SupporterTier.GOLD -> {
                // Crown emblem
                val crown = Path().apply {
                    moveTo(w * 0.30f, h * 0.60f)
                    lineTo(w * 0.30f, h * 0.40f)
                    lineTo(w * 0.41f, h * 0.49f)
                    lineTo(w * 0.50f, h * 0.32f)
                    lineTo(w * 0.59f, h * 0.49f)
                    lineTo(w * 0.70f, h * 0.40f)
                    lineTo(w * 0.70f, h * 0.60f)
                    close()
                }
                drawPath(
                    path = crown,
                    brush = Brush.linearGradient(listOf(palette.light, palette.primary))
                )
                drawLine(
                    color = ObsidianBg.copy(alpha = 0.25f),
                    start = Offset(w * 0.30f, h * 0.61f),
                    end = Offset(w * 0.70f, h * 0.61f),
                    strokeWidth = w * 0.03f
                )
            }
        }
    }
}

/**
 * Compact pill badge used across the Supporters Wall and community profile previews.
 */
@Composable
fun SupporterBadgeChip(
    tier: SupporterTier,
    modifier: Modifier = Modifier
) {
    val palette = supporterTierPalette(tier)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.container)
            .border(1.dp, palette.primary.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        SupporterShieldEmblem(tier = tier, size = 16.dp)
        Text(
            text = i18nString(tier.badgeRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = palette.light,
            maxLines = 1
        )
    }
}
