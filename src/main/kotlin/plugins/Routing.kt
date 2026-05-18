package com.glistenglow.plugins
import com.glistenglow.repository.LogRepository
import com.glistenglow.routes.logRoutes
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting(repository: LogRepository) {
    routing {
        logRoutes(repository)
    }
}