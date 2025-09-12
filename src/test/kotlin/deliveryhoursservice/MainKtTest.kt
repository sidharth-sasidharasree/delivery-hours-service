package deliveryhoursservice

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import deliveryhoursservice.infrastructure.config.EXTERNAL_SERVICES_DEFAULT_HOST
import deliveryhoursservice.infrastructure.config.OBJECT_MAPPER
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType.Application.Json
import io.ktor.http.HttpStatusCode.Companion.OK
import io.ktor.serialization.jackson.JacksonConverter
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.testing.testApplication
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.hours

class MainKtTest {
    private val citySlug = "helsinki"
    private val venueId = "123"
    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `should return correct delivery hours response`() =
        testApplication {
            val testClient =
                createClient {
                    install(ContentNegotiation) {
                        register(Json, JacksonConverter(OBJECT_MAPPER))
                    }
                }

            application {
                module(testClient)
            }

            externalServices {
                hosts(EXTERNAL_SERVICES_DEFAULT_HOST) {
                    routing {
                        get("/venue-service/venues/{venue_id}/opening-hours") {
                            assertEquals(venueId, call.parameters["venue_id"])
                            call.respondText(
                                venueOpeningHoursJson(),
                                contentType = Json,
                                status = OK,
                            )
                        }

                        get("/courier-service/delivery-hours") {
                            assertEquals(citySlug, call.request.queryParameters["city"])
                            call.respondText(
                                courierDeliveryHoursJson(),
                                contentType = Json,
                                status = OK,
                            )
                        }
                    }
                }
            }

            val response = testClient.get("/delivery-hours?city_slug=$citySlug&venue_id=$venueId")
            assertEquals(OK, response.status)

            val expected = objectMapper.readValue<Map<String, Any>>(expectedDeliveryHoursJson())
            val actual = objectMapper.readValue<Map<String, Any>>(response.bodyAsText())

            assertEquals(expected, actual)
        }

    private fun venueOpeningHoursJson(): String =
        """
        {
          "monday": [
            { "open": ${13.hours.inWholeSeconds} },
            { "close": ${20.hours.inWholeSeconds} }
          ]
        }
        """.trimIndent()

    private fun courierDeliveryHoursJson(): String =
        """
        {
          "monday": [
            { "open": ${14.hours.inWholeSeconds} },
            { "close": ${21.hours.inWholeSeconds} }
          ],
          "tuesday": [
            { "open": ${10.hours.inWholeSeconds} },
            { "close": ${23.hours.inWholeSeconds} }
          ]
        }
        """.trimIndent()

    private fun expectedDeliveryHoursJson(): String =
        """
        {
          "delivery_hours": {
            "Monday": "14-20",
            "Tuesday": "Closed",
            "Wednesday": "Closed",
            "Thursday": "Closed",
            "Friday": "Closed",
            "Saturday": "Closed",
            "Sunday": "Closed"
          }
        }
        """.trimIndent()
}
