package com.example.appdevelopment.repo

import com.example.appdevelopment.model.CustomerModel

interface CustomerRepo {
    fun addCustomer(model: CustomerModel, callback: (Boolean, String) -> Unit)
    fun updateCustomer(id: String, model: CustomerModel, callback: (Boolean, String) -> Unit)
    fun deleteCustomer(id: String, callback: (Boolean, String) -> Unit)
    fun getAllCustomer(callback: (Boolean, String, List<CustomerModel>?) -> Unit)
}
