package com.example.appdevelopment.View

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appdevelopment.LoginActivity
import com.example.appdevelopment.model.LOW_STOCK_LIMIT
import com.example.appdevelopment.model.NOC_DEALER_MARGIN_RS
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.model.PurchaseModel
import com.example.appdevelopment.model.formatQty
import com.example.appdevelopment.model.formatRs
import com.example.appdevelopment.repo.ProductRepoImpl
import com.example.appdevelopment.repo.PurchaseRepoImpl
import com.example.appdevelopment.viewmodel.ProductViewModel
import com.example.appdevelopment.viewmodel.PurchaseViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            StockScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen() {
    val context = LocalContext.current
    val viewModel = remember { ProductViewModel(ProductRepoImpl()) }
    val purchaseViewModel = remember { PurchaseViewModel(PurchaseRepoImpl()) }
    val products by viewModel.allProducts.observeAsState(emptyList())

    var productToEdit by remember { mutableStateOf<ProductModel?>(null) }
    var addQuantity by remember { mutableStateOf("") }
    var stockSource by remember { mutableStateOf("") }
    var isUpdating by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.getAllProduct()
    }

    LaunchedEffect(productToEdit) {
        if (productToEdit != null) {
            addQuantity = ""
            stockSource = ""
        }
    }

    // Add stock bottom sheet
    if (productToEdit != null) {
        val product = productToEdit!!
        val amount = addQuantity.toIntOrNull()

        ModalBottomSheet(
            onDismissRequest = { if (!isUpdating) productToEdit = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Stock (${product.name})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = "Current stock: ${formatQty(product.quantity)}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = addQuantity,
                    onValueChange = { addQuantity = it },
                    label = { Text("Quantity to Add (Lit)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                if (amount != null && amount > 0) {
                    Text(
                        text = "New total: ${formatQty(product.quantity + amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text("Stock Source")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = stockSource == "NOC",
                        onClick = { stockSource = "NOC" }
                    )
                    Text("NOC")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = stockSource == "Other",
                        onClick = { stockSource = "Other" }
                    )
                    Text("Other")
                }

                if (stockSource == "NOC") {
                    if (product.price > 0) {
                        val purchaseRate = product.price - NOC_DEALER_MARGIN_RS
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Selling rate: ${formatRs(product.price)} per Lit",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "NOC purchase rate: ${formatRs(purchaseRate)} per Lit (Rs 5 dealer margin)",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (amount != null && amount > 0) {
                                Text(
                                    text = "Purchase total: ${formatRs(amount * purchaseRate)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = "This will also be saved in Purchase Records.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Selling rate is not set for ${product.name}. Set it on the Rates page before adding NOC stock.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        when {
                            amount == null || amount <= 0 -> Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                            stockSource == "NOC" && product.price <= 0 -> Toast.makeText(context, "Set the rate for ${product.name} first on the Rates page", Toast.LENGTH_SHORT).show()
                            stockSource == "NOC" && product.price - NOC_DEALER_MARGIN_RS <= 0 -> Toast.makeText(context, "Selling rate is too low for a NOC purchase", Toast.LENGTH_SHORT).show()
                            else -> {
                                isUpdating = true
                                if (stockSource == "NOC") {
                                    // NOC stock always comes in as a purchase, Rs 5 below the selling rate
                                    val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                                    val purchase = PurchaseModel(
                                        productId = product.id,
                                        productName = product.name,
                                        supplierName = "Nepal Oil Corporation (NOC)",
                                        quantity = amount,
                                        price = product.price - NOC_DEALER_MARGIN_RS,
                                        sellingRate = product.price,
                                        billNo = "",
                                        date = date
                                    )
                                    purchaseViewModel.addPurchase(purchase) { success, message ->
                                        isUpdating = false
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        if (success) productToEdit = null
                                    }
                                } else {
                                    viewModel.addStock(product.id, amount) { success, message ->
                                        isUpdating = false
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        if (success) productToEdit = null
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = stockSource.isNotBlank() && !isUpdating
                ) {
                    if (isUpdating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Add Stock")
                    }
                }

                if (stockSource.isBlank()) {
                    Text(
                        text = "Select where the stock came from to continue.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Inventory") },
                actions = { ProfileMenu() }
            )
        },
        bottomBar = { BottomNavBar("inventory") }
    ) { paddingValues ->
        when {
            products == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            products!!.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Loading products...")
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
                ) {
                    items(products!!) { product ->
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
                                    text = product.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rate: ${product.price}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = when {
                                        product.quantity <= 0 -> "Out of Stock"
                                        product.quantity <= LOW_STOCK_LIMIT -> "In Stock: ${formatQty(product.quantity)} (Low)"
                                        else -> "In Stock: ${formatQty(product.quantity)}"
                                    },
                                    fontSize = 14.sp,
                                    color = if (product.quantity <= LOW_STOCK_LIMIT) Color.Red else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { productToEdit = product }) {
                                        Text("Add Stock", color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
