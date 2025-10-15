package com.example.bookshelf.activity

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.bookshelf.R
import com.example.bookshelf.ui.theme.Grey
import com.example.bookshelf.ui.theme.Purple40
import com.example.bookshelf.ui.theme.Yellow
import com.google.firebase.FirebaseApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class BookDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseApp.initializeApp(this)
            val id = intent.getStringExtra("id")
            val image = intent.getStringExtra("image")
            val score = intent.getStringExtra("score")
            val popularity = intent.getStringExtra("popularity")
            val title = intent.getStringExtra("title")
            val publishedChapterDate = intent.getStringExtra("publishedChapterDate")
            BookDetail(
                title.toString(), image.toString(), score.toString(),
                publishedChapterDate.toString()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetail(msg: String, imageUrl: String, score: String, publishedDate: String) {
    Column(
        modifier = Modifier
            .background(Color.White)
            .fillMaxWidth()
    ) {
        topAppBarScreen(msg)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .placeholder(R.drawable.ic_app_logo)
                    .error(R.drawable.ic_launcher_background)
                    .build(),
                contentDescription = "Edit Text",
                modifier = Modifier
                    .padding(8.dp, 10.dp, 0.dp, 0.dp)
                    .weight(.2f)
            )
            Column(
                modifier = Modifier
                    .padding(10.dp, 0.dp, 0.dp, 0.dp)
                    .weight(.7f)
            ) {
                Text(
                    text = msg,
                    fontSize = 20.sp,
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = score,
                    fontSize = 14.sp,
                    color = Yellow,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Published in $publishedDate",
                    fontSize = 14.sp,
                    color = Grey,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Star",
                tint = Color.Gray,
                modifier = Modifier
                    .size(80.dp)
                    .padding(0.dp, 10.dp, 10.dp, 0.dp)
                    .weight(.1f)
            )


        }
        TagScreen(msg)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun topAppBarScreen(msg: String) {
    TopAppBar(
        title = { Text(msg) },
//        navigationIcon = {
//            IconButton(onClick = { onBackClick() }) {
//                Icon(
//                    imageVector = Icons.Default.ArrowBack,
//                    contentDescription = "Back",
//                    tint = Color.White
//                )
//            }
//        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Purple40, // Purple
            titleContentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagScreen(title: String) {
    var tags = remember { mutableStateListOf<String>() }
    var newTag by remember { mutableStateOf("") }
    var showAddTagField by remember { mutableStateOf(false) }
    val data = Firebase.firestore

    LaunchedEffect(Unit) {
        data.collection("booktags")
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    var bookName = document.getString("bookName") ?: ""
                    var tag = document.getString("tags") ?: ""
                    if (bookName == title) {
                        tags.add(tag)
                    }
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(modifier = Modifier.padding(16.dp)) {
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.padding(16.dp)) {
                items(tags) { tag ->
                    TagItem(tag)
                }
            }

            if (showAddTagField) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextField(
                        value = newTag,
                        onValueChange = { newTag = it },
                        placeholder = { Text("Enter tag") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (newTag.isNotBlank()) {
                                tags.add(newTag.trim())
                                val datastore = hashMapOf(
                                    "tags" to newTag,
                                    "bookName" to title
                                )
                                data.collection("booktags")
                                    .add(datastore)
                                    .addOnSuccessListener { doc ->
                                        Log.d(
                                            "FirestoreBookList",
                                            "Added with ID: ${doc.id}" + "$data"
                                        )
                                    }
                                    .addOnFailureListener { e ->
                                        Log.w("FirestoreBookList", "Error adding document", e)
                                    }
                                newTag = ""
                                showAddTagField = false
                            }
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text("Add")
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddTagField = !showAddTagField },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Tag"
            )
        }
    }
}

@Composable
fun TagItem(tag: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFEFABFC), RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(text = tag, fontSize = 14.sp)
    }
}
