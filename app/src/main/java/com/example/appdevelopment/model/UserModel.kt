package com.example.appdevelopment.model

data class UserModel(
    val id        : String = "",
    val name      : String = "",
    val email     : String = "",
    val address   : String = "",
    val contact   : String = "",
    val storeName : String = "",
    val vatNumber : String = ""
){

    fun toMap() : Map<String,Any?>{
        return mapOf(
            "name" to name,
            "email" to email,
            "address" to address,
            "contact" to contact,
            "storeName" to storeName,
            "vatNumber" to vatNumber,
        )
    }
}
