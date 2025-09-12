package deliveryhoursservice.domain.exception

class ApiException(
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
