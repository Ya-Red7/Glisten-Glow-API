package com.glistenglow.repository
import com.glistenglow.models.LogRequest
import com.glistenglow.models.DiagnosticLog
import java.util.concurrent.ConcurrentLinkedDeque

class LogRepository {
    //thread-safe lock-free collection
    private val storage = ConcurrentLinkedDeque<DiagnosticLog>()

    fun insertLog(request: LogRequest): DiagnosticLog {
        val log = DiagnosticLog(
            technicianID = request.technicianID,
            poolLocation = request.poolLocation,
            voltageReading = request.voltageReading,
            lightColorStatus = request.lightColorStatus,
            phLevel = request.phLevel
        )
        storage.addFirst(log)
        return log
    }

    fun getLatestSummary(limit: Int=10): List<DiagnosticLog> {
        //take the top 10 elements in the queue
        return storage.take(limit)
    }
}