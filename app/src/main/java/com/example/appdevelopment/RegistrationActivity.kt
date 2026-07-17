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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var visibility by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf("") }
    var addressError by remember { mutableStateOf("") }
    var contactError by remember { mutableStateOf("") }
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

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Create your account",
            style = TextStyle(color = TextWhite, fontWeight = FontWeight.W800, fontSize = 22.sp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Set up your account to start managing sales and stock.",
            style = TextStyle(color = SubText, fontSize = 13.sp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "FULL NAME", style = authLabelStyle)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = ""
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Your full name", color = SubText, fontSize = 14.sp) },
            colors = authFieldColors(),
            singleLine = true,
            isError = nameError.isNotBlank(),
            supportingText = { if (nameError.isNotBlank()) Text(nameError, fontSize = 12.sp) }
        )

        Spacer(modifier = Modifier.height(8.dp))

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

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "PHONE", style = authLabelStyle)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = contact,
            onValueChange = {
                contact = it
                contactError = ""
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("98XXXXXXXX", color = SubText, fontSize = 14.sp) },
            colors = authFieldColors(),
            singleLine = true,
            isError = contactError.isNotBlank(),
            supportingText = { if (contactError.isNotBlank()) Text(contactError, fontSize = 12.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "ADDRESS", style = authLabelStyle)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = address,
            onValueChange = {
                address = it
                addressError = ""
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Kathmandu", color = SubText, fontSize = 14.sp) },
            colors = authFieldColors(),
            singleLine = true,
            isError = addressError.isNotBlank(),
            supportingText = { if (addressError.isNotBlank()) Text(addressError, fontSize = 12.sp) }
        )

        Spacer(modifier = Modifier.height(8.dp))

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
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("At least 6 characters", color = SubText, fontSize = 14.sp) },
            colors = authFieldColors(),
            singleLine = true,
            isError = passwordError.isNotBlank(),
            supportingText = { if (passwordError.isNotBlank()) Text(passwordError, fontSize = 12.sp) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                var valid = true
                if (name.isBlank()) {
                    nameError = "Enter your full name"
                    valid = false
                }
                if (email.isBlank() || !email.contains("@")) {
                    emailError = "Enter a valid email address"
                    valid = false
                }
                if (contact.isBlank()) {
                    contactError = "Enter your phone number"
                    valid = false
                }
                if (address.isBlank()) {
                    addressError = "Enter your address"
                    valid = false
                }
                if (password.length < 6) {
                    passwordError = "Password must be at least 6 characters"
                    valid = false
                }
                if (!valid) return@Button

                isLoading = true
                userViewModel.register(email.trim(), password) { success, msg, userId ->
                    if (success) {
                        val userModel = UserModel(
                            id      = userId,
                            name    = name.trim(),
                            email   = email.trim(),
                            address = address.trim(),
                            contact = contact.trim()
                        )
                        userViewModel.addUser(userId, userModel) { addSuccess, addMsg ->
                            isLoading = false
                            if (addSuccess) {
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
                        isLoading = false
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
                Text(text = "Create account", fontWeight = FontWeight.W700, fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Already have an account? ",
                style = TextStyle(color = SubText, fontSize = 14.sp)
            )
            Text(
                text = "Sign in",
                modifier = Modifier.clickable { activity.finish() },
                style = TextStyle(color = OrangeAccent, fontSize = 14.sp, fontWeight = FontWeight.W700)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun RegistrationPreview() {
    RegistrationBody()
}
