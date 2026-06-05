package com.example.warehousemanagement.data.repository


import com.example.warehousemanagement.data.model.*
import java.util.*

object SampleData {

    val locations = listOf(
        WarehouseLocation("loc1", "A", "01", "L1", 200),
        WarehouseLocation("loc2", "A", "01", "L2", 200),
        WarehouseLocation("loc3", "A", "02", "L1", 150),
        WarehouseLocation("loc4", "B", "01", "L1", 300),
        WarehouseLocation("loc5", "B", "02", "L1", 300),
        WarehouseLocation("loc6", "B", "02", "L2", 300),
        WarehouseLocation("loc7", "C", "01", "L1", 100),
        WarehouseLocation("loc8", "C", "01", "L2", 100),
    )

    val products = listOf(
        Product("p1", "SKU-001", "Resistor 10kΩ", ProductCategory.ELECTRONICS, "Resistor 10kΩ 1/4W", "pcs", 100),
        Product("p2", "SKU-002", "Kapasitor 100µF", ProductCategory.ELECTRONICS, "Kapasitor Elektrolit 100µF 25V", "pcs", 50),
        Product("p3", "SKU-003", "Arduino UNO R3", ProductCategory.ELECTRONICS, "Mikrokontroler Arduino UNO R3", "unit", 10),
        Product("p4", "SKU-004", "NodeMCU ESP8266", ProductCategory.ELECTRONICS, "WiFi Module ESP8266 NodeMCU V3", "unit", 10),
        Product("p5", "SKU-005", "Kabel Jumper Male-Male", ProductCategory.ELECTRONICS, "Kabel Jumper 40cm", "set", 20),
        Product("p6", "SKU-006", "PCB Blank 10x10", ProductCategory.ELECTRONICS, "PCB Polos FR4 10x10cm", "pcs", 25),
        Product("p7", "SKU-007", "Baut M3x10", ProductCategory.MECHANICAL, "Baut Stainless M3 panjang 10mm", "pcs", 200),
        Product("p8", "SKU-008", "Mur M3", ProductCategory.MECHANICAL, "Mur Hex M3 Stainless", "pcs", 200),
        Product("p9", "SKU-009", "Timah Solder 60/40", ProductCategory.CONSUMABLE, "Kawat Solder 60/40 diameter 0.8mm", "roll", 15),
        Product("p10", "SKU-010", "Flux Pasta", ProductCategory.CONSUMABLE, "Flux Pasta Solder 50g", "pcs", 30),
        Product("p11", "SKU-011", "Solder Iron 60W", ProductCategory.TOOLS, "Solder Besi 60W Adjustable", "unit", 5),
        Product("p12", "SKU-012", "LCD 16x2 I2C", ProductCategory.ELECTRONICS, "LCD 16x2 dengan Module I2C", "unit", 15),
    )

    val stockItems = listOf(
        StockItem("s1", products[0], locations[0], 450),
        StockItem("s2", products[1], locations[0], 80),
        StockItem("s3", products[2], locations[1], 8),   // low
        StockItem("s4", products[3], locations[1], 12),
        StockItem("s5", products[4], locations[2], 35),
        StockItem("s6", products[5], locations[2], 5),   // low
        StockItem("s7", products[6], locations[3], 650),
        StockItem("s8", products[7], locations[3], 320),
        StockItem("s9", products[8], locations[4], 0),   // out
        StockItem("s10", products[9], locations[4], 22),
        StockItem("s11", products[10], locations[5], 3), // low
        StockItem("s12", products[11], locations[6], 18),
    )

    val transactions: List<StockTransaction> = run {
        val cal = Calendar.getInstance()
        buildList {
            add(StockTransaction("t1", TransactionType.INBOUND, products[0], locations[0], 200, "PO-2026001", "Penerimaan dari supplier", "Budi", cal.apply { add(Calendar.HOUR, -1) }.time))
            add(StockTransaction("t2", TransactionType.OUTBOUND, products[2], locations[1], 2, "SO-2026045", "Pengiriman ke produksi", "Siti", cal.apply { add(Calendar.HOUR, -2) }.time))
            add(StockTransaction("t3", TransactionType.TRANSFER, products[5], locations[2], 10, "TF-2026012", "Pindah ke rak B", "Andi", cal.apply { add(Calendar.HOUR, -3) }.time))
            add(StockTransaction("t4", TransactionType.INBOUND, products[6], locations[3], 300, "PO-2026002", "Restock baut M3", "Budi", cal.apply { add(Calendar.DAY_OF_MONTH, -1) }.time))
            add(StockTransaction("t5", TransactionType.OUTBOUND, products[1], locations[0], 20, "SO-2026046", "Order proyek IoT", "Rina", cal.apply { add(Calendar.DAY_OF_MONTH, -1) }.time))
            add(StockTransaction("t6", TransactionType.ADJUSTMENT, products[8], locations[4], -5, "ADJ-2026003", "Koreksi stok fisik", "Admin", cal.apply { add(Calendar.DAY_OF_MONTH, -2) }.time))
            add(StockTransaction("t7", TransactionType.RETURN, products[3], locations[1], 2, "RTN-2026001", "Barang cacat dikembalikan", "Siti", cal.apply { add(Calendar.DAY_OF_MONTH, -2) }.time))
            add(StockTransaction("t8", TransactionType.INBOUND, products[11], locations[6], 10, "PO-2026003", "LCD baru", "Budi", cal.apply { add(Calendar.DAY_OF_MONTH, -3) }.time))
        }
    }

    val purchaseOrders = listOf(
        PurchaseOrder("po1", "PO-2026001", "CV Elektronik Jaya",
            listOf(POItem(products[0], 500, 150.0), POItem(products[1], 100, 2500.0)),
            POStatus.RECEIVED, Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -5) }.time),
        PurchaseOrder("po2", "PO-2026002", "Toko Besi Mandiri",
            listOf(POItem(products[6], 1000, 250.0), POItem(products[7], 1000, 200.0)),
            POStatus.RECEIVED, Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -3) }.time),
        PurchaseOrder("po3", "PO-2026003", "CV Elektronik Jaya",
            listOf(POItem(products[11], 20, 45000.0)),
            POStatus.APPROVED, Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -1) }.time),
        PurchaseOrder("po4", "PO-2026004", "Distributor Teknik",
            listOf(POItem(products[8], 30, 35000.0), POItem(products[9], 50, 25000.0)),
            POStatus.PENDING),
        PurchaseOrder("po5", "PO-2026005", "CV Elektronik Jaya",
            listOf(POItem(products[2], 20, 85000.0), POItem(products[3], 20, 75000.0)),
            POStatus.PENDING),
    )

    val dashboard = DashboardSummary(
        totalProducts = products.size,
        totalStockItems = stockItems.sumOf { it.quantity },
        lowStockCount = stockItems.count { it.status == StockStatus.LOW_STOCK },
        outOfStockCount = stockItems.count { it.status == StockStatus.OUT_OF_STOCK },
        todayInbound = 210,
        todayOutbound = 22,
        pendingPO = purchaseOrders.count { it.status == POStatus.PENDING },
        totalLocations = locations.size
    )
}