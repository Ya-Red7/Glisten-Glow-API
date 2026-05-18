package com.glistenglow
import com.glistenglow.plugins.*
import com.glistenglow.repository.LogRepository
import io.ktor.server.engine.*
import io.ktor.server.netty.*

fun main() {
    val repository = LogRepository()
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        configureRouting(repository)
        configureSerialization()
        configureStatusPages()
    }.start(wait = true)
}
