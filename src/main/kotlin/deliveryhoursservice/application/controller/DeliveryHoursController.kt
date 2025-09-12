package deliveryhoursservice.application.controller

import deliveryhoursservice.application.service.DeliveryHoursService
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

/**
 * Registers the HTTP route for fetching delivery hours.
 *
 * Defines a GET endpoint at "/delivery-hours" which accepts query parameters:
 * - city_slug: The slug identifier for the city.
 * - venue_id: The identifier for the venue.
 *
 * This route delegates the request to the provided [DeliveryHoursService] to
 * retrieve the delivery hours and responds with the result.
 *
 * @param service The service responsible for computing delivery hours.
 */
fun Route.registerDeliveryHoursRoutes(service: DeliveryHoursService) {
    get("/delivery-hours") {
        val citySlug = call.request.queryParameters["city_slug"]
        val venueId = call.request.queryParameters["venue_id"]
        val response = service.getDeliveryHours(citySlug, venueId)
        call.respond(response)
    }
}
