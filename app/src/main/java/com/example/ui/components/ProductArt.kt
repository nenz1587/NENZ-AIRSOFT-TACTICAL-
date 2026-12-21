package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.data.ProductCategory
import com.example.ui.theme.OliveDeep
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
import com.example.ui.theme.TacticalCharcoal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProductArt(
    product: Product,
    modifier: Modifier = Modifier,
    showBack: Boolean = false,
    compact: Boolean = false,
) {
    when (product.category) {
        ProductCategory.BBS, ProductCategory.SNIPER -> BBBagArt(
            product = product,
            showBack = showBack,
            compact = compact,
            modifier = modifier,
        )
        ProductCategory.GREEN_GAS -> GasCanArt(
            product = product,
            compact = compact,
            modifier = modifier,
        )
        ProductCategory.BUCKINGS -> BuckingArt(
            product = product,
            compact = compact,
            modifier = modifier,
        )
    }
}

@Composable
fun BBBagArt(
    product: Product,
    showBack: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val isSniper = product.isSniperTier
    val accent = if (isSniper) SniperBlue else OliveLight
    val accentBright = if (isSniper) SniperBright else OliveLight
    val pouchTop = if (isSniper) SniperDeep else OliveDeep
    val pouchBottom = Color(0xFF141716)
    val weightText = product.weightLabel ?: "0.28g"

    Box(
        modifier = modifier
            .aspectRatio(if (compact) 1f else 0.86f)
            .clip(RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF202522), TacticalCharcoal),
                ),
            )
            .border(
                width = 1.dp,
                color = if (isSniper) SniperBlue.copy(alpha = 0.55f) else TacticalBorder,
                shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
            )
            .semantics { contentDescription = "${product.name} packaging ${if (showBack) "back" else "front"}" },
        contentAlignment = Alignment.Center,
    ) {
        // Subtle glow ring behind pouch
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.48f),
                    radius = size.minDimension * 0.52f,
                ),
            )
        }

        // Stand-up pouch silhouette
        val pouchPaddingH = if (compact) 14.dp else 32.dp
        val pouchPaddingV = if (compact) 10.dp else 20.dp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = pouchPaddingH, vertical = pouchPaddingV)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(Brush.verticalGradient(listOf(pouchTop, pouchBottom)))
                .border(
                    width = 1.2.dp,
                    color = accent.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 12.dp, bottomEnd = 12.dp),
                ),
        ) {
            if (!showBack) {
                // FRONT PACKAGING
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (compact) 7.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Zip-seal line + origin header
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (compact) 2.dp else 3.dp)
                                .background(accent.copy(alpha = 0.55f)),
                        )
                        Spacer(modifier = Modifier.height(if (compact) 4.dp else 10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 6.dp),
                        ) {
                            CrosshairIcon(
                                size = if (compact) 12.dp else 18.dp,
                                color = accentBright,
                                centerDotColor = if (isSniper) PureWhite else SniperBlue,
                            )
                            Text(
                                text = "NENZ",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = if (compact) 9.sp else 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = if (compact) 1.sp else 2.2.sp,
                                ),
                                color = PureWhite,
                            )
                        }
                    }

                    // Weight display
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = weightText,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = if (compact) 18.sp else 46.sp,
                                lineHeight = if (compact) 20.sp else 48.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isSniper) SniperBright else PureWhite,
                        )
                        if (!compact) {
                            Text(
                                text = if (isSniper) "SNIPER GRADE BIO-PLA" else "MATCH GRADE BIO-PLA",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = accentBright,
                            )
                        }
                    }

                    // Bottom spec strip
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 6.dp),
                    ) {
                        if (!compact) {
                            // BB sphere graphic strip
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                repeat(5) { idx ->
                                    val dotSize = if (idx == 2) 10.dp else 7.dp
                                    Box(
                                        modifier = Modifier
                                            .size(dotSize)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(PureWhite, Color(0xFFB5BDC2)),
                                                ),
                                            ),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(accent.copy(alpha = 0.2f))
                                .padding(vertical = if (compact) 2.dp else 5.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (compact) "${product.roundsCount ?: 3000} RDS" else "5.95MM ±0.01 · ${product.roundsCount ?: 3000} RDS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = if (compact) 7.5.sp else 11.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Clip,
                            )
                        }
                        if (!compact) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                PHFlagBadge(width = 22.dp, height = 14.dp)
                                Text(
                                    text = "SKU ${product.sku}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }
                }
            } else {
                // BACK PACKAGING (Barcode, batch stamp, specs, biodegradable notes)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "BACK LABEL · QC SPEC",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = accentBright,
                            )
                            PHFlagBadge(width = 20.dp, height = 13.dp)
                        }
                        Text(
                            text = "Biodegradable PLA resin · Triple-polished seamless finish · Moisture-sealed zip pouch for tropical PH humidity.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 14.sp),
                            color = TextSecondary,
                        )
                    }

                    // Batch stamp box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0E100F))
                            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "BATCH / AUTH CODE",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TextMuted,
                            )
                            Text(
                                text = product.batchCode,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (isSniper) SniperBright else OliveLight,
                                    letterSpacing = 1.sp,
                                ),
                            )
                            Text(
                                text = "TOLERANCE: 5.95mm ±0.01mm · LASER INSPECTED",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                color = TextSecondary,
                            )
                        }
                    }

                    // Barcode block
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(PureWhite)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BarcodeBars(
                            seed = product.sku.hashCode(),
                            height = 38.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = product.barcode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TacticalCharcoal,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.6.sp,
                            ),
                        )
                    }

                    Text(
                        text = "FOR 18+ SANCTIONED AIRSOFT USE ONLY · KEEP DRY",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = TacticalAmber,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun BarcodeBars(
    seed: Int,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.height(height)) {
        val barCount = 46
        val step = size.width / barCount
        var rng = seed.let { if (it == 0) 1337 else kotlin.math.abs(it) }
        for (i in 0 until barCount) {
            rng = (rng * 1103515245 + 12345) and 0x7fffffff
            val drawBar = (i == 0 || i == 1 || i == barCount - 1 || i == barCount - 2) || (rng % 3 != 0)
            if (drawBar) {
                val widthFactor = if (rng % 5 == 0) 0.78f else 0.45f
                drawRect(
                    color = Color(0xFF141615),
                    topLeft = Offset(i * step, 0f),
                    size = Size(step * widthFactor, size.height),
                )
            }
        }
    }
}

