package com.example.appdevelopment.repo

import com.example.appdevelopment.model.ProductModel

interface ProductRepo {
    fun addProduct(model: ProductModel, callback: (Boolean, String) -> Unit)
    fun updateProduct(id: String, model: ProductModel, callback: (Boolean, String) -> Unit)
    fun deleteProduct(id: String, callback: (Boolean, String) -> Unit)
    fun getAllProduct(callback: (Boolean, String, List<ProductModel>?) -> Unit)
    fun getProductByID(id: String, callback: (Boolean, String, ProductModel?) -> Unit)
    fun setupDefaultProducts()
    fun updateRate(id: String, rate: Double, callback: (Boolean, String) -> Unit)
    fun addStock(id: String, amount: Int, callback: (Boolean, String) -> Unit)
}