package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.DealersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.OliveBright
import com.example.ui.theme.OliveDeep
import com.example.ui.theme.OliveLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SniperBlue
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalCardElevated
import com.example.ui.theme.TacticalCharcoal
import com.example.ui.theme.TacticalSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

object NenzRoutes {
    const val CATALOG = "catalog"
    const val CALCULATOR = "calculator"
    const val SCANNER = "scanner"
    const val DEALERS = "dealers"
    const val CART = "cart"
    const val PRODUCT = "product/{productId}"
    const val CHECKOUT = "checkout"

    fun product(productId: String) = "product/$productId"
}

private enum class TopTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    CATALOG(NenzRoutes.CATALOG, "Catalog", Icons.Outlined.Storefront, Icons.Filled.Storefront),
    CALCULATOR(NenzRoutes.CALCULATOR, "Calc", Icons.Outlined.Calculate, Icons.Filled.Calculate),
    SCANNER(NenzRoutes.SCANNER, "Verify", Icons.Outlined.QrCodeScanner, Icons.Filled.QrCodeScanner),
    DEALERS(NenzRoutes.DEALERS, "Dealers", Icons.Outlined.LocationOn, Icons.Filled.LocationOn),
    CART(NenzRoutes.CART, "Cart", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart),
}

@Composable
fun NenzApp(viewModel: NenzViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val cartCount by viewModel.cartCount.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val showChrome = currentRoute in TopTab.entries.map { it.route }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearSnackbar()
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalCharcoal),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = TacticalCharcoal,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = TacticalCardElevated,
                        contentColor = TextPrimary,
                        actionColor = OliveBright,
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useNavRail) {
                    ColumnBottomBar(
                        currentRoute = currentRoute,
                        cartCount = cartCount,
                        onSelectTab = ::navigateToTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (showChrome && useNavRail) {
                    TacticalNavRail(
                        currentRoute = currentRoute,
                        cartCount = cartCount,
                        onSelectTab = ::navigateToTab,
                    )
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentPadding = if (showChrome && !useNavRail) {
                        innerPadding
                    } else if (showChrome && useNavRail) {
                        PaddingValues(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding(),
                        )
                    } else {
                        PaddingValues(0.dp)
                    }

                    NavHost(
                        navController = navController,
                        startDestination = NenzRoutes.CATALOG,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (useNavRail) Modifier.widthIn(max = 760.dp) else Modifier),
                    ) {
                        composable(NenzRoutes.CATALOG) {
                            CatalogScreen(
                                viewModel = viewModel,
                                onProductClick = { id -> navController.navigate(NenzRoutes.product(id)) },
                                onQuickVerifyClick = { navigateToTab(NenzRoutes.SCANNER) },
                                contentPadding = contentPadding,
                            )
                        }
                        composable(NenzRoutes.CALCULATOR) {
                            CalculatorScreen(
                                viewModel = viewModel,
                                onProductClick = { id -> navController.navigate(NenzRoutes.product(id)) },
                                contentPadding = contentPadding,
                            )
                        }
                        composable(NenzRoutes.SCANNER) {
                            ScannerScreen(
                                viewModel = viewModel,
                                onOpenProduct = { id -> navController.navigate(NenzRoutes.product(id)) },
                                contentPadding = contentPadding,
                            )
                        }
                        composable(NenzRoutes.DEALERS) {
                            DealersScreen(
                                viewModel = viewModel,
                                contentPadding = contentPadding,
                            )
                        }
                        composable(NenzRoutes.CART) {
                            CartScreen(
                                viewModel = viewModel,
                                onBrowseCatalog = { navigateToTab(NenzRoutes.CATALOG) },
                                onProductClick = { id -> navController.navigate(NenzRoutes.product(id)) },
                                onProceedToCheckout = { navController.navigate(NenzRoutes.CHECKOUT) },
                                contentPadding = contentPadding,
                            )
                        }
                        composable(
                            route = NenzRoutes.PRODUCT,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType }),
                        ) { entry ->
                            val productId = entry.arguments?.getString("productId") ?: "bb-048"
                            ProductDetailScreen(
                                productId = productId,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onVerifyBatch = { batchCode ->
                                    viewModel.verifyBatchCode(batchCode)
                                    navigateToTab(NenzRoutes.SCANNER)
                                },
                                onSelectRelatedProduct = { relatedId ->
                                    navController.navigate(NenzRoutes.product(relatedId)) {
                                        popUpTo(NenzRoutes.PRODUCT) { inclusive = true }
                                    }
                                },
                            )
                        }
                        composable(NenzRoutes.CHECKOUT) {
                            CheckoutScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOrderCompleteHome = {
                                    navController.popBackStack(NenzRoutes.CATALOG, inclusive = false)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnBottomBar(
    currentRoute: String?,
    cartCount: Int,
    onSelectTab: (String) -> Unit,
) {
    androidx.compose.foundation.layout.Column {
        HorizontalDivider(color = TacticalBorder)
        NavigationBar(
            containerColor = TacticalSurface,
            windowInsets = WindowInsets.navigationBars,
        ) {
            TopTab.entries.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab.route) },
                    modifier = Modifier.testTag("tab_${tab.route}"),
                    icon = {
                        if (tab == TopTab.CART && cartCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = SniperBlue,
                                        contentColor = TacticalCharcoal,
                                    ) {
                                        Text(
                                            text = if (cartCount > 99) "99+" else cartCount.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.icon,
                                    contentDescription = tab.label,
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.icon,
                                contentDescription = tab.label,
                            )
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PureWhite,
                        selectedTextColor = OliveBright,
                        indicatorColor = OliveDeep,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                    ),
                )
            }
        }
    }
}

@Composable
private fun TacticalNavRail(
    currentRoute: String?,
    cartCount: Int,
    onSelectTab: (String) -> Unit,
) {
    NavigationRail(
        containerColor = TacticalSurface,
        header = { Spacer(Modifier) },
    ) {
        TopTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab.route) },
                icon = {
                    if (tab == TopTab.CART && cartCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = SniperBlue, contentColor = TacticalCharcoal) {
                                    Text(cartCount.toString(), style = MaterialTheme.typography.labelSmall)
                                }
                            },
                        ) {
                            Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = tab.label)
                        }
                    } else {
                        Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = tab.label)
                    }
                },
                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = PureWhite,
                    selectedTextColor = OliveBright,
                    indicatorColor = OliveDeep,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                ),
            )
        }
    }
}
