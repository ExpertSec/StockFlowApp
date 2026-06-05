package com.example.warehousemanagement.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.example.warehousemanagement.data.model.TransactionType
import com.example.warehousemanagement.data.repository.SampleData
import com.example.warehousemanagement.ui.component.WMSTopBar
import com.example.warehousemanagement.ui.component.*
import com.example.warehousemanagement.ui.theme.WMSColors
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val summary = SampleData.dashboard
    val recentTransactions = SampleData.transactions.sortedByDescending { it.timestamp }.take(5)
    val today = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date())

    Scaffold(
        topBar = {
            WMSTopBar(
                title = "WMS Gudang",
                subtitle = today,
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Filled.Notifications, contentDescription = "Notifikasi") }
                    IconButton(onClick = {}) { Icon(Icons.Filled.AccountCircle, contentDescription = "Profil") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── Alert Banner ──────────────────────────────────────────────
            if (summary.lowStockCount > 0 || summary.outOfStockCount > 0) {
                item {
                    AlertBanner(summary.lowStockCount, summary.outOfStockCount)
                }
            }

            // ── Stat Cards Row 1 ──────────────────────────────────────────
            item {
                SectionHeader(title = "Ringkasan Hari Ini")
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        title = "Total Produk",
                        value = formatNumber(summary.totalProducts),
                        subtitle = "${summary.totalStockItems} unit stok",
                        icon = { Icon(Icons.Filled.Inventory, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                        gradientColors = listOf(Color(0xFF1A73E8), Color(0xFF0D47A1)),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Lokasi Gudang",
                        value = "${summary.totalLocations}",
                        subtitle = "Aktif tersedia",
                        icon = { Icon(Icons.Filled.LocationOn, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                        gradientColors = listOf(Color(0xFF00BCD4), Color(0xFF00838F)),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        title = "Penerimaan",
                        value = "+${formatNumber(summary.todayInbound)}",
                        subtitle = "Unit masuk hari ini",
                        icon = { Icon(Icons.Filled.MoveToInbox, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                        gradientColors = listOf(Color(0xFF4CAF50), Color(0xFF2E7D32)),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Pengeluaran",
                        value = "-${formatNumber(summary.todayOutbound)}",
                        subtitle = "Unit keluar hari ini",
                        icon = { Icon(Icons.Filled.Outbox, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                        gradientColors = listOf(Color(0xFFFF7043), Color(0xFFBF360C)),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── PO & Alert Count ─────────────────────────────────────────
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        title = "PO Pending",
                        value = "${summary.pendingPO}",
                        subtitle = "Menunggu diproses",
                        icon = { Icon(Icons.Filled.Assignment, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                        gradientColors = listOf(Color(0xFFFF9800), Color(0xFFE65100)),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Stok Kritis",
                        value = "${summary.lowStockCount + summary.outOfStockCount}",
                        subtitle = "${summary.outOfStockCount} habis, ${summary.lowStockCount} rendah",
                        icon = { Icon(Icons.Filled.Warning, null, tint = Color.White, modifier = Modifier.size(18.dp)) },
                        gradientColors = listOf(Color(0xFFF44336), Color(0xFFB71C1C)),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ── Quick Actions ─────────────────────────────────────────────
            item { SectionHeader("Aksi Cepat") }
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickActionButton("📥", "Terima\nBarang", WMSColors.Success, modifier = Modifier.weight(1f))
                    QuickActionButton("📤", "Keluarkan\nBarang", WMSColors.Error, modifier = Modifier.weight(1f))
                    QuickActionButton("🔄", "Transfer\nStok", WMSColors.Info, modifier = Modifier.weight(1f))
                    QuickActionButton("📋", "Buat PO", WMSColors.Warning, modifier = Modifier.weight(1f))
                }
            }

            // ── Recent Transactions ───────────────────────────────────────
            item {
                SectionHeader("Transaksi Terbaru", "Lihat Semua")
            }
            items(recentTransactions) { txn ->
                TransactionRow(txn)
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun AlertBanner(lowCount: Int, outCount: Int) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = WMSColors.Warning.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = WMSColors.Warning, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Peringatan Stok", style = MaterialTheme.typography.titleSmall, color = WMSColors.Warning, fontWeight = FontWeight.SemiBold)
                Text(
                    "$outCount produk habis • $lowCount produk stok rendah",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            TextButton(onClick = {}) { Text("Cek", color = WMSColors.Warning, style = MaterialTheme.typography.labelMedium) }
        }
    }
}

@Composable
private fun QuickActionButton(emoji: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .aspectRatio(0.85f)
            .clickable {},
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center, color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun TransactionRow(txn: com.example.warehousemanagement.data.model.StockTransaction) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(txn.type.color).copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(txn.type.icon, fontSize = 18.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(txn.product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Text(
                    "${txn.referenceNumber} • ${txn.performedBy}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                val sign = if (txn.type == TransactionType.OUTBOUND) "-" else "+"
                val color = if (txn.type == TransactionType.OUTBOUND) WMSColors.Error else WMSColors.Success
                Text(
                    "$sign${formatNumber(txn.quantity)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(formatDate(txn.timestamp, "HH:mm"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}