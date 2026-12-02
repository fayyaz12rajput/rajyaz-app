package com.rajyaz.marketplace

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rajyaz.marketplace.data.CartItem
import com.rajyaz.marketplace.data.ChatMessage
import com.rajyaz.marketplace.data.ChatThread
import com.rajyaz.marketplace.data.DemoData
import com.rajyaz.marketplace.data.LocalStore
import com.rajyaz.marketplace.data.Order
import com.rajyaz.marketplace.data.Service
import com.rajyaz.marketplace.data.UserProfile
import com.rajyaz.marketplace.data.isAdminEmail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class UserRole { ADMIN, SELLER, BUYER }

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalStore(application.applicationContext)

    private val _user = MutableStateFlow<UserProfile?>(null)
    val user: StateFlow<UserProfile?> = _user.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _listings = MutableStateFlow<List<Service>>(emptyList())
    val listings: StateFlow<List<Service>> = _listings.asStateFlow()

    private val _threads = MutableStateFlow<List<ChatThread>>(emptyList())
    val threads: StateFlow<List<ChatThread>> = _threads.asStateFlow()

    // Admin is decided ONLY by the Supabase Auth email of the signed-in user.
    // No role stored at sign up, no in-app toggle and no other email can
    // ever make a user an admin.
    val isAdmin: Boolean get() = isAdminEmail(_user.value?.email)

    val userRole: UserRole
        get() = when {
            isAdmin -> UserRole.ADMIN
            _user.value?.role?.equals("SELLER", ignoreCase = true) == true -> UserRole.SELLER
            else -> UserRole.BUYER
        }

    // A seller only manages their own services; a buyer only buys.
    val isSeller: Boolean get() = userRole == UserRole.SELLER

    init {
        viewModelScope.launch {
            val session = store.loadSession()
            if (session != null) _user.value = session.first
            _cart.value = store.loadCart()
            _orders.value = store.loadOrders()
            _listings.value = store.loadListings()
            _threads.value = store.loadThreads()
        }
    }

    fun setUser(user: UserProfile?, accessToken: String = "", refreshToken: String = "") {
        _user.value = user
        viewModelScope.launch {
            if (user == null) store.clearSession() else store.saveSession(user, accessToken, refreshToken)
        }
    }

    fun allServices(): List<Service> = DemoData.services + _listings.value

    fun serviceById(id: String): Service? = allServices().firstOrNull { it.id == id }

    fun myServices(): List<Service> {
        val me = _user.value ?: return emptyList()
        return _listings.value.filter { it.sellerId == me.id }
    }

    fun addToCart(service: Service) {
        _cart.update { current ->
            val existing = current.firstOrNull { it.serviceId == service.id }
            val updated = if (existing != null) {
                current.map { if (it.serviceId == service.id) it.copy(quantity = it.quantity + 1) else it }
            } else {
                current + CartItem(
                    serviceId = service.id,
                    title = service.title,
                    price = service.price,
                    imageUrl = service.imageUrls.firstOrNull() ?: "",
                    sellerId = service.sellerId,
                    quantity = 1
                )
            }
            viewModelScope.launch { store.saveCart(updated) }
            updated
        }
    }

    fun removeFromCart(serviceId: String) {
        _cart.update { current ->
            val updated = current.filterNot { it.serviceId == serviceId }
            viewModelScope.launch { store.saveCart(updated) }
            updated
        }
    }

    fun clearCart() {
        _cart.value = emptyList()
        viewModelScope.launch { store.saveCart(emptyList()) }
    }

    fun placeOrder(order: Order) {
        _orders.update { current ->
            val updated = listOf(order) + current
            viewModelScope.launch { store.saveOrders(updated) }
            updated
        }
    }

    // Payment/order approval lives ONLY in the Admin Panel. This function is
    // called from the Admin Panel screen only — never from buyer or seller
    // screens.
    fun updateOrderStatus(orderId: String, status: String) {
        _orders.update { current ->
            val updated = current.map { if (it.id == orderId) it.copy(status = status) else it }
            viewModelScope.launch { store.saveOrders(updated) }
            updated
        }
    }

    fun addListing(service: Service) {
        _listings.update { current ->
            val updated = listOf(service) + current
            viewModelScope.launch { store.saveListings(updated) }
            updated
        }
    }

    fun sendMessage(threadId: String, message: ChatMessage) {
        _threads.update { current ->
            val updated = current.map {
                if (it.id == threadId) it.copy(messages = it.messages + message) else it
            }
            viewModelScope.launch { store.saveThreads(updated) }
            updated
        }
    }

    fun getOrCreateThread(service: Service, me: UserProfile): ChatThread {
        val seller = DemoData.sellerById(service.sellerId)
        val existing = _threads.value.firstOrNull { it.serviceId == service.id }
        if (existing != null) return existing
        val thread = ChatThread(
            id = "thread-${service.id}-${me.id}",
            serviceId = service.id,
            serviceTitle = service.title,
            otherPartyId = seller.id,
            otherPartyName = seller.name,
            messages = listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    senderId = seller.id,
                    senderName = seller.name,
                    text = "Hello! Thanks for your interest in \"${service.title}\". Feel free to ask anything or make a price offer.",
                    timestamp = System.currentTimeMillis()
                )
            )
        )
        _threads.update { it + thread }
        viewModelScope.launch { store.saveThreads(_threads.value) }
        return thread
    }
}
