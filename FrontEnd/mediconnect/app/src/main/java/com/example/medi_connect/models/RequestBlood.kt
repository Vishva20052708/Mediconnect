package com.example.medi_connect.models

import java.time.LocalDate

data class RequestBlood(
    val recipientId: Long,     // nullable
    val requestType: String,
    val organType: String,
    val bloodGroup: String?,          // nullable
    val quantity: Int,
    val urgency: String,
    val requiredDate:  String?  // keep as String unless using LocalDate     // nullable, can also be Date if needed
)
