package deliveryhoursservice.infrastructure.config

import java.lang.System.getenv

const val EXTERNAL_SERVICES_DEFAULT_HOST = "http://localhost:8080"
val VENUE_SERVICE_URL = getenv("VENUE_SERVICE_URL") ?: "$EXTERNAL_SERVICES_DEFAULT_HOST/venue-service"
val COURIER_SERVICE_URL = getenv("COURIER_SERVICE_URL") ?: "$EXTERNAL_SERVICES_DEFAULT_HOST/courier-service"

val MIN_DURATION_STRATEGY_INTERVAL = getenv("MIN_DURATION_STRATEGY_INTERVAL") ?: 30
