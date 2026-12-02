package com.rajyaz.marketplace.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rajyaz.marketplace.R
import com.rajyaz.marketplace.data.Service
import com.rajyaz.marketplace.ui.theme.RajyazCharcoal
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite
import java.text.NumberFormat
import java.util.Locale

fun formatPrice(price: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.maximumFractionDigits = 0
    return "Rs ${nf.format(price)}"
}

@Composable
fun RatingStars(rating: Float, modifier: Modifier = Modifier, starSize: Int = 14) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating.toInt()) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = null,
                tint = RajyazGold,
                modifier = Modifier.size(starSize.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = String.format(Locale.US, "%.1f", rating), fontSize = 12.sp, color = RajyazCharcoal)
    }
}

@Composable
fun DemoBadge() {
    Box(
        modifier = Modifier
            .background(RajyazGold, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(text = "Demo", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
    }
}

@Composable
fun ServiceCard(service: Service, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = RajyazWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = service.imageUrls.firstOrNull(),
                    contentDescription = service.title,
                    placeholder = painterResource(id = R.drawable.ic_rajyaz_bag),
                    error = painterResource(id = R.drawable.ic_rajyaz_bag),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                )
                if (service.isDemo) {
                    Box(modifier = Modifier.padding(6.dp)) { DemoBadge() }
                }
                if (service.isSubscription) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .background(RajyazNavy, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "Subscription", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
                    }
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = service.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = RajyazNavy,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatPrice(service.price),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RajyazGold
                    )
                    if (service.oldPrice != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatPrice(service.oldPrice),
                            fontSize = 11.sp,
                            color = Color(0xFF9CA3AF),
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                if (service.isSubscription && service.subscriptionPeriod.isNotBlank()) {
                    Text(
                        text = "per ${service.subscriptionPeriod.lowercase()}",
                        fontSize = 11.sp,
                        color = Color(0xFF6B7280)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                RatingStars(rating = service.rating, starSize = 12)
                Text(
                    text = "${service.sales} booked",
                    fontSize = 11.sp,
                    color = Color(0xFF6B7280)
                )
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, actionText: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = RajyazNavy)
        if (actionText != null) {
            Text(
                text = actionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = RajyazGold,
                modifier = Modifier.clickable { onAction?.invoke() }
            )
        }
    }
}

@Composable
fun RajyazFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RajyazNavy)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_rajyaz_bag),
            contentDescription = "RAJYAZ logo",
            tint = Color.Unspecified,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "RAJYAZ", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = RajyazGold)
        Text(
            text = "Your Trusted Services Marketplace",
            fontSize = 13.sp,
            color = Color(0xFFD1D5DB)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Muhammad Fayyaz", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = RajyazWhite)
        Text(text = "Founder & CEO", fontSize = 13.sp, color = RajyazGold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "mfayyazrajput1@gmail.com", fontSize = 13.sp, color = Color(0xFFD1D5DB))
        Text(text = "Phone: 0319 8698102", fontSize = 13.sp, color = Color(0xFFD1D5DB))
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "© 2026 RAJYAZ. All rights reserved.",
            fontSize = 11.sp,
            color = Color(0xFF9CA3AF)
        )
    }
}
