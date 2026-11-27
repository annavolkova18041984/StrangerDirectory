package com.example.strangerdirectory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(bookId: Int, onBackClick: () -> Unit, onReadClick: (Int) -> Unit) {
    val book = BooksRepository.booksAndComics.find { it.id == bookId }
    if (book == null) return

    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val currentUser = auth.currentUser

    var isRead by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser, bookId) {
        currentUser?.uid?.let { uid ->
            db.collection("users").document(uid).collection("read_books").document(bookId.toString())
                .addSnapshotListener { snapshot, _ ->
                    isRead = snapshot?.exists() == true
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(book.category, color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1A1A1A))
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val cover = book.coverModel
            if (cover != null) {
                AsyncImage(
                    model = cover,
                    contentDescription = book.title,
                    modifier = Modifier
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = book.title,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Автор: ${book.author}",
                color = Color.LightGray,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            
            Text(
                text = "Год выпуска: ${book.year}",
                color = Color(0xFFE50914),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Секретный синопсис",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = book.description,
                color = Color.Gray,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { onReadClick(bookId) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Book, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Читать книгу", 
                    color = Color.Black, 
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (currentUser != null) {
                Button(
                    onClick = {
                        val docRef = db.collection("users").document(currentUser.uid).collection("read_books").document(bookId.toString())
                        if (isRead) {
                            docRef.delete()
                        } else {
                            docRef.set(hashMapOf("timestamp" to System.currentTimeMillis()))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRead) Color(0xFF1A1A1A) else Color(0xFFE50914)
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = if (isRead) BorderStroke(1.dp, Color(0xFF00FF00)) else null
                ) {
                    if (isRead) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00FF00))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Прочитано", color = Color(0xFF00FF00), fontWeight = FontWeight.Bold)
                    } else {
                        Text("Отметить как прочитанное", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text("Войдите в систему, чтобы отмечать прочитанные архивы.", color = Color.DarkGray)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}