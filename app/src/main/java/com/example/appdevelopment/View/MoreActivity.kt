package com.example.appdevelopment.View

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.appdevelopment.DashboardMenuCard
import com.example.appdevelopment.LoginActivity
import com.google.firebase.auth.FirebaseAuth

class MoreActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            MoreScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen() {
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("More") },
                actions = { ProfileMenu() }
            )
        },
        bottomBar = { BottomNavBar("more") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DashboardMenuCard("Purchases", "Record and manage purchases from NOC") {
                context.startActivity(Intent(context, PurchasesActivity::class.java))
            }
            DashboardMenuCard("Customers", "Manage customers and their history") {
                context.startActivity(Intent(context, CustomersActivity::class.java))
            }
            DashboardMenuCard("Rates", "Set rates for Petrol, Diesel and Kerosene") {
                context.startActivity(Intent(context, RatesActivity::class.java))
            }
        }
    }
}
