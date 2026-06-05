package com.example.warehousemanagement.data.model

import java.util.Date
import java.util.UUID

// ─── Product / Item ───────────────────────────────────────────────────────────
data class Product(
    val id: String = UUID.randomUUID().toString(),
    val sku: String,
    val name: String,
    val category: ProductCategory,
    val description: String = "",
    val unit: String = "pcs",
    val minimumStock: Int = 10,
    val imageUrl: String = "",
    val createdAt: Date = Date()
)

enum class ProductCategory(val label: String, val icon: String) {
    ELECTRONICS("Elektronik", "💻"),
    MECHANICAL("Mekanikal", "⚙️"),
    CONSUMABLE("Konsumabel", "📦"),
    RAW_MATERIAL("Bahan Baku", "🏗️"),
    FINISHED_GOODS("Barang Jadi", "✅"),
    TOOLS("Perkakas", "🔧"),
    OTHER("Lainnya", "📁")
}

// ─── Warehouse Location ───────────────────────────────────────────────────────
data class WarehouseLocation(
    val id: String = UUID.randomUUID().toString(),
    val zone: String,       // e.g. "A", "B", "C"
    val rack: String,       // e.g. "01", "02"
    val shelf: String,      // e.g. "L1", "L2", "L3"
    val maxCapacity: Int = 100
) {
    val code: String get() = "$zone-$rack-$shelf"
}

// ─── Stock / Inventory ────────────────────────────────────────────────────────
data class StockItem(
    val id: String = UUID.randomUUID().toString(),
    val product: Product,
    val location: WarehouseLocation,
    val quantity: Int,
    val batchNumber: String = "",
    val expiryDate: Date? = null,
    val lastUpdated: Date = Date()
) {
    val status: StockStatus get() = when {
        quantity <= 0 -> StockStatus.OUT_OF_STOCK
        quantity <= product.minimumStock -> StockStatus.LOW_STOCK
        else -> StockStatus.AVAILABLE
    }
}

enum class StockStatus(val label: String, val color: Long) {
    AVAILABLE("Tersedia", 0xFF4CAF50),
    LOW_STOCK("Stok Rendah", 0xFFFF9800),
    OUT_OF_STOCK("Habis", 0xFFF44336)
}

// ─── Transaction ──────────────────────────────────────────────────────────────
data class StockTransaction(
    val id: String = UUID.randomUUID().toString(),
    val type: TransactionType,
    val product: Product,
    val location: WarehouseLocation,
    val quantity: Int,
    val referenceNumber: String = "",
    val notes: String = "",
    val performedBy: String = "Admin",
    val timestamp: Date = Date()
)

enum class TransactionType(val label: String, val icon: String, val color: Long) {
    INBOUND("Penerimaan", "📥", 0xFF4CAF50),
    OUTBOUND("Pengeluaran", "📤", 0xFFF44336),
    TRANSFER("Transfer", "🔄", 0xFF2196F3),
    ADJUSTMENT("Penyesuaian", "✏️", 0xFFFF9800),
    RETURN("Retur", "↩️", 0xFF9C27B0)
}

// ─── Purchase Order ───────────────────────────────────────────────────────────
data class PurchaseOrder(
    val id: String = UUID.randomUUID().toString(),
    val poNumber: String,
    val supplier: String,
    val items: List<POItem>,
    val status: POStatus = POStatus.PENDING,
    val createdAt: Date = Date(),
    val expectedDate: Date? = null
) {
    val totalItems: Int get() = items.sumOf { it.quantity }
}

data class POItem(
    val product: Product,
    val quantity: Int,
    val unitPrice: Double = 0.0
) {
    val totalPrice: Double get() = quantity * unitPrice
}

enum class POStatus(val label: String, val color: Long) {
    PENDING("Menunggu", 0xFFFF9800),
    APPROVED("Disetujui", 0xFF2196F3),
    RECEIVED("Diterima", 0xFF4CAF50),
    CANCELLED("Dibatalkan", 0xFFF44336)
}

// ─── Dashboard Summary ────────────────────────────────────────────────────────
data class DashboardSummary(
    val totalProducts: Int,
    val totalStockItems: Int,
    val lowStockCount: Int,
    val outOfStockCount: Int,
    val todayInbound: Int,
    val todayOutbound: Int,
    val pendingPO: Int,
    val totalLocations: Int
)