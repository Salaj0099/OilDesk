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
import com.example.appdevelopment.model.PurchaseModel
import com.example.appdevelopment.repo.PurchaseRepoImpl
import com.example.appdevelopment.viewmodel.PurchaseViewModel

class PurchasesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PurchasesScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchasesScreen() {
    val context = LocalContext.current
    val viewModel = remember { PurchaseViewModel(PurchaseRepoImpl()) }
    val purchases by viewModel.allPurchases.observeAsState(emptyList())

    var purchaseToDelete by remember { mutableStateOf<PurchaseModel?>(null) }
    var purchaseToEdit by remember { mutableStateOf<PurchaseModel?>(null) }

    var editSupplier by remember { mutableStateOf("") }
    var editQuantity by remember { mutableStateOf("") }
    var editPrice by remember { mutableStateOf("") }
    var isUpdating by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.getAllPurchase()
    }

    LaunchedEffect(purchaseToEdit) {
        purchaseToEdit?.let {
            editSupplier = it.supplierName
            editQuantity = it.quantity.toString()
            editPrice = it.price.toString()
        }
    }

    // Delete confirmation dialog
    purchaseToDelete?.let { purchase ->
        AlertDialog(
            onDismissRequest = { purchaseToDelete = null },
            title = { Text("Delete Purchase") },
            text = { Text("Delete this purchase of ${purchase.productName}? The stock will decrease by ${purchase.quantity}.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePurchase(purchase.id) { success, message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                    purchaseToDelete = null
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { purchaseToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit bottom sheet
    if (purchaseToEdit != null) {
        ModalBottomSheet(
            onDismissRequest = { purchaseToEdit = null },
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
                    text = "Edit Purchase (${purchaseToEdit!!.productName})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = editSupplier,
                    onValueChange = { editSupplier = it },
                    label = { Text("Supplier Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = editQuantity,
                    onValueChange = { editQuantity = it },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                OutlinedTextField(
                    value = editPrice,
                    onValueChange = { editPrice = it },
                    label = { Text("Price per Unit") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        when {
                            editSupplier.isBlank() -> Toast.makeText(context, "Enter supplier name", Toast.LENGTH_SHORT).show()
                            editQuantity.toIntOrNull() == null || editQuantity.toInt() <= 0 -> Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                            editPrice.toDoubleOrNull() == null -> Toast.makeText(context, "Enter a valid price", Toast.LENGTH_SHORT).show()
                            else -> {
                                isUpdating = true
                                val updated = PurchaseModel(
                                    id = purchaseToEdit!!.id,
                                    productId = purchaseToEdit!!.productId,
                                    productName = purchaseToEdit!!.productName,
                                    supplierName = editSupplier.trim(),
                                    quantity = editQuantity.toInt(),
                                    price = editPrice.toDouble(),
                                    date = purchaseToEdit!!.date
                                )
                                viewModel.updatePurchase(updated.id, updated) { success, message ->
                                    isUpdating = false
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    if (success) purchaseToEdit = null
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUpdating
                ) {
                    Text("Update Purchase")
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Purchases") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                context.startActivity(Intent(context, AddPurchaseActivity::class.java))
            }) {
                Text("Add", fontSize = 14.sp)
            }
        }
    ) { paddingValues ->
        when {
            purchases == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            purchases!!.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No purchases yet. Tap Add to record one.")
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    items(purchases!!) { purchase ->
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
                                    text = purchase.productName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Supplier: ${purchase.supplierName}",
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Qty: ${purchase.quantity}  |  Total: ${purchase.quantity * purchase.price}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Date: ${purchase.date}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { purchaseToEdit = purchase }) {
                                        Text("Edit", color = MaterialTheme.colorScheme.primary)
                                    }
                                    TextButton(onClick = { purchaseToDelete = purchase }) {
                                        Text("Delete", color = Color.Red)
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
