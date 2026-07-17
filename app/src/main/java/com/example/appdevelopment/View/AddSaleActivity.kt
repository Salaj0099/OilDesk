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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appdevelopment.LoginActivity
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.model.SaleModel
import com.example.appdevelopment.model.formatQty
import com.example.appdevelopment.repo.ProductRepoImpl
import com.example.appdevelopment.repo.SaleRepoImpl
import com.example.appdevelopment.viewmodel.ProductViewModel
import com.example.appdevelopment.viewmodel.SaleViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddSaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            AddSaleScreen(onSuccess = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSaleScreen(onSuccess: () -> Unit) {
    val context = LocalContext.current
    val activity = context as Activity
    val viewModel = remember { SaleViewModel(SaleRepoImpl()) }
    val productViewModel = remember { ProductViewModel(ProductRepoImpl()) }
    val products by productViewModel.allProducts.observeAsState(emptyList())

    var selectedProduct by remember { mutableStateOf<ProductModel?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var customerName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var paymentStatus by remember { mutableStateOf("Paid") }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        productViewModel.getAllProduct()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Sale") },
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
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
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
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer Name") },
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
                Text(
                    text = if (product.price > 0) "Rate: ${product.price} per unit (from Rates page)"
                    else "Rate not set yet. Please set it on the Rates page first.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text("Payment Status")
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = paymentStatus == "Paid",
                    onClick = { paymentStatus = "Paid" }
                )
                Text("Paid")
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(
                    selected = paymentStatus == "Credit",
                    onClick = { paymentStatus = "Credit" }
                )
                Text("Credit")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    when {
                        selectedProduct == null -> Toast.makeText(context, "Select a product", Toast.LENGTH_SHORT).show()
                        selectedProduct!!.price <= 0 -> Toast.makeText(context, "Set the rate for ${selectedProduct!!.name} first", Toast.LENGTH_SHORT).show()
                        customerName.isBlank() -> Toast.makeText(context, "Enter customer name", Toast.LENGTH_SHORT).show()
                        quantity.toIntOrNull() == null || quantity.toInt() <= 0 -> Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                        quantity.toInt() > selectedProduct!!.quantity -> Toast.makeText(context, "Only ${formatQty(selectedProduct!!.quantity)} in stock", Toast.LENGTH_SHORT).show()
                        else -> {
                            isLoading = true
                            val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                            val sale = SaleModel(
                                productId = selectedProduct!!.id,
                                productName = selectedProduct!!.name,
                                customerName = customerName.trim(),
                                quantity = quantity.toInt(),
                                price = selectedProduct!!.price,
                                paymentStatus = paymentStatus,
                                date = date
                            )
                            viewModel.addSale(sale) { success, message ->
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
                    Text("Add Sale")
                }
            }
        }
    }
}
