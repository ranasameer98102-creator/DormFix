package com.example.dormfix.data

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "resident",
    val hostelBlock: String = "",
    val roomNumber: String = "",
    val phone: String = ""
)
