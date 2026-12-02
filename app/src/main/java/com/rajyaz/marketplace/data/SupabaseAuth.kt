package com.rajyaz.marketplace.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

sealed class AuthResult {
    data class Success(val user: UserProfile, val accessToken: String, val refreshToken: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

object SupabaseAuth {
    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json".toMediaType()

    private fun baseRequest(path: String): Request.Builder =
        Request.Builder()
            .url("$SUPABASE_URL$path")
            .addHeader("apikey", SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer $SUPABASE_ANON_KEY")
            .addHeader("Content-Type", "application/json")

    private fun parseUser(body: String): UserProfile? {
        return try {
            val root = json.parseToJsonElement(body).jsonObject
            val userObj = root["user"]?.jsonObject ?: root
            val id = userObj["id"]?.jsonPrimitive?.content ?: ""
            val email = userObj["email"]?.jsonPrimitive?.content ?: ""
            val meta = userObj["user_metadata"]?.jsonObject
            UserProfile(
                id = id,
                email = email,
                name = meta?.get("full_name")?.jsonPrimitive?.content ?: "",
                phone = meta?.get("phone")?.jsonPrimitive?.content ?: "",
                whatsapp = meta?.get("whatsapp")?.jsonPrimitive?.content ?: "",
                role = meta?.get("role")?.jsonPrimitive?.content?.uppercase() ?: "BUYER",
                walletMethod = meta?.get("wallet_method")?.jsonPrimitive?.content ?: "",
                walletNumber = meta?.get("wallet_number")?.jsonPrimitive?.content ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun parseTokens(body: String): Pair<String, String> {
        return try {
            val root = json.parseToJsonElement(body).jsonObject
            val access = root["access_token"]?.jsonPrimitive?.content ?: ""
            val refresh = root["refresh_token"]?.jsonPrimitive?.content ?: ""
            access to refresh
        } catch (e: Exception) {
            "" to ""
        }
    }

    private fun errorMessage(body: String, fallback: String): String {
        return try {
            val root = json.parseToJsonElement(body).jsonObject
            root["msg"]?.jsonPrimitive?.content
                ?: root["message"]?.jsonPrimitive?.content
                ?: root["error_description"]?.jsonPrimitive?.content
                ?: fallback
        } catch (e: Exception) {
            fallback
        }
    }

    fun signUp(
        name: String,
        email: String,
        phone: String,
        whatsapp: String,
        password: String,
        role: String = "BUYER",
        walletMethod: String = "",
        walletNumber: String = ""
    ): AuthResult {
        val payload = """
            {"email":"${email.trim()}","password":"$password",
             "data":{"full_name":"${name.replace("\"", "")}","phone":"$phone","whatsapp":"$whatsapp",
             "role":"$role","wallet_method":"$walletMethod","wallet_number":"$walletNumber"}}
        """.trimIndent()
        val request = baseRequest("/auth/v1/signup")
            .post(payload.toRequestBody(jsonMedia))
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (!response.isSuccessful) return AuthResult.Error(errorMessage(body, "Sign up failed. Please try again."))
                val (access, refresh) = parseTokens(body)
                val user = parseUser(body) ?: return AuthResult.Error("Could not read your account. Please try logging in.")
                if (access.isEmpty()) {
                    // Email confirmation may still be required in some projects.
                    return AuthResult.Error("Account created. Please check your email to confirm, then log in.")
                }
                AuthResult.Success(user, access, refresh)
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message ?: "could not reach the server"}. Please check your connection.")
        }
    }

    fun signIn(email: String, password: String): AuthResult {
        val payload = """{"email":"${email.trim()}","password":"$password"}"""
        val request = baseRequest("/auth/v1/token?grant_type=password")
            .post(payload.toRequestBody(jsonMedia))
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    val msg = errorMessage(body, "Login failed. Please check your email and password.")
                    val friendly = if (msg.contains("Invalid login credentials", true)) {
                        "Invalid email or password. Please try again."
                    } else msg
                    return AuthResult.Error(friendly)
                }
                val (access, refresh) = parseTokens(body)
                val user = parseUser(body) ?: return AuthResult.Error("Could not read your account. Please try again.")
                AuthResult.Success(user, access, refresh)
            }
        } catch (e: Exception) {
            AuthResult.Error("Network error: ${e.message ?: "could not reach the server"}. Please check your connection.")
        }
    }

    fun getUser(accessToken: String): UserProfile? {
        val request = Request.Builder()
            .url("$SUPABASE_URL/auth/v1/user")
            .addHeader("apikey", SUPABASE_ANON_KEY)
            .addHeader("Authorization", "Bearer $accessToken")
            .get()
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                parseUser(response.body?.string() ?: "")
            }
        } catch (e: Exception) {
            null
        }
    }
}
