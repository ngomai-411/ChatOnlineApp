package com.example.chatonlineapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.ExperimentalFoundationApi

// =======================
// DATA MODEL
// =======================


// =======================
// MAIN ACTIVITY
// =======================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChatApp() }
    }
}

// =======================
// NAVIGATION
// =======================

@Composable
fun ChatApp() {

    val navController = rememberNavController()
    val auth = FirebaseAuth.getInstance()

    val start =
        if (auth.currentUser != null) "chat"
        else "login"

    NavHost(navController, startDestination = start) {
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("chat") { ChatScreen(navController) }
    }
}

// =======================
// LOGIN
// =======================

@Composable
fun LoginScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("Login", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                auth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        navController.navigate("chat") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                    .addOnFailureListener {
                        error = it.message ?: "Login failed"
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Login") }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = { navController.navigate("register") }
        ) { Text("Chưa có tài khoản? Đăng ký") }

        if (error.isNotEmpty()) {
            Text(error, color = Color.Red)
        }
    }
}

// =======================
// REGISTER
// =======================

@Composable
fun RegisterScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text("Register", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        navController.navigate("chat") {
                            popUpTo("register") { inclusive = true }
                        }
                    }
                    .addOnFailureListener {
                        error = it.message ?: "Register failed"
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Register") }

        Spacer(Modifier.height(8.dp))

        TextButton(
            onClick = { navController.navigate("login") }
        ) { Text("Đã có tài khoản? Đăng nhập") }

        if (error.isNotEmpty()) {
            Text(error, color = Color.Red)
        }
    }
}

// =======================
// CHAT SCREEN
// =======================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(navController: NavController) {

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser?.email ?: "me"

    var messageText by remember { mutableStateOf("") }
    var editingMessage by remember { mutableStateOf<Message?>(null) }

    var messages by remember {
        mutableStateOf(listOf<Message>())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF667eea), Color(0xFF764ba2))
                )
            )
    ) {

        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = currentUser.substringBefore("@"),
                color = Color.White
            )

            TextButton(onClick = {
                auth.signOut()
                navController.navigate("login") {
                    popUpTo("chat") { inclusive = true }
                }
            }) {
                Text("Logout", color = Color.White)
            }
        }

        // MESSAGE LIST
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            reverseLayout = true
        ) {

            items(messages.reversed()) { msg ->

                val isMe = msg.sender == currentUser

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement =
                        if (isMe) Arrangement.End else Arrangement.Start
                ) {

                    Box(
                        modifier = Modifier
                            .background(
                                if (isMe)
                                    Color(0xFF2196F3)
                                else
                                    Color.White,
                                RoundedCornerShape(16.dp)
                            )
                            .combinedClickable(
                                onClick = {},
                                onLongClick = {
                                    editingMessage = msg
                                    messageText = msg.text
                                }
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            msg.text,
                            color =
                                if (isMe) Color.White else Color.Black
                        )
                    }

                    if (isMe) {
                        Spacer(Modifier.width(4.dp))
                        TextButton(onClick = {
                            messages =
                                messages.filter { it.id != msg.id }
                        }) {
                            Text("Xóa", color = Color.White)
                        }
                    }
                }
            }
        }

        // INPUT
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(8.dp))

            Button(onClick = {

                if (messageText.isNotEmpty()) {

                    if (editingMessage != null) {
                        messages = messages.map {
                            if (it.id == editingMessage!!.id)
                                it.copy(text = messageText)
                            else it
                        }
                        editingMessage = null
                    } else {
                        messages = messages + Message(
                            id = System.currentTimeMillis().toString(),
                            text = messageText,
                            sender = currentUser
                        )
                    }

                    messageText = ""
                }

            }) {
                Text(
                    if (editingMessage != null)
                        "Cập nhật"
                    else
                        "Gửi"
                )
            }
        }
    }
}