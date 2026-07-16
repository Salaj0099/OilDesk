package com.example.appdevelopment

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
import com.example.appdevelopment.View.AddProductActivity
import com.example.appdevelopment.View.CustomersActivity
import com.example.appdevelopment.View.PurchasesActivity
import com.example.appdevelopment.View.SalesActivity
import com.example.appdevelopment.View.SuppliersActivity
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.repo.ProductRepoImpl
import com.example.appdevelopment.viewmodel.ProductViewModel

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    val products by viewModel.allProducts.observeAsState(emptyList())

    var productToDelete by remember { mutableStateOf<ProductModel?>(null) }
    var productToEdit by remember { mutableStateOf<ProductModel?>(null) }

    var editName by remember { mutableStateOf("") }
    var editPrice by remember { mutableStateOf("") }
    var editQuantity by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }
    var isUpdating by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.getAllProduct()
    }

    LaunchedEffect(productToEdit) {
        productToEdit?.let {
            editName = it.name
            editPrice = it.price.toString()
            editQuantity = it.quantity.toString()
            editDescription = it.description
        }
    }

    // Delete confirmation dialog
    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Delete Product") },
            text = { Text("Are you sure you want to delete \"${product.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteProduct(product.id) { success, message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                    productToDelete = null
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit bottom sheet
    if (productToEdit != null) {
        ModalBottomSheet(
            onDismissRequest = { productToEdit = null },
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
                    text = "Edit Product",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Product Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = editPrice,
                    onValueChange = { editPrice = it },
                    label = { Text("Price") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                OutlinedTextField(
                    value = editQuantity,
                    onValueChange = { editQuantity = it },
                    label = { Text("Stock Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = editDescription,
                    onValueChange = { editDescription = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        when {
                            editName.isBlank() -> Toast.makeText(context, "Enter product name", Toast.LENGTH_SHORT).show()
                            editPrice.isBlank() -> Toast.makeText(context, "Enter price", Toast.LENGTH_SHORT).show()
                            editPrice.toDoubleOrNull() == null -> Toast.makeText(context, "Enter a valid price", Toast.LENGTH_SHORT).show()
                            editQuantity.isBlank() -> Toast.makeText(context, "Enter stock quantity", Toast.LENGTH_SHORT).show()
                            editQuantity.toIntOrNull() == null || editQuantity.toInt() < 0 -> Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                            editDescription.isBlank() -> Toast.makeText(context, "Enter description", Toast.LENGTH_SHORT).show()
                            else -> {
                                isUpdating = true
                                val updated = ProductModel(
                                    id = productToEdit!!.id,
                                    name = editName.trim(),
                                    price = editPrice.toDouble(),
                                    quantity = editQuantity.toInt(),
                                    description = editDescription.trim()
                                )
                                viewModel.updateProduct(updated.id, updated) { success, message ->
                                    isUpdating = false
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    if (success) productToEdit = null
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUpdating
                ) {
                    if (isUpdating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Update Product")
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Dashboard") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                context.startActivity(Intent(context, AddProductActivity::class.java))
            }) {
                Text("Add", fontSize = 14.sp)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, SalesActivity::class.java)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Sales")
                }
                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, PurchasesActivity::class.java)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Purchases")
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, CustomersActivity::class.java)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Customers")
                }
                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, SuppliersActivity::class.java)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Suppliers")
                }
            }
            Text(
                text = "Available Stock",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            )
            when {
                products == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                products!!.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No products yet. Tap Add to create one.")
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(products!!) { product ->
                            ProductCard(
                                product = product,
                                onEditClick = { productToEdit = product },
                                onDeleteClick = { productToDelete = product }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductModel,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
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
                text = "Price: ${product.price}",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (product.quantity > 0) "In Stock: ${product.quantity}" else "Out of Stock",
                fontSize = 14.sp,
                color = if (product.quantity > 0) MaterialTheme.colorScheme.onSurface else Color.Red
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = product.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEditClick) {
                    Text("Edit", color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = onDeleteClick) {
                    Text("Delete", color = Color.Red)
                }
            }
        }
    }
}