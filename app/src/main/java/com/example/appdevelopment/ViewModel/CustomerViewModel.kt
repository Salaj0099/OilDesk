package com.example.appdevelopment.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appdevelopment.model.CustomerModel
import com.example.appdevelopment.repo.CustomerRepo

class CustomerViewModel(val repo: CustomerRepo) : ViewModel() {

    private val _allCustomers = MutableLiveData<List<CustomerModel>?>()
    val allCustomers: MutableLiveData<List<CustomerModel>?> get() = _allCustomers

    fun addCustomer(model: CustomerModel, callback: (Boolean, String) -> Unit) {
        repo.addCustomer(model, callback)
    }

    fun updateCustomer(id: String, model: CustomerModel, callback: (Boolean, String) -> Unit) {
        repo.updateCustomer(id, model, callback)
    }

    fun deleteCustomer(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteCustomer(id, callback)
    }

    fun getAllCustomer() {
        repo.getAllCustomer { success, _, customers ->
            _allCustomers.value = if (success) customers else emptyList()
        }
    }
}
