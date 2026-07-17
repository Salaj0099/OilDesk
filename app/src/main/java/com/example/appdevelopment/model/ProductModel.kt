package com.example.appdevelopment.model

import java.util.Locale

// a product is low on stock at 4000 litres or less
const val LOW_STOCK_LIMIT = 4000

// all products are measured in litres
fun formatQty(quantity: Int): String {
    return String.format(Locale.getDefault(), "%,d", quantity) + " Lit"
}

data class ProductModel(
    var id : String = "",
    var name : String = "",
    var price : Double = 0.0,
    var quantity : Int = 0,
    var description : String = "",
){
    fun toMap() : Map<String,Any?>{
        return mapOf(
            "name" to name,
            "price" to price,
            "quantity" to quantity,
            "description" to description,
        )
    }
}