package com.example.appdevelopment.repo

import com.example.appdevelopment.model.PurchaseModel

interface PurchaseRepo {
    fun addPurchase(model: PurchaseModel, callback: (Boolean, String) -> Unit)
    fun updatePurchase(id: String, model: PurchaseModel, callback: (Boolean, String) -> Unit)
    fun deletePurchase(id: String, callback: (Boolean, String) -> Unit)
    fun getAllPurchase(callback: (Boolean, String, List<PurchaseModel>?) -> Unit)
}
