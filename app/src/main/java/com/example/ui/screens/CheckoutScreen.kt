package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.PaymentMethod
import com.example.data.Pricing
import com.example.data.ShippingOption
import com.example.ui.NenzViewModel
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.PHFlagBadge
import com.example.ui.components.PrimaryTacticalButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.theme.OliveBright
import com.example.ui.theme.OliveLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ShoreCrimson
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalBorderSubtle
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalCharcoal
import com.example.ui.theme.TacticalSuccess
import com.example.ui.theme.TacticalSuccessDeep
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CheckoutScreen(
    viewModel: NenzViewModel,
    onBack: () -> Unit,
    onOrderCompleteHome: () -> Unit,
) {
    val items by viewModel.cartItems.collectAsStateWithLifecycle()
    val shipping by viewModel.shippingOption.collectAsStateWithLifecycle()
    val payment by viewModel.paymentMethod.collectAsStateWithLifecycle()
    val checkout by viewModel.checkoutState.collectAsStateWithLifecycle()

    val totals = Pricing.computeTotals(items, shipping, payment)
    val receipt = checkout.latestReceipt

    BackHandler {
        if (receipt != null) {
            viewModel.clearLatestReceipt()
            onOrderCompleteHome()
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalCharcoal),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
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
                    onClick = {
                        if (receipt != null) {
                            viewModel.clearLatestReceipt()
                            onOrderCompleteHome()
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier.testTag("checkout_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = TextPrimary,
                    )
                }
                Text(
                    text = if (receipt != null) "ORDER RECEIPT" else "CHECKOUT",
                    style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.sp),
                    color = TextPrimary,
                )
                Box(modifier = Modifier.padding(end = 12.dp)) {
                    PHFlagBadge(width = 24.dp, height = 15.dp)
                }
            }
            HorizontalDivider(color = TacticalBorderSubtle)

            if (receipt != null) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_receipt_card"),
                            color = TacticalSuccessDeep,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.2.dp, TacticalSuccess),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Order placed",
                                        tint = TacticalSuccess,
                                        modifier = Modifier.size(30.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "ORDER CONFIRMED",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp,
                                            ),
                                            color = TacticalSuccess,
                                        )
                                        Text(
                                            text = "Ref: ${receipt.referenceCode}",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                        )
                                    }
                                }
                                Text(
                                    text = receipt.createdAtLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                                HorizontalDivider(color = TacticalSuccess.copy(alpha = 0.25f))
                                SpecRow("Recipient", receipt.buyerName, PureWhite)
                                SpecRow("Mobile", receipt.buyerMobile)
                                SpecRow("Items", "${receipt.itemCount} unit(s)")
                                SpecRow("Shipping", receipt.shippingLabel)
                                SpecRow("Payment", receipt.paymentMethod.label)
                                SpecRow("Total Due", Pricing.formatPhp(receipt.totalPhp), TacticalSuccess)
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = TacticalCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SectionHeader(title = "${receipt.paymentMethod.label} Instructions")
                                Text(
                                    text = receipt.paymentInstructions,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Delivery: ${receipt.deliveryAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }

                    item {
                        DisclaimerBanner(text = stringResource(R.string.legal_notice))
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TacticalSurface)
                        .navigationBarsPadding()
                        .padding(16.dp),
                ) {
                    PrimaryTacticalButton(
                        text = "Back to Catalog",
                        onClick = {
                            viewModel.clearLatestReceipt()
                            onOrderCompleteHome()
                        },
                        testTag = "receipt_done_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Buyer Form
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = TacticalCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SectionHeader(title = "Recipient Details")
                                TacticalField(
                                    value = checkout.buyer.fullName,
                                    onValueChange = { v -> viewModel.updateBuyer { it.copy(fullName = v) } },
                                    label = "Full Name",
                                    placeholder = "Juan Dela Cruz",
                                    testTag = "checkout_name_input",
                                )
                                TacticalField(
                                    value = checkout.buyer.mobile,
                                    onValueChange = { v -> viewModel.updateBuyer { it.copy(mobile = v) } },
                                    label = "PH Mobile Number",
                                    placeholder = "0917 555 1234",
                                    keyboardType = KeyboardType.Phone,
                                    testTag = "checkout_mobile_input",
                                )
                                if (shipping != ShippingOption.DEALER_PICKUP) {
                                    TacticalField(
                                        value = checkout.buyer.addressLine,
                                        onValueChange = { v -> viewModel.updateBuyer { it.copy(addressLine = v) } },
                                        label = "Street / Barangay",
                                        placeholder = "123 Katipunan Ave, Brgy. Loyola",
                                        testTag = "checkout_address_input",
                                    )
                                }
                                TacticalField(
                                    value = checkout.buyer.city,
                                    onValueChange = { v -> viewModel.updateBuyer { it.copy(city = v) } },
                                    label = if (shipping == ShippingOption.DEALER_PICKUP) "Preferred Pickup Branch / City" else "City / Province",
                                    placeholder = "Quezon City, Metro Manila",
                                    testTag = "checkout_city_input",
                                )
                            }
                        }
                    }

                    // Payment Methods
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = TacticalCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                SectionHeader(
                                    title = "Payment Method",
                                    subtitle = "PHP e-wallets, bank transfer, or COD",
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                PaymentMethod.entries.forEachIndexed { idx, method ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("payment_${method.name.lowercase()}")
                                            .clickable { viewModel.selectPayment(method) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RadioButton(
                                            selected = payment == method,
                                            onClick = { viewModel.selectPayment(method) },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = OliveBright,
                                                unselectedColor = TextMuted,
                                            ),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = method.label,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = TextPrimary,
                                            )
                                            Text(
                                                text = method.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted,
                                            )
                                        }
                                    }
                                    if (idx < PaymentMethod.entries.lastIndex) {
                                        HorizontalDivider(color = TacticalBorderSubtle)
                                    }
                                }
                            }
                        }
                    }

                    // 18+ Legal Gate
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.setAgeConfirmed(!checkout.ageConfirmed) },
                            color = TacticalCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (checkout.ageConfirmed) OliveLight else TacticalBorder,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Checkbox(
                                    checked = checkout.ageConfirmed,
                                    onCheckedChange = viewModel::setAgeConfirmed,
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = OliveLight,
                                        uncheckedColor = TextMuted,
                                        checkmarkColor = PureWhite,
                                    ),
                                    modifier = Modifier.testTag("checkout_age_gate_checkbox"),
                                )
                                Text(
                                    text = stringResource(R.string.age_gate_label),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(top = 10.dp, end = 6.dp),
                                )
                            }
                        }
                    }

                    // Error Message
                    checkout.errorMessage?.let { error ->
                        item {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = ShoreCrimson,
                            )
                        }
                    }

                    // Summary Totals
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = TacticalSurface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                SpecRow("Subtotal (${items.sumOf { it.quantity }} items)", Pricing.formatPhp(totals.subtotalPhp))
                                SpecRow("Shipping", if (totals.shippingPhp == 0) "FREE" else Pricing.formatPhp(totals.shippingPhp))
                                if (totals.codFeePhp > 0) {
                                    SpecRow("COD Fee", Pricing.formatPhp(totals.codFeePhp))
                                }
                                HorizontalDivider(color = TacticalBorder, modifier = Modifier.padding(vertical = 6.dp))
                                SpecRow("TOTAL DUE", Pricing.formatPhp(totals.totalPhp), OliveBright)
                            }
                        }
                    }

                    item {
                        DisclaimerBanner(text = stringResource(R.string.legal_notice))
                    }
                }

                // Bottom Confirm Bar
                HorizontalDivider(color = TacticalBorder)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(TacticalSurface)
                        .navigationBarsPadding()
                        .padding(16.dp),
                ) {
                    if (checkout.isSubmitting) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                color = OliveBright,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.size(10.dp))
                            Text(
                                text = "Generating order receipt…",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                            )
                        }
                    } else {
                        PrimaryTacticalButton(
                            text = "Confirm Order · ${Pricing.formatPhp(totals.totalPhp)}",
                            onClick = viewModel::submitOrder,
                            testTag = "checkout_confirm_button",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    testTag: String,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        label = { Text(label) },
        placeholder = { Text(placeholder, color = TextMuted) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = TacticalSurface,
            unfocusedContainerColor = TacticalSurface,
            focusedBorderColor = OliveLight,
            unfocusedBorderColor = TacticalBorder,
            focusedLabelColor = OliveBright,
            unfocusedLabelColor = TextMuted,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = OliveLight,
        ),
    )
}
