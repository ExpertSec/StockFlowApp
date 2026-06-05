package com.example.warehousemanagement.ui.screen

import androidx.compose.animation.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.example.warehousemanagement.data.model.*
import com.example.warehousemanagement.data.repository.SampleData
import com.example.warehousemanagement.ui.component.*
import com.example.warehousemanagement.ui.theme.WMSColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ProductCategory?>(null) }
    var selectedStatus by remember { mutableStateOf<StockStatus?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = SampleData.stockItems.filter { item ->
        (searchQuery.isEmpty() || item.product.name.contains(searchQuery, ignoreCase = true) ||
                item.product.sku.contains(searchQuery, ignoreCase = true)) &&
                (selectedCategory == null || item.product.category == selectedCategory) &&
                (selectedStatus == null || item.status == selectedStatus)
    }

    Scaffold(
        topBar = {
            WMSTopBar(
                title = "Inventori",
                subtitle = "${SampleData.stockItems.size} item",
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Filled.FilterList, contentDescription = "Filter") }
                    IconButton(onClick = {}) { Icon(Icons.Filled.FileDownload, contentDescription = "Export") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Produk", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Search
            WMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Cari produk, SKU...")

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips - Category
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Semua") }
                    )
                }
                items(ProductCategory.values()) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text("${cat.icon} ${cat.label}") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Chips - Status
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StockStatus.values().forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = { selectedStatus = if (selectedStatus == status) null else status },
                        label = { Text(status.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Result count
            Text(
                "${filtered.size} produk ditemukan",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                EmptyState("Tidak ada produk ditemukan", "🔍")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        StockItemCard(item)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddProductDialog(onDismiss = { showAddDialog = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockItemCard(item: StockItem) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Left: icon + info
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.product.category.icon, fontSize = 20.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            item.product.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            item.product.sku,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        StockStatusBadge(item.status)
                    }
                }

                // Right: quantity
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        formatNumber(item.quantity),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (item.status) {
                            StockStatus.OUT_OF_STOCK -> WMSColors.Error
                            StockStatus.LOW_STOCK    -> WMSColors.Warning
                            else                     -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    Text(
                        item.product.unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Stock progress bar
            Spacer(modifier = Modifier.height(10.dp))
            val max = item.product.minimumStock * 5f
            val progress = (item.quantity / max).coerceIn(0f, 1f)
            val barColor = when (item.status) {
                StockStatus.OUT_OF_STOCK -> WMSColors.Error
                StockStatus.LOW_STOCK    -> WMSColors.Warning
                else                     -> WMSColors.Success
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
                color = barColor,
                trackColor = barColor.copy(alpha = 0.15f)
            )

            // Expanded detail
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DetailItem("Lokasi", item.location.code)
                        DetailItem("Min. Stok", "${item.product.minimumStock} ${item.product.unit}")
                        DetailItem("Kategori", item.product.category.label)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(onClick = {}, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.SwapHoriz, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Transaksi", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddProductDialog(onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(ProductCategory.ELECTRONICS) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Produk Baru", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("Kode SKU") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                Text("Kategori:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ProductCategory.values()) { cat ->
                        FilterChip(
                            selected = selectedCat == cat,
                            onClick = { selectedCat = cat },
                            label = { Text("${cat.icon} ${cat.label}", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, enabled = name.isNotEmpty() && sku.isNotEmpty()) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        shape = RoundedCornerShape(16.dp)
    )
}