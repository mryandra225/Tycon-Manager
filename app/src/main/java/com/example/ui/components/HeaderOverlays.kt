package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.IndonesiaRegions
import com.example.data.model.CompanyEntity
import com.example.data.model.NotificationEntity
import com.example.ui.audio.TeloletTrack
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FuelBlue
import com.example.ui.theme.SambalRed

@Composable
fun AppTopHeaderBar(
    company: CompanyEntity,
    unreadCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable(onClick = onOpenProfile),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Business,
                    contentDescription = "Buka profil usaha",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenProfile),
            ) {
                Text(
                    text = company.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${company.hqCity} • ${if (company.autoAcceptContracts) "Auto-Kontrak ON" else "Manual"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (company.autoAcceptContracts) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onOpenNotifications,
                modifier = Modifier.testTag("btn_open_notifications"),
            ) {
                if (unreadCount > 0) {
                    BadgedBox(
                        badge = {
                            Badge(containerColor = SambalRed) {
                                Text(if (unreadCount > 99) "99+" else "$unreadCount")
                            }
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = "Notifikasi ($unreadCount belum dibaca)",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.NotificationsNone,
                        contentDescription = "Notifikasi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            IconButton(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("btn_open_profile"),
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "Profil usaha",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterSheet(
    notifications: List<NotificationEntity>,
    activeTripIds: Set<Int>,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onOpenTrip: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Notifikasi Aktivitas",
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "${notifications.count { !it.isRead }} belum dibaca • ${notifications.size} total",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (notifications.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onMarkAllRead,
                            modifier = Modifier.testTag("btn_mark_all_read"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = "Tandai semua dibaca",
                                tint = EmeraldPrimary,
                            )
                        }
                        IconButton(
                            onClick = onClearAll,
                            modifier = Modifier.testTag("btn_clear_notifications"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "Hapus semua notifikasi",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(10.dp))

            if (notifications.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Belum ada notifikasi aktif",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Aktivitas sopir isi solar, bengkel, cuci truk & kontrak akan muncul di sini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                ) {
                    items(notifications, key = { it.id }) { notif ->
                        val (icon, tint) = notificationStyle(notif.category)
                        val canJumpTrip = notif.relatedTripId != null && notif.relatedTripId in activeTripIds
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notif_item_${notif.id}")
                                .clickable(enabled = canJumpTrip) {
                                    notif.relatedTripId?.let(onOpenTrip)
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (notif.isRead) {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(tint.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = notif.category,
                                        tint = tint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (!notif.isRead) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(SambalRed),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = notif.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${notif.category} • Hari ${notif.dayNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tint,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        if (canJumpTrip) {
                                            Text(
                                                text = "• Ketuk pantau truk",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (notifications.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Tutup")
                    }
                }
            }
        }
    }
}

private fun notificationStyle(category: String): Pair<ImageVector, Color> {
    return when (category) {
        "SOLAR" -> Icons.Filled.LocalGasStation to FuelBlue
        "BENGKEL" -> Icons.Filled.Build to CanterAmber
        "CUCI" -> Icons.Filled.WaterDrop to Color(0xFF00897B)
        "KONTRAK" -> Icons.Filled.LocalShipping to EmeraldPrimary
        "EVENT" -> Icons.Filled.Warning to SambalRed
        "TIBA" -> Icons.Filled.CheckCircle to EmeraldPrimary
        "KREDIT" -> Icons.Filled.Payments to CanterAmber
        else -> Icons.Filled.Notifications to EmeraldPrimary
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSheet(
    company: CompanyEntity,
    isSoundMuted: Boolean,
    selectedTeloletIndex: Int,
    onSelectTeloletTrack: (Int) -> Unit,
    onSaveProfile: (name: String, ownerName: String, hqCity: String) -> Unit,
    onToggleAutoAccept: () -> Unit,
    onToggleAutoRefuel: () -> Unit,
    onToggleAutoWorkshop: () -> Unit,
    onToggleAutoWash: () -> Unit,
    onToggleMute: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var businessName by remember(company.name) { mutableStateOf(company.name) }
    var ownerName by remember(company.ownerName) { mutableStateOf(company.ownerName) }
    var hqCity by remember(company.hqCity) { mutableStateOf(company.hqCity) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Profil Usaha Ekspedisi",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = "Atur nama usaha, juragan, markas pusat, dan otomasi operasional sopir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = businessName,
                onValueChange = { if (it.length <= 40) businessName = it },
                label = { Text("Nama Usaha / PO Truk") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_company_name"),
            )

            OutlinedTextField(
                value = ownerName,
                onValueChange = { if (it.length <= 36) ownerName = it },
                label = { Text("Nama Pemilik / Juragan") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_owner_name"),
            )

            Text(
                text = "Kota Markas Pusat (Terpilih: $hqCity)",
                style = MaterialTheme.typography.titleSmall,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IndonesiaRegions.majorHubNames.forEach { city ->
                    FilterChip(
                        selected = hqCity == city,
                        onClick = { hqCity = city },
                        label = { Text(city.removePrefix("Kota ").removePrefix("Kab. ")) },
                    )
                }
            }

            Button(
                onClick = {
                    onSaveProfile(businessName, ownerName, hqCity)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_save_profile"),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("Simpan Profil Usaha")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = "Otomasi Operasional & Sopir",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            AutomationToggleRow(
                icon = Icons.Filled.AutoMode,
                tint = EmeraldPrimary,
                title = "Auto-Terima Kontrak",
                subtitle = "Armada siap otomatis mengambil kontrak terbaik",
                checked = company.autoAcceptContracts,
                onCheckedChange = { onToggleAutoAccept() },
                testTag = "profile_switch_auto_accept",
            )
            AutomationToggleRow(
                icon = Icons.Filled.LocalGasStation,
                tint = FuelBlue,
                title = "Sopir Auto Isi Solar",
                subtitle = "Otomatis isi penuh solar saat tangki menipis",
                checked = company.autoRefuel,
                onCheckedChange = { onToggleAutoRefuel() },
                testTag = "profile_switch_auto_refuel",
            )
            AutomationToggleRow(
                icon = Icons.Filled.Build,
                tint = CanterAmber,
                title = "Sopir Auto ke Bengkel",
                subtitle = "Otomatis servis saat kondisi truk menurun",
                checked = company.autoWorkshop,
                onCheckedChange = { onToggleAutoWorkshop() },
                testTag = "profile_switch_auto_workshop",
            )
            AutomationToggleRow(
                icon = Icons.Filled.WaterDrop,
                tint = Color(0xFF00897B),
                title = "Sopir Auto Cuci Truk",
                subtitle = "Otomatis cuci doorsmeer saat truk kotor",
                checked = company.autoWash,
                onCheckedChange = { onToggleAutoWash() },
                testTag = "profile_switch_auto_wash",
            )
            AutomationToggleRow(
                icon = if (isSoundMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                tint = MaterialTheme.colorScheme.primary,
                title = "Suara Klakson Telolet & Efek",
                subtitle = "Aktifkan bunyi klakson Basuri, tiba & peringatan",
                checked = !isSoundMuted,
                onCheckedChange = { onToggleMute() },
                testTag = "profile_switch_sound",
            )
            Text(
                text = "Pilih & Tes Nada Klakson Basuri",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedTeloletIndex == -1,
                    onClick = { onSelectTeloletTrack(-1) },
                    label = { Text("Acak") },
                    modifier = Modifier.testTag("profile_telolet_random"),
                )
                TeloletTrack.entries.forEachIndexed { idx, track ->
                    FilterChip(
                        selected = selectedTeloletIndex == idx,
                        onClick = { onSelectTeloletTrack(idx) },
                        label = { Text(track.label) },
                        modifier = Modifier.testTag("profile_telolet_$idx"),
                    )
                }
            }
        }
    }
}

@Composable
private fun AutomationToggleRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}
