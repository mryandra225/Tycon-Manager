package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.catalog.NusantaraCatalog
import com.example.data.model.DriverEntity
import com.example.data.model.TruckEntity
import com.example.data.model.TruckLoanEntity
import com.example.data.model.TruckSpec
import com.example.data.model.TruckStatus
import com.example.ui.components.GaugeBar
import com.example.ui.components.StatusPill
import com.example.ui.components.formatKm
import com.example.ui.components.formatRupiahCompact
import com.example.ui.components.formatTon
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FuelBlue
import com.example.ui.theme.SambalRed
import com.example.ui.viewmodel.GameUiState

@Composable
fun GarasiScreen(
    state: GameUiState,
    onRefuel: (TruckEntity) -> Unit,
    onService: (TruckEntity) -> Unit,
    onWash: (TruckEntity) -> Unit,
    onUpgradePart: (TruckEntity, String) -> Unit,
    onBuyTruck: (TruckSpec) -> Unit,
    onBuyTruckOnCredit: (TruckSpec) -> Unit,
    onPayInstallment: (TruckLoanEntity) -> Unit,
    onPayOffLoan: (TruckLoanEntity) -> Unit,
    onHireDriver: (DriverEntity) -> Unit,
    onRestDriver: (DriverEntity) -> Unit,
    onExpandGarage: () -> Unit,
    onUpgradeWorkshop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Armada", "Dealer", "Sopir", "Ekspansi")

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Cash pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Garasi & Armada",
                style = MaterialTheme.typography.headlineMedium,
            )
            StatusPill(
                text = formatRupiahCompact(state.company.cash),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        // Sub-tabs
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            tabs.forEachIndexed { idx, label ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size),
                    onClick = { selectedTab = idx },
                    selected = selectedTab == idx,
                    modifier = Modifier.testTag("garasi_tab_${label.lowercase()}"),
                ) {
                    Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        when (selectedTab) {
            0 -> ArmadaTab(state, onRefuel, onService, onWash, onUpgradePart)
            1 -> DealerTab(state, onBuyTruck, onBuyTruckOnCredit)
            2 -> SopirTab(state, onHireDriver, onRestDriver)
            else -> EkspansiTab(state, onExpandGarage, onUpgradeWorkshop, onPayInstallment, onPayOffLoan)
        }
    }
}

