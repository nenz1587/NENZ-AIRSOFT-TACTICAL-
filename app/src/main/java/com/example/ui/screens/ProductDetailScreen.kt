package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CatalogData
import com.example.data.Pricing
import com.example.data.ProductCategory
import com.example.ui.NenzViewModel
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.PHFlagBadge
import com.example.ui.components.PrimaryTacticalButton
import com.example.ui.components.ProductArt
import com.example.ui.components.QuantityStepper
import com.example.ui.components.SectionHeader
import com.example.ui.components.SniperBadge
import com.example.ui.components.SpecRow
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
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    viewModel: NenzViewModel,
    onBack: () -> Unit,
    onVerifyBatch: (String) -> Unit,
    onSelectRelatedProduct: (String) -> Unit,
) {
    val product = remember(productId) { CatalogData.findById(productId) }
    if (product == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TacticalCharcoal),
            contentAlignment = Alignment.Center,
        ) {
            Text("Product not found", color = TextPrimary)
        }
        return
    }

    var showBackLabel by remember(productId) { mutableStateOf(false) }
    var quantity by remember(productId) { mutableIntStateOf(1) }
    val isBb = product.category == ProductCategory.BBS || product.category == ProductCategory.SNIPER
    val isSniper = product.isSniperTier
    val accent = if (isSniper) SniperBlue else OliveLight

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalCharcoal),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TacticalSurface)
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("product_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = TextPrimary,
                    )
                }
                Text(
                    text = product.sku,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    ),
                    color = if (isSniper) SniperBright else TextSecondary,
                )
                Box(modifier = Modifier.padding(end = 12.dp)) {
                    PHFlagBadge(width = 24.dp, height = 15.dp)
                }
            }
            HorizontalDivider(color = TacticalBorderSubtle)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Packaging Art + Front/Back Flip Toggle
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        AnimatedContent(
                            targetState = showBackLabel,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "packaging_flip",
                        ) { isBack ->
                            ProductArt(
                                product = product,
                                showBack = isBack,
                                compact = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                            )
                        }

                        if (isBb) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Surface(
                                    color = if (isSniper) SniperDeep else TacticalCard,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .testTag("flip_packaging_button")
                                        .clickable { showBackLabel = !showBackLabel },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Flip,
                                            contentDescription = "Flip packaging",
                                            tint = if (isSniper) SniperBright else OliveBright,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = if (showBackLabel) "VIEW FRONT LABEL" else "FLIP TO BACK BARCODE & BATCH",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Title & Price
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (isSniper) {
                                SniperBadge("0.48G SNIPER GRADE")
                            } else {
                                Surface(
                                    color = OlivePrimary.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(6.dp),
                                ) {
                                    Text(
                                        text = product.category.label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = OliveBright,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Text(
                                text = "IN STOCK · PH DISPATCH",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }

                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                        )
                        Text(
                            text = Pricing.formatPhp(product.pricePhp),
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp),
                            color = if (isSniper) SniperBright else OliveBright,
                        )
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }

                // Bucking Shore Hardness Ladder (for Buckings)
                if (product.category == ProductCategory.BUCKINGS) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = TacticalCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SectionHeader(
                                    title = "Shore Hardness Ladder",
                                    subtitle = "Tap any rating to switch variant",
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    val tiers = listOf(
                                        Triple(50, "Tan", ShoreTan),
                                        Triple(60, "Olive", ShoreOlive),
                                        Triple(70, "Slate", ShoreSlate),
                                        Triple(80, "Crimson", ShoreCrimson),
                                    )
                                    tiers.forEach { (shore, name, color) ->
                                        val isCurrent = product.shoreHardness == shore
                                        val targetProduct = CatalogData.buckingByShore(shore)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isCurrent) color.copy(alpha = 0.25f) else TacticalSurface)
                                                .border(
                                                    width = if (isCurrent) 2.dp else 1.dp,
                                                    color = if (isCurrent) color else TacticalBorder,
                                                    shape = RoundedCornerShape(10.dp),
                                                )
                                                .clickable {
                                                    if (targetProduct != null) onSelectRelatedProduct(targetProduct.id)
                                                }
                                                .padding(vertical = 10.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = "$shore°",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = if (isCurrent) PureWhite else color,
                                            )
                                            Text(
                                                text = name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Gas Safety & Storage Warnings Card
                if (product.warnings.isNotEmpty()) {
                    item {
                        DisclaimerBanner(
                            title = "SAFETY & STORAGE WARNINGS",
                            text = product.warnings.joinToString("\n• ", prefix = "• "),
                        )
                    }
                }

                // Specifications Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TacticalCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SectionHeader(title = "Technical Specifications")
                            Spacer(modifier = Modifier.height(8.dp))
                            product.specs.forEachIndexed { idx, (label, value) ->
                                SpecRow(
                                    label = label,
                                    value = value,
                                    valueColor = if (isSniper && idx == 0) SniperBright else TextPrimary,
                                )
                                if (idx < product.specs.lastIndex) {
                                    HorizontalDivider(color = TacticalBorderSubtle)
                                }
                            }
                        }
                    }
                }

                // Compatibility Tags
                if (product.compatTags.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(title = "Platform Compatibility")
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                product.compatTags.forEach { tag ->
                                    Surface(
                                        color = TacticalSurface,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, TacticalBorder),
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Batch & Authenticity Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_verify_batch_card")
                            .clickable { onVerifyBatch(product.batchCode) },
                        color = if (isSniper) SniperDeep.copy(alpha = 0.5f) else TacticalCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Batch authenticity verified",
                                    tint = if (isSniper) SniperBright else OliveBright,
                                    modifier = Modifier.size(26.dp),
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "BATCH & AUTHENTICITY",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = product.batchCode,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (isSniper) SniperBright else OliveBright,
                                            letterSpacing = 0.8.sp,
                                        ),
                                    )
                                    Text(
                                        text = "Barcode ${product.barcode} · Tap to verify lot",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Open batch scanner",
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                item {
                    DisclaimerBanner(text = stringResource(R.string.legal_notice))
                }
            }

            // Sticky Add to Cart Bottom Bar
            HorizontalDivider(color = TacticalBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TacticalSurface)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuantityStepper(
                    quantity = quantity,
                    onIncrement = { quantity++ },
                    onDecrement = { if (quantity > 1) quantity-- },
                    testTagPrefix = "detail_qty",
                )
                PrimaryTacticalButton(
                    text = "Add · ${Pricing.formatPhp(product.pricePhp * quantity)}",
                    onClick = { viewModel.addToCart(product.id, quantity) },
                    containerColor = if (isSniper) SniperBlue else OlivePrimary,
                    contentColor = if (isSniper) TacticalCharcoal else PureWhite,
                    testTag = "detail_add_to_cart",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
