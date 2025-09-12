package deliveryhoursservice.infrastructure.config

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SNAKE_CASE
import com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT
import com.fasterxml.jackson.module.kotlin.jsonMapper
import com.fasterxml.jackson.module.kotlin.kotlinModule

/**
 * Configured Jackson ObjectMapper instance for JSON serialization and deserialization.
 */
val OBJECT_MAPPER =
    jsonMapper {
        propertyNamingStrategy(SNAKE_CASE)
        enable(INDENT_OUTPUT)
        addModule(kotlinModule())
    }
