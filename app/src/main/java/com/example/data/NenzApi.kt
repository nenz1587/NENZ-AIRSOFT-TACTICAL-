package com.example.data

import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

/**
 * Clean async API layer mirroring NENZ Tactical REST contract:
 *   GET  /api/v1/batch/:code -> VerifyOutcome
 *   GET  /api/v1/dealers     -> List<Dealer>
 *   POST /api/v1/orders      -> OrderReceipt
 */
object NenzApi {
    suspend fun verifyBatch(rawCode: String): VerifyOutcome {
        delay(550)
        val record = BatchesData.lookup(rawCode)
        return when {
            record == null -> VerifyOutcome.NotFound(rawCode.trim().uppercase())
            record.status == BatchStatus.ADVISORY -> VerifyOutcome.Advisory(record)
            else -> VerifyOutcome.Authentic(record)
        }
    }

    suspend fun fetchDealers(region: PhRegion = PhRegion.ALL): List<Dealer> {
        delay(180)
        return if (region == PhRegion.ALL) {
            DealersData.dealers
        } else {
            DealersData.dealers.filter { it.region == region }
        }
    }

    suspend fun submitCheckout(
        items: List<CartItemWithProduct>,
        shipping: ShippingOption,
        payment: PaymentMethod,
        buyer: BuyerInfo,
    ): OrderReceipt {
        delay(950)
        val totals = Pricing.computeTotals(items, shipping, payment)
        val refNum = Random.nextInt(100000, 999999)
        val refCode = "NZ-${refNum}"
        val dateLabel = SimpleDateFormat("MMM d, yyyy · h:mm a", Locale.US).format(Date())
        val summary = items.joinToString(" · ") { "${it.quantity}× ${it.product.shortName}" }
        val addressText = if (shipping == ShippingOption.DEALER_PICKUP) {
            "Authorized Dealer Pickup (${buyer.city.ifBlank { "Quezon City Flagship" }})"
        } else {
            "${buyer.addressLine.trim()}, ${buyer.city.trim()}"
        }
        return OrderReceipt(
            referenceCode = refCode,
            createdAtLabel = dateLabel,
            buyerName = buyer.fullName.trim(),
            buyerMobile = buyer.mobile.trim(),
            deliveryAddress = addressText,
            shippingLabel = shipping.label,
            paymentMethod = payment,
            paymentInstructions = Pricing.paymentInstructions(payment, refCode, totals.totalPhp),
            itemCount = items.sumOf { it.quantity },
            subtotalPhp = totals.subtotalPhp,
            shippingPhp = totals.shippingPhp,
            codFeePhp = totals.codFeePhp,
            totalPhp = totals.totalPhp,
            summaryItems = summary,
        )
    }
}
