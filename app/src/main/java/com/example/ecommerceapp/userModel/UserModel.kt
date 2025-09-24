package com.example.ecommerceapp.userModel
data class UserModel(
    val name: String = "",
    val email: String = "",
    val userId: String = "",
    val cartItems: Map<String, Long> = emptyMap(),
    val address :String="",
)
