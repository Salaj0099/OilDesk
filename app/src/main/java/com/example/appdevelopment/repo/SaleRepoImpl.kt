package com.example.appdevelopment.repo

import com.example.appdevelopment.model.CustomerModel
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.model.SaleModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SaleRepoImpl : SaleRepo {
    private val database = FirebaseDatabase.getInstance()
    private val ref = database.getReference("sales")
    private val productRef = database.getReference("products")
    private val customerRef = database.getReference("customers")

    // creates a customer record for this name if one does not exist already
    private fun addCustomerIfNew(name: String) {
        customerRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (child in snapshot.children) {
                    val customer = child.getValue(CustomerModel::class.java)
                    if (customer != null && customer.name.trim().equals(name.trim(), ignoreCase = true)) {
                        return
                    }
                }
                val id = customerRef.push().key.toString()
                customerRef.child(id).setValue(CustomerModel(id = id, name = name.trim()))
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // reads the product once so we can adjust its stock
    private fun getProduct(productId: String, callback: (ProductModel?) -> Unit) {
        productRef.child(productId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    callback(snapshot.getValue(ProductModel::class.java))
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(null)
                }
            })
    }

    private fun setStock(productId: String, newQuantity: Int) {
        productRef.child(productId).child("quantity").setValue(newQuantity)
    }

    override fun addSale(
        model: SaleModel,
        callback: (Boolean, String) -> Unit
    ) {
        getProduct(model.productId) { product ->
            if (product == null) {
                callback(false, "Product not found")
                return@getProduct
            }
            if (product.quantity < model.quantity) {
                callback(false, "Not enough stock, only ${product.quantity} available")
                return@getProduct
            }
            val id = ref.push().key.toString()
            model.id = id
            ref.child(id).setValue(model).addOnCompleteListener {
                if (it.isSuccessful) {
                    setStock(model.productId, product.quantity - model.quantity)
                    addCustomerIfNew(model.customerName)
                    callback(true, "Sale added, stock decreased")
                } else {
                    callback(false, "${it.exception?.message}")
                }
            }
        }
    }

    override fun updateSale(
        id: String,
        model: SaleModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val oldSale = snapshot.getValue(SaleModel::class.java)
                if (oldSale == null) {
                    callback(false, "Sale not found")
                    return
                }
                getProduct(model.productId) { product ->
                    if (product == null) {
                        callback(false, "Product not found")
                        return@getProduct
                    }
                    val newStock = product.quantity - (model.quantity - oldSale.quantity)
                    if (newStock < 0) {
                        callback(false, "Not enough stock for this quantity")
                        return@getProduct
                    }
                    ref.child(id).updateChildren(model.toMap()).addOnCompleteListener {
                        if (it.isSuccessful) {
                            setStock(model.productId, newStock)
                            addCustomerIfNew(model.customerName)
                            callback(true, "Sale updated successfully")
                        } else {
                            callback(false, "${it.exception?.message}")
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message)
            }
        })
    }

    override fun deleteSale(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val sale = snapshot.getValue(SaleModel::class.java)
                if (sale == null) {
                    callback(false, "Sale not found")
                    return
                }
                getProduct(sale.productId) { product ->
                    ref.child(id).removeValue().addOnCompleteListener {
                        if (it.isSuccessful) {
                            if (product != null) {
                                setStock(sale.productId, product.quantity + sale.quantity)
                            }
                            callback(true, "Sale deleted, stock restored")
                        } else {
                            callback(false, "${it.exception?.message}")
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message)
            }
        })
    }

    override fun getAllSale(callback: (Boolean, String, List<SaleModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allSales = mutableListOf<SaleModel>()
                    for (child in snapshot.children) {
                        val data = child.getValue(SaleModel::class.java)
                        if (data != null) allSales.add(data)
                    }
                    callback(true, "Sales fetched", allSales)
                } else {
                    callback(true, "No sales found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }
}
