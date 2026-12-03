package com.aditya.secretduo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.functions.FirebaseFunctions
import com.aditya.secretduo.ui.theme.SecretDuoTheme

private val Night = Color(0xFF10111B)
private val Panel = Color(0xFF1B1D2B)
private val Lilac = Color(0xFFB9A7FF)
private val Pink = Color(0xFFFFAFCB)
private val Muted = Color(0xFFAAA8BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val firebase = FirebaseApp.initializeApp(this)
        val auth = firebase?.let { FirebaseAuth.getInstance(it) }
        val db = firebase?.let { FirebaseFirestore.getInstance(it) }
        val functions = firebase?.let { FirebaseFunctions.getInstance(it, "asia-south1") }
        setContent {
            SecretDuoTheme {
                Surface(Modifier.fillMaxSize(), color = Night) {
                    SecretDuoApp(auth, db, functions)
                }
            }
        }
    }
}

@Composable
private fun SecretDuoApp(auth: FirebaseAuth?, db: FirebaseFirestore?, functions: FirebaseFunctions?) {
    if (auth == null || db == null || functions == null) {
        BackendSetupScreen()
        return
    }
    var user by remember { mutableStateOf(auth.currentUser) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { user = it.currentUser }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    if (user == null) AuthScreen(auth) else PairedApp(user!!, auth, db, functions)
}

@Composable
private fun BackendSetupScreen() {
    Column(Modifier.fillMaxSize().background(Night).padding(26.dp), verticalArrangement = Arrangement.Center) {
        Icon(Icons.Outlined.Lock, null, tint = Lilac, modifier = Modifier.size(38.dp))
        Spacer(Modifier.height(18.dp))
        Text("Your private space", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text("Connect the Secret Duo Firebase project to enable real sign-in, messages and pairing. This build does not use a fake chat or an HTML page.", color = Muted, lineHeight = 22.sp)
        Spacer(Modifier.height(18.dp))
        Text("Required file: app/google-services.json", color = Pink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text("See docs/SERVICE_SETUP.md for the exact setup steps.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun AuthScreen(auth: FirebaseAuth) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createMode by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().background(Night).padding(24.dp), verticalArrangement = Arrangement.Center) {
        DuoBrand()
        Spacer(Modifier.height(30.dp))
        Text(if (createMode) "Create your account" else "Welcome back", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Only two approved accounts can enter this space.", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(email, { email = it }, label = { Text("Email address") }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(Modifier.height(14.dp))
        Button(onClick = {
            if (email.isBlank() || password.length < 8) message = "Enter a valid email and a password of at least 8 characters."
            else {
                busy = true
                val task = if (createMode) auth.createUserWithEmailAndPassword(email.trim(), password)
                else auth.signInWithEmailAndPassword(email.trim(), password)
                task.addOnCompleteListener {
                    busy = false
                    message = if (it.isSuccessful) null else it.exception?.localizedMessage ?: "Authentication failed."
                }
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Night)) {
            Text(if (busy) "Please wait…" else if (createMode) "Create account" else "Sign in")
        }
        TextButton(onClick = { createMode = !createMode; message = null }) {
            Text(if (createMode) "Already have an account? Sign in" else "New here? Create account", color = Lilac)
        }
        message?.let { Text(it, color = Pink, fontSize = 12.sp) }
    }
}

@Composable
private fun PairedApp(user: FirebaseUser, auth: FirebaseAuth, db: FirebaseFirestore, functions: FirebaseFunctions) {
    var isMember by remember(user.uid) { mutableStateOf<Boolean?>(null) }
    DisposableEffect(user.uid) {
        val registration = db.collection("duos").document("duo").collection("members").document(user.uid)
            .addSnapshotListener { snapshot, error -> isMember = if (error != null) false else snapshot?.exists() == true }
        onDispose { registration.remove() }
    }
    when (isMember) {
        null -> CenterMessage("Checking your private space…")
        false -> PairingScreen(user, auth, functions)
        true -> ChatScreen(user, auth, db)
    }
}

@Composable
private fun PairingScreen(user: FirebaseUser, auth: FirebaseAuth, functions: FirebaseFunctions) {
    var code by remember { mutableStateOf("") }
    var invite by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var isOwner by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Your account is not paired yet. Enter the one-time invite code.") }
    LaunchedEffect(user.uid) { user.getIdToken(false).addOnSuccessListener { isOwner = it.claims["duoOwner"] == true } }
    Column(Modifier.fillMaxSize().background(Night).padding(24.dp), verticalArrangement = Arrangement.Center) {
        DuoBrand()
        Spacer(Modifier.height(24.dp))
        Text("Pair your two-person space", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(message, color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(18.dp))
        if (isOwner) {
            Button(onClick = {
                busy = true
                functions.getHttpsCallable("createInvite").call().addOnCompleteListener { task ->
                    busy = false
                    if (task.isSuccessful) {
                        val data = task.result?.data as? Map<*, *>
                        invite = data?.get("code") as? String
                        message = if (invite != null) "Share this one-time code privately. It expires in 24 hours." else "Invite created but no code was returned."
                    } else message = task.exception?.localizedMessage ?: "Could not create invite."
                }
            }, enabled = !busy, colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Night)) {
                Text(if (busy) "Creating…" else "Create one-time invite")
            }
            invite?.let { Text("Invite code: $it", color = Pink, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        } else {
            OutlinedTextField(code, { code = it }, label = { Text("Invite code") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                if (code.isBlank()) message = "Enter the invite code."
                else {
                    busy = true
                    functions.getHttpsCallable("redeemInvite").call(mapOf("code" to code.trim())).addOnCompleteListener {
                        busy = false
                        message = if (it.isSuccessful) "Invite accepted. Opening your private chat…" else it.exception?.localizedMessage ?: "Invite could not be used."
                    }
                }
            }, enabled = !busy, colors = ButtonDefaults.buttonColors(containerColor = Lilac, contentColor = Night)) {
                Text(if (busy) "Joining…" else "Join private space")
            }
        }
        Spacer(Modifier.height(20.dp))
        TextButton(onClick = { auth.signOut() }) { Text("Sign out", color = Muted) }
    }
}

private data class ChatMessage(val id: String, val senderId: String, val text: String)

@Composable
private fun ChatScreen(user: FirebaseUser, auth: FirebaseAuth, db: FirebaseFirestore) {
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var draft by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    DisposableEffect(user.uid) {
        val listener: ListenerRegistration = db.collection("duos").document("duo").collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING).limit(200)
            .addSnapshotListener { snapshot, e ->
                if (e != null) error = e.localizedMessage
                else messages = snapshot?.documents?.mapNotNull { doc ->
                    val body = doc.getString("text") ?: return@mapNotNull null
                    ChatMessage(doc.id, doc.getString("senderId") ?: "", body)
                } ?: emptyList()
            }
        onDispose { listener.remove() }
    }
    Column(Modifier.fillMaxSize().background(Night)) {
        Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("SECRET DUO", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Your private conversation", color = Muted, fontSize = 11.sp)
            }
            TextButton(onClick = { auth.signOut() }) { Text("Sign out", color = Lilac) }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages, key = { it.id }) { item ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (item.senderId == user.uid) Arrangement.End else Arrangement.Start) {
                    Surface(color = if (item.senderId == user.uid) Color(0xFF373052) else Panel, shape = RoundedCornerShape(18.dp)) {
                        Text(item.text, Modifier.widthIn(max = 290.dp).padding(horizontal = 14.dp, vertical = 10.dp), color = Color.White)
                    }
                }
            }
        }
        error?.let { Text(it, color = Pink, modifier = Modifier.padding(horizontal = 16.dp), fontSize = 11.sp) }
        Row(Modifier.fillMaxWidth().background(Panel).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(draft, { draft = it.take(4000) }, modifier = Modifier.weight(1f), placeholder = { Text("Write a message…") }, maxLines = 4)
            IconButton(enabled = draft.isNotBlank() && !sending, onClick = {
                val text = draft.trim()
                if (text.isNotEmpty()) {
                    sending = true
                    db.collection("duos").document("duo").collection("messages")
                        .add(mapOf("senderId" to user.uid, "text" to text, "type" to "text", "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()))
                        .addOnCompleteListener { task ->
                            sending = false
                            if (task.isSuccessful) draft = "" else error = task.exception?.localizedMessage ?: "Message not sent."
                        }
                }
            }) { Icon(Icons.Outlined.Send, contentDescription = "Send", tint = Lilac) }
        }
    }
}

@Composable
private fun DuoBrand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("◉", color = Lilac, fontSize = 32.sp)
        Column {
            Text("SECRET DUO", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Text("ONLY TWO. ALWAYS.", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp)
        }
    }
}

@Composable
private fun CenterMessage(value: String) {
    Box(Modifier.fillMaxSize().background(Night), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Lilac)
        Text(value, color = Muted, modifier = Modifier.padding(top = 74.dp), fontSize = 13.sp)
    }
}
