package com.example.appdevelopment.repo

import com.example.appdevelopment.model.CustomerModel
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class CustomerRepoImpl : CustomerRepo {
    private val database = FirebaseDatabase.getInstance()
    private val ref = database.getReference("customers")

    override fun addCustomer(
        model: CustomerModel,
        callback: (Boolean, String) -> Unit
    ) {
        val id = ref.push().key.toString()
        model.id = id
        ref.child(id).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Customer added successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun updateCustomer(
        id: String,
        model: CustomerModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).updateChildren(model.toMap()).addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Customer updated successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun deleteCustomer(
        id: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) {
                callback(true, "Customer deleted successfully")
            } else {
                callback(false, "${it.exception?.message}")
            }
        }
    }

    override fun getAllCustomer(callback: (Boolean, String, List<CustomerModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val allCustomers = mutableListOf<CustomerModel>()
                    for (child in snapshot.children) {
                        val data = child.getValue(CustomerModel::class.java)
                        if (data != null) allCustomers.add(data)
                    }
                    callback(true, "Customers fetched", allCustomers)
                } else {
                    callback(true, "No customers found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, emptyList())
            }
        })
    }
}
