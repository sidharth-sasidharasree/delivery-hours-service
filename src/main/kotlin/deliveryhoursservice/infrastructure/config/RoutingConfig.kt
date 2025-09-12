package deliveryhoursservice.infrastructure.config

import deliveryhoursservice.application.controller.registerDeliveryHoursRoutes
import io.ktor.client.HttpClient
import io.ktor.server.application.Application
import io.ktor.server.plugins.swagger.swaggerUI
import io.ktor.server.routing.routing

/**
 * Configures the application's routing.
 *
 */
fun Application.configureRouting(httpClient: HttpClient) {
    val deliveryHoursService = provideDeliveryHoursService(httpClient)

    routing {
        // Expose interactive Swagger UI for API documentation
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")

        // Register routes for delivery hours feature
        registerDeliveryHoursRoutes(deliveryHoursService)
    }
}
