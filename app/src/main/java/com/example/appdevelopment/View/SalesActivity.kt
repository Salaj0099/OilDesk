package com.example.appdevelopment.View

import android.app.Activity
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.appdevelopment.model.SaleModel
import com.example.appdevelopment.model.formatQty
import com.example.appdevelopment.repo.SaleRepoImpl
import com.example.appdevelopment.viewmodel.SaleViewModel
import com.google.firebase.auth.FirebaseAuth

class SalesActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            SalesScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesScreen() {
    val context = LocalContext.current
    val viewModel = remember { SaleViewModel(SaleRepoImpl()) }
    val sales by viewModel.allSales.observeAsState(emptyList())

    var saleToDelete by remember { mutableStateOf<SaleModel?>(null) }
    var saleToEdit by remember { mutableStateOf<SaleModel?>(null) }

    var editCustomer by remember { mutableStateOf("") }
    var editQuantity by remember { mutableStateOf("") }
    var editStatus by remember { mutableStateOf("Paid") }
    var isUpdating by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.getAllSale()
    }

    LaunchedEffect(saleToEdit) {
        saleToEdit?.let {
            editCustomer = it.customerName
            editQuantity = it.quantity.toString()
            editStatus = it.paymentStatus
        }
    }

    // Delete confirmation dialog
    saleToDelete?.let { sale ->
        AlertDialog(
            onDismissRequest = { saleToDelete = null },
            title = { Text("Delete Sale") },
            text = { Text("Delete this sale of ${sale.productName}? The stock will increase by ${sale.quantity}.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSale(sale.id) { success, message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                    saleToDelete = null
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { saleToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit bottom sheet
    if (saleToEdit != null) {
        ModalBottomSheet(
            onDismissRequest = { saleToEdit = null },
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
                    text = "Edit Sale (${saleToEdit!!.productName})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = editCustomer,
                    onValueChange = { editCustomer = it },
                    label = { Text("Customer Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = editQuantity,
                    onValueChange = { editQuantity = it },
                    label = { Text("Quantity (Lit)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Text(
                    text = "Rate: ${saleToEdit!!.price} (rate from when this sale was created)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Payment Status")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = editStatus == "Paid",
                        onClick = { editStatus = "Paid" }
                    )
                    Text("Paid")
                    Spacer(modifier = Modifier.width(16.dp))
                    RadioButton(
                        selected = editStatus == "Credit",
                        onClick = { editStatus = "Credit" }
                    )
                    Text("Credit")
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        when {
                            editCustomer.isBlank() -> Toast.makeText(context, "Enter customer name", Toast.LENGTH_SHORT).show()
                            editQuantity.toIntOrNull() == null || editQuantity.toInt() <= 0 -> Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                            else -> {
                                isUpdating = true
                                val updated = SaleModel(
                                    id = saleToEdit!!.id,
                                    productId = saleToEdit!!.productId,
                                    productName = saleToEdit!!.productName,
                                    customerName = editCustomer.trim(),
                                    quantity = editQuantity.toInt(),
                                    price = saleToEdit!!.price,
                                    paymentStatus = editStatus,
                                    date = saleToEdit!!.date
                                )
                                viewModel.updateSale(updated.id, updated) { success, message ->
                                    isUpdating = false
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    if (success) saleToEdit = null
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUpdating
                ) {
                    Text("Update Sale")
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Sales") },
                actions = { ProfileMenu() }
            )
        },
        bottomBar = { BottomNavBar("sales") },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                context.startActivity(Intent(context, AddSaleActivity::class.java))
            }) {
                Text("Add", fontSize = 14.sp)
            }
        }
    ) { paddingValues ->
        when {
            sales == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            sales!!.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No sales yet. Tap Add to record one.")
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
                    item {
                        Text(
                            text = "Recent Sales",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    // newest sale first, push keys are already in time order
                    items(sales!!.reversed()) { sale ->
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
                                    text = sale.productName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Customer: ${sale.customerName}",
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Qty: ${formatQty(sale.quantity)}  |  Rate: ${sale.price}  |  Total: ${sale.quantity * sale.price}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Status: ${sale.paymentStatus}",
                                    fontSize = 13.sp,
                                    color = if (sale.paymentStatus == "Credit") Color.Red else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Date: ${sale.date}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { saleToEdit = sale }) {
                                        Text("Edit", color = MaterialTheme.colorScheme.primary)
                                    }
                                    TextButton(onClick = { saleToDelete = sale }) {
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
