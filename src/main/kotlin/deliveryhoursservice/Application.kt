package deliveryhoursservice

import deliveryhoursservice.infrastructure.config.appHttpClient
import deliveryhoursservice.infrastructure.config.configureExceptionHandling
import deliveryhoursservice.infrastructure.config.configureRouting
import deliveryhoursservice.infrastructure.config.configureSerialization
import io.ktor.client.HttpClient
import io.ktor.server.application.Application

/**
 * The main entry point of the Ktor application.
 *
 * This function configures the essential components of the server including:
 * - Exception handling (global error responses)
 * - Routing (registering HTTP routes and dependencies)
 * - Serialization (handling JSON request/response using Jackson)
 */
fun Application.module(httpClient: HttpClient = appHttpClient) {
    configureExceptionHandling()
    configureRouting(httpClient)
    configureSerialization()
}
