package com.example.appdevelopment.View

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.appdevelopment.model.SupplierModel
import com.example.appdevelopment.repo.SupplierRepoImpl
import com.example.appdevelopment.viewmodel.SupplierViewModel

class SuppliersActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SuppliersScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuppliersScreen() {
    val context = LocalContext.current
    val viewModel = remember { SupplierViewModel(SupplierRepoImpl()) }
    val suppliers by viewModel.allSuppliers.observeAsState(emptyList())

    var showSheet by remember { mutableStateOf(false) }
    var supplierToEdit by remember { mutableStateOf<SupplierModel?>(null) }
    var supplierToDelete by remember { mutableStateOf<SupplierModel?>(null) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(Unit) {
        viewModel.getAllSupplier()
    }

    // Delete confirmation dialog
    supplierToDelete?.let { supplier ->
        AlertDialog(
            onDismissRequest = { supplierToDelete = null },
            title = { Text("Delete Supplier") },
            text = { Text("Are you sure you want to delete \"${supplier.name}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteSupplier(supplier.id) { success, message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                    supplierToDelete = null
                }) {
                    Text("Delete", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { supplierToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add / Edit bottom sheet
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
                    text = if (supplierToEdit == null) "Add Supplier" else "Edit Supplier",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Supplier Name") },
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
                            name.isBlank() -> Toast.makeText(context, "Enter supplier name", Toast.LENGTH_SHORT).show()
                            phone.isBlank() -> Toast.makeText(context, "Enter phone number", Toast.LENGTH_SHORT).show()
                            else -> {
                                isSaving = true
                                val model = SupplierModel(
                                    id = supplierToEdit?.id ?: "",
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    address = address.trim()
                                )
                                if (supplierToEdit == null) {
                                    viewModel.addSupplier(model) { success, message ->
                                        isSaving = false
                                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                        if (success) showSheet = false
                                    }
                                } else {
                                    viewModel.updateSupplier(model.id, model) { success, message ->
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
                    Text(if (supplierToEdit == null) "Add Supplier" else "Update Supplier")
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Suppliers") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                supplierToEdit = null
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
            suppliers == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            suppliers!!.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No suppliers yet. Tap Add to create one.")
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
                    items(suppliers!!) { supplier ->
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
                                    text = supplier.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Phone: ${supplier.phone}",
                                    fontSize = 14.sp
                                )
                                if (supplier.address.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Address: ${supplier.address}",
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
                                        supplierToEdit = supplier
                                        name = supplier.name
                                        phone = supplier.phone
                                        address = supplier.address
                                        showSheet = true
                                    }) {
                                        Text("Edit", color = MaterialTheme.colorScheme.primary)
                                    }
                                    TextButton(onClick = { supplierToDelete = supplier }) {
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
