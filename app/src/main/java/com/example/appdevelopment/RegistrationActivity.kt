package com.example.appdevelopment

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.appdevelopment.model.UserModel
import com.example.appdevelopment.repo.UserRepoImpl
import com.example.appdevelopment.viewmodel.UserViewModel
import com.example.appdevelopment.ui.theme.*

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RegistrationBody()
        }
    }
}

@Composable
fun RegistrationBody() {

    val userViewModel = remember { UserViewModel(UserRepoImpl()) }

    var name       by remember { mutableStateOf("") }
    var email      by remember { mutableStateOf("") }
    var address    by remember { mutableStateOf("") }
    var contact    by remember { mutableStateOf("") }
    var password   by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as android.app.Activity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        // back to the sign in screen
        Row(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { activity.finish() }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Sign In",
                    tint = TextWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
                    text = "Create Account",
                    style = TextStyle(
                        color = TextWhite,
                        fontWeight = FontWeight.W800,
                        fontSize = 20.sp
                    )
                )

                Text(
                    text = "Fill in your details to get started.",
                    style = TextStyle(color = SubText, fontSize = 13.sp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                )

                Text("FULL NAME", style = labelStyle())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Salaj Chaudhary", color = SubText, fontSize = 14.sp) },
                    colors = fieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("EMAIL", style = labelStyle())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("abc@gmail.com", color = SubText, fontSize = 14.sp) },
                    colors = fieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("ADDRESS", style = labelStyle())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Kathmandu", color = SubText, fontSize = 14.sp) },
                    colors = fieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("CONTACT", style = labelStyle())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("98XXXXXXXX", color = SubText, fontSize = 14.sp) },
                    colors = fieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("PASSWORD", style = labelStyle())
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
                    colors = fieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (name.isEmpty() || email.isEmpty() || address.isEmpty() ||
                            contact.isEmpty() || password.isEmpty()
                        ) {
                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (!email.contains("@")) {
                            Toast.makeText(context, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (password.length < 6) {
                            Toast.makeText(context, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        userViewModel.register(email, password) { success, msg, userId ->
                            if (success) {
                                val userModel = UserModel(
                                    id      = userId,
                                    name    = name,
                                    email   = email,
                                    address = address,
                                    contact = contact
                                )
                                userViewModel.addUser(userId, userModel) { addSuccess, addMsg ->
                                    if (addSuccess) {
                                        // do not keep the user logged in after sign up
                                        userViewModel.logout { _, _ -> }
                                        Toast.makeText(context, "Account created successfully. Please log in.", Toast.LENGTH_LONG).show()
                                        val intent = Intent(context, LoginActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        context.startActivity(intent)
                                    } else {
                                        Toast.makeText(context, addMsg, Toast.LENGTH_LONG).show()
                                    }
                                }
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
                        text = "Sign Up",
                        fontWeight = FontWeight.W700,
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.Center) {
            Text(
                text = "Already have an account? ",
                style = TextStyle(color = SubText, fontSize = 14.sp)
            )
            Text(
                text = "Sign in",
                modifier = Modifier.clickable { activity.finish() },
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

@Composable
private fun labelStyle() = TextStyle(
    color = SubText,
    fontSize = 11.sp,
    fontWeight = FontWeight.W600,
    letterSpacing = 0.8.sp
)

@Composable
private fun fieldColors() = TextFieldDefaults.colors(
    unfocusedIndicatorColor = BorderColor,
    unfocusedContainerColor = InputBg,
    focusedContainerColor   = InputBg,
    focusedIndicatorColor   = OrangeAccent,
    unfocusedTextColor      = TextWhite,
    focusedTextColor        = TextWhite,
    cursorColor             = OrangeAccent
)

@Preview(showBackground = true)
@Composable
fun RegistrationPreview() {
    RegistrationBody()
}