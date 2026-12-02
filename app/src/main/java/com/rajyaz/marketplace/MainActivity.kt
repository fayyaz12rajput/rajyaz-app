package com.rajyaz.marketplace

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rajyaz.marketplace.ui.AuthScreen
import com.rajyaz.marketplace.ui.CartScreen
import com.rajyaz.marketplace.ui.CategoryScreen
import com.rajyaz.marketplace.ui.ChatScreen
import com.rajyaz.marketplace.ui.HomeScreen
import com.rajyaz.marketplace.ui.OrdersScreen
import com.rajyaz.marketplace.ui.ProductDetailScreen
import com.rajyaz.marketplace.ui.SellScreen
import com.rajyaz.marketplace.ui.theme.RajyazTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RajyazTheme {
                val navController = rememberNavController()
                val user by viewModel.user.collectAsState()

                // If a session already exists, skip the login screen.
                LaunchedEffect(user) {
                    if (user != null) {
                        val current = navController.currentDestination?.route
                        if (current == "auth") {
                            navController.navigate("home") {
                                popUpTo("auth") { inclusive = true }
                            }
                        }
                    }
                }

                NavHost(navController = navController, startDestination = "auth") {
                    composable("auth") {
                        AuthScreen(
                            viewModel = viewModel,
                            onAuthSuccess = {
                                navController.navigate("home") {
                                    popUpTo("auth") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onProductClick = { id -> navController.navigate("detail/$id") },
                            onCartClick = { navController.navigate("cart") },
                            onSellClick = { navController.navigate("sell") },
                            onOrdersClick = { navController.navigate("orders") },
                            onCategoryClick = { key -> navController.navigate("category/$key") },
                            onLogout = {
                                viewModel.setUser(null)
                                navController.navigate("auth") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable(
                        "detail/{productId}",
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val productId = backStackEntry.arguments?.getString("productId") ?: ""
                        val product = viewModel.productById(productId)
                        if (product != null) {
                            ProductDetailScreen(
                                product = product,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onChat = { navController.navigate("chat/${product.id}") },
                                onBuyNow = {
                                    viewModel.addToCart(product)
                                    navController.navigate("cart")
                                },
                                onAddedToCart = {
                                    Toast.makeText(this@MainActivity, "Added to cart", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                    composable(
                        "chat/{productId}",
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val productId = backStackEntry.arguments?.getString("productId") ?: ""
                        val product = viewModel.productById(productId)
                        val me = user
                        if (product != null && me != null) {
                            val thread = viewModel.getOrCreateThread(product, me)
                            ChatScreen(
                                product = product,
                                thread = thread,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("sell") {
                        SellScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onListed = {
                                Toast.makeText(this@MainActivity, "Your product is now listed!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("cart") {
                        CartScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onOrderPlaced = {
                                Toast.makeText(this@MainActivity, "Order placed! Payment is held until admin approval.", Toast.LENGTH_LONG).show()
                                navController.navigate("orders") {
                                    popUpTo("cart") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("orders") {
                        OrdersScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(
                        "category/{key}",
                        arguments = listOf(navArgument("key") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val key = backStackEntry.arguments?.getString("key") ?: ""
                        CategoryScreen(
                            categoryKey = key,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onProductClick = { id -> navController.navigate("detail/$id") }
                        )
                    }
                }
            }
        }
    }
}
