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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rajyaz.marketplace.AppViewModel
import com.rajyaz.marketplace.data.ChatMessage
import com.rajyaz.marketplace.data.ChatThread
import com.rajyaz.marketplace.data.Service
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun ChatScreen(
    service: Service,
    thread: ChatThread,
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val threads by viewModel.threads.collectAsState()
    val currentThread = threads.firstOrNull { it.id == thread.id } ?: thread
    val me = user
    var input by remember { mutableStateOf("") }
    var showOfferDialog by remember { mutableStateOf(false) }
    var offerPrice by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(currentThread.messages.size) {
        if (currentThread.messages.isNotEmpty()) {
            listState.animateScrollToItem(currentThread.messages.size - 1)
        }
    }

    fun sendSellerReply(text: String) {
        scope.launch {
            delay(1500)
            viewModel.sendMessage(
                currentThread.id,
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    senderId = currentThread.otherPartyId,
                    senderName = currentThread.otherPartyName,
                    text = text,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun sendText(text: String, isOffer: Boolean = false, price: Double? = null) {
        if (me == null) return
        viewModel.sendMessage(
            currentThread.id,
            ChatMessage(
                id = UUID.randomUUID().toString(),
                senderId = me.id,
                senderName = me.name,
                text = text,
                isOffer = isOffer,
                offerPrice = price,
                timestamp = System.currentTimeMillis()
            )
        )
        sendSellerReply(
            if (isOffer) "Thanks for your offer! Let me check and I will get back to you shortly."
            else "Thanks for your message! I will reply as soon as possible."
        )
    }

    if (showOfferDialog) {
        AlertDialog(
            onDismissRequest = { showOfferDialog = false },
            title = { Text("Make a Price Offer", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Enter the price you would like to pay for \"${service.title}\". The seller can accept or make a counter offer.")
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = offerPrice,
                        onValueChange = { offerPrice = it.filter { c -> c.isDigit() } },
                        label = { Text("Your Offer (Rs)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = offerPrice.toDoubleOrNull()
                        if (price != null && price > 0) {
                            sendText("I would like to book this service for Rs ${price.toInt()}.", isOffer = true, price = price)
                            offerPrice = ""
                            showOfferDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RajyazGold)
                ) { Text("Send Offer", color = RajyazWhite) }
            },
            dismissButton = {
                TextButton(onClick = { showOfferDialog = false }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(RajyazIvory)) {
        // Top bar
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
                Text(text = currentThread.otherPartyName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                Text(text = service.title, fontSize = 12.sp, color = Color(0xFFD1D5DB))
            }
        }

        // Customer details boat panel
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = RajyazWhite),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                SmallBoatIcon()
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(text = "Your details (shared with the seller)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                    Text(text = "Name: ${me?.name ?: "-"}", fontSize = 13.sp, color = RajyazNavy)
                    Text(text = "Phone: ${me?.phone ?: "-"}", fontSize = 13.sp, color = RajyazNavy)
                    Text(text = "WhatsApp: ${me?.whatsapp ?: "-"}", fontSize = 13.sp, color = RajyazNavy)
                }
            }
        }

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(currentThread.messages) { message ->
                val isMine = message.senderId == me?.id
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMine) RajyazGold else RajyazWhite
                        ),
                        modifier = Modifier.fillMaxWidth(0.78f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (message.isOffer) {
                                Text(
                                    text = "PRICE OFFER",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMine) RajyazWhite else RajyazGold
                                )
                            }
                            Text(
                                text = message.text,
                                fontSize = 14.sp,
                                color = if (isMine) RajyazWhite else RajyazNavy
                            )
                            if (message.offerPrice != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Offer: Rs ${message.offerPrice.toInt()}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMine) RajyazWhite else RajyazGold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Offer button + input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            OutlinedButton(
                onClick = { showOfferDialog = true },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.height(44.dp)
            ) {
                Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = RajyazGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Make an Offer", color = RajyazNavy, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RajyazWhite)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Type a message...") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        sendText(input.trim())
                        input = ""
                    }
                },
                modifier = Modifier.background(RajyazGold, RoundedCornerShape(24.dp))
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Send", tint = RajyazWhite)
            }
        }
    }
}
