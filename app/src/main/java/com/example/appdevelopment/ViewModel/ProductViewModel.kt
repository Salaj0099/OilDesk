package com.example.appdevelopment.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appdevelopment.model.ProductModel
import com.example.appdevelopment.repo.ProductRepo

class ProductViewModel(val repo: ProductRepo) : ViewModel() {

    private val _product = MutableLiveData<ProductModel?>()
    val product: MutableLiveData<ProductModel?> get() = _product

    private val _allProducts = MutableLiveData<List<ProductModel>?>()
    val allProducts: MutableLiveData<List<ProductModel>?> get() = _allProducts

    fun addProduct(model: ProductModel, callback: (Boolean, String) -> Unit) {
        repo.addProduct(model, callback)
    }

    fun updateProduct(id: String, model: ProductModel, callback: (Boolean, String) -> Unit) {
        repo.updateProduct(id, model, callback)
    }

    fun deleteProduct(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteProduct(id, callback)
    }

    fun getAllProduct() {
        repo.getAllProduct { success, _, products ->
            _allProducts.value = if (success) products else emptyList()
        }
    }

    fun setupDefaultProducts() {
        repo.setupDefaultProducts()
    }

    fun updateRate(id: String, rate: Double, callback: (Boolean, String) -> Unit) {
        repo.updateRate(id, rate, callback)
    }

    fun addStock(id: String, amount: Int, callback: (Boolean, String) -> Unit) {
        repo.addStock(id, amount, callback)
    }

    fun getProductByID(id: String) {
        repo.getProductByID(id) { success, _, product ->
            _product.value = if (success) product else null
        }
    }
}