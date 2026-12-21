package com.example.data

enum class ProductCategory(val label: String) {
    BBS("BBs"),
    SNIPER("0.48g Sniper"),
    GREEN_GAS("Green Gas"),
    BUCKINGS("Buckings"),
}

data class Product(
    val id: String,
    val sku: String,
    val name: String,
    val shortName: String,
    val category: ProductCategory,
    val pricePhp: Int,
    val subtitle: String,
    val description: String,
    val batchCode: String,
    val barcode: String,
    val specs: List<Pair<String, String>>,
    val weightGrams: Double? = null,
    val weightLabel: String? = null,
    val roundsCount: Int? = null,
    val pressureKg: Int? = null,
    val volumeMl: Int? = null,
    val shoreHardness: Int? = null,
    val colorName: String? = null,
    val compatTags: List<String> = emptyList(),
    val warnings: List<String> = emptyList(),
    val isSniperTier: Boolean = false,
    val inStock: Boolean = true,
)

enum class PhRegion(val label: String) {
    ALL("All PH"),
    LUZON("Luzon"),
    VISAYAS("Visayas"),
    MINDANAO("Mindanao"),
}

data class Dealer(
    val id: String,
    val name: String,
    val region: PhRegion,
    val city: String,
    val address: String,
    val phone: String,
    val hours: String,
    val lat: Double,
    val lng: Double,
    val carriedLines: List<String>,
    val isFlagship: Boolean = false,
)

enum class BatchStatus {
    AUTHENTIC,
    ADVISORY,
    NOT_FOUND,
}

data class BatchRecord(
    val code: String,
    val productId: String,
    val productName: String,
    val sku: String,
    val manufacturedDate: String,
    val facility: String,
    val status: BatchStatus,
    val qcDiameter: String,
    val roundnessRating: String,
    val advisoryNote: String? = null,
)

sealed interface VerifyOutcome {
    data object Idle : VerifyOutcome
    data object Loading : VerifyOutcome
    data class Authentic(val record: BatchRecord) : VerifyOutcome
    data class Advisory(val record: BatchRecord) : VerifyOutcome
    data class NotFound(val queriedCode: String) : VerifyOutcome
}

enum class ShippingOption(
    val label: String,
    val eta: String,
    val feePhp: Int,
) {
    METRO_MANILA("Metro Manila Same/Next Day", "1–2 business days", 120),
    LUZON_PROVINCIAL("Luzon Provincial (LBC/J&T)", "2–4 business days", 180),
    VISMIN("Visayas / Mindanao", "4–7 business days", 260),
    DEALER_PICKUP("Authorized Dealer Pickup", "Ready within 24 hrs", 0),
}

enum class PaymentMethod(
    val label: String,
    val subtitle: String,
    val codFeePhp: Int = 0,
) {
    GCASH("GCash", "Instant PHP e-wallet QR / reference", 0),
    MAYA("Maya", "Instant Maya wallet / QR Ph", 0),
    BANK_TRANSFER("Bank Transfer", "BPI / BDO / UnionBank InstaPay", 0),
    COD("Cash on Delivery", "Pay courier upon delivery (+₱60 fee)", 60),
}

data class BuyerInfo(
    val fullName: String = "",
    val mobile: String = "",
    val addressLine: String = "",
    val city: String = "",
    val notes: String = "",
)

data class CartItemWithProduct(
    val product: Product,
    val quantity: Int,
) {
    val lineTotalPhp: Int get() = product.pricePhp * quantity
}

data class OrderReceipt(
    val referenceCode: String,
    val createdAtLabel: String,
    val buyerName: String,
    val buyerMobile: String,
    val deliveryAddress: String,
    val shippingLabel: String,
    val paymentMethod: PaymentMethod,
    val paymentInstructions: String,
    val itemCount: Int,
    val subtotalPhp: Int,
    val shippingPhp: Int,
    val codFeePhp: Int,
    val totalPhp: Int,
    val summaryItems: String,
)
