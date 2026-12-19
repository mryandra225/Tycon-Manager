package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.IndonesiaRegions
import com.example.data.catalog.NusantaraCatalog
import com.example.data.model.DriveMode
import com.example.data.model.EventChoice
import com.example.data.model.RoadEventType
import com.example.data.model.TripEntity
import com.example.ui.audio.TeloletTrack
import com.example.ui.components.GaugeBar
import com.example.ui.components.RoadJourneyCanvas
import com.example.ui.components.StatusPill
import com.example.ui.components.formatKm
import com.example.ui.components.formatRupiahCompact
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FuelBlue
import com.example.ui.theme.SambalRed
import com.example.ui.viewmodel.GameUiState

@Composable
fun JalananScreen(
    state: GameUiState,
    onSelectTrip: (Int) -> Unit,
    onSetDriveMode: (TripEntity, DriveMode) -> Unit,
    onSetSimSpeed: (Int) -> Unit,
    onTelolet: (TripEntity) -> Unit,
    onSelectTeloletTrack: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onWarungKopi: (TripEntity) -> Unit,
    onEmergencyFuel: (TripEntity) -> Unit,
    onResolveEvent: (TripEntity, EventChoice) -> Unit,
    onOpenKontrak: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.activeTrips.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Navigation,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(58.dp),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Belum Ada Truk di Jalan",
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ambil kontrak di Pasar Muatan untuk melihat simulasi perjalanan truk secara langsung!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onOpenKontrak,
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_jalan_open_kontrak"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Cari Kontrak Sekarang")
            }
        }
        return
    }

    val haptic = LocalHapticFeedback.current
    val trip = state.activeTrips.firstOrNull { it.id == state.selectedTripId } ?: state.activeTrips.first()
    val truck = state.trucks.firstOrNull { it.id == trip.truckId }
    val driver = state.drivers.firstOrNull { it.id == trip.driverId }
    val activeEvent = trip.eventEnum
    val originName = IndonesiaRegions.resolveNode(trip.originCityId).name
    val destName = IndonesiaRegions.resolveNode(trip.destinationCityId).name

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header + Sound mute + Sim speed toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$originName → $destName",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "${truck?.nickname ?: "Truk"} • ${driver?.name ?: "Sopir"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("btn_toggle_sound"),
                    ) {
                        Icon(
                            imageVector = if (state.isSoundMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = if (state.isSoundMuted) "Nyalakan suara" else "Bisukan suara",
                            tint = if (state.isSoundMuted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                        )
                    }
                    listOf(1, 2, 4).forEach { spd ->
                        FilterChip(
                            selected = state.simSpeed == spd,
                            onClick = { onSetSimSpeed(spd) },
                            label = { Text("${spd}x") },
                            modifier = Modifier.testTag("sim_speed_${spd}x"),
                        )
                    }
                }
            }
        }

        // Trip switcher chips if multiple trucks are active
        if (state.activeTrips.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.activeTrips.forEach { t ->
                        val tTruck = state.trucks.firstOrNull { it.id == t.truckId }
                        FilterChip(
                            selected = t.id == trip.id,
                            onClick = { onSelectTrip(t.id) },
                            label = {
                                val oCode = IndonesiaRegions.resolveNode(t.originCityId).code
                                val dCode = IndonesiaRegions.resolveNode(t.destinationCityId).code
                                Text(
                                    if (t.activeEventType != null) "⚠ $oCode→$dCode"
                                    else "${tTruck?.nickname?.take(10) ?: oCode} (${t.progressPct.toInt()}%)",
                                )
                            },
                        )
                    }
                }
            }
        }

        // Live 2D Scrolling Road Simulator Canvas!
        item {
            RoadJourneyCanvas(
                trip = trip,
                truck = truck,
                teloletBurstToken = state.teloletBurstToken,
            )
        }

        // Interactive Road Event Decision Card (if triggered!)
        if (activeEvent != null) {
            item {
                RoadEventDecisionCard(
                    eventType = activeEvent,
                    isOverload = trip.isOverload,
                    onChoose = { choice -> onResolveEvent(trip, choice) },
                )
            }
        }

        // Progress Bar Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Progres Pengiriman",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            if (trip.isOverload) {
                                StatusPill("ODOL", SambalRed, Color.White)
                            }
                        }
                        Text(
                            text = "${trip.progressPct.toInt()}% (${formatKm((trip.distanceKm * trip.progressPct / 100.0).toInt())} / ${formatKm(trip.distanceKm)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (trip.progressPct / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (activeEvent != null) SambalRed else EmeraldPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Kontrak: ${formatRupiahCompact(trip.payout)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Bonus Cepat: +${formatRupiahCompact(trip.timeBonus)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanterAmber,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Telemetry Gauges Card
        item {
            val fuelFrac = truck?.let { (it.fuelLiters / it.maxFuelLiters).toFloat() } ?: 0f
            val condFrac = truck?.let { (it.conditionPct / 100.0).toFloat() } ?: 0f
            val staminaFrac = driver?.let { (it.staminaPct / 100.0).toFloat() } ?: 0f
            val tempFrac = ((trip.engineTempC - 65.0) / 53.0).toFloat()

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Indikator Kendaraan & Sopir", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        GaugeBar(
                            label = "Solar Tangki",
                            valueLabel = "${truck?.fuelLiters?.toInt() ?: 0}L",
                            fraction = fuelFrac,
                            color = if (fuelFrac < 0.2f) SambalRed else FuelBlue,
                            modifier = Modifier.weight(1f),
                        )
                        GaugeBar(
                            label = "Suhu Mesin",
                            valueLabel = "${trip.engineTempC.toInt()}°C",
                            fraction = tempFrac,
                            color = if (trip.engineTempC >= 98) SambalRed else if (trip.engineTempC >= 90) CanterAmber else EmeraldPrimary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        GaugeBar(
                            label = "Kondisi Truk",
                            valueLabel = "${truck?.conditionPct?.toInt() ?: 0}%",
                            fraction = condFrac,
                            color = if (condFrac < 0.35f) SambalRed else EmeraldPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        GaugeBar(
                            label = "Stamina Sopir",
                            valueLabel = "${driver?.staminaPct?.toInt() ?: 0}%",
                            fraction = staminaFrac,
                            color = if (staminaFrac < 0.3f) SambalRed else CanterAmber,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    val cleanFrac = truck?.let { (it.cleanlinessPct / 100.0).toFloat() } ?: 1f
                    GaugeBar(
                        label = "Kebersihan Armada (Auto-Cuci Doorsmeer)",
                        valueLabel = "${truck?.cleanlinessPct?.toInt() ?: 100}%",
                        fraction = cleanFrac,
                        color = if (cleanFrac < 0.48f) CanterAmber else Color(0xFF00897B),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Drive Mode Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Speed, contentDescription = null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("Gaya Mengemudi", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DriveMode.entries.forEach { mode ->
                            val active = trip.driveModeEnum == mode
                            val activeColor = when (mode) {
                                DriveMode.HEMAT -> EmeraldPrimary
                                DriveMode.NORMAL -> MaterialTheme.colorScheme.primary
                                DriveMode.GAS_POL -> SambalRed
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("drive_mode_${mode.name.lowercase()}")
                                    .clickable { onSetDriveMode(trip, mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) activeColor else MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = mode.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Fun On-Road Actions (Telolet, Warung Kopi, SPBU Lintas)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTelolet(trip)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("btn_telolet"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp), tint = CanterAmber)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Telolet", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onWarungKopi(trip) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("btn_warung_kopi"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Filled.Coffee, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ngopi", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onEmergencyFuel(trip) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("btn_spbu_lintas"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Filled.LocalGasStation, contentDescription = null, modifier = Modifier.size(18.dp), tint = FuelBlue)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Solar", maxLines = 1)
                }
            }
        }

        // Basuri Telolet Horn Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp), tint = CanterAmber)
                        Text("Nada Klakson Basuri", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip(
                            selected = state.selectedTeloletIndex == -1,
                            onClick = { onSelectTeloletTrack(-1) },
                            label = { Text("Acak") },
                            modifier = Modifier.testTag("telolet_track_random"),
                        )
                        TeloletTrack.entries.forEachIndexed { idx, track ->
                            FilterChip(
                                selected = state.selectedTeloletIndex == idx,
                                onClick = { onSelectTeloletTrack(idx) },
                                label = { Text(track.label) },
                                modifier = Modifier.testTag("telolet_track_${idx}"),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun RoadEventDecisionCard(
    eventType: RoadEventType,
    isOverload: Boolean,
    onChoose: (EventChoice) -> Unit,
) {
    val isPositive = eventType == RoadEventType.MUATAN_BALIKAN
    val bgColor = if (isPositive) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer
    val fgColor = if (isPositive) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onErrorContainer
    val choices = NusantaraCatalog.choicesForEvent(eventType, isOverload)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("road_event_decision_card"),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (isPositive) Icons.Filled.FastForward else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (isPositive) CanterAmber else SambalRed,
                )
                StatusPill(
                    text = eventType.severityLabel,
                    containerColor = if (isPositive) CanterAmber else SambalRed,
                    contentColor = Color.White,
                )
            }
            Text(
                text = eventType.title,
                style = MaterialTheme.typography.headlineSmall,
                color = fgColor,
            )
            Text(
                text = eventType.description,
                style = MaterialTheme.typography.bodySmall,
                color = fgColor.copy(alpha = 0.9f),
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                choices.forEach { choice ->
                    Button(
                        onClick = { onChoose(choice) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("event_choice_${choice.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(choice.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                choice.sublabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
