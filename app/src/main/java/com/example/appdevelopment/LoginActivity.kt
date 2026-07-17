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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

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

        Spacer(modifier = Modifier.height(56.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            AuthBrand()
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Welcome back",
            style = TextStyle(color = TextWhite, fontWeight = FontWeight.W800, fontSize = 22.sp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Sign in to manage your daily business.",
            style = TextStyle(color = SubText, fontSize = 13.sp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(text = "EMAIL", style = authLabelStyle)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                emailError = ""
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("email"),
            placeholder = { Text("you@example.com", color = SubText, fontSize = 14.sp) },
            colors = authFieldColors(),
            singleLine = true,
            isError = emailError.isNotBlank(),
            supportingText = {
                if (emailError.isNotBlank()) Text(emailError, fontSize = 12.sp)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "PASSWORD", style = authLabelStyle)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                passwordError = ""
            },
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
                        contentDescription = if (visibility) "Hide password" else "Show password",
                        tint = SubText
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("password"),
            placeholder = { Text("••••••••", color = SubText, fontSize = 14.sp) },
            colors = authFieldColors(),
            singleLine = true,
            isError = passwordError.isNotBlank(),
            supportingText = {
                if (passwordError.isNotBlank()) Text(passwordError, fontSize = 12.sp)
            }
        )

        Text(
            text = "Forgot password?",
            modifier = Modifier
                .align(Alignment.End)
                .clickable {
                    context.startActivity(Intent(context, ForgotPasswordActivity::class.java))
                }
                .padding(vertical = 8.dp),
            style = TextStyle(color = OrangeAccent, fontSize = 13.sp, fontWeight = FontWeight.W600)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                var valid = true
                if (email.isBlank() || !email.contains("@")) {
                    emailError = "Enter a valid email address"
                    valid = false
                }
                if (password.isBlank()) {
                    passwordError = "Enter your password"
                    valid = false
                }
                if (!valid) return@Button

                isLoading = true
                userViewModel.login(email.trim(), password) { success, msg ->
                    isLoading = false
                    if (success) {
                        context.startActivity(Intent(context, DashboardActivity::class.java))
                        activity.finish()
                    } else {
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("login"),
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
                Text(text = "Sign in", fontWeight = FontWeight.W700, fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Don't have an account? ",
                style = TextStyle(color = SubText, fontSize = 14.sp)
            )
            Text(
                text = "Create account",
                modifier = Modifier
                    .testTag("register")
                    .clickable {
                        context.startActivity(Intent(context, RegistrationActivity::class.java))
                    },
                style = TextStyle(color = OrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.W700)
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
