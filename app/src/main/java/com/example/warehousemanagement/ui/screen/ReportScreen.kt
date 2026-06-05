package com.example.warehousemanagement.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.example.warehousemanagement.data.model.*
import com.example.warehousemanagement.data.repository.SampleData
import com.example.warehousemanagement.ui.component.*
import com.example.warehousemanagement.ui.theme.WMSColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(navController: NavController) {
    var selectedPeriod by remember { mutableStateOf("Minggu Ini") }
    val periods = listOf("Hari Ini", "Minggu Ini", "Bulan Ini", "Tahun Ini")

    val stockItems = SampleData.stockItems
    val transactions = SampleData.transactions
    val categoryData = stockItems.groupBy { it.product.category }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Top bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Laporan & Analitik", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Ringkasan performa gudang", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = {}) { Icon(Icons.Filled.Share, contentDescription = "Bagikan Laporan") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Period selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                periods.forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        label = { Text(period, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        HorizontalDivider()

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ── Stok by Category ──────────────────────────────────────────
            SectionHeader("Distribusi Stok per Kategori")
            CategoryStockChart(categoryData)

            // ── Transaction Volume ─────────────────────────────────────────
            SectionHeader("Volume Transaksi (7 Hari)")
            TransactionVolumeChart()

            // ── Stock Status Overview ──────────────────────────────────────
            SectionHeader("Status Stok Saat Ini")
            StockStatusOverview(stockItems)

            // ── Top Products ───────────────────────────────────────────────
            SectionHeader("Produk Terbanyak Transaksi")
            TopProductsList(transactions)

            // ── Location Utilization ───────────────────────────────────────
            SectionHeader("Utilisasi Lokasi Gudang")
            LocationUtilizationList()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CategoryStockChart(categoryData: Map<ProductCategory, List<StockItem>>) {
    val chartData = categoryData.map { (cat, items) ->
        Pair(cat, items.sumOf { it.quantity })
    }.sortedByDescending { it.second }

    val total = chartData.sumOf { it.second }.toFloat()
    val colors = listOf(
        Color(0xFF1A73E8), Color(0xFF00BCD4), Color(0xFF4CAF50),
        Color(0xFFFF9800), Color(0xFFF44336), Color(0xFF9C27B0), Color(0xFF795548)
    )

    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Horizontal bar chart
            chartData.forEachIndexed { index, (cat, qty) ->
                val pct = if (total > 0) qty / total else 0f
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("${cat.icon}", fontSize = 16.sp, modifier = Modifier.width(24.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cat.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text("${formatNumber(qty)} unit", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors[index % colors.size].copy(alpha = 0.15f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors[index % colors.size])
                            )
                        }
                    }
                    Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(32.dp))
                }
            }
        }
    }
}

@Composable
private fun TransactionVolumeChart() {
    // Simulated 7-day data
    val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val inboundData = listOf(120, 80, 200, 150, 210, 50, 30)
    val outboundData = listOf(80, 60, 130, 100, 90, 40, 20)
    val maxVal = (inboundData + outboundData).max().toFloat()

    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Legend
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendItem("Masuk", WMSColors.Success)
                LegendItem("Keluar", WMSColors.Error)
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Simple bar chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEachIndexed { index, day ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Row(
                            modifier = Modifier.height(100.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            // Inbound bar
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight((inboundData[index] / maxVal))
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(WMSColors.Success)
                            )
                            // Outbound bar
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight((outboundData[index] / maxVal))
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(WMSColors.Error)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(day, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StockStatusOverview(stockItems: List<StockItem>) {
    val available = stockItems.count { it.status == StockStatus.AVAILABLE }
    val low = stockItems.count { it.status == StockStatus.LOW_STOCK }
    val out = stockItems.count { it.status == StockStatus.OUT_OF_STOCK }
    val total = stockItems.size.toFloat()

    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StockStatusPieItem("Tersedia", available, total, WMSColors.Success)
            Box(modifier = Modifier.width(1.dp).height(60.dp).background(MaterialTheme.colorScheme.outline))
            StockStatusPieItem("Stok Rendah", low, total, WMSColors.Warning)
            Box(modifier = Modifier.width(1.dp).height(60.dp).background(MaterialTheme.colorScheme.outline))
            StockStatusPieItem("Habis", out, total, WMSColors.Error)
        }
    }
}

@Composable
private fun StockStatusPieItem(label: String, count: Int, total: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val pct = if (total > 0) (count / total * 100).toInt() else 0
        Text("$pct%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun TopProductsList(transactions: List<com.example.warehousemanagement.data.model.StockTransaction>) {
    val topProducts = transactions
        .groupBy { it.product.id }
        .map { (_, txns) -> Pair(txns.first().product, txns.size) }
        .sortedByDescending { it.second }
        .take(5)

    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            topProducts.forEachIndexed { index, (product, count) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "#${index + 1}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (index == 0) WMSColors.Warning else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(28.dp)
                    )
                    Text(product.category.icon, fontSize = 18.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                        Text(product.sku, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Surface(shape = RoundedCornerShape(50), color = WMSColors.Primary.copy(alpha = 0.1f)) {
                        Text(
                            "$count txn",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = WMSColors.Primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationUtilizationList() {
    val locations = SampleData.locations
    val stockByLocation = SampleData.stockItems.groupBy { it.location.id }

    Card(shape = RoundedCornerShape(12.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            locations.forEach { loc ->
                val items = stockByLocation[loc.id] ?: emptyList()
                val usedQty = items.sumOf { it.quantity }
                val utilization = (usedQty.toFloat() / loc.maxCapacity).coerceIn(0f, 1f)
                val color = when {
                    utilization > 0.8f -> WMSColors.Error
                    utilization > 0.6f -> WMSColors.Warning
                    else -> WMSColors.Success
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            loc.code,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${formatNumber(usedQty)} / ${formatNumber(loc.maxCapacity)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${(utilization * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { utilization },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = color,
                            trackColor = color.copy(alpha = 0.15f)
                        )
                    }
                }
            }
        }
    }
}