package com.example.bookshelf

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.bookshelf.ui.theme.Grey
import com.example.bookshelf.ui.theme.Yellow

//@Preview(showSystemUi = true)
@Composable
fun BookList(bookTitle:String,imageUrl:String,publishedDate:String,score:String,modifier: Modifier) {
    var checked by remember { mutableStateOf(false) }
    ElevatedCard(
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth()
            .height(100.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .placeholder(R.drawable.ic_app_logo)
                    .error(R.drawable.ic_launcher_background)
                    .build(),
                contentDescription = "Edit Text",
                modifier = modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .weight(.2f)
            )
            Column(modifier = modifier.padding(10.dp,0.dp,0.dp,0.dp).weight(.8f)) {
                Text(
                    text = bookTitle,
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
        }
    }
}