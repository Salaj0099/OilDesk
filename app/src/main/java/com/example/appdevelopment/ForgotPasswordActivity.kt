package com.example.appdevelopment

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

    var newPassword     by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var visibility1     by remember { mutableStateOf(false) }
    var visibility2     by remember { mutableStateOf(false) }

    val context  = LocalContext.current
    val activity = context as Activity

    val sharedPreferences = context.getSharedPreferences("User", Context.MODE_PRIVATE)
    val storedEmail = sharedPreferences.getString("email", "No email found") ?: "No email found"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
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
            Text("🔑", fontSize = 32.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Forgot Password",
            style = TextStyle(
                color = OrangeAccent,
                fontWeight = FontWeight.W800,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Reset your account password",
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
                    text = "REGISTERED EMAIL",
                    style = TextStyle(
                        color = SubText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.W600,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(InputBg, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        text = storedEmail,
                        style = TextStyle(color = OrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.W600)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))


                Text(
                    text = "NEW PASSWORD",
                    style = TextStyle(
                        color = SubText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.W600,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    visualTransformation =
                        if (visibility1) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visibility1 = !visibility1 }) {
                            Icon(
                                imageVector = if (visibility1) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = SubText
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter new password", color = SubText, fontSize = 14.sp) },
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
                    text = "CONFIRM PASSWORD",
                    style = TextStyle(
                        color = SubText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.W600,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    visualTransformation =
                        if (visibility2) VisualTransformation.None
                        else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visibility2 = !visibility2 }) {
                            Icon(
                                imageVector = if (visibility2) Icons.Default.Visibility
                                else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = SubText
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Confirm new password", color = SubText, fontSize = 14.sp) },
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

                Spacer(modifier = Modifier.height(24.dp))


                Button(
                    onClick = {
                        when {
                            newPassword.isEmpty() || confirmPassword.isEmpty() -> {
                                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            }
                            newPassword != confirmPassword -> {
                                Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                            }
                            newPassword.length < 6 -> {
                                Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                            }
                            else -> {
                                val editor = sharedPreferences.edit()
                                editor.putString("password", newPassword)
                                editor.apply()
                                Toast.makeText(context, "Password reset successful!", Toast.LENGTH_SHORT).show()
                                activity.finish()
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
                        text = "Reset Password",
                        fontWeight = FontWeight.W700,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Back to Sign In",
            modifier = Modifier.clickable { activity.finish() },
            style = TextStyle(
                color = OrangeAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.W700
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreview() {
    ForgotPasswordBody()
}