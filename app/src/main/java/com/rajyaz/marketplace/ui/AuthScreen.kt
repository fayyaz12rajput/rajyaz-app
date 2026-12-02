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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rajyaz.marketplace.AppViewModel
import com.rajyaz.marketplace.R
import com.rajyaz.marketplace.data.AuthResult
import com.rajyaz.marketplace.data.SupabaseAuth
import com.rajyaz.marketplace.ui.theme.RajyazGold
import com.rajyaz.marketplace.ui.theme.RajyazIvory
import com.rajyaz.marketplace.ui.theme.RajyazNavy
import com.rajyaz.marketplace.ui.theme.RajyazWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AuthField { NAME, EMAIL, PHONE, WHATSAPP, PASSWORD, CONFIRM, WALLET, NONE }

fun boatMessage(field: AuthField, isSignUp: Boolean): String = when (field) {
    AuthField.NAME -> "Hi! I am Boaty, your guide. Please type your full name here."
    AuthField.EMAIL -> "Enter your Gmail address here — this is how you will log in."
    AuthField.PHONE -> "Enter your phone number here."
    AuthField.WHATSAPP -> "Enter your WhatsApp number here so sellers can reach you."
    AuthField.PASSWORD -> if (isSignUp) "Choose a strong password and type it here." else "Type your password here."
    AuthField.CONFIRM -> "Type the same password again here to confirm it."
    AuthField.WALLET -> "Sellers only: enter your EasyPaisa or JazzCash account number here. RAJYAZ will send your earnings to this wallet after the admin approves an order."
    AuthField.NONE -> if (isSignUp) "Welcome to RAJYAZ! Fill in the form to create your account."
    else "Welcome back to RAJYAZ! Log in with your Gmail and password."
}

