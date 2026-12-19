package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Garage
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.catalog.IndonesiaRegions
import com.example.data.model.TripEntity
import com.example.ui.components.AppTopHeaderBar
import com.example.ui.components.NotificationCenterSheet
import com.example.ui.components.ProfileSheet
import com.example.ui.components.TopEventBanner
import com.example.ui.components.formatRupiah
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.GarasiScreen
import com.example.ui.screens.JalananScreen
import com.example.ui.screens.KontrakScreen
import com.example.ui.screens.RiwayatScreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SambalRed
import com.example.ui.theme.TrukNusantaraTheme
import com.example.ui.viewmodel.GameViewModel
import kotlinx.coroutines.delay

enum class AppTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    BERANDA("beranda", R.string.tab_beranda, Icons.Filled.Home, Icons.Outlined.Home),
    KONTRAK("kontrak", R.string.tab_kontrak, Icons.Filled.Assignment, Icons.Outlined.Assignment),
    JALANAN("jalanan", R.string.tab_jalanan, Icons.Filled.Navigation, Icons.Outlined.Navigation),
    GARASI("garasi", R.string.tab_garasi, Icons.Filled.Garage, Icons.Outlined.Garage),
    RIWAYAT("riwayat", R.string.tab_riwayat, Icons.Filled.History, Icons.Outlined.History),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrukNusantaraTheme {
                TrukNusantaraApp()
            }
        }
    }
}

@Composable
fun TrukNusantaraApp(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.BERANDA) }
    var showNotificationsSheet by rememberSaveable { mutableStateOf(false) }
    var showProfileSheet by rememberSaveable { mutableStateOf(false) }

    // Return to Beranda when pressing system Back from secondary tabs
    BackHandler(enabled = currentTab != AppTab.BERANDA) {
        currentTab = AppTab.BERANDA
    }

    // Auto-dismiss transient toast banner after 3.2 seconds
    LaunchedEffect(state.bannerMessage) {
        if (!state.bannerMessage.isNullOrBlank()) {
            delay(3200L)
            viewModel.dismissBanner()
        }
    }

    if (!state.isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Menyiapkan Garasi Nusantara...", style = MaterialTheme.typography.titleMedium)
            }
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            modifier = Modifier.testTag("nav_${tab.route}"),
                            icon = {
                                TabIconWithBadge(
                                    tab = tab,
                                    selected = selected,
                                    eventCount = state.activeEventCount,
                                    activeTrips = state.activeTrips.size,
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    AppTopHeaderBar(
                        company = state.company,
                        unreadCount = state.unreadNotificationCount,
                        onOpenNotifications = { showNotificationsSheet = true },
                        onOpenProfile = { showProfileSheet = true },
                    )
                    TopEventBanner(
                        message = state.bannerMessage,
                        isAlert = state.bannerIsAlert,
                        onDismiss = viewModel::dismissBanner,
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        ScreenContent(
                            currentTab = currentTab,
                            state = state,
                            viewModel = viewModel,
                            onNavigate = { currentTab = it },
                            modifier = Modifier.widthIn(max = 720.dp),
                        )
                    }
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        eventCount = state.activeEventCount,
                                        activeTrips = state.activeTrips.size,
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes), maxLines = 1) },
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    AppTopHeaderBar(
                        company = state.company,
                        unreadCount = state.unreadNotificationCount,
                        onOpenNotifications = { showNotificationsSheet = true },
                        onOpenProfile = { showProfileSheet = true },
                    )
                    TopEventBanner(
                        message = state.bannerMessage,
                        isAlert = state.bannerIsAlert,
                        onDismiss = viewModel::dismissBanner,
                    )
                    ScreenContent(
                        currentTab = currentTab,
                        state = state,
                        viewModel = viewModel,
                        onNavigate = { currentTab = it },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    state.arrivedSummaryTrip?.let { finished ->
        TripArrivalDialog(
            trip = finished,
            onDismiss = viewModel::dismissArrivedSummary,
        )
    }

    if (showNotificationsSheet) {
        NotificationCenterSheet(
            notifications = state.notifications,
            activeTripIds = state.activeTrips.map { it.id }.toSet(),
            onMarkAllRead = viewModel::markAllNotificationsRead,
            onClearAll = viewModel::clearNotifications,
            onOpenTrip = { tripId ->
                viewModel.selectTrip(tripId)
                showNotificationsSheet = false
                currentTab = AppTab.JALANAN
            },
            onDismiss = { showNotificationsSheet = false },
        )
    }

    if (showProfileSheet) {
        ProfileSheet(
            company = state.company,
            isSoundMuted = state.isSoundMuted,
            selectedTeloletIndex = state.selectedTeloletIndex,
            onSelectTeloletTrack = { idx -> viewModel.selectTeloletTrack(idx, preview = true) },
            onSaveProfile = viewModel::updateCompanyProfile,
            onToggleAutoAccept = viewModel::toggleAutoAcceptContracts,
            onToggleAutoRefuel = viewModel::toggleAutoRefuel,
            onToggleAutoWorkshop = viewModel::toggleAutoWorkshop,
            onToggleAutoWash = viewModel::toggleAutoWash,
            onToggleMute = viewModel::toggleSoundMute,
            onDismiss = { showProfileSheet = false },
        )
    }
}

