package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CompanyTier
import com.example.data.model.LedgerEntity
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.formatKm
import com.example.ui.components.formatRupiah
import com.example.ui.components.formatRupiahCompact
import com.example.ui.theme.CanterAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SambalRed
import com.example.ui.viewmodel.GameUiState

@Composable
fun RiwayatScreen(
    state: GameUiState,
    onResetGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }
    val tier = CompanyTier.fromReputation(state.company.reputation)
    val nextTier = CompanyTier.nextTier(state.company.reputation)
    val tierProgress = if (nextTier != null) {
        val span = (nextTier.minReputation - tier.minReputation).coerceAtLeast(1)
        ((state.company.reputation - tier.minReputation).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    } else 1f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Riwayat & Laporan", style = MaterialTheme.typography.headlineMedium)
        }

        // Company Tier Progress Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CanterAmber, modifier = Modifier.size(26.dp))
                            Column {
                                Text(tier.label, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "Reputasi ★ ${state.company.reputation} • ${formatKm(state.company.totalDistanceKm)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        StatusPill(
                            text = tier.badge,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { tierProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = CanterAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Text(
                        text = if (nextTier != null) "Target berikutnya: ${nextTier.label} (${nextTier.minReputation}★)"
                        else "Selamat! Anda telah menjadi Raja Pantura!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Financial summary
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    label = "Total Pemasukan",
                    value = formatRupiahCompact(state.company.totalRevenue),
                    icon = Icons.Filled.ArrowUpward,
                    tint = EmeraldPrimary,
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    label = "Total Biaya",
                    value = formatRupiahCompact(state.company.totalExpenses),
                    icon = Icons.Filled.ArrowDownward,
                    tint = SambalRed,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Text("Buku Kas Terbaru", style = MaterialTheme.typography.titleLarge)
        }

        if (state.ledger.isEmpty()) {
            item {
                Text(
                    text = "Belum ada catatan transaksi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.ledger, key = { it.id }) { entry ->
                LedgerRow(entry)
            }
        }

        // Reset Button
        item {
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("btn_reset_game"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = SambalRed),
            ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mulai Ulang Karier")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Mulai Ulang Permainan?") },
            text = { Text("Semua armada, saldo, sopir, dan riwayat pengiriman akan dikembalikan ke modal awal.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetGame()
                    },
                ) {
                    Text("Ya, Reset", color = SambalRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun LedgerRow(entry: LedgerEntity) {
    val isIncome = entry.amount >= 0
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Hari ${entry.dayNumber} • ${entry.category}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = (if (isIncome) "+" else "") + formatRupiah(entry.amount),
                style = MaterialTheme.typography.labelLarge,
                color = if (isIncome) EmeraldPrimary else SambalRed,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
