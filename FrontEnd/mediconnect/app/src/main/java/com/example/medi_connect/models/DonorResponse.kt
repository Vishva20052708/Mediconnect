package com.example.medi_connect.models
data class DonorResponse(
    val donor_id: Long,
    val full_name: String,
    val email: String,
    val password: String,
    val gender: String?,
    val phone_number: String?,
    val blood_group: String?,
    val last_donation: String?, // Make sure date format matches
    val willing_organ: Boolean,
    val donate_kidney: Boolean,
    val donate_liver: Boolean,
    val location: String?,
    val share_gps: Boolean,
    val gps_lat: Float?,
    val gps_lng: Float?,

)