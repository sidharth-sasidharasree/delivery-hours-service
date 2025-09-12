package deliveryhoursservice.domain.interfaces
import deliveryhoursservice.domain.models.TimeSlotResponse

interface HoursProvider {
    suspend fun getHours(id: String): TimeSlotResponse
}
