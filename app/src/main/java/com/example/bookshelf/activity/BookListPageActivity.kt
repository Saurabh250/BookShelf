package com.example.bookshelf.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookshelf.BookList
import com.example.bookshelf.APICalls.RetrofitClient
import com.example.bookshelf.APICalls.AllBookDataModel
import com.example.bookshelf.ui.theme.Purple40
import com.example.bookshelf.ui.theme.Purple60
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BookListPageActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseApp.initializeApp(this)
            bookShelfList(this)

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun bookShelfList(context: Context) {
    var selectedYear by remember { mutableStateOf(2014) }
    val years = (2014 downTo 2007).toList()
    var searchMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val data = Firebase.firestore
    var books by remember { mutableStateOf<List<AllBookDataModel>>(emptyList()) }

//    LaunchedEffect(Unit) {
//        data.collection("bookList")
//            .get()
//            .addOnSuccessListener { result ->
//                for (document in result) {
//                    var id = document.getString("id") ?: ""
//                    var image = document.getString("image") ?: ""
//                    var score = document.getString("score") ?: ""
//                    var popularity = document.getString("popularity") ?: ""
//                    var title = document.getString("title") ?: ""
//                    var publishedChapterDate = document.getString("publishedChapterDate") ?: ""
//                    books = loadBooks(
//                        id,
//                        image,
//                        score,
//                        popularity,
//                        title,
//                        publishedChapterDate
//                    )
//                }
//            }
//            .addOnFailureListener { e ->
//                Log.d("Firestore error", "getting document", e)
//            }
//    }
//    Log.e("books.size", books.size.toString())

//    if (books.size <= 0){
    LaunchedEffect(Unit) {
        try {
            books = RetrofitClient.apiService.getAllBooks()
            Log.d("bookListtt", books.toString())
        } catch (e: Exception) {
            Log.e("API_CALL", "Error: ${e.localizedMessage}")
        }
    }
//    }


    Column(
        modifier = Modifier
            .background(Color.White)
            .fillMaxSize()
    ) {
        TopAppBar(
            title = {
                if (searchMode) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search books...") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "Book Shelf",
                        color = Color.White,
                        fontSize = 22.sp
                    )
                }
            },
            actions = {
                IconButton(onClick = {
                    searchMode = !searchMode
                    if (!searchMode) searchQuery = ""
                }) {
                    Icon(
                        imageVector = if (searchMode) Icons.Default.ArrowBack else Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.mediumTopAppBarColors(
                containerColor = Purple40
            )
        )
//        TopAppBar(
//            title = { Text("Book Shelf", color = Color.White, fontSize = 20.sp) },
//            colors = TopAppBarDefaults.mediumTopAppBarColors(containerColor = Purple40)
//        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Purple40)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(years.size) { index ->
                val year = years[index]
                Text(
                    text = year.toString(),
                    color = if (selectedYear == year) Color.White else Color.Black,
                    modifier = Modifier
                        .background(if (selectedYear == year) Purple60 else Color.White)
                        .padding(8.dp)
                        .clickable { selectedYear = year }
                )
            }
        }
        //List
        LazyColumn() {
            items(books) { book ->
                if (timeConvertor(
                        book.publishedChapterDate?.toLong() ?: 0
                    ) == selectedYear.toString()
                ) {
                    var bookYear = timeConvertor(book.publishedChapterDate?.toLong() ?: 0)
                    BookList(
                        book.title.toString(),
                        book.image.toString(),
                        bookYear,
                        book.score.toString(),
                        modifier = Modifier.clickable {
                            val intent = Intent(context, BookDetailActivity::class.java).apply {
                                putExtra("id", book.id)
                                putExtra("image", book.image)
                                putExtra("score", book.score.toString())
                                putExtra("popularity", book.popularity.toString())
                                putExtra("title", book.title)
                                putExtra("publishedChapterDate", bookYear)
                            }
                            context.startActivity(intent)
                        }
                    )
                    val bookData = hashMapOf(
                        "id" to book.id,
                        "image" to book.image,
                        "score" to book.score,
                        "popularity" to book.popularity,
                        "title" to book.title,
                        "publishedChapterDate" to bookYear
                    )
                    data.collection("bookList")
                        .add(bookData)
                        .addOnSuccessListener { doc ->
                            Log.d("FirestoreBookList", "Added with ID: ${doc.id}" + "$data")
                        }
                        .addOnFailureListener { e ->
                            Log.w("FirestoreBookList", "Error adding document", e)
                        }
                }

            }
        }
    }
}

fun loadBooks(
    id: String,
    image: String,
    score: String,
    popularity: String,
    title: String,
    publishedChapterDate: String
): List<AllBookDataModel> {
    return listOf(
        AllBookDataModel(
            id = id,
            image = image,
            score = score.toDouble(),
            popularity = popularity.toInt(),
            title = title,
            publishedChapterDate = publishedChapterDate.toInt()
        )
    )
}

fun timeConvertor(time: Long): String {
    val date = Date(time * 1000L)
    val sdf = SimpleDateFormat("dd/mm/yyyy", Locale.getDefault())
    var dateString = sdf.format(date)
    var year = dateString.split("/").last()
    return year
}