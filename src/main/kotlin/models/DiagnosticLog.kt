package com.glistenglow.models
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class DiagnosticLog (
    val id: String = UUID.randomUUID().toString(),
    val technicianID: String,
    val poolLocation: String,
    val voltageReading: Double,
    val lightColorStatus: String,
    val phLevel: Double,
    val timestamp: Long = System.currentTimeMillis()
)