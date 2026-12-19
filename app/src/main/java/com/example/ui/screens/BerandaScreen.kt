package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.IndonesiaRegions
import com.example.data.model.CompanyTier
import com.example.data.model.TripEntity
import com.example.data.model.TruckEntity
import com.example.ui.components.MetricCard
import com.example.ui.components.NusantaraMapCanvas
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRupiah
import com.example.ui.components.formatRupiahCompact
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SambalRed
import com.example.ui.viewmodel.GameUiState

@Composable
fun BerandaScreen(
    state: GameUiState,
    onOpenKontrak: () -> Unit,
    onOpenJalanan: (Int?) -> Unit,
    onOpenGarasi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tier = CompanyTier.fromReputation(state.company.reputation)
    val trucksById = state.trucks.associateBy { it.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_nusantara),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.72f),
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = "${tier.badge} • HARI ${state.company.dayCount}",
                            containerColor = CanterAmber,
                            contentColor = Color(0xFF2B1700),
                        )
                        StatusPill(
                            text = "★ ${state.company.reputation}",
                            containerColor = Color.Black.copy(alpha = 0.55f),
                            contentColor = Color(0xFFFFD166),
                        )
                    }
                    Column {
                        Text(
                            text = state.company.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${state.company.ownerName} • ${state.company.hqCity}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formatRupiah(state.company.cash),
                            style = MaterialTheme.typography.displaySmall,
                            color = Color(0xFFFFE082),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Urgent road event alert callout
        if (state.activeEventCount > 0) {
            item {
                val eventTrip = state.activeTrips.firstOrNull { it.activeEventType != null }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("urgent_event_card")
                        .clickable { onOpenJalanan(eventTrip?.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SambalRed),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${state.activeEventCount} Kejadian di Jalan!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = eventTrip?.eventEnum?.title ?: "Ketuk untuk mengambil keputusan segera",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Tangani kejadian",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
        }

        // KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricCard(
                    label = "Armada Truk",
                    value = "${state.trucks.size}/${state.garageSlotCapacity} unit",
                    icon = Icons.Filled.LocalShipping,
                    tint = EmeraldPrimary,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "Pengiriman",
                    value = "${state.company.completedDeliveries} selesai",
                    icon = Icons.Filled.Star,
                    tint = CanterAmber,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onOpenKontrak,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("cta_ambil_kontrak"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.Filled.Assignment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ambil Kontrak", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onOpenGarasi,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("cta_buka_garasi"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kelola Garasi", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Interactive Nusantara Map
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Peta Rute Nusantara",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${state.company.totalDistanceKm} km total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                NusantaraMapCanvas(
                    activeTrips = state.activeTrips,
                    reputation = state.company.reputation,
                )
            }
        }

        // Active Trips Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Perjalanan Aktif (${state.activeTrips.size})",
                    style = MaterialTheme.typography.titleLarge,
                )
                if (state.activeTrips.isNotEmpty()) {
                    Text(
                        text = "Ketuk untuk pantau",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (state.activeTrips.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Navigation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(36.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Semua truk sedang standby di garasi",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ambil kontrak pengiriman antar-kota agar armada segera menghasilkan omzet!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(state.activeTrips, key = { it.id }) { trip ->
                ActiveTripMiniCard(
                    trip = trip,
                    truck = trucksById[trip.truckId],
                    onClick = { onOpenJalanan(trip.id) },
                )
            }
        }

        // Bottom quick financial snapshot
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalanceWallet,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ringkasan Omzet Perusahaan",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Pendapatan ${formatRupiahCompact(state.company.totalRevenue)} • Pengeluaran ${formatRupiahCompact(state.company.totalExpenses)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ActiveTripMiniCard(
    trip: TripEntity,
    truck: TruckEntity?,
    onClick: () -> Unit,
) {
    val hasEvent = trip.activeEventType != null
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("active_trip_card_${trip.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (hasEvent) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val originName = IndonesiaRegions.resolveNode(trip.originCityId).name
                    val destName = IndonesiaRegions.resolveNode(trip.destinationCityId).name
                    Text(
                        text = "$originName → $destName • ${trip.cargoType}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = truck?.nickname ?: "Armada Truk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusPill(
                    text = if (hasEvent) "EVENT!" else "${trip.progressPct.toInt()}%",
                    containerColor = if (hasEvent) SambalRed else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (hasEvent) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (trip.progressPct / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (hasEvent) SambalRed else CanterAmber,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (hasEvent) trip.eventEnum?.title ?: "Ada kejadian jalan!" else "${trip.currentSpeedKmh.toInt()} km/j • ${trip.weatherEnum.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasEvent) SambalRed else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatRupiahCompact(trip.payout),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
