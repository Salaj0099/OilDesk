package com.example.appdevelopment.View

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appdevelopment.LoginActivity
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.model.NOC_DEALER_MARGIN_RS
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

class AddPurchaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            AddPurchaseScreen(onSuccess = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPurchaseScreen(onSuccess: () -> Unit) {
    val context = LocalContext.current
    val activity = context as Activity
    val viewModel = remember { PurchaseViewModel(PurchaseRepoImpl()) }
    val productViewModel = remember { ProductViewModel(ProductRepoImpl()) }
    val products by productViewModel.allProducts.observeAsState(emptyList())

    var selectedProduct by remember { mutableStateOf<ProductModel?>(null) }
    var expanded by remember { mutableStateOf(false) }
    // the store only buys from Nepal Oil Corporation
    val supplierName = "Nepal Oil Corporation (NOC)"
    var quantity by remember { mutableStateOf("") }
    var billNo by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        productViewModel.getAllProduct()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Purchase") },
                navigationIcon = {
                    IconButton(onClick = { activity.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = { ProfileMenu() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = selectedProduct?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Product") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    products?.forEach { product ->
                        DropdownMenuItem(
                            text = { Text("${product.name} (Stock: ${formatQty(product.quantity)})") },
                            onClick = {
                                selectedProduct = product
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = supplierName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Supplier") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = billNo,
                onValueChange = { billNo = it },
                label = { Text("Bill / Invoice No (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Quantity (Lit)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            selectedProduct?.let { product ->
                if (product.price > 0) {
                    Text(
                        text = "Selling rate: ${formatRs(product.price)} per Lit\nNOC purchase rate: ${formatRs(product.price - NOC_DEALER_MARGIN_RS)} per Lit (Rs 5 dealer margin)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Rate not set yet. Please set it on the Rates page first.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    when {
                        selectedProduct == null -> Toast.makeText(context, "Select a product", Toast.LENGTH_SHORT).show()
                        selectedProduct!!.price <= 0 -> Toast.makeText(context, "Set the rate for ${selectedProduct!!.name} first", Toast.LENGTH_SHORT).show()
                        selectedProduct!!.price - NOC_DEALER_MARGIN_RS <= 0 -> Toast.makeText(context, "Selling rate is too low for a NOC purchase", Toast.LENGTH_SHORT).show()
                        quantity.toIntOrNull() == null || quantity.toInt() <= 0 -> Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                        else -> {
                            isLoading = true
                            val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                            val purchase = PurchaseModel(
                                productId = selectedProduct!!.id,
                                productName = selectedProduct!!.name,
                                supplierName = supplierName,
                                quantity = quantity.toInt(),
                                price = selectedProduct!!.price - NOC_DEALER_MARGIN_RS,
                                sellingRate = selectedProduct!!.price,
                                billNo = billNo.trim(),
                                date = date
                            )
                            viewModel.addPurchase(purchase) { success, message ->
                                isLoading = false
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                if (success) onSuccess()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Add Purchase")
                }
            }
        }
    }
}
