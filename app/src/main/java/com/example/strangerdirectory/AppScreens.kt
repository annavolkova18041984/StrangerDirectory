package com.example.strangerdirectory

import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun BooksScreen() {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Text("Раздел Книг\n(Официальные хроники Хоукинса)", color = Color.Gray, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun NewsScreen() {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Text("Лента новостей Изнанки\n(Секретные сводки)", color = Color.Gray, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance() // <-- Подключаем Базу Данных
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    // Поля для авторизации
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isRegistering by remember { mutableStateOf(false) }

    // Данные профиля из локального хранилища и Auth (мгновенная загрузка)
    val defaultName = LocalDataManager.getProfileName(
        context,
        currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: currentUser?.email?.substringBefore("@")
            ?: "Новобранец"
    )
    var agentName by remember { mutableStateOf(defaultName) }
    var avatarUrl by remember { mutableStateOf(LocalDataManager.getProfileAvatar(context)) }
    var dbError by remember { mutableStateOf<String?>(null) }

    // Режим редактирования
    var isEditing by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf("") }
    var editAvatar by remember { mutableStateOf("") }

    // Как только пользователь вошел, идем в БД и ищем его досье
    LaunchedEffect(currentUser) {
        currentUser?.uid?.let { uid ->
            val fallbackName = LocalDataManager.getProfileName(
                context,
                currentUser?.displayName?.takeIf { it.isNotBlank() }
                    ?: currentUser?.email?.substringBefore("@")
                    ?: "Новобранец"
            )
            agentName = fallbackName

            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    dbError = null
                    if (doc.exists()) {
                        // Если досье есть - загружаем
                        val remoteName = doc.getString("name") ?: fallbackName
                        val remoteAvatar = doc.getString("photoUrl") ?: ""
                        agentName = remoteName
                        avatarUrl = remoteAvatar
                        LocalDataManager.saveProfile(context, remoteName, remoteAvatar)
                    } else {
                        // Если аккаунт новый - создаем пустое досье в Firestore
                        agentName = fallbackName
                        val userMap = hashMapOf(
                            "email" to currentUser?.email,
                            "name" to agentName,
                            "photoUrl" to ""
                        )
                        db.collection("users").document(uid).set(userMap)
                    }
                }
                .addOnFailureListener { e ->
                    // Ошибка доступа к Firestore (заблокированы правила в консоли Firebase)
                    dbError = "Внимание: нет доступа к облачной базе Firestore (${e.localizedMessage}). Проверьте Security Rules в консоли Firebase."
                }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        if (currentUser == null) {
            // ==========================================
            // ФОРМА ВХОДА И РЕГИСТРАЦИИ
            // ==========================================
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFE50914), modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (isRegistering) "Регистрация агента" else "Вход в систему",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email агента", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE50914), unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Пароль", color = Color.Gray) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFE50914), unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = errorMessage!!, color = Color(0xFFE50914))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (email.isBlank() || password.isBlank()) {
                            errorMessage = "Заполните все поля!"
                            return@Button
                        }
                        if (isRegistering) {
                            auth.createUserWithEmailAndPassword(email, password)
                                .addOnSuccessListener { currentUser = auth.currentUser }
                                .addOnFailureListener { errorMessage = it.localizedMessage }
                        } else {
                            auth.signInWithEmailAndPassword(email, password)
                                .addOnSuccessListener { currentUser = auth.currentUser }
                                .addOnFailureListener { errorMessage = it.localizedMessage }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = if (isRegistering) "Зарегистрироваться" else "Войти", color = Color.White, fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = { isRegistering = !isRegistering }) {
                    Text(text = if (isRegistering) "Уже есть аккаунт? Войти" else "Нет аккаунта? Зарегистрироваться", color = Color.LightGray)
                }
            }
        } else {
            // ==========================================
            // ЛИЧНЫЙ КАБИНЕТ И РЕДАКТИРОВАНИЕ БД
            // ==========================================
            Column(
                modifier = Modifier.padding(24.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // АВАТАРКА АГЕНТА (загружается через Coil)
                if (avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Аватар",
                        modifier = Modifier.size(120.dp).clip(CircleShape).border(2.dp, Color(0xFFE50914), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.size(120.dp).background(Color(0xFF1A1A1A), CircleShape).border(2.dp, Color(0xFFE50914), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isEditing) {
                    // РЕЖИМ РЕДАКТИРОВАНИЯ
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Позывной (Имя)", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE50914), unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editAvatar,
                        onValueChange = { editAvatar = it },
                        label = { Text("Ссылка на фото (URL)", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE50914), unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // КНОПКА СОХРАНЕНИЯ В БАЗУ ДАННЫХ
                    Button(
                        onClick = {
                            LocalDataManager.saveProfile(context, editName, editAvatar)
                            agentName = editName
                            avatarUrl = editAvatar
                            isEditing = false
                            Toast.makeText(context, "Досье сохранено!", Toast.LENGTH_SHORT).show()

                            currentUser?.uid?.let { uid ->
                                val data = mapOf(
                                    "name" to editName,
                                    "photoUrl" to editAvatar,
                                    "email" to currentUser?.email
                                )
                                db.collection("users").document(uid)
                                    .set(data, com.google.firebase.firestore.SetOptions.merge())
                                    .addOnSuccessListener {
                                        dbError = null
                                    }
                                    .addOnFailureListener { e ->
                                        dbError = "Сохранено на устройстве (облако Firestore отклонило запись: ${e.localizedMessage})"
                                    }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF00)), // Зеленая кнопка успеха
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Сохранить в базу", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // РЕЖИМ ПРОСМОТРА ПРОФИЛЯ
                    Text(text = agentName, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Email: ${currentUser?.email}", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)

                    if (dbError != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1111)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = dbError!!,
                                color = Color(0xFFFF6B6B),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            editName = agentName
                            editAvatar = avatarUrl
                            isEditing = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50914)),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Редактировать досье", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        auth.signOut()
                        currentUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A)),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE50914))
                ) {
                    Text("Выйти из системы", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FavoritesScreen(onEntityClick: (Int) -> Unit) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser

    var favoriteIds by remember { mutableStateOf(LocalDataManager.getFavoriteIds(context).toList()) }

    DisposableEffect(currentUser?.uid) {
        val subscription = currentUser?.uid?.let { uid ->
            db.collection("users").document(uid).collection("favorites")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        val remoteIds = snapshot.documents.mapNotNull { it.id.toIntOrNull() }.toSet()
                        val localIds = LocalDataManager.getFavoriteIds(context)
                        favoriteIds = (localIds + remoteIds).toList()
                    }
                }
        }
        onDispose { subscription?.remove() }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Text(
            text = "Избранное",
            color = Color(0xFFE50914),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )

        if (favoriteIds.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "У вас пока нет закладок.\nНажмите на сердечко в досье персонажа или монстра!",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val favoriteEntities = DataRepository.allEntities.filter { it.id in favoriteIds }
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 16.dp)) {
                items(favoriteEntities) { entity ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .clickable { onEntityClick(entity.id) },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE50914))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            val img = entity.imageModel
                            if (img != null) {
                                AsyncImage(
                                    model = img,
                                    contentDescription = null,
                                    modifier = Modifier.size(60.dp).clip(CircleShape).border(1.dp, Color(0xFFE50914), CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier.size(60.dp).background(Color(0xFF222222), CircleShape).border(1.dp, Color(0xFFE50914), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray)
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(text = entity.name, color = if (entity.isMonster) Color(0xFFE50914) else Color.White, fontWeight = FontWeight.Bold)
                                Text(text = "Статус: ${entity.role}", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}