package com.example.medi_connect.models

data class RecipientResponse(
    val recipient_id: Long,
    val organization_name: String,
    val full_name: String,
    val email: String,
    val password: String,
    val phone_number: String?,
    val address: String?,
    val city: String?,
    val state: String?,
    val gps_lat: Double?,   // Use Double for latitude/longitude for higher precision
    val gps_lng: Double?
)