@Composable
fun GasCanArt(
    product: Product,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val is12Kg = product.pressureKg == 12
    val accent = if (is12Kg) TacticalAmber else OliveLight
    val bodyTop = if (is12Kg) Color(0xFF3A301F) else Color(0xFF2D3423)
    val bodyBottom = Color(0xFF161918)

    Box(
        modifier = modifier
            .aspectRatio(if (compact) 1f else 0.86f)
            .clip(RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF202421), TacticalCharcoal)))
            .border(1.dp, TacticalBorder, RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .semantics { contentDescription = "${product.name} canister" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val canW = w * (if (compact) 0.46f else 0.42f)
            val canLeft = (w - canW) / 2f
            val canTop = h * 0.24f
            val canH = h * 0.64f

            // Glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w / 2f, h * 0.52f),
                    radius = w * 0.48f,
                ),
            )

            // Nozzle tip
            val nozzleW = canW * 0.12f
            drawRoundRect(
                color = Color(0xFFC0C6C1),
                topLeft = Offset((w - nozzleW) / 2f, h * 0.11f),
                size = Size(nozzleW, h * 0.08f),
                cornerRadius = CornerRadius(3f, 3f),
            )
            // Crimp collar
            drawRoundRect(
                color = Color(0xFF5D635F),
                topLeft = Offset((w - canW * 0.46f) / 2f, h * 0.18f),
                size = Size(canW * 0.46f, h * 0.07f),
                cornerRadius = CornerRadius(6f, 6f),
            )
            // Dome shoulder
            drawArc(
                brush = Brush.horizontalGradient(listOf(bodyBottom, bodyTop, Color(0xFF474E46), bodyBottom)),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(canLeft, canTop - canW * 0.26f),
                size = Size(canW, canW * 0.52f),
            )
            // Main cylinder
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(bodyBottom, bodyTop, Color(0xFF4C5447), bodyTop, bodyBottom),
                ),
                topLeft = Offset(canLeft, canTop),
                size = Size(canW, canH),
                cornerRadius = CornerRadius(14f, 14f),
            )
            // Accent band
            drawRect(
                color = accent.copy(alpha = 0.85f),
                topLeft = Offset(canLeft, canTop + canH * 0.68f),
                size = Size(canW, canH * 0.11f),
            )
            // Rim border
            drawRoundRect(
                color = accent.copy(alpha = 0.4f),
                topLeft = Offset(canLeft, canTop),
                size = Size(canW, canH),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(width = 1.5f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (compact) 16.dp else 44.dp, bottom = if (compact) 10.dp else 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "NENZ",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 7.sp else 11.sp,
                    letterSpacing = 1.4.sp,
                ),
                color = TextSecondary,
            )
            Text(
                text = "${product.pressureKg ?: 9}KG",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (compact) 14.sp else 30.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (is12Kg) TacticalAmber else PureWhite,
            )
            if (!compact) {
                Text(
                    text = "GREEN GAS",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "+ SILICONE OIL",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                )
            }
        }
    }
}

