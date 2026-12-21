package com.example.data

import java.text.NumberFormat
import java.util.Locale

object Pricing {
    private val phpFormat: NumberFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-PH")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    fun formatPhp(amount: Int): String = "₱${phpFormat.format(amount)}"

    fun computeTotals(
        items: List<CartItemWithProduct>,
        shipping: ShippingOption,
        payment: PaymentMethod,
    ): OrderTotals {
        val subtotal = items.sumOf { it.lineTotalPhp }
        val shippingFee = if (items.isEmpty()) 0 else shipping.feePhp
        val codFee = if (items.isEmpty()) 0 else payment.codFeePhp
        return OrderTotals(
            subtotalPhp = subtotal,
            shippingPhp = shippingFee,
            codFeePhp = codFee,
            totalPhp = subtotal + shippingFee + codFee,
        )
    }

    fun paymentInstructions(method: PaymentMethod, ref: String, totalPhp: Int): String {
        val formattedTotal = formatPhp(totalPhp)
        return when (method) {
            PaymentMethod.GCASH ->
                "Send $formattedTotal via GCash to 0917-555-6369 (NENZ TACTICAL PH). Use reference $ref in the message field. Orders ship after confirmation (PayMongo webhook ready)."
            PaymentMethod.MAYA ->
                "Transfer $formattedTotal via Maya / QR Ph to @nenztacticalph. Include reference $ref so dispatch verifies instantly (Xendit/PayMongo ready)."
            PaymentMethod.BANK_TRANSFER ->
                "InstaPay $formattedTotal to BPI Acct 0041-8892-14 or BDO Acct 0065-4210-88 under NENZ Tactical Consumables. Put $ref in remarks."
            PaymentMethod.COD ->
                "Prepare exact amount of $formattedTotal for the courier on delivery. Ensure your mobile number is reachable for rider SMS coordination."
        }
    }
}

data class OrderTotals(
    val subtotalPhp: Int,
    val shippingPhp: Int,
    val codFeePhp: Int,
    val totalPhp: Int,
)
