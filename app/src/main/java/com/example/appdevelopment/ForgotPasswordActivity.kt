package com.example.appdevelopment

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appdevelopment.repo.UserRepoImpl
import com.example.appdevelopment.viewmodel.UserViewModel
import com.example.appdevelopment.ui.theme.*

class ForgotPasswordActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ForgotPasswordBody()
        }
    }
}

@Composable
fun ForgotPasswordBody() {

    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var sentTo by remember { mutableStateOf("") }

    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val context = LocalContext.current
    val activity = context as Activity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = { activity.finish() },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Sign In",
                    tint = TextWhite
                )
            }
            Box(modifier = Modifier.align(Alignment.Center)) {
                AuthBrand(compact = true)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (sentTo.isBlank()) {

            Text(
                text = "Reset your password",
                style = TextStyle(color = TextWhite, fontWeight = FontWeight.W800, fontSize = 22.sp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Enter your email and we'll send you reset instructions.",
                style = TextStyle(color = SubText, fontSize = 13.sp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "EMAIL", style = authLabelStyle)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = ""
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("you@example.com", color = SubText, fontSize = 14.sp) },
                colors = authFieldColors(),
                singleLine = true,
                isError = emailError.isNotBlank(),
                supportingText = { if (emailError.isNotBlank()) Text(emailError, fontSize = 12.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (email.isBlank() || !email.contains("@")) {
                        emailError = "Enter a valid email address"
                        return@Button
                    }
                    isLoading = true
                    userViewModel.forgetPassword(email.trim()) { success, msg ->
                        isLoading = false
                        if (success) {
                            sentTo = email.trim()
                        } else {
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeAccent,
                    contentColor = Color(0xFF1A1100)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color(0xFF1A1100)
                    )
                } else {
                    Text(text = "Send reset link", fontWeight = FontWeight.W700, fontSize = 16.sp)
                }
            }

        } else {

            Text(
                text = "Check your email",
                style = TextStyle(color = TextWhite, fontWeight = FontWeight.W800, fontSize = 22.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "If an account exists for $sentTo, a password reset link has been sent. Open the link to set a new password, then sign in again.",
                style = TextStyle(color = SubText, fontSize = 14.sp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { activity.finish() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeAccent,
                    contentColor = Color(0xFF1A1100)
                )
            ) {
                Text(text = "Back to Sign In", fontWeight = FontWeight.W700, fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Back to Sign In",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable { activity.finish() },
            style = TextStyle(color = OrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.W700)
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreview() {
    ForgotPasswordBody()
}