@Composable
private fun ArmadaTab(
    state: GameUiState,
    onRefuel: (TruckEntity) -> Unit,
    onService: (TruckEntity) -> Unit,
    onWash: (TruckEntity) -> Unit,
    onUpgradePart: (TruckEntity, String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(20.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_garage_yard),
                    contentDescription = stringResource(R.string.cd_garage_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                ) {
                    Text(
                        text = "Slot Garasi: ${state.trucks.size} / ${state.garageSlotCapacity} Unit",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "Bengkel Mandiri Lv.${state.company.workshopLevel} • Diskon servis ${state.serviceDiscountPct}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFE082),
                    )
                }
            }
        }

        items(state.trucks, key = { it.id }) { truck ->
            val onRoad = truck.statusEnum == TruckStatus.DI_JALAN
            val fuelFrac = (truck.fuelLiters / truck.maxFuelLiters).toFloat()
            val condFrac = (truck.conditionPct / 100.0).toFloat()
            val fuelNeed = (truck.maxFuelLiters - truck.fuelLiters).coerceAtLeast(0.0)
            val fuelCost = (fuelNeed * NusantaraCatalog.FUEL_PRICE_PER_LITER).toLong()
            val serviceDiscount = 1.0 - (state.serviceDiscountPct / 100.0)
            val serviceCost = ((100.0 - truck.conditionPct) * 42_000.0 * serviceDiscount).toLong().coerceAtLeast(150_000L)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(truck.nickname, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${truck.modelName} • ${truck.plateNumber} • ${formatTon(truck.capacityTon)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        val (label, bg, fg) = when (truck.statusEnum) {
                            TruckStatus.DI_JALAN -> Triple("DI JALAN", CanterAmber, Color(0xFF2B1700))
                            TruckStatus.SERVIS_WAJIB -> Triple("SERVIS!", SambalRed, Color.White)
                            TruckStatus.SIAP -> Triple("SIAP", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        StatusPill(label, bg, fg)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GaugeBar(
                            label = "Solar",
                            valueLabel = "${truck.fuelLiters.toInt()}/${truck.maxFuelLiters.toInt()}L",
                            fraction = fuelFrac,
                            color = if (fuelFrac < 0.25f) SambalRed else FuelBlue,
                            modifier = Modifier.weight(1f),
                        )
                        GaugeBar(
                            label = "Kondisi",
                            valueLabel = "${truck.conditionPct.toInt()}%",
                            fraction = condFrac,
                            color = if (condFrac < 0.35f) SambalRed else EmeraldPrimary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    val cleanFrac = (truck.cleanlinessPct / 100.0).toFloat()
                    GaugeBar(
                        label = "Kebersihan",
                        valueLabel = "${truck.cleanlinessPct.toInt()}%",
                        fraction = cleanFrac,
                        color = if (cleanFrac < 0.48f) CanterAmber else Color(0xFF00897B),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = "Odometer ${formatKm(truck.odometerKm)} • Mesin Lv.${truck.engineLevel} • Radiator Lv.${truck.radiatorLevel} • Ban Lv.${truck.tireLevel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onRefuel(truck) },
                            enabled = !onRoad && fuelNeed >= 1.0,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("refuel_truck_${truck.id}"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.LocalGasStation, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (fuelNeed < 1.0) "Penuh" else formatRupiahCompact(fuelCost), maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = { onService(truck) },
                            enabled = !onRoad && truck.conditionPct < 98.0,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("service_truck_${truck.id}"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (truck.conditionPct >= 98.0) "Prima" else formatRupiahCompact(serviceCost), maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onWash(truck) },
                            enabled = !onRoad && truck.cleanlinessPct < 98.0,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wash_truck_${truck.id}"),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                        ) {
                            Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF00897B))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (truck.cleanlinessPct >= 98.0) "Bersih" else "Cuci ${formatRupiahCompact(NusantaraCatalog.WASH_TRUCK_COST)}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }

                    // Upgrade chips row
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("MESIN", "Mesin", truck.engineLevel),
                            Triple("RADIATOR", "Radiator", truck.radiatorLevel),
                            Triple("BAN", "Ban", truck.tireLevel),
                        ).forEach { (key, label, lvl) ->
                            val cost = lvl * 3_500_000L
                            OutlinedButton(
                                onClick = { onUpgradePart(truck, key) },
                                enabled = !onRoad && lvl < 4,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                            ) {
                                Text(
                                    text = if (lvl >= 4) "$label MAX" else "$label +${formatRupiahCompact(cost)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun DealerTab(
    state: GameUiState,
    onBuyTruck: (TruckSpec) -> Unit,
    onBuyTruckOnCredit: (TruckSpec) -> Unit,
) {
    val garageFull = state.trucks.size >= state.garageSlotCapacity

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(20.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dealer_showroom),
                    contentDescription = stringResource(R.string.cd_dealer_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                ) {
                    Text("Dealer Truk Nusantara", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        text = if (garageFull) "Slot garasi penuh! Ekspansi garasi dulu."
                        else "${state.garageSlotCapacity - state.trucks.size} slot kosong • Kredit aktif: ${state.activeLoans.size}/${NusantaraCatalog.MAX_ACTIVE_LOANS}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (garageFull) Color(0xFFFFB4AB) else Color(0xFFFFE082),
                    )
                }
            }
        }

        items(NusantaraCatalog.truckCatalog, key = { it.catalogId }) { spec ->
            val unlocked = state.company.reputation >= spec.minReputation
            val affordable = state.company.cash >= spec.price
            val canBuy = unlocked && affordable && !garageFull

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(spec.colorHex).copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = Color(spec.colorHex))
                            }
                            Column {
                                Text(spec.modelName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(spec.classLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            text = formatRupiahCompact(spec.price),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(spec.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("Kapasitas ${formatTon(spec.capacityTon)}", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        StatusPill("${spec.baseSpeedKmh.toInt()} km/j", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        StatusPill("Tangki ${spec.maxFuelLiters.toInt()}L", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val dpCost = (spec.price * NusantaraCatalog.LOAN_DP_RATE).toLong()
                    val totalWithFee = ((spec.price - dpCost) * (1.0 + NusantaraCatalog.LOAN_FEE_RATE)).toLong()
                    val installment = (totalWithFee + NusantaraCatalog.LOAN_INSTALLMENTS - 1) / NusantaraCatalog.LOAN_INSTALLMENTS
                    val loanSlotsFull = state.activeLoans.size >= NusantaraCatalog.MAX_ACTIVE_LOANS
                    val canCredit = unlocked && !garageFull && !loanSlotsFull && state.company.cash >= dpCost

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onBuyTruck(spec) },
                            enabled = canBuy,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("buy_truck_${spec.catalogId}"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                when {
                                    !unlocked -> "Butuh ${spec.minReputation}★"
                                    garageFull -> "Penuh"
                                    !affordable -> "Tunai Kurang"
                                    else -> "Tunai"
                                },
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = { onBuyTruckOnCredit(spec) },
                            enabled = canCredit,
                            modifier = Modifier
                                .weight(1.25f)
                                .height(48.dp)
                                .testTag("credit_truck_${spec.catalogId}"),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                when {
                                    loanSlotsFull -> "Kredit Penuh"
                                    !unlocked -> "Terkunci"
                                    else -> "DP ${formatRupiahCompact(dpCost)}"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (unlocked) {
                        Text(
                            text = "Skema Leasing: DP 30% (${formatRupiahCompact(dpCost)}) + ${NusantaraCatalog.LOAN_INSTALLMENTS}x cicilan ${formatRupiahCompact(installment)}/trip",
                            style = MaterialTheme.typography.labelSmall,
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
private fun SopirTab(
    state: GameUiState,
    onHireDriver: (DriverEntity) -> Unit,
    onRestDriver: (DriverEntity) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Sopir Aktif (${state.hiredDrivers.size})", style = MaterialTheme.typography.titleLarge)
        }
        items(state.hiredDrivers, key = { "hired_${it.id}" }) { driver ->
            val busy = driver.busyTruckId != null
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
                        Column {
                            Text(driver.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Asal ${driver.originCity} • ${driver.tripsCompleted} trip • Upah ${formatRupiahCompact(driver.dailyWage)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusPill(
                            text = if (busy) "BERTUGAS" else "SIAP",
                            containerColor = if (busy) CanterAmber else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (busy) Color(0xFF2B1700) else MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    GaugeBar(
                        label = "Stamina • Skill Lv.${driver.skillLevel} • Ketelitian Lv.${driver.cautionLevel}",
                        valueLabel = "${driver.staminaPct.toInt()}%",
                        fraction = (driver.staminaPct / 100.0).toFloat(),
                        color = if (driver.staminaPct < 35) SambalRed else EmeraldPrimary,
                    )
                    OutlinedButton(
                        onClick = { onRestDriver(driver) },
                        enabled = !busy && driver.staminaPct < 99.0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Filled.SelfImprovement, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (driver.staminaPct >= 99.0) "Sudah Bugar" else "Istirahat & Vitamin (Rp 90rb)")
                    }
                }
            }
        }

        if (state.candidateDrivers.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text("Rekrut Sopir Baru", style = MaterialTheme.typography.titleLarge)
            }
            items(state.candidateDrivers, key = { "cand_${it.id}" }) { driver ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(driver.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${driver.originCity} • Skill Lv.${driver.skillLevel} • Teliti Lv.${driver.cautionLevel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Upah ${formatRupiahCompact(driver.dailyWage)} / trip",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { onHireDriver(driver) },
                            enabled = state.company.cash >= driver.hireCost,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(formatRupiahCompact(driver.hireCost))
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun EkspansiTab(
    state: GameUiState,
    onExpandGarage: () -> Unit,
    onUpgradeWorkshop: () -> Unit,
    onPayInstallment: (TruckLoanEntity) -> Unit,
    onPayOffLoan: (TruckLoanEntity) -> Unit,
) {
    val garageCost = state.company.garageLevel * 14_000_000L
    val workshopCost = state.company.workshopLevel * 9_500_000L

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.activeLoans.isNotEmpty()) {
            item {
                Text(
                    text = "Kredit & Leasing Aktif (${state.activeLoans.size}/${NusantaraCatalog.MAX_ACTIVE_LOANS})",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            items(state.activeLoans, key = { "loan_${it.id}" }) { loan ->
                val progress = loan.installmentsPaid.toFloat() / loan.installmentsTotal.coerceAtLeast(1).toFloat()
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    tonalElevation = 2.dp,
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Payments, contentDescription = null, tint = CanterAmber, modifier = Modifier.size(22.dp))
                                Text(loan.truckModelName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            StatusPill(
                                text = "${loan.installmentsPaid}/${loan.installmentsTotal}",
                                containerColor = CanterAmber,
                                contentColor = Color(0xFF2B1700),
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CanterAmber,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                        Text(
                            text = "Sisa hutang ${formatRupiahCompact(loan.remainingBalance)} • Cicilan ${formatRupiahCompact(loan.installmentAmount)}/trip",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onPayInstallment(loan) },
                                enabled = state.company.cash >= loan.installmentAmount,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pay_installment_${loan.id}"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Bayar 1x", maxLines = 1)
                            }
                            Button(
                                onClick = { onPayOffLoan(loan) },
                                enabled = state.company.cash >= loan.remainingBalance,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("payoff_loan_${loan.id}"),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Lunasi ${formatRupiahCompact(loan.remainingBalance)}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Garage, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(30.dp))
                        Column {
                            Text("Kapasitas Garasi Lv.${state.company.garageLevel}", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Saat ini menampung ${state.garageSlotCapacity} unit truk.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = "Perluas lahan parkir garasi agar bisa membeli lebih banyak armada dan menjalankan banyak rute bersamaan.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = onExpandGarage,
                        enabled = state.company.garageLevel < 6 && state.company.cash >= garageCost,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_expand_garage"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (state.company.garageLevel >= 6) "Garasi Level Maksimal"
                            else "Perluas +1 Slot (${formatRupiahCompact(garageCost)})",
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Build, contentDescription = null, tint = CanterAmber, modifier = Modifier.size(30.dp))
                        Column {
                            Text("Bengkel Mandiri Lv.${state.company.workshopLevel}", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Diskon servis & perbaikan saat ini: ${state.serviceDiscountPct}%.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = "Upgrade peralatan bengkel untuk memangkas biaya perawatan armada hingga 45% setiap kali truk selesai beroperasi.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = onUpgradeWorkshop,
                        enabled = state.company.workshopLevel < 4 && state.company.cash >= workshopCost,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_upgrade_workshop"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CanterAmber, contentColor = Color(0xFF2B1700)),
                    ) {
                        Icon(Icons.Filled.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (state.company.workshopLevel >= 4) "Bengkel Level Maksimal"
                            else "Upgrade Bengkel (${formatRupiahCompact(workshopCost)})",
                        )
                    }
                }
            }
        }
    }
}
