package com.example.appdevelopment.View

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.model.PurchaseModel
import com.example.appdevelopment.repo.ProductRepoImpl
import com.example.appdevelopment.repo.PurchaseRepoImpl
import com.example.appdevelopment.viewmodel.ProductViewModel
import com.example.appdevelopment.viewmodel.PurchaseViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddPurchaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    val viewModel = remember { PurchaseViewModel(PurchaseRepoImpl()) }
    val productViewModel = remember { ProductViewModel(ProductRepoImpl()) }
    val products by productViewModel.allProducts.observeAsState(emptyList())

    var selectedProduct by remember { mutableStateOf<ProductModel?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var supplierName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        productViewModel.getAllProduct()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Add Purchase") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                            text = { Text("${product.name} (Stock: ${product.quantity})") },
                            onClick = {
                                selectedProduct = product
                                if (price.isBlank()) price = product.price.toString()
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = supplierName,
                onValueChange = { supplierName = it },
                label = { Text("Supplier Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Quantity") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price per Unit") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    when {
                        selectedProduct == null -> Toast.makeText(context, "Select a product", Toast.LENGTH_SHORT).show()
                        supplierName.isBlank() -> Toast.makeText(context, "Enter supplier name", Toast.LENGTH_SHORT).show()
                        quantity.toIntOrNull() == null || quantity.toInt() <= 0 -> Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                        price.toDoubleOrNull() == null -> Toast.makeText(context, "Enter a valid price", Toast.LENGTH_SHORT).show()
                        else -> {
                            isLoading = true
                            val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                            val purchase = PurchaseModel(
                                productId = selectedProduct!!.id,
                                productName = selectedProduct!!.name,
                                supplierName = supplierName.trim(),
                                quantity = quantity.toInt(),
                                price = price.toDouble(),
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