@Composable
private fun TabIconWithBadge(
    tab: AppTab,
    selected: Boolean,
    eventCount: Int,
    activeTrips: Int,
) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    val showEventBadge = tab == AppTab.JALANAN && eventCount > 0
    val showActiveBadge = tab == AppTab.JALANAN && eventCount == 0 && activeTrips > 0

    if (showEventBadge || showActiveBadge) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = if (showEventBadge) SambalRed else EmeraldPrimary,
                ) {
                    Text(if (showEventBadge) "$eventCount" else "$activeTrips")
                }
            },
        ) {
            Icon(icon, contentDescription = stringResource(tab.labelRes))
        }
    } else {
        Icon(icon, contentDescription = stringResource(tab.labelRes))
    }
}

@Composable
private fun ScreenContent(
    currentTab: AppTab,
    state: com.example.ui.viewmodel.GameUiState,
    viewModel: GameViewModel,
    onNavigate: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (currentTab) {
        AppTab.BERANDA -> BerandaScreen(
            state = state,
            onOpenKontrak = { onNavigate(AppTab.KONTRAK) },
            onOpenJalanan = { tripId ->
                if (tripId != null) viewModel.selectTrip(tripId)
                onNavigate(AppTab.JALANAN)
            },
            onOpenGarasi = { onNavigate(AppTab.GARASI) },
            modifier = modifier,
        )

        AppTab.KONTRAK -> KontrakScreen(
            state = state,
            onDispatch = { contract, truckId, driverId ->
                viewModel.dispatchContract(contract, truckId, driverId)
                onNavigate(AppTab.JALANAN)
            },
            onRefreshContracts = viewModel::refreshContracts,
            onToggleAutoAccept = viewModel::toggleAutoAcceptContracts,
            onGoToGarasi = { onNavigate(AppTab.GARASI) },
            modifier = modifier,
        )

        AppTab.JALANAN -> JalananScreen(
            state = state,
            onSelectTrip = viewModel::selectTrip,
            onSetDriveMode = viewModel::setDriveMode,
            onSetSimSpeed = viewModel::setSimSpeed,
            onTelolet = viewModel::triggerTelolet,
            onSelectTeloletTrack = { idx -> viewModel.selectTeloletTrack(idx, preview = true) },
            onToggleMute = viewModel::toggleSoundMute,
            onWarungKopi = viewModel::stopAtWarungKopi,
            onEmergencyFuel = viewModel::emergencyRefuelOnRoad,
            onResolveEvent = viewModel::resolveRoadEvent,
            onOpenKontrak = { onNavigate(AppTab.KONTRAK) },
            modifier = modifier,
        )

        AppTab.GARASI -> GarasiScreen(
            state = state,
            onRefuel = viewModel::refuelTruck,
            onService = viewModel::serviceTruck,
            onWash = viewModel::washTruck,
            onUpgradePart = viewModel::upgradeTruckPart,
            onBuyTruck = viewModel::buyTruck,
            onBuyTruckOnCredit = viewModel::buyTruckOnCredit,
            onPayInstallment = viewModel::payLoanInstallment,
            onPayOffLoan = viewModel::payOffLoan,
            onHireDriver = viewModel::hireDriver,
            onRestDriver = viewModel::restDriver,
            onExpandGarage = viewModel::expandGarage,
            onUpgradeWorkshop = viewModel::upgradeWorkshop,
            modifier = modifier,
        )

        AppTab.RIWAYAT -> RiwayatScreen(
            state = state,
            onResetGame = viewModel::resetGame,
            modifier = modifier,
        )
    }
}

@Composable
private fun TripArrivalDialog(
    trip: TripEntity,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = "Pengiriman Tiba!",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val originName = IndonesiaRegions.resolveNode(trip.originCityId).name
                val destName = IndonesiaRegions.resolveNode(trip.destinationCityId).name
                Text(
                    text = "$originName → $destName • ${trip.cargoType}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                ReceiptRow("Bayaran Kontrak", formatRupiah(trip.payout))
                if (trip.bonusEarned > 0L) {
                    ReceiptRow("Bonus Cepat / Titipan", "+${formatRupiah(trip.bonusEarned)}")
                }
                if (trip.eventCosts > 0L) {
                    ReceiptRow("Biaya Jalan & Kejadian", "-${formatRupiah(trip.eventCosts)}")
                }
                HorizontalDivider()
                ReceiptRow(
                    "Laba Bersih Estimasi",
                    formatRupiah(trip.arrivedNetProfit),
                    highlight = true,
                )
                ReceiptRow("Reputasi Didapat", "+${trip.arrivedRepDelta}★")
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_arrival_dialog"),
            ) {
                Text("Mantap!")
            }
        },
    )
}

@Composable
private fun ReceiptRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = if (highlight) EmeraldPrimary else MaterialTheme.colorScheme.onSurface,
        )
    }
}
