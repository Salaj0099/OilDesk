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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appdevelopment.LoginActivity
import com.example.appdevelopment.model.CustomerModel
import com.example.appdevelopment.repo.CustomerRepoImpl
import com.example.appdevelopment.viewmodel.CustomerViewModel
import com.google.firebase.auth.FirebaseAuth

class CustomersActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            CustomersScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen() {
    val context = LocalContext.current
    val activity = context as Activity
    val viewModel = remember { CustomerViewModel(CustomerRepoImpl()) }
    val customers by viewModel.allCustomers.observeAsState(emptyList())

    var showSheet by remember { mutableStateOf(false) }
    var customerToEdit by remember { mutableStateOf<CustomerModel?>(null) }
    var customerToDelete by remember { mutableStateOf<CustomerModel?>(null) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.getAllCustomer()
    }

    customerToDelete?.let { customer ->
        AlertDialog(
            onDismissRequest = { customerToDelete = null },
            title = { Text("Delete Customer") },
            text = { Text("Are you sure you want to delete \"${customer.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCustomer(customer.id) { success, message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                    customerToDelete = null
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { customerToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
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
                    text = if (customerToEdit == null) "Add Customer" else "Edit Customer",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Customer Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        when {
                            name.isBlank() -> Toast.makeText(context, "Enter customer name", Toast.LENGTH_SHORT).show()
                            phone.isBlank() -> Toast.makeText(context, "Enter phone number", Toast.LENGTH_SHORT).show()
                            else -> {
                                isSaving = true
                                val model = CustomerModel(
                                    id = customerToEdit?.id ?: "",
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    address = address.trim()
                                )
                                if (customerToEdit == null) {
                                    viewModel.addCustomer(model) { success, message ->
                                        isSaving = false
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        if (success) showSheet = false
                                    }
                                } else {
                                    viewModel.updateCustomer(model.id, model) { success, message ->
                                        isSaving = false
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        if (success) showSheet = false
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSaving
                ) {
                    Text(if (customerToEdit == null) "Add Customer" else "Update Customer")
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Customers") },
                navigationIcon = {
                    IconButton(onClick = { activity.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = { ProfileMenu() }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                customerToEdit = null
                name = ""
                phone = ""
                address = ""
                showSheet = true
            }) {
                Text("Add", fontSize = 14.sp)
            }
        }
    ) { paddingValues ->
        when {
            customers == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            customers!!.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No customers yet. Tap Add to create one.")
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
                            text = "Recent Customers",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    items(customers!!.reversed()) { customer ->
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
                                    text = customer.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Phone: ${customer.phone}",
                                    fontSize = 14.sp
                                )
                                if (customer.address.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Address: ${customer.address}",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        val intent = Intent(context, CustomerHistoryActivity::class.java)
                                        intent.putExtra("customerName", customer.name)
                                        context.startActivity(intent)
                                    }) {
                                        Text("History", color = MaterialTheme.colorScheme.primary)
                                    }
                                    TextButton(onClick = {
                                        customerToEdit = customer
                                        name = customer.name
                                        phone = customer.phone
                                        address = customer.address
                                        showSheet = true
                                    }) {
                                        Text("Edit", color = MaterialTheme.colorScheme.primary)
                                    }
                                    TextButton(onClick = { customerToDelete = customer }) {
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
