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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.rajyaz.marketplace.AppViewModel
import com.rajyaz.marketplace.R
import com.rajyaz.marketplace.data.DemoData
import com.rajyaz.marketplace.data.RAAST_ID_NAME
import com.rajyaz.marketplace.data.RAAST_ID_NUMBER
import com.rajyaz.marketplace.data.Service
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite

@Composable
fun VideoPlayer(url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val exoPlayer = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(url))
            prepare()
        }
    }
    DisposableEffect(Unit) { onDispose { exoPlayer.release() } }
    AndroidView(
        factory = { ctx -> PlayerView(ctx).apply { player = exoPlayer } },
        modifier = modifier
    )
}

@Composable
fun ServiceDetailScreen(
    service: Service,
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onChat: () -> Unit,
    onBuyNow: () -> Unit,
    onAddedToCart: () -> Unit
) {
    val currentUser by viewModel.user.collectAsState()
    val user = currentUser
    val isOwnService = service.sellerId == user?.id
    val isAdmin = viewModel.isAdmin
    val seller = if (service.sellerId == user?.id) {
        // The == check against user?.id smart-casts user to non-null here.
        com.rajyaz.marketplace.data.Seller(
            service.sellerId, user.name.ifBlank { "You" }, "My Services", 5.0f, 0,
            walletMethod = user.walletMethod, walletNumber = user.walletNumber
        )
    } else {
        DemoData.sellerById(service.sellerId)
    }
    val reviews = DemoData.reviewsFor(service.id)
    val pagerState = rememberPagerState(pageCount = { service.imageUrls.size.coerceAtLeast(1) })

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
            Text(
                text = "Service Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = RajyazWhite
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Image gallery (up to 5 images)
            Box {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) { page ->
                    AsyncImage(
                        model = service.imageUrls.getOrNull(page),
                        contentDescription = service.title,
                        placeholder = painterResource(id = R.drawable.ic_rajyaz_bag),
                        error = painterResource(id = R.drawable.ic_rajyaz_bag),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (service.isDemo) {
                    Box(modifier = Modifier.padding(12.dp)) { DemoBadge() }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(service.imageUrls.size) { i ->
                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                            .size(if (i == pagerState.currentPage) 10.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (i == pagerState.currentPage) RajyazGold else Color(0xFFD1D5DB))
                    )
                }
            }

            // Video (1 video per service)
            if (!service.videoUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Service Video",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = RajyazNavy,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                VideoPlayer(
                    url = service.videoUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
            }

            // Title, price, rating
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = service.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                if (service.isSubscription) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Subscription service" + if (service.subscriptionPeriod.isNotBlank()) " • ${service.subscriptionPeriod}" else "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = RajyazGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = formatPrice(service.price), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
                    if (service.oldPrice != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatPrice(service.oldPrice),
                            fontSize = 14.sp,
                            color = Color(0xFF9CA3AF),
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                RatingStars(rating = service.rating, starSize = 16)
                Text(text = "${service.sales} booked  •  Category: ${DemoData.categories.firstOrNull { it.key == service.categoryKey }?.name ?: service.categoryKey}",
                    fontSize = 13.sp, color = Color(0xFF6B7280))
                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Description", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = service.description, fontSize = 14.sp, color = RajyazNavy, lineHeight = 20.sp)
            }

            // Reviews
            Text(
                text = "Customer Reviews",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = RajyazNavy,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            reviews.forEach { review ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = review.author, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(text = review.date, fontSize = 11.sp, color = Color(0xFF9CA3AF))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        RatingStars(rating = review.rating.toFloat(), starSize = 12)
                        Text(text = review.text, fontSize = 13.sp, color = RajyazNavy)
                    }
                }
            }

            // Seller details, including the seller's own receiving wallet
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Seller Details",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = RajyazNavy,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = RajyazWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(RajyazGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Storefront, contentDescription = null, tint = RajyazWhite, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = seller.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                            Text(text = seller.shopName, fontSize = 13.sp, color = Color(0xFF6B7280))
                            RatingStars(rating = seller.rating, starSize = 12)
                            Text(text = "${seller.sales} total bookings", fontSize = 12.sp, color = Color(0xFF6B7280))
                        }
                    }
                    if (seller.walletNumber.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = RajyazGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(text = "Seller's Wallet", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
                                Text(
                                    text = "${seller.walletMethod} • ${seller.walletNumber}",
                                    fontSize = 13.sp, color = Color(0xFF6B7280)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "This is the seller's own receiving wallet. You do not pay here — at checkout you pay RAJYAZ via Raast ID $RAAST_ID_NUMBER ($RAAST_ID_NAME), and RAJYAZ pays the seller after the admin approves your order.",
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            RajyazFooter()
        }

        // Bottom action bar — the admin and the service's own seller cannot buy it.
        if (!isAdmin && !isOwnService) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RajyazWhite)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onChat,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Filled.Chat, contentDescription = null, tint = RajyazGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat", color = RajyazNavy, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        viewModel.addToCart(service)
                        onAddedToCart()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = RajyazGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add to Cart", color = RajyazNavy, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onBuyNow,
                    colors = ButtonDefaults.buttonColors(containerColor = RajyazGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Buy Service", color = RajyazWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
