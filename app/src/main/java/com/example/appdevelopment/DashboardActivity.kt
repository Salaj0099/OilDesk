package com.example.appdevelopment

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.appdevelopment.View.BottomNavBar
import com.example.appdevelopment.View.ProfileMenu
import com.example.appdevelopment.View.SalesActivity
import com.example.appdevelopment.model.LOW_STOCK_LIMIT
import com.example.appdevelopment.model.formatQty
import com.example.appdevelopment.model.formatRs
import com.example.appdevelopment.repo.ProductRepoImpl
import com.example.appdevelopment.repo.SaleRepoImpl
import com.example.appdevelopment.repo.UserRepoImpl
import com.example.appdevelopment.viewmodel.ProductViewModel
import com.example.appdevelopment.viewmodel.SaleViewModel
import com.example.appdevelopment.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
    val productViewModel = remember { ProductViewModel(ProductRepoImpl()) }
    val saleViewModel = remember { SaleViewModel(SaleRepoImpl()) }
    val userViewModel = remember { UserViewModel(UserRepoImpl()) }
    val products by productViewModel.allProducts.observeAsState(emptyList())
    val sales by saleViewModel.allSales.observeAsState(emptyList())
    val user by userViewModel.user.observeAsState()

    LaunchedEffect(Unit) {
        productViewModel.setupDefaultProducts()
        productViewModel.getAllProduct()
        saleViewModel.getAllSale()
        FirebaseAuth.getInstance().currentUser?.uid?.let {
            userViewModel.getUserById(it)
        }
    }

    val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    val todaySales = sales?.filter { it.date == today } ?: emptyList()
    val lowStock = products?.filter { it.quantity <= LOW_STOCK_LIMIT } ?: emptyList()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Home") },
                actions = { ProfileMenu() }
            )
        },
        bottomBar = { BottomNavBar("home") }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val storeName = user?.storeName ?: ""
            val vatNumber = user?.vatNumber ?: ""
            Text(
                text = storeName.ifBlank { "Add store name in Profile" },
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = if (vatNumber.isBlank()) "Add VAT number" else "VAT No: $vatNumber",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Today: $today",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                onClick = {
                    val intent = Intent(context, SalesActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Open today's sales" },
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Today's Sales",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Total: ${formatRs(todaySales.sumOf { it.quantity * it.price })}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${todaySales.size} sales  |  Paid: ${todaySales.count { it.paymentStatus == "Paid" }}  |  Credit: ${todaySales.count { it.paymentStatus == "Credit" }}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Low Stock Alerts",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (lowStock.isEmpty()) {
                        Text(
                            text = "All products have enough stock.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        lowStock.forEach { product ->
                            Text(
                                text = "${product.name} - only ${formatQty(product.quantity)} left",
                                fontSize = 14.sp,
                                color = Color.Red
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Stock & Rates",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    products?.forEach { product ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = product.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Stock: ${formatQty(product.quantity)}  |  Rate: ${product.price}",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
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
