package com.example.medi_connect.models

data class SignUpRequest(
    val full_name: String,
    val email: String,
    val phone_number: String,
    val password: String
)