package com.example.appdevelopment.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appdevelopment.model.PurchaseModel
import com.example.appdevelopment.repo.PurchaseRepo

class PurchaseViewModel(val repo: PurchaseRepo) : ViewModel() {

    private val _allPurchases = MutableLiveData<List<PurchaseModel>?>()
    val allPurchases: MutableLiveData<List<PurchaseModel>?> get() = _allPurchases

    fun addPurchase(model: PurchaseModel, callback: (Boolean, String) -> Unit) {
        repo.addPurchase(model, callback)
    }

    fun updatePurchase(id: String, model: PurchaseModel, callback: (Boolean, String) -> Unit) {
        repo.updatePurchase(id, model, callback)
    }

    fun deletePurchase(id: String, callback: (Boolean, String) -> Unit) {
        repo.deletePurchase(id, callback)
    }

    fun getAllPurchase() {
        repo.getAllPurchase { success, _, purchases ->
            _allPurchases.value = if (success) purchases else emptyList()
        }
    }
}
