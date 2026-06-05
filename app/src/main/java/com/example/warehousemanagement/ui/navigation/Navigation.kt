package com.example.warehousemanagement.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.warehousemanagement.ui.screen.*

sealed class Screen(val route: String, val label: String, val icon: ImageVector, val iconSelected: ImageVector) {
    object Dashboard   : Screen("dashboard",   "Dashboard",  Icons.Outlined.Home,        Icons.Filled.Home)
    object Inventory   : Screen("inventory",   "Inventori",  Icons.Outlined.Inventory2,  Icons.Filled.Inventory2)
    object Transaction : Screen("transaction", "Transaksi",  Icons.Outlined.SwapHoriz,   Icons.Filled.SwapHoriz)
    object PurchaseOrder: Screen("po",         "Order",      Icons.Outlined.Assignment,  Icons.Filled.Assignment)
    object Report      : Screen("report",      "Laporan",    Icons.Outlined.BarChart,     Icons.Filled.BarChart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WMSNavigation() {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Dashboard,
        Screen.Inventory,
        Screen.Transaction,
        Screen.PurchaseOrder,
        Screen.Report,
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = androidx.compose.ui.unit.Dp(4f)
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                if (selected) screen.iconSelected else screen.icon,
                                contentDescription = screen.label
                            )
                        },
                        label = { Text(screen.label, style = MaterialTheme.typography.labelSmall) },
                        selected = selected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = MaterialTheme.colorScheme.primary,
                            selectedTextColor   = MaterialTheme.colorScheme.primary,
                            indicatorColor      = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Dashboard.route,
            modifier         = Modifier.padding(innerPadding),
            enterTransition  = { fadeIn() + slideInHorizontally { it / 4 } },
            exitTransition   = { fadeOut() + slideOutHorizontally { -it / 4 } },
        ) {
            composable(Screen.Dashboard.route)    { DashboardScreen(navController) }
            composable(Screen.Inventory.route)    { InventoryScreen(navController) }
            composable(Screen.Transaction.route)  { TransactionScreen(navController) }
            composable(Screen.PurchaseOrder.route){ PurchaseOrderScreen(navController) }
            composable(Screen.Report.route)       { ReportScreen(navController) }
        }
    }
}