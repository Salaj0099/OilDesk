package com.example.appdevelopment.model

data class PurchaseModel(
    var id : String = "",
    var productId : String = "",
    var productName : String = "",
    var supplierName : String = "",
    var quantity : Int = 0,
    var price : Double = 0.0,
    var billNo : String = "",
    var date : String = "",
){
    fun toMap() : Map<String,Any?>{
        return mapOf(
            "productId" to productId,
            "productName" to productName,
            "supplierName" to supplierName,
            "quantity" to quantity,
            "price" to price,
            "billNo" to billNo,
            "date" to date,
        )
    }
}
