package deliveryhoursservice.domain.models

data class TimeSlot(
    val open: Int? = null,
    val close: Int? = null,
)

typealias TimeSlotResponse = Map<String, List<TimeSlot>>
