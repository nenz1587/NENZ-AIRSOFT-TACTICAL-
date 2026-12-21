package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CatalogData
import com.example.data.Pricing
import com.example.data.Product
import com.example.data.ProductCategory
import com.example.ui.NenzViewModel
import com.example.ui.components.CrosshairIcon
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.HexBackdrop
import com.example.ui.components.PHFlagBadge
import com.example.ui.components.ProductArt
import com.example.ui.components.SectionHeader
import com.example.ui.components.SniperBadge
import com.example.ui.components.TacticalFilterChip
import com.example.ui.theme.OliveBright
import com.example.ui.theme.OliveLight
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SniperBlue
import com.example.ui.theme.SniperBright
import com.example.ui.theme.SniperDeep
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalCharcoal
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CatalogScreen(
    viewModel: NenzViewModel,
    onProductClick: (String) -> Unit,
    onQuickVerifyClick: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val state by viewModel.catalogState.collectAsStateWithLifecycle()

    val filteredProducts = remember(state.searchQuery, state.selectedCategory) {
        val q = state.searchQuery.trim().lowercase()
        CatalogData.products.filter { product ->
            val categoryMatch = when (state.selectedCategory) {
                null -> true
                ProductCategory.BBS -> product.category == ProductCategory.BBS || product.category == ProductCategory.SNIPER
                else -> product.category == state.selectedCategory
            }
            val queryMatch = q.isEmpty() ||
                product.name.lowercase().contains(q) ||
                product.sku.lowercase().contains(q) ||
                product.subtitle.lowercase().contains(q) ||
                product.compatTags.any { it.lowercase().contains(q) }
            categoryMatch && queryMatch
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalCharcoal),
    ) {
        HexBackdrop(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("catalog_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Brand Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CrosshairIcon(size = 30.dp, color = OliveLight, centerDotColor = SniperBlue)
                        Column {
                            Text(
                                text = "NENZ TACTICAL",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp,
                                ),
                                color = TextPrimary,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PHFlagBadge(width = 18.dp, height = 11.dp)
                                Text(
                                    text = stringResource(R.string.brand_tagline),
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                                    color = OliveBright,
                                )
                            }
                        }
                    }

                    Surface(
                        color = TacticalCard,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                        modifier = Modifier
                            .testTag("catalog_verify_shortcut")
                            .clickable(onClick = onQuickVerifyClick),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Verify batch code",
                                tint = OliveBright,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "VERIFY",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                            )
                        }
                    }
                }
            }

            // Hero Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(178.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, TacticalBorder, RoundedCornerShape(18.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_tactical),
                        contentDescription = "NENZ Tactical precision airsoft BBs hero banner",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        TacticalCharcoal.copy(alpha = 0.94f),
                                        TacticalCharcoal.copy(alpha = 0.72f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SniperBadge(text = "5.95MM ±0.01 · BIO-PLA")
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "MATCH-GRADE\nCONSUMABLES",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    lineHeight = 27.sp,
                                    letterSpacing = 0.8.sp,
                                ),
                                color = PureWhite,
                            )
                            Text(
                                text = "0.28g–0.48g BBs · 9/12KG Gas · 50°–80° Buckings",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            // Search Field
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search catalog",
                            tint = OliveLight,
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = TextSecondary,
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = TacticalSurface,
                        unfocusedContainerColor = TacticalSurface,
                        focusedBorderColor = OliveLight,
                        unfocusedBorderColor = TacticalBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = OliveLight,
                    ),
                )
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        TacticalFilterChip(
                            label = "All (13)",
                            selected = state.selectedCategory == null,
                            onClick = { viewModel.onCategorySelected(null) },
                            testTag = "filter_all",
                        )
                    }
                    items(ProductCategory.entries) { cat ->
                        val isSniper = cat == ProductCategory.SNIPER
                        TacticalFilterChip(
                            label = cat.label,
                            selected = state.selectedCategory == cat,
                            onClick = { viewModel.onCategorySelected(cat) },
                            accentColor = if (isSniper) SniperBlue else OliveLight,
                            accentBg = if (isSniper) SniperDeep else OlivePrimary.copy(alpha = 0.45f),
                            testTag = "filter_${cat.name.lowercase()}",
                        )
                    }
                }
            }

            // Sniper Tier Spotlight (only when browsing All or Sniper and no search)
            if (state.searchQuery.isBlank() && (state.selectedCategory == null || state.selectedCategory == ProductCategory.SNIPER)) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sniper_spotlight_card")
                            .clickable { onProductClick("bb-048") },
                        shape = RoundedCornerShape(16.dp),
                        color = SniperDeep.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, SniperBlue.copy(alpha = 0.6f)),
                    ) {
                        Box(modifier = Modifier.height(118.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sniper_tier),
                                contentDescription = "0.48g Sniper Grade BBs macro",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                alpha = 0.55f,
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                SniperDeep.copy(alpha = 0.94f),
                                                SniperDeep.copy(alpha = 0.55f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    SniperBadge("FLAGSHIP 0.48G TIER")
                                    Text(
                                        text = "0.48g Sniper Grade Bio-PLA",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = "Batch-logged · 1,000 rds · Triple laser QC",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SniperBright,
                                    )
                                }
                                Text(
                                    text = Pricing.formatPhp(950),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SniperBright,
                                )
                            }
                        }
                    }
                }
            }

            // Category Visual Strip (when viewing All)
            if (state.searchQuery.isBlank() && state.selectedCategory == null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VisualCategoryCard(
                            title = "GBB GREEN GAS",
                            subtitle = "9KG & 12KG + Silicone",
                            imageRes = R.drawable.img_gbb_showcase,
                            accentColor = TacticalAmber,
                            onClick = { viewModel.onCategorySelected(ProductCategory.GREEN_GAS) },
                            modifier = Modifier.weight(1f),
                        )
                        VisualCategoryCard(
                            title = "HOP-UP BUCKINGS",
                            subtitle = "50° · 60° · 70° · 80°",
                            imageRes = R.drawable.img_hopup_detail,
                            accentColor = OliveBright,
                            onClick = { viewModel.onCategorySelected(ProductCategory.BUCKINGS) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Results Header
            item {
                SectionHeader(
                    title = state.selectedCategory?.label ?: "Full Catalog",
                    subtitle = "${filteredProducts.size} SKU${if (filteredProducts.size == 1) "" else "s"} ready for PH dispatch",
                )
            }

            if (filteredProducts.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TacticalCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CrosshairIcon(size = 36.dp, color = TextMuted, centerDotColor = OliveLight)
                            Text(
                                text = "No matching consumables",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Try searching for \"0.48\", \"12KG\", \"VSR\", or clear filters.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                            )
                        }
                    }
                }
            } else {
                items(filteredProducts, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        onClick = { onProductClick(product.id) },
                        onQuickAdd = { viewModel.addToCart(product.id, 1) },
                    )
                }
            }

            // Legal Notice
            item {
                DisclaimerBanner(
                    text = stringResource(R.string.legal_notice),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun VisualCategoryCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, TacticalBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, TacticalCharcoal.copy(alpha = 0.92f)),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onQuickAdd: () -> Unit,
) {
    val isSniper = product.isSniperTier
    val borderColor = if (isSniper) SniperBlue.copy(alpha = 0.65f) else TacticalBorder
    val containerColor = if (isSniper) Color(0xFF17242E) else TacticalCard

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductArt(
                product = product,
                compact = true,
                modifier = Modifier.size(90.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isSniper) {
                        SniperBadge("0.48G SNIPER")
                    } else {
                        Text(
                            text = product.sku,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                }
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSniper) SniperBright.copy(alpha = 0.9f) else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = Pricing.formatPhp(product.pricePhp),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isSniper) SniperBright else OliveBright,
                    )

                    Surface(
                        color = if (isSniper) SniperDeep else OlivePrimary.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isSniper) SniperBlue else OliveLight.copy(alpha = 0.6f)),
                    ) {
                        IconButton(
                            onClick = onQuickAdd,
                            modifier = Modifier.testTag("quick_add_${product.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = "Add ${product.shortName} to cart",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
