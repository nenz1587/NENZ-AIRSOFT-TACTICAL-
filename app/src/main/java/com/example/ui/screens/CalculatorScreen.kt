package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CalculatorLogic
import com.example.data.InputMode
import com.example.data.Pricing
import com.example.data.Product
import com.example.ui.NenzViewModel
import com.example.ui.components.HexBackdrop
import com.example.ui.components.ProductArt
import com.example.ui.components.SectionHeader
import com.example.ui.components.SniperBadge
import com.example.ui.components.TacticalFilterChip
import com.example.ui.theme.OliveBright
import com.example.ui.theme.OliveLight
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ShoreCrimson
import com.example.ui.theme.ShoreOlive
import com.example.ui.theme.ShoreSlate
import com.example.ui.theme.ShoreTan
import com.example.ui.theme.SniperBlue
import com.example.ui.theme.SniperBright
import com.example.ui.theme.SniperDeep
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalBorderSubtle
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalCharcoal
import com.example.ui.theme.TacticalSuccess
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalculatorScreen(
    viewModel: NenzViewModel,
    onProductClick: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val state by viewModel.calcState.collectAsStateWithLifecycle()
    val result = state.result

    val classColor = when (result.fieldClass.code) {
        "CQB" -> TacticalSuccess
        "OPEN" -> OliveBright
        "DMR" -> TacticalAmber
        "SNIPER" -> SniperBright
        else -> ShoreCrimson
    }

    val shoreColor = when (result.recommendedShore) {
        50 -> ShoreTan
        60 -> ShoreOlive
        70 -> ShoreSlate
        else -> ShoreCrimson
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalCharcoal),
    ) {
        HexBackdrop(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "LOADOUT & HOP-UP CALC",
                        style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 0.8.sp),
                        color = TextPrimary,
                    )
                    Text(
                        text = "Compute FPS, Joules, Philippine field limits, and ideal NENZ bucking hardness.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            // Live Ballistic Readout Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (result.fieldClass.code == "SNIPER") SniperDeep.copy(alpha = 0.72f) else TacticalCard,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, classColor.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "MUZZLE ENERGY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                                Text(
                                    text = String.format(Locale.US, "%.2f J", result.joules),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = classColor,
                                    modifier = Modifier.testTag("calc_joules_readout"),
                                )
                            }
                            Surface(
                                color = classColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, classColor.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = result.fieldClass.code,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                    ),
                                    color = classColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }

                        HorizontalDivider(color = TacticalBorderSubtle)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MetricColumn("FPS @ ${String.format(Locale.US, "%.2fg", state.bbWeightGrams)}", String.format(Locale.US, "%.0f", result.fps))
                            MetricColumn("m/s", String.format(Locale.US, "%.1f", result.mps))
                            MetricColumn("0.20g Equiv", String.format(Locale.US, "%.0f FPS", result.equivFps020))
                            MetricColumn("Est. Range", "${result.effectiveRangeMeters}m")
                        }

                        // Compliance summary bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(TacticalSurface)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = result.fieldClass.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = classColor,
                                )
                                Text(
                                    text = result.fieldClass.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Input Controls Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = TacticalCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Mode Toggle
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            InputMode.entries.forEach { mode ->
                                TacticalFilterChip(
                                    label = mode.label,
                                    selected = state.inputMode == mode,
                                    onClick = { viewModel.selectInputMode(mode) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "calc_mode_${mode.name.lowercase()}",
                                )
                            }
                        }

                        // Slider
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = if (state.inputMode == InputMode.FPS) "Chrono Velocity (FPS)" else "Target Energy (Joules)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = if (state.inputMode == InputMode.FPS) {
                                        "${state.fpsValue.toInt()} FPS"
                                    } else {
                                        String.format(Locale.US, "%.2f J", state.joulesValue)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OliveBright,
                                )
                            }
                            if (state.inputMode == InputMode.FPS) {
                                Slider(
                                    value = state.fpsValue,
                                    onValueChange = viewModel::updateFps,
                                    valueRange = 180f..580f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = OliveBright,
                                        activeTrackColor = OliveLight,
                                        inactiveTrackColor = TacticalBorder,
                                    ),
                                    modifier = Modifier.testTag("calc_fps_slider"),
                                )
                            } else {
                                Slider(
                                    value = state.joulesValue,
                                    onValueChange = viewModel::updateJoules,
                                    valueRange = 0.5f..3.3f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = OliveBright,
                                        activeTrackColor = OliveLight,
                                        inactiveTrackColor = TacticalBorder,
                                    ),
                                    modifier = Modifier.testTag("calc_joules_slider"),
                                )
                            }
                        }

                        // BB Weight Chips
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "BB Weight",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CalculatorLogic.bbWeights.forEach { w ->
                                    val isSniperWeight = w >= 0.48
                                    TacticalFilterChip(
                                        label = String.format(Locale.US, "%.2fg", w),
                                        selected = state.bbWeightGrams == w,
                                        onClick = { viewModel.selectBbWeight(w) },
                                        accentColor = if (isSniperWeight) SniperBlue else OliveLight,
                                        accentBg = if (isSniperWeight) SniperDeep else OlivePrimary.copy(alpha = 0.45f),
                                        testTag = "calc_weight_${(w * 100).toInt()}",
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recommended NENZ Loadout Pairing
            item {
                SectionHeader(
                    title = "Recommended NENZ Pairing",
                    subtitle = "Matched to ${String.format(Locale.US, "%.2f J", result.joules)} output",
                )
            }

            item {
                RecommendedProductRow(
                    label = "OPTIMAL BB WEIGHT",
                    product = result.recommendedBbProduct,
                    accentColor = if (result.recommendedBbProduct.isSniperTier) SniperBright else OliveBright,
                    onClick = { onProductClick(result.recommendedBbProduct.id) },
                )
            }

            result.recommendedBuckingProduct?.let { bucking ->
                item {
                    RecommendedProductRow(
                        label = "SUGGESTED ${result.recommendedShore}° SHORE BUCKING",
                        product = bucking,
                        accentColor = shoreColor,
                        onClick = { onProductClick(bucking.id) },
                    )
                }
            }

            // Philippine Field Limits Reference Table
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = TacticalCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionHeader(
                            title = "PH Field Limit Guide",
                            subtitle = "Standard 0.20g chrono equivalents (check local site rules)",
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        CalculatorLogic.phFieldLimits.take(4).forEachIndexed { idx, limit ->
                            val active = result.fieldClass.code == limit.code
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) classColor.copy(alpha = 0.14f) else TacticalSurface.copy(alpha = 0.5f))
                                    .border(
                                        1.dp,
                                        if (active) classColor.copy(alpha = 0.5f) else TacticalBorderSubtle,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = limit.name,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (active) PureWhite else TextPrimary,
                                    )
                                    Text(
                                        text = limit.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${limit.equivFps020} FPS",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) classColor else TextSecondary,
                                    )
                                    Text(
                                        text = "≤ ${String.format(Locale.US, "%.2f", limit.maxJoules)} J",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                    )
                                }
                            }
                            if (idx < 3) Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
        )
    }
}

@Composable
private fun RecommendedProductRow(
    label: String,
    product: Product,
    accentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = TacticalCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProductArt(product = product, compact = true, modifier = Modifier.size(66.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (product.isSniperTier) {
                    SniperBadge(label)
                } else {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accentColor,
                    )
                }
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                )
                Text(
                    text = "${Pricing.formatPhp(product.pricePhp)} · Tap to inspect",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open product details",
                tint = accentColor,
            )
        }
    }
}
