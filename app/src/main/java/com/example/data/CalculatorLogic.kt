package com.example.data

import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class InputMode(val label: String) {
    FPS("By FPS"),
    JOULES("By Joules"),
}

data class FieldLimitClass(
    val code: String,
    val name: String,
    val maxJoules: Double,
    val equivFps020: Int,
    val notes: String,
)

data class CalcResult(
    val bbWeightGrams: Double,
    val fps: Double,
    val mps: Double,
    val joules: Double,
    val equivFps020: Double,
    val fieldClass: FieldLimitClass,
    val recommendedShore: Int,
    val recommendedBbProduct: Product,
    val recommendedBuckingProduct: Product?,
    val effectiveRangeMeters: Int,
)

object CalculatorLogic {
    val bbWeights: List<Double> = listOf(0.20, 0.25, 0.28, 0.30, 0.32, 0.36, 0.40, 0.45, 0.48)

    val phFieldLimits: List<FieldLimitClass> = listOf(
        FieldLimitClass("CQB", "CQB / Speedsoft", 1.14, 350, "0m MED · Semi only indoors"),
        FieldLimitClass("OPEN", "Standard Field (AEG/GBB)", 1.49, 400, "5m MED · Common PH limit"),
        FieldLimitClass("DMR", "DMR (Semi-Locked)", 1.88, 450, "15m MED · Physical semi lock"),
        FieldLimitClass("SNIPER", "Bolt-Action Sniper", 2.81, 550, "20–30m MED · Sidearm required"),
        FieldLimitClass("OVER", "Over Typical PH Limit", 9.99, 600, "Chrono review required before play"),
    )

    private const val FPS_TO_MPS = 0.3048

    fun computeFromFps(weightGrams: Double, fps: Double): CalcResult {
        val clampedFps = fps.coerceIn(100.0, 650.0)
        val mps = clampedFps * FPS_TO_MPS
        val massKg = weightGrams / 1000.0
        val joules = 0.5 * massKg * mps * mps
        return buildResult(weightGrams, clampedFps, mps, joules)
    }

    fun computeFromJoules(weightGrams: Double, joules: Double): CalcResult {
        val clampedJ = joules.coerceIn(0.3, 3.6)
        val massKg = weightGrams / 1000.0
        val mps = sqrt((2.0 * clampedJ) / massKg)
        val fps = mps / FPS_TO_MPS
        return buildResult(weightGrams, fps, mps, clampedJ)
    }

    private fun buildResult(weightGrams: Double, fps: Double, mps: Double, joules: Double): CalcResult {
        val equiv020Mps = sqrt((2.0 * joules) / 0.00020)
        val equiv020Fps = equiv020Mps / FPS_TO_MPS

        val fieldClass = when {
            joules <= 1.14 -> phFieldLimits[0]
            joules <= 1.49 -> phFieldLimits[1]
            joules <= 1.88 -> phFieldLimits[2]
            joules <= 2.81 -> phFieldLimits[3]
            else -> phFieldLimits[4]
        }

        val shore = when {
            joules <= 1.05 -> 50
            joules <= 1.50 -> 60
            joules <= 2.15 -> 70
            else -> 80
        }

        val recommendedBbWeight = when {
            joules <= 1.05 -> 0.28
            joules <= 1.35 -> 0.30
            joules <= 1.60 -> 0.32
            joules <= 1.95 -> 0.36
            joules <= 2.25 -> 0.40
            joules <= 2.55 -> 0.45
            else -> 0.48
        }

        // Practical effective engagement range estimate (tuned hop-up)
        val rangeEst = (32 + joules * 21 + (weightGrams - 0.20) * 65).roundToInt().coerceIn(30, 105)

        return CalcResult(
            bbWeightGrams = weightGrams,
            fps = fps,
            mps = mps,
            joules = joules,
            equivFps020 = equiv020Fps,
            fieldClass = fieldClass,
            recommendedShore = shore,
            recommendedBbProduct = CatalogData.bbByClosestWeight(recommendedBbWeight),
            recommendedBuckingProduct = CatalogData.buckingByShore(shore),
            effectiveRangeMeters = rangeEst,
        )
    }
}
