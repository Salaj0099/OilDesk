package com.example.appdevelopment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appdevelopment.repo.UserRepoImpl
import com.example.appdevelopment.viewmodel.UserViewModel
import com.example.appdevelopment.ui.theme.*

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent.getBooleanExtra("loggedOut", false)) {
            Toast.makeText(this, "You have been logged out successfully.", Toast.LENGTH_SHORT).show()
        }
        setContent {
            LoginBody()
        }
    }
}

@Composable
fun LoginBody() {

    val userViewModel = remember { UserViewModel(UserRepoImpl()) }

    var email      by remember { mutableStateOf("") }
    var password   by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }

    val context  = LocalContext.current
    val activity = context as Activity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(60.dp))

        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFF5A623), Color(0xFFC47F0A))
                    ),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("⛽", fontSize = 32.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "ABC Oil Store",
            style = TextStyle(
                color = OrangeAccent,
                fontWeight = FontWeight.W800,
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
                letterSpacing = (-0.5).sp
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "VAT Billing System",
            style = TextStyle(
                color = SubText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(40.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                Text(
                    text = "Sign In",
                    style = TextStyle(
                        color = TextWhite,
                        fontWeight = FontWeight.W800,
                        fontSize = 20.sp
                    )
                )

                Text(
                    text = "Welcome back! Enter your credentials to continue.",
                    style = TextStyle(color = SubText, fontSize = 13.sp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                )

                Text(
                    text = "EMAIL",
                    style = TextStyle(
                        color = SubText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.W600,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("admin@abcoil.com", color = SubText, fontSize = 14.sp) },
                    colors = TextFieldDefaults.colors(
                        unfocusedIndicatorColor = BorderColor,
                        unfocusedContainerColor = InputBg,
                        focusedContainerColor   = InputBg,
                        focusedIndicatorColor   = OrangeAccent,
                        unfocusedTextColor      = TextWhite,
                        focusedTextColor        = TextWhite,
                        cursorColor             = OrangeAccent
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PASSWORD",
                    style = TextStyle(
                        color = SubText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.W600,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    visualTransformation =
                        if (visibility) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visibility = !visibility }) {
                            Icon(
                                painter = if (visibility)
                                    painterResource(R.drawable.baseline_visibility_24)
                                else
                                    painterResource(R.drawable.baseline_visibility_off_24),
                                contentDescription = null,
                                tint = SubText
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("••••••••", color = SubText, fontSize = 14.sp) },
                    colors = TextFieldDefaults.colors(
                        unfocusedIndicatorColor = BorderColor,
                        unfocusedContainerColor = InputBg,
                        focusedContainerColor   = InputBg,
                        focusedIndicatorColor   = OrangeAccent,
                        unfocusedTextColor      = TextWhite,
                        focusedTextColor        = TextWhite,
                        cursorColor             = OrangeAccent
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Forgot password?",
                    modifier = Modifier
                        .align(Alignment.End)
                        .clickable {
                            val intent = Intent(context, ForgotPasswordActivity::class.java)
                            context.startActivity(intent)
                        },
                    style = TextStyle(
                        color = OrangeAccent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W600
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (email.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        userViewModel.login(email, password) { success, msg ->
                            if (success) {
                                val intent = Intent(context, DashboardActivity::class.java)
                                context.startActivity(intent)
                                activity.finish()
                            } else {
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeAccent,
                        contentColor   = Color(0xFF1A1100)
                    )
                ) {
                    Text(
                        text = "Sign In",
                        fontWeight = FontWeight.W700,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.Center) {
            Text(
                text = "Don't have an account? ",
                style = TextStyle(color = SubText, fontSize = 14.sp)
            )
            Text(
                text = "Sign Up",
                modifier = Modifier.clickable {
                    val intent = Intent(context, RegistrationActivity::class.java)
                    context.startActivity(intent)
                },
                style = TextStyle(
                    color = OrangeAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W700
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    LoginBody()
}