@Composable
fun BuckingArt(
    product: Product,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val shoreColor = when (product.shoreHardness) {
        50 -> ShoreTan
        60 -> ShoreOlive
        70 -> ShoreSlate
        80 -> ShoreCrimson
        else -> OliveLight
    }

    Box(
        modifier = modifier
            .aspectRatio(if (compact) 1f else 0.86f)
            .clip(RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF202421), TacticalCharcoal)))
            .border(1.dp, shoreColor.copy(alpha = 0.5f), RoundedCornerShape(if (compact) 12.dp else 16.dp))
            .semantics { contentDescription = "${product.name} hop-up bucking" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(shoreColor.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w / 2f, h * 0.48f),
                    radius = w * 0.52f,
                ),
            )

            // Bucking cylindrical sleeve cutaway
            val sleeveW = w * 0.54f
            val sleeveH = h * 0.26f
            val left = (w - sleeveW) / 2f
            val top = h * 0.34f

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(shoreColor.copy(alpha = 0.95f), shoreColor.copy(alpha = 0.58f), shoreColor.copy(alpha = 0.85f)),
                ),
                topLeft = Offset(left, top),
                size = Size(sleeveW, sleeveH),
                cornerRadius = CornerRadius(sleeveH * 0.4f, sleeveH * 0.4f),
            )

            // Sealing ribs
            val ribCount = 4
            for (i in 1..ribCount) {
                val x = left + sleeveW * (0.28f + i * 0.14f)
                drawLine(
                    color = Color.Black.copy(alpha = 0.28f),
                    start = Offset(x, top + sleeveH * 0.08f),
                    end = Offset(x, top + sleeveH * 0.92f),
                    strokeWidth = if (compact) 2f else 4f,
                )
            }

            // Inner bore opening ellipse
            drawOval(
                color = TacticalCharcoal,
                topLeft = Offset(left - sleeveH * 0.14f, top + sleeveH * 0.14f),
                size = Size(sleeveH * 0.48f, sleeveH * 0.72f),
            )
            // Internal contact patch nub highlight
            val nubPath = Path().apply {
                moveTo(left + sleeveH * 0.02f, top + sleeveH * 0.22f)
                lineTo(left + sleeveH * 0.24f, top + sleeveH * 0.30f)
                lineTo(left + sleeveH * 0.24f, top + sleeveH * 0.42f)
                lineTo(left + sleeveH * 0.02f, top + sleeveH * 0.36f)
                close()
            }
            drawPath(nubPath, color = PureWhite.copy(alpha = 0.45f))
            drawOval(
                color = shoreColor.copy(alpha = 0.9f),
                topLeft = Offset(left - sleeveH * 0.14f, top + sleeveH * 0.14f),
                size = Size(sleeveH * 0.48f, sleeveH * 0.72f),
                style = Stroke(width = if (compact) 2.5f else 5f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compact) 8.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "HOP-UP BUCKING",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (compact) 7.sp else 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                ),
                color = shoreColor,
            )
            Text(
                text = "${product.shoreHardness ?: 60}° ${product.colorName?.uppercase() ?: ""}".trim(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (compact) 11.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = TextPrimary,
            )
        }
    }
}
