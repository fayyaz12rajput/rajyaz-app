package com.rajyaz.marketplace.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rajyaz_store")

class LocalStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val keySessionUser = stringPreferencesKey("session_user")
    private val keyAccessToken = stringPreferencesKey("access_token")
    private val keyRefreshToken = stringPreferencesKey("refresh_token")
    private val keyCart = stringPreferencesKey("cart")
    private val keyOrders = stringPreferencesKey("orders")
    private val keyListings = stringPreferencesKey("listings")
    private val keyThreads = stringPreferencesKey("threads")

    suspend fun saveSession(user: UserProfile, accessToken: String, refreshToken: String) {
        context.dataStore.edit {
            it[keySessionUser] = json.encodeToString(user)
            it[keyAccessToken] = accessToken
            it[keyRefreshToken] = refreshToken
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit {
            it.remove(keySessionUser)
            it.remove(keyAccessToken)
            it.remove(keyRefreshToken)
        }
    }

    suspend fun loadSession(): Pair<UserProfile, String>? {
        val prefs = context.dataStore.data.first()
        val userJson = prefs[keySessionUser] ?: return null
        val token = prefs[keyAccessToken] ?: ""
        return try {
            json.decodeFromString<UserProfile>(userJson) to token
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveCart(items: List<CartItem>) {
        context.dataStore.edit { it[keyCart] = json.encodeToString(items) }
    }

    suspend fun loadCart(): List<CartItem> {
        val raw = context.dataStore.data.map { it[keyCart] }.first() ?: return emptyList()
        return try { json.decodeFromString(raw) } catch (e: Exception) { emptyList() }
    }

    suspend fun saveOrders(orders: List<Order>) {
        context.dataStore.edit { it[keyOrders] = json.encodeToString(orders) }
    }

    suspend fun loadOrders(): List<Order> {
        val raw = context.dataStore.data.map { it[keyOrders] }.first() ?: return emptyList()
        return try { json.decodeFromString(raw) } catch (e: Exception) { emptyList() }
    }

    suspend fun saveListings(listings: List<Product>) {
        context.dataStore.edit { it[keyListings] = json.encodeToString(listings) }
    }

    suspend fun loadListings(): List<Product> {
        val raw = context.dataStore.data.map { it[keyListings] }.first() ?: return emptyList()
        return try { json.decodeFromString(raw) } catch (e: Exception) { emptyList() }
    }

    suspend fun saveThreads(threads: List<ChatThread>) {
        context.dataStore.edit { it[keyThreads] = json.encodeToString(threads) }
    }

    suspend fun loadThreads(): List<ChatThread> {
        val raw = context.dataStore.data.map { it[keyThreads] }.first() ?: return emptyList()
        return try { json.decodeFromString(raw) } catch (e: Exception) { emptyList() }
    }
}
