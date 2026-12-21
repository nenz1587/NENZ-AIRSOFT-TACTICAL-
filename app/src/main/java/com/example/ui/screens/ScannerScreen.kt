package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BatchesData
import com.example.data.VerifyOutcome
import com.example.ui.NenzViewModel
import com.example.ui.components.HexBackdrop
import com.example.ui.components.PHFlagBadge
import com.example.ui.components.PrimaryTacticalButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecRow
import com.example.ui.theme.OliveBright
import com.example.ui.theme.OliveLight
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.ShoreCrimson
import com.example.ui.theme.SniperBlue
import com.example.ui.theme.SniperBright
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalAmberDeep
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
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScannerScreen(
    viewModel: NenzViewModel,
    onOpenProduct: (String) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scanInput by viewModel.scanInput.collectAsStateWithLifecycle()
    val outcome by viewModel.verifyOutcome.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var cameraEnabled by remember { mutableStateOf(hasCameraPermission) }
    var lastScannedCode by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        cameraEnabled = granted
    }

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
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "BATCH VERIFIER",
                            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 0.8.sp),
                            color = TextPrimary,
                        )
                        Text(
                            text = "Scan QR/barcode or enter your pouch lot code to confirm authenticity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    PHFlagBadge(width = 28.dp, height = 18.dp)
                }
            }

            // Camera Viewfinder Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(226.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0D100F))
                        .border(1.dp, TacticalBorder, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasCameraPermission && cameraEnabled) {
                        CameraBarcodePreview(
                            onCodeDetected = { raw ->
                                if (raw != lastScannedCode && raw.isNotBlank()) {
                                    lastScannedCode = raw
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.verifyBatchCode(raw)
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                        ScannerReticleOverlay(modifier = Modifier.fillMaxSize())
                        Surface(
                            color = TacticalCharcoal.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp),
                        ) {
                            Text(
                                text = "ALIGN BARCODE / QR INSIDE FRAME",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp,
                                ),
                                color = SniperBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera scanner",
                                tint = OliveLight,
                                modifier = Modifier.size(38.dp),
                            )
                            Text(
                                text = stringResource(R.string.scanner_permission_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = stringResource(R.string.scanner_permission_body),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            PrimaryTacticalButton(
                                text = stringResource(R.string.scanner_grant_camera),
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                testTag = "grant_camera_button",
                            )
                        }
                    }
                }
            }

            // Manual Entry Card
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
                        SectionHeader(title = "Manual Code Lookup")
                        OutlinedTextField(
                            value = scanInput,
                            onValueChange = viewModel::updateScanInput,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scanner_manual_input"),
                            placeholder = {
                                Text("e.g. NENZ-048-26Q4-8821 or barcode", color = TextMuted)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = "Batch code input",
                                    tint = OliveLight,
                                )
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrimaryTacticalButton(
                                text = stringResource(R.string.action_verify_batch),
                                onClick = {
                                    lastScannedCode = null
                                    viewModel.verifyBatchCode(scanInput)
                                },
                                enabled = scanInput.isNotBlank() && outcome !is VerifyOutcome.Loading,
                                testTag = "scanner_verify_button",
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Text(
                            text = "QUICK DEMO BATCH CODES",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            BatchesData.demoCodes.forEach { (code, tag) ->
                                Surface(
                                    color = TacticalSurface,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (code.contains("048")) SniperBlue.copy(alpha = 0.55f) else TacticalBorder,
                                    ),
                                    modifier = Modifier
                                        .testTag("demo_code_$tag")
                                        .clickable {
                                            lastScannedCode = null
                                            viewModel.verifyBatchCode(code)
                                        },
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = if (code.contains("048")) SniperBright else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Verification Outcome Card
            item {
                when (val current = outcome) {
                    VerifyOutcome.Idle -> Unit
                    VerifyOutcome.Loading -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = TacticalCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    color = OliveLight,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = "Checking NENZ PH batch registry…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                    is VerifyOutcome.Authentic -> {
                        val rec = current.record
                        val isSniper = rec.productId == "bb-048"
                        val accent = if (isSniper) SniperBright else TacticalSuccess
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_result_authentic"),
                            color = if (isSniper) Color(0xFF142836) else TacticalSuccessDeep,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Authentic batch",
                                        tint = accent,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "AUTHENTIC NENZ BATCH",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp,
                                            ),
                                            color = accent,
                                        )
                                        Text(
                                            text = rec.code,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                        )
                                    }
                                }
                                HorizontalDivider(color = accent.copy(alpha = 0.25f))
                                SpecRow("Product", rec.productName, PureWhite)
                                SpecRow("SKU", rec.sku)
                                SpecRow("Manufactured", rec.manufacturedDate)
                                SpecRow("QC Facility", rec.facility)
                                SpecRow("Spec Check", rec.qcDiameter, accent)
                                SpecRow("Pass Status", rec.roundnessRating, accent)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(TacticalSurface)
                                        .clickable { onOpenProduct(rec.productId) }
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Inspect Product Specs & Packaging",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Open product",
                                        tint = accent,
                                    )
                                }
                            }
                        }
                    }
                    is VerifyOutcome.Advisory -> {
                        val rec = current.record
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_result_advisory"),
                            color = TacticalAmberDeep,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, TacticalAmber),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = "Advisory notice",
                                        tint = TacticalAmber,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Column {
                                        Text(
                                            text = "GENUINE · LOT ADVISORY",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = TacticalAmber,
                                        )
                                        Text(
                                            text = rec.code,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite,
                                        )
                                    }
                                }
                                Text(
                                    text = rec.advisoryNote.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                )
                                HorizontalDivider(color = TacticalBorderSubtle)
                                SpecRow("Product", rec.productName)
                                SpecRow("Manufactured", rec.manufacturedDate, TacticalAmber)
                                SpecRow("QC Check", rec.roundnessRating)
                            }
                        }
                    }
                    is VerifyOutcome.NotFound -> {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_result_not_found"),
                            color = Color(0xFF2B1717),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.2.dp, ShoreCrimson),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Unrecognized batch",
                                    tint = ShoreCrimson,
                                    modifier = Modifier.size(26.dp),
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "UNRECOGNIZED BATCH CODE",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = ShoreCrimson,
                                    )
                                    Text(
                                        text = "\"${current.queriedCode}\" was not found in the official NENZ PH registry. Double-check the printed code or purchase only from authorized dealers.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerReticleOverlay(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "scan_line")
    val lineFraction by infinite.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scan_progress",
    )

    Canvas(modifier = modifier) {
        val frameW = size.width * 0.72f
        val frameH = size.height * 0.56f
        val left = (size.width - frameW) / 2f
        val top = (size.height - frameH) / 2f
        val corner = 24.dp.toPx()
        val stroke = 3.dp.toPx()

        // Corner brackets
        val bracketColor = OliveBright
        // Top-left
        drawLine(bracketColor, Offset(left, top), Offset(left + corner, top), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left, top), Offset(left, top + corner), stroke, StrokeCap.Round)
        // Top-right
        drawLine(bracketColor, Offset(left + frameW - corner, top), Offset(left + frameW, top), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + frameW, top), Offset(left + frameW, top + corner), stroke, StrokeCap.Round)
        // Bottom-left
        drawLine(bracketColor, Offset(left, top + frameH - corner), Offset(left, top + frameH), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left, top + frameH), Offset(left + corner, top + frameH), stroke, StrokeCap.Round)
        // Bottom-right
        drawLine(bracketColor, Offset(left + frameW - corner, top + frameH), Offset(left + frameW, top + frameH), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(left + frameW, top + frameH - corner), Offset(left + frameW, top + frameH), stroke, StrokeCap.Round)

        // Laser sweep line
        val scanY = size.height * lineFraction
        drawLine(
            color = SniperBright.copy(alpha = 0.85f),
            start = Offset(left + 8.dp.toPx(), scanY),
            end = Offset(left + frameW - 8.dp.toPx(), scanY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
private fun CameraBarcodePreview(
    onCodeDetected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }

    DisposableEffect(Unit) {
        onDispose {
            executor.shutdown()
            scanner.close()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                runCatching {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(executor) { imageProxy: ImageProxy ->
                                val mediaImage = imageProxy.image
                                if (mediaImage != null) {
                                    val image = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees,
                                    )
                                    scanner.process(image)
                                        .addOnSuccessListener { barcodes ->
                                            val rawValue = barcodes.firstOrNull()?.rawValue
                                            if (!rawValue.isNullOrBlank()) {
                                                onCodeDetected(rawValue)
                                            }
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }
                                } else {
                                    imageProxy.close()
                                }
                            }
                        }

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis,
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
    )
}
