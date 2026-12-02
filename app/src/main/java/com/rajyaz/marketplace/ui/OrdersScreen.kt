package com.rajyaz.marketplace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rajyaz.marketplace.AppViewModel
import com.rajyaz.marketplace.data.Order
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite

@Composable
fun statusColor(status: String): Color = when (status) {
    "ACCEPTED" -> Color(0xFF15803D)
    "REJECTED" -> Color(0xFFB3261E)
    else -> RajyazGold
}

@Composable
fun OrderCard(order: Order, isAdmin: Boolean, onAccept: (() -> Unit)? = null, onReject: (() -> Unit)? = null) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = RajyazWhite),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = order.productImage,
                    contentDescription = order.productTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = order.productTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                    Text(text = formatPrice(order.price * order.quantity), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                    Text(text = "Quantity: ${order.quantity}  •  ${order.paymentMethod}", fontSize = 12.sp, color = Color(0xFF6B7280))
                }
                Text(
                    text = order.status,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RajyazWhite,
                    modifier = Modifier
                        .background(statusColor(order.status), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = "Buyer: ${order.buyerName} (${order.buyerEmail})", fontSize = 13.sp, color = RajyazNavy)
            Text(text = "Phone: ${order.buyerPhone}  •  WhatsApp: ${order.buyerWhatsapp}", fontSize = 13.sp, color = RajyazNavy)
            Text(text = "Seller: ${order.sellerName}", fontSize = 13.sp, color = RajyazNavy)
            if (order.proofImageUri.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Payment Proof:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                Spacer(modifier = Modifier.height(4.dp))
                AsyncImage(
                    model = order.proofImageUri,
                    contentDescription = "Payment proof",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
            if (isAdmin && order.status == "PENDING") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onAccept?.invoke() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = RajyazWhite)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Accept", color = RajyazWhite, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onReject?.invoke() },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = Color(0xFFB3261E))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", color = Color(0xFFB3261E), fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "Payment is held by RAJYAZ until you accept this order.",
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
            if (!isAdmin) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (order.status) {
                        "PENDING" -> "Your payment is held by RAJYAZ. The admin is reviewing your order."
                        "ACCEPTED" -> "Your order has been accepted! The seller will contact you soon."
                        else -> "Your order was rejected. Please contact support for a refund."
                    },
                    fontSize = 12.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}

@Composable
fun OrdersScreen(viewModel: AppViewModel, onBack: () -> Unit) {
    val user by viewModel.user.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val isAdmin = viewModel.isAdmin
    var tab by remember { mutableStateOf(0) }

    val myOrders = orders.filter { it.buyerId == user?.id }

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
            Text(text = "Orders", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
        }

        if (isAdmin) {
            TabRow(selectedTabIndex = tab, containerColor = RajyazWhite) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("My Orders") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Admin Orders") })
            }
        }

        val list = if (isAdmin && tab == 1) orders else myOrders
        if (list.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isAdmin && tab == 1) "No orders yet." else "You have no orders yet.",
                    fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazNavy
                )
                Text(
                    text = if (isAdmin && tab == 1) "New orders from buyers will appear here for your approval."
                    else "Orders you place will appear here with their status.",
                    fontSize = 13.sp, color = Color(0xFF6B7280),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list) { order ->
                    OrderCard(
                        order = order,
                        isAdmin = isAdmin && tab == 1,
                        onAccept = { viewModel.updateOrderStatus(order.id, "ACCEPTED") },
                        onReject = { viewModel.updateOrderStatus(order.id, "REJECTED") }
                    )
                }
            }
        }
    }
}
