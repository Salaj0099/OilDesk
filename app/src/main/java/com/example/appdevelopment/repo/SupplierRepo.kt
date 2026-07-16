package com.example.appdevelopment.repo

import com.example.appdevelopment.model.SupplierModel

interface SupplierRepo {
    fun addSupplier(model: SupplierModel, callback: (Boolean, String) -> Unit)
    fun updateSupplier(id: String, model: SupplierModel, callback: (Boolean, String) -> Unit)
    fun deleteSupplier(id: String, callback: (Boolean, String) -> Unit)
    fun getAllSupplier(callback: (Boolean, String, List<SupplierModel>?) -> Unit)
}
