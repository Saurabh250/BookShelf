package com.example.bookshelf.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bookshelf.R
import androidx.compose.material3.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase


class SignUpActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirebaseApp.initializeApp(this)
            UserSignUp(this)
        }
    }
}

@Composable
fun UserSignUp(context: Context) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    val data = Firebase.firestore

    Column(
        modifier = Modifier
            .padding(10.dp)
            .background(Color.White)
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.ic_login),
            contentDescription = "",
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .padding(10.dp, 50.dp, 10.dp, 0.dp)
        )

        Text(
            text = "Sign Up",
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
            value = name,
            onValueChange = { name = it },
            label = { Text(text = "Name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp, 0.dp, 20.dp, 0.dp)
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

        Spacer(modifier = Modifier.height(20.dp))

        country = Spinner(
            modifier = Modifier
                .padding(20.dp, 0.dp, 20.dp, 0.dp)
        )


        Spacer(modifier = Modifier.height(0.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Button(
                modifier = Modifier
                    .padding(30.dp, 30.dp, 20.dp, 0.dp)
                    .align(Alignment.BottomEnd),
                onClick = {
                    if (name.isEmpty()) {
                        Toast.makeText(context, "Please enter name", Toast.LENGTH_SHORT).show()
                    } else if (password.isEmpty()) {
                        Toast.makeText(context, "Please enter password", Toast.LENGTH_SHORT).show()
                    } else if (email.isEmpty()) {
                        Toast.makeText(context, "Please enter email", Toast.LENGTH_SHORT).show()
                    } else if (name.isEmpty() && email.isEmpty() && password.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Please enter all the credentials",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && country.isNotBlank()) {
                        if (!isValidPassword(password)) {
                            Toast.makeText(
                                context,
                                "Please enter valid password",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            val user = hashMapOf(
                                "name" to name,
                                "email" to email,
                                "password" to password,
                                "country" to country
                            )
                            data.collection("users")
                                .add(user)
                                .addOnSuccessListener { doc ->
                                    Log.d("Firestore", "Added with ID: ${doc.id}" + "$data")
                                    Toast.makeText(
                                        context,
                                        "User Created Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    name = ""
                                    email = ""
                                    password = ""
                                    country = ""
                                    val intent = Intent(context, BookListPageActivity::class.java)
                                    context.startActivity(intent)

                                }
                                .addOnFailureListener { e ->
                                    Log.w("Firestore", "Error adding document", e)
                                }
                        }
                    }

                }
            ) {
                Text(
                    text = "Sign Up",
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(5.dp)
                )
            }
        }


    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Spinner(modifier: Modifier): String {
    val country = listOf("India", "USA", "Japan", "Germany", "France", "Italy", "Australia")
    var selectedCountry by remember { mutableStateOf(country[0]) }
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier
    ) {
        TextField(
            value = selectedCountry,
            onValueChange = {},
            readOnly = true,
            label = { Text(text = "Country") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            country.forEach { countryName ->
                DropdownMenuItem(
                    text = { Text(countryName) },
                    onClick = {
                        selectedCountry = countryName
                        expanded = false
                    }
                )
            }
        }
    }
    return selectedCountry

}

fun isValidPassword(password: String): Boolean {
    val passwordRegex = Regex("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%&()]).{8,}$")
    return passwordRegex.matches(password)
}