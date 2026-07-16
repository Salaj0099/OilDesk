package com.example.appdevelopment.repo

import com.example.appdevelopment.model.SupplierModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class SupplierRepoImpl : SupplierRepo {
    private val database = FirebaseDatabase.getInstance()
    private val ref = database.getReference("suppliers")

    override fun addSupplier(
        model: SupplierModel,
        callback: (Boolean, String) -> Unit
    ) {
        val id = ref.push().key.toString()
        model.id = id
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Supplier added successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun updateSupplier(
        id: String,
        model: SupplierModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).updateChildren(model.toMap()).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Supplier updated successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun deleteSupplier(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Supplier deleted successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun getAllSupplier(callback: (Boolean, String, List<SupplierModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allSuppliers = mutableListOf<SupplierModel>()
                    for (child in snapshot.children) {
                        val data = child.getValue(SupplierModel::class.java)
                        if (data != null) allSuppliers.add(data)
                    }
                    callback(true, "Suppliers fetched", allSuppliers)
                } else {
                    callback(true, "No suppliers found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }
}
