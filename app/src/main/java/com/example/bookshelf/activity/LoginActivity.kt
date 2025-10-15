package com.example.bookshelf.activity

import android.R.attr.onClick
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookshelf.R
import com.example.bookshelf.ui.theme.Purple40
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.firestore

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseApp.initializeApp(this)
            UserLogin(this)

        }
    }
}


@Composable
fun UserLogin(context: Context) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailList = remember { mutableStateListOf("") }
    var passwordList = remember { mutableStateListOf("") }
    val data = Firebase.firestore

    LaunchedEffect(Unit) {
        data.collection("users")
            .get()
            .addOnSuccessListener { result->
                for (document in result) {
                    var emailData = document.getString("email")?: ""
                    var passwordData = document.getString("password")?: ""
                    emailList.add(emailData)
                    passwordList.add(passwordData)
                }
            }
            .addOnFailureListener { e ->
                Log.d("Firestore error", "getting document", e)
            }
    }
    Column(
        modifier = Modifier
            .padding(10.dp)
            .background(Color.White)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_login),
            contentDescription = "",
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .padding(10.dp, 80.dp, 10.dp, 0.dp)
        )

        Text(
            text = "Login",
            fontSize = 40.sp,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Default,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(0.dp, 20.dp, 0.dp, 0.dp)
                .fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(text = "Email") },
            placeholder = { Text("Enter email address") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 0.dp, 20.dp, 0.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(text = "Password") },
            placeholder = { Text("Enter password") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 0.dp, 20.dp, 0.dp)
        )

        Text(
            text = "Forgot Password?",
            color = Purple40,
            modifier = Modifier
                .padding(20.dp, 8.dp, 10.dp, 0.dp)
                .clickable() {

                }
        )



        Spacer(modifier = Modifier.height(20.dp))

        Button(
            modifier = Modifier
                .padding(30.dp, 30.dp, 30.dp, 0.dp)
                .fillMaxWidth(),
            onClick = {
                val sharedPref = context.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE)
                var isLoggedIn = false
                if (password.isEmpty()) {
                    Toast.makeText(context, "Please enter password", Toast.LENGTH_SHORT).show()
                } else if (email.isEmpty()) {
                    Toast.makeText(context, "Please enter email", Toast.LENGTH_SHORT).show()
                }else if (password.isNotBlank() && email.isNotBlank()) {
                    if (emailList.contains(email) && passwordList.contains(password)) {
                        isLoggedIn = true
                        Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                        val intent = Intent(context, BookListPageActivity::class.java)
                        context.startActivity(intent)
                    } else {
                        Toast.makeText(context, "Login Failed", Toast.LENGTH_SHORT).show()
                    }
                }
                sharedPref.edit().putBoolean("isLoggedIn", isLoggedIn).apply()
            }
        ) {
            Text(
                text = "Login",
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(8.dp)
            )
        }

    }

}

