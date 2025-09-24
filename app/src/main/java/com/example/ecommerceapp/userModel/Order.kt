package com.example.ecommerceapp.userModel

import com.google.firebase.Timestamp

data class Order(
    val id: String="",
    val date: String="",
    val userId: String="",
    val items: Map<String, Long> =mapOf(),
    val status:String="",
    val address:String="",

)
