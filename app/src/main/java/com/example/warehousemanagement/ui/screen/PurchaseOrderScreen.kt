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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseOrderScreen(navController: NavController) {
    var selectedStatus by remember { mutableStateOf<POStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val allPOs = SampleData.purchaseOrders.sortedByDescending { it.createdAt }
    val filtered = allPOs.filter { po ->
        (searchQuery.isEmpty() || po.poNumber.contains(searchQuery, true) || po.supplier.contains(searchQuery, true)) &&
                (selectedStatus == null || po.status == selectedStatus)
    }

    // Summary counts
    val statusCounts = POStatus.values().associateWith { s -> allPOs.count { it.status == s } }

    Scaffold(
        topBar = {
            WMSTopBar(
                title = "Purchase Order",
                subtitle = "${allPOs.size} PO",
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Filled.FileDownload, null) }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Buat PO", tint = Color.White)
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

            // Status summary cards
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(POStatus.values()) { status ->
                    POStatusCard(status = status, count = statusCounts[status] ?: 0,
                        isSelected = selectedStatus == status,
                        onClick = { selectedStatus = if (selectedStatus == status) null else status })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            WMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Cari no. PO, supplier...")

            Spacer(modifier = Modifier.height(8.dp))
            Text("${filtered.size} PO ditemukan", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                EmptyState("Tidak ada purchase order", "📋")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filtered, key = { it.id }) { po ->
                        POCard(po)
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePODialog(onDismiss = { showCreateDialog = false })
    }
}

@Composable
private fun POStatusCard(status: POStatus, count: Int, isSelected: Boolean, onClick: () -> Unit) {
    val color = Color(status.color)
    Card(
        modifier = Modifier
            .width(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) BorderStroke(2.dp, color) else BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) color.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                status.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
private fun POCard(po: PurchaseOrder) {
    var expanded by remember { mutableStateOf(false) }
    val statusColor = Color(po.status.color)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(po.poNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(50), color = statusColor.copy(alpha = 0.12f)) {
                            Text(
                                po.status.label,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Business, null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(po.supplier, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Dibuat: ${formatDate(po.createdAt, "dd MMM yyyy")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${po.items.size} item",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "${formatNumber(po.totalItems)} unit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Icon(
                        if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Expanded: items list
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Detail Item:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))

                    po.items.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(item.product.category.icon, fontSize = 16.sp)
                                Column {
                                    Text(item.product.name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.product.sku, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${formatNumber(item.quantity)} ${item.product.unit}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                if (item.unitPrice > 0) {
                                    Text(formatCurrency(item.totalPrice), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Actions based on status
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        when (po.status) {
                            POStatus.PENDING -> {
                                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Tolak") }
                                Button(onClick = {}, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) { Text("Setujui") }
                            }
                            POStatus.APPROVED -> {
                                Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Tandai Diterima") }
                            }
                            else -> {
                                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) { Text("Lihat Detail") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePODialog(onDismiss: () -> Unit) {
    var supplier by remember { mutableStateOf("") }
    var poNumber by remember { mutableStateOf("PO-${System.currentTimeMillis().toString().takeLast(6)}") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Purchase Order", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = poNumber,
                    onValueChange = { poNumber = it },
                    label = { Text("Nomor PO") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                OutlinedTextField(
                    value = supplier,
                    onValueChange = { supplier = it },
                    label = { Text("Nama Supplier") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )
                Text(
                    "Item produk dapat ditambahkan setelah PO dibuat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, enabled = supplier.isNotEmpty()) { Text("Buat PO") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        shape = RoundedCornerShape(16.dp)
    )
}