package deliveryhoursservice.infrastructure.config

import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType.Application.Json
import io.ktor.serialization.jackson.JacksonConverter

/**
 * Lazily initialized [HttpClient] configured for the application.
 *
 */
val appHttpClient by lazy {
    HttpClient(Java) {
        install(ContentNegotiation) {
            register(Json, JacksonConverter(OBJECT_MAPPER))
        }
    }
}
