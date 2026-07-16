package com.example.appdevelopment.repo

import com.example.appdevelopment.model.SaleModel

interface SaleRepo {
    fun addSale(model: SaleModel, callback: (Boolean, String) -> Unit)
    fun updateSale(id: String, model: SaleModel, callback: (Boolean, String) -> Unit)
    fun deleteSale(id: String, callback: (Boolean, String) -> Unit)
    fun getAllSale(callback: (Boolean, String, List<SaleModel>?) -> Unit)
}
