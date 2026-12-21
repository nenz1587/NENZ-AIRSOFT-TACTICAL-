package com.example.data

object BatchesData {
    val demoCodes: List<Pair<String, String>> = listOf(
        "NENZ-048-26Q4-8821" to "0.48g Sniper",
        "NENZ-032-26Q4-3319" to "0.32g Match",
        "NENZ-GG12-26Q4-7709" to "12KG Gas",
        "NENZ-028-25Q2-0911" to "Advisory Lot",
        "FAKE-999-0000" to "Invalid Test",
    )

    private val records: List<BatchRecord> = listOf(
        BatchRecord(
            code = "NENZ-048-26Q4-8821",
            productId = "bb-048",
            productName = "NENZ 0.48g Sniper Grade Bio-PLA BBs",
            sku = "NZ-SN48-1000",
            manufacturedDate = "Oct 2026",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "5.950mm ±0.008mm",
            roundnessRating = "99.97% Sniper Pass",
        ),
        BatchRecord(
            code = "NENZ-045-26Q4-6620",
            productId = "bb-045",
            productName = "NENZ 0.45g Bio-PLA Heavy Sniper BBs",
            sku = "NZ-BB45-1500",
            manufacturedDate = "Oct 2026",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "5.951mm ±0.009mm",
            roundnessRating = "99.95% Optical Pass",
        ),
        BatchRecord(
            code = "NENZ-040-26Q4-5508",
            productId = "bb-040",
            productName = "NENZ 0.40g Bio-PLA Marksman BBs",
            sku = "NZ-BB40-2000",
            manufacturedDate = "Sep 2026",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "5.950mm ±0.009mm",
            roundnessRating = "99.94% Optical Pass",
        ),
        BatchRecord(
            code = "NENZ-036-26Q4-4412",
            productId = "bb-036",
            productName = "NENZ 0.36g Bio-PLA DMR BBs",
            sku = "NZ-BB36-2700",
            manufacturedDate = "Sep 2026",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "5.952mm ±0.010mm",
            roundnessRating = "99.93% Optical Pass",
        ),
        BatchRecord(
            code = "NENZ-032-26Q4-3319",
            productId = "bb-032",
            productName = "NENZ 0.32g Bio-PLA Competition BBs",
            sku = "NZ-BB32-3100",
            manufacturedDate = "Nov 2026",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "5.950mm ±0.009mm",
            roundnessRating = "99.94% Optical Pass",
        ),
        BatchRecord(
            code = "NENZ-030-26Q4-2218",
            productId = "bb-030",
            productName = "NENZ 0.30g Bio-PLA Precision BBs",
            sku = "NZ-BB30-3300",
            manufacturedDate = "Oct 2026",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "5.951mm ±0.010mm",
            roundnessRating = "99.92% Optical Pass",
        ),
        BatchRecord(
            code = "NENZ-028-26Q4-1042",
            productId = "bb-028",
            productName = "NENZ 0.28g Bio-PLA Match BBs",
            sku = "NZ-BB28-3500",
            manufacturedDate = "Nov 2026",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "5.951mm ±0.010mm",
            roundnessRating = "99.92% Optical Pass",
        ),
        BatchRecord(
            code = "NENZ-GG09-26Q3-4015",
            productId = "gas-9kg",
            productName = "NENZ 9KG Green Gas (Silicone Added)",
            sku = "NZ-GG09-500",
            manufacturedDate = "Aug 2026",
            facility = "Batangas Fill Line #2, PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "9.0 KG/cm² @ 25°C",
            roundnessRating = "Valve Leak Test Passed",
        ),
        BatchRecord(
            code = "NENZ-GG12-26Q4-7709",
            productId = "gas-12kg",
            productName = "NENZ 12KG Green Gas (Silicone Added)",
            sku = "NZ-GG12-500",
            manufacturedDate = "Oct 2026",
            facility = "Batangas Fill Line #2, PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "12.0 KG/cm² @ 25°C",
            roundnessRating = "Valve Leak Test Passed",
        ),
        BatchRecord(
            code = "NENZ-BK50-26Q4-5011",
            productId = "buck-50",
            productName = "NENZ 50° Hop-Up Bucking — Tan",
            sku = "NZ-BK50-TAN",
            manufacturedDate = "Oct 2026",
            facility = "Laguna Mold Cell A, PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "Shore A 50° ±1.5°",
            roundnessRating = "Lip Concentricity OK",
        ),
        BatchRecord(
            code = "NENZ-BK60-26Q4-6012",
            productId = "buck-60",
            productName = "NENZ 60° Hop-Up Bucking — Olive",
            sku = "NZ-BK60-OLV",
            manufacturedDate = "Oct 2026",
            facility = "Laguna Mold Cell A, PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "Shore A 60° ±1.5°",
            roundnessRating = "Lip Concentricity OK",
        ),
        BatchRecord(
            code = "NENZ-BK70-26Q4-7013",
            productId = "buck-70",
            productName = "NENZ 70° Hop-Up Bucking — Slate",
            sku = "NZ-BK70-SLT",
            manufacturedDate = "Oct 2026",
            facility = "Laguna Mold Cell A, PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "Shore A 70° ±1.5°",
            roundnessRating = "Lip Concentricity OK",
        ),
        BatchRecord(
            code = "NENZ-BK80-26Q4-8014",
            productId = "buck-80",
            productName = "NENZ 80° Hop-Up Bucking — Crimson",
            sku = "NZ-BK80-CRM",
            manufacturedDate = "Nov 2026",
            facility = "Laguna Mold Cell A, PH",
            status = BatchStatus.AUTHENTIC,
            qcDiameter = "Shore A 80° ±1.5°",
            roundnessRating = "Lip Concentricity OK",
        ),
        // Sample Advisory Lot (aged bio-PLA moisture warning)
        BatchRecord(
            code = "NENZ-028-25Q2-0911",
            productId = "bb-028",
            productName = "NENZ 0.28g Bio-PLA Match BBs",
            sku = "NZ-BB28-3500",
            manufacturedDate = "May 2025",
            facility = "Calamba QC Hub, Laguna PH",
            status = BatchStatus.ADVISORY,
            qcDiameter = "5.951mm ±0.010mm",
            roundnessRating = "Passed — Check Pouch Seal",
            advisoryNote = "Aged Bio-PLA lot (>18 months). Inspect resealable pouch for humidity swelling before loading into tightbore 6.01mm barrels.",
        ),
    )

    fun lookup(rawInput: String): BatchRecord? {
        val cleaned = rawInput.trim().uppercase()
        if (cleaned.isEmpty()) return null
        // Also support matching by product barcode directly!
        val directBatch = records.find { it.code.equals(cleaned, ignoreCase = true) }
        if (directBatch != null) return directBatch
        val byBarcode = CatalogData.products.find { it.barcode == cleaned }
        if (byBarcode != null) {
            return records.find { it.code.equals(byBarcode.batchCode, ignoreCase = true) }
        }
        return null
    }
}
