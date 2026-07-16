package com.example.appdevelopment

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appdevelopment.View.CustomersActivity
import com.example.appdevelopment.View.LogoutButton
import com.example.appdevelopment.View.PurchasesActivity
import com.example.appdevelopment.View.RatesActivity
import com.example.appdevelopment.View.SalesActivity
import com.example.appdevelopment.View.StockActivity
import com.example.appdevelopment.repo.ProductRepoImpl
import com.example.appdevelopment.viewmodel.ProductViewModel
import com.google.firebase.auth.FirebaseAuth

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            DashboardScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val viewModel = remember { ProductViewModel(ProductRepoImpl()) }

    // make sure Petrol, Diesel and Kerosene exist in the database
    LaunchedEffect(Unit) {
        viewModel.setupDefaultProducts()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                actions = { LogoutButton() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "ABC Oil Store",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "Select an option below",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            DashboardMenuCard("Stock", "View and update available stock") {
                context.startActivity(Intent(context, StockActivity::class.java))
            }
            DashboardMenuCard("Sales", "Record and manage sales") {
                context.startActivity(Intent(context, SalesActivity::class.java))
            }
            DashboardMenuCard("Purchases", "Record and manage purchases") {
                context.startActivity(Intent(context, PurchasesActivity::class.java))
            }
            DashboardMenuCard("Customers", "Manage customer information") {
                context.startActivity(Intent(context, CustomersActivity::class.java))
            }
            DashboardMenuCard("Rates", "Set rates for Petrol, Diesel and Kerosene") {
                context.startActivity(Intent(context, RatesActivity::class.java))
            }
        }
    }
}

@Composable
fun DashboardMenuCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = ">",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
