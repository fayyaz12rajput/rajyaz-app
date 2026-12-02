package com.rajyaz.marketplace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rajyaz.marketplace.AppViewModel
import com.rajyaz.marketplace.data.DemoData
import com.rajyaz.marketplace.data.Order
import com.rajyaz.marketplace.data.RAAST_ID_NAME
import com.rajyaz.marketplace.data.RAAST_ID_NUMBER
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite

// The Admin Panel. It is reachable ONLY after signing in with the admin
// email (mfayyazrajput1@gmail.com). It is the one and only place where
// payments and orders are approved — buyer and seller screens have no
// approval controls at all.
@Composable
fun AdminPanelScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val user by viewModel.user.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val isAdmin = viewModel.isAdmin
    var tab by remember { mutableStateOf(0) }

    if (!isAdmin) {
        Column(
            modifier = Modifier.fillMaxSize().background(RajyazIvory),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RajyazNavy)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = RajyazWhite)
                }
                Text(text = "Admin Panel", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
            }
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Access denied.",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = RajyazNavy
            )
            Text(
                text = "The Admin Panel is only available to the RAJYAZ admin.",
                fontSize = 14.sp,
                color = Color(0xFF6B7280),
                modifier = Modifier.padding(32.dp)
            )
        }
        return
    }

    val pendingOrders = orders.filter { it.status == "PENDING" }
    val heldAmount = pendingOrders.sumOf { it.price * it.quantity }

    Column(modifier = Modifier.fillMaxSize().background(RajyazIvory)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RajyazNavy)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = RajyazWhite)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Admin Panel", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                Text(text = user?.email ?: "", fontSize = 12.sp, color = Color(0xFFD1D5DB))
            }
        }

        // Overview
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = RajyazNavy),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Payments held by RAJYAZ", fontSize = 13.sp, color = Color(0xFFD1D5DB))
                Text(text = formatPrice(heldAmount), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${pendingOrders.size} orders waiting for approval  •  ${orders.size} total orders",
                    fontSize = 13.sp, color = Color(0xFFD1D5DB)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = RajyazGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Raast ID: $RAAST_ID_NUMBER ($RAAST_ID_NAME)",
                        fontSize = 13.sp, color = RajyazWhite, fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = "All buyer payments come to this Raast ID first. Release money to a seller only after you accept the order.",
                    fontSize = 12.sp, color = Color(0xFFD1D5DB)
                )
            }
        }

        TabRow(selectedTabIndex = tab, containerColor = RajyazWhite) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Pending (${pendingOrders.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("All Orders") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Customers") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Sellers") })
        }

        when (tab) {
            0 -> AdminOrderList(
                orders = pendingOrders,
                emptyText = "No orders waiting for approval.",
                emptyHint = "New orders from buyers will appear here for your approval.",
                showActions = true,
                onAccept = { viewModel.updateOrderStatus(it, "ACCEPTED") },
                onReject = { viewModel.updateOrderStatus(it, "REJECTED") }
            )
            1 -> AdminOrderList(
                orders = orders,
                emptyText = "No orders yet.",
                emptyHint = "Orders placed by buyers will appear here.",
                showActions = false,
                onAccept = {},
                onReject = {}
            )
            2 -> CustomersTab(orders = orders)
            3 -> SellersTab()
        }
    }
}

@Composable
private fun AdminOrderList(
    orders: List<Order>,
    emptyText: String,
    emptyHint: String,
    showActions: Boolean,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit
) {
    if (orders.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = emptyText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
            Text(text = emptyHint, fontSize = 13.sp, color = Color(0xFF6B7280), modifier = Modifier.padding(top = 8.dp))
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders) { order ->
            AdminOrderCard(order = order, showActions = showActions, onAccept = onAccept, onReject = onReject)
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: Order,
    showActions: Boolean,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = RajyazWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            OrderCard(order = order, isSellerView = false)
            if (showActions && order.status == "PENDING") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onAccept(order.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = RajyazWhite)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Accept Order", color = RajyazWhite, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onReject(order.id) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = Color(0xFFB3261E))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", color = Color(0xFFB3261E), fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "Accepting releases the held payment to the seller. Rejecting means the buyer should be refunded.",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}

@Composable
private fun CustomersTab(orders: List<Order>) {
    val customers = orders
        .groupBy { it.buyerId }
        .map { (_, list) -> list.first() to list.size }
    if (customers.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "No customers yet.", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
            Text(text = "Buyers who place orders will appear here.", fontSize = 13.sp, color = Color(0xFF6B7280), modifier = Modifier.padding(top = 8.dp))
        }
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(customers) { (order, count) ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RajyazGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = RajyazWhite, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = order.buyerName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                        Text(text = order.buyerEmail, fontSize = 13.sp, color = Color(0xFF6B7280))
                        Text(text = "Phone: ${order.buyerPhone}  •  WhatsApp: ${order.buyerWhatsapp}", fontSize = 13.sp, color = Color(0xFF6B7280))
                        Text(text = "$count order(s)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = RajyazGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SellersTab() {
    val sellers = DemoData.sellers
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sellers) { seller ->
            val serviceCount = DemoData.services.count { it.sellerId == seller.id }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(RajyazGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = RajyazWhite, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = seller.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                        Text(text = seller.shopName, fontSize = 13.sp, color = Color(0xFF6B7280))
                        RatingStars(rating = seller.rating, starSize = 12)
                        Text(text = "${seller.sales} bookings  •  $serviceCount service(s)", fontSize = 12.sp, color = Color(0xFF6B7280))
                        if (seller.walletNumber.isNotBlank()) {
                            Text(
                                text = "Wallet: ${seller.walletMethod} • ${seller.walletNumber}",
                                fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = RajyazNavy
                            )
                        }
                    }
                }
            }
        }
    }
}
