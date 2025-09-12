package deliveryhoursservice.domain.models

import com.fasterxml.jackson.annotation.JsonProperty

data class DeliveryHoursResponse(
    @JsonProperty("delivery_hours")
    val deliveryHours: Map<String, String>,
)
