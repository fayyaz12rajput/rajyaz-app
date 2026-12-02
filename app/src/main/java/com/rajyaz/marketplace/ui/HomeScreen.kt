package com.rajyaz.marketplace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rajyaz.marketplace.AppViewModel
import com.rajyaz.marketplace.R
import com.rajyaz.marketplace.data.DemoData
import com.rajyaz.marketplace.data.Service
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite
import kotlinx.coroutines.delay

fun categoryIcon(key: String): ImageVector = when (key) {
    "beauty" -> Icons.Filled.Face
    "home" -> Icons.Filled.Home
    "digital" -> Icons.Filled.Devices
    "design" -> Icons.Filled.Brush
    "repair" -> Icons.Filled.Build
    "education" -> Icons.Filled.MenuBook
    "health" -> Icons.Filled.FitnessCenter
    "photo" -> Icons.Filled.PhotoCamera
    "events" -> Icons.Filled.Event
    "transport" -> Icons.Filled.LocalShipping
    else -> Icons.Filled.Build
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onServiceClick: (String) -> Unit,
    onCartClick: () -> Unit,
    onSellClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onAdminClick: () -> Unit,
    onLogout: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val cart by viewModel.cart.collectAsState()
    val isAdmin = viewModel.isAdmin
    val isSeller = viewModel.isSeller
    var query by remember { mutableStateOf("") }
    val allServices = viewModel.allServices()
    val trending = allServices.filter { it.isTrending }
    val bestSellers = allServices.filter { it.isBestSeller }
    val postings = allServices
    val topSellers = DemoData.sellers.filter { it.isTopSeller }

    val pagerState = rememberPagerState(pageCount = { trending.size.coerceAtLeast(1) })
    val bestPagerState = rememberPagerState(pageCount = { bestSellers.size.coerceAtLeast(1) })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(3500)
            if (trending.isNotEmpty()) {
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % trending.size)
            }
        }
    }
    LaunchedEffect(bestPagerState) {
        while (true) {
            delay(3000)
            if (bestSellers.isNotEmpty()) {
                bestPagerState.animateScrollToPage((bestPagerState.currentPage + 1) % bestSellers.size)
            }
        }
    }

    val shownServices = if (query.isBlank()) postings
    else postings.filter { it.title.contains(query, ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RajyazIvory)
    ) {
        // Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RajyazNavy)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_rajyaz_bag),
                        contentDescription = "RAJYAZ logo",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "RAJYAZ", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                        Text(
                            text = "Hello, ${user?.name?.ifBlank { "Guest" } ?: "Guest"}",
                            fontSize = 12.sp, color = Color(0xFFD1D5DB)
                        )
                    }
                    // The Admin Panel button exists ONLY for the admin email.
                    // Every other account sees no admin UI at all.
                    if (isAdmin) {
                        IconButton(onClick = onAdminClick) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Admin Panel", tint = RajyazGold)
                        }
                    } else {
                        BadgedBox(
                            badge = {
                                if (cart.isNotEmpty()) Badge { Text(text = cart.sumOf { it.quantity }.toString()) }
                            }
                        ) {
                            IconButton(onClick = onCartClick) {
                                Icon(Icons.Filled.ShoppingCart, contentDescription = "Cart", tint = RajyazWhite)
                            }
                        }
                        IconButton(onClick = onOrdersClick) {
                            Icon(Icons.Filled.Receipt, contentDescription = "My Orders", tint = RajyazWhite)
                        }
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Filled.Logout, contentDescription = "Log out", tint = RajyazWhite)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search services...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = RajyazWhite,
                        unfocusedContainerColor = RajyazWhite,
                        focusedBorderColor = RajyazGold,
                        unfocusedBorderColor = RajyazWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Trending top services
        if (trending.isNotEmpty() && query.isBlank()) {
            item { SectionTitle("Trending Top Services") }
            item {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 32.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    val service = trending[page]
                    TrendingHeroCard(service = service, onClick = { onServiceClick(service.id) })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(trending.size) { i ->
                        Box(
                            modifier = Modifier
                                .padding(3.dp)
                                .size(if (i == pagerState.currentPage) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (i == pagerState.currentPage) RajyazGold else Color(0xFFD1D5DB))
                        )
                    }
                }
            }
        }

        // Categories
        if (query.isBlank()) {
            item { SectionTitle("Browse Service Categories") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DemoData.categories) { category ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(76.dp)
                                .clickable { onCategoryClick(category.key) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(RajyazWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon(category.key),
                                    contentDescription = category.name,
                                    tint = RajyazGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = category.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RajyazNavy,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Best-selling services carousel
            if (bestSellers.isNotEmpty()) {
                item { SectionTitle("Best-Selling Services", "View all") { } }
                item {
                    HorizontalPager(
                        state = bestPagerState,
                        contentPadding = PaddingValues(horizontal = 48.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val service = bestSellers[page]
                        ServiceCard(
                            service = service,
                            onClick = { onServiceClick(service.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        // Trending service postings
        item { SectionTitle(if (query.isBlank()) "Trending Service Postings" else "Search Results") }
        val rows = shownServices.chunked(2)
        items(rows) { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { service ->
                    ServiceCard(
                        service = service,
                        onClick = { onServiceClick(service.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        if (query.isBlank()) {
            // Top sellers
            item { SectionTitle("Top Trending Sellers") }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(topSellers) { seller ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            modifier = Modifier.width(150.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(RajyazGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Storefront,
                                        contentDescription = null,
                                        tint = RajyazWhite,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = seller.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                                Text(text = seller.shopName, fontSize = 11.sp, color = Color(0xFF6B7280))
                                Spacer(modifier = Modifier.height(4.dp))
                                RatingStars(rating = seller.rating, starSize = 12)
                                Text(text = "${seller.sales} bookings", fontSize = 11.sp, color = Color(0xFF6B7280))
                            }
                        }
                    }
                }
            }

            // Sell button (sellers only) / Admin Panel button (admin only) + footer
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    if (isAdmin) {
                        androidx.compose.material3.Button(
                            onClick = onAdminClick,
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = RajyazNavy),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = RajyazGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Admin Panel", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                        }
                    } else if (isSeller) {
                        androidx.compose.material3.Button(
                            onClick = onSellClick,
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = RajyazGold),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = RajyazWhite)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Offer a Service on RAJYAZ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                RajyazFooter()
            }
        }
    }
}

@Composable
fun TrendingHeroCard(service: Service, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = RajyazWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box {
            AsyncImage(
                model = service.imageUrls.firstOrNull(),
                contentDescription = service.title,
                placeholder = painterResource(id = R.drawable.ic_rajyaz_bag),
                error = painterResource(id = R.drawable.ic_rajyaz_bag),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )
            if (service.isDemo) {
                Box(modifier = Modifier.padding(10.dp)) { DemoBadge() }
            }
        }
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = service.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = formatPrice(service.price), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                Spacer(modifier = Modifier.width(8.dp))
                RatingStars(rating = service.rating)
            }
            Text(text = "${service.sales} booked", fontSize = 12.sp, color = Color(0xFF6B7280))
        }
    }
}
