package deliveryhoursservice.application.controller

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import deliveryhoursservice.application.controller.registerDeliveryHoursRoutes
import deliveryhoursservice.domain.models.DeliveryHoursResponse
import deliveryhoursservice.application.service.DeliveryHoursService
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.jackson.jackson
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.Test
import kotlin.test.assertEquals

class DeliveryHoursControllerTest {
    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `should return 200 OK with delivery hours response`() =
        testApplication {
            val mockService = mock<DeliveryHoursService>()

            val mockResponse =
                DeliveryHoursResponse(
                    deliveryHours = mapOf("Monday" to "10-18"),
                )

            whenever(mockService.getDeliveryHours("helsinki", "123")).thenReturn(mockResponse)

            application {
                install(ContentNegotiation) {
                    jackson()
                }

                routing {
                    registerDeliveryHoursRoutes(mockService)
                }
            }

            val response = client.get("/delivery-hours?city_slug=helsinki&venue_id=123")
            assertEquals(HttpStatusCode.OK, response.status)
            val body = response.bodyAsText()
            val parsed = objectMapper.readValue(body, DeliveryHoursResponse::class.java)
            assertEquals("10-18", parsed.deliveryHours["Monday"])
        }
}
