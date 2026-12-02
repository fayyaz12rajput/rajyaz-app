package com.rajyaz.marketplace.data

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val whatsapp: String = "",
    // Role chosen at sign up: "BUYER" or "SELLER". Admin is never a sign-up
    // role — it is derived only from the signed-in email (see ADMIN_EMAIL).
    val role: String = "BUYER",
    // Seller's own receiving wallet, attached at sign up (EasyPaisa / JazzCash).
    val walletMethod: String = "",
    val walletNumber: String = ""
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
    val isTopSeller: Boolean = false,
    // Seller's own receiving wallet (EasyPaisa / JazzCash), shown on the
    // seller's profile and service pages. Buyers never pay to this wallet
    // at checkout — they pay to the platform Raast ID below.
    val walletMethod: String = "",
    val walletNumber: String = ""
)

@Serializable
data class Review(
    val id: String,
    val author: String,
    val rating: Int,
    val text: String,
    val date: String
)

// A service listed on RAJYAZ. RAJYAZ is a services-only marketplace:
// there are no product listings. A service can be a one-time service or a
// subscription service (isSubscription = true, e.g. a monthly package).
@Serializable
data class Service(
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
    val isSubscription: Boolean = false,
    val subscriptionPeriod: String = "",
    val isDemo: Boolean = true
)

enum class OrderStatus { PENDING, ACCEPTED, REJECTED, DELIVERED }

@Serializable
data class Order(
    val id: String,
    val serviceId: String,
    val serviceTitle: String,
    val serviceImage: String,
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
    val serviceId: String,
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
    val serviceId: String,
    val serviceTitle: String,
    val otherPartyId: String,
    val otherPartyName: String,
    val messages: List<ChatMessage> = emptyList()
)

// ---------------------------------------------------------------------------
// Platform rules — single source of truth for admin access and payments.
// ---------------------------------------------------------------------------

// The one and only admin of RAJYAZ: Muhammad Fayyaz. Admin access is granted
// only when the Supabase Auth email of the signed-in user matches this email
// exactly. No other account, role or email can ever be an admin.
const val ADMIN_EMAIL = "mfayyazrajput1@gmail.com"

fun isAdminEmail(email: String?): Boolean =
    email?.trim()?.equals(ADMIN_EMAIL, ignoreCase = true) == true

// Every buyer payment goes to the platform's Raast ID first and is held by
// RAJYAZ until the admin approves the order in the Admin Panel. Money must
// never go directly to the seller at checkout.
const val RAAST_ID_NUMBER = "03198698102"
const val RAAST_ID_NAME = "Muhammad Fayyaz"

const val SUPABASE_URL = "https://ptqabjgwahcomvvbftdk.supabase.co"
// The Supabase anon key is a public client key by design (safe to ship in the app).
const val SUPABASE_ANON_KEY =
    "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InB0cWFiamd3YWhjb212dmJmdGRrIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTU4NDkxNDksImV4cCI6MjExMTQyNTE0OX0.sJsnEDpWVgvKhXK839YztlqF6wLmU5TbaFktoZ2UiFQ"
