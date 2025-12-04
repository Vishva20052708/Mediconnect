package com.example.medi_connect.models

data class ItemRequest(val hospitalName: String,
                       val requestedType: String,
                       val quantity: Int,
                       val urgency: String,
                       val fullAddress: String,
                       val distanceKm: String)
