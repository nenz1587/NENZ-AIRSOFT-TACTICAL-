package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Dealer
import com.example.data.PhRegion
import com.example.ui.NenzViewModel
import com.example.ui.components.HexBackdrop
import com.example.ui.components.PHFlagBadge
import com.example.ui.components.SniperBadge
import com.example.ui.components.TacticalFilterChip
import com.example.ui.theme.OliveBright
import com.example.ui.theme.OliveLight
import com.example.ui.theme.OlivePrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SniperBlue
import com.example.ui.theme.SniperBright
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCard
import com.example.ui.theme.TacticalCharcoal
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DealersScreen(
    viewModel: NenzViewModel,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val selectedRegion by viewModel.selectedRegion.collectAsStateWithLifecycle()
    val dealers by viewModel.dealers.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "PH DEALER NETWORK",
                            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 0.8.sp),
                            color = TextPrimary,
                        )
                        Text(
                            text = "${dealers.size} authorized partner${if (dealers.size == 1) "" else "s"} across the Philippines",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                    PHFlagBadge(width = 28.dp, height = 18.dp)
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PhRegion.entries) { region ->
                        TacticalFilterChip(
                            label = region.label,
                            selected = selectedRegion == region,
                            onClick = { viewModel.selectDealerRegion(region) },
                            testTag = "dealer_region_${region.name.lowercase()}",
                        )
                    }
                }
            }

            items(dealers, key = { it.id }) { dealer ->
                DealerCard(
                    dealer = dealer,
                    onCall = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${dealer.phone}"))
                            context.startActivity(intent)
                        }
                    },
                    onOpenMap = {
                        runCatching {
                            val label = Uri.encode(dealer.name)
                            val uri = Uri.parse("geo:${dealer.lat},${dealer.lng}?q=${dealer.lat},${dealer.lng}($label)")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            context.startActivity(intent)
                        }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DealerCard(
    dealer: Dealer,
    onCall: () -> Unit,
    onOpenMap: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dealer_card_${dealer.id}"),
        color = TacticalCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (dealer.isFlagship) OliveLight.copy(alpha = 0.65f) else TacticalBorder),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = dealer.region.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = OliveBright,
                        )
                        if (dealer.isFlagship) {
                            Surface(
                                color = OlivePrimary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(4.dp),
                            ) {
                                Text(
                                    text = "FLAGSHIP HUB",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = dealer.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                    )
                    Text(
                        text = dealer.city,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Address",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = dealer.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Store hours",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = dealer.hours,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                dealer.carriedLines.forEach { line ->
                    if (line.contains("0.48g")) {
                        SniperBadge(line.uppercase())
                    } else {
                        Surface(
                            color = TacticalSurface,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, TacticalBorder),
                        ) {
                            Text(
                                text = line,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dealer_call_${dealer.id}"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, OliveLight.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OliveBright),
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("CALL", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onOpenMap,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dealer_map_${dealer.id}"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, SniperBlue.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SniperBright),
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("MAPS", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
