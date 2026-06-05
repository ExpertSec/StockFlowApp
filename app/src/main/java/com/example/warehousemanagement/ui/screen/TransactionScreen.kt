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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.example.warehousemanagement.data.model.*
import com.example.warehousemanagement.data.repository.SampleData
import com.example.warehousemanagement.ui.component.*
import com.example.warehousemanagement.ui.theme.WMSColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<TransactionType?>(null) }
    var showNewTxnDialog by remember { mutableStateOf(false) }
    var newTxnType by remember { mutableStateOf(TransactionType.INBOUND) }

    val allTxns = SampleData.transactions.sortedByDescending { it.timestamp }
    val filtered = allTxns.filter { txn ->
        (searchQuery.isEmpty() || txn.product.name.contains(searchQuery, ignoreCase = true) ||
                txn.referenceNumber.contains(searchQuery, ignoreCase = true)) &&
                (selectedType == null || txn.type == selectedType)
    }

    Scaffold(
        topBar = {
            WMSTopBar(
                title = "Transaksi Stok",
                subtitle = "${allTxns.size} transaksi",
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Filled.FileDownload, contentDescription = "Export") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewTxnDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Buat Transaksi", tint = Color.White)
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

            // Quick action buttons
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TransactionType.values().forEach { type ->
                    TxnQuickBtn(type, Modifier.weight(1f)) {
                        newTxnType = type
                        showNewTxnDialog = true
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            WMSSearchBar(query = searchQuery, onQueryChange = { searchQuery = it }, placeholder = "Cari no. referensi, produk...")

            Spacer(modifier = Modifier.height(10.dp))

            // Type filter
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = selectedType == null, onClick = { selectedType = null }, label = { Text("Semua") })
                }
                items(TransactionType.values()) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                        label = { Text("${type.icon} ${type.label}", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                EmptyState("Tidak ada transaksi ditemukan", "📋")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    // Group by date
                    val grouped = filtered.groupBy {
                        formatDate(it.timestamp, "dd MMMM yyyy")
                    }
                    grouped.forEach { (date, txns) ->
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HorizontalDivider(modifier = Modifier.weight(1f))
                                Text(date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                HorizontalDivider(modifier = Modifier.weight(1f))
                            }
                        }
                        items(txns, key = { it.id }) { txn ->
                            TransactionCard(txn)
                        }
                    }
                }
            }
        }
    }

    if (showNewTxnDialog) {
        NewTransactionDialog(
            initialType = newTxnType,
            onDismiss = { showNewTxnDialog = false }
        )
    }
}

@Composable
private fun TxnQuickBtn(type: TransactionType, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val color = Color(type.color)
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(type.icon, fontSize = 18.sp)
            Text(type.label.take(8), style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TransactionCard(txn: StockTransaction) {
    val typeColor = Color(txn.type.color)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left accent
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(52.dp)
                    .background(typeColor, RoundedCornerShape(2.dp))
            )

            // Icon
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(typeColor.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) { Text(txn.type.icon, fontSize = 20.sp) }

            // Main info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    txn.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                TransactionTypeBadge(txn.type)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(txn.referenceNumber, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("•", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(txn.location.code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("•", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(txn.performedBy, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Right: qty + time
            Column(horizontalAlignment = Alignment.End) {
                val isOut = txn.type == TransactionType.OUTBOUND
                Text(
                    "${if (isOut) "-" else "+"}${formatNumber(txn.quantity)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isOut) WMSColors.Error else WMSColors.Success
                )
                Text(
                    formatDate(txn.timestamp, "HH:mm"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewTransactionDialog(initialType: TransactionType, onDismiss: () -> Unit) {
    var selectedType by remember { mutableStateOf(initialType) }
    var quantity by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf(SampleData.products.first()) }
    var selectedLocation by remember { mutableStateOf(SampleData.locations.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Transaksi Stok Baru", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Type selector
                Text("Tipe Transaksi:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(TransactionType.values()) { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text("${type.icon} ${type.label}", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = reference,
                    onValueChange = { reference = it },
                    label = { Text("No. Referensi") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    placeholder = { Text("cth. PO-2026001") }
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { if (it.all { c -> c.isDigit() }) quantity = it },
                    label = { Text("Jumlah") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan (opsional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, enabled = quantity.isNotEmpty() && reference.isNotEmpty()) {
                Text("Simpan Transaksi")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        shape = RoundedCornerShape(16.dp)
    )
}