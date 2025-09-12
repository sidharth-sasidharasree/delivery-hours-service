package deliveryhoursservice.infrastructure.config

import deliveryhoursservice.application.service.DeliveryHoursService
import deliveryhoursservice.domain.services.TimeSlotIntersectionService
import deliveryhoursservice.infrastructure.adapter.CourierServiceAdapter
import deliveryhoursservice.infrastructure.adapter.VenueServiceAdapter
import deliveryhoursservice.infrastructure.client.CourierServiceClient
import deliveryhoursservice.infrastructure.client.VenueServiceClient
import io.ktor.client.HttpClient

/**
 * Provides an instance of [DeliveryHoursService] by wiring together its dependencies.
 *
 */
fun provideDeliveryHoursService(httpClient: HttpClient): DeliveryHoursService {
    return DeliveryHoursService(
        venueServiceProvider = provideVenueServiceAdapter(httpClient),
        courierServiceProvider = provideCourierServiceAdapter(httpClient),
        timeSlotIntersectionService = provideTimeSlotIntersectionService(),
    )
}

fun provideVenueServiceAdapter(httpClient: HttpClient): VenueServiceAdapter {
    val client = VenueServiceClient(httpClient, VENUE_SERVICE_URL)
    return VenueServiceAdapter(client)
}

fun provideCourierServiceAdapter(httpClient: HttpClient): CourierServiceAdapter {
    val client = CourierServiceClient(httpClient, COURIER_SERVICE_URL)
    return CourierServiceAdapter(client)
}

fun provideTimeSlotIntersectionService(): TimeSlotIntersectionService {
    return TimeSlotIntersectionService()
}
