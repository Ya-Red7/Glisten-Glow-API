package com.glistenglow
import com.glistenglow.repository.LogRepository
import com.glistenglow.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*
import org.junit.Test

class ServerTest {

    @Test
    fun `test root endpoint`() = testApplication {
        // loads default configuration
        application {
            val testRepository = LogRepository()
            configureStatusPages()
            configureSerialization()
            configureRouting(testRepository)
        }

        val response = client.post("/service-logs"){
            header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            setBody(
                """
                    {
                	    "technicianID": "12345",
                	    "poolLocation": "Test Pool Lagoon",
                	    "voltageReading": 120.0,
                	    "lightColorStatus": "Hex:#FFFFFF",
                	    "phLevel": 15.5
                    }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)

        val responseBody = response.bodyAsText()
        assertTrue(responseBody.contains("\"pH level must be a valid value"))
    }

}
