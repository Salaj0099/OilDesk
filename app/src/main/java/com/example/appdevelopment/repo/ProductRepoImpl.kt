package com.example.appdevelopment.repo

import com.example.appdevelopment.model.ProductModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener

class ProductRepoImpl : ProductRepo {
    private val database = FirebaseDatabase.getInstance()
    private val ref = database.getReference("products")

    override fun addProduct(
        model: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        val id = ref.push().key.toString()
        model.id = id
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Product added successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun updateProduct(
        id: String,
        model: ProductModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(model.id).updateChildren(model.toMap()).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Product updated successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun deleteProduct(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Product deleted successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun getAllProduct(callback: (Boolean, String, List<ProductModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allProducts = mutableListOf<ProductModel>()
                    for (child in snapshot.children) {
                        val data = child.getValue(ProductModel::class.java)
                        if (data != null) allProducts.add(data)
                    }
                    callback(true, "Products fetched", allProducts)
                } else {
                    callback(true, "No products found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }

    // the app only sells these three products, create them if missing
    override fun setupDefaultProducts() {
        val defaults = listOf(
            ProductModel(id = "petrol", name = "Petrol", description = "Petrol fuel"),
            ProductModel(id = "diesel", name = "Diesel", description = "Diesel fuel"),
            ProductModel(id = "kerosene", name = "Kerosene", description = "Kerosene oil"),
        )
        for (product in defaults) {
            ref.child(product.id).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        ref.child(product.id).setValue(product)
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    override fun updateRate(
        id: String,
        rate: Double,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).child("price").setValue(rate).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Rate updated successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    // adds to the current stock using a transaction so two updates cannot overwrite each other
    override fun addStock(
        id: String,
        amount: Int,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).child("quantity").runTransaction(object : Transaction.Handler {
            override fun doTransaction(currentData: MutableData): Transaction.Result {
                val current = currentData.getValue(Int::class.java) ?: 0
                currentData.value = current + amount
                return Transaction.success(currentData)
            }

            override fun onComplete(
                error: DatabaseError?,
                committed: Boolean,
                snapshot: DataSnapshot?
            ) {
                if (error == null && committed) {
                    callback(true, "Stock updated successfully")
                } else {
                    callback(false, error?.message ?: "Could not update stock")
                }
            }
        })
    }

    override fun getProductByID(
        id: String,
        callback: (Boolean, String, ProductModel?) -> Unit
    ) {
        ref.child(id).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val product = snapshot.getValue(ProductModel::class.java)
                    product?.let {
                        callback(true, "Product fetched", it)
                    } ?: callback(false, "Product not found", null)
                } else {
                    callback(false, "Product not found", null)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }
}