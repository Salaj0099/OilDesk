package com.example.appdevelopment.repo

import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.model.PurchaseModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class PurchaseRepoImpl : PurchaseRepo {
    private val database = FirebaseDatabase.getInstance()
    private val ref = database.getReference("purchases")
    private val productRef = database.getReference("products")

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

    override fun addPurchase(
        model: PurchaseModel,
        callback: (Boolean, String) -> Unit
    ) {
        getProduct(model.productId) { product ->
            if (product == null) {
                callback(false, "Product not found")
                return@getProduct
            }
            val id = ref.push().key.toString()
            model.id = id
            model.previousStock = product.quantity
            model.newStock = product.quantity + model.quantity
            ref.child(id).setValue(model).addOnCompleteListener {
                if (it.isSuccessful) {
                    setStock(model.productId, product.quantity + model.quantity)
                    callback(true, "Purchase added, stock increased")
                } else {
                    callback(false, "${it.exception?.message}")
                }
            }
        }
    }

    override fun updatePurchase(
        id: String,
        model: PurchaseModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val oldPurchase = snapshot.getValue(PurchaseModel::class.java)
                if (oldPurchase == null) {
                    callback(false, "Purchase not found")
                    return
                }
                getProduct(model.productId) { product ->
                    if (product == null) {
                        callback(false, "Product not found")
                        return@getProduct
                    }
                    val newStock = product.quantity + (model.quantity - oldPurchase.quantity)
                    if (newStock < 0) {
                        callback(false, "Cannot reduce purchase, stock already used")
                        return@getProduct
                    }
                    ref.child(id).updateChildren(model.toMap()).addOnCompleteListener {
                        if (it.isSuccessful) {
                            setStock(model.productId, newStock)
                            callback(true, "Purchase updated successfully")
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

    override fun deletePurchase(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val purchase = snapshot.getValue(PurchaseModel::class.java)
                if (purchase == null) {
                    callback(false, "Purchase not found")
                    return
                }
                getProduct(purchase.productId) { product ->
                    if (product != null && product.quantity - purchase.quantity < 0) {
                        callback(false, "Cannot delete purchase, stock already used")
                        return@getProduct
                    }
                    ref.child(id).removeValue().addOnCompleteListener {
                        if (it.isSuccessful) {
                            if (product != null) {
                                setStock(purchase.productId, product.quantity - purchase.quantity)
                            }
                            callback(true, "Purchase deleted, stock decreased")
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

    override fun getAllPurchase(callback: (Boolean, String, List<PurchaseModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allPurchases = mutableListOf<PurchaseModel>()
                    for (child in snapshot.children) {
                        val data = child.getValue(PurchaseModel::class.java)
                        if (data != null) allPurchases.add(data)
                    }
                    callback(true, "Purchases fetched", allPurchases)
                } else {
                    callback(true, "No purchases found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }
}
