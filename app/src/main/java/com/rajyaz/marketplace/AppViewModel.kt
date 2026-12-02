package com.rajyaz.marketplace

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rajyaz.marketplace.data.ADMIN_EMAIL
import com.rajyaz.marketplace.data.CartItem
import com.rajyaz.marketplace.data.ChatMessage
import com.rajyaz.marketplace.data.ChatThread
import com.rajyaz.marketplace.data.DemoData
import com.rajyaz.marketplace.data.LocalStore
import com.rajyaz.marketplace.data.Order
import com.rajyaz.marketplace.data.Product
import com.rajyaz.marketplace.data.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalStore(application.applicationContext)

    private val _user = MutableStateFlow<UserProfile?>(null)
    val user: StateFlow<UserProfile?> = _user.asStateFlow()

    private val _cart = MutableStateFlow<List<CartItem>>(emptyList())
    val cart: StateFlow<List<CartItem>> = _cart.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _listings = MutableStateFlow<List<Product>>(emptyList())
    val listings: StateFlow<List<Product>> = _listings.asStateFlow()

    private val _threads = MutableStateFlow<List<ChatThread>>(emptyList())
    val threads: StateFlow<List<ChatThread>> = _threads.asStateFlow()

    val isAdmin: Boolean get() = _user.value?.email?.equals(ADMIN_EMAIL, ignoreCase = true) == true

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

    fun allProducts(): List<Product> = DemoData.products + _listings.value

    fun productById(id: String): Product? = allProducts().firstOrNull { it.id == id }

    fun addToCart(product: Product) {
        _cart.update { current ->
            val existing = current.firstOrNull { it.productId == product.id }
            val updated = if (existing != null) {
                current.map { if (it.productId == product.id) it.copy(quantity = it.quantity + 1) else it }
            } else {
                current + CartItem(
                    productId = product.id,
                    title = product.title,
                    price = product.price,
                    imageUrl = product.imageUrls.firstOrNull() ?: "",
                    sellerId = product.sellerId,
                    quantity = 1
                )
            }
            viewModelScope.launch { store.saveCart(updated) }
            updated
        }
    }

    fun removeFromCart(productId: String) {
        _cart.update { current ->
            val updated = current.filterNot { it.productId == productId }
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

    fun updateOrderStatus(orderId: String, status: String) {
        _orders.update { current ->
            val updated = current.map { if (it.id == orderId) it.copy(status = status) else it }
            viewModelScope.launch { store.saveOrders(updated) }
            updated
        }
    }

    fun addListing(product: Product) {
        _listings.update { current ->
            val updated = listOf(product) + current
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

    fun getOrCreateThread(product: Product, me: UserProfile): ChatThread {
        val seller = DemoData.sellerById(product.sellerId)
        val existing = _threads.value.firstOrNull { it.productId == product.id }
        if (existing != null) return existing
        val thread = ChatThread(
            id = "thread-${product.id}-${me.id}",
            productId = product.id,
            productTitle = product.title,
            otherPartyId = seller.id,
            otherPartyName = seller.name,
            messages = listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    senderId = seller.id,
                    senderName = seller.name,
                    text = "Hello! Thanks for your interest in \"${product.title}\". Feel free to ask anything or make a price offer.",
                    timestamp = System.currentTimeMillis()
                )
            )
        )
        _threads.update { it + thread }
        viewModelScope.launch { store.saveThreads(_threads.value) }
        return thread
    }
}
