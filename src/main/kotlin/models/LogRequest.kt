package com.glistenglow.models
import kotlinx.serialization.Serializable

@Serializable
data class LogRequest (
    val technicianID: String,
    val poolLocation: String,
    val voltageReading: Double,
    val lightColorStatus: String,
    val phLevel: Double
)