package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Pricing
import com.example.data.ShippingOption
import com.example.ui.NenzViewModel
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.HexBackdrop
import com.example.ui.components.PrimaryTacticalButton
import com.example.ui.components.ProductArt
import com.example.ui.components.QuantityStepper
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.theme.OliveBright
import com.example.ui.theme.OliveLight
import com.example.ui.theme.ShoreCrimson
import com.example.ui.theme.SniperBright
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalBorderSubtle
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalCharcoal
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CartScreen(
    viewModel: NenzViewModel,
    onBrowseCatalog: () -> Unit,
    onProductClick: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val items by viewModel.cartItems.collectAsStateWithLifecycle()
    val shipping by viewModel.shippingOption.collectAsStateWithLifecycle()
    val payment by viewModel.paymentMethod.collectAsStateWithLifecycle()
    val history by viewModel.orderHistory.collectAsStateWithLifecycle()

    val totals = Pricing.computeTotals(items, shipping, payment)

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
                bottom = contentPadding.calculateBottomPadding() + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "LOADOUT CART",
                        style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 0.8.sp),
                        color = TextPrimary,
                    )
                    Text(
                        text = "${items.sumOf { it.quantity }} item(s) saved locally on device",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            if (items.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TacticalCard,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Empty cart",
                                tint = TextMuted,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = stringResource(R.string.empty_cart_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.empty_cart_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            PrimaryTacticalButton(
                                text = stringResource(R.string.browse_catalog),
                                onClick = onBrowseCatalog,
                                testTag = "empty_cart_browse_button",
                            )
                        }
                    }
                }
            } else {
                items(items, key = { it.product.id }) { cartItem ->
                    val product = cartItem.product
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cart_item_${product.id}"),
                        color = TacticalCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProductArt(
                                product = product,
                                compact = true,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clickable { onProductClick(product.id) },
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = "${Pricing.formatPhp(product.pricePhp)} each",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted,
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.removeFromCart(product.id) },
                                        modifier = Modifier.testTag("cart_remove_${product.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Remove ${product.shortName}",
                                            tint = ShoreCrimson,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    QuantityStepper(
                                        quantity = cartItem.quantity,
                                        minValue = 1,
                                        onIncrement = { viewModel.setCartQuantity(product.id, cartItem.quantity + 1) },
                                        onDecrement = { viewModel.setCartQuantity(product.id, cartItem.quantity - 1) },
                                        testTagPrefix = "cart_qty_${product.id}",
                                    )
                                    Text(
                                        text = Pricing.formatPhp(cartItem.lineTotalPhp),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (product.isSniperTier) SniperBright else OliveBright,
                                    )
                                }
                            }
                        }
                    }
                }

                // Shipping Selection
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TacticalCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SectionHeader(
                                title = "Shipping Method",
                                subtitle = "Gas canisters require ground courier or pickup",
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            ShippingOption.entries.forEachIndexed { idx, option ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectShipping(option) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = shipping == option,
                                        onClick = { viewModel.selectShipping(option) },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = OliveBright,
                                            unselectedColor = TextMuted,
                                        ),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = option.eta,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted,
                                        )
                                    }
                                    Text(
                                        text = if (option.feePhp == 0) "FREE" else Pricing.formatPhp(option.feePhp),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (option.feePhp == 0) OliveBright else TextPrimary,
                                    )
                                }
                                if (idx < ShippingOption.entries.lastIndex) {
                                    HorizontalDivider(color = TacticalBorderSubtle)
                                }
                            }
                        }
                    }
                }

                // Totals Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TacticalCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, OliveLight.copy(alpha = 0.55f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            SectionHeader(title = "Order Summary")
                            Spacer(modifier = Modifier.height(6.dp))
                            SpecRow("Subtotal", Pricing.formatPhp(totals.subtotalPhp))
                            SpecRow("Shipping (${shipping.label})", if (totals.shippingPhp == 0) "FREE" else Pricing.formatPhp(totals.shippingPhp))
                            if (totals.codFeePhp > 0) {
                                SpecRow("COD Handling Fee", Pricing.formatPhp(totals.codFeePhp))
                            }
                            HorizontalDivider(color = TacticalBorder, modifier = Modifier.padding(vertical = 6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "ESTIMATED TOTAL",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                )
                                Text(
                                    text = Pricing.formatPhp(totals.totalPhp),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = OliveBright,
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            PrimaryTacticalButton(
                                text = "Proceed to Checkout",
                                onClick = onProceedToCheckout,
                                testTag = "proceed_to_checkout_button",
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Past Orders saved locally in Room
            if (history.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Recent Orders",
                        subtitle = "${history.size} receipt(s) saved on device",
                    )
                }
                items(history, key = { it.referenceCode }) { order ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = TacticalSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, TacticalBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Order receipt",
                                        tint = OliveLight,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = order.referenceCode,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = OliveBright,
                                    )
                                }
                                Text(
                                    text = Pricing.formatPhp(order.totalPhp),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary,
                                )
                            }
                            Text(
                                text = order.summaryItems,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "${order.paymentMethod.label} · ${order.createdAtLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                        }
                    }
                }
            }

            item {
                DisclaimerBanner(text = stringResource(R.string.legal_notice))
            }
        }
    }
}
