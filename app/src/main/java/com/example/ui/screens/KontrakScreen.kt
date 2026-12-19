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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.IndonesiaRegions
import com.example.data.model.ContractEntity
import com.example.data.model.DriverEntity
import com.example.data.model.RegionFilter
import com.example.data.model.TruckEntity
import com.example.ui.components.StatusPill
import com.example.ui.components.formatKm
import com.example.ui.components.formatRupiah
import com.example.ui.components.formatRupiahCompact
import com.example.ui.components.formatTon
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SambalRed
import com.example.ui.viewmodel.GameUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KontrakScreen(
    state: GameUiState,
    onDispatch: (ContractEntity, Int, Int) -> Unit,
    onRefreshContracts: () -> Unit,
    onToggleAutoAccept: () -> Unit,
    onGoToGarasi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf(RegionFilter.SEMUA) }
    var selectedContract by remember { mutableStateOf<ContractEntity?>(null) }

    val filteredContracts = remember(state.contracts, filter) {
        when (filter) {
            RegionFilter.SEMUA -> state.contracts
            RegionFilter.JAWA -> state.contracts.filter { it.regionTag == "JAWA" }
            RegionFilter.LINTAS -> state.contracts.filter { it.regionTag == "LINTAS" }
            RegionFilter.KILAT -> state.contracts.filter { it.isExpress }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header & Refresh
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pasar Muatan",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "${IndonesiaRegions.provinceCount} provinsi • ${IndonesiaRegions.totalKotaKabupaten} kota/kab • ${state.idleTrucks.size} truk siap",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onRefreshContracts,
                modifier = Modifier.testTag("refresh_contracts_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Muat kontrak baru",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // Auto-Accept Contract Toggle Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            color = if (state.company.autoAcceptContracts) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoMode,
                    contentDescription = null,
                    tint = if (state.company.autoAcceptContracts) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Otomatis Terima Kontrak",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (state.company.autoAcceptContracts) "Aktif: truk & sopir siap langsung berangkat otomatis"
                        else "Nonaktif: pilih & berangkatkan kontrak secara manual",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.company.autoAcceptContracts,
                    onCheckedChange = { onToggleAutoAccept() },
                    modifier = Modifier.testTag("switch_auto_accept"),
                )
            }
        }

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RegionFilter.entries.forEach { rf ->
                FilterChip(
                    selected = filter == rf,
                    onClick = { filter = rf },
                    label = { Text(rf.label) },
                    modifier = Modifier.testTag("filter_${rf.name.lowercase()}"),
                )
            }
        }

        if (filteredContracts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Route,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Belum ada kontrak di kategori ini", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Button(onClick = onRefreshContracts) {
                    Text("Cari Muatan Baru")
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filteredContracts, key = { it.id }) { contract ->
                    val locked = state.company.reputation < contract.minReputation
                    ContractCard(
                        contract = contract,
                        locked = locked,
                        onSelect = { selectedContract = contract },
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    selectedContract?.let { contract ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedContract = null },
            sheetState = sheetState,
        ) {
            DispatchSheetContent(
                contract = contract,
                idleTrucks = state.idleTrucks,
                idleDrivers = state.idleDrivers,
                onConfirm = { truckId, driverId ->
                    onDispatch(contract, truckId, driverId)
                    selectedContract = null
                },
                onGoToGarasi = {
                    selectedContract = null
                    onGoToGarasi()
                },
            )
        }
    }
}

