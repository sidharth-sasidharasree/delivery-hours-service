package deliveryhoursservice.domain.strategy

interface TimeSlotIntersectionStrategy {
    fun shouldMerge(
        start: Int,
        end: Int,
    ): Boolean
}
