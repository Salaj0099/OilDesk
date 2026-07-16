package com.example.appdevelopment.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appdevelopment.model.SaleModel
import com.example.appdevelopment.repo.SaleRepo

class SaleViewModel(val repo: SaleRepo) : ViewModel() {

    private val _allSales = MutableLiveData<List<SaleModel>?>()
    val allSales: MutableLiveData<List<SaleModel>?> get() = _allSales

    fun addSale(model: SaleModel, callback: (Boolean, String) -> Unit) {
        repo.addSale(model, callback)
    }

    fun updateSale(id: String, model: SaleModel, callback: (Boolean, String) -> Unit) {
        repo.updateSale(id, model, callback)
    }

    fun deleteSale(id: String, callback: (Boolean, String) -> Unit) {
        repo.deleteSale(id, callback)
    }

    fun getAllSale() {
        repo.getAllSale { success, _, sales ->
            _allSales.value = if (success) sales else emptyList()
        }
    }
}
