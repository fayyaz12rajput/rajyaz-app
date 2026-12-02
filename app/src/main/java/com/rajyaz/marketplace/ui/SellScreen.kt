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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rajyaz.marketplace.AppViewModel
import com.rajyaz.marketplace.data.DemoData
import com.rajyaz.marketplace.data.Service
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite
import java.util.UUID

@Composable
fun SellScreen(viewModel: AppViewModel, onBack: () -> Unit, onListed: () -> Unit) {
    val user by viewModel.user.collectAsState()

    // Only registered sellers can offer services.
    if (!viewModel.isSeller) {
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
                Text(text = "Offer a Service", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
            }
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "Only sellers can offer services.",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = RajyazNavy,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Text(
                text = "You signed up as a buyer. To offer services, sign up with a seller account and attach your EasyPaisa or JazzCash wallet.",
                fontSize = 14.sp,
                color = Color(0xFF6B7280),
                modifier = Modifier.padding(32.dp)
            )
        }
        return
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var categoryKey by remember { mutableStateOf<String?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var isSubscription by remember { mutableStateOf(false) }
    var subscriptionPeriod by remember { mutableStateOf("Monthly") }
    var imageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris -> imageUris = uris.take(5) }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) videoUri = uri }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RajyazGold,
        focusedLabelColor = RajyazNavy
    )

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
            Text(text = "Offer a Service", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "List a Service", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
            Text(text = "Add up to 5 photos and 1 video of your service.", fontSize = 13.sp, color = Color(0xFF6B7280))

            // The seller's own receiving wallet (attached at sign up).
            if (user?.walletNumber?.isNotBlank() == true) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = RajyazGold, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Your Payment Wallet", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                            Text(
                                text = "${user!!.walletMethod} • ${user!!.walletNumber}",
                                fontSize = 13.sp, color = Color(0xFF6B7280)
                            )
                            Text(
                                text = "RAJYAZ will send your earnings here after the admin approves an order.",
                                fontSize = 12.sp, color = Color(0xFF6B7280)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Service Title") },
                singleLine = true, colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Description / Details") },
                colors = fieldColors,
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = priceText, onValueChange = { priceText = it.filter { c -> c.isDigit() } },
                label = { Text("Price (Rs)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            // Subscription service
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isSubscription,
                    onCheckedChange = { isSubscription = it },
                    colors = CheckboxDefaults.colors(checkedColor = RajyazGold)
                )
                Column {
                    Text(text = "This is a subscription service", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = RajyazNavy)
                    Text(text = "For example, a monthly package buyers subscribe to.", fontSize = 12.sp, color = Color(0xFF6B7280))
                }
            }
            if (isSubscription) {
                OutlinedTextField(
                    value = subscriptionPeriod, onValueChange = { subscriptionPeriod = it },
                    label = { Text("Subscription Period (e.g. Monthly)") },
                    singleLine = true, colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Category picker (mandatory)
            Column {
                OutlinedButton(
                    onClick = { categoryExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(
                        text = categoryKey?.let { DemoData.categories.firstOrNull { c -> c.key == it }?.name }
                            ?: "Select Category (Required)",
                        color = if (categoryKey == null) Color(0xFF6B7280) else RajyazNavy,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = RajyazNavy)
                }
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    DemoData.categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = { categoryKey = category.key; categoryExpanded = false }
                        )
                    }
                }
            }

            // Photos
            Text(text = "Photos (${imageUris.size}/5)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(imageUris) { uri ->
                    AsyncImage(
                        model = uri,
                        contentDescription = "Service photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }
            OutlinedButton(
                onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = RajyazGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Photos (up to 5)", color = RajyazNavy)
            }

            // Video
            Text(text = "Video (1 video)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
            if (videoUri != null) {
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = RajyazWhite)
                ) {
                    Text(
                        text = "Video selected: ${videoUri.toString().takeLast(24)}",
                        fontSize = 12.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            OutlinedButton(
                onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = RajyazGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add 1 Video", color = RajyazNavy)
            }

            if (error != null) {
                Text(text = error!!, fontSize = 13.sp, color = Color(0xFFB3261E))
            }

            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    when {
                        title.isBlank() -> error = "Please enter a service title."
                        price == null || price <= 0 -> error = "Please enter a valid price."
                        categoryKey == null -> error = "Please select a category for your service."
                        isSubscription && subscriptionPeriod.isBlank() -> error = "Please enter the subscription period."
                        else -> {
                            val service = Service(
                                id = UUID.randomUUID().toString(),
                                title = title.trim(),
                                price = price,
                                description = description.trim().ifBlank { "No description provided." },
                                categoryKey = categoryKey!!,
                                imageUrls = imageUris.map { it.toString() },
                                videoUrl = videoUri?.toString(),
                                sellerId = user?.id ?: "me",
                                rating = 5.0f,
                                sales = 0,
                                isSubscription = isSubscription,
                                subscriptionPeriod = if (isSubscription) subscriptionPeriod.trim() else "",
                                isDemo = false
                            )
                            viewModel.addListing(service)
                            onListed()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RajyazGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Publish My Service", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
