package com.rajyaz.marketplace.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.rajyaz.marketplace.data.DemoData
import com.rajyaz.marketplace.data.Order
import com.rajyaz.marketplace.data.RAAST_ID_NAME
import com.rajyaz.marketplace.data.RAAST_ID_NUMBER
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite
import java.util.UUID

val PAYMENT_METHODS = listOf("EasyPaisa", "JazzCash")

@Composable
fun CartScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val cart by viewModel.cart.collectAsState()
    val user by viewModel.user.collectAsState()
    var showCheckout by remember { mutableStateOf(false) }
    var paymentMethod by remember { mutableStateOf(PAYMENT_METHODS[0]) }
    var proofUri by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var placing by remember { mutableStateOf(false) }

    val proofPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) proofUri = uri }

    val total = cart.sumOf { it.price * it.quantity }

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
            Text(text = "My Cart", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
        }

        if (cart.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "Your cart is empty.", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                Text(
                    text = "Browse the marketplace and add services you like.",
                    fontSize = 14.sp, color = Color(0xFF6B7280),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            return
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            cart.forEach { item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                            Text(text = formatPrice(item.price), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                            Text(text = "Quantity: ${item.quantity}", fontSize = 12.sp, color = Color(0xFF6B7280))
                        }
                        IconButton(onClick = { viewModel.removeFromCart(item.serviceId) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove", tint = Color(0xFFB3261E))
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Total", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                    Text(text = formatPrice(total), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                }
            }

            if (!showCheckout) {
                Button(
                    onClick = { showCheckout = true },
                    colors = ButtonDefaults.buttonColors(containerColor = RajyazGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Proceed to Checkout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                }
            } else {
                // Where the buyer must pay: the platform's Raast ID only.
                // Money goes to RAJYAZ (Fayyaz) first and is held until the
                // admin approves the order. It never goes to the seller here.
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = RajyazNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = "Pay to RAJYAZ via Raast ID", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Raast ID Number: $RAAST_ID_NUMBER", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                        Text(text = "Name: $RAAST_ID_NAME", fontSize = 14.sp, color = Color(0xFFD1D5DB))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Send your payment to this Raast ID using EasyPaisa or JazzCash, then upload the payment screenshot below as proof. Your payment is held safely by RAJYAZ until the admin approves your order — the seller is paid only after approval.",
                            fontSize = 13.sp,
                            color = Color(0xFFD1D5DB)
                        )
                    }
                }
                Text(text = "Payment Method", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                PAYMENT_METHODS.forEach { method ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            colors = RadioButtonDefaults.colors(selectedColor = RajyazGold)
                        )
                        Text(text = method, fontSize = 14.sp, color = RajyazNavy)
                    }
                }
                Text(
                    text = "Upload your payment screenshot or receipt as proof. Your payment is held safely by RAJYAZ until the admin accepts your order.",
                    fontSize = 13.sp,
                    color = Color(0xFF6B7280)
                )
                if (proofUri != null) {
                    AsyncImage(
                        model = proofUri,
                        contentDescription = "Payment proof",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                OutlinedButton(
                    onClick = { proofPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Upload, contentDescription = null, tint = RajyazGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (proofUri == null) "Upload Payment Screenshot" else "Change Screenshot", color = RajyazNavy)
                }

                if (error != null) {
                    Text(text = error!!, fontSize = 13.sp, color = Color(0xFFB3261E))
                }

                Button(
                    onClick = {
                        if (proofUri == null) {
                            error = "Please upload your payment screenshot as proof of payment."
                            return@Button
                        }
                        if (user == null) {
                            error = "Please log in first."
                            return@Button
                        }
                        placing = true
                        cart.forEach { item ->
                            val service = viewModel.serviceById(item.serviceId)
                            val seller = service?.let { DemoData.sellerById(it.sellerId) }
                            viewModel.placeOrder(
                                Order(
                                    id = UUID.randomUUID().toString(),
                                    serviceId = item.serviceId,
                                    serviceTitle = item.title,
                                    serviceImage = item.imageUrl,
                                    price = item.price,
                                    quantity = item.quantity,
                                    buyerId = user!!.id,
                                    buyerName = user!!.name,
                                    buyerEmail = user!!.email,
                                    buyerPhone = user!!.phone,
                                    buyerWhatsapp = user!!.whatsapp,
                                    sellerId = item.sellerId,
                                    sellerName = seller?.name ?: "Seller",
                                    paymentMethod = paymentMethod,
                                    proofImageUri = proofUri.toString(),
                                    status = "PENDING",
                                    createdAt = System.currentTimeMillis()
                                )
                            )
                        }
                        viewModel.clearCart()
                        placing = false
                        onOrderPlaced()
                    },
                    enabled = !placing,
                    colors = ButtonDefaults.buttonColors(containerColor = RajyazGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Place Order", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
