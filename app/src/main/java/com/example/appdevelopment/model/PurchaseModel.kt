package com.example.appdevelopment.model

import java.util.Locale

// NOC sells to the store Rs 5 below the selling rate
const val NOC_DEALER_MARGIN_RS = 5.0

fun formatRs(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        "Rs " + String.format(Locale.getDefault(), "%,.0f", amount)
    } else {
        "Rs " + String.format(Locale.getDefault(), "%,.2f", amount)
    }
}

data class PurchaseModel(
    var id : String = "",
    var productId : String = "",
    var productName : String = "",
    var supplierName : String = "",
    var quantity : Int = 0,
    var price : Double = 0.0,
    var sellingRate : Double = 0.0,
    var billNo : String = "",
    var previousStock : Int = 0,
    var newStock : Int = 0,
    var date : String = "",
){
    fun toMap() : Map<String,Any?>{
        return mapOf(
            "productId" to productId,
            "productName" to productName,
            "supplierName" to supplierName,
            "quantity" to quantity,
            "price" to price,
            "sellingRate" to sellingRate,
            "billNo" to billNo,
            "previousStock" to previousStock,
            "newStock" to newStock,
            "date" to date,
        )
    }
}
