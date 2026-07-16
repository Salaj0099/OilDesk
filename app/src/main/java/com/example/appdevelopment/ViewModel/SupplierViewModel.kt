package com.example.appdevelopment.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appdevelopment.model.SupplierModel
import com.example.appdevelopment.repo.SupplierRepo

class SupplierViewModel(val repo: SupplierRepo) : ViewModel() {

    private val _allSuppliers = MutableLiveData<List<SupplierModel>?>()
    val allSuppliers: MutableLiveData<List<SupplierModel>?> get() = _allSuppliers

    fun addSupplier(model: SupplierModel, callback: (Boolean, String) -> Unit) {
        repo.addSupplier(model, callback)
    }

    fun updateSupplier(id: String, model: SupplierModel, callback: (Boolean, String) -> Unit) {
        repo.updateSupplier(id, model, callback)
    }

    fun deleteSupplier(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteSupplier(id, callback)
    }

    fun getAllSupplier() {
        repo.getAllSupplier { success, _, suppliers ->
            _allSuppliers.value = if (success) suppliers else emptyList()
        }
    }
}
