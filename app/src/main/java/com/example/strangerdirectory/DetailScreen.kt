package com.example.strangerdirectory

import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(entityId: Int, onBackClick: () -> Unit) {
    val entity = DataRepository.allEntities.find { it.id == entityId }
    if (entity == null) return

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var voicePlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    // Состояние для комментариев (локальные + облачные)
    var commentsList by remember { mutableStateOf(LocalDataManager.getComments(context, entityId)) }
    var newCommentText by rememberSaveable(entityId) { mutableStateOf("") }

    // Данные текущего пользователя для комментария
    val currentUser = auth.currentUser
    val localName = LocalDataManager.getProfileName(
        context,
        currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: currentUser?.email?.substringBefore("@")
            ?: "Агент"
    )
    var currentUserName by remember { mutableStateOf(localName) }
    var currentUserAvatar by remember { mutableStateOf(LocalDataManager.getProfileAvatar(context)) }

    // Состояние избранного (локальное + облако)
    var isFavorite by remember { mutableStateOf(LocalDataManager.isFavorite(context, entityId)) }

    // Подгружаем статус избранного из облака
    DisposableEffect(currentUser?.uid, entityId) {
        val subscription = currentUser?.uid?.let { uid ->
            db.collection("users").document(uid).collection("favorites").document(entityId.toString())
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot?.exists() == true) {
                        isFavorite = true
                        LocalDataManager.setFavorite(context, entityId, true)
                    }
                }
        }
        onDispose { subscription?.remove() }
    }

    // Подгружаем имя и аватар текущего юзера
    LaunchedEffect(currentUser) {
        currentUser?.uid?.let { uid ->
            db.collection("users").document(uid).get().addOnSuccessListener { doc ->
                if (doc.exists()) {
                    currentUserName = doc.getString("name") ?: localName
                    currentUserAvatar = doc.getString("photoUrl") ?: ""
                }
            }
        }
    }

    // Слушаем комментарии из Firestore в реальном времени для этого конкретного объекта
    DisposableEffect(entityId) {
        val listener = db.collection("comments")
            .whereEqualTo("entityId", entityId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val remoteList = snapshot.documents.map { doc ->
                        Comment(
                            id = doc.id,
                            userId = doc.getString("userId") ?: "",
                            userName = doc.getString("userName") ?: "Агент",
                            userAvatar = doc.getString("userAvatar") ?: "",
                            text = doc.getString("text") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L
                        )
                    }
                    val localList = LocalDataManager.getComments(context, entityId)
                    commentsList = mergeComments(localList, remoteList)
                }
            }
        onDispose {
            listener.remove()
            voicePlayer?.stop()
            voicePlayer?.release()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Досье №${entity.id}", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val targetFavorite = !isFavorite
                        isFavorite = targetFavorite // Мгновенный отклик UI
                        LocalDataManager.setFavorite(context, entityId, targetFavorite)
                        Toast.makeText(context, if (targetFavorite) "Добавлено в избранное!" else "Удалено из избранного", Toast.LENGTH_SHORT).show()

                        if (currentUser != null) {
                            val favRef = db.collection("users").document(currentUser.uid).collection("favorites").document(entityId.toString())
                            if (targetFavorite) {
                                favRef.set(hashMapOf("timestamp" to System.currentTimeMillis()))
                            } else {
                                favRef.delete()
                            }
                        }
                    }) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Избранное",
                            tint = if (isFavorite) Color(0xFFE50914) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A1A1A))
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                // ФОТО ИЛИ ЗАГЛУШКА
                val img = entity.imageModel
                if (img != null) {
                    AsyncImage(
                        model = img,
                        contentDescription = "Фото ${entity.name}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFE50914), RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(Color(0xFF111111), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFE50914), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Секретное фото отсутствует", color = Color.DarkGray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(text = entity.name, color = if (entity.isMonster) Color(0xFFE50914) else Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                Text(text = "Статус: ${entity.role}", color = Color.LightGray, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
                Text(text = "Засекреченная информация:", color = Color.Gray, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))

                TypewriterText(text = entity.description)

                Spacer(modifier = Modifier.height(24.dp))

                // АУДИОЗАПИСЬ
                if (entity.audioResId != null) {
                    Button(
                        onClick = {
                            if (voicePlayer?.isPlaying == true) {
                                voicePlayer?.stop()
                                voicePlayer?.release()
                                voicePlayer = null
                            } else {
                                voicePlayer = MediaPlayer.create(context, entity.audioResId)
                                voicePlayer?.start()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A1A1A)),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        val isPlaying = voicePlayer?.isPlaying == true
                        Icon(imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = "Play", tint = Color(0xFFE50914))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isPlaying) "Остановить запись" else "Воспроизвести перехват", color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                HorizontalDivider(color = Color.DarkGray)
                Spacer(modifier = Modifier.height(16.dp))

                // СЕКРЕТНЫЕ КОММЕНТАРИИ
                Text(text = "Полевые заметки агентов", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                // ПОЛЕ ВВОДА КОММЕНТАРИЯ (работает локально и синхронизируется с облаком)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        placeholder = { Text("Оставить записку...", color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFE50914),
                            unfocusedBorderColor = Color.DarkGray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val textToSend = newCommentText.trim()
                            if (textToSend.isNotBlank()) {
                                val localComment = Comment(
                                    id = UUID.randomUUID().toString(),
                                    userId = currentUser?.uid ?: "local_agent",
                                    userName = currentUserName,
                                    userAvatar = currentUserAvatar,
                                    text = textToSend,
                                    timestamp = System.currentTimeMillis()
                                )
                                // 1. Мгновенно сохраняем локально и обновляем UI
                                LocalDataManager.addComment(context, entityId, localComment)
                                commentsList = (listOf(localComment) + commentsList).distinctBy { it.id }
                                newCommentText = ""
                                Toast.makeText(context, "Заметка сохранена!", Toast.LENGTH_SHORT).show()

                                // 2. Пытаемся отправить в Firestore (если есть аккаунт и доступ)
                                if (currentUser != null) {
                                    val commentMap = hashMapOf(
                                        "entityId" to entityId,
                                        "userId" to currentUser.uid,
                                        "userName" to currentUserName,
                                        "userAvatar" to currentUserAvatar,
                                        "text" to textToSend,
                                        "timestamp" to localComment.timestamp
                                    )
                                    db.collection("comments").document(localComment.id).set(commentMap)
                                }
                            }
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(0xFFE50914), RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Отправить", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // СПИСОК КОММЕНТАРИЕВ
            items(commentsList, key = { it.id }) { comment ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (comment.userAvatar.isNotBlank()) {
                            AsyncImage(
                                model = comment.userAvatar,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color(0xFFE50914), CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFF222222), CircleShape)
                                    .border(1.dp, Color(0xFFE50914), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(comment.userName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(text = comment.userName, color = Color(0xFFE50914), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = comment.text, color = Color.White, style = MaterialTheme.typography.bodyLarge)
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

@Composable
fun TypewriterText(text: String) {
    var displayedText by remember { mutableStateOf("") }
    LaunchedEffect(text) {
        displayedText = ""
        for (i in text.indices) {
            displayedText += text[i]
            delay(30)
        }
    }
    Text(
        text = displayedText,
        color = Color(0xFF00FF00),
        style = MaterialTheme.typography.bodyLarge,
        fontFamily = FontFamily.Monospace
    )
}