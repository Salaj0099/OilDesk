package com.example.appdevelopment.model

data class SaleModel(
    var id : String = "",
    var productId : String = "",
    var productName : String = "",
    var customerName : String = "",
    var quantity : Int = 0,
    var price : Double = 0.0,
    var paymentStatus : String = "Paid",
    var date : String = "",
){
    fun toMap() : Map<String,Any?>{
        return mapOf(
            "productId" to productId,
            "productName" to productName,
            "customerName" to customerName,
            "quantity" to quantity,
            "price" to price,
            "paymentStatus" to paymentStatus,
            "date" to date,
        )
    }
}