@Composable
fun AuthScreen(viewModel: AppViewModel, onAuthSuccess: () -> Unit) {
    var isSignUp by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    // Role chosen at sign up: BUYER books services, SELLER offers services.
    // Admin is never a choice here — it is decided only by the admin email.
    var role by remember { mutableStateOf("BUYER") }
    var walletMethod by remember { mutableStateOf("EasyPaisa") }
    var walletNumber by remember { mutableStateOf("") }
    var focusedField by remember { mutableStateOf(AuthField.NONE) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        error = null
        if (email.isBlank() || password.isBlank()) {
            error = "Please enter your Gmail and password."
            return
        }
        if (isSignUp) {
            if (name.isBlank()) { error = "Please enter your full name."; return }
            if (password.length < 6) { error = "Password must be at least 6 characters long."; return }
            if (password != confirm) { error = "Passwords do not match. Please type the same password twice."; return }
            if (role == "SELLER") {
                if (walletNumber.isBlank()) { error = "Please enter your EasyPaisa / JazzCash wallet number."; return }
                if (walletNumber.filter { it.isDigit() }.length < 10) { error = "Please enter a valid wallet number."; return }
            }
        }
        loading = true
        scope.launch(Dispatchers.IO) {
            val result = if (isSignUp) {
                SupabaseAuth.signUp(
                    name.trim(), email.trim(), phone.trim(), whatsapp.trim(), password,
                    role = role,
                    walletMethod = if (role == "SELLER") walletMethod else "",
                    walletNumber = if (role == "SELLER") walletNumber.trim() else ""
                )
            } else {
                SupabaseAuth.signIn(email.trim(), password)
            }
            withContext(Dispatchers.Main) {
                loading = false
                when (result) {
                    is AuthResult.Success -> {
                        viewModel.setUser(result.user, result.accessToken, result.refreshToken)
                        onAuthSuccess()
                    }
                    is AuthResult.Error -> error = result.message
                }
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RajyazGold,
        focusedLabelColor = RajyazNavy,
        unfocusedBorderColor = Color(0xFFD1D5DB),
        cursorColor = RajyazNavy
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(RajyazNavy, Color(0xFF1E3A5F), RajyazGold)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            // Logo
            androidx.compose.foundation.Image(
                painter = painterResource(id = R.drawable.ic_rajyaz_bag),
                contentDescription = "RAJYAZ logo",
                modifier = Modifier.size(84.dp)
            )
            Text(
                text = "RAJYAZ",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = RajyazWhite,
                letterSpacing = 4.sp
            )
            Text(
                text = "Your Trusted Services Marketplace",
                fontSize = 14.sp,
                color = RajyazIvory
            )
            Spacer(modifier = Modifier.height(12.dp))
            // The guiding boat
            BoatMascot(message = boatMessage(focusedField, isSignUp))
            Spacer(modifier = Modifier.height(8.dp))

            // 3D-style card
            androidx.compose.material3.Card(
                shape = RoundedCornerShape(24.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = RajyazWhite),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isSignUp) "Create Account" else "Welcome Back",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = RajyazNavy
                    )
                    Text(
                        text = if (isSignUp) "Sign up to book or offer services on RAJYAZ"
                        else "Log in to continue",
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )

                    if (isSignUp) {
                        Text(
                            text = "I want to:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RajyazNavy
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { role = "BUYER" },
                                shape = RoundedCornerShape(10.dp),
                                colors = if (role == "BUYER") ButtonDefaults.outlinedButtonColors(
                                    containerColor = RajyazGold, contentColor = RajyazWhite
                                ) else ButtonDefaults.outlinedButtonColors(contentColor = RajyazNavy),
                                modifier = Modifier.weight(1f)
                            ) { Text("Buy Services", fontWeight = FontWeight.Bold) }
                            OutlinedButton(
                                onClick = { role = "SELLER" },
                                shape = RoundedCornerShape(10.dp),
                                colors = if (role == "SELLER") ButtonDefaults.outlinedButtonColors(
                                    containerColor = RajyazGold, contentColor = RajyazWhite
                                ) else ButtonDefaults.outlinedButtonColors(contentColor = RajyazNavy),
                                modifier = Modifier.weight(1f)
                            ) { Text("Sell Services", fontWeight = FontWeight.Bold) }
                        }
                        if (role == "SELLER") {
                            Text(
                                text = "Sellers offer services and get paid by RAJYAZ after the admin approves an order.",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }

                    if (isSignUp) {
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (it.isFocused) focusedField = AuthField.NAME }
                        )
                    }
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("Gmail Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focusedField = AuthField.EMAIL }
                    )
                    if (isSignUp) {
                        OutlinedTextField(
                            value = phone, onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (it.isFocused) focusedField = AuthField.PHONE }
                        )
                        OutlinedTextField(
                            value = whatsapp, onValueChange = { whatsapp = it },
                            label = { Text("WhatsApp Number") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (it.isFocused) focusedField = AuthField.WHATSAPP }
                        )
                        if (role == "SELLER") {
                            Text(
                                text = "Your Payment Wallet (required for sellers)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = RajyazNavy
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("EasyPaisa", "JazzCash").forEach { method ->
                                    OutlinedButton(
                                        onClick = { walletMethod = method },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = if (walletMethod == method) ButtonDefaults.outlinedButtonColors(
                                            containerColor = RajyazGold, contentColor = RajyazWhite
                                        ) else ButtonDefaults.outlinedButtonColors(contentColor = RajyazNavy),
                                        modifier = Modifier.weight(1f)
                                    ) { Text(method, fontWeight = FontWeight.Bold) }
                                }
                            }
                            OutlinedTextField(
                                value = walletNumber, onValueChange = { walletNumber = it },
                                label = { Text("Wallet Account Number") },
                                placeholder = { Text("03XX XXXXXXX") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { if (it.isFocused) focusedField = AuthField.WALLET }
                            )
                            Text(
                                text = "RAJYAZ will send your earnings to this $walletMethod wallet after the admin approves an order.",
                                fontSize = 12.sp,
                                color = Color(0xFF6B7280)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { if (it.isFocused) focusedField = AuthField.PASSWORD }
                    )
                    if (isSignUp) {
                        OutlinedTextField(
                            value = confirm, onValueChange = { confirm = it },
                            label = { Text("Confirm Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { if (it.isFocused) focusedField = AuthField.CONFIRM }
                        )
                    }

                    if (error != null) {
                        Text(
                            text = error!!,
                            fontSize = 13.sp,
                            color = Color(0xFFB3261E),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Button(
                        onClick = { submit() },
                        enabled = !loading,
                        colors = ButtonDefaults.buttonColors(containerColor = RajyazGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (loading) {
                            CircularProgressIndicator(color = RajyazWhite, modifier = Modifier.size(22.dp))
                        } else {
                            Text(
                                text = if (isSignUp) "Sign Up" else "Log In",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RajyazWhite
                            )
                        }
                    }
                    TextButton(
                        onClick = { isSignUp = !isSignUp; error = null },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = if (isSignUp) "Already have an account? Log In"
                            else "New to RAJYAZ? Sign Up",
                            color = RajyazNavy,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "By continuing, you agree to the RAJYAZ Terms of Use and Privacy Policy.",
                fontSize = 11.sp,
                color = RajyazIvory,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
