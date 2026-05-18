package com.glistenglow.routes
import com.glistenglow.models.LogRequest
import com.glistenglow.repository.LogRepository
import io.ktor.server.application.*
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.logRoutes(repository: LogRepository) {
    //POST endpoint: Ingest service diagnostic reports
    post("/service-logs"){
        val payload = call.receive<LogRequest>()

        //validation
        require(payload.technicianID.isNotBlank()) { "Technician ID cannot be blank" }
        require(payload.poolLocation.isNotBlank()) { "Pool location cannot be blank" }
        require(payload.voltageReading >= 0) { "Voltage reading cannot be negative" }
        require(payload.phLevel in 0.0..14.0) { "pH level must be a valid value between 0 and 14" }

        //insert log into repository
        val persistRecord = repository.insertLog(payload)
        call.respond(HttpStatusCode.Created, persistRecord)
    }

    // GET endpoint: fetch most recent 10 entries
    get("/summary"){
        val dataSummary = repository.getLatestSummary()
        call.respond(HttpStatusCode.OK, dataSummary)
    }
}