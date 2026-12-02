package com.rajyaz.marketplace.data

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val whatsapp: String = ""
)

@Serializable
data class Category(
    val key: String,
    val name: String,
    val icon: String // emoji-free short label used with a Material icon name
)

@Serializable
data class Seller(
    val id: String,
    val name: String,
    val shopName: String,
    val rating: Float,
    val sales: Int,
    val avatarUrl: String = "",
    val isTopSeller: Boolean = false
)

@Serializable
data class Review(
    val id: String,
    val author: String,
    val rating: Int,
    val text: String,
    val date: String
)

@Serializable
data class Product(
    val id: String,
    val title: String,
    val price: Double,
    val oldPrice: Double? = null,
    val description: String,
    val categoryKey: String,
    val imageUrls: List<String> = emptyList(),
    val videoUrl: String? = null,
    val sellerId: String,
    val rating: Float = 0f,
    val sales: Int = 0,
    val isTrending: Boolean = false,
    val isBestSeller: Boolean = false,
    val isService: Boolean = false,
    val isDemo: Boolean = true
)

@Serializable
data class ServiceItem(
    val id: String,
    val title: String,
    val price: Double,
    val description: String,
    val categoryKey: String,
    val imageUrl: String,
    val sellerId: String,
    val rating: Float = 0f
)

enum class OrderStatus { PENDING, ACCEPTED, REJECTED, DELIVERED }

@Serializable
data class Order(
    val id: String,
    val productId: String,
    val productTitle: String,
    val productImage: String,
    val price: Double,
    val quantity: Int = 1,
    val buyerId: String,
    val buyerName: String,
    val buyerEmail: String,
    val buyerPhone: String,
    val buyerWhatsapp: String,
    val sellerId: String,
    val sellerName: String,
    val paymentMethod: String,
    val proofImageUri: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, REJECTED
    val createdAt: Long = 0L
)

@Serializable
data class CartItem(
    val productId: String,
    val title: String,
    val price: Double,
    val imageUrl: String,
    val sellerId: String,
    val quantity: Int = 1
)

@Serializable
data class ChatMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val isOffer: Boolean = false,
    val offerPrice: Double? = null,
    val timestamp: Long = 0L
)

@Serializable
data class ChatThread(
    val id: String,
    val productId: String,
    val productTitle: String,
    val otherPartyId: String,
    val otherPartyName: String,
    val messages: List<ChatMessage> = emptyList()
)

const val ADMIN_EMAIL = "mfayyazrajput1@gmail.com"
const val SUPABASE_URL = "https://ptqabjgwahcomvvbftdk.supabase.co"
// The Supabase anon key is a public client key by design (safe to ship in the app).
const val SUPABASE_ANON_KEY =
    "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InB0cWFiamd3YWhjb212dmJmdGRrIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTU4NDkxNDksImV4cCI6MjExMTQyNTE0OX0.sJsnEDpWVgvKhXK839YztlqF6wLmU5TbaFktoZ2UiFQ"