@Composable
private fun ContractCard(
    contract: ContractEntity,
    locked: Boolean,
    onSelect: () -> Unit,
) {
    val originNode = IndonesiaRegions.resolveNode(contract.originCityId)
    val destNode = IndonesiaRegions.resolveNode(contract.destinationCityId)
    val originName = originNode.name
    val destName = destNode.name
    val riskLabel = when (contract.riskLevel) {
        3 -> "Risiko Tinggi"
        2 -> "Risiko Sedang"
        else -> "Jalur Aman"
    }
    val riskColor = when (contract.riskLevel) {
        3 -> SambalRed
        2 -> CanterAmber
        else -> EmeraldPrimary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("contract_card_${contract.id}")
            .clickable(enabled = !locked, onClick = onSelect),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = if (locked) 0.dp else 2.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    StatusPill(
                        text = contract.cargoType.uppercase(),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    if (contract.isExpress) {
                        StatusPill(
                            text = "KILAT",
                            containerColor = CanterAmber,
                            contentColor = Color(0xFF2B1700),
                        )
                    }
                    if (contract.regionTag == "LINTAS") {
                        StatusPill(
                            text = "LINTAS PULAU",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
                Text(
                    text = formatRupiahCompact(contract.payout),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = originName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "ke",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = destName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = contract.title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Route, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(formatKm(contract.distanceKm), style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Scale, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(formatTon(contract.weightTon), style = MaterialTheme.typography.labelSmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(14.dp), tint = CanterAmber)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("+${formatRupiahCompact(contract.timeBonus)}", style = MaterialTheme.typography.labelSmall, color = CanterAmber)
                    }
                }
                Text(
                    text = if (locked) "Butuh ${contract.minReputation}★" else riskLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else riskColor,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun DispatchSheetContent(
    contract: ContractEntity,
    idleTrucks: List<TruckEntity>,
    idleDrivers: List<DriverEntity>,
    onConfirm: (Int, Int) -> Unit,
    onGoToGarasi: () -> Unit,
) {
    var chosenTruckId by remember(idleTrucks) { mutableIntStateOf(idleTrucks.firstOrNull()?.id ?: -1) }
    var chosenDriverId by remember(idleDrivers) { mutableIntStateOf(idleDrivers.firstOrNull()?.id ?: -1) }

    val chosenTruck = idleTrucks.firstOrNull { it.id == chosenTruckId }
    val isOverload = chosenTruck != null && contract.weightTon > chosenTruck.capacityTon
    val canDispatch = chosenTruckId > 0 && chosenDriverId > 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Berangkatkan Armada", style = MaterialTheme.typography.headlineSmall)
        val originLabel = IndonesiaRegions.resolveNode(contract.originCityId).name
        val destLabel = IndonesiaRegions.resolveNode(contract.destinationCityId).name
        Text(
            text = "$originLabel → $destLabel • ${formatKm(contract.distanceKm)} • ${formatTon(contract.weightTon)} • ${formatRupiah(contract.payout)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (idleTrucks.isEmpty() || idleDrivers.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (idleTrucks.isEmpty()) "Semua truk sedang di jalan atau butuh servis."
                        else "Tidak ada sopir bebas saat ini. Rekrut sopir baru di Garasi!",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(onClick = onGoToGarasi, modifier = Modifier.fillMaxWidth()) {
                        Text("Buka Garasi")
                    }
                }
            }
            return
        }

        Text("Pilih Truk", style = MaterialTheme.typography.titleSmall)
        idleTrucks.forEach { truck ->
            val selected = truck.id == chosenTruckId
            val over = contract.weightTon > truck.capacityTon
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { chosenTruckId = truck.id },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.LocalShipping, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(truck.nickname, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Maks ${formatTon(truck.capacityTon)} • Solar ${(truck.fuelLiters / truck.maxFuelLiters * 100).toInt()}% • Kondisi ${truck.conditionPct.toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    if (over) {
                        StatusPill("ODOL!", SambalRed, Color.White)
                    }
                }
            }
        }

        if (isOverload) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = SambalRed, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Muatan melebihi kapasitas! Tetap bisa berangkat, tapi rawan razia ODOL, mesin cepat panas & boros solar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }

        Text("Pilih Sopir", style = MaterialTheme.typography.titleSmall)
        idleDrivers.forEach { driver ->
            val selected = driver.id == chosenDriverId
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { chosenDriverId = driver.id },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(driver.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Stamina ${driver.staminaPct.toInt()}% • Skill Lv.${driver.skillLevel} • Upah ${formatRupiahCompact(driver.dailyWage)}",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = { onConfirm(chosenTruckId, chosenDriverId) },
            enabled = canDispatch,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("confirm_dispatch_button"),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(if (isOverload) "Berangkat (Risiko ODOL)" else "Berangkatkan Sekarang!")
        }
    }
}
