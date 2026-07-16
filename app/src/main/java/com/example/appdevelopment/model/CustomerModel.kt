package com.example.appdevelopment.model

data class CustomerModel(
    var id : String = "",
    var name : String = "",
    var phone : String = "",
    var address : String = "",
){
    fun toMap() : Map<String,Any?>{
        return mapOf(
            "name" to name,
            "phone" to phone,
            "address" to address,
        )
    }
}